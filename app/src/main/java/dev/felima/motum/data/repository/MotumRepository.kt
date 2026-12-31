package dev.felima.motum.data.repository

import androidx.core.content.edit
import android.content.Context
import android.util.Log
import androidx.room.withTransaction
import dev.felima.motum.R
import dev.felima.motum.data.local.MotumDatabase
import dev.felima.motum.data.local.dao.ModelGroup
import dev.felima.motum.data.local.entities.EngineEntity
import dev.felima.motum.data.local.entities.GenerationEntity
import dev.felima.motum.data.local.entities.PlatformEntity
import dev.felima.motum.data.local.entities.TrimEntity
import dev.felima.motum.data.remote.MotumApiService
import dev.felima.motum.data.remote.MotumNetwork
import dev.felima.motum.data.remote.dto.EngineDto
import dev.felima.motum.data.remote.dto.GenerationDto
import dev.felima.motum.data.remote.dto.PlatformDto
import dev.felima.motum.data.remote.dto.TrimDto
import dev.felima.motum.data.remote.dto.VersionDto
import dev.felima.motum.data.remote.dto.toEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

sealed interface UpdateCheckResult {
    data object UpToDate : UpdateCheckResult
    data class UpdateAvailable(val version: VersionDto) : UpdateCheckResult
    data class IncompatibleAppRequired(val version: VersionDto) : UpdateCheckResult
}

