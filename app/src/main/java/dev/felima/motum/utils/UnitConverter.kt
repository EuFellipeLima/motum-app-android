package dev.felima.motum.utils

import android.content.Context
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

data class UnitPrefs(
    val pressure: String,
    val power: String,
    val torque: String,
    val speed: String,
    val temp: String,
    val weight: String,
    val distance: String,
    val dimensions: String,
    val displacement: String,
    val economy: String,
    val volume: String
)

fun Context.getUnitPrefs(): UnitPrefs {
    val prefs = getSharedPreferences("motum_prefs", Context.MODE_PRIVATE)

    fun readClean(key: String, default: String): String {
        val raw = prefs.getString(key, default) ?: default
        return if (raw.contains("(") && raw.endsWith(")") && !raw.startsWith("mpg")) {
            raw.substringAfter("(").substringBeforeLast(")")
        } else {
            raw
        }
    }

    return UnitPrefs(
        pressure = readClean("pressure_unit", "bar"),
        power = readClean("power_unit", "cv"),
        torque = readClean("torque_unit", "kgfm"),
        speed = readClean("speed_unit", "km/h"),
        temp = readClean("temp_unit", "°C"),
        weight = readClean("weight_unit", "kg"),
        distance = readClean("distance_unit", "km"),
        dimensions = readClean("dimensions_unit", "mm"),
        displacement = readClean("displacement_unit", "cm³"),
        economy = readClean("economy_unit", "km/l"),
        volume = readClean("volume_unit", "L")
    )
}

object UnitConverter {

    fun formatDecimal(
        value: Number,
        minFractionDigits: Int = 1,
        maxFractionDigits: Int = minFractionDigits,
        locale: Locale = Locale.getDefault()
    ): String = NumberFormat.getNumberInstance(locale).apply {
        isGroupingUsed = false
        minimumFractionDigits = minFractionDigits
        maximumFractionDigits = maxFractionDigits
    }.format(value)

    fun formatPressure(bar: Double, unit: String): String = when (unit) {
        "kPa" -> "${formatDecimal(bar * 100.0, 0)} kPa"
        "psi" -> "${formatDecimal(bar * 14.5038, 1)} psi"
        else -> "${formatDecimal(bar, 2)} bar"
    }

    fun formatPower(kw: Double, unit: String): String = when (unit) {
        "cv" -> "${(kw * 1.35962).roundToInt()} cv"
        "hp" -> "${(kw * 1.34102).roundToInt()} hp"
        else -> "${formatDecimal(kw, 1)} kW"
    }

    fun formatTorque(nm: Double, unit: String): String = when (unit) {
        "kgfm" -> "${formatDecimal(nm / 9.80665, 1)} kgfm"
        "lb-ft" -> "${formatDecimal(nm * 0.737562, 1)} lb-ft"
        else -> "${formatDecimal(nm, 1)} Nm"
    }

    fun formatRpmRange(start: Int?, end: Int?): String = when {
        start != null && end != null -> " @ $start–$end rpm"
        start != null -> " @ $start rpm"
        else -> ""
    }

    fun formatSpeed(kmh: Int, unit: String): String = when (unit) {
        "mph" -> "${(kmh * 0.621371).roundToInt()} mph"
        else -> "$kmh km/h"
    }

    fun formatTemperature(celsius: Double, unit: String): String = when (unit) {
        "°F" -> "${(celsius * 9.0 / 5.0 + 32.0).roundToInt()} °F"
        else -> "${celsius.roundToInt()} °C"
    }

    fun formatWeight(kg: Int, unit: String): String = when (unit) {
        "lbs" -> "${(kg * 2.20462).roundToInt()} lbs"
        else -> "$kg kg"
    }

    fun formatDistance(km: Int, unit: String): String = when (unit) {
        "mi" -> "${(km * 0.621371).roundToInt()} mi"
        else -> "$km km"
    }

    fun formatDistancePair(ethKm: Int?, gasKm: Int?, unit: String): String {
        fun conv(km: Int?): String {
            if (km == null) return "-"
            val v = if (unit == "mi") (km * 0.621371).roundToInt() else km
            return v.toString()
        }
        return "${conv(ethKm)} / ${conv(gasKm)} $unit"
    }

