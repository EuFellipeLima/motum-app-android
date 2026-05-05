package dev.felima.motum.data.local.entities

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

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

    @Embedded(prefix = "layout_")
    val engine_layout: EngineLayoutRoom,

    @Embedded(prefix = "dim_")
    val dimensions: DimensionsRoom,

    @Embedded(prefix = "chas_")
    val chassis: ChassisRoom,

    @Embedded(prefix = "perf_")
    val performance: PerformanceRoom,

    @Embedded(prefix = "auto_")
    val autonomy: AutonomyRoom,

    val sources: Map<String, String>?
)

data class TransmissionRoom(
    val type: String,
    val traction: String,
    val gears: Int,
    val gearboxCode: String?
)

data class EngineLayoutRoom(
    val alignment: String?,
    val position: String?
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

data class ChassisRoom(
    val steering_assist: String?,
    val turning_circle_m: Double?,
    val suspension_front: String?,
    val suspension_rear: String?,
    val brakes_front: String?,
    val brakes_rear: String?,
    val tires_front: String?,
    val tires_rear: String?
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

class MapStringStringConverter {
    private val moshi = Moshi.Builder().build()
    private val type = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
    private val adapter = moshi.adapter<Map<String, String>>(type)

    @TypeConverter
    fun fromString(value: String): Map<String, String>? {
        return adapter.fromJson(value)
    }

    @TypeConverter
    fun fromMap(map: Map<String, String>?): String {
        return adapter.toJson(map)
    }
}