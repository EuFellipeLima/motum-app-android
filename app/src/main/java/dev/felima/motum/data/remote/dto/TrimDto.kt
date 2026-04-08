package dev.felima.motum.data.remote.dto

import com.squareup.moshi.JsonClass
import dev.felima.motum.data.local.entities.AutonomyRoom
import dev.felima.motum.data.local.entities.DimensionsRoom
import dev.felima.motum.data.local.entities.PerformanceRoom
import dev.felima.motum.data.local.entities.TransmissionRoom
import dev.felima.motum.data.local.entities.TrimEntity

@JsonClass(generateAdapter = true)
data class TrimDto(
    val id: String,
    val base_id: String,
    val trim_name: String,
    val year: Int,
    val engine_id: String,

    val transmission: TransmissionDto,
    val dimensions: DimensionsDto,
    val performance: PerformanceDto,
    val autonomy: AutonomyDto
)

@JsonClass(generateAdapter = true)
data class TransmissionDto(
    val type: String,
    val traction: String,
    val gearboxCode: String?,
    val gears: Int
)

@JsonClass(generateAdapter = true)
data class DimensionsDto(
    val length_mm: Int,
    val width_mm: Int,
    val height_mm: Int,
    val wheelbase_mm: Int,
    val weight_kg: Int,
    val boot_capacity_l: Int,
    val fuel_tank_l: Int
)

@JsonClass(generateAdapter = true)
data class PerformanceDto(
    val top_speed_kmh: Int?,
    val acceleration_0_100_s: Double?,
    val consumption_urban_ethanol_kml: Double?,
    val consumption_road_ethanol_kml: Double?,
    val consumption_urban_gasoline_kml: Double?,
    val consumption_road_gasoline_kml: Double?,
    val consumption_urban_diesel_kml: Double?,
    val consumption_road_diesel_kml: Double?
)

@JsonClass(generateAdapter = true)
data class AutonomyDto(
    val urban_ethanol_km: Int?,
    val urban_gasoline_km: Int?,
    val road_ethanol_km: Int?,
    val road_gasoline_km: Int?,
    val urban_diesel_km: Int?,
    val road_diesel_km: Int?
)

fun TrimDto.toEntity(): TrimEntity {
    return TrimEntity(
        id = this.id,
        base_id = this.base_id,
        trim_name = this.trim_name,
        year = this.year,
        engine_id = this.engine_id,

        transmission = TransmissionRoom(
            type = this.transmission.type,
            traction = this.transmission.traction,
            gears = this.transmission.gears,
            gearboxCode = this.transmission.gearboxCode
        ),

        dimensions = DimensionsRoom(
            length_mm = this.dimensions.length_mm,
            width_mm = this.dimensions.width_mm,
            height_mm = this.dimensions.height_mm,
            wheelbase_mm = this.dimensions.wheelbase_mm,
            weight_kg = this.dimensions.weight_kg,
            boot_capacity_l = this.dimensions.boot_capacity_l,
            fuel_tank_l = this.dimensions.fuel_tank_l
        ),

        performance = PerformanceRoom(
            top_speed_kmh = this.performance.top_speed_kmh,
            acceleration_0_100_s = this.performance.acceleration_0_100_s,
            consumption_urban_ethanol_kml = this.performance.consumption_urban_ethanol_kml,
            consumption_road_ethanol_kml = this.performance.consumption_road_ethanol_kml,
            consumption_urban_gasoline_kml = this.performance.consumption_urban_gasoline_kml,
            consumption_road_gasoline_kml = this.performance.consumption_road_gasoline_kml,
            consumption_urban_diesel_kml = this.performance.consumption_urban_diesel_kml,
            consumption_road_diesel_kml = this.performance.consumption_road_diesel_kml
        ),

        autonomy = AutonomyRoom(
            urban_ethanol_km = this.autonomy.urban_ethanol_km,
            urban_gasoline_km = this.autonomy.urban_gasoline_km,
            road_ethanol_km = this.autonomy.road_ethanol_km,
            road_gasoline_km = this.autonomy.road_gasoline_km,
            urban_diesel_km = this.autonomy.urban_diesel_km,
            road_diesel_km = this.autonomy.road_diesel_km
        )
    )
}