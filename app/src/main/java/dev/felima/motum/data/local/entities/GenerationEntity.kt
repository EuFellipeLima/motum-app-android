package dev.felima.motum.data.local.entities

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "generations")
data class GenerationEntity(
    @PrimaryKey
    val id: String,
    val brand_id: String,
    val model: String,
    val sort_index: Double,
    val display_name: String,
    val platform_id: String,
    val start_year: Int,
    val end_year: Int?,
    val body_styles: List<String>,

    @Embedded(prefix = "lin_")
    val lineage: LineageRoom,

    val sources: Map<String, String>?
)

data class LineageRoom(
    val predecessor_id: String?,
    val successor_id: String?,
    val sibling_group_id: String?,
    val based_on_id: String?
)