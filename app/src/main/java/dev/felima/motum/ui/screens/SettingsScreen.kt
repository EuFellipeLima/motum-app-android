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
        ModalBottomSheet(
            onDismissRequest = { showPressureSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp).padding(bottom = 32.dp)) {
                Text(
                    text = "Pressure Unit",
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
                        val options = listOf("Default (bar)", "bar", "psi", "kPa")
                        options.forEachIndexed { index, unit ->
                            ListItem(
                                headlineContent = { Text(unit) },
                                leadingContent = {
                                    RadioButton(
                                        selected = (pressureUnit == unit),
                                        onClick = null
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                                modifier = Modifier.clickable {
                                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                                        if (!sheetState.isVisible) {
                                            pressureUnit = unit
                                            prefs.edit().putString("pressure_unit", unit).apply()
                                            showPressureSheet = false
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

    // Power Unit Modal
    if (showPowerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPowerSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp).padding(bottom = 32.dp)) {
                Text(
                    text = "Power Unit",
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
                        val options = listOf("Default (cv)", "cv", "hp", "kW")
                        options.forEachIndexed { index, unit ->
                            ListItem(
                                headlineContent = { Text(unit) },
                                leadingContent = {
                                    RadioButton(
                                        selected = (powerUnit == unit),
                                        onClick = null
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                                modifier = Modifier.clickable {
                                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                                        if (!sheetState.isVisible) {
                                            powerUnit = unit
                                            prefs.edit().putString("power_unit", unit).apply()
                                            showPowerSheet = false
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

    // Torque Unit Modal
    if (showTorqueSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTorqueSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp).padding(bottom = 32.dp)) {
                Text(
                    text = "Torque Unit",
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
                        val options = listOf("Default (kgfm)", "kgfm", "Nm", "lb-ft")
                        options.forEachIndexed { index, unit ->
                            ListItem(
                                headlineContent = { Text(unit) },
                                leadingContent = {
                                    RadioButton(
                                        selected = (torqueUnit == unit),
                                        onClick = null
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                                modifier = Modifier.clickable {
                                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                                        if (!sheetState.isVisible) {
                                            torqueUnit = unit
                                            prefs.edit().putString("torque_unit", unit).apply()
                                            showTorqueSheet = false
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

    // Speed Unit Modal
    if (showSpeedSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSpeedSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp).padding(bottom = 32.dp)) {
                Text(
                    text = "Speed Unit",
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
                        val options = listOf("Default (km/h)", "km/h", "mph")
                        options.forEachIndexed { index, unit ->
                            ListItem(
                                headlineContent = { Text(unit) },
                                leadingContent = {
                                    RadioButton(
                                        selected = (speedUnit == unit),
                                        onClick = null
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                                modifier = Modifier.clickable {
                                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                                        if (!sheetState.isVisible) {
                                            speedUnit = unit
                                            prefs.edit().putString("speed_unit", unit).apply()
                                            showSpeedSheet = false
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

    // Temperature Unit Modal
    if (showTempSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTempSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp).padding(bottom = 32.dp)) {
                Text(
                    text = "Temperature Unit",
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
                        val options = listOf("Default (°C)", "°C", "°F")
                        options.forEachIndexed { index, unit ->
                            ListItem(
                                headlineContent = { Text(unit) },
                                leadingContent = {
                                    RadioButton(
                                        selected = (tempUnit == unit),
                                        onClick = null
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                                modifier = Modifier.clickable {
                                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                                        if (!sheetState.isVisible) {
                                            tempUnit = unit
                                            prefs.edit().putString("temp_unit", unit).apply()
                                            showTempSheet = false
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

    // Weight Unit Modal
    if (showWeightSheet) {
        ModalBottomSheet(
            onDismissRequest = { showWeightSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp).padding(bottom = 32.dp)) {
                Text(
                    text = "Weight Unit",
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
                        val options = listOf("Default (kg)", "kg", "lbs")
                        options.forEachIndexed { index, unit ->
                            ListItem(
                                headlineContent = { Text(unit) },
                                leadingContent = {
                                    RadioButton(
                                        selected = (weightUnit == unit),
                                        onClick = null
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                                modifier = Modifier.clickable {
                                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                                        if (!sheetState.isVisible) {
                                            weightUnit = unit
                                            prefs.edit().putString("weight_unit", unit).apply()
                                            showWeightSheet = false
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

    // Distance Unit Modal
    if (showDistanceSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDistanceSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp).padding(bottom = 32.dp)) {
                Text(
                    text = "Distance Unit",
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
                        val options = listOf("Default (km)", "km", "mi")
                        options.forEachIndexed { index, unit ->
                            ListItem(
                                headlineContent = { Text(unit) },
                                leadingContent = {
                                    RadioButton(
                                        selected = (distanceUnit == unit),
                                        onClick = null
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                                modifier = Modifier.clickable {
                                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                                        if (!sheetState.isVisible) {
                                            distanceUnit = unit
                                            prefs.edit().putString("distance_unit", unit).apply()
                                            showDistanceSheet = false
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

    // Dimensions Unit Modal
    if (showDimensionsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDimensionsSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp).padding(bottom = 32.dp)) {
                Text(
                    text = "Dimensions Unit",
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
                        val options = listOf("Default (mm)", "mm", "cm", "m", "in", "ft")
                        options.forEachIndexed { index, unit ->
                            ListItem(
                                headlineContent = { Text(unit) },
                                leadingContent = {
                                    RadioButton(
                                        selected = (dimensionsUnit == unit),
                                        onClick = null
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                                modifier = Modifier.clickable {
                                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                                        if (!sheetState.isVisible) {
                                            dimensionsUnit = unit
                                            prefs.edit().putString("dimensions_unit", unit).apply()
                                            showDimensionsSheet = false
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

    // Displacement Unit Modal
    if (showDisplacementSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDisplacementSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp).padding(bottom = 32.dp)) {
                Text(
                    text = "Displacement Unit",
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
                        val options = listOf("Default (cm³)", "cm³", "L", "cu-in")
                        options.forEachIndexed { index, unit ->
                            ListItem(
                                headlineContent = { Text(unit) },
                                leadingContent = {
                                    RadioButton(
                                        selected = (displacementUnit == unit),
                                        onClick = null
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                                modifier = Modifier.clickable {
                                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                                        if (!sheetState.isVisible) {
                                            displacementUnit = unit
                                            prefs.edit().putString("displacement_unit", unit).apply()
                                            showDisplacementSheet = false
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

    // Fuel Economy Unit Modal
    if (showEconomySheet) {
        ModalBottomSheet(
            onDismissRequest = { showEconomySheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp).padding(bottom = 32.dp)) {
                Text(
                    text = "Fuel Economy Unit",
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
                        val options = listOf("Default (km/l)", "km/l", "L/100km", "mpg (US)", "mpg (UK)")
                        options.forEachIndexed { index, unit ->
                            ListItem(
                                headlineContent = { Text(unit) },
                                leadingContent = {
                                    RadioButton(
                                        selected = (economyUnit == unit),
                                        onClick = null
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                                modifier = Modifier.clickable {
                                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                                        if (!sheetState.isVisible) {
                                            economyUnit = unit
                                            prefs.edit().putString("economy_unit", unit).apply()
                                            showEconomySheet = false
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

    // Volume Unit Modal
    if (showVolumeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showVolumeSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp).padding(bottom = 32.dp)) {
                Text(
                    text = "Volume Unit",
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
                        val options = listOf("Default (L)", "L", "US gal", "UK gal")
                        options.forEachIndexed { index, unit ->
                            ListItem(
                                headlineContent = { Text(unit) },
                                leadingContent = {
                                    RadioButton(
                                        selected = (volumeUnit == unit),
                                        onClick = null
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                                modifier = Modifier.clickable {
                                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                                        if (!sheetState.isVisible) {
                                            volumeUnit = unit
                                            prefs.edit().putString("volume_unit", unit).apply()
                                            showVolumeSheet = false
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