class MotumRepository(
    private val api: MotumApiService,
    private val database: MotumDatabase,
    private val context: Context,
    private val mediaManifestRepository: MediaManifestRepository
) {
    companion object {
        const val SUPPORTED_SCHEMA_VERSION = 2
        private const val PREFS_NAME = "motum_prefs"
        private const val KEY_DB_VERSION = "db_version"
        private const val KEY_DB_SCHEMA_VERSION = "db_schema_version"
    }

    private val moshi = MotumNetwork.moshi

    suspend fun checkAvailability(): UpdateCheckResult {
        return withContext(Dispatchers.IO) {
            try {
                Log.d("MotumRepo", "Checking for updates silently...")
                val latestVersion = api.getLatestVersion()
                val currentVersion = getCurrentLocalVersion()

                when (checkSchemaCompatibility(latestVersion.schemaVersion)) {
                    SchemaCompatibility.NEWER_UNSUPPORTED -> {
                        Log.w(
                            "MotumRepo",
                            "Incompatible newer schema: remote=${latestVersion.schemaVersion}, supported=$SUPPORTED_SCHEMA_VERSION"
                        )
                        UpdateCheckResult.IncompatibleAppRequired(latestVersion)
                    }

                    SchemaCompatibility.OLDER_UNSUPPORTED -> {
                        Log.w(
                            "MotumRepo",
                            "Ignoring older schema: remote=${latestVersion.schemaVersion}, supported=$SUPPORTED_SCHEMA_VERSION"
                        )
                        UpdateCheckResult.UpToDate
                    }

                    SchemaCompatibility.COMPATIBLE -> {
                        if (latestVersion.versionCode > currentVersion) {
                            Log.d("MotumRepo", "Update found: ${latestVersion.versionCode}")
                            UpdateCheckResult.UpdateAvailable(latestVersion)
                        } else {
                            Log.d("MotumRepo", "Database is up to date.")
                            UpdateCheckResult.UpToDate
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("MotumRepo", "Error checking for updates: ${e.message}", e)
                UpdateCheckResult.UpToDate
            }
        }
    }

    suspend fun syncDatabase(
        version: VersionDto,
        onProgress: (Float) -> Unit,
        onStageChange: (Int) -> Unit,
        onError: (String) -> Unit
    ) {
        if (checkSchemaCompatibility(version.schemaVersion) != SchemaCompatibility.COMPATIBLE) {
            onError("Incompatible schema version: ${version.schemaVersion}")
            return
        }

        val zipFile = File(context.cacheDir, "motum_db_temp.zip")

        withContext(Dispatchers.IO) {
            try {
                Log.d("MotumRepo", "Starting update process...")
                onStageChange(R.string.updater_stage_connecting)
                delay(500)

                val responseBody = api.downloadDatabaseZip(version.downloadUrl)
                val totalBytes = responseBody.contentLength()
                var downloadedBytes = 0L

                onStageChange(R.string.updater_stage_downloading)
                Log.d("MotumRepo", "Downloading zip...")

                responseBody.byteStream().use { inputStream ->
                    FileOutputStream(zipFile).use { outputStream ->
                        val buffer = ByteArray(8 * 1024)
                        var bytesRead: Int
                        while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                            outputStream.write(buffer, 0, bytesRead)
                            downloadedBytes += bytesRead
                            if (totalBytes > 0) {
                                onProgress((downloadedBytes.toFloat() / totalBytes.toFloat()) * 0.5f)
                            }
                        }
                    }
                }

                delay(300)

                onStageChange(R.string.updater_stage_extracting)
                onProgress(0.65f)
                Log.d("MotumRepo", "Extracting files...")

                val trims = mutableListOf<TrimEntity>()
                val generations = mutableListOf<GenerationEntity>()
                val engines = mutableListOf<EngineEntity>()
                val platforms = mutableListOf<PlatformEntity>()

                val trimAdapter = moshi.adapter(TrimDto::class.java)
                val generationAdapter = moshi.adapter(GenerationDto::class.java)
                val engineAdapter = moshi.adapter(EngineDto::class.java)
                val platformAdapter = moshi.adapter(PlatformDto::class.java)

                var mediaManifestJson: String? = null

                ZipInputStream(FileInputStream(zipFile)).use { zis ->
                    var zipEntry = zis.nextEntry
                    while (zipEntry != null) {
                        val path = zipEntry.name.replace("\\", "/").trimStart('/')
                        if (!zipEntry.isDirectory && path.endsWith(".json") && !path.isInDir("templates")) {
                            val jsonString = String(zis.readBytes(), Charsets.UTF_8)
                            try {
                                when {
                                    path == "manifest.json" ||
                                            (path.endsWith("/manifest.json") && path.count { it == '/' } == 1) -> {
                                        mediaManifestJson = jsonString
                                    }

                                    path.isInDir("vehicles") && path.contains("/trims/") -> {
                                        trimAdapter.fromJson(jsonString)?.let { trims.add(it.toEntity()) }
                                    }

                                    path.isInDir("vehicles") -> {
                                        generationAdapter.fromJson(jsonString)?.let { generations.add(it.toEntity()) }
                                    }

                                    path.isInDir("engines") && jsonString.contains("\"family_id\"") -> {
                                        engineAdapter.fromJson(jsonString)?.let { engines.add(it.toEntity()) }
                                    }

                                    path.isInDir("platforms") -> {
                                        platformAdapter.fromJson(jsonString)?.let { platforms.add(it.toEntity()) }
                                    }
                                }
                            } catch (e: Exception) {
                                Log.e("MotumRepo", "Error processing file: $path", e)
                            }
                        }
                        zis.closeEntry()
                        zipEntry = zis.nextEntry
                    }
                }

                if (generations.isEmpty() && trims.isEmpty() && engines.isEmpty() && platforms.isEmpty()) {
                    throw IllegalStateException("Downloaded archive contained no valid Schema v2 records.")
                }

                delay(300)
                onStageChange(R.string.updater_stage_saving)
                onProgress(0.85f)
                Log.d("MotumRepo", "Saving to Room (transactional replace)...")

                database.withTransaction {
                    database.trimDao().clearAll()
                    database.generationDao().clearAll()
                    database.engineDao().clearAll()
                    database.platformDao().clearAll()

                    database.platformDao().insertPlatforms(platforms)
                    database.generationDao().insertGenerations(generations)
                    database.engineDao().insertEngines(engines)
                    database.trimDao().insertTrims(trims)
                }

                mediaManifestJson?.let { manifestJson ->
                    val saved = mediaManifestRepository.saveManifestJson(manifestJson)
                    if (!saved) {
                        Log.w("MotumRepo", "Media manifest in archive was invalid or unsupported; keeping previous manifest.")
                    }
                }

                saveLocalVersion(version.versionCode, version.schemaVersion)

                delay(300)
                onStageChange(R.string.updater_stage_finishing)
                onProgress(1.0f)
                Log.d("MotumRepo", "Update fully complete.")
            } catch (e: Exception) {
                Log.e("MotumRepo", "Error syncing database: ${e.message}", e)
                onError(e.message ?: "Unknown network error")
            } finally {
                if (zipFile.exists()) {
                    zipFile.delete()
                    Log.d("MotumRepo", "Temporary zip file deleted.")
                }
            }
        }
    }

    private fun String.isInDir(dirName: String): Boolean {
        return startsWith("$dirName/") || contains("/$dirName/")
    }

    private fun getCurrentLocalVersion(): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedSchema = prefs.getInt(KEY_DB_SCHEMA_VERSION, 1)
        if (savedSchema != SUPPORTED_SCHEMA_VERSION) {
            return 0L
        }
        return prefs.getLong(KEY_DB_VERSION, 0L)
    }

    private fun saveLocalVersion(version: Long, schemaVersion: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit {
            putLong(KEY_DB_VERSION, version)
            putInt(KEY_DB_SCHEMA_VERSION, schemaVersion)
        }
    }

    suspend fun getGenerationById(id: String): GenerationEntity? {
        return database.generationDao().getGenerationById(id)
    }

    suspend fun getTrimsByBaseId(baseId: String): List<TrimEntity> {
        return database.trimDao().getTrimsForGenerationList(baseId)
    }

    suspend fun getPlatformById(id: String): PlatformEntity? {
        return database.platformDao().getPlatformById(id)
    }

    suspend fun getSubPlatforms(parentId: String): List<PlatformEntity> {
        return database.platformDao().getSubPlatforms(parentId)
    }

    suspend fun getEngineById(id: String): EngineEntity? {
        return database.engineDao().getEngineById(id)
    }

    fun getDistinctBrandsFlow(): Flow<List<String>> {
        return database.generationDao().getDistinctBrandsFlow()
    }

    suspend fun getModelsByBrand(brandId: String): List<ModelGroup> {
        return database.generationDao().getModelsByBrand(brandId)
    }

    suspend fun getGenerationsByModel(brandId: String, modelName: String): List<GenerationEntity> {
        return database.generationDao().getGenerationsByModel(brandId, modelName)
    }
}