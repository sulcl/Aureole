package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.CuratedProgramCatalog
import com.example.data.prefs.PreferencesRepository
import com.example.domain.model.BandFilter
import com.example.domain.model.EntrainmentProgram
import com.example.domain.model.SessionUiState
import com.example.domain.model.UserPreferences
import com.example.engine.BinauralAudioEngine
import com.example.engine.HapticsHelper
import com.example.engine.SessionConductor
import com.example.engine.TorchEntrainmentEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application.applicationContext)
    private val torchEngine = TorchEntrainmentEngine(application.applicationContext)
    private val audioEngine = BinauralAudioEngine()
    private val hapticsHelper = HapticsHelper(application.applicationContext)

    val conductor = SessionConductor(
        torchEngine = torchEngine,
        audioEngine = audioEngine,
        hapticsHelper = hapticsHelper,
        scope = viewModelScope,
        onSessionCompleted = { program, minutes ->
            prefsRepo.recordSessionCompletion(program.id, minutes)
        },
    )

    val preferences: StateFlow<UserPreferences> = prefsRepo.userPreferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = UserPreferences(),
        )

    // Tracks whether initial DataStore read has finished so we never flash the safety gate on launch
    private val _prefsLoaded = MutableStateFlow(false)
    val prefsLoaded: StateFlow<Boolean> = _prefsLoaded.asStateFlow()

    val sessionState: StateFlow<SessionUiState> = conductor.state

    private val _selectedFilter = MutableStateFlow(BandFilter.ALL)
    val selectedFilter: StateFlow<BandFilter> = _selectedFilter.asStateFlow()

    private val _selectedProgram = MutableStateFlow(CuratedProgramCatalog.featuredProgram)
    val selectedProgram: StateFlow<EntrainmentProgram> = _selectedProgram.asStateFlow()

    private val _selectedDurationMinutes =
        MutableStateFlow(CuratedProgramCatalog.featuredProgram.defaultDurationMinutes)
    val selectedDurationMinutes: StateFlow<Int> = _selectedDurationMinutes.asStateFlow()

    private val _showSafetyReviewSheet = MutableStateFlow(false)
    val showSafetyReviewSheet: StateFlow<Boolean> = _showSafetyReviewSheet.asStateFlow()

    val hasTorchHardware: Boolean get() = conductor.hasTorchHardware
    val supportsVariableBrightness: Boolean get() = conductor.supportsVariableBrightness

    val featuredProgram: EntrainmentProgram = CuratedProgramCatalog.featuredProgram

    val filteredPrograms: StateFlow<List<EntrainmentProgram>> =
        combine(_selectedFilter, MutableStateFlow(CuratedProgramCatalog.programs)) { filter, all ->
            val bands = filter.matchingBands
            if (bands == null) all else all.filter { it.band in bands }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CuratedProgramCatalog.programs,
        )

    init {
        viewModelScope.launch {
            prefsRepo.userPreferences.collect { prefs ->
                _prefsLoaded.value = true
                conductor.syncPreferences(
                    droneVolume = prefs.droneVolume,
                    binauralVolume = prefs.binauralVolume,
                    maxTorchIntensity = prefs.maxTorchIntensity,
                    hapticsEnabled = prefs.hapticsEnabled,
                )
            }
        }
    }

    fun acceptSafetyScreening() {
        viewModelScope.launch {
            prefsRepo.setSafetyAccepted(true)
            _showSafetyReviewSheet.value = false
        }
    }

    fun openSafetyReview() {
        _showSafetyReviewSheet.value = true
    }

    fun dismissSafetyReview() {
        _showSafetyReviewSheet.value = false
    }

    fun selectFilter(filter: BandFilter) {
        _selectedFilter.value = filter
    }

    fun selectProgram(program: EntrainmentProgram) {
        _selectedProgram.value = program
        _selectedDurationMinutes.value = program.defaultDurationMinutes
    }

    fun selectDuration(minutes: Int) {
        _selectedDurationMinutes.value = minutes
    }

    fun openPreparation() {
        conductor.openPreparation(
            program = _selectedProgram.value,
            durationMinutes = _selectedDurationMinutes.value,
        )
    }

    fun runTestPulse() {
        conductor.runTestPulse()
    }

    fun startActiveSession() {
        conductor.startSession(
            program = _selectedProgram.value,
            durationMinutes = _selectedDurationMinutes.value,
        )
    }

    fun togglePauseSession() {
        conductor.togglePause()
    }

    fun wakeSessionHud() {
        conductor.wakeHud()
    }

    fun endSession() {
        conductor.stopSession()
    }

    fun pauseForBackground() {
        conductor.pauseForBackground()
    }

    fun updateDroneVolume(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        conductor.syncPreferences(
            droneVolume = clamped,
            binauralVolume = preferences.value.binauralVolume,
            maxTorchIntensity = preferences.value.maxTorchIntensity,
            hapticsEnabled = preferences.value.hapticsEnabled,
        )
        viewModelScope.launch { prefsRepo.setDroneVolume(clamped) }
    }

    fun updateBinauralVolume(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        conductor.syncPreferences(
            droneVolume = preferences.value.droneVolume,
            binauralVolume = clamped,
            maxTorchIntensity = preferences.value.maxTorchIntensity,
            hapticsEnabled = preferences.value.hapticsEnabled,
        )
        viewModelScope.launch { prefsRepo.setBinauralVolume(clamped) }
    }

    fun updateMaxTorchIntensity(value: Float) {
        val clamped = value.coerceIn(0.2f, 1f)
        conductor.syncPreferences(
            droneVolume = preferences.value.droneVolume,
            binauralVolume = preferences.value.binauralVolume,
            maxTorchIntensity = clamped,
            hapticsEnabled = preferences.value.hapticsEnabled,
        )
        viewModelScope.launch { prefsRepo.setMaxTorchIntensity(clamped) }
    }

    fun updateHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setHapticsEnabled(enabled) }
    }

    override fun onCleared() {
        super.onCleared()
        conductor.release()
    }
}
