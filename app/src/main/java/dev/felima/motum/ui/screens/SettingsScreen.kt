package dev.felima.motum.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.felima.motum.R
import dev.felima.motum.utils.getUnitPrefs
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    currentTheme: Int,
    onThemeChange: (Int) -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("motum_prefs", android.content.Context.MODE_PRIVATE) }

    val themeOptions = listOf(stringResource(id = R.string.theme_system),
        stringResource(id = R.string.theme_light),
        stringResource(id = R.string.theme_dark))

    val initialUnits = remember { context.getUnitPrefs() }

    var pressureUnit by remember { mutableStateOf(initialUnits.pressure) }
    var powerUnit by remember { mutableStateOf(initialUnits.power) }
    var torqueUnit by remember { mutableStateOf(initialUnits.torque) }
    var speedUnit by remember { mutableStateOf(initialUnits.speed) }
    var tempUnit by remember { mutableStateOf(initialUnits.temp) }
    var weightUnit by remember { mutableStateOf(initialUnits.weight) }
    var distanceUnit by remember { mutableStateOf(initialUnits.distance) }
    var dimensionsUnit by remember { mutableStateOf(initialUnits.dimensions) }
    var displacementUnit by remember { mutableStateOf(initialUnits.displacement) }
    var economyUnit by remember { mutableStateOf(initialUnits.economy) }
    var volumeUnit by remember { mutableStateOf(initialUnits.volume) }

    var showPressureSheet by remember { mutableStateOf(false) }
    var showPowerSheet by remember { mutableStateOf(false) }
    var showTorqueSheet by remember { mutableStateOf(false) }
    var showSpeedSheet by remember { mutableStateOf(false) }
    var showTempSheet by remember { mutableStateOf(false) }
    var showWeightSheet by remember { mutableStateOf(false) }
    var showDistanceSheet by remember { mutableStateOf(false) }
    var showDimensionsSheet by remember { mutableStateOf(false) }
    var showDisplacementSheet by remember { mutableStateOf(false) }
    var showEconomySheet by remember { mutableStateOf(false) }
    var showVolumeSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Theme
        item {
            Text(
                text = stringResource(R.string.settings_header_appearance),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                themeOptions.forEachIndexed { index, label ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = themeOptions.size
                        ),
                        onClick = {
                            onThemeChange(index)
                        },
                        selected = index == currentTheme,
                    ) {
                        Text(label)
                    }
                }
            }
        }
        // Units
        item {
            Text(
                text = stringResource(R.string.settings_header_units),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column {
                    UnitListItem(stringResource(R.string.unit_pressure), pressureUnit, "bar") { showPressureSheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(stringResource(R.string.unit_power), powerUnit, "cv") { showPowerSheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(stringResource(R.string.unit_torque), torqueUnit, "kgfm") { showTorqueSheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(stringResource(R.string.unit_speed), speedUnit, "km/h") { showSpeedSheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(stringResource(R.string.unit_temperature), tempUnit, "°C") { showTempSheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(stringResource(R.string.unit_weight), weightUnit, "kg") { showWeightSheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(stringResource(R.string.unit_distance), distanceUnit, "km") { showDistanceSheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(stringResource(R.string.unit_dimensions), dimensionsUnit, "mm") { showDimensionsSheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(stringResource(R.string.unit_displacement), displacementUnit, "cm³") { showDisplacementSheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(stringResource(R.string.unit_economy), economyUnit, "km/l") { showEconomySheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(stringResource(R.string.unit_volume), volumeUnit, "L") { showVolumeSheet = true }
                }
            }
        }
        // About
        item {
            Text(
                text = stringResource(R.string.settings_header_about),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                ListItem(
                    supportingContent = { Text(stringResource(id = R.string.about_version, "0.3.0-alpha")) },
                    leadingContent = { Icon(Icons.Outlined.Info, contentDescription = "Info") },
                    colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                    modifier = Modifier.clickable { /* TODO: Open dialog with dev name */ }
                ) {
                    Text(stringResource(id = R.string.about_title, stringResource(id = R.string.app_name)))
                }
            }
        }
    }

    // Units Modal

    // Pressure Unit Modal
    if (showPressureSheet) {
        GenericUnitModal(
            title = stringResource(R.string.unit_pressure),
            currentSelection = pressureUnit,
            options = listOf("bar", "kPa", "psi"),
            onOptionSelected = {
                pressureUnit = it
                prefs.edit().putString("pressure_unit", it).apply()
            },
            onDismiss = { showPressureSheet = false },
        )
    }

    // Power Unit Modal
    if (showPowerSheet) {
        GenericUnitModal(
            title = stringResource(R.string.unit_power),
            currentSelection = powerUnit,
            options = listOf("cv", "hp", "kW"),
            onOptionSelected = {
                powerUnit = it
                prefs.edit().putString("power_unit", it).apply()
            },
            onDismiss = { showPowerSheet = false },
        )
    }

    // Torque Unit Modal
    if (showTorqueSheet) {
        GenericUnitModal(
            title = stringResource(R.string.unit_torque),
            currentSelection = torqueUnit,
            options = listOf("kgfm", "Nm", "lb-ft"),
            onOptionSelected = {
                torqueUnit = it
                prefs.edit().putString("torque_unit", it).apply()
            },
            onDismiss = { showTorqueSheet = false },
        )
    }

    // Speed Unit Modal
    if (showSpeedSheet) {
        GenericUnitModal(
            title = stringResource(R.string.unit_speed),
            currentSelection = speedUnit,
            options = listOf("km/h", "mph"),
            onOptionSelected = {
                speedUnit = it
                prefs.edit().putString("speed_unit", it).apply()
            },
            onDismiss = { showSpeedSheet = false },
        )
    }

    // Temp Unit Modal
    if (showTempSheet) {
        GenericUnitModal(
            title = stringResource(R.string.unit_temperature),
            currentSelection = tempUnit,
            options = listOf("°C", "°F"),
            onOptionSelected = {
                tempUnit = it
                prefs.edit().putString("temp_unit", it).apply()
            },
            onDismiss = { showTempSheet = false },
        )
    }

    // Weight Unit Modal
    if (showWeightSheet) {
        GenericUnitModal(
            title = stringResource(R.string.unit_weight),
            currentSelection = weightUnit,
            options = listOf("kg", "lbs"),
            onOptionSelected = {
                weightUnit = it
                prefs.edit().putString("weight_unit", it).apply()
            },
            onDismiss = { showWeightSheet = false },
        )
    }

    // Distance Unit Modal
    if (showDistanceSheet) {
        GenericUnitModal(
            title = stringResource(R.string.unit_distance),
            currentSelection = distanceUnit,
            options = listOf("km", "mi"),
            onOptionSelected = {
                distanceUnit = it
                prefs.edit().putString("distance_unit", it).apply()
            },
            onDismiss = { showDistanceSheet = false },
        )
    }

    // Dimensions Unit Modal
    if (showDimensionsSheet) {
        GenericUnitModal(
            title = stringResource(R.string.unit_dimensions),
            currentSelection = dimensionsUnit,
            options = listOf("mm", "cm", "m", "in", "ft"),
            onOptionSelected = {
                dimensionsUnit = it
                prefs.edit().putString("dimensions_unit", it).apply()
            },
            onDismiss = { showDimensionsSheet = false },
        )
    }
    // Displacement Unit Modal
    if (showDisplacementSheet) {
        GenericUnitModal(
            title = stringResource(R.string.unit_displacement),
            currentSelection = displacementUnit,
            options = listOf("cm³", "L", "cu-in"),
            onOptionSelected = {
                displacementUnit = it
                prefs.edit().putString("displacement_unit", it).apply()
            },
            onDismiss = { showDisplacementSheet = false },
        )
    }

    // Fuel Economy Unit Modal
    if (showEconomySheet) {
        GenericUnitModal(
            title = stringResource(R.string.unit_economy),
            currentSelection = economyUnit,
            options = listOf("km/l", "L/100km", "mpg (US)", "mpg (UK)"),
            onOptionSelected = {
                economyUnit = it
                prefs.edit().putString("economy_unit", it).apply()
            },
            onDismiss = { showEconomySheet = false },
        )
    }
    // Volume Unit Modal
    if (showVolumeSheet) {
        GenericUnitModal(
            title = stringResource(R.string.unit_volume),
            currentSelection = volumeUnit,
            options = listOf("L", "US gal", "UK gal"),
            onOptionSelected = {
                volumeUnit = it
                prefs.edit().putString("volume_unit", it).apply()
            },
            onDismiss = { showVolumeSheet = false },
        )
    }


}

@Composable
fun UnitListItem(title: String, currentValue: String, defaultUnit: String, onClick: () -> Unit) {
    val displayValue = if (currentValue == defaultUnit) {
        stringResource(R.string.unit_default_format, currentValue)
    } else {
        currentValue
    }

    ListItem(
        trailingContent = {
            Text(
                text = displayValue,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Medium
            )
        },
        colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(title)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenericUnitModal(
    title: String,
    currentSelection: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(modifier = Modifier
            .padding(16.dp)
            .padding(bottom = 32.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 16.dp),
                fontWeight = FontWeight.Bold
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                tonalElevation = 2.dp
            ) {
                Column {
                    options.forEachIndexed { index, unit ->
                        val displayLabel = if (index == 0) stringResource(R.string.unit_default_format, unit) else unit
                        ListItem(
                            leadingContent = {
                                RadioButton(
                                    selected = (currentSelection == unit),
                                    onClick = null
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                            modifier = Modifier.clickable {
                                scope.launch { sheetState.hide() }.invokeOnCompletion {
                                    if (!sheetState.isVisible) {
                                        onOptionSelected(unit)
                                        onDismiss()
                                    }
                                }
                            }
                        ) {
                            Text(displayLabel)
                        }
                        if (index < options.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }
                    }
                }
            }
        }
    }
}