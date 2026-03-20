package com.codetracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codetracker.data.models.*
import com.codetracker.data.repository.TrackerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
    object Idle : UiState<Nothing>()
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: TrackerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<CombinedStats>>(UiState.Idle)
    val uiState: StateFlow<UiState<CombinedStats>> = _uiState.asStateFlow()

    private val _settingsState = MutableStateFlow<UiState<UserSettings>>(UiState.Idle)
    val settingsState: StateFlow<UiState<UserSettings>> = _settingsState.asStateFlow()

    val settings: StateFlow<UserSettings> = repository.userSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    init {
        viewModelScope.launch {
            repository.userSettings.collect { settings ->
                if (settings.codeforcesHandle.isNotBlank() || settings.leetcodeUsername.isNotBlank()) {
                    refreshStats(settings)
                }
            }
        }
    }

    fun refreshStats() {
        viewModelScope.launch {
            val currentSettings = repository.userSettings.first()
            refreshStats(currentSettings)
        }
    }

    private suspend fun refreshStats(settings: UserSettings) {
        _uiState.value = UiState.Loading

        var cfStats: CodeforcesStats? = null
        var lcStats: LeetCodeStats? = null

        if (settings.codeforcesHandle.isNotBlank()) {
            repository.fetchCodeforcesStats(settings.codeforcesHandle)
                .onSuccess { cfStats = it }
        }

        if (settings.leetcodeUsername.isNotBlank()) {
            repository.fetchLeetCodeStats(settings.leetcodeUsername)
                .onSuccess { lcStats = it }
        }

        if (cfStats == null && lcStats == null &&
            (settings.codeforcesHandle.isNotBlank() || settings.leetcodeUsername.isNotBlank())) {
            _uiState.value = UiState.Error("Failed to fetch data. Check your usernames and internet connection.")
        } else {
            _uiState.value = UiState.Success(CombinedStats(lcStats, cfStats))
        }
    }

    fun saveSettings(settings: UserSettings) {
        viewModelScope.launch {
            repository.saveSettings(settings)
        }
    }
}
