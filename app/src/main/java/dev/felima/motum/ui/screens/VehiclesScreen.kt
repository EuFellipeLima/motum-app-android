package dev.felima.motum.ui.screens

import android.annotation.SuppressLint
import androidx.activity.BackEventCompat
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.felima.motum.R
import dev.felima.motum.data.local.entities.GenerationEntity
import dev.felima.motum.data.local.entities.TrimEntity
import dev.felima.motum.ui.components.VehiclePhotoCarousel
import dev.felima.motum.ui.viewmodels.VehiclesViewModel
import dev.felima.motum.utils.UnitConverter
import dev.felima.motum.utils.getStringFromJsonKey
import dev.felima.motum.utils.getUnitPrefs
import kotlinx.coroutines.launch

data class Brand(val id: String, val name: String, val logoPath: String)
data class CarModel(val id: String, val name: String, val genCount: Int)

@Composable
fun VehiclesScreen(
    modifier: Modifier = Modifier,
    viewModel: VehiclesViewModel
) {
    val navController = rememberNavController()
    val motionScheme = MaterialTheme.motionScheme

    NavHost(
        navController = navController,
        startDestination = "brands",
        modifier = modifier.fillMaxSize(),
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = motionScheme.defaultSpatialSpec(),
                initialOffset = { it / 5 }
            ) + fadeIn(motionScheme.defaultEffectsSpec())
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = motionScheme.defaultSpatialSpec(),
                targetOffset = { it / 5 }
            ) + fadeOut(motionScheme.fastEffectsSpec())
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = motionScheme.defaultSpatialSpec(),
                initialOffset = { it / 5 }
            ) + fadeIn(motionScheme.defaultEffectsSpec())
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = motionScheme.defaultSpatialSpec(),
                targetOffset = { it / 5 }
            ) + fadeOut(motionScheme.fastEffectsSpec())
        },
        predictivePopEnterTransition = { swipeEdge ->
            val direction = if (swipeEdge == BackEventCompat.EDGE_LEFT) {
                AnimatedContentTransitionScope.SlideDirection.Right
            } else {
                AnimatedContentTransitionScope.SlideDirection.Left
            }
            slideIntoContainer(
                towards = direction,
                animationSpec = motionScheme.defaultEffectsSpec(),
                initialOffset = { it / 10 }
            ) + fadeIn(motionScheme.defaultEffectsSpec())
        },
        predictivePopExitTransition = { swipeEdge ->
            val isFromLeft = swipeEdge == BackEventCompat.EDGE_LEFT
            val direction = if (isFromLeft) {
                AnimatedContentTransitionScope.SlideDirection.Right
            } else {
                AnimatedContentTransitionScope.SlideDirection.Left
            }
            slideOutOfContainer(
                towards = direction,
                animationSpec = motionScheme.defaultEffectsSpec(),
                targetOffset = { it / 5 }
            ) + scaleOut(
                targetScale = 0.9f,
                transformOrigin = TransformOrigin(if (isFromLeft) 1f else 0f, 0.5f),
                animationSpec = motionScheme.defaultEffectsSpec()
            ) + fadeOut(motionScheme.fastEffectsSpec())
        }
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

