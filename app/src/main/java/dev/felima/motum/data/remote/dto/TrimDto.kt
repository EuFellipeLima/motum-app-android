package dev.felima.motum.data.remote.dto

import com.squareup.moshi.JsonClass
import dev.felima.motum.data.local.entities.BatteryRoom
import dev.felima.motum.data.local.entities.ChassisOptionalRoom
import dev.felima.motum.data.local.entities.ChassisRoom
import dev.felima.motum.data.local.entities.DimensionsRoom
import dev.felima.motum.data.local.entities.ElectricDriveRoom
import dev.felima.motum.data.local.entities.ElectricMotorTrimRoom
import dev.felima.motum.data.local.entities.EmissionsRoom
import dev.felima.motum.data.local.entities.EngineLayoutRoom
import dev.felima.motum.data.local.entities.OffroadRoom
import dev.felima.motum.data.local.entities.SystemOutputRoom
import dev.felima.motum.data.local.entities.TransmissionRoom
import dev.felima.motum.data.local.entities.TrimEconomyRoom
import dev.felima.motum.data.local.entities.TrimEntity
import dev.felima.motum.data.local.entities.TrimPerformanceRoom

@JsonClass(generateAdapter = true)
data class TrimDto(
    val id: String,
    val base_id: String,
    val trim_name: String,
    val start_year: Int,
    val end_year: Int? = null,
    val market: String? = null,
    val body_style: String,
    val doors: Int? = null,
    val seats: Int? = null,
    val powertrain_type: String = "ice",
    val engine_id: String? = null,
    val system_output: SystemOutputDto? = null,
    val electric_drive: ElectricDriveDto? = null,
    val battery: BatteryDto? = null,
    val transmission: TransmissionDto,
    val engine_layout: EngineLayoutDto? = null,
    val dimensions: DimensionsDto = DimensionsDto(),
    val offroad: OffroadDto? = null,
    val chassis: ChassisDto? = null,
    val performance: List<TrimPerformanceDto> = emptyList(),
    val economy: List<TrimEconomyDto> = emptyList(),
    val emissions: EmissionsDto? = null,
    val sources: Map<String, String>? = null
)

@JsonClass(generateAdapter = true)
data class SystemOutputDto(
    val power_kw: Double? = null,
    val torque_nm: Double? = null
)

