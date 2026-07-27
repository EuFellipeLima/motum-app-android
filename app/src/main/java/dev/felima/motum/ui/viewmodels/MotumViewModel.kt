package dev.felima.motum.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.felima.motum.data.repository.MotumRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import dev.felima.motum.R
import dev.felima.motum.data.remote.dto.VersionDto

class MotumViewModel(
    private val repository: MotumRepository
) : ViewModel() {

    private val _updateInfo = MutableStateFlow<VersionDto?>(null)
    val updateInfo: StateFlow<VersionDto?> = _updateInfo.asStateFlow()

    private val _downloadProgress = MutableStateFlow(0f)
    val downloadProgress: StateFlow<Float> = _downloadProgress.asStateFlow()

    private val _currentStage = MutableStateFlow(R.string.updater_stage_connecting)
    val currentStage: StateFlow<Int> = _currentStage.asStateFlow()

    private val _updateError = MutableStateFlow<String?>(null)
    val updateError: StateFlow<String?> = _updateError.asStateFlow()

    fun checkForUpdates() {
        viewModelScope.launch {
            _updateInfo.value = repository.checkAvailability()
        }
    }

    fun startUpdate() {
        val version = _updateInfo.value ?: return

        viewModelScope.launch {
            _downloadProgress.value = 0f
            _updateError.value = null

            repository.syncDatabase(
                version = version,
                onProgress = { progress -> _downloadProgress.value = progress },
                onStageChange = { stageStringId -> _currentStage.value = stageStringId },
                onError = { errorMessage -> _updateError.value = errorMessage }
            )
        }
    }
}