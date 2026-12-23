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

    fun saveNumericLog(item: WorshipItemUi, value: Double) {
        viewModelScope.launch {
            repository.setNumericLog(
                activityId = item.activity.id,
                logDate = selectedDateFlow.value.toString(),
                newValue = value
            )
        }
    }

    fun saveNoteLog(item: WorshipItemUi, note: String) {
        viewModelScope.launch {
            repository.saveNoteLog(
                activityId = item.activity.id,
                logDate = selectedDateFlow.value.toString(),
                note = note
            )
        }
    }

    fun clearLog(item: WorshipItemUi) {
        viewModelScope.launch {
            repository.clearLog(
                activityId = item.activity.id,
                logDate = selectedDateFlow.value.toString()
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

internal sealed interface ValidationResult<out T> {
    data class Valid<T>(val value: T) : ValidationResult<T>
    data class Invalid(val message: String) : ValidationResult<Nothing>
}

internal data class ValidatedActivityForm(
    val name: String,
    val trackingType: String,
    val unit: String?,
    val targetValue: Double?
)

internal fun validateActivityForm(
    name: String,
    trackingType: String,
    unit: String,
    targetText: String
): ValidationResult<ValidatedActivityForm> {
    val trimmedName = name.trim()
    if (trimmedName.isEmpty()) {
        return ValidationResult.Invalid("Nama aktivitas wajib diisi.")
    }

    val supportsUnit = trackingType == WorshipRepository.TYPE_COUNTER ||
        trackingType == WorshipRepository.TYPE_QUANTITY
    val trimmedUnit = unit.trim()
    if (supportsUnit && unit.isNotEmpty() && trimmedUnit.isEmpty()) {
        return ValidationResult.Invalid("Satuan tidak boleh hanya berisi spasi.")
    }

    val supportsTarget = trackingType == WorshipRepository.TYPE_COUNTER ||
        trackingType == WorshipRepository.TYPE_QUANTITY ||
        trackingType == WorshipRepository.TYPE_DURATION
    val parsedTarget = if (supportsTarget && targetText.isNotEmpty()) {
        if (targetText.isBlank()) {
            return ValidationResult.Invalid("Target harus berupa angka lebih dari 0.")
        }
        val value = targetText.trim().replace(',', '.').toDoubleOrNull()
        if (value == null || value.isNaN() || value.isInfinite() || value <= 0.0) {
            return ValidationResult.Invalid("Target harus berupa angka lebih dari 0.")
        }
        value
    } else {
        null
    }

    val resolvedUnit = when (trackingType) {
        WorshipRepository.TYPE_COUNTER, WorshipRepository.TYPE_QUANTITY -> trimmedUnit.takeIf { it.isNotEmpty() }
        WorshipRepository.TYPE_DURATION -> "menit"
        else -> null
    }

    return ValidationResult.Valid(
        ValidatedActivityForm(
            name = trimmedName,
            trackingType = trackingType,
            unit = resolvedUnit,
            targetValue = parsedTarget
        )
    )
}

internal fun validatePositiveNumberInput(
    input: String,
    fieldLabel: String
): ValidationResult<Double> {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) {
        return ValidationResult.Invalid("$fieldLabel wajib diisi.")
    }
    val value = trimmed.replace(',', '.').toDoubleOrNull()
    if (value == null || value.isNaN() || value.isInfinite() || value <= 0.0) {
        return ValidationResult.Invalid("$fieldLabel harus berupa angka lebih dari 0.")
    }
    return ValidationResult.Valid(value)
}

internal fun validateNoteInput(input: String): ValidationResult<String> {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) {
        return ValidationResult.Invalid("Catatan tidak boleh kosong.")
    }
    return ValidationResult.Valid(trimmed)
}

internal fun formatNumber(value: Double): String =
    if (value % 1.0 == 0.0 && value <= Long.MAX_VALUE && value >= Long.MIN_VALUE) {
        value.toLong().toString()
    } else {
        value.toString()
    }

internal fun formatValueWithTargetAndUnit(
    value: Double,
    targetValue: Double?,
    unit: String?
): String {
    val current = formatNumber(value)
    val base = if (targetValue != null && targetValue > 0.0) {
        "$current / ${formatNumber(targetValue)}"
    } else {
        current
    }
    val unitLabel = unit?.trim()?.takeIf { it.isNotEmpty() }
    return if (unitLabel != null) "$base $unitLabel" else base
}

internal fun formatActivitySubtitle(item: WorshipItemUi): String {
    val activity = item.activity
    return when (activity.trackingType) {
        WorshipRepository.TYPE_COUNTER -> {
            val unitLabel = activity.unit?.takeIf { it.isNotBlank() }
            if (unitLabel != null) "${item.statusText} · $unitLabel" else item.statusText
        }
        WorshipRepository.TYPE_QUANTITY -> {
            if (item.isRecorded) {
                val formatted = formatValueWithTargetAndUnit(item.currentValue, activity.targetValue, activity.unit)
                "${item.statusText} · $formatted"
            } else {
                val unitLabel = activity.unit?.takeIf { it.isNotBlank() } ?: "jumlah"
                "${item.statusText} · $unitLabel"
            }
        }
        WorshipRepository.TYPE_DURATION -> {
            if (item.isRecorded) {
                val formatted = formatValueWithTargetAndUnit(item.currentValue, activity.targetValue, "menit")
                "${item.statusText} · $formatted"
            } else {
                "${item.statusText} · durasi (menit)"
            }
        }
        WorshipRepository.TYPE_NOTES -> {
            val notePreview = item.todayLog?.note?.trim()?.replace('\n', ' ')?.takeIf { it.isNotEmpty() }
            if (item.isRecorded && notePreview != null) {
                "${item.statusText} · $notePreview"
            } else {
                "${item.statusText} · catatan"
            }
        }
        else -> "${item.statusText} · checklist"
    }
}

internal fun formatHistoryStatusLabel(
    activity: ActivityEntity,
    entry: ActivityHistoryEntryUi
): String {
    if (!entry.isRecorded) return "Belum dicatat"
    return when (activity.trackingType) {
        WorshipRepository.TYPE_COUNTER,
        WorshipRepository.TYPE_QUANTITY -> {
            val formatted = formatValueWithTargetAndUnit(
                value = entry.log?.value ?: 0.0,
                targetValue = activity.targetValue,
                unit = activity.unit
            )
            "Tercatat · $formatted"
        }
        WorshipRepository.TYPE_DURATION -> {
            val formatted = formatValueWithTargetAndUnit(
                value = entry.log?.value ?: 0.0,
                targetValue = activity.targetValue,
                unit = "menit"
            )
            "Tercatat · $formatted"
        }
        WorshipRepository.TYPE_NOTES -> {
            val note = entry.log?.note?.trim().orEmpty()
            if (note.isNotEmpty()) "Tercatat · $note" else "Tercatat"
        }
        else -> "Tercatat"
    }
}
