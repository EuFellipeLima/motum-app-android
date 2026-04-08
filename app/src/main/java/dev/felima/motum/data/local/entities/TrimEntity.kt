package dev.felima.motum.data.local.entities

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trims")
data class TrimEntity(
    @PrimaryKey
    val id: String,
    val base_id: String,
    val trim_name: String,
    val year: Int,
    val engine_id: String,

    @Embedded(prefix = "trans_")
    val transmission: TransmissionRoom,

    @Embedded(prefix = "dim_")
    val dimensions: DimensionsRoom,

    @Embedded(prefix = "perf_")
    val performance: PerformanceRoom,

    @Embedded(prefix = "auto_")
    val autonomy: AutonomyRoom
)

data class TransmissionRoom(
    val type: String,
    val traction: String,
    val gears: Int,
    val gearboxCode: String?
)

data class DimensionsRoom(
    val length_mm: Int,
    val width_mm: Int,
    val height_mm: Int,
    val wheelbase_mm: Int,
    val weight_kg: Int,
    val boot_capacity_l: Int,
    val fuel_tank_l: Int
)

data class PerformanceRoom(
    val top_speed_kmh: Int?,
    val acceleration_0_100_s: Double?,
    val consumption_urban_ethanol_kml: Double?,
    val consumption_road_ethanol_kml: Double?,
    val consumption_urban_gasoline_kml: Double?,
    val consumption_road_gasoline_kml: Double?,
    val consumption_urban_diesel_kml: Double?,
    val consumption_road_diesel_kml: Double?
)

data class AutonomyRoom(
    val urban_ethanol_km: Int?,
    val urban_gasoline_km: Int?,
    val road_ethanol_km: Int?,
    val road_gasoline_km: Int?,
    val urban_diesel_km: Int?,
    val road_diesel_km: Int?
)