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
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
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
    val selectedDate: LocalDate = LocalDate.now(),
    val isToday: Boolean = true,
    val canGoNext: Boolean = false,
    val prayers: List<WorshipItemUi> = emptyList(),
    val customActivities: List<WorshipItemUi> = emptyList(),
    val isLoading: Boolean = true
)

data class ActivityHistoryEntryUi(
    val date: LocalDate,
    val log: ActivityLogEntity?
) {
    val isRecorded: Boolean get() = log != null
    val statusText: String get() = if (isRecorded) "Tercatat" else "Belum dicatat"
}

data class ActivityHistoryUiState(
    val activity: ActivityEntity,
    val entries: List<ActivityHistoryEntryUi> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class WorshipViewModel(
    private val repository: WorshipRepository,
    private val todayProvider: () -> LocalDate = { LocalDate.now() }
) : ViewModel() {

    private val selectedDateFlow = MutableStateFlow(todayProvider())
    private val historyActivityFlow = MutableStateFlow<ActivityEntity?>(null)

    val uiState: StateFlow<WorshipUiState> = selectedDateFlow
        .flatMapLatest { date ->
            combine(
                repository.observeActiveActivities(),
                repository.observeLogsForDate(date.toString())
            ) { activities, logs ->
                val today = todayProvider()
                val logsByActivityId = logs.associateBy { it.activityId }
                val prayers = activities
                    .filter { it.category == WorshipRepository.CATEGORY_SALAT_WAJIB }
                    .sortedBy { it.createdAt }
                    .map { WorshipItemUi(it, logsByActivityId[it.id]) }
                val custom = activities
                    .filter { it.category != WorshipRepository.CATEGORY_SALAT_WAJIB }
                    .map { WorshipItemUi(it, logsByActivityId[it.id]) }

                WorshipUiState(
                    selectedDate = date,
                    isToday = date == today,
                    canGoNext = date.isBefore(today),
                    prayers = prayers,
                    customActivities = custom,
                    isLoading = false
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WorshipUiState(selectedDate = todayProvider())
        )

    val historyUiState: StateFlow<ActivityHistoryUiState?> = historyActivityFlow
        .flatMapLatest { activity ->
            if (activity == null) {
                flowOf(null)
            } else {
                repository.observeActivityHistory(activity.id).map { logs ->
                    buildActivityHistory(
                        activity = activity,
                        logs = logs,
                        endDate = todayProvider(),
                        days = HISTORY_DAYS
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    fun refreshDate() {
        val clamped = clampToToday(selectedDateFlow.value, todayProvider())
        if (selectedDateFlow.value != clamped) {
            selectedDateFlow.value = clamped
        }
    }

    fun selectPreviousDay() {
        selectedDateFlow.value = selectedDateFlow.value.minusDays(1)
    }

    fun selectNextDay() {
        val next = clampToToday(selectedDateFlow.value.plusDays(1), todayProvider())
        if (selectedDateFlow.value != next) {
            selectedDateFlow.value = next
        }
    }

    fun selectToday() {
        selectedDateFlow.value = todayProvider()
    }

    fun openHistory(activity: ActivityEntity) {
        historyActivityFlow.value = activity
    }

    fun closeHistory() {
        historyActivityFlow.value = null
    }

    fun toggleChecklist(item: WorshipItemUi) {
        viewModelScope.launch {
            repository.toggleChecklistLog(
                activityId = item.activity.id,
                logDate = selectedDateFlow.value.toString(),
                isCurrentlyRecorded = item.isRecorded
            )
        }
    }

    fun incrementCounter(item: WorshipItemUi) {
        viewModelScope.launch {
            val next = item.currentValue + 1.0
            repository.setCounterLog(
                activityId = item.activity.id,
                logDate = selectedDateFlow.value.toString(),
                newValue = next
            )
        }
    }

    fun decrementCounter(item: WorshipItemUi) {
        viewModelScope.launch {
            val next = (item.currentValue - 1.0).coerceAtLeast(0.0)
            repository.setCounterLog(
                activityId = item.activity.id,
                logDate = selectedDateFlow.value.toString(),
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
        const val HISTORY_DAYS = 14

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as ImaniApplication
                WorshipViewModel(app.container.worshipRepository)
            }
        }
    }
}

internal fun clampToToday(candidate: LocalDate, today: LocalDate): LocalDate =
    if (candidate.isAfter(today)) today else candidate

internal fun buildActivityHistory(
    activity: ActivityEntity,
    logs: List<ActivityLogEntity>,
    endDate: LocalDate,
    days: Int = WorshipViewModel.HISTORY_DAYS
): ActivityHistoryUiState {
    val logsByDate = logs.associateBy { it.logDate }
    val entries = (0 until days).map { offset ->
        val date = endDate.minusDays(offset.toLong())
        ActivityHistoryEntryUi(
            date = date,
            log = logsByDate[date.toString()]
        )
    }
    return ActivityHistoryUiState(activity = activity, entries = entries)
}
