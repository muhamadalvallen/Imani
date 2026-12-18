package id.imani.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.imani.app.ImaniApplication
import id.imani.app.data.local.entity.ActivityEntity
import id.imani.app.data.local.entity.ActivityLogEntity
import id.imani.app.data.repository.WorshipRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class WorshipItemUi(
    val activity: ActivityEntity,
    val todayLog: ActivityLogEntity?
) {
    val isRecorded: Boolean get() = todayLog != null
    val currentValue: Double get() = todayLog?.value ?: 0.0
    val statusText: String get() = if (isRecorded) "Tercatat" else "Belum dicatat"
}

data class WorshipUiState(
    val todayDate: String = LocalDate.now().toString(),
    val prayers: List<WorshipItemUi> = emptyList(),
    val customActivities: List<WorshipItemUi> = emptyList(),
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class WorshipViewModel(
    private val repository: WorshipRepository
) : ViewModel() {

    private val currentDateFlow = MutableStateFlow(LocalDate.now().toString())

    val uiState: StateFlow<WorshipUiState> = currentDateFlow
        .flatMapLatest { date ->
            combine(
                repository.observeActiveActivities(),
                repository.observeLogsForDate(date)
            ) { activities, logs ->
                val logsByActivityId = logs.associateBy { it.activityId }
                val prayers = activities
                    .filter { it.category == WorshipRepository.CATEGORY_SALAT_WAJIB }
                    .sortedBy { it.createdAt }
                    .map { WorshipItemUi(it, logsByActivityId[it.id]) }
                val custom = activities
                    .filter { it.category != WorshipRepository.CATEGORY_SALAT_WAJIB }
                    .map { WorshipItemUi(it, logsByActivityId[it.id]) }

                WorshipUiState(
                    todayDate = date,
                    prayers = prayers,
                    customActivities = custom,
                    isLoading = false
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WorshipUiState()
        )

    fun refreshDate() {
        val today = LocalDate.now().toString()
        if (currentDateFlow.value != today) {
            currentDateFlow.value = today
        }
    }

    fun toggleChecklist(item: WorshipItemUi) {
        viewModelScope.launch {
            repository.toggleChecklistLog(
                activityId = item.activity.id,
                logDate = currentDateFlow.value,
                isCurrentlyRecorded = item.isRecorded
            )
        }
    }

    fun incrementCounter(item: WorshipItemUi) {
        viewModelScope.launch {
            val next = item.currentValue + 1.0
            repository.setCounterLog(
                activityId = item.activity.id,
                logDate = currentDateFlow.value,
                newValue = next
            )
        }
    }

    fun decrementCounter(item: WorshipItemUi) {
        viewModelScope.launch {
            val next = (item.currentValue - 1.0).coerceAtLeast(0.0)
            repository.setCounterLog(
                activityId = item.activity.id,
                logDate = currentDateFlow.value,
                newValue = next
            )
        }
    }

    fun createCustomActivity(
        name: String,
        trackingType: String,
        unit: String?,
        targetValue: Double?
    ) {
        viewModelScope.launch {
            repository.createCustomActivity(
                name = name,
                trackingType = trackingType,
                unit = unit,
                targetValue = targetValue
            )
        }
    }

    fun updateCustomActivity(
        activityId: String,
        name: String,
        trackingType: String,
        unit: String?,
        targetValue: Double?
    ) {
        viewModelScope.launch {
            repository.updateCustomActivity(
                activityId = activityId,
                name = name,
                trackingType = trackingType,
                unit = unit,
                targetValue = targetValue
            )
        }
    }

    fun archiveActivity(activityId: String) {
        viewModelScope.launch {
            repository.archiveActivity(activityId)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as ImaniApplication
                WorshipViewModel(app.container.worshipRepository)
            }
        }
    }
}
