package dev.felima.motum.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.felima.motum.data.local.entities.EngineEntity
import dev.felima.motum.data.local.entities.GenerationEntity
import dev.felima.motum.data.local.entities.PlatformEntity
import dev.felima.motum.data.local.entities.TrimEntity
import dev.felima.motum.data.repository.MotumRepository
import dev.felima.motum.ui.screens.Brand
import dev.felima.motum.ui.screens.CarModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VehiclesViewModel(private val repository: MotumRepository) : ViewModel() {
    val brands = listOf(
        Brand("volkswagen", "Volkswagen", "ic_vw")
    )
    val models = listOf(
        CarModel("vw_gol", "Gol", 1)
    )

    private val _generations = MutableStateFlow<List<GenerationEntity>>(emptyList())
    val generations: StateFlow<List<GenerationEntity>> = _generations.asStateFlow()

    private val _trims = MutableStateFlow<List<TrimEntity>>(emptyList())
    val trims: StateFlow<List<TrimEntity>> = _trims.asStateFlow()

    private val _currentPlatform = MutableStateFlow<PlatformEntity?>(null)
    val currentPlatform: StateFlow<PlatformEntity?> = _currentPlatform.asStateFlow()

    private val _currentEngine = MutableStateFlow<EngineEntity?>(null)
    val currentEngine: StateFlow<EngineEntity?> = _currentEngine.asStateFlow()

    fun loadGenerations(modelId: String) {
        viewModelScope.launch {
            // TODO: Implement getGenerationsByModelId(modelId) in DAO/Repository to avoid fetching mixed cars from different models
            _generations.value = repository.getAllGenerations()
        }
    }

    fun loadSpecs(genId: String) {
        viewModelScope.launch {
            val genTrims = repository.getTrimsByBaseId(genId)
            _trims.value = genTrims

            repository.getGenerationById(genId)?.let { generation ->
                _currentPlatform.value = repository.getPlatformById(generation.platform_id)
            }

            if (genTrims.isNotEmpty()) {
                loadEngineForTrim(genTrims.first().engine_id)
            }
        }
    }

    fun loadEngineForTrim(engineId: String) {
        viewModelScope.launch {
            _currentEngine.value = repository.getEngineById(engineId)
        }
    }
}