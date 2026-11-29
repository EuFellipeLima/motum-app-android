package dev.felima.motum.data.local

import androidx.room.TypeConverter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import dev.felima.motum.data.local.entities.ChassisOptionalRoom
import dev.felima.motum.data.local.entities.ElectricDriveRoom
import dev.felima.motum.data.local.entities.EngineOutputRoom
import dev.felima.motum.data.local.entities.TrimEconomyRoom
import dev.felima.motum.data.local.entities.TrimPerformanceRoom

@Suppress("unused")
class MotumTypeConverters {
    private val moshi = Moshi.Builder().build()

    private val mapAdapter = moshi.adapter<Map<String, String>>(
        Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
    )
    private val stringListAdapter = moshi.adapter<List<String>>(
        Types.newParameterizedType(List::class.java, String::class.java)
    )
    private val engineOutputListAdapter = moshi.adapter<List<EngineOutputRoom>>(
        Types.newParameterizedType(List::class.java, EngineOutputRoom::class.java)
    )
    private val performanceListAdapter = moshi.adapter<List<TrimPerformanceRoom>>(
        Types.newParameterizedType(List::class.java, TrimPerformanceRoom::class.java)
    )
    private val economyListAdapter = moshi.adapter<List<TrimEconomyRoom>>(
        Types.newParameterizedType(List::class.java, TrimEconomyRoom::class.java)
    )
    private val chassisOptionalAdapter = moshi.adapter(ChassisOptionalRoom::class.java)
    private val electricDriveAdapter = moshi.adapter(ElectricDriveRoom::class.java)

    @TypeConverter
    fun toStringMap(value: String?): Map<String, String>? =
        value?.let { mapAdapter.fromJson(it) }

    @TypeConverter
    fun fromStringMap(map: Map<String, String>?): String? =
        map?.let { mapAdapter.toJson(it) }

    @TypeConverter
    fun toStringList(value: String?): List<String> =
        value?.let { stringListAdapter.fromJson(it) } ?: emptyList()

    @TypeConverter
    fun fromStringList(list: List<String>?): String? =
        list?.let { stringListAdapter.toJson(it) }

    @TypeConverter
    fun toEngineOutputList(value: String?): List<EngineOutputRoom> =
        value?.let { engineOutputListAdapter.fromJson(it) } ?: emptyList()

    @TypeConverter
    fun fromEngineOutputList(list: List<EngineOutputRoom>): String =
        engineOutputListAdapter.toJson(list)

    @TypeConverter
    fun toTrimPerformanceList(value: String?): List<TrimPerformanceRoom> =
        value?.let { performanceListAdapter.fromJson(it) } ?: emptyList()

    @TypeConverter
    fun fromTrimPerformanceList(list: List<TrimPerformanceRoom>): String =
        performanceListAdapter.toJson(list)

    @TypeConverter
    fun toTrimEconomyList(value: String?): List<TrimEconomyRoom> =
        value?.let { economyListAdapter.fromJson(it) } ?: emptyList()

    @TypeConverter
    fun fromTrimEconomyList(list: List<TrimEconomyRoom>): String =
        economyListAdapter.toJson(list)

    @TypeConverter
    fun toChassisOptional(value: String?): ChassisOptionalRoom? =
        value?.let { chassisOptionalAdapter.fromJson(it) }

    @TypeConverter
    fun fromChassisOptional(value: ChassisOptionalRoom?): String? =
        value?.let { chassisOptionalAdapter.toJson(it) }

    @TypeConverter
    fun toElectricDrive(value: String?): ElectricDriveRoom? =
        value?.let { electricDriveAdapter.fromJson(it) }

    @TypeConverter
    fun fromElectricDrive(value: ElectricDriveRoom?): String? =
        value?.let { electricDriveAdapter.toJson(it) }
}