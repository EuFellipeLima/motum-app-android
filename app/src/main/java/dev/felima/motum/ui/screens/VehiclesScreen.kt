package dev.felima.motum.ui.screens

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.felima.motum.R
import dev.felima.motum.utils.getStringFromJsonKey
import java.util.Locale

data class Brand(val id: String, val name: String, val logoPath: String)
data class CarModel(val id: String, val name: String, val genCount: Int)
data class Generation(val id: String, val name: String, val years: String)

@Composable
fun VehiclesScreen(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "brands",
        modifier = modifier.fillMaxSize(),
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(300))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(300))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(300))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(300))
        }
    ) {
        composable("brands") {
            BrandsGrid(
                onBrandClick = { id -> navController.navigate("models/$id") }
            )
        }
        composable("models/{brandId}") { backStackEntry ->
            val brandId = backStackEntry.arguments?.getString("brandId") ?: ""
            ModelsList(
                brandId = brandId,
                onBackClick = { navController.popBackStack() },
                onModelClick = { id -> navController.navigate("generations/$id") }
            )
        }
        composable("generations/{modelId}") { backStackEntry ->
            val modelId = backStackEntry.arguments?.getString("modelId") ?: ""
            GenerationsList(
                modelId = modelId,
                onBackClick = { navController.popBackStack() },
                onGenerationClick = { genId -> navController.navigate("specs/$genId") }
            )
        }
        composable("specs/{genId}") { backStackEntry ->
            val genId = backStackEntry.arguments?.getString("genId") ?: ""
            TechSpecsView(
                genId = genId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandsGrid(onBrandClick: (String) -> Unit) {
    val brands = listOf(
        Brand("volkswagen", "Volkswagen", "vw.svg"),
        Brand("chevrolet", "Chevrolet", "chevrolet.svg"),
        Brand("fiat", "Fiat", "fiat.svg")
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.screen_brands), fontWeight = FontWeight.Bold) },
                windowInsets = WindowInsets(0.dp)
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 120.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            items(brands) { brand ->
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f).clickable { onBrandClick(brand.id) },
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = brand.name.take(2).uppercase(),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelsList(brandId: String, onBackClick: () -> Unit, onModelClick: (String) -> Unit) {
    val models = listOf(CarModel("vw_gol", "Gol", 2), CarModel("vw_golf", "Golf", 1))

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
fun GenerationsList(modelId: String, onBackClick: () -> Unit, onGenerationClick: (String) -> Unit) {

    val generations = listOf(Generation("vw_gol_g4", "Generation 4 (G4)", "2006 - 2014"))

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
            items(generations) { gen ->
                ElevatedCard(modifier = Modifier.fillMaxWidth().clickable { onGenerationClick(gen.id) }) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DirectionsCar, "Car", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(gen.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(gen.years, style = MaterialTheme.typography.bodyMedium)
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
fun TechSpecsView(genId: String, onBackClick: () -> Unit) {

    val brandName = "Volkswagen"
    val modelName = "Gol"
    val genName = "G4"
    val prodYears = "2006 - 2014"

    val availableTrims = listOf(
        TrimMock("vw_gol_g4_plus_10", "Plus", listOf("vw_ea111_10_bwn")),
        TrimMock("vw_gol_g4_city_10", "City", listOf("vw_ea111_10_bwn"))
    )

    val trimData = TrimDataMock(
        transmissionType = "manual",
        transmissionTraction = "fwd",
        transmissionGears = 5,
        layoutAlignment = "longitudinal",
        layoutPosition = "front",
        platformName = "AB9",
        lengthMm = 3931, widthMm = 1651, heightMm = 1414, wheelbaseMm = 2468,
        weightKg = 961, bootCapacityL = 285, fuelTankL = 51,
        steeringAssist = "no",
        suspensionFront = "susp_indep_macpherson", suspensionRear = "susp_torsion_beam",
        topSpeedKmh = 168, acceleration = 12.6,
        consumptionUrbanEth = 7.4, consumptionRoadEth = 9.6,
        consumptionUrbanGas = 10.8, consumptionRoadGas = 14.1,
        autonomyUrbanEth = 377, autonomyRoadEth = 490,
        autonomyUrbanGas = 551, autonomyRoadGas = 719,
        sources = mapOf(
            "Ficha Completa" to "https://www.fichacompleta.com.br/carros/volkswagen/gol-plus-1-0-2006",
            "CarrosnaWeb" to "https://www.carrosnaweb.com.br/fichadetalhe.asp?codigo=15345"
        )
    )

    val engineData = EngineDataMock(
        name = "1.0 8V BNW (EA111)", family = "EA111", layout = "inline", cylinders = 4, displacement = 999,
        boreMm = 67.1, strokeMm = 70.6, valves = 2, valvetrain = "sohc", camshaftDrive = "timing_belt",
        aspiration = "naturally_aspirated", fuelSystem = "multipoint_injection", compressionRatio = 10.8, tappets = "hydraulic",
        powerEthanol = 52.22, powerRpmEthanol = 5750, torqueEthanol = 95.12, torqueRpmEthanol = 4250,
        powerGasoline = 50.01, powerRpmGasoline = 5750, torqueGasoline = 92.18, torqueRpmGasoline = 4250
    )

    var selectedTrim by remember { mutableStateOf(availableTrims.find { it.name == "Plus" } ?: availableTrims.first()) }
    var selectedEngineId by remember { mutableStateOf(selectedTrim.availableEngineIds.first()) }

    var expandedTrimDropdown by remember { mutableStateOf(false) }
    var expandedEngineDropdown by remember { mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current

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
                                    Icons.Default.DirectionsCar, "Car placeholder",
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
                                text = "$brandName $modelName $genName ${selectedTrim.name}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                stringResource(id = R.string.label_production, prodYears),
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
                                    value = selectedTrim.name, onValueChange = {}, readOnly = true,
                                    label = { Text(stringResource(id = R.string.label_trim)) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTrimDropdown) },
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(expanded = expandedTrimDropdown, onDismissRequest = { expandedTrimDropdown = false }) {
                                    availableTrims.forEach { trim ->
                                        DropdownMenuItem(
                                            text = { Text(trim.name) },
                                            onClick = {
                                                selectedTrim = trim
                                                selectedEngineId = trim.availableEngineIds.first()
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
                                OutlinedTextField(
                                    value = engineData.name, onValueChange = {}, readOnly = true,
                                    label = { Text(stringResource(id = R.string.label_engine)) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEngineDropdown) },
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(expanded = expandedEngineDropdown, onDismissRequest = { expandedEngineDropdown = false }) {
                                    selectedTrim.availableEngineIds.forEach { engineId ->
                                        DropdownMenuItem(
                                            text = { Text(engineData.name) },
                                            onClick = { selectedEngineId = engineId; expandedEngineDropdown = false }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    SpecCard(title = stringResource(id = R.string.card_engine_mechanics)) {
                        val translatedLayout = context.getStringFromJsonKey(engineData.layout)
                        val formattedLayout = if (engineData.cylinders > 0) {
                            if (engineData.layout == "v" || engineData.layout == "w") "$translatedLayout${engineData.cylinders}"
                            else "$translatedLayout ${engineData.cylinders}"
                        } else translatedLayout

                        val unitVolume = if (engineData.cylinders > 0) engineData.displacement / engineData.cylinders.toFloat() else 0f

                        SpecRow(label = stringResource(id = R.string.spec_engine_family), value = engineData.family)
                        SpecRow(label = stringResource(id = R.string.spec_layout), value = "$formattedLayout - ${engineData.valves}v ${context.getStringFromJsonKey(engineData.valvetrain)}")
                        SpecRow(label = stringResource(id = R.string.spec_displacement), value = "${engineData.displacement} cm³")
                        if (unitVolume > 0f) {
                            SpecRow(label = stringResource(id = R.string.spec_unit_volume), value = "${String.format(Locale.US, "%.1f", unitVolume)} cm³/cyl")
                        }
                        SpecRow(label = stringResource(id = R.string.spec_bore_stroke), value = "${engineData.boreMm} x ${engineData.strokeMm} mm")
                        SpecRow(label = stringResource(id = R.string.spec_compression), value = "${engineData.compressionRatio}:1")
                        SpecRow(label = stringResource(id = R.string.spec_camshaft_drive), value = context.getStringFromJsonKey(engineData.camshaftDrive))
                        SpecRow(label = stringResource(id = R.string.spec_tappets), value = context.getStringFromJsonKey(engineData.tappets))
                        SpecRow(label = stringResource(id = R.string.spec_aspiration), value = context.getStringFromJsonKey(engineData.aspiration))
                        SpecRow(label = stringResource(id = R.string.spec_fuel_system), value = context.getStringFromJsonKey(engineData.fuelSystem))
                    }
                }

                item {
                    SpecCard(title = stringResource(id = R.string.card_engine_output)) {
                        val powerEthStr = "${engineData.powerEthanol} kW @ ${engineData.powerRpmEthanol} rpm"
                        val powerGasStr = "${engineData.powerGasoline} kW @ ${engineData.powerRpmGasoline} rpm"
                        val torqueEthStr = "${engineData.torqueEthanol} Nm @ ${engineData.torqueRpmEthanol} rpm"
                        val torqueGasStr = "${engineData.torqueGasoline} Nm @ ${engineData.torqueRpmGasoline} rpm"

                        SpecRow(label = stringResource(id = R.string.spec_power_eth), value = powerEthStr)
                        SpecRow(label = stringResource(id = R.string.spec_power_gas), value = powerGasStr)
                        Spacer(modifier = Modifier.height(8.dp))
                        SpecRow(label = stringResource(id = R.string.spec_torque_eth), value = torqueEthStr)
                        SpecRow(label = stringResource(id = R.string.spec_torque_gas), value = torqueGasStr)
                    }
                }

                item {
                    SpecCard(title = stringResource(id = R.string.card_vehicle_performance)) {
                        SpecRow(label = stringResource(id = R.string.spec_0_100), value = "${trimData.acceleration} s")
                        SpecRow(label = stringResource(id = R.string.spec_top_speed), value = "${trimData.topSpeedKmh} km/h")
                    }
                }

                item {
                    SpecCard(title = stringResource(id = R.string.card_transmission_drivetrain)) {
                        SpecRow(label = stringResource(id = R.string.spec_trans_type), value = context.getStringFromJsonKey(trimData.transmissionType))
                        SpecRow(label = stringResource(id = R.string.spec_traction), value = context.getStringFromJsonKey(trimData.transmissionTraction))
                        SpecRow(label = stringResource(id = R.string.spec_gears), value = trimData.transmissionGears.toString())
                        SpecRow(label = stringResource(id = R.string.spec_engine_position), value = "${context.getStringFromJsonKey(trimData.layoutPosition)} - ${context.getStringFromJsonKey(trimData.layoutAlignment)}")
                    }
                }

                item {
                    SpecCard(title = stringResource(id = R.string.card_dimensions_capacities)) {
                        SpecRow(label = stringResource(id = R.string.spec_platform), value = trimData.platformName)
                        SpecRow(label = stringResource(id = R.string.spec_length_width), value = "${trimData.lengthMm} / ${trimData.widthMm} mm")
                        SpecRow(label = stringResource(id = R.string.spec_height), value = "${trimData.heightMm} mm")
                        SpecRow(label = stringResource(id = R.string.spec_wheelbase), value = "${trimData.wheelbaseMm} mm")
                        SpecRow(label = stringResource(id = R.string.spec_weight), value = "${trimData.weightKg} kg")
                        SpecRow(label = stringResource(id = R.string.spec_boot_capacity), value = "${trimData.bootCapacityL} L")
                        SpecRow(label = stringResource(id = R.string.spec_fuel_tank), value = "${trimData.fuelTankL} L")
                    }
                }

                item {
                    SpecCard(title = stringResource(id = R.string.card_chassis)) {
                        SpecRow(label = stringResource(id = R.string.spec_steering_assist), value = context.getStringFromJsonKey(trimData.steeringAssist))
                        SpecRow(label = stringResource(id = R.string.spec_suspension_front), value = context.getStringFromJsonKey(trimData.suspensionFront))
                        SpecRow(label = stringResource(id = R.string.spec_suspension_rear), value = context.getStringFromJsonKey(trimData.suspensionRear))
                    }
                }

                item {
                    SpecCard(title = stringResource(id = R.string.card_autonomy_economy)) {
                        SpecRow(label = stringResource(id = R.string.spec_urban_flex), value = "${trimData.consumptionUrbanEth} / ${trimData.consumptionUrbanGas} km/l")
                        SpecRow(label = stringResource(id = R.string.spec_road_flex), value = "${trimData.consumptionRoadEth} / ${trimData.consumptionRoadGas} km/l")
                        Spacer(modifier = Modifier.height(8.dp))
                        SpecRow(label = stringResource(id = R.string.spec_total_range_flex), value = "${trimData.autonomyUrbanEth} / ${trimData.autonomyUrbanGas} km (Urban)\n${trimData.autonomyRoadEth} / ${trimData.autonomyRoadGas} km (Road)")
                    }
                }

                item {
                    SpecCard(title = stringResource(id = R.string.card_sources)) {
                        val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
                        trimData.sources.forEach { (sourceName, url) ->
                            OutlinedButton(
                                onClick = { uriHandler.openUri(url) },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = sourceName)
                                    Icon(Icons.Default.ChevronRight, "Open link", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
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

data class TrimMock(val id: String, val name: String, val availableEngineIds: List<String>)
data class TrimDataMock(
    val transmissionType: String, val transmissionTraction: String, val transmissionGears: Int,
    val layoutAlignment: String, val layoutPosition: String, val platformName: String,
    val lengthMm: Int, val widthMm: Int, val heightMm: Int, val wheelbaseMm: Int, val weightKg: Int,
    val bootCapacityL: Int, val fuelTankL: Int, val steeringAssist: String,
    val suspensionFront: String, val suspensionRear: String,
    val topSpeedKmh: Int, val acceleration: Double,
    val consumptionUrbanEth: Double, val consumptionRoadEth: Double,
    val consumptionUrbanGas: Double, val consumptionRoadGas: Double,
    val autonomyUrbanEth: Int, val autonomyRoadEth: Int,
    val autonomyUrbanGas: Int, val autonomyRoadGas: Int,
    val sources: Map<String, String>
)
data class EngineDataMock(
    val name: String, val family: String, val layout: String, val cylinders: Int, val displacement: Int,
    val boreMm: Double, val strokeMm: Double, val valves: Int, val valvetrain: String, val camshaftDrive: String,
    val aspiration: String, val fuelSystem: String, val compressionRatio: Double, val tappets: String,
    val powerEthanol: Double, val powerRpmEthanol: Int, val torqueEthanol: Double, val torqueRpmEthanol: Int,
    val powerGasoline: Double, val powerRpmGasoline: Int, val torqueGasoline: Double, val torqueRpmGasoline: Int
)