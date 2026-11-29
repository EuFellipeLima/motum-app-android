package dev.felima.motum.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@Entity(tableName = "engines")
data class EngineEntity(
    @PrimaryKey
    val id: String,
    val family_id: String,
    val engine_code: String?,
    val layout_geometry: String,
    val cylinders: Int?,
    val rotors: Int?,
    val displacement_cc: Int,
    val bore_mm: Double?,
    val stroke_mm: Double?,
    val valves_per_cylinder: Int?,
    val valvetrain: String?,
    val camshaft_drive: String?,
    val tappets: String?,
    val compression_ratio: Double?,
    val block_material: String?,
    val head_material: String?,
    val fuel_system: String?,
    val aspiration: String?,
    val output: List<EngineOutputRoom>,
    val sources: Map<String, String>?
)

@JsonClass(generateAdapter = true)
data class EngineOutputRoom(
    val fuel: String,
    val fuel_spec: String? = null,
    val power_kw: Double? = null,
    val power_rpm_start: Int? = null,
    val power_rpm_end: Int? = null,
    val torque_nm: Double? = null,
    val torque_rpm_start: Int? = null,
    val torque_rpm_end: Int? = null
)