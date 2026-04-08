package dev.felima.motum.data.remote

import dev.felima.motum.data.remote.dto.VersionDto
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Streaming
import retrofit2.http.Url

interface MotumApiService {
    @GET("EuFellipeLima/motum-db/main/version.json")
    suspend fun getLatestVersion(): VersionDto

    @Streaming
    @GET
    suspend fun downloadDatabaseZip(@Url fileUrl: String): ResponseBody
}