    fun formatDimension(mm: Int, unit: String): String = when (unit) {
        "cm" -> "${formatDecimal(mm / 10.0, 1)} cm"
        "m" -> "${formatDecimal(mm / 1000.0, 2)} m"
        "in" -> "${formatDecimal(mm / 25.4, 1)} in"
        "ft" -> "${formatDecimal(mm / 304.8, 2)} ft"
        else -> "$mm mm"
    }

    fun formatTurningCircle(meters: Double, dimUnit: String): String = when (dimUnit) {
        "in", "ft" -> "${formatDecimal(meters * 3.28084, 1)} ft"
        else -> "${formatDecimal(meters, 1)} m"
    }

    fun formatDisplacement(cc: Int, unit: String): String = when (unit) {
        "L" -> "${formatDecimal(cc / 1000.0, 1)} L"
        "cu-in" -> "${formatDecimal(cc * 0.0610237, 1)} cu-in"
        else -> "$cc cm³"
    }

    fun formatBoreStroke(boreMm: Double, strokeMm: Double, unit: String): String = when (unit) {
        "cm" -> "${formatDecimal(boreMm / 10.0, 2)} x ${formatDecimal(strokeMm / 10.0, 2)} cm"
        "m" -> "${formatDecimal(boreMm / 1000.0, 3)} x ${formatDecimal(strokeMm / 1000.0, 3)} m"
        "in" -> "${formatDecimal(boreMm / 25.4, 2)} x ${formatDecimal(strokeMm / 25.4, 2)} in"
        "ft" -> "${formatDecimal(boreMm / 304.8, 3)} x ${formatDecimal(strokeMm / 304.8, 3)} ft"
        else -> "${formatDecimal(boreMm, 1)} x ${formatDecimal(strokeMm, 1)} mm"
    }

    fun formatLengthWidth(lengthMm: Int, widthMm: Int, unit: String): String = when (unit) {
        "cm" -> "${formatDecimal(lengthMm / 10.0, 1)} / ${formatDecimal(widthMm / 10.0, 1)} cm"
        "m" -> "${formatDecimal(lengthMm / 1000.0, 2)} / ${formatDecimal(widthMm / 1000.0, 2)} m"
        "in" -> "${formatDecimal(lengthMm / 25.4, 1)} / ${formatDecimal(widthMm / 25.4, 1)} in"
        "ft" -> "${formatDecimal(lengthMm / 304.8, 2)} / ${formatDecimal(widthMm / 304.8, 2)} ft"
        else -> "$lengthMm / $widthMm mm"
    }

    fun formatEconomy(value: Double, unit: String, fuel: String): String {
        if (value <= 0.0) return "-"
        if (fuel == "cng") return "${formatDecimal(value, 1)} km/m³"
        if (fuel == "hydrogen") return "${formatDecimal(value, 1)} km/kg"

        val converted = when (unit) {
            "L/100km" -> 100.0 / value
            "mpg (US)" -> value * 2.35215
            "mpg (UK)" -> value * 2.82481
            else -> value
        }
        return "${formatDecimal(converted, 1)} $unit"
    }

    fun formatEconomyPair(ethKml: Double?, gasKml: Double?, unit: String): String {
        fun conv(kml: Double?): String {
            if (kml == null || kml <= 0.0) return "-"
            val v = when (unit) {
                "L/100km" -> 100.0 / kml
                "mpg (US)" -> kml * 2.35215
                "mpg (UK)" -> kml * 2.82481
                else -> kml
            }
            return formatDecimal(v, 1)
        }
        return "${conv(ethKml)} / ${conv(gasKml)} $unit"
    }

    fun formatUnitVolume(ccPerCyl: Float, unit: String, cylUnit: String = "cyl"): String = when (unit) {
        "L" -> "${formatDecimal(ccPerCyl / 1000.0, 2)} L/$cylUnit"
        "cu-in" -> "${formatDecimal(ccPerCyl * 0.0610237, 1)} cu-in/$cylUnit"
        else -> "${formatDecimal(ccPerCyl, 1)} cm³/$cylUnit"
    }

    fun formatVolume(liters: Int, unit: String): String = when (unit) {
        "US gal" -> "${formatDecimal(liters * 0.264172, 1)} US gal"
        "UK gal" -> "${formatDecimal(liters * 0.219969, 1)} UK gal"
        else -> "$liters L"
    }

    fun formatAcceleration(sec0to100: Double, speedUnit: String): String = when (speedUnit) {
        "mph" -> "${formatDecimal(sec0to100 * 0.946, 1)} s"
        else -> "${formatDecimal(sec0to100, 1)} s"
    }
}