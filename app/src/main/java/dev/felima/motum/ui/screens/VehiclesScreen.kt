package dev.felima.motum.ui.screens

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.felima.motum.R
import dev.felima.motum.data.local.entities.GenerationEntity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import dev.felima.motum.ui.viewmodels.VehiclesViewModel
import dev.felima.motum.utils.UnitConverter
import dev.felima.motum.utils.getStringFromJsonKey
import dev.felima.motum.utils.getUnitPrefs

data class Brand(val id: String, val name: String, val logoPath: String)
data class CarModel(val id: String, val name: String, val genCount: Int)

@Composable
fun VehiclesScreen(
    modifier: Modifier = Modifier,
    viewModel: VehiclesViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "brands",
        modifier = modifier.fillMaxSize(),
        enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(300)) },
        exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(300)) },
        popEnterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(300)) },
        popExitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(300)) }
    ) {
        composable("brands") {
            val brands by viewModel.brands.collectAsState()
            BrandsGrid(
                brands = brands,
                onBrandClick = { id -> navController.navigate("models/$id") }
            )
        }
        composable("models/{brandId}") { backStackEntry ->
            val brandId = backStackEntry.arguments?.getString("brandId") ?: ""

            LaunchedEffect(brandId) { viewModel.loadModels(brandId) }
            val models by viewModel.models.collectAsState()

            ModelsList(
                brandId = brandId,
                models = models,
                onBackClick = { navController.popBackStack() },
                onModelClick = { modelName -> navController.navigate("generations/$brandId/$modelName") }
            )
        }
        composable("generations/{brandId}/{modelId}") { backStackEntry ->
            val brandId = backStackEntry.arguments?.getString("brandId") ?: ""
            val modelId = backStackEntry.arguments?.getString("modelId") ?: ""

            LaunchedEffect(modelId) { viewModel.loadGenerations(brandId, modelId) }
            val generations by viewModel.generations.collectAsState()

            GenerationsList(
                generations = generations,
                onBackClick = { navController.popBackStack() },
                onGenerationClick = { genId -> navController.navigate("specs/$genId") }
            )
        }
        composable("specs/{genId}") { backStackEntry ->
            val genId = backStackEntry.arguments?.getString("genId") ?: ""

            LaunchedEffect(genId) { viewModel.loadSpecs(genId) }

            TechSpecsView(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() },
                onGenerationClick = { targetGenId ->
                    navController.navigate("specs/$targetGenId")
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandsGrid(brands: List<Brand>, onBrandClick: (String) -> Unit) {
    val context = LocalContext.current

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.screen_brands), fontWeight = FontWeight.Bold) },
                windowInsets = WindowInsets(0.dp)
            )
        }
    ) { padding ->
        if (brands.isEmpty()) {
            Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(id = R.string.error_db_empty), color = MaterialTheme.colorScheme.error)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 120.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(padding).fillMaxSize()
            ) {
                items(brands) { brand ->
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                            .clickable { onBrandClick(brand.id) },
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(12.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val logoResId = context.resources.getIdentifier(
                                brand.logoPath,
                                "drawable",
                                context.packageName
                            )

                            if (logoResId != 0) {
                                Icon(
                                    painter = painterResource(id = logoResId),
                                    contentDescription = stringResource(
                                        id = R.string.cd_brand_logo,
                                        brand.name
                                    ),
                                    modifier = Modifier.size(90.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Box(
                                    modifier = Modifier.size(64.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = brand.name.take(2).uppercase(),
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = brand.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelsList(brandId: String, models: List<CarModel>, onBackClick: () -> Unit, onModelClick: (String) -> Unit) {
    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            TopAppBar(
                title =  { Text(brandId.replaceFirstChar { it.uppercase() }, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(id = R.string.action_back))
                    }
                },
                windowInsets = WindowInsets(0.dp)
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            items(models) { model ->
                ElevatedCard(modifier = Modifier.fillMaxWidth().clickable { onModelClick(model.id) }) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(model.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(stringResource(id = R.string.label_generations, model.genCount), style = MaterialTheme.typography.bodyMedium)
                        }
                        Icon(Icons.Default.ChevronRight, stringResource(id = R.string.action_next))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenerationsList(generations: List<GenerationEntity>, onBackClick: () -> Unit, onGenerationClick: (String) -> Unit) {
    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            TopAppBar(
                title =  { Text(stringResource(id = R.string.screen_generations), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(id = R.string.action_back))
                    }
                },
                windowInsets = WindowInsets(0.dp)
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            if (generations.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text(stringResource(id = R.string.error_db_empty), color = MaterialTheme.colorScheme.error)
                    }
                }
            } else {
                items(generations) { gen ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth().clickable { onGenerationClick(gen.id) }) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DirectionsCar, "Car", tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(gen.display_name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                val endYear = gen.end_year?.toString() ?: stringResource(id = R.string.label_present)
                                Text("${gen.start_year} - $endYear", style = MaterialTheme.typography.bodyMedium)
                            }
                            Icon(Icons.Default.ChevronRight, stringResource(id = R.string.action_next))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TechSpecsView(viewModel: VehiclesViewModel, onBackClick: () -> Unit, onGenerationClick: (String) -> Unit) {
    val trims by viewModel.trims.collectAsState()
    val platform by viewModel.currentPlatform.collectAsState()
    val engine by viewModel.currentEngine.collectAsState()
    val generation by viewModel.currentGeneration.collectAsState()
    val predecessorGen by viewModel.predecessorGeneration.collectAsState()
    val successorGen by viewModel.successorGeneration.collectAsState()

    if (trims.isEmpty() || engine == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(id = R.string.error_db_empty), color = MaterialTheme.colorScheme.error)
        }
        return
    }

    var selectedTrim by remember(trims) { mutableStateOf(trims.first()) }
    var expandedTrimDropdown by remember { mutableStateOf(false) }
    var expandedEngineDropdown by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val units = remember { context.getUnitPrefs() }

    val brandName = generation?.brand_id?.replaceFirstChar { it.uppercase() } ?: ""
    val modelName = generation?.model ?: ""
    val genName = generation?.display_name ?: ""

    val fullVehicleName = listOf(brandName, modelName, genName, selectedTrim.trim_name)
        .filter { it.isNotBlank() }
        .joinToString(" ")

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.screen_tech_specs), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(id = R.string.action_back))
                    }
                },
                windowInsets = WindowInsets(0.dp)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Adaptive(minSize = 340.dp),
                contentPadding = PaddingValues(16.dp),
                verticalItemSpacing = 16.dp,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(span = StaggeredGridItemSpan.FullLine) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.DirectionsCar,
                                    contentDescription = stringResource(id = R.string.cd_car_placeholder),
                                    modifier = Modifier.size(64.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    stringResource(id = R.string.placeholder_image_carousel),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = fullVehicleName,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                stringResource(id = R.string.label_production, selectedTrim.year.toString()),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ExposedDropdownMenuBox(
                                expanded = expandedTrimDropdown, onExpandedChange = { expandedTrimDropdown = it },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = selectedTrim.trim_name, onValueChange = {}, readOnly = true,
                                    label = { Text(stringResource(id = R.string.label_trim)) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTrimDropdown) },
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(expanded = expandedTrimDropdown, onDismissRequest = { expandedTrimDropdown = false }) {
                                    trims.forEach { trim ->
                                        DropdownMenuItem(
                                            text = { Text(trim.trim_name) },
                                            onClick = {
                                                selectedTrim = trim
                                                viewModel.loadEngineForTrim(trim.engine_id)
                                                expandedTrimDropdown = false
                                            }
                                        )
                                    }
                                }
                            }

                            ExposedDropdownMenuBox(
                                expanded = expandedEngineDropdown, onExpandedChange = { expandedEngineDropdown = it },
                                modifier = Modifier.weight(1f)
                            ) {
                                val engineDisplayName = engine?.family_id?.substringAfter("_")?.uppercase()
                                    ?: stringResource(id = R.string.state_loading)

                                OutlinedTextField(
                                    value = engineDisplayName,
                                    onValueChange = {}, readOnly = true, enabled = false,
                                    label = { Text(stringResource(id = R.string.label_engine)) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEngineDropdown) },
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(expanded = expandedEngineDropdown, onDismissRequest = { expandedEngineDropdown = false }) {
                                    DropdownMenuItem(
                                        text = { Text(engineDisplayName) },
                                        onClick = { expandedEngineDropdown = false }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    SpecCard(title = stringResource(id = R.string.card_engine_mechanics)) {
                        engine?.let { eng ->
                            val displayFamily = eng.family_id.substringAfter("_").uppercase()
                            SpecRow(label = stringResource(id = R.string.spec_engine_family), value = displayFamily)

                            val engCylinders = eng.cylinders ?: 0
                            val translatedLayout = context.getStringFromJsonKey(eng.layout_geometry)
                            val formattedLayout = if (engCylinders > 0) {
                                if (eng.layout_geometry == "v" || eng.layout_geometry == "w") "$translatedLayout$engCylinders"
                                else "$translatedLayout $engCylinders"
                            } else translatedLayout

                            val valves = eng.valves_per_cylinder
                            val train = eng.valvetrain
                            val vStr = valves?.let { "${it}v" } ?: ""
                            val tStr = train?.let { context.getStringFromJsonKey(it) } ?: ""
                            val sep = if (vStr.isNotBlank() && tStr.isNotBlank()) " " else ""

                            SpecRow(label = stringResource(id = R.string.spec_layout), value = "$formattedLayout - $vStr$sep$tStr")
                            SpecRow(label = stringResource(id = R.string.spec_displacement), value = UnitConverter.formatDisplacement(eng.displacement_cc, units.displacement))

                            val unitVolume = if (engCylinders > 0) eng.displacement_cc / engCylinders.toFloat() else 0f
                            if (unitVolume > 0f) {
                                SpecRow(label = stringResource(id = R.string.spec_unit_volume), value = UnitConverter.formatUnitVolume(unitVolume, units.displacement))
                            }

                            if (eng.bore_mm != null && eng.stroke_mm != null) {
                                SpecRow(label = stringResource(id = R.string.spec_bore_stroke), value = UnitConverter.formatBoreStroke(eng.bore_mm, eng.stroke_mm, units.dimensions))
                            }

                            eng.compression_ratio?.let {
                                SpecRow(label = stringResource(id = R.string.spec_compression), value = "$it:1")
                            }

                            eng.camshaft_drive?.let {
                                SpecRow(label = stringResource(id = R.string.spec_camshaft_drive), value = context.getStringFromJsonKey(it))
                            }
                            eng.tappets?.let {
                                SpecRow(label = stringResource(id = R.string.spec_tappets), value = context.getStringFromJsonKey(it))
                            }
                            eng.aspiration?.let {
                                SpecRow(label = stringResource(id = R.string.spec_aspiration), value = context.getStringFromJsonKey(it))
                            }
                            eng.fuel_system?.let {
                                SpecRow(label = stringResource(id = R.string.spec_fuel_system), value = context.getStringFromJsonKey(it))
                            }
                        }
                    }
                }

                item {
                    engine?.performance?.let { perf ->
                        val hasPower = perf.power_kw_ethanol != null || perf.power_kw_gasoline != null || perf.power_kw_diesel != null
                        val hasTorque = perf.torque_nm_ethanol != null || perf.torque_nm_gasoline != null || perf.torque_nm_diesel != null

                        if (hasPower || hasTorque) {
                            SpecCard(title = stringResource(id = R.string.card_engine_output)) {
                                perf.power_kw_ethanol?.let { p ->
                                    val rpm = perf.power_rpm_ethanol?.let { " @ $it rpm" } ?: ""
                                    SpecRow(label = stringResource(id = R.string.spec_power_eth), value = "${UnitConverter.formatPower(p, units.power)}$rpm")
                                }
                                perf.power_kw_gasoline?.let { p ->
                                    val rpm = perf.power_rpm_gasoline?.let { " @ $it rpm" } ?: ""
                                    SpecRow(label = stringResource(id = R.string.spec_power_gas), value = "${UnitConverter.formatPower(p, units.power)}$rpm")
                                }

                                if (hasPower && hasTorque) Spacer(modifier = Modifier.height(8.dp))

                                perf.torque_nm_ethanol?.let { t ->
                                    val rpm = perf.torque_rpm_ethanol?.let { " @ $it rpm" } ?: ""
                                    SpecRow(label = stringResource(id = R.string.spec_torque_eth), value = "${UnitConverter.formatTorque(t, units.torque)}$rpm")
                                }
                                perf.torque_nm_gasoline?.let { t ->
                                    val rpm = perf.torque_rpm_gasoline?.let { " @ $it rpm" } ?: ""
                                    SpecRow(label = stringResource(id = R.string.spec_torque_gas), value = "${UnitConverter.formatTorque(t, units.torque)}$rpm")
                                }
                            }
                        }
                    }
                }

                val hasPerfData = selectedTrim.performance.acceleration_0_100_s != null || selectedTrim.performance.top_speed_kmh != null
                if (hasPerfData) {
                    item {
                        SpecCard(title = stringResource(id = R.string.card_vehicle_performance)) {
                            selectedTrim.performance.acceleration_0_100_s?.let { accel ->
                                val accelLabel = if (units.speed == "mph") {
                                    stringResource(id = R.string.spec_0_60)
                                } else {
                                    stringResource(id = R.string.spec_0_100)
                                }
                                SpecRow(label = accelLabel, value = UnitConverter.formatAcceleration(accel, units.speed))
                            }
                            selectedTrim.performance.top_speed_kmh?.let {
                                SpecRow(label = stringResource(id = R.string.spec_top_speed), value = UnitConverter.formatSpeed(it, units.speed))
                            }
                        }
                    }
                }

                item {
                    SpecCard(title = stringResource(id = R.string.card_transmission_drivetrain)) {
                        SpecRow(label = stringResource(id = R.string.spec_trans_type), value = context.getStringFromJsonKey(selectedTrim.transmission.type))
                        SpecRow(label = stringResource(id = R.string.spec_traction), value = context.getStringFromJsonKey(selectedTrim.transmission.traction))
                        SpecRow(label = stringResource(id = R.string.spec_gears), value = selectedTrim.transmission.gears.toString())

                        val pos = selectedTrim.engine_layout.position
                        val align = selectedTrim.engine_layout.alignment
                        if (pos != null && align != null) {
                            SpecRow(label = stringResource(id = R.string.spec_engine_position), value = "${context.getStringFromJsonKey(pos)} - ${context.getStringFromJsonKey(align)}")
                        }
                    }
                }

                item {
                    SpecCard(title = stringResource(id = R.string.card_dimensions_capacities)) {
                        val platformName = platform?.name ?: stringResource(id = R.string.state_loading)
                        SpecRow(label = stringResource(id = R.string.spec_platform), value = platformName)

                        SpecRow(label = stringResource(id = R.string.spec_length_width), value = UnitConverter.formatLengthWidth(selectedTrim.dimensions.length_mm, selectedTrim.dimensions.width_mm, units.dimensions))
                        SpecRow(label = stringResource(id = R.string.spec_height), value = UnitConverter.formatDimension(selectedTrim.dimensions.height_mm, units.dimensions))

                        if (selectedTrim.dimensions.wheelbase_mm > 0) {
                            SpecRow(label = stringResource(id = R.string.spec_wheelbase), value = UnitConverter.formatDimension(selectedTrim.dimensions.wheelbase_mm, units.dimensions))
                        }
                        if (selectedTrim.dimensions.weight_kg > 0) {
                            SpecRow(label = stringResource(id = R.string.spec_weight), value = UnitConverter.formatWeight(selectedTrim.dimensions.weight_kg, units.weight))
                        }
                        if (selectedTrim.dimensions.boot_capacity_l > 0) {
                            SpecRow(label = stringResource(id = R.string.spec_boot_capacity), value = UnitConverter.formatVolume(selectedTrim.dimensions.boot_capacity_l, units.volume))
                        }
                        if (selectedTrim.dimensions.fuel_tank_l > 0) {
                            SpecRow(label = stringResource(id = R.string.spec_fuel_tank), value = UnitConverter.formatVolume(selectedTrim.dimensions.fuel_tank_l, units.volume))
                        }
                    }
                }

                val chas = selectedTrim.chassis
                val hasChassisData = chas.steering_assist != null || chas.suspension_front != null || chas.suspension_rear != null
                if (hasChassisData) {
                    item {
                        SpecCard(title = stringResource(id = R.string.card_chassis)) {
                            chas.steering_assist?.let { assistKey ->
                                val displayValue = if (assistKey == "none") {
                                    stringResource(id = R.string.val_no)
                                } else {
                                    context.getStringFromJsonKey(assistKey)
                                }
                                SpecRow(label = stringResource(id = R.string.spec_steering_assist), value = displayValue)
                            }
                            chas.suspension_front?.let {
                                SpecRow(label = stringResource(id = R.string.spec_suspension_front), value = context.getStringFromJsonKey(it))
                            }
                            chas.suspension_rear?.let {
                                SpecRow(label = stringResource(id = R.string.spec_suspension_rear), value = context.getStringFromJsonKey(it))
                            }
                        }
                    }
                }

                val perf = selectedTrim.performance
                val auto = selectedTrim.autonomy
                val hasUrbanFlex = perf.consumption_urban_ethanol_kml != null || perf.consumption_urban_gasoline_kml != null
                val hasRoadFlex = perf.consumption_road_ethanol_kml != null || perf.consumption_road_gasoline_kml != null
                val hasAutoFlex = auto.urban_ethanol_km != null || auto.urban_gasoline_km != null || auto.road_ethanol_km != null || auto.road_gasoline_km != null

                if (hasUrbanFlex || hasRoadFlex || hasAutoFlex) {
                    item {
                        SpecCard(title = stringResource(id = R.string.card_autonomy_economy)) {
                            if (hasUrbanFlex) {
                                SpecRow(
                                    label = stringResource(id = R.string.spec_urban_flex),
                                    value = UnitConverter.formatEconomyPair(perf.consumption_urban_ethanol_kml, perf.consumption_urban_gasoline_kml, units.economy)
                                )
                            }
                            if (hasRoadFlex) {
                                SpecRow(
                                    label = stringResource(id = R.string.spec_road_flex),
                                    value = UnitConverter.formatEconomyPair(perf.consumption_road_ethanol_kml, perf.consumption_road_gasoline_kml, units.economy)
                                )
                            }

                            if ((hasUrbanFlex || hasRoadFlex) && hasAutoFlex) Spacer(modifier = Modifier.height(8.dp))

                            if (hasAutoFlex) {
                                val urbanLabel = stringResource(id = R.string.label_urban)
                                val roadLabel = stringResource(id = R.string.label_road)
                                val urbanRange = UnitConverter.formatDistancePair(auto.urban_ethanol_km, auto.urban_gasoline_km, units.distance)
                                val roadRange = UnitConverter.formatDistancePair(auto.road_ethanol_km, auto.road_gasoline_km, units.distance)

                                SpecRow(label = stringResource(id = R.string.spec_total_range_flex), value = "$urbanRange $urbanLabel\n$roadRange $roadLabel")
                            }
                        }
                    }
                }

                val predecessorId = generation?.lineage?.predecessor_id
                val successorId = generation?.lineage?.successor_id
                if (predecessorId != null || successorId != null) {
                    item {
                        SpecCard(title = stringResource(id = R.string.card_lineage)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (predecessorId != null) {
                                    LineageVehicleCard(
                                        roleLabel = stringResource(id = R.string.lineage_predecessor),
                                        rawId = predecessorId,
                                        entity = predecessorGen?.takeIf { it.id == predecessorId },
                                        isPredecessor = true,
                                        onClick = { onGenerationClick(predecessorId) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                }
                                if (successorId != null) {
                                    LineageVehicleCard(
                                        roleLabel = stringResource(id = R.string.lineage_successor),
                                        rawId = successorId,
                                        entity = successorGen?.takeIf { it.id == successorId },
                                        isPredecessor = false,
                                        onClick = { onGenerationClick(successorId) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    SpecCard(title = stringResource(id = R.string.card_sources)) {
                        val uriHandler = LocalUriHandler.current
                        selectedTrim.sources?.let { sourcesMap ->
                            if (sourcesMap.isNotEmpty()) {
                                for ((sourceName, url) in sourcesMap.entries) {
                                    OutlinedButton(
                                        onClick = { uriHandler.openUri(url) },
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                    ) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text(text = sourceName)
                                            Icon(
                                                Icons.Default.ChevronRight,
                                                contentDescription = stringResource(id = R.string.cd_open_link),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = stringResource(id = R.string.msg_no_sources),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } ?: Text(
                            text = stringResource(id = R.string.msg_no_sources),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SpecCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            content()
        }
    }
}

@Composable
fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f, fill = false), textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
}

@SuppressLint("DiscouragedApi")
@Composable
fun LineageVehicleCard(
    roleLabel: String,
    rawId: String,
    entity: GenerationEntity?,
    isPredecessor: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val isAvailable = entity != null

    val fallbackTitle = remember(rawId) {
        rawId.split("_")
            .drop(1)
            .joinToString(" ") { part ->
                if (part.length <= 3 && part.any { it.isDigit() }) part.uppercase()
                else part.replaceFirstChar { it.uppercase() }
            }
            .ifBlank { rawId }
    }

    val title = if (entity != null) "${entity.model} ${entity.display_name}" else fallbackTitle
    val subtitle = if (entity != null) {
        val endYear = entity.end_year?.toString() ?: stringResource(id = R.string.label_present)
        "${entity.start_year} - $endYear"
    } else {
        stringResource(id = R.string.lineage_coming_soon)
    }

    val thumbResId = remember(rawId) {
        resources.getIdentifier(
            "img_${rawId.lowercase()}",
            "drawable",
            context.packageName
        )
    }

    val roleColor = if (isAvailable) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    OutlinedCard(
        onClick = onClick,
        enabled = isAvailable,
        modifier = modifier.semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (isPredecessor) {
                    Arrangement.spacedBy(4.dp, Alignment.Start)
                } else {
                    Arrangement.spacedBy(4.dp, Alignment.End)
                }
            ) {
                if (isPredecessor) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = roleColor
                    )
                }
                Text(
                    text = roleLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = roleColor,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!isPredecessor) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = roleColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (thumbResId != 0) {
                    Image(
                        painter = painterResource(id = thumbResId),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = null,
                        modifier = Modifier.size(36.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isAvailable) 1f else 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}