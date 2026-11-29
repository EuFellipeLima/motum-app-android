package dev.felima.motum.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "platforms")
data class PlatformEntity(
    @PrimaryKey
    val id: String,
    val brand_id: String,
    val name: String,
    val description: String?,
    val aliases: List<String>,
    val parent_platform_id: String?,
    val sub_platforms: List<String>,
    val start_year: Int?,
    val end_year: Int?,
    val architecture: String?,
    val drivetrain_layouts: List<String>?,
    val sources: Map<String, String>?
)