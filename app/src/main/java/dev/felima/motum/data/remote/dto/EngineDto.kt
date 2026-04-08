package dev.felima.motum.data.remote.dto

import com.squareup.moshi.JsonClass
import dev.felima.motum.data.local.entities.EngineEntity
import dev.felima.motum.data.local.entities.TuneRoom

@JsonClass(generateAdapter = true)
data class EngineDto(
    val id: String,
    val family_id: String,
    val layout_geometry: String,
    val cylinders: Int?,
    val rotors: Int?,
    val displacement_cc: Int,
    val bore_mm: Double?,
    val stroke_mm: Double?,
    val valves_per_cylinder: Int?,
    val valvetrain: String?,
    val camshaft_drive: String?,
    val compression_ratio: Double?,
    val fuel_system: String?,
    val aspiration: String?,
    val tappets: String?,
    val tunes: List<TuneDto>
)

@JsonClass(generateAdapter = true)
data class TuneDto(
    val power_kw_ethanol: Double?,
    val power_rpm_ethanol: Int?,
    val torque_nm_ethanol: Double?,
    val torque_rpm_ethanol: Int?,
    val power_kw_gasoline: Double?,
    val power_rpm_gasoline: Int?,
    val torque_nm_gasoline: Double?,
    val torque_rpm_gasoline: Int?,
    val power_kw_diesel: Double?,
    val power_rpm_diesel: Int?,
    val torque_nm_diesel: Double?,
    val torque_rpm_diesel: Int?
)

fun EngineDto.toEntity(): EngineEntity {
    val primaryTune = this.tunes.firstOrNull()

    return EngineEntity(
        id = this.id,
        family_id = this.family_id,
        layout_geometry = this.layout_geometry,
        cylinders = this.cylinders,
        rotors = this.rotors,
        displacement_cc = this.displacement_cc,
        bore_mm = this.bore_mm,
        stroke_mm = this.stroke_mm,
        valves_per_cylinder = this.valves_per_cylinder,
        valvetrain = this.valvetrain,
        camshaft_drive = this.camshaft_drive,
        compression_ratio = this.compression_ratio,
        fuel_system = this.fuel_system,
        aspiration = this.aspiration,
        tappets = this.tappets,

        performance = TuneRoom(
            power_kw_ethanol = primaryTune?.power_kw_ethanol,
            power_rpm_ethanol = primaryTune?.power_rpm_ethanol,
            torque_nm_ethanol = primaryTune?.torque_nm_ethanol,
            torque_rpm_ethanol = primaryTune?.torque_rpm_ethanol,
            power_kw_gasoline = primaryTune?.power_kw_gasoline,
            power_rpm_gasoline = primaryTune?.power_rpm_gasoline,
            torque_nm_gasoline = primaryTune?.torque_nm_gasoline,
            torque_rpm_gasoline = primaryTune?.torque_rpm_gasoline,
            power_kw_diesel = primaryTune?.power_kw_diesel,
            power_rpm_diesel = primaryTune?.power_rpm_diesel,
            torque_nm_diesel = primaryTune?.torque_nm_diesel,
            torque_rpm_diesel = primaryTune?.torque_rpm_diesel
        )
    )
}