@JsonClass(generateAdapter = true)
data class ElectricDriveDto(
    val total_power_kw: Double? = null,
    val total_torque_nm: Double? = null,
    val motors: List<ElectricMotorTrimDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ElectricMotorTrimDto(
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

@JsonClass(generateAdapter = true)
data class BatteryDto(
    val chemistry: String? = null,
    val voltage_v: Int? = null,
    val capacity_gross_kwh: Double? = null,
    val capacity_net_kwh: Double? = null,
    val max_ac_kw: Double? = null,
    val max_dc_kw: Double? = null,
    val fast_charge_80_min: Int? = null,
    val electric_range_km: Int? = null,
    val energy_consumption_kwh_100km: Double? = null,
    val range_standard: String? = null
)

@JsonClass(generateAdapter = true)
data class TransmissionDto(
    val type: String,
    val traction: String,
    val gearbox_name: String? = null,
    val gearbox_code: String? = null,
    val gears: Int? = null
)

@JsonClass(generateAdapter = true)
data class EngineLayoutDto(
    val alignment: String? = null,
    val position: String? = null
)

@JsonClass(generateAdapter = true)
data class DimensionsDto(
    val length_mm: Int? = null,
    val width_mm: Int? = null,
    val width_with_mirrors_mm: Int? = null,
    val height_mm: Int? = null,
    val wheelbase_mm: Int? = null,
    val track_front_mm: Int? = null,
    val track_rear_mm: Int? = null,
    val ground_clearance_mm: Int? = null,
    val drag_coefficient_cd: Double? = null,
    val weight_kg: Int? = null,
    val dry_weight_kg: Int? = null,
    val payload_kg: Int? = null,
    val towing_capacity_kg: Int? = null,
    val boot_capacity_l: Int? = null,
    val boot_capacity_max_l: Int? = null,
    val frunk_capacity_l: Int? = null,
    val fuel_tank_l: Int? = null,
    val adblue_tank_l: Int? = null
)

@JsonClass(generateAdapter = true)
data class OffroadDto(
    val approach_angle_deg: Double? = null,
    val breakover_angle_deg: Double? = null,
    val departure_angle_deg: Double? = null
)

@JsonClass(generateAdapter = true)
data class ChassisDto(
    val steering_assist: String? = null,
    val rear_wheel_steering: Boolean? = null,
    val turning_circle_m: Double? = null,
    val suspension_front: String? = null,
    val suspension_rear: String? = null,
    val springs_front: String? = null,
    val springs_rear: String? = null,
    val brakes_front: String? = null,
    val brakes_front_mm: Int? = null,
    val brakes_rear: String? = null,
    val brakes_rear_mm: Int? = null,
    val abs: Boolean? = null,
    val tires_front: String? = null,
    val tires_rear: String? = null,
    val rim_width_front_in: Double? = null,
    val rim_width_rear_in: Double? = null,
    val optional: ChassisOptionalDto? = null
)

@JsonClass(generateAdapter = true)
data class ChassisOptionalDto(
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
data class TrimPerformanceDto(
    val fuel: String? = null,
    val top_speed_kmh: Int? = null,
    val acceleration_0_100_s: Double? = null
)

@JsonClass(generateAdapter = true)
data class TrimEconomyDto(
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

@JsonClass(generateAdapter = true)
data class EmissionsDto(
    val standard: String? = null,
    val co2_g_km: Int? = null,
    val cycle: String? = null
)

fun TrimDto.toEntity(): TrimEntity {
    return TrimEntity(
        id = this.id,
        base_id = this.base_id,
        trim_name = this.trim_name,
        start_year = this.start_year,
        end_year = this.end_year,
        market = this.market,
        body_style = this.body_style,
        doors = this.doors,
        seats = this.seats,
        powertrain_type = this.powertrain_type,
        engine_id = this.engine_id,
        system_output = this.system_output?.let {
            SystemOutputRoom(power_kw = it.power_kw, torque_nm = it.torque_nm)
        },
        electric_drive = this.electric_drive?.let { drive ->
            ElectricDriveRoom(
                total_power_kw = drive.total_power_kw,
                total_torque_nm = drive.total_torque_nm,
                motors = drive.motors.map { m ->
                    ElectricMotorTrimRoom(
                        motor_id = m.motor_id,
                        code = m.code,
                        position = m.position,
                        type = m.type,
                        count = m.count,
                        peak_power_kw = m.peak_power_kw,
                        rated_power_kw = m.rated_power_kw,
                        power_rpm_start = m.power_rpm_start,
                        power_rpm_end = m.power_rpm_end,
                        torque_nm = m.torque_nm,
                        torque_rpm_start = m.torque_rpm_start,
                        torque_rpm_end = m.torque_rpm_end
                    )
                }
            )
        },
        battery = this.battery?.let { b ->
            BatteryRoom(
                chemistry = b.chemistry,
                voltage_v = b.voltage_v,
                capacity_gross_kwh = b.capacity_gross_kwh,
                capacity_net_kwh = b.capacity_net_kwh,
                max_ac_kw = b.max_ac_kw,
                max_dc_kw = b.max_dc_kw,
                fast_charge_80_min = b.fast_charge_80_min,
                electric_range_km = b.electric_range_km,
                energy_consumption_kwh_100km = b.energy_consumption_kwh_100km,
                range_standard = b.range_standard
            )
        },
        transmission = TransmissionRoom(
            type = this.transmission.type,
            traction = this.transmission.traction,
            gearbox_name = this.transmission.gearbox_name,
            gearbox_code = this.transmission.gearbox_code,
            gears = this.transmission.gears
        ),
        engine_layout = this.engine_layout?.let {
            EngineLayoutRoom(alignment = it.alignment, position = it.position)
        },
        dimensions = DimensionsRoom(
            length_mm = this.dimensions.length_mm,
            width_mm = this.dimensions.width_mm,
            width_with_mirrors_mm = this.dimensions.width_with_mirrors_mm,
            height_mm = this.dimensions.height_mm,
            wheelbase_mm = this.dimensions.wheelbase_mm,
            track_front_mm = this.dimensions.track_front_mm,
            track_rear_mm = this.dimensions.track_rear_mm,
            ground_clearance_mm = this.dimensions.ground_clearance_mm,
            drag_coefficient_cd = this.dimensions.drag_coefficient_cd,
            weight_kg = this.dimensions.weight_kg,
            dry_weight_kg = this.dimensions.dry_weight_kg,
            payload_kg = this.dimensions.payload_kg,
            towing_capacity_kg = this.dimensions.towing_capacity_kg,
            boot_capacity_l = this.dimensions.boot_capacity_l,
            boot_capacity_max_l = this.dimensions.boot_capacity_max_l,
            frunk_capacity_l = this.dimensions.frunk_capacity_l,
            fuel_tank_l = this.dimensions.fuel_tank_l,
            adblue_tank_l = this.dimensions.adblue_tank_l
        ),
        offroad = this.offroad?.let {
            OffroadRoom(
                approach_angle_deg = it.approach_angle_deg,
                breakover_angle_deg = it.breakover_angle_deg,
                departure_angle_deg = it.departure_angle_deg
            )
        },
        chassis = ChassisRoom(
            steering_assist = this.chassis?.steering_assist,
            rear_wheel_steering = this.chassis?.rear_wheel_steering,
            turning_circle_m = this.chassis?.turning_circle_m,
            suspension_front = this.chassis?.suspension_front,
            suspension_rear = this.chassis?.suspension_rear,
            springs_front = this.chassis?.springs_front,
            springs_rear = this.chassis?.springs_rear,
            brakes_front = this.chassis?.brakes_front,
            brakes_front_mm = this.chassis?.brakes_front_mm,
            brakes_rear = this.chassis?.brakes_rear,
            brakes_rear_mm = this.chassis?.brakes_rear_mm,
            abs = this.chassis?.abs,
            tires_front = this.chassis?.tires_front,
            tires_rear = this.chassis?.tires_rear,
            rim_width_front_in = this.chassis?.rim_width_front_in,
            rim_width_rear_in = this.chassis?.rim_width_rear_in,
            optional = this.chassis?.optional?.let { opt ->
                ChassisOptionalRoom(
                    steering_assist = opt.steering_assist,
                    rear_wheel_steering = opt.rear_wheel_steering,
                    springs_front = opt.springs_front,
                    springs_rear = opt.springs_rear,
                    brakes_front = opt.brakes_front,
                    brakes_rear = opt.brakes_rear,
                    abs = opt.abs,
                    tires = opt.tires
                )
            }
        ),
        performance = this.performance.map {
            TrimPerformanceRoom(
                fuel = it.fuel,
                top_speed_kmh = it.top_speed_kmh,
                acceleration_0_100_s = it.acceleration_0_100_s
            )
        },
        economy = this.economy.map {
            TrimEconomyRoom(
                fuel = it.fuel,
                fuel_spec = it.fuel_spec,
                standard = it.standard,
                urban_kml = it.urban_kml,
                road_kml = it.road_kml,
                combined_kml = it.combined_kml,
                urban_range_km = it.urban_range_km,
                road_range_km = it.road_range_km,
                combined_range_km = it.combined_range_km
            )
        },
        emissions = this.emissions?.let {
            EmissionsRoom(
                standard = it.standard,
                co2_g_km = it.co2_g_km,
                cycle = it.cycle
            )
        },
        sources = this.sources
    )
}