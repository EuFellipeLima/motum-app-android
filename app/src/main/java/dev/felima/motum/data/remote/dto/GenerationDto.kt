package dev.felima.motum.data.remote.dto

import com.squareup.moshi.JsonClass
import dev.felima.motum.data.local.entities.GenerationEntity
import dev.felima.motum.data.local.entities.LineageRoom

@JsonClass(generateAdapter = true)
data class GenerationDto(
    val id: String,
    val brand_id: String,
    val model: String,
    val sort_index: Double = 0.0,
    val display_name: String,
    val platform_id: String,
    val production_years: List<Int?> = emptyList(),
    val body_styles: List<String> = emptyList(),
    val lineage: LineageDto = LineageDto(),
    val sources: Map<String, String>? = null
)

@JsonClass(generateAdapter = true)
data class LineageDto(
    val predecessor_id: String? = null,
    val successor_id: String? = null,
    val sibling_group_id: String? = null,
    val based_on_id: String? = null
)

fun GenerationDto.toEntity(): GenerationEntity {
    return GenerationEntity(
        id = this.id,
        brand_id = this.brand_id,
        model = this.model,
        sort_index = this.sort_index,
        display_name = this.display_name,
        platform_id = this.platform_id,
        start_year = this.production_years.getOrNull(0) ?: 0,
        end_year = this.production_years.getOrNull(1),
        body_styles = this.body_styles,
        lineage = LineageRoom(
            predecessor_id = this.lineage.predecessor_id,
            successor_id = this.lineage.successor_id,
            sibling_group_id = this.lineage.sibling_group_id,
            based_on_id = this.lineage.based_on_id
        ),
        sources = this.sources
    )
}