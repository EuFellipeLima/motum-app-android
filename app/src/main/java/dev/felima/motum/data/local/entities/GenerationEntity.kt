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
    val display_name: String,
    val platform_id: String,
    val start_year: Int,
    val end_year: Int?,

    @Embedded(prefix = "lin_")
    val lineage: LineageRoom
)

data class LineageRoom(
    val predecessor_id: String?,
    val successor_id: String?
)