@SuppressLint("DiscouragedApi")
@Composable
fun BrandsGrid(brands: List<Brand>, onBrandClick: (String) -> Unit) {
    val context = LocalContext.current
    val resources = LocalResources.current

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
                        onClick = { onBrandClick(brand.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val logoResId = remember(brand.logoPath) {
                                resources.getIdentifier(
                                    brand.logoPath,
                                    "drawable",
                                    context.packageName
                                )
                            }

                            if (logoResId != 0) {
                                Icon(
                                    painter = painterResource(id = logoResId),
                                    contentDescription = stringResource(id = R.string.cd_brand_logo, brand.name),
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

@Composable
fun ModelsList(brandId: String, models: List<CarModel>, onBackClick: () -> Unit, onModelClick: (String) -> Unit) {
    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            TopAppBar(
                title = { Text(brandId.replaceFirstChar { it.uppercase() }, fontWeight = FontWeight.Bold) },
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
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            items(models) { model ->
                ElevatedCard(onClick = { onModelClick(model.id) }, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(model.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(pluralStringResource(id = R.plurals.label_generations, count = model.genCount, model.genCount), style = MaterialTheme.typography.bodyMedium)
                        }
                        Icon(Icons.Default.ChevronRight, stringResource(id = R.string.action_next))
                    }
                }
            }
        }
    }
}

@Composable
fun GenerationsList(generations: List<GenerationEntity>, onBackClick: () -> Unit, onGenerationClick: (String) -> Unit) {
    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.screen_generations), fontWeight = FontWeight.Bold) },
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
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (generations.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text(stringResource(id = R.string.error_db_empty), color = MaterialTheme.colorScheme.error)
                    }
                }
            } else {
                items(generations) { gen ->
                    ElevatedCard(onClick = { onGenerationClick(gen.id) }, modifier = Modifier.fillMaxWidth()) {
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
fun TechSpecsView(
    viewModel: VehiclesViewModel,
    onBackClick: () -> Unit,
    onGenerationClick: (String) -> Unit
) {
    val trims by viewModel.trims.collectAsState()
    val platform by viewModel.currentPlatform.collectAsState()
    val parentPlatform by viewModel.parentPlatform.collectAsState()
    val engine by viewModel.currentEngine.collectAsState()
    val generation by viewModel.currentGeneration.collectAsState()
    val predecessorGen by viewModel.predecessorGeneration.collectAsState()
    val successorGen by viewModel.successorGeneration.collectAsState()
    val vehiclePhotos by viewModel.vehiclePhotos.collectAsState()

    if (trims.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(id = R.string.error_db_empty), color = MaterialTheme.colorScheme.error)
        }
        return
    }

    var selectedTrim by remember(trims) { mutableStateOf(trims.first()) }
    var expandedTrimDropdown by remember { mutableStateOf(false) }
    var expandedEngineDropdown by remember { mutableStateOf(false) }

    LaunchedEffect(selectedTrim.id) {
        viewModel.loadEngineForTrim(selectedTrim.engine_id)
    }

    val context = LocalContext.current
    val resources = LocalResources.current
    val units = remember { context.getUnitPrefs() }

    val brandName = generation?.brand_id?.replaceFirstChar { it.uppercase() } ?: ""
    val modelName = generation?.model ?: ""
    val genName = generation?.display_name ?: ""

    val fullVehicleName = listOf(brandName, modelName, genName, selectedTrim.trim_name)
        .filter { it.isNotBlank() }
        .joinToString(" ")

    val presentLabel = stringResource(id = R.string.label_present)
    val trimYearDisplay = remember(selectedTrim, presentLabel) {
        formatYearRange(selectedTrim.start_year, selectedTrim.end_year, presentLabel)
    }

    val duplicateTrimNames = remember(trims) {
        trims.groupingBy { it.trim_name }.eachCount().filterValues { it > 1 }.keys
    }

    fun formatTrimOptionLabel(trim: TrimEntity): String {
        if (trim.trim_name !in duplicateTrimNames) return trim.trim_name
        val parts = mutableListOf(trim.trim_name)
        trim.doors?.let { parts.add(resources.getString(R.string.label_doors_short, it)) }
        parts.add(formatYearRange(trim.start_year, trim.end_year, presentLabel))
        return parts.joinToString(" · ")
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showOptionalInfo: (String, String) -> Unit = { label, message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = "$label — $message",
                duration = SnackbarDuration.Short
            )
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = RoundedCornerShape(16.dp)
                )
            }
        },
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
                        if (vehiclePhotos.isNotEmpty()) {
                            VehiclePhotoCarousel(
                                photos = vehiclePhotos,
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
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
                        }

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = fullVehicleName,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val metaParts = buildList {
                                add(stringResource(id = R.string.label_production, trimYearDisplay))
                                selectedTrim.market?.let { add(it.uppercase()) }
                            }
                            Text(
                                text = metaParts.joinToString(" · "),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ExposedDropdownMenuBox(
                                expanded = expandedTrimDropdown,
                                onExpandedChange = { expandedTrimDropdown = it },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = formatTrimOptionLabel(selectedTrim),
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(stringResource(id = R.string.label_trim)) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTrimDropdown) },
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                    modifier = Modifier
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedTrimDropdown,
                                    onDismissRequest = { expandedTrimDropdown = false }
                                ) {
                                    trims.forEach { trim ->
                                        DropdownMenuItem(
                                            text = { Text(formatTrimOptionLabel(trim)) },
                                            onClick = {
                                                selectedTrim = trim
                                                expandedTrimDropdown = false
                                            }
                                        )
                                    }
                                }
                            }

                            ExposedDropdownMenuBox(
                                expanded = expandedEngineDropdown,
                                onExpandedChange = { expandedEngineDropdown = it },
                                modifier = Modifier.weight(1f)
                            ) {
                                val engineDisplayName = engine?.let { eng ->
                                    val fam = eng.family_id.substringAfter("_").uppercase()
                                    if (!eng.engine_code.isNullOrBlank()) "$fam (${eng.engine_code})" else fam
                                } ?: context.getStringFromJsonKey(selectedTrim.powertrain_type)

                                OutlinedTextField(
                                    value = engineDisplayName,
                                    onValueChange = {},
                                    readOnly = true,
                                    enabled = false,
                                    label = { Text(stringResource(id = R.string.label_engine)) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEngineDropdown) },
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                    modifier = Modifier
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = false)
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedEngineDropdown,
                                    onDismissRequest = { expandedEngineDropdown = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(engineDisplayName) },
                                        onClick = { expandedEngineDropdown = false }
                                    )
                                }
                            }
                        }
                    }
                }

                // Engine Mechanics
                engine?.let { eng ->
                    item {
                        SpecCard(title = stringResource(id = R.string.card_engine_mechanics)) {
                            val displayFamily = eng.family_id.substringAfter("_").uppercase()
                            SpecRow(label = stringResource(id = R.string.spec_engine_family), value = displayFamily)

                            eng.engine_code?.let { code ->
                                SpecRow(label = stringResource(id = R.string.spec_engine_code), value = code)
                            }

                            val engCylinders = eng.cylinders ?: 0
                            val translatedLayout = context.getStringFromJsonKey(eng.layout_geometry)
                            val formattedLayout = when {
                                eng.layout_geometry == "rotary" && eng.rotors != null ->
                                    "$translatedLayout (${eng.rotors}R)"
                                engCylinders > 0 && (eng.layout_geometry == "v" || eng.layout_geometry == "w" || eng.layout_geometry == "vr") ->
                                    "$translatedLayout$engCylinders"
                                engCylinders > 0 ->
                                    "$translatedLayout $engCylinders"
                                else -> translatedLayout
                            }

                            val cylShort = stringResource(id = R.string.unit_cyl_short)
                            val totalValves = if (eng.valves_per_cylinder != null && engCylinders > 0) {
                                "${eng.valves_per_cylinder * engCylinders}V"
                            } else {
                                eng.valves_per_cylinder?.let { "${it}v/$cylShort" } ?: ""
                            }
                            val trainStr = eng.valvetrain?.let { context.getStringFromJsonKey(it) } ?: ""
                            val suffix = listOf(totalValves, trainStr).filter { it.isNotBlank() }.joinToString(" ")
                            val layoutValue = if (suffix.isNotBlank()) "$formattedLayout · $suffix" else formattedLayout

                            SpecRow(label = stringResource(id = R.string.spec_layout), value = layoutValue)
                            SpecRow(
                                label = stringResource(id = R.string.spec_displacement),
                                value = UnitConverter.formatDisplacement(eng.displacement_cc, units.displacement)
                            )

                            val unitVolume = if (engCylinders > 0) eng.displacement_cc / engCylinders.toFloat() else 0f
                            if (unitVolume > 0f) {
                                SpecRow(
                                    label = stringResource(id = R.string.spec_unit_volume),
                                    value = UnitConverter.formatUnitVolume(unitVolume, units.displacement, cylShort)
                                )
                            }

                            if (eng.bore_mm != null && eng.stroke_mm != null) {
                                SpecRow(
                                    label = stringResource(id = R.string.spec_bore_stroke),
                                    value = UnitConverter.formatBoreStroke(eng.bore_mm, eng.stroke_mm, units.dimensions)
                                )
                            }

                            eng.compression_ratio?.let {
                                SpecRow(label = stringResource(id = R.string.spec_compression), value = "${UnitConverter.formatDecimal(it, minFractionDigits = 1, maxFractionDigits = 1)}:1")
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
                            eng.block_material?.let {
                                SpecRow(label = stringResource(id = R.string.spec_block_material), value = context.getStringFromJsonKey(it))
                            }
                            eng.head_material?.let {
                                SpecRow(label = stringResource(id = R.string.spec_head_material), value = context.getStringFromJsonKey(it))
                            }
                        }
                    }
                }

                // Engine Output
                engine?.output?.takeIf { it.isNotEmpty() }?.let { outputs ->
                    val powerEntries = outputs.filter { it.power_kw != null }
                    val torqueEntries = outputs.filter { it.torque_nm != null }

                    if (powerEntries.isNotEmpty() || torqueEntries.isNotEmpty()) {
                        item {
                            SpecCard(title = stringResource(id = R.string.card_engine_output)) {
                                powerEntries.forEach { entry ->
                                    val fuelName = formatFuelLabel(context, entry.fuel, entry.fuel_spec)
                                    val rpm = UnitConverter.formatRpmRange(entry.power_rpm_start, entry.power_rpm_end)
                                    SpecRow(
                                        label = stringResource(id = R.string.spec_power_fuel, fuelName),
                                        value = "${UnitConverter.formatPower(entry.power_kw!!, units.power)}$rpm"
                                    )
                                }

                                if (powerEntries.isNotEmpty() && torqueEntries.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                }

                                torqueEntries.forEach { entry ->
                                    val fuelName = formatFuelLabel(context, entry.fuel, entry.fuel_spec)
                                    val rpm = UnitConverter.formatRpmRange(entry.torque_rpm_start, entry.torque_rpm_end)
                                    SpecRow(
                                        label = stringResource(id = R.string.spec_torque_fuel, fuelName),
                                        value = "${UnitConverter.formatTorque(entry.torque_nm!!, units.torque)}$rpm"
                                    )
                                }
                            }
                        }
                    }
                }

                // Vehicle Performance (Schema v2 list)
                val perfEntries = selectedTrim.performance.filter {
                    it.acceleration_0_100_s != null || it.top_speed_kmh != null
                }
                if (perfEntries.isNotEmpty()) {
                    item {
                        SpecCard(title = stringResource(id = R.string.card_vehicle_performance)) {
                            val baseAccelLabel = if (units.speed == "mph") {
                                stringResource(id = R.string.spec_0_60)
                            } else {
                                stringResource(id = R.string.spec_0_100)
                            }
                            val baseTopSpeedLabel = stringResource(id = R.string.spec_top_speed)

                            perfEntries.forEachIndexed { index, perf ->
                                val fuelSuffix = perf.fuel?.let { " (${context.getStringFromJsonKey(it)})" } ?: ""
                                perf.acceleration_0_100_s?.let { accel ->
                                    SpecRow(
                                        label = "$baseAccelLabel$fuelSuffix",
                                        value = UnitConverter.formatAcceleration(accel, units.speed)
                                    )
                                }
                                perf.top_speed_kmh?.let { speed ->
                                    SpecRow(
                                        label = "$baseTopSpeedLabel$fuelSuffix",
                                        value = UnitConverter.formatSpeed(speed, units.speed)
                                    )
                                }
                                if (index < perfEntries.lastIndex) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                            }
                        }
                    }
                }

                // Transmission & Drivetrain
                item {
                    SpecCard(title = stringResource(id = R.string.card_transmission_drivetrain)) {
                        SpecRow(
                            label = stringResource(id = R.string.spec_trans_type),
                            value = context.getStringFromJsonKey(selectedTrim.transmission.type)
                        )
                        SpecRow(
                            label = stringResource(id = R.string.spec_traction),
                            value = context.getStringFromJsonKey(selectedTrim.transmission.traction)
                        )
                        selectedTrim.transmission.gears?.let { gears ->
                            SpecRow(label = stringResource(id = R.string.spec_gears), value = gears.toString())
                        }
                        val gearboxDisplay = listOfNotNull(
                            selectedTrim.transmission.gearbox_name,
                            selectedTrim.transmission.gearbox_code
                        ).joinToString(" · ")
                        if (gearboxDisplay.isNotBlank()) {
                            SpecRow(label = stringResource(id = R.string.spec_gearbox_code), value = gearboxDisplay)
                        }

                        val pos = selectedTrim.engine_layout?.position
                        val align = selectedTrim.engine_layout?.alignment
                        if (pos != null && align != null) {
                            SpecRow(
                                label = stringResource(id = R.string.spec_engine_position),
                                value = "${context.getStringFromJsonKey(pos)} · ${context.getStringFromJsonKey(align)}"
                            )
                        }
                    }
                }

                // Dimensions & Capacities
                item {
                    val dim = selectedTrim.dimensions
                    SpecCard(title = stringResource(id = R.string.card_dimensions_capacities)) {
                        val platformLabel = when {
                            platform != null && parentPlatform != null -> "${platform!!.name} (${parentPlatform!!.name})"
                            platform != null -> platform!!.name
                            else -> stringResource(id = R.string.state_loading)
                        }
                        SpecRow(label = stringResource(id = R.string.spec_platform), value = platformLabel)

                        SpecRow(
                            label = stringResource(id = R.string.spec_body_style),
                            value = context.getStringFromJsonKey(selectedTrim.body_style)
                        )

                        if (selectedTrim.doors != null || selectedTrim.seats != null) {
                            val doorsSeats = listOfNotNull(
                                selectedTrim.doors?.let { resources.getString(R.string.label_doors_short, it) },
                                selectedTrim.seats?.let { resources.getQuantityString(R.plurals.label_seats_short, it, it) }
                            ).joinToString(" · ")
                            SpecRow(label = stringResource(id = R.string.spec_doors_seats), value = doorsSeats)
                        }

                        if (dim.length_mm != null && dim.width_mm != null) {
                            SpecRow(
                                label = stringResource(id = R.string.spec_length_width),
                                value = UnitConverter.formatLengthWidth(dim.length_mm, dim.width_mm, units.dimensions)
                            )
                        }
                        dim.width_with_mirrors_mm?.let {
                            SpecRow(
                                label = stringResource(id = R.string.spec_width_mirrors),
                                value = UnitConverter.formatDimension(it, units.dimensions)
                            )
                        }
                        dim.height_mm?.let {
                            SpecRow(
                                label = stringResource(id = R.string.spec_height),
                                value = UnitConverter.formatDimension(it, units.dimensions)
                            )
                        }
                        dim.wheelbase_mm?.takeIf { it > 0 }?.let {
                            SpecRow(
                                label = stringResource(id = R.string.spec_wheelbase),
                                value = UnitConverter.formatDimension(it, units.dimensions)
                            )
                        }
                        if (dim.track_front_mm != null && dim.track_rear_mm != null) {
                            SpecRow(
                                label = stringResource(id = R.string.spec_track_front_rear),
                                value = UnitConverter.formatLengthWidth(dim.track_front_mm, dim.track_rear_mm, units.dimensions)
                            )
                        }
                        dim.ground_clearance_mm?.let {
                            SpecRow(
                                label = stringResource(id = R.string.spec_ground_clearance),
                                value = UnitConverter.formatDimension(it, units.dimensions)
                            )
                        }
                        dim.drag_coefficient_cd?.let {
                            SpecRow(label = stringResource(id = R.string.spec_drag_cd), value = it.toString())
                        }
                        dim.weight_kg?.takeIf { it > 0 }?.let {
                            SpecRow(
                                label = stringResource(id = R.string.spec_weight),
                                value = UnitConverter.formatWeight(it, units.weight)
                            )
                        }
                        dim.dry_weight_kg?.takeIf { it > 0 }?.let {
                            SpecRow(
                                label = stringResource(id = R.string.spec_dry_weight),
                                value = UnitConverter.formatWeight(it, units.weight)
                            )
                        }
                        dim.payload_kg?.takeIf { it > 0 }?.let {
                            SpecRow(
                                label = stringResource(id = R.string.spec_payload),
                                value = UnitConverter.formatWeight(it, units.weight)
                            )
                        }
                        dim.towing_capacity_kg?.takeIf { it > 0 }?.let {
                            SpecRow(
                                label = stringResource(id = R.string.spec_towing_capacity),
                                value = UnitConverter.formatWeight(it, units.weight)
                            )
                        }
                        dim.boot_capacity_l?.takeIf { it > 0 }?.let { boot ->
                            val cargoLabel = when (selectedTrim.body_style) {
                                "pickup" -> stringResource(id = R.string.spec_bed_capacity)
                                "van" -> stringResource(id = R.string.spec_cargo_capacity)
                                else -> stringResource(id = R.string.spec_boot_capacity)
                            }
                            val bootValue = dim.boot_capacity_max_l?.takeIf { it > 0 }?.let { maxBoot ->
                                "${UnitConverter.formatVolume(boot, units.volume)} / ${UnitConverter.formatVolume(maxBoot, units.volume)}"
                            } ?: UnitConverter.formatVolume(boot, units.volume)
                            SpecRow(label = cargoLabel, value = bootValue)
                        }
                        dim.frunk_capacity_l?.takeIf { it > 0 }?.let {
                            SpecRow(
                                label = stringResource(id = R.string.spec_frunk_capacity),
                                value = UnitConverter.formatVolume(it, units.volume)
                            )
                        }
                        dim.fuel_tank_l?.takeIf { it > 0 }?.let {
                            SpecRow(
                                label = stringResource(id = R.string.spec_fuel_tank),
                                value = UnitConverter.formatVolume(it, units.volume)
                            )
                        }
                        dim.adblue_tank_l?.takeIf { it > 0 }?.let {
                            SpecRow(
                                label = stringResource(id = R.string.spec_adblue_tank),
                                value = UnitConverter.formatVolume(it, units.volume)
                            )
                        }
                    }
                }

                // Off-road Geometry
                selectedTrim.offroad?.let { off ->
                    val hasOffRoad = off.approach_angle_deg != null || off.breakover_angle_deg != null || off.departure_angle_deg != null
                    if (hasOffRoad) {
                        item {
                            SpecCard(title = stringResource(id = R.string.card_offroad)) {
                                off.approach_angle_deg?.let {
                                    SpecRow(
                                        label = stringResource(id = R.string.spec_approach_angle),
                                        value = "${UnitConverter.formatDecimal(it, 1)}°"
                                    )
                                }
                                off.breakover_angle_deg?.let {
                                    SpecRow(
                                        label = stringResource(id = R.string.spec_breakover_angle),
                                        value = "${UnitConverter.formatDecimal(it, 1)}°"
                                    )
                                }
                                off.departure_angle_deg?.let {
                                    SpecRow(
                                        label = stringResource(id = R.string.spec_departure_angle),
                                        value = "${UnitConverter.formatDecimal(it, 1)}°"
                                    )
                                }
                            }
                        }
                    }
                }

                // Chassis & Brakes
                val chas = selectedTrim.chassis
                val opt = chas.optional
                val hasChassisData = chas.steering_assist != null ||
                        chas.suspension_front != null ||
                        chas.suspension_rear != null ||
                        chas.brakes_front != null ||
                        chas.brakes_rear != null ||
                        chas.tires_front != null ||
                        chas.abs != null

                if (hasChassisData) {
                    item {
                        SpecCard(title = stringResource(id = R.string.card_chassis)) {
                            chas.steering_assist?.let { assistKey ->
                                val label = stringResource(id = R.string.spec_steering_assist)
                                val optMsg = opt?.steering_assist?.let {
                                    resources.getString(R.string.spec_factory_optional, context.getStringFromJsonKey(it))
                                }
                                SpecRow(
                                    label = label,
                                    value = context.getStringFromJsonKey(assistKey),
                                    optionalInfo = optMsg,
                                    onOptionalClick = { msg -> showOptionalInfo(label, msg) }
                                )
                            }

                            if (chas.rear_wheel_steering == true || opt?.rear_wheel_steering == true) {
                                val label = stringResource(id = R.string.spec_rear_wheel_steering)
                                val value = stringResource(
                                    id = if (chas.rear_wheel_steering == true) R.string.label_yes else R.string.label_no
                                )
                                val optMsg = if (opt?.rear_wheel_steering == true) {
                                    resources.getString(R.string.spec_factory_optional_available)
                                } else null
                                SpecRow(
                                    label = label,
                                    value = value,
                                    optionalInfo = optMsg,
                                    onOptionalClick = { msg -> showOptionalInfo(label, msg) }
                                )
                            }

                            chas.turning_circle_m?.let {
                                SpecRow(
                                    label = stringResource(id = R.string.spec_turning_circle),
                                    value = UnitConverter.formatTurningCircle(it, units.dimensions)
                                )
                            }

                            chas.suspension_front?.let {
                                SpecRow(
                                    label = stringResource(id = R.string.spec_suspension_front),
                                    value = context.getStringFromJsonKey(it)
                                )
                            }
                            chas.suspension_rear?.let {
                                SpecRow(
                                    label = stringResource(id = R.string.spec_suspension_rear),
                                    value = context.getStringFromJsonKey(it)
                                )
                            }

                            chas.springs_front?.let {
                                val label = stringResource(id = R.string.spec_springs_front)
                                val optMsg = opt?.springs_front?.let { optSpring ->
                                    resources.getString(R.string.spec_factory_optional, context.getStringFromJsonKey(optSpring))
                                }
                                SpecRow(
                                    label = label,
                                    value = context.getStringFromJsonKey(it),
                                    optionalInfo = optMsg,
                                    onOptionalClick = { msg -> showOptionalInfo(label, msg) }
                                )
                            }
                            chas.springs_rear?.let {
                                val label = stringResource(id = R.string.spec_springs_rear)
                                val optMsg = opt?.springs_rear?.let { optSpring ->
                                    resources.getString(R.string.spec_factory_optional, context.getStringFromJsonKey(optSpring))
                                }
                                SpecRow(
                                    label = label,
                                    value = context.getStringFromJsonKey(it),
                                    optionalInfo = optMsg,
                                    onOptionalClick = { msg -> showOptionalInfo(label, msg) }
                                )
                            }

                            chas.brakes_front?.let {
                                val label = stringResource(id = R.string.spec_brakes_front)
                                val diam = chas.brakes_front_mm?.let { mm -> " ($mm mm)" } ?: ""
                                val optMsg = opt?.brakes_front?.let { optBrake ->
                                    resources.getString(R.string.spec_factory_optional, context.getStringFromJsonKey(optBrake))
                                }
                                SpecRow(
                                    label = label,
                                    value = "${context.getStringFromJsonKey(it)}$diam",
                                    optionalInfo = optMsg,
                                    onOptionalClick = { msg -> showOptionalInfo(label, msg) }
                                )
                            }
                            chas.brakes_rear?.let {
                                val label = stringResource(id = R.string.spec_brakes_rear)
                                val diam = chas.brakes_rear_mm?.let { mm -> " ($mm mm)" } ?: ""
                                val optMsg = opt?.brakes_rear?.let { optBrake ->
                                    resources.getString(R.string.spec_factory_optional, context.getStringFromJsonKey(optBrake))
                                }
                                SpecRow(
                                    label = label,
                                    value = "${context.getStringFromJsonKey(it)}$diam",
                                    optionalInfo = optMsg,
                                    onOptionalClick = { msg -> showOptionalInfo(label, msg) }
                                )
                            }

                            chas.abs?.let { hasAbs ->
                                val label = stringResource(id = R.string.spec_abs)
                                val optMsg = if (!hasAbs && opt?.abs == true) {
                                    resources.getString(R.string.spec_factory_optional_available)
                                } else null
                                SpecRow(
                                    label = label,
                                    value = stringResource(id = if (hasAbs) R.string.label_yes else R.string.label_no),
                                    optionalInfo = optMsg,
                                    onOptionalClick = { msg -> showOptionalInfo(label, msg) }
                                )
                            }

                            val tiresOptMsg = opt?.tires?.takeIf { it.isNotEmpty() }?.let { list ->
                                resources.getString(R.string.spec_factory_optional, list.joinToString(", "))
                            }
                            if (chas.tires_front != null && chas.tires_front == chas.tires_rear) {
                                val label = stringResource(id = R.string.spec_tires)
                                SpecRow(
                                    label = label,
                                    value = chas.tires_front,
                                    optionalInfo = tiresOptMsg,
                                    onOptionalClick = { msg -> showOptionalInfo(label, msg) }
                                )
                            } else {
                                chas.tires_front?.let {
                                    val label = stringResource(id = R.string.spec_tires_front)
                                    SpecRow(
                                        label = label,
                                        value = it,
                                        optionalInfo = tiresOptMsg,
                                        onOptionalClick = { msg -> showOptionalInfo(label, msg) }
                                    )
                                }
                                chas.tires_rear?.let {
                                    SpecRow(label = stringResource(id = R.string.spec_tires_rear), value = it)
                                }
                            }
                        }
                    }
                }

                // Economy & Autonomy
                if (selectedTrim.economy.isNotEmpty()) {
                    item {
                        SpecCard(title = stringResource(id = R.string.card_autonomy_economy)) {
                            selectedTrim.economy.forEachIndexed { index, econ ->
                                val headerParts = buildList {
                                    add(formatFuelLabel(context, econ.fuel, econ.fuel_spec))
                                    econ.standard?.let { add(context.getStringFromJsonKey(it)) }
                                }
                                Text(
                                    text = headerParts.joinToString(" · "),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(top = if (index == 0) 0.dp else 10.dp, bottom = 4.dp)
                                )

                                econ.urban_kml?.let {
                                    SpecRow(
                                        label = stringResource(id = R.string.spec_urban),
                                        value = UnitConverter.formatEconomy(it, units.economy, econ.fuel)
                                    )
                                }
                                econ.road_kml?.let {
                                    SpecRow(
                                        label = stringResource(id = R.string.spec_road),
                                        value = UnitConverter.formatEconomy(it, units.economy, econ.fuel)
                                    )
                                }
                                econ.combined_kml?.let {
                                    SpecRow(
                                        label = stringResource(id = R.string.spec_combined),
                                        value = UnitConverter.formatEconomy(it, units.economy, econ.fuel)
                                    )
                                }
                                econ.urban_range_km?.let {
                                    SpecRow(
                                        label = stringResource(id = R.string.spec_range_urban),
                                        value = UnitConverter.formatDistance(it, units.distance)
                                    )
                                }
                                econ.road_range_km?.let {
                                    SpecRow(
                                        label = stringResource(id = R.string.spec_range_road),
                                        value = UnitConverter.formatDistance(it, units.distance)
                                    )
                                }
                                econ.combined_range_km?.let {
                                    SpecRow(
                                        label = stringResource(id = R.string.spec_range_combined),
                                        value = UnitConverter.formatDistance(it, units.distance)
                                    )
                                }
                            }
                        }
                    }
                }

                // Emissions
                selectedTrim.emissions?.let { emissions ->
                    if (emissions.standard != null || emissions.co2_g_km != null) {
                        item {
                            SpecCard(title = stringResource(id = R.string.card_emissions)) {
                                emissions.standard?.let {
                                    SpecRow(
                                        label = stringResource(id = R.string.spec_emissions_standard),
                                        value = it.replace("_", " ").uppercase()
                                    )
                                }
                                emissions.co2_g_km?.let { co2 ->
                                    val cycle = emissions.cycle?.let { " (${context.getStringFromJsonKey(it)})" } ?: ""
                                    SpecRow(
                                        label = stringResource(id = R.string.spec_co2),
                                        value = "$co2 g/km$cycle"
                                    )
                                }
                            }
                        }
                    }
                }

                // Lineage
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

                // Sources (supports clickable https:// URLs and plain-text physical media citations)
                item {
                    SpecCard(title = stringResource(id = R.string.card_sources)) {
                        val uriHandler = LocalUriHandler.current
                        val sourcesMap = selectedTrim.sources
                        if (!sourcesMap.isNullOrEmpty()) {
                            for ((sourceName, reference) in sourcesMap.entries) {
                                val isWebUrl = reference.startsWith("https://", ignoreCase = true) ||
                                        reference.startsWith("http://", ignoreCase = true)

                                if (isWebUrl) {
                                    OutlinedButton(
                                        onClick = { uriHandler.openUri(reference) },
                                        shapes = ButtonDefaults.shapes(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = sourceName)
                                            Icon(
                                                Icons.Default.ChevronRight,
                                                contentDescription = stringResource(id = R.string.cd_open_link),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                } else {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Description,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = sourceName,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = reference,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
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
                    }
                }
            }
        }
    }
}

private fun formatYearRange(startYear: Int, endYear: Int?, presentLabel: String): String = when (endYear) {
    null -> "$startYear–$presentLabel"
    startYear -> startYear.toString()
    else -> "$startYear–$endYear"
}

private fun formatFuelLabel(context: android.content.Context, fuel: String, fuelSpec: String?): String {
    val base = context.getStringFromJsonKey(fuel)
    return if (!fuelSpec.isNullOrBlank()) "$base (${fuelSpec.uppercase()})" else base
}

@Composable
fun SpecCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            content()
        }
    }
}

@Composable
fun SpecRow(
    label: String,
    value: String,
    optionalInfo: String? = null,
    onOptionalClick: ((String) -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End
            )
            if (optionalInfo != null && onOptionalClick != null) {
                IconButton(
                    onClick = { onOptionalClick(optionalInfo) },
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = stringResource(id = R.string.cd_factory_optional_info),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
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