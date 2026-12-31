package dev.felima.motum.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MediaManifestDto(
    @Json(name = "schema_version") val schemaVersion: Int,
    @Json(name = "generated_at") val generatedAt: String? = null,
    @Json(name = "base_url") val baseUrl: String,
    @Json(name = "vehicles") val vehicles: Map<String, VehicleMediaDto> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class VehicleMediaDto(
    @Json(name = "thumb") val thumb: MediaThumbDto? = null,
    @Json(name = "photos") val photos: List<MediaPhotoDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class MediaThumbDto(
    @Json(name = "angle") val angle: String,
    @Json(name = "path") val path: String,
    @Json(name = "sha256") val sha256: String
)

@JsonClass(generateAdapter = true)
data class MediaPhotoDto(
    @Json(name = "angle") val angle: String,
    @Json(name = "path") val path: String,
    @Json(name = "sha256") val sha256: String,
    @Json(name = "author") val author: String,
    @Json(name = "license") val license: String,
    @Json(name = "license_url") val licenseUrl: String? = null,
    @Json(name = "source_url") val sourceUrl: String? = null
)