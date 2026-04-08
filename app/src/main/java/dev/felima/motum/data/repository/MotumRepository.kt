package dev.felima.motum.data.repository

import android.content.Context
import android.util.Log
import com.squareup.moshi.Moshi
import dev.felima.motum.data.local.MotumDatabase
import dev.felima.motum.data.remote.MotumApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class MotumRepository(
    private val api: MotumApiService,
    private val database: MotumDatabase,
    private val context: Context
) {
    private val moshi = Moshi.Builder().build()

    suspend fun checkAndSyncDatabase() {
        withContext(Dispatchers.IO) {
            try {
                Log.d("MotumRepo", "Checking updates on GitHub...")

                val latestVersion = api.getLatestVersion()
                val currentVersion = getCurrentLocalVersion()

                if (latestVersion.versionCode > currentVersion) {
                    Log.d("MotumRepo", "New version (${latestVersion.versionCode}) found. Downloading...")

                    downloadAndProcessZip(latestVersion.downloadUrl)

                    saveLocalVersion(latestVersion.versionCode)
                    Log.d("MotumRepo", "Database synced successfully!")
                } else {
                    Log.d("MotumRepo", "Database is up to date.")
                }
            } catch (e: Exception) {
                Log.e("MotumRepo", "Error syncing database: ${e.message}", e)
            }
        }
    }

    private suspend fun downloadAndProcessZip(url: String) {
        val responseBody = api.downloadDatabaseZip(url)

        val zipFile = File(context.cacheDir, "motum_db_temp.zip")

        responseBody.byteStream().use { inputStream ->
            FileOutputStream(zipFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }
        Log.d("MotumRepo", "Zip file downloaded and saved in cache. Size: ${zipFile.length() / 1024} KB")

        // TODO: Moshi, Room and unzip magic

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
}