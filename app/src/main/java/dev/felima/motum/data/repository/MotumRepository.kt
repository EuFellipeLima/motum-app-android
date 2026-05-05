package dev.felima.motum.data.repository

import android.content.Context
import android.util.Log
import com.squareup.moshi.Moshi
import dev.felima.motum.R
import dev.felima.motum.data.local.MotumDatabase
import dev.felima.motum.data.local.entities.EngineEntity
import dev.felima.motum.data.local.entities.GenerationEntity
import dev.felima.motum.data.local.entities.PlatformEntity
import dev.felima.motum.data.local.entities.TrimEntity
import dev.felima.motum.data.remote.MotumApiService
import dev.felima.motum.data.remote.dto.EngineDto
import dev.felima.motum.data.remote.dto.GenerationDto
import dev.felima.motum.data.remote.dto.PlatformDto
import dev.felima.motum.data.remote.dto.TrimDto
import dev.felima.motum.data.remote.dto.VersionDto
import dev.felima.motum.data.remote.dto.toEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

class MotumRepository(
    private val api: MotumApiService,
    private val database: MotumDatabase,
    private val context: Context
) {
    private val moshi = Moshi.Builder().build()

    suspend fun checkAvailability(): VersionDto? {
        return withContext(Dispatchers.IO) {
            try {
                Log.d("MotumRepo", "Checking for updates silently...")
                val latestVersion = api.getLatestVersion()
                val currentVersion = getCurrentLocalVersion()

                if (latestVersion.versionCode > currentVersion) {
                    Log.d("MotumRepo", "Update found: ${latestVersion.versionCode}")
                    latestVersion
                } else {
                    Log.d("MotumRepo", "Database is up to date.")
                    null
                }
            } catch (e: Exception) {
                Log.e("MotumRepo", "Error checking for updates: ${e.message}", e)
                null
            }
        }
    }

    suspend fun syncDatabase(
        version: VersionDto,
        onProgress: (Float) -> Unit,
        onStageChange: (Int) -> Unit
    ) {
        withContext(Dispatchers.IO) {
            try {
                Log.d("MotumRepo", "Starting update process...")
                onStageChange(R.string.updater_stage_connecting)
                delay(800)

                val responseBody = api.downloadDatabaseZip(version.downloadUrl)
                val zipFile = File(context.cacheDir, "motum_db_temp.zip")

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

                delay(600)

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

                ZipInputStream(FileInputStream(zipFile)).use { zis ->
                    var zipEntry = zis.nextEntry
                    while (zipEntry != null) {
                        if (!zipEntry.isDirectory && zipEntry.name.endsWith(".json")) {
                            val bytes = zis.readBytes()
                            val jsonString = String(bytes, Charsets.UTF_8)
                            try {
                                if (jsonString.contains("\"trim_name\"")) {
                                    trimAdapter.fromJson(jsonString)
                                        ?.let { trims.add(it.toEntity()) }
                                } else if (jsonString.contains("\"production_years\"")) {
                                    generationAdapter.fromJson(jsonString)
                                        ?.let { generations.add(it.toEntity()) }
                                } else if (jsonString.contains("\"family_id\"") && jsonString.contains(
                                        "\"tunes\""
                                    )
                                ) {
                                    engineAdapter.fromJson(jsonString)
                                        ?.let { engines.add(it.toEntity()) }
                                } else if (jsonString.contains("\"introduced_year\"") && !jsonString.contains(
                                        "\"platform_families\""
                                    )
                                ) {
                                    platformAdapter.fromJson(jsonString)
                                        ?.let { platforms.add(it.toEntity()) }
                                }
                            } catch (e: Exception) {
                                Log.e("MotumRepo", "Error processing file: ${zipEntry.name}", e)
                            }
                        }
                        zis.closeEntry()
                        zipEntry = zis.nextEntry
                    }
                }

                delay(800)
                onStageChange(R.string.updater_stage_saving)
                onProgress(0.85f)
                Log.d("MotumRepo", "Saving to Room...")

                database.platformDao().insertPlatforms(platforms)
                database.generationDao().insertGenerations(generations)
                database.engineDao().insertEngines(engines)
                database.trimDao().insertTrims(trims)

                if (zipFile.exists()) {
                    zipFile.delete()
                }

                saveLocalVersion(version.versionCode)

                delay(600)
                onStageChange(R.string.updater_stage_finishing)
                onProgress(1.0f)
                Log.d("MotumRepo", "Update fully complete.")

            } catch (e: Exception) {
                Log.e("MotumRepo", "Error syncing database: ${e.message}", e)
            }
        }
    }

    private suspend fun downloadAndProcessZip(url: String, onProgress: (Float) -> Unit) {
        val responseBody = api.downloadDatabaseZip(url)
        val zipFile = File(context.cacheDir, "motum_db_temp.zip")

        val totalBytes = responseBody.contentLength()
        var downloadedBytes = 0L

        responseBody.byteStream().use { inputStream ->
            FileOutputStream(zipFile).use { outputStream ->
                val buffer = ByteArray(8 * 1024) // 8KB buffer
                var bytesRead: Int
                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    outputStream.write(buffer, 0, bytesRead)
                    downloadedBytes += bytesRead
                    if (totalBytes > 0) {
                        onProgress((downloadedBytes.toFloat() / totalBytes.toFloat()) * 0.8f)
                    }
                }
            }
        }
        Log.d(
            "MotumRepo",
            "Zip file downloaded and saved in cache. Size: ${zipFile.length() / 1024} KB"
        )

        onProgress(0.85f)

        val trims = mutableListOf<TrimEntity>()
        val generations = mutableListOf<GenerationEntity>()
        val engines = mutableListOf<EngineEntity>()
        val platforms = mutableListOf<PlatformEntity>()

        val trimAdapter = moshi.adapter(TrimDto::class.java)
        val generationAdapter = moshi.adapter(GenerationDto::class.java)
        val engineAdapter = moshi.adapter(EngineDto::class.java)
        val platformAdapter = moshi.adapter(PlatformDto::class.java)

        ZipInputStream(FileInputStream(zipFile)).use { zis ->
            var zipEntry = zis.nextEntry

            while (zipEntry != null) {
                if (!zipEntry.isDirectory && zipEntry.name.endsWith(".json")) {
                    val bytes = zis.readBytes()
                    val jsonString = String(bytes, Charsets.UTF_8)

                    try {
                        if (jsonString.contains("\"trim_name\"")) {
                            trimAdapter.fromJson(jsonString)?.let { trims.add(it.toEntity()) }
                        } else if (jsonString.contains("\"production_years\"")) {
                            generationAdapter.fromJson(jsonString)
                                ?.let { generations.add(it.toEntity()) }
                        } else if (jsonString.contains("\"family_id\"") && jsonString.contains("\"tunes\"")) {
                            engineAdapter.fromJson(jsonString)?.let { engines.add(it.toEntity()) }
                        } else if (jsonString.contains("\"introduced_year\"") && !jsonString.contains(
                                "\"platform_families\""
                            )
                        ) {
                            platformAdapter.fromJson(jsonString)
                                ?.let { platforms.add(it.toEntity()) }
                        }
                    } catch (e: Exception) {
                        Log.e("MotumRepo", "Error processing the file: ${zipEntry.name}", e)
                    }
                }
                zis.closeEntry()
                zipEntry = zis.nextEntry
            }
        }

        Log.d(
            "MotumRepo",
            "Unzip sucessefully! Founded: Trims: ${trims.size}, Gens: ${generations.size}, Engines: ${engines.size}, Plats: ${platforms.size}"
        )

        onProgress(0.95f)

        // Insert all data into the database
        database.platformDao().insertPlatforms(platforms)
        database.generationDao().insertGenerations(generations)
        database.engineDao().insertEngines(engines)
        database.trimDao().insertTrims(trims)


        // Clean the garbage from the cache after extract
        if (zipFile.exists()) {
            zipFile.delete()
        }
    }

    private fun getCurrentLocalVersion(): Long {
        val prefs = context.getSharedPreferences("motum_prefs", Context.MODE_PRIVATE)
        return prefs.getLong("db_version", 0L)
    }

    private fun saveLocalVersion(version: Long) {
        val prefs = context.getSharedPreferences("motum_prefs", Context.MODE_PRIVATE)
        prefs.edit().putLong("db_version", version).apply()
    }

    suspend fun getAllGenerations(): List<GenerationEntity> {
        return database.generationDao().getAllGenerations()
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

    suspend fun getEngineById(id: String): EngineEntity? {
        return database.engineDao().getEngineById(id)
    }
}