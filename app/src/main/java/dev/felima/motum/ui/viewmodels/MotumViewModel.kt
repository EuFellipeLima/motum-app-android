package dev.felima.motum.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.felima.motum.data.repository.MotumRepository
import kotlinx.coroutines.launch

class MotumViewModel(
    private val repository: MotumRepository
) : ViewModel() {
    fun syncDatabase() {
        viewModelScope.launch {
            repository.checkAndSyncDatabase()
        }
    }
}