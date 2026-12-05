package dev.felima.motum.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.felima.motum.data.local.entities.EngineEntity
import dev.felima.motum.data.local.entities.GenerationEntity
import dev.felima.motum.data.local.entities.PlatformEntity
import dev.felima.motum.data.local.entities.TrimEntity
import dev.felima.motum.data.repository.MotumRepository
import dev.felima.motum.ui.components.VehiclePhotoItem
import dev.felima.motum.ui.screens.Brand
import dev.felima.motum.ui.screens.CarModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VehiclesViewModel(private val repository: MotumRepository) : ViewModel() {
    private val _brands = MutableStateFlow<List<Brand>>(emptyList())
    val brands: StateFlow<List<Brand>> = _brands.asStateFlow()

    private val _models = MutableStateFlow<List<CarModel>>(emptyList())
    val models: StateFlow<List<CarModel>> = _models.asStateFlow()

    private val _generations = MutableStateFlow<List<GenerationEntity>>(emptyList())
    val generations: StateFlow<List<GenerationEntity>> = _generations.asStateFlow()

    private val _trims = MutableStateFlow<List<TrimEntity>>(emptyList())
    val trims: StateFlow<List<TrimEntity>> = _trims.asStateFlow()

    private val _currentGeneration = MutableStateFlow<GenerationEntity?>(null)
    val currentGeneration: StateFlow<GenerationEntity?> = _currentGeneration.asStateFlow()

    private val _currentPlatform = MutableStateFlow<PlatformEntity?>(null)
    val currentPlatform: StateFlow<PlatformEntity?> = _currentPlatform.asStateFlow()

    private val _parentPlatform = MutableStateFlow<PlatformEntity?>(null)
    val parentPlatform: StateFlow<PlatformEntity?> = _parentPlatform.asStateFlow()

    private val _currentEngine = MutableStateFlow<EngineEntity?>(null)
    val currentEngine: StateFlow<EngineEntity?> = _currentEngine.asStateFlow()

    private val _predecessorGeneration = MutableStateFlow<GenerationEntity?>(null)
    val predecessorGeneration: StateFlow<GenerationEntity?> = _predecessorGeneration.asStateFlow()

    private val _successorGeneration = MutableStateFlow<GenerationEntity?>(null)
    val successorGeneration: StateFlow<GenerationEntity?> = _successorGeneration.asStateFlow()

    private val _basedOnGeneration = MutableStateFlow<GenerationEntity?>(null)
    val basedOnGeneration: StateFlow<GenerationEntity?> = _basedOnGeneration.asStateFlow()

    private val _vehiclePhotos = MutableStateFlow<List<VehiclePhotoItem>>(emptyList())
    val vehiclePhotos: StateFlow<List<VehiclePhotoItem>> = _vehiclePhotos.asStateFlow()

    init {
        observeBrands()
    }

    private fun observeBrands() {
        viewModelScope.launch {
            repository.getDistinctBrandsFlow().collect { brandsIds ->
                _brands.value = brandsIds.map { id ->
                    Brand(
                        id = id,
                        name = id.replaceFirstChar { it.uppercase() },
                        logoPath = "ic_${id.lowercase()}"
                    )
                }
            }
        }
    }

    fun loadModels(brandId: String) {
        viewModelScope.launch {
            _models.value = repository.getModelsByBrand(brandId).map { group ->
                CarModel(
                    id = group.model,
                    name = group.model,
                    genCount = group.genCount
                )
            }
        }
    }

    fun loadGenerations(brandId: String, modelName: String) {
        viewModelScope.launch {
            _generations.value = repository.getGenerationsByModel(brandId, modelName)
        }
    }

    fun loadSpecs(genId: String) {
        viewModelScope.launch {
            val genTrims = repository.getTrimsByBaseId(genId)
            _trims.value = genTrims

            val generation = repository.getGenerationById(genId)
            _currentGeneration.value = generation
            _vehiclePhotos.value = loadPhotosForGeneration(genId)

            if (generation != null) {
                val platform = repository.getPlatformById(generation.platform_id)
                _currentPlatform.value = platform
                _parentPlatform.value = platform?.parent_platform_id?.let { parentId ->
                    repository.getPlatformById(parentId)
                }
                _predecessorGeneration.value = generation.lineage.predecessor_id?.let { predId ->
                    repository.getGenerationById(predId)
                }
                _successorGeneration.value = generation.lineage.successor_id?.let { succId ->
                    repository.getGenerationById(succId)
                }
                _basedOnGeneration.value = generation.lineage.based_on_id?.let { baseId ->
                    repository.getGenerationById(baseId)
                }
            } else {
                _currentPlatform.value = null
                _parentPlatform.value = null
                _predecessorGeneration.value = null
                _successorGeneration.value = null
                _basedOnGeneration.value = null
            }

            if (genTrims.isNotEmpty()) {
                loadEngineForTrim(genTrims.first().engine_id)
            } else {
                _currentEngine.value = null
            }
        }
    }

    fun loadEngineForTrim(engineId: String?) {
        viewModelScope.launch {
            _currentEngine.value = engineId?.let { repository.getEngineById(it) }
        }
    }
}

private fun loadPhotosForGeneration(genId: String): List<VehiclePhotoItem> {
    if (genId != "audi_a3_8v") return emptyList()

    val baseUrl = "https://img.felima.dev"
    val licenseUrl = "https://creativecommons.org/licenses/by-sa/4.0/"

    return listOf(
        VehiclePhotoItem(
            url = "$baseUrl/vehicles/audi/audi_a3/audi_a3_8v/full/front_34.webp?v=c889ca26",
            angle = "front_34",
            author = "Damian B Oh",
            license = "CC BY-SA 4.0",
            sourceUrl = "https://commons.wikimedia.org/wiki/File:Audi_A3_40_TFSI_8V_FL_Glacier_White_Metallic_(5).jpg",
            licenseUrl = licenseUrl
        ),
        VehiclePhotoItem(
            url = "$baseUrl/vehicles/audi/audi_a3/audi_a3_8v/full/rear_34.webp?v=4fef6d01",
            angle = "rear_34",
            author = "Damian B Oh",
            license = "CC BY-SA 4.0",
            sourceUrl = "https://commons.wikimedia.org/wiki/File:Audi_A3_40_TFSI_8V_FL_Glacier_White_Metallic_(12).jpg",
            licenseUrl = licenseUrl
        ),
        VehiclePhotoItem(
            url = "$baseUrl/vehicles/audi/audi_a3/audi_a3_8v/full/front.webp?v=2eb85ee0",
            angle = "front",
            author = "Damian B Oh",
            license = "CC BY-SA 4.0",
            sourceUrl = "https://commons.wikimedia.org/wiki/File:Audi_A3_40_TFSI_8V_FL_Glacier_White_Metallic_(1).jpg",
            licenseUrl = licenseUrl
        )
    )
}