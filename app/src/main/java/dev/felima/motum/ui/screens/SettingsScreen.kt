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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    currentTheme: Int,
    onThemeChange: (Int) -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("motum_prefs", android.content.Context.MODE_PRIVATE) }

    var themeOptions = listOf("System", "Light", "Dark")

    var pressureUnit by remember { mutableStateOf(prefs.getString("pressure_unit", "Default (bar)") ?: "Default (bar)") }
    var powerUnit by remember { mutableStateOf(prefs.getString("power_unit", "Default (cv)") ?: "Default (cv)") }
    var torqueUnit by remember { mutableStateOf(prefs.getString("torque_unit", "Default (kgfm)") ?: "Default (kgfm)") }
    var speedUnit by remember { mutableStateOf(prefs.getString("speed_unit", "Default (km/h)") ?: "Default (km/h)") }
    var tempUnit by remember { mutableStateOf(prefs.getString("temp_unit", "Default (°C)") ?: "Default (°C)") }
    var weightUnit by remember { mutableStateOf(prefs.getString("weight_unit", "Default (kg)") ?: "Default (kg)") }
    var distanceUnit by remember { mutableStateOf(prefs.getString("distance_unit", "Default (km)") ?: "Default (km)") }
    var dimensionsUnit by remember { mutableStateOf(prefs.getString("dimensions_unit", "Default (mm)") ?: "Default (mm)") }
    var displacementUnit by remember { mutableStateOf(prefs.getString("displacement_unit", "Default (cm³)") ?: "Default (cm³)") }
    var economyUnit by remember { mutableStateOf(prefs.getString("economy_unit", "Default (km/l)") ?: "Default (km/l)") }
    var volumeUnit by remember { mutableStateOf(prefs.getString("volume_unit", "Default (L)") ?: "Default (L)") }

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
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Theme
        item {
            Text(
                text = "Appearance",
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
                text = "Units",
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
                    UnitListItem(
                        title = "Pressure",
                        currentValue = pressureUnit
                    ) { showPressureSheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(
                        title = "Power",
                        currentValue = powerUnit
                    ) { showPowerSheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(
                        title = "Torque",
                        currentValue = torqueUnit
                    ) { showTorqueSheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(
                        title = "Speed",
                        currentValue = speedUnit
                    ) { showSpeedSheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(
                        title = "Temperature",
                        currentValue = tempUnit
                    ) { showTempSheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(
                        title = "Weight",
                        currentValue = weightUnit
                    ) { showWeightSheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(
                        title = "Distance",
                        currentValue = distanceUnit
                    ) { showDistanceSheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(
                        title = "Dimensions",
                        currentValue = dimensionsUnit
                    ) { showDimensionsSheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(
                        title = "Displacement",
                        currentValue = displacementUnit
                    ) { showDisplacementSheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(
                        title = "Fuel Economy",
                        currentValue = economyUnit
                    ) { showEconomySheet = true }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    UnitListItem(
                        title = "Volume",
                        currentValue = volumeUnit
                    ) { showVolumeSheet = true }
                }
            }
        }
        // About
        item {
            Text(
                text = "About",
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
                    headlineContent = { Text("About Motum") },
                    supportingContent = { Text("Version 0.2.0-alpha") },
                    leadingContent = { Icon(Icons.Outlined.Info, contentDescription = "Info") },
                    colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                    modifier = Modifier.clickable { /* TODO: Open dialog with dev name */ }
                )
            }
        }
    }

    // Units Modal

    // Pressure Unit Modal
    if (showPressureSheet) {
        GenericUnitModal(
            title = "Pressure Unit",
            currentSelection = pressureUnit,
            options = listOf("Default (bar)", "bar", "kPa", "psi"),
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
            title = "Power Unit",
            currentSelection = powerUnit,
            options = listOf("Default (cv)", "cv", "hp", "kW"),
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
            title = "Torque Unit",
            currentSelection = torqueUnit,
            options = listOf("Default (kgfm)", "kgfm", "Nm", "lb-ft"),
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
            title = "Speed Unit",
            currentSelection = speedUnit,
            options = listOf("Default (km/h)", "km/h", "mph"),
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
            title = "Temperature Unit",
            currentSelection = tempUnit,
            options = listOf("Default (°C)", "°C", "°F"),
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
            title = "Weight Unit",
            currentSelection = weightUnit,
            options = listOf("Default (kg)", "kg", "lbs"),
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
            title = "Distance Unit",
            currentSelection = distanceUnit,
            options = listOf("Default (km)", "km", "mi"),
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
            title = "Dimensions Unit",
            currentSelection = dimensionsUnit,
            options = listOf("Default (mm)", "mm", "cm", "m", "in", "ft"),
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
            title = "Displacement Unit",
            currentSelection = displacementUnit,
            options = listOf("Default (cm³)", "cm³", "L", "cu-in"),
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
            title = "Fuel Economy Unit",
            currentSelection = economyUnit,
            options = listOf("Default (km/l)", "km/l", "L/100km", "mpg (US)", "mpg (UK)"),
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
            title = "Volume Unit",
            currentSelection = volumeUnit,
            options = listOf("Default (L)", "L", "US gal", "UK gal"),
            onOptionSelected = {
                volumeUnit = it
                prefs.edit().putString("volume_unit", it).apply()
            },
            onDismiss = { showVolumeSheet = false },
        )
    }


}

@Composable
fun UnitListItem(title: String, currentValue: String, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        trailingContent = {
            Text(
                text = currentValue,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Medium
            )
        },
        colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
        modifier = Modifier.clickable(onClick = onClick)
    )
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
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp).padding(bottom = 32.dp)) {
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
                        ListItem(
                            headlineContent = { Text(unit) },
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
                        )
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