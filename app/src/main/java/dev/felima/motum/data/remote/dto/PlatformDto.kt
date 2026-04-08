package dev.felima.motum.data.remote.dto

import com.squareup.moshi.JsonClass
import dev.felima.motum.data.local.entities.PlatformEntity

@JsonClass(generateAdapter = true)
data class PlatformDto(
    val id: String,
    val manufacturer_id: String,
    val name: String,
    val introduced_year: Int,
    val discontinued_year: Int?
)

fun PlatformDto.toEntity(): PlatformEntity {
    return PlatformEntity(
        id = this.id,
        manufacturer_id = this.manufacturer_id,
        name = this.name,
        introduced_year = this.introduced_year,
        discontinued_year = this.discontinued_year
    )
}