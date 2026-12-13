package dev.felima.motum.utils

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Locale

class UnitConverterTest {

    private lateinit var originalLocale: Locale

    @Before
    fun setUp() {
        originalLocale = Locale.getDefault()
        Locale.setDefault(Locale.US)
    }

    @After
    fun tearDown() {
        Locale.setDefault(originalLocale)
    }

    @Test
    fun `formatDecimal respects locale and disables thousand grouping`() {
        assertEquals("1234.6", UnitConverter.formatDecimal(1234.56, 1, 1, Locale.US))
        assertEquals("1234,6", UnitConverter.formatDecimal(1234.56, 1, 1, Locale.forLanguageTag("pt-BR")))
        assertEquals("1.25", UnitConverter.formatDecimal(1.25, 1, 2, Locale.US))
        assertEquals("1.0", UnitConverter.formatDecimal(1.0, 1, 2, Locale.US))
    }

    @Test
    fun `formatPressure converts bar to kPa, psi and defaults to bar`() {
        assertEquals("220 kPa", UnitConverter.formatPressure(2.2, "kPa"))
        assertEquals("31.9 psi", UnitConverter.formatPressure(2.2, "psi"))
        assertEquals("2.20 bar", UnitConverter.formatPressure(2.2, "bar"))
    }

    @Test
    fun `formatPower converts kW to cv, hp and defaults to kW`() {
        assertEquals("150 cv", UnitConverter.formatPower(110.0, "cv"))
        assertEquals("148 hp", UnitConverter.formatPower(110.0, "hp"))
        assertEquals("110.0 kW", UnitConverter.formatPower(110.0, "kW"))
    }

    @Test
    fun `formatTorque converts Nm to kgfm, lb-ft and defaults to Nm`() {
        assertEquals("25.5 kgfm", UnitConverter.formatTorque(250.0, "kgfm"))
        assertEquals("184.4 lb-ft", UnitConverter.formatTorque(250.0, "lb-ft"))
        assertEquals("250.0 Nm", UnitConverter.formatTorque(250.0, "Nm"))
    }

    @Test
    fun `formatRpmRange handles range, single value and null start`() {
        assertEquals(" @ 5000–6000 rpm", UnitConverter.formatRpmRange(5000, 6000))
        assertEquals(" @ 5500 rpm", UnitConverter.formatRpmRange(5500, null))
        assertEquals("", UnitConverter.formatRpmRange(null, null))
        assertEquals("", UnitConverter.formatRpmRange(null, 6000))
    }

    @Test
    fun `formatSpeed converts kmh to mph and defaults to kmh`() {
        assertEquals("68 mph", UnitConverter.formatSpeed(110, "mph"))
        assertEquals("110 km/h", UnitConverter.formatSpeed(110, "km/h"))
    }

    @Test
    fun `formatTemperature converts Celsius to Fahrenheit and defaults to Celsius`() {
        assertEquals("68 °F", UnitConverter.formatTemperature(20.0, "°F"))
        assertEquals("32 °F", UnitConverter.formatTemperature(0.0, "°F"))
        assertEquals("-40 °F", UnitConverter.formatTemperature(-40.0, "°F"))
        assertEquals("80 °C", UnitConverter.formatTemperature(80.0, "°C"))
    }

    @Test
    fun `formatWeight converts kg to lbs and defaults to kg`() {
        assertEquals("2205 lbs", UnitConverter.formatWeight(1000, "lbs"))
        assertEquals("1000 kg", UnitConverter.formatWeight(1000, "kg"))
    }

    @Test
    fun `formatDistance converts km to miles and defaults to km`() {
        assertEquals("62 mi", UnitConverter.formatDistance(100, "mi"))
        assertEquals("100 km", UnitConverter.formatDistance(100, "km"))
    }

    @Test
    fun `formatDistancePair handles conversions and null values`() {
        assertEquals("300 / 400 km", UnitConverter.formatDistancePair(300, 400, "km"))
        assertEquals("186 / 249 mi", UnitConverter.formatDistancePair(300, 400, "mi"))
        assertEquals("- / 400 km", UnitConverter.formatDistancePair(null, 400, "km"))
        assertEquals("- / - km", UnitConverter.formatDistancePair(null, null, "km"))
    }

    @Test
    fun `formatDimension converts mm across metric and imperial units`() {
        assertEquals("431.0 cm", UnitConverter.formatDimension(4310, "cm"))
        assertEquals("4.31 m", UnitConverter.formatDimension(4310, "m"))
        assertEquals("169.7 in", UnitConverter.formatDimension(4310, "in"))
        assertEquals("14.14 ft", UnitConverter.formatDimension(4310, "ft"))
        assertEquals("4310 mm", UnitConverter.formatDimension(4310, "mm"))
    }

    @Test
    fun `formatTurningCircle converts meters to feet for imperial units`() {
        assertEquals("32.8 ft", UnitConverter.formatTurningCircle(10.0, "in"))
        assertEquals("32.8 ft", UnitConverter.formatTurningCircle(10.0, "ft"))
        assertEquals("10.0 m", UnitConverter.formatTurningCircle(10.0, "mm"))
    }

