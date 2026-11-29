package dev.felima.motum.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class VersionDto(
    @Json(name = "schema_version") val schemaVersion: Int = 1,
    @Json(name = "version_code") val versionCode: Long,
    val date: String,
    @Json(name = "download_url") val downloadUrl: String,
    @Json(name = "update_summary") val updateSummary: UpdateSummaryDto
)

@JsonClass(generateAdapter = true)
data class UpdateSummaryDto(
    @Json(name = "new_vehicles_count") val newVehiclesCount: Int,
    @Json(name = "new_engines_count") val newEnginesCount: Int,
    @Json(name = "new_platforms_count") val newPlatformsCount: Int,
    @Json(name = "bug_fixes") val bugFixes: Boolean,
    val highlights: List<String>
)