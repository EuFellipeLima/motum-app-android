package dev.felima.motum.ui.screens

import androidx.collection.mutableIntSetOf
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen() {
    var selectedTheme by remember { mutableIntStateOf(0) }
    var themeOptions = listOf("System", "Light", "Dark")

    var pressureUnit by remember { mutableStateOf("Default (bar)") }
    var powerUnit by remember { mutableStateOf("Default (cv)") }
    var torqueUnit by remember { mutableStateOf("Default (kgfm)") }
    var speedUnit by remember { mutableStateOf("Default (km/h)") }
    var tempUnit by remember { mutableStateOf("Default (ºC)") }
    var weightUnit by remember { mutableStateOf("Default (kg)") }
    var lengthUnit by remember { mutableStateOf("Default (m)") }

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
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = themeOptions.size),
                        onClick = { selectedTheme = index },
                        selected = index == selectedTheme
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

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    UnitListItem(title = "Pressure", currentValue = pressureUnit) { /* TODO: Open Modal */}
                    HorizontalDivider()
                    UnitListItem(title = "Power", currentValue = powerUnit) { /* TODO: Open Modal */}
                    HorizontalDivider()
                    UnitListItem(title = "Torque", currentValue = torqueUnit) { /* TODO: Open Modal */}
                    HorizontalDivider()
                    UnitListItem(title = "Speed", currentValue = speedUnit) { /* TODO: Open Modal */}
                    HorizontalDivider()
                    UnitListItem(title = "Temperature", currentValue = tempUnit) { /* TODO: Open Modal */}
                    HorizontalDivider()
                    UnitListItem(title = "Weight", currentValue = weightUnit) { /* TODO: Open Modal */}
                    HorizontalDivider()
                    UnitListItem(title = "Length", currentValue = lengthUnit) { /* TODO: Open Modal */}
                    HorizontalDivider()
                }
            }
        }
        item {
            Text(
                text = "About",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                ListItem(
                    headlineContent = { Text("About Motum") },
                    supportingContent = { Text("Version 1.0.0-alpha") },
                    leadingContent = { Icon(Icons.Outlined.Info, contentDescription = "Info")},
                    modifier = Modifier.clickable { /* TODO: Open dialog with dev name */}
                )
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
        modifier = Modifier.clickable(onClick = onClick)
    )
}