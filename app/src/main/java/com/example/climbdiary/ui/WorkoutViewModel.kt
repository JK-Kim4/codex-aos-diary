package com.example.climbdiary.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.climbdiary.data.FontOption
import com.example.climbdiary.data.SettingsRepository
import com.example.climbdiary.data.ThemeMode
import com.example.climbdiary.data.UserSettings
import com.example.climbdiary.data.WorkoutEntryEntity
import com.example.climbdiary.data.WorkoutRepository
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WorkoutViewModel(
    private val repository: WorkoutRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _visibleMonth = MutableStateFlow(YearMonth.now())

    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()
    val visibleMonth: StateFlow<YearMonth> = _visibleMonth.asStateFlow()

    val entriesForSelectedDate: StateFlow<List<WorkoutEntryEntity>> =
        _selectedDate.flatMapLatest { date ->
            repository.entriesForDate(date.toEpochDay())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val datesWithEntries: StateFlow<Set<LocalDate>> =
        repository.datesWithEntries()
            .map { dates -> dates.map(LocalDate::ofEpochDay).toSet() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val settings: StateFlow<UserSettings> =
        settingsRepository.settings
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        _visibleMonth.value = YearMonth.from(date)
    }

    fun showPreviousMonth() {
        _visibleMonth.value = _visibleMonth.value.minusMonths(1)
    }

    fun showNextMonth() {
        _visibleMonth.value = _visibleMonth.value.plusMonths(1)
    }

    fun addEntry(date: LocalDate, title: String, details: String) {
        val entry = WorkoutEntryEntity(
            dateEpochDay = date.toEpochDay(),
            title = title.trim(),
            details = details.trim(),
            createdAtEpochMillis = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.insertEntry(entry)
        }
        _selectedDate.value = date
    }

    suspend fun getEntryById(id: Long): WorkoutEntryEntity? = repository.getEntryById(id)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setShowCalendarMarkers(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setShowCalendarMarkers(enabled)
        }
    }

    fun setTextSizeSp(sizeSp: Float) {
        viewModelScope.launch {
            settingsRepository.setTextSizeSp(sizeSp)
        }
    }

    fun setFontOption(option: FontOption) {
        viewModelScope.launch {
            settingsRepository.setFontOption(option)
        }
    }

    fun setCustomFontUri(uri: String?) {
        viewModelScope.launch {
            settingsRepository.setCustomFontUri(uri)
        }
    }
}

class WorkoutViewModelFactory(
    private val repository: WorkoutRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WorkoutViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WorkoutViewModel(repository, settingsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
