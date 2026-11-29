package dev.felima.motum.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.felima.motum.R
import dev.felima.motum.data.remote.dto.VersionDto
import dev.felima.motum.data.repository.MotumRepository
import dev.felima.motum.data.repository.UpdateCheckResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MotumViewModel(
    private val repository: MotumRepository
) : ViewModel() {

    private val _updateInfo = MutableStateFlow<VersionDto?>(null)
    val updateInfo: StateFlow<VersionDto?> = _updateInfo.asStateFlow()

    private val _isSchemaIncompatible = MutableStateFlow(false)
    val isSchemaIncompatible: StateFlow<Boolean> = _isSchemaIncompatible.asStateFlow()

    private val _downloadProgress = MutableStateFlow(0f)
    val downloadProgress: StateFlow<Float> = _downloadProgress.asStateFlow()

    private val _currentStage = MutableStateFlow(R.string.updater_stage_connecting)
    val currentStage: StateFlow<Int> = _currentStage.asStateFlow()

    private val _updateError = MutableStateFlow<String?>(null)
    val updateError: StateFlow<String?> = _updateError.asStateFlow()

    var hasAutoOpened = false

    fun resetUpdateState() {
        _updateInfo.value = null
        _isSchemaIncompatible.value = false
        _downloadProgress.value = 0f
        _updateError.value = null
    }

    fun checkForUpdates() {
        viewModelScope.launch {
            when (val result = repository.checkAvailability()) {
                is UpdateCheckResult.UpdateAvailable -> {
                    _isSchemaIncompatible.value = false
                    _updateInfo.value = result.version
                }

                is UpdateCheckResult.IncompatibleAppRequired -> {
                    _isSchemaIncompatible.value = true
                    _updateInfo.value = result.version
                }

                UpdateCheckResult.UpToDate -> {
                    _isSchemaIncompatible.value = false
                    _updateInfo.value = null
                }
            }
        }
    }

    fun startUpdate() {
        if (_isSchemaIncompatible.value) return

        _downloadProgress.value = 0f
        _updateError.value = null

        val version = _updateInfo.value
        if (version == null) {
            _updateError.value = "No update available"
            return
        }

        viewModelScope.launch {
            repository.syncDatabase(
                version = version,
                onProgress = { progress -> _downloadProgress.value = progress },
                onStageChange = { stageStringId -> _currentStage.value = stageStringId },
                onError = { errorMessage -> _updateError.value = errorMessage }
            )
        }
    }
}