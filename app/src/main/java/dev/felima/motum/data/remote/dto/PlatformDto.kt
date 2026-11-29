package dev.felima.motum.data.remote.dto

import com.squareup.moshi.JsonClass
import dev.felima.motum.data.local.entities.PlatformEntity

@JsonClass(generateAdapter = true)
data class PlatformDto(
    val id: String,
    val brand_id: String,
    val name: String,
    val description: String? = null,
    val aliases: List<String> = emptyList(),
    val parent_platform_id: String? = null,
    val sub_platforms: List<String> = emptyList(),
    val production_years: List<Int?> = emptyList(),
    val architecture: String? = null,
    val drivetrain_layouts: List<String>? = null,
    val sources: Map<String, String>? = null
)

fun PlatformDto.toEntity(): PlatformEntity {
    return PlatformEntity(
        id = this.id,
        brand_id = this.brand_id,
        name = this.name,
        description = this.description,
        aliases = this.aliases,
        parent_platform_id = this.parent_platform_id,
        sub_platforms = this.sub_platforms,
        start_year = this.production_years.getOrNull(0),
        end_year = this.production_years.getOrNull(1),
        architecture = this.architecture,
        drivetrain_layouts = this.drivetrain_layouts,
        sources = this.sources
    )
}