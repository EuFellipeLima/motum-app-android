package dev.felima.motum.data.local.entities

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "engines")
data class EngineEntity(
    @PrimaryKey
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

    @Embedded(prefix = "tune_")
    val performance: TuneRoom
)

data class TuneRoom(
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