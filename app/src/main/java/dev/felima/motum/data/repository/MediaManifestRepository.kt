package dev.felima.motum.data.repository

import android.content.Context
import android.util.Log
import com.squareup.moshi.Moshi
import dev.felima.motum.data.remote.dto.MediaManifestDto
import dev.felima.motum.ui.components.VehiclePhotoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

class MediaManifestRepository(
    context: Context,
    moshi: Moshi
) {
    private val manifestFile = File(context.filesDir, MANIFEST_FILENAME)
    private val adapter = moshi.adapter(MediaManifestDto::class.java)
    private val mutex = Mutex()

    @Volatile
    private var cachedManifest: MediaManifestDto? = null

    suspend fun saveManifestJson(rawJson: String): Boolean = withContext(Dispatchers.IO) {
        val parsed = runCatching { adapter.fromJson(rawJson) }
            .onFailure { Log.e(TAG, "Failed to parse media manifest JSON", it) }
            .getOrNull() ?: return@withContext false

        if (parsed.schemaVersion > SUPPORTED_SCHEMA_VERSION) {
            Log.w(TAG, "Unsupported media manifest schema_version=${parsed.schemaVersion}")
            return@withContext false
        }

        mutex.withLock {
            val tempFile = File(manifestFile.parentFile, "$MANIFEST_FILENAME.tmp")
            tempFile.writeText(rawJson, Charsets.UTF_8)
            if (!tempFile.renameTo(manifestFile)) {
                manifestFile.writeText(rawJson, Charsets.UTF_8)
                tempFile.delete()
            }
            cachedManifest = parsed
        }
        true
    }

    suspend fun getPhotosForGeneration(genId: String): List<VehiclePhotoItem> {
        val manifest = loadManifest() ?: return emptyList()
        val vehicleMedia = manifest.vehicles[genId] ?: return emptyList()

        return vehicleMedia.photos.map { photo ->
            VehiclePhotoItem(
                url = buildVersionedUrl(manifest.baseUrl, photo.path, photo.sha256),
                angle = photo.angle,
                author = photo.author,
                license = photo.license,
                sourceUrl = photo.sourceUrl,
                licenseUrl = photo.licenseUrl,
                isConverted = true
            )
        }
    }

    suspend fun getThumbUrlForGeneration(genId: String): String? {
        val manifest = loadManifest() ?: return null
        val thumb = manifest.vehicles[genId]?.thumb ?: return null
        return buildVersionedUrl(manifest.baseUrl, thumb.path, thumb.sha256)
    }

    private suspend fun loadManifest(): MediaManifestDto? {
        cachedManifest?.let { return it }

        return withContext(Dispatchers.IO) {
            mutex.withLock {
                cachedManifest?.let { return@withLock it }
                if (!manifestFile.exists()) return@withLock null

                runCatching {
                    val json = manifestFile.readText(Charsets.UTF_8)
                    adapter.fromJson(json)
                }.onFailure {
                    Log.e(TAG, "Failed to read cached media manifest", it)
                }.getOrNull()?.also { parsed ->
                    cachedManifest = parsed
                }
            }
        }
    }

    private fun buildVersionedUrl(baseUrl: String, path: String, sha256: String): String {
        val cleanBase = baseUrl.trimEnd('/')
        val cleanPath = path.trimStart('/')
        return if (sha256.isNotBlank()) {
            "$cleanBase/$cleanPath?v=$sha256"
        } else {
            "$cleanBase/$cleanPath"
        }
    }

    companion object {
        private const val TAG = "MediaManifestRepo"
        private const val MANIFEST_FILENAME = "media_manifest.json"
        private const val SUPPORTED_SCHEMA_VERSION = 1
    }
}