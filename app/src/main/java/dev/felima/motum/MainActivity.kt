package dev.felima.motum

import androidx.core.content.edit
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.NavigationItemIconPosition
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import dev.felima.motum.data.local.MotumDatabase
import dev.felima.motum.data.remote.MotumNetwork
import dev.felima.motum.data.repository.MotumRepository
import dev.felima.motum.ui.components.UpdateModal
import dev.felima.motum.ui.theme.MotumTheme
import dev.felima.motum.ui.viewmodels.MotumViewModel
import dev.felima.motum.ui.viewmodels.VehiclesViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = MotumDatabase.getDatabase(this)
        val repository = MotumRepository(
            api = MotumNetwork.api,
            database = database,
            context = this
        )

        val viewModel = MotumViewModel(repository)

        val vehiclesViewModel = VehiclesViewModel(repository)

        setContent {
            val prefs = getSharedPreferences("motum_prefs", Context.MODE_PRIVATE)

            var themePref by remember { mutableIntStateOf(prefs.getInt("selected_theme", 0)) }
            var currentTab by rememberSaveable { mutableIntStateOf(0) }

            val isSystemDark = isSystemInDarkTheme()
            val useDarkTheme = when (themePref) {
                1 -> false
                2 -> true
                else -> isSystemDark
            }
            val themeTransitionSpec = remember { MotionScheme.expressive().slowEffectsSpec<Float>() }

            Crossfade(
                targetState = useDarkTheme,
                animationSpec = themeTransitionSpec,
                label = "ThemeTransition"
            ) { animatedDarkTheme ->
                MotumTheme(darkTheme = animatedDarkTheme) {
                    MotumMainScreen(
                        currentTheme = themePref,
                        selectedTab = currentTab,
                        onTabChange = { currentTab = it },
                        onThemeChange = { newTheme ->
                            themePref = newTheme
                            prefs.edit { putInt("selected_theme", newTheme) }
                        },
                        viewModel = viewModel,
                        vehiclesViewModel = vehiclesViewModel
                    )
                }
            }
        }
    }
}

enum class UpdateStatus {
    IDLE, AVAILABLE, INCOMPATIBLE, DOWNLOADING, READY_TO_INSTALL, FAILED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotumMainScreen(
    currentTheme: Int,
    selectedTab: Int,
    onTabChange: (Int) -> Unit,
    onThemeChange: (Int) -> Unit,
    viewModel: MotumViewModel?,
    vehiclesViewModel: VehiclesViewModel?
) {
    val motionScheme = MaterialTheme.motionScheme
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val screenHeight = configuration.screenHeightDp

    val isLandscapePhone = screenWidth >= 600 && screenHeight < 480
    val isTabletOrFoldable = screenWidth >= 600 && screenHeight >= 480

    val showNavRail = isTabletOrFoldable

    // In portrait, use Top icon position (default). In landscape phone, use Start.
    val navIconPosition = if (isLandscapePhone) {
        NavigationItemIconPosition.Start
    } else {
        NavigationItemIconPosition.Top
    }

    var showUpdateModal by remember { mutableStateOf(false) }
    var updateStatus by remember { mutableStateOf(UpdateStatus.IDLE) }

    val downloadProgress by viewModel?.downloadProgress?.collectAsState(initial = 0f) ?: remember { mutableFloatStateOf(0f) }
    val currentStageId by viewModel?.currentStage?.collectAsState(initial = R.string.updater_stage_connecting) ?: remember { mutableIntStateOf(R.string.updater_stage_connecting) }
    val updateInfo by viewModel?.updateInfo?.collectAsState() ?: remember { mutableStateOf(null) }

    val updateError by viewModel?.updateError?.collectAsState() ?: remember { mutableStateOf(null) }

    val isSchemaIncompatible by viewModel?.isSchemaIncompatible?.collectAsState()
        ?: remember { mutableStateOf(false) }

    LaunchedEffect(updateInfo, isSchemaIncompatible) {
        val targetStatus = if (isSchemaIncompatible) UpdateStatus.INCOMPATIBLE else UpdateStatus.AVAILABLE
        if (updateInfo != null && viewModel?.hasAutoOpened == false) {
            updateStatus = targetStatus
            showUpdateModal = true
            viewModel.hasAutoOpened = true
        } else if (updateInfo != null && viewModel?.hasAutoOpened == true && updateStatus == UpdateStatus.IDLE) {
            updateStatus = targetStatus
        }
    }

    LaunchedEffect(updateError) {
        if (updateError != null) {
            updateStatus = UpdateStatus.FAILED
        }
    }

    LaunchedEffect(Unit) {
        viewModel?.checkForUpdates()
    }

    LaunchedEffect(updateInfo) {
        if (updateInfo != null && viewModel?.hasAutoOpened == false) {
            updateStatus = UpdateStatus.AVAILABLE
            showUpdateModal = true
            viewModel.hasAutoOpened = true
        } else if (updateInfo != null && viewModel?.hasAutoOpened == true && updateStatus == UpdateStatus.IDLE) {
            updateStatus = UpdateStatus.AVAILABLE
        }
    }

    val railState = rememberWideNavigationRailState()
    val scope = rememberCoroutineScope()

    Row(modifier = Modifier.fillMaxSize()) {
        if (showNavRail) {
            val railExpanded = railState.currentValue == WideNavigationRailValue.Expanded

            WideNavigationRail(
                state = railState,
                colors = WideNavigationRailDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                header = {
                    IconButton(
                        onClick = { scope.launch { railState.toggle() } },
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(top = 12.dp, bottom = 12.dp, start = 24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Toggle Menu",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            ) {

                Spacer(modifier = Modifier.weight(1f))

                WideNavigationRailItem(
                    selected = selectedTab == 0,
                    onClick = { onTabChange(0) },
                    railExpanded = railExpanded,
                    icon = {
                        Icon(
                            if (selectedTab == 0) Icons.Filled.DirectionsCar else Icons.Outlined.DirectionsCar,
                            "Vehicles"
                        )
                    },
                    label = { Text(stringResource(id = R.string.tab_vehicles)) }
                )
                WideNavigationRailItem(
                    selected = selectedTab == 1,
                    onClick = { onTabChange(1) },
                    railExpanded = railExpanded,
                    icon = {
                        Icon(
                            if (selectedTab == 1) Icons.Filled.Build else Icons.Outlined.Build,
                            "Engines"
                        )
                    },
                    label = { Text(stringResource(id = R.string.tab_engines)) }
                )
                WideNavigationRailItem(
                    selected = selectedTab == 2,
                    onClick = { onTabChange(2) },
                    railExpanded = railExpanded,
                    icon = {
                        Icon(
                            if (selectedTab == 2) Icons.Filled.AccountTree else Icons.Outlined.AccountTree,
                            "Platforms"
                        )
                    },
                    label = { Text(stringResource(id = R.string.tab_platforms)) }
                )
                WideNavigationRailItem(
                    selected = selectedTab == 3,
                    onClick = { onTabChange(3) },
                    railExpanded = railExpanded,
                    icon = {
                        Icon(
                            if (selectedTab == 3) Icons.Filled.Settings else Icons.Outlined.Settings,
                            "Settings"
                        )
                    },
                    label = { Text(stringResource(id = R.string.tab_settings)) }
                )
                Spacer(modifier = Modifier.weight(1f))
            }
            VerticalDivider(
                color = MaterialTheme.colorScheme.surfaceVariant,
                thickness = 1.dp
            )
        }
        Scaffold(
            modifier = Modifier.weight(1f),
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
                        if (updateInfo != null) {
                            when (updateStatus) {
                                UpdateStatus.AVAILABLE -> {
                                    IconButton(onClick = { showUpdateModal = true }) {
                                        Icon(Icons.Default.CloudDownload, "Update", tint = MaterialTheme.colorScheme.tertiary)
                                    }
                                }
                                UpdateStatus.INCOMPATIBLE -> {
                                    IconButton(onClick = { showUpdateModal = true }) {
                                        Icon(Icons.Default.WarningAmber, "App update required", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                UpdateStatus.DOWNLOADING -> {
                                    IconButton(onClick = { showUpdateModal = true }) {
                                        Icon(Icons.Default.Sync, "Downloading", tint = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                                UpdateStatus.READY_TO_INSTALL -> {
                                    IconButton(onClick = { showUpdateModal = true }) {
                                        Icon(Icons.Default.CloudDone, "Ready", tint = Color(0xFF4CAF50))
                                    }
                                }
                                UpdateStatus.FAILED -> {
                                    IconButton(onClick = { showUpdateModal = true }) {
                                        Icon(Icons.Default.ErrorOutline, "Failed", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                UpdateStatus.IDLE -> {}
                            }
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                )
            },
            bottomBar = {
                if (!showNavRail) {
                    ShortNavigationBar {
                        ShortNavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { onTabChange(0) },
                            iconPosition = navIconPosition,
                            icon = {
                                Crossfade(
                                    targetState = selectedTab == 0,
                                    animationSpec = motionScheme.fastEffectsSpec(),
                                    label = "VehiclesIconAnimation"
                                ) { isSelected ->
                                    Icon(
                                        if (isSelected) Icons.Filled.DirectionsCar else Icons.Outlined.DirectionsCar,
                                        "Vehicles"
                                    )
                                }
                            },
                            label = { Text(stringResource(id = R.string.tab_vehicles)) }
                        )
                        ShortNavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { onTabChange(1) },
                            iconPosition = navIconPosition,
                            icon = {
                                Crossfade(
                                    targetState = selectedTab == 1,
                                    animationSpec = motionScheme.fastEffectsSpec(),
                                    label = "EnginesIconAnimation"
                                ) { isSelected ->
                                    Icon(
                                        if (isSelected) Icons.Filled.Build else Icons.Outlined.Build,
                                        "Engines"
                                    )
                                }
                            },
                            label = { Text(stringResource(id = R.string.tab_engines)) }
                        )
                        ShortNavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = { onTabChange(2) },
                            iconPosition = navIconPosition,
                            icon = {
                                Crossfade(
                                    targetState = selectedTab == 2,
                                    animationSpec = motionScheme.fastEffectsSpec(),
                                    label = "PlatformsIconAnimation"
                                ) { isSelected ->
                                    Icon(
                                        if (isSelected) Icons.Filled.AccountTree else Icons.Outlined.AccountTree,
                                        "Platforms"
                                    )
                                }
                            },
                            label = { Text(stringResource(id = R.string.tab_platforms)) }
                        )
                        ShortNavigationBarItem(
                            selected = selectedTab == 3,
                            onClick = { onTabChange(3) },
                            iconPosition = navIconPosition,
                            icon = {
                                Crossfade(
                                    targetState = selectedTab == 3,
                                    animationSpec = motionScheme.fastEffectsSpec(),
                                    label = "SettingsIconAnimation"
                                ) { isSelected ->
                                    Icon(
                                        if (isSelected) Icons.Filled.Settings else Icons.Outlined.Settings,
                                        "Settings"
                                    )
                                }
                            },
                            label = { Text(stringResource(id = R.string.tab_settings)) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
            ) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        (fadeIn(motionScheme.defaultEffectsSpec()) +
                                scaleIn(initialScale = 0.96f, animationSpec = motionScheme.defaultSpatialSpec()))
                            .togetherWith(fadeOut(motionScheme.fastEffectsSpec()))
                    },
                    label = "MainTabTransition"
                ) { tab ->
                    when (tab) {
                        0 -> dev.felima.motum.ui.screens.VehiclesScreen(viewModel = vehiclesViewModel!!)

                        1 -> Text(
                            stringResource(R.string.coming_soon_engines),
                            modifier = Modifier.padding(16.dp)
                        )

                        2 -> Text(
                            stringResource(R.string.coming_soon_platforms),
                            modifier = Modifier.padding(16.dp)
                        )

                        3 -> dev.felima.motum.ui.screens.SettingsScreen(
                            currentTheme = currentTheme,
                            onThemeChange = onThemeChange
                        )
                    }
                }
            }
        }
        if (showUpdateModal && updateStatus != UpdateStatus.IDLE) {
            UpdateModal(
                status = updateStatus,
                progress = downloadProgress,
                currentStage = stringResource(id = currentStageId),
                versionInfo = updateInfo,
                onStatusChange = { newStatus ->
                    updateStatus = newStatus

                    if (newStatus == UpdateStatus.DOWNLOADING) {
                        viewModel?.startUpdate()
                    }
                },
                onDismiss = {
                    showUpdateModal = false

                    if (downloadProgress >= 1.0f) {
                        viewModel?.resetUpdateState()
                        updateStatus = UpdateStatus.IDLE
                    }
                }
            )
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
            onThemeChange = {},
            viewModel = null,
            vehiclesViewModel = null
        )
    }
}