package dev.felima.motum.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "platforms")
data class PlatformEntity(
    @PrimaryKey
    val id: String,
    val manufacturer_id: String,
    val name: String,
    val introduced_year: Int,
    val discontinued_year: Int?
)