package dev.felima.motum.data.remote.dto

import com.squareup.moshi.JsonClass
import dev.felima.motum.data.local.entities.GenerationEntity
import dev.felima.motum.data.local.entities.LineageRoom

@JsonClass(generateAdapter = true)
data class GenerationDto(
    val id: String,
    val brand_id: String,
    val model: String,
    val display_name: String,
    val platform_id: String,
    val production_years: List<Int>,
    val lineage: LineageDto
)

@JsonClass(generateAdapter = true)
data class LineageDto(
    val predecessor_id: String?,
    val successor_id: String?
)

fun GenerationDto.toEntity(): GenerationEntity {
    return GenerationEntity(
        id = this.id,
        brand_id = this.brand_id,
        model = this.model,
        display_name = this.display_name,
        platform_id = this.platform_id,
        start_year = this.production_years.getOrNull(0) ?: 0,
        end_year = this.production_years.getOrNull(1),
        lineage = LineageRoom(
            predecessor_id = this.lineage.predecessor_id,
            successor_id = this.lineage.successor_id
        )
    )
}