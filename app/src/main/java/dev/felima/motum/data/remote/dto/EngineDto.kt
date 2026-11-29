package dev.felima.motum.data.remote.dto

import com.squareup.moshi.JsonClass
import dev.felima.motum.data.local.entities.EngineEntity
import dev.felima.motum.data.local.entities.EngineOutputRoom

@JsonClass(generateAdapter = true)
data class EngineDto(
    val id: String,
    val family_id: String,
    val engine_code: String? = null,
    val layout_geometry: String,
    val cylinders: Int? = null,
    val rotors: Int? = null,
    val displacement_cc: Int,
    val bore_mm: Double? = null,
    val stroke_mm: Double? = null,
    val valves_per_cylinder: Int? = null,
    val valvetrain: String? = null,
    val camshaft_drive: String? = null,
    val tappets: String? = null,
    val compression_ratio: Double? = null,
    val block_material: String? = null,
    val head_material: String? = null,
    val fuel_system: String? = null,
    val aspiration: String? = null,
    val output: List<EngineOutputDto> = emptyList(),
    val sources: Map<String, String>? = null
)

@JsonClass(generateAdapter = true)
data class EngineOutputDto(
    val fuel: String,
    val fuel_spec: String? = null,
    val power_kw: Double? = null,
    val power_rpm_start: Int? = null,
    val power_rpm_end: Int? = null,
    val torque_nm: Double? = null,
    val torque_rpm_start: Int? = null,
    val torque_rpm_end: Int? = null
)

fun EngineDto.toEntity(): EngineEntity {
    return EngineEntity(
        id = this.id,
        family_id = this.family_id,
        engine_code = this.engine_code,
        layout_geometry = this.layout_geometry,
        cylinders = this.cylinders,
        rotors = this.rotors,
        displacement_cc = this.displacement_cc,
        bore_mm = this.bore_mm,
        stroke_mm = this.stroke_mm,
        valves_per_cylinder = this.valves_per_cylinder,
        valvetrain = this.valvetrain,
        camshaft_drive = this.camshaft_drive,
        tappets = this.tappets,
        compression_ratio = this.compression_ratio,
        block_material = this.block_material,
        head_material = this.head_material,
        fuel_system = this.fuel_system,
        aspiration = this.aspiration,
        output = this.output.map {
            EngineOutputRoom(
                fuel = it.fuel,
                fuel_spec = it.fuel_spec,
                power_kw = it.power_kw,
                power_rpm_start = it.power_rpm_start,
                power_rpm_end = it.power_rpm_end,
                torque_nm = it.torque_nm,
                torque_rpm_start = it.torque_rpm_start,
                torque_rpm_end = it.torque_rpm_end
            )
        },
        sources = this.sources
    )
}