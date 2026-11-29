package dev.felima.motum.data.local.entities

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@Entity(tableName = "trims")
data class TrimEntity(
    @PrimaryKey
    val id: String,
    val base_id: String,
    val trim_name: String,
    val start_year: Int,
    val end_year: Int?,
    val market: String?,
    val body_style: String,
    val doors: Int?,
    val seats: Int?,
    val powertrain_type: String,
    val engine_id: String?,

    @Embedded(prefix = "sys_")
    val system_output: SystemOutputRoom?,

    val electric_drive: ElectricDriveRoom?,

    @Embedded(prefix = "bat_")
    val battery: BatteryRoom?,

    @Embedded(prefix = "trans_")
    val transmission: TransmissionRoom,

    @Embedded(prefix = "layout_")
    val engine_layout: EngineLayoutRoom?,

    @Embedded(prefix = "dim_")
    val dimensions: DimensionsRoom,

    @Embedded(prefix = "off_")
    val offroad: OffroadRoom?,

    @Embedded(prefix = "chas_")
    val chassis: ChassisRoom,

    val performance: List<TrimPerformanceRoom>,
    val economy: List<TrimEconomyRoom>,

    @Embedded(prefix = "emis_")
    val emissions: EmissionsRoom?,

    val sources: Map<String, String>?
)

data class SystemOutputRoom(
    val power_kw: Double?,
    val torque_nm: Double?
)

@JsonClass(generateAdapter = true)
data class ElectricDriveRoom(
    val total_power_kw: Double? = null,
    val total_torque_nm: Double? = null,
    val motors: List<ElectricMotorTrimRoom> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ElectricMotorTrimRoom(
    val motor_id: String? = null,
    val code: String? = null,
    val position: String? = null,
    val type: String? = null,
    val count: Int = 1,
    val peak_power_kw: Double? = null,
    val rated_power_kw: Double? = null,
    val power_rpm_start: Int? = null,
    val power_rpm_end: Int? = null,
    val torque_nm: Double? = null,
    val torque_rpm_start: Int? = null,
    val torque_rpm_end: Int? = null
)

data class BatteryRoom(
    val chemistry: String?,
    val voltage_v: Int?,
    val capacity_gross_kwh: Double?,
    val capacity_net_kwh: Double?,
    val max_ac_kw: Double?,
    val max_dc_kw: Double?,
    val fast_charge_80_min: Int?,
    val electric_range_km: Int?,
    val energy_consumption_kwh_100km: Double?,
    val range_standard: String?
)

data class TransmissionRoom(
    val type: String,
    val traction: String,
    val gearbox_name: String?,
    val gearbox_code: String?,
    val gears: Int?
)

data class EngineLayoutRoom(
    val alignment: String?,
    val position: String?
)

data class DimensionsRoom(
    val length_mm: Int?,
    val width_mm: Int?,
    val width_with_mirrors_mm: Int?,
    val height_mm: Int?,
    val wheelbase_mm: Int?,
    val track_front_mm: Int?,
    val track_rear_mm: Int?,
    val ground_clearance_mm: Int?,
    val drag_coefficient_cd: Double?,
    val weight_kg: Int?,
    val dry_weight_kg: Int?,
    val payload_kg: Int?,
    val towing_capacity_kg: Int?,
    val boot_capacity_l: Int?,
    val boot_capacity_max_l: Int?,
    val frunk_capacity_l: Int?,
    val fuel_tank_l: Int?,
    val adblue_tank_l: Int?
)

data class OffroadRoom(
    val approach_angle_deg: Double?,
    val breakover_angle_deg: Double?,
    val departure_angle_deg: Double?
)

data class ChassisRoom(
    val steering_assist: String?,
    val rear_wheel_steering: Boolean?,
    val turning_circle_m: Double?,
    val suspension_front: String?,
    val suspension_rear: String?,
    val springs_front: String?,
    val springs_rear: String?,
    val brakes_front: String?,
    val brakes_front_mm: Int?,
    val brakes_rear: String?,
    val brakes_rear_mm: Int?,
    val abs: Boolean?,
    val tires_front: String?,
    val tires_rear: String?,
    val rim_width_front_in: Double?,
    val rim_width_rear_in: Double?,
    val optional: ChassisOptionalRoom?
)

@JsonClass(generateAdapter = true)
data class ChassisOptionalRoom(
    val steering_assist: String? = null,
    val rear_wheel_steering: Boolean? = null,
    val springs_front: String? = null,
    val springs_rear: String? = null,
    val brakes_front: String? = null,
    val brakes_rear: String? = null,
    val abs: Boolean? = null,
    val tires: List<String>? = null
)

@JsonClass(generateAdapter = true)
data class TrimPerformanceRoom(
    val fuel: String? = null,
    val top_speed_kmh: Int? = null,
    val acceleration_0_100_s: Double? = null
)

@JsonClass(generateAdapter = true)
data class TrimEconomyRoom(
    val fuel: String,
    val fuel_spec: String? = null,
    val standard: String? = null,
    val urban_kml: Double? = null,
    val road_kml: Double? = null,
    val combined_kml: Double? = null,
    val urban_range_km: Int? = null,
    val road_range_km: Int? = null,
    val combined_range_km: Int? = null
)

data class EmissionsRoom(
    val standard: String?,
    val co2_g_km: Int?,
    val cycle: String?
)