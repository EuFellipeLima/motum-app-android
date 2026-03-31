package dev.felima.motum

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.felima.motum.ui.theme.MotumTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MotumTheme {
                MotumMainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MotumMainScreen() {
    var selectedIndex by remember { mutableStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedIndex == 0,
                    onClick = { selectedIndex = 0 },
                    icon = {
                        Crossfade(
                            targetState = selectedIndex == 0,
                            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                            label = "VehiclesIconAnimation"
                        ) { isSelected ->
                            Icon(
                                imageVector = if(isSelected) {
                                    Icons.Filled.DirectionsCar
                                } else {
                                    Icons.Outlined.DirectionsCar
                                },
                                contentDescription = "Vehicles"
                            )
                        }
                    },
                    label = { Text(text = "Vehicles") }
                )
                NavigationBarItem(
                    selected = selectedIndex == 1,
                    onClick = { selectedIndex = 1 },
                    icon = {
                        Crossfade(
                            targetState = selectedIndex == 1,
                            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                            label = "EnginesIconAnimation"
                        ) { isSelected ->
                            Icon(
                                imageVector = if(isSelected) {
                                    Icons.Filled.Build
                                } else {
                                    Icons.Outlined.Build
                                },
                                contentDescription = "Engines"
                            )
                        }
                    },
                    label = { Text(text = "Engines") }
                )
                NavigationBarItem(
                    selected = selectedIndex == 2,
                    onClick = { selectedIndex = 2 },
                    icon = {
                        Crossfade(
                            targetState = selectedIndex == 2,
                            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                            label = "PlatformsIconAnimation"
                        ) { isSelected ->
                            Icon(
                                imageVector = if(isSelected) {
                                    Icons.Filled.AccountTree
                                } else {
                                    Icons.Outlined.AccountTree
                                },
                                contentDescription = "Platforms"
                            )
                        }
                    },
                    label = { Text(text = "Platforms") }
                )
                NavigationBarItem(
                    selected = selectedIndex == 3,
                    onClick = { selectedIndex = 3 },
                    icon = {
                        Crossfade(
                            targetState = selectedIndex == 3,
                            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                            label = "SettingsIconAnimation"
                        ) { isSelected ->
                            Icon(
                                imageVector = if(isSelected) {
                                    Icons.Filled.Settings
                                } else {
                                    Icons.Outlined.Settings
                                },
                                contentDescription = "Settings"
                            )
                        }
                    },
                    label = { Text(text = "Settings") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when(selectedIndex) {
                0 -> Text("Vehicles Database Coming Soon...", modifier = Modifier.padding(16.dp))
                1 -> Text("Engines Database Coming Soon...", modifier = Modifier.padding(16.dp))
                2 -> Text("Platforms Database Coming Soon...", modifier = Modifier.padding(16.dp))
                3 -> dev.felima.motum.ui.screens.SettingsScreen()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MotumTheme {
        MotumMainScreen()
    }
}
