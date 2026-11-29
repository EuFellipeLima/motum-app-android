package dev.felima.motum.utils

import android.content.Context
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

    fun formatPressure(bar: Double, unit: String): String = when (unit) {
        "kPa" -> String.format(Locale.US, "%.0f kPa", bar * 100.0)
        "psi" -> String.format(Locale.US, "%.1f psi", bar * 14.5038)
        else -> String.format(Locale.US, "%.2f bar", bar)
    }

    fun formatPower(kw: Double, unit: String): String = when (unit) {
        "cv" -> "${(kw * 1.35962).roundToInt()} cv"
        "hp" -> "${(kw * 1.34102).roundToInt()} hp"
        else -> String.format(Locale.US, "%.1f kW", kw)
    }

    fun formatTorque(nm: Double, unit: String): String = when (unit) {
        "kgfm" -> String.format(Locale.US, "%.1f kgfm", nm / 9.80665)
        "lb-ft" -> String.format(Locale.US, "%.1f lb-ft", nm * 0.737562)
        else -> String.format(Locale.US, "%.1f Nm", nm)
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
        "cm" -> String.format(Locale.US, "%.1f cm", mm / 10.0)
        "m" -> String.format(Locale.US, "%.2f m", mm / 1000.0)
        "in" -> String.format(Locale.US, "%.1f in", mm / 25.4)
        "ft" -> String.format(Locale.US, "%.2f ft", mm / 304.8)
        else -> "$mm mm"
    }

    fun formatTurningCircle(meters: Double, dimUnit: String): String = when (dimUnit) {
        "in", "ft" -> String.format(Locale.US, "%.1f ft", meters * 3.28084)
        else -> String.format(Locale.US, "%.1f m", meters)
    }

    fun formatDisplacement(cc: Int, unit: String): String = when (unit) {
        "L" -> String.format(Locale.US, "%.1f L", cc / 1000.0)
        "cu-in" -> String.format(Locale.US, "%.1f cu-in", cc * 0.0610237)
        else -> "$cc cm³"
    }

    fun formatBoreStroke(boreMm: Double, strokeMm: Double, unit: String): String = when (unit) {
        "cm" -> String.format(Locale.US, "%.2f x %.2f cm", boreMm / 10.0, strokeMm / 10.0)
        "m" -> String.format(Locale.US, "%.3f x %.3f m", boreMm / 1000.0, strokeMm / 1000.0)
        "in" -> String.format(Locale.US, "%.2f x %.2f in", boreMm / 25.4, strokeMm / 25.4)
        "ft" -> String.format(Locale.US, "%.3f x %.3f ft", boreMm / 304.8, strokeMm / 304.8)
        else -> String.format(Locale.US, "%.1f x %.1f mm", boreMm, strokeMm)
    }

    fun formatLengthWidth(lengthMm: Int, widthMm: Int, unit: String): String = when (unit) {
        "cm" -> String.format(Locale.US, "%.1f / %.1f cm", lengthMm / 10.0, widthMm / 10.0)
        "m" -> String.format(Locale.US, "%.2f / %.2f m", lengthMm / 1000.0, widthMm / 1000.0)
        "in" -> String.format(Locale.US, "%.1f / %.1f in", lengthMm / 25.4, widthMm / 25.4)
        "ft" -> String.format(Locale.US, "%.2f / %.2f ft", lengthMm / 304.8, widthMm / 304.8)
        else -> "$lengthMm / $widthMm mm"
    }

    fun formatEconomy(value: Double, unit: String, fuel: String): String {
        if (value <= 0.0) return "-"
        if (fuel == "cng") return String.format(Locale.US, "%.1f km/m³", value)
        if (fuel == "hydrogen") return String.format(Locale.US, "%.1f km/kg", value)

        val converted = when (unit) {
            "L/100km" -> 100.0 / value
            "mpg (US)" -> value * 2.35215
            "mpg (UK)" -> value * 2.82481
            else -> value
        }
        return String.format(Locale.US, "%.1f %s", converted, unit)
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
            return String.format(Locale.US, "%.1f", v)
        }
        return "${conv(ethKml)} / ${conv(gasKml)} $unit"
    }

    fun formatUnitVolume(ccPerCyl: Float, unit: String): String = when (unit) {
        "L" -> String.format(Locale.US, "%.2f L/cyl", ccPerCyl / 1000.0)
        "cu-in" -> String.format(Locale.US, "%.1f cu-in/cyl", ccPerCyl * 0.0610237)
        else -> String.format(Locale.US, "%.1f cm³/cyl", ccPerCyl)
    }

    fun formatVolume(liters: Int, unit: String): String = when (unit) {
        "US gal" -> String.format(Locale.US, "%.1f US gal", liters * 0.264172)
        "UK gal" -> String.format(Locale.US, "%.1f UK gal", liters * 0.219969)
        else -> "$liters L"
    }

    fun formatAcceleration(sec0to100: Double, speedUnit: String): String = when (speedUnit) {
        "mph" -> String.format(Locale.US, "%.1f s", sec0to100 * 0.946)
        else -> String.format(Locale.US, "%.1f s", sec0to100)
    }
}