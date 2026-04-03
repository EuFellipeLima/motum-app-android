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
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationItemIconPosition
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.felima.motum.ui.components.UpdateModal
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

enum class UpdateStatus {
    IDLE, AVAILABLE, DOWNLOADING, READY_TO_INSTALL
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class,
    ExperimentalMaterial3Api::class
)
@Composable
fun MotumMainScreen(
    currentTheme: Int,
    selectedTab: Int,
    onTabChange: (Int) -> Unit,
    onThemeChange: (Int) -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val configuration = LocalConfiguration.current
    val isCompactScreen = configuration.screenWidthDp < 600

    val navIconPosition = if (isCompactScreen) {
        NavigationItemIconPosition.Top
    } else {
        NavigationItemIconPosition.Start
    }

    var showUpdateModal by remember { mutableStateOf(false) }
    var updateStatus by remember { mutableStateOf(UpdateStatus.AVAILABLE) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(id = R.string.app_title_caps),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 4.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                actions = {
                    // TODO: Implement database updates system
                    when (updateStatus) {
                        UpdateStatus.AVAILABLE -> {
                            IconButton(onClick = { showUpdateModal = true }) {
                                Icon(Icons.Default.CloudDownload, "Update Available", tint = MaterialTheme.colorScheme.tertiary)
                            }
                        }
                        UpdateStatus.DOWNLOADING -> {
                            IconButton(onClick = { /* TODO: Open Modal with Progress */ }) {
                                Icon(Icons.Default.Sync, "Downloading...", tint = MaterialTheme.colorScheme.secondary)
                            }
                        }
                        UpdateStatus.READY_TO_INSTALL -> {
                            IconButton(onClick = { /* TODO: Open Done Modal */ }) {
                                Icon(Icons.Default.CloudDone, "Ready!", tint = Color(0xFF4CAF50))
                            }
                        }
                        UpdateStatus.IDLE -> { /* Nothing */ }
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        bottomBar = {
            ShortNavigationBar {
                ShortNavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { onTabChange(0) },
                    iconPosition = navIconPosition,
                    icon = {
                        Crossfade(targetState = selectedTab == 0, label = "VehiclesIconAnimation") { isSelected ->
                            Icon(if (isSelected) Icons.Filled.DirectionsCar else Icons.Outlined.DirectionsCar, "Vehicles")
                        }
                    },
                    label = { Text(stringResource(id = R.string.tab_vehicles)) }
                )
                ShortNavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { onTabChange(1) },
                    iconPosition = navIconPosition,
                    icon = {
                        Crossfade(targetState = selectedTab == 1, label = "EnginesIconAnimation") { isSelected ->
                            Icon(if (isSelected) Icons.Filled.Build else Icons.Outlined.Build, "Engines")
                        }
                    },
                    label = { Text(stringResource(id = R.string.tab_engines)) }
                )
                ShortNavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { onTabChange(2) },
                    iconPosition = navIconPosition,
                    icon = {
                        Crossfade(targetState = selectedTab == 2, label = "PlatformsIconAnimation") { isSelected ->
                            Icon(if (isSelected) Icons.Filled.AccountTree else Icons.Outlined.AccountTree, "Platforms")
                        }
                    },
                    label = { Text(stringResource(id = R.string.tab_platforms)) }
                )
                ShortNavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { onTabChange(3) },
                    iconPosition = navIconPosition,
                    icon = {
                        Crossfade(targetState = selectedTab == 3, label = "SettingsIconAnimation") { isSelected ->
                            Icon(if (isSelected) Icons.Filled.Settings else Icons.Outlined.Settings, "Settings")
                        }
                    },
                    label = { Text(stringResource(id = R.string.tab_settings)) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
        ) {
            when(selectedTab) {
                0 -> Text(stringResource(R.string.coming_soon_vehicles), modifier = Modifier.padding(16.dp))
                1 -> Text(stringResource(R.string.coming_soon_engines), modifier = Modifier.padding(16.dp))
                2 -> Text(stringResource(R.string.coming_soon_platforms), modifier = Modifier.padding(16.dp))
                3 -> dev.felima.motum.ui.screens.SettingsScreen(
                    currentTheme = currentTheme,
                    onThemeChange = onThemeChange
                )
            }
        }
    }
    if (showUpdateModal && updateStatus != UpdateStatus.IDLE) {
        UpdateModal(
            status = updateStatus,
            onStatusChange = { newStatus -> updateStatus = newStatus },
            onDismiss = { showUpdateModal = false }
        )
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
