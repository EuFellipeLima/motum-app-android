package dev.felima.motum

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
            val prefs = getSharedPreferences("motum_prefs", Context.MODE_PRIVATE)

            var themePref by remember { mutableStateOf(prefs.getInt("selected_theme", 0))  }
            var currentTab by rememberSaveable { mutableIntStateOf(0) }

            val isSystemDark = isSystemInDarkTheme()
            val useDarkTheme = when (themePref) {
                1 -> false
                2 -> true
                else -> isSystemDark
            }
            Crossfade(
                targetState = useDarkTheme,
                animationSpec = tween(500),
                label = "ThemeTransition"
            ) { animatedDarkTheme ->
                MotumTheme(darkTheme = animatedDarkTheme) {
                     MotumMainScreen(
                         currentTheme = themePref,
                         selectedTab = currentTab,
                         onTabChange = { currentTab = it},
                         onThemeChange = { newTheme ->
                            themePref = newTheme
                            prefs.edit().putInt("selected_theme", newTheme).apply()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MotumMainScreen(
    currentTheme: Int,
    selectedTab: Int,
    onTabChange: (Int) -> Unit,
    onThemeChange: (Int) -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { onTabChange(0) },
                    icon = {
                        Crossfade(
                            targetState = selectedTab == 0,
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
                    selected = selectedTab == 1,
                    onClick = { onTabChange(1) },
                    icon = {
                        Crossfade(
                            targetState = selectedTab == 1,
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
                    selected = selectedTab == 2,
                    onClick = { onTabChange(2) },
                    icon = {
                        Crossfade(
                            targetState = selectedTab == 2,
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
                    selected = selectedTab == 3,
                    onClick = { onTabChange(3) },
                    icon = {
                        Crossfade(
                            targetState = selectedTab == 3,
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
            when(selectedTab) {
                0 -> Text("Vehicles Database Coming Soon...", modifier = Modifier.padding(16.dp))
                1 -> Text("Engines Database Coming Soon...", modifier = Modifier.padding(16.dp))
                2 -> Text("Platforms Database Coming Soon...", modifier = Modifier.padding(16.dp))
                3 -> dev.felima.motum.ui.screens.SettingsScreen(
                    currentTheme = currentTheme,
                    onThemeChange = onThemeChange
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MotumTheme {
        MotumMainScreen(
            currentTheme = 0,
            selectedTab = 0,
            onTabChange = {},
            onThemeChange = {}
        )
    }
}