    @Test
    fun `formatDisplacement converts cc to liters, cubic inches and defaults to cc`() {
        assertEquals("2.0 L", UnitConverter.formatDisplacement(1984, "L"))
        assertEquals("121.1 cu-in", UnitConverter.formatDisplacement(1984, "cu-in"))
        assertEquals("1984 cm³", UnitConverter.formatDisplacement(1984, "cm³"))
    }

    @Test
    fun `formatBoreStroke formats bore and stroke across all units`() {
        assertEquals("8.20 x 9.28 cm", UnitConverter.formatBoreStroke(82.0, 92.8, "cm"))
        assertEquals("0.082 x 0.093 m", UnitConverter.formatBoreStroke(82.0, 92.8, "m"))
        assertEquals("3.23 x 3.65 in", UnitConverter.formatBoreStroke(82.0, 92.8, "in"))
        assertEquals("0.269 x 0.304 ft", UnitConverter.formatBoreStroke(82.0, 92.8, "ft"))
        assertEquals("82.0 x 92.8 mm", UnitConverter.formatBoreStroke(82.0, 92.8, "mm"))
    }

    @Test
    fun `formatLengthWidth formats length and width across all units`() {
        assertEquals("431.0 / 178.0 cm", UnitConverter.formatLengthWidth(4310, 1780, "cm"))
        assertEquals("4.31 / 1.78 m", UnitConverter.formatLengthWidth(4310, 1780, "m"))
        assertEquals("169.7 / 70.1 in", UnitConverter.formatLengthWidth(4310, 1780, "in"))
        assertEquals("14.14 / 5.84 ft", UnitConverter.formatLengthWidth(4310, 1780, "ft"))
        assertEquals("4310 / 1780 mm", UnitConverter.formatLengthWidth(4310, 1780, "mm"))
    }

    @Test
    fun `formatEconomy handles non-positive values, special fuels and conversions`() {
        assertEquals("-", UnitConverter.formatEconomy(0.0, "km/l", "gasoline"))
        assertEquals("-", UnitConverter.formatEconomy(-5.0, "km/l", "gasoline"))
        assertEquals("12.5 km/m³", UnitConverter.formatEconomy(12.5, "mpg (US)", "cng"))
        assertEquals("12.5 km/kg", UnitConverter.formatEconomy(12.5, "L/100km", "hydrogen"))
        assertEquals("10.0 km/l", UnitConverter.formatEconomy(10.0, "km/l", "gasoline"))
        assertEquals("10.0 L/100km", UnitConverter.formatEconomy(10.0, "L/100km", "gasoline"))
        assertEquals("23.5 mpg (US)", UnitConverter.formatEconomy(10.0, "mpg (US)", "gasoline"))
        assertEquals("28.2 mpg (UK)", UnitConverter.formatEconomy(10.0, "mpg (UK)", "gasoline"))
    }

    @Test
    fun `formatEconomyPair handles conversions, nulls and non-positive values`() {
        assertEquals("10.0 / 14.0 km/l", UnitConverter.formatEconomyPair(10.0, 14.0, "km/l"))
        assertEquals("10.0 / 8.0 L/100km", UnitConverter.formatEconomyPair(10.0, 12.5, "L/100km"))
        assertEquals("23.5 / 23.5 mpg (US)", UnitConverter.formatEconomyPair(10.0, 10.0, "mpg (US)"))
        assertEquals("28.2 / 28.2 mpg (UK)", UnitConverter.formatEconomyPair(10.0, 10.0, "mpg (UK)"))
        assertEquals("- / 14.5 km/l", UnitConverter.formatEconomyPair(null, 14.5, "km/l"))
        assertEquals("- / - km/l", UnitConverter.formatEconomyPair(0.0, -2.0, "km/l"))
    }

    @Test
    fun `formatUnitVolume converts displacement per cylinder and respects cylUnit`() {
        assertEquals("0.50 L/cyl", UnitConverter.formatUnitVolume(500f, "L"))
        assertEquals("0.50 L/cil", UnitConverter.formatUnitVolume(500f, "L", "cil"))
        assertEquals("30.5 cu-in/cyl", UnitConverter.formatUnitVolume(500f, "cu-in"))
        assertEquals("500.0 cm³/cyl", UnitConverter.formatUnitVolume(500f, "cm³"))
        assertEquals("500.0 cm³/cil", UnitConverter.formatUnitVolume(500f, "cm³", "cil"))
    }

    @Test
    fun `formatVolume converts liters to US and UK gallons and defaults to liters`() {
        assertEquals("13.2 US gal", UnitConverter.formatVolume(50, "US gal"))
        assertEquals("11.0 UK gal", UnitConverter.formatVolume(50, "UK gal"))
        assertEquals("50 L", UnitConverter.formatVolume(50, "L"))
    }

    @Test
    fun `formatAcceleration adjusts 0-100 time to 0-60 when speed unit is mph`() {
        assertEquals("9.5 s", UnitConverter.formatAcceleration(10.0, "mph"))
        assertEquals("10.0 s", UnitConverter.formatAcceleration(10.0, "km/h"))
    }
}