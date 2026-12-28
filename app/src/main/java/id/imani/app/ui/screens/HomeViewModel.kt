package id.imani.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.imani.app.ImaniApplication
import id.imani.app.data.local.entity.ActivityEntity
import id.imani.app.data.local.entity.ActivityLogEntity
import id.imani.app.data.local.entity.ReflectionEntity
import id.imani.app.data.repository.ReflectionRepository
import id.imani.app.data.repository.WorshipRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class LatestReflectionSummary(
    val id: String,
    val entryDateFormatted: String,
    val title: String?,
    val excerpt: String
)

data class HomeUiState(
    val todayDate: LocalDate = LocalDate.now(),
    val recordedPrayerCount: Int = 0,
    val totalPrayerCount: Int = 0,
    val recordedCustomCount: Int = 0,
    val totalCustomCount: Int = 0,
    val latestReflection: LatestReflectionSummary? = null,
    val isLoading: Boolean = true
) {
    val prayerProgress: Float
        get() = if (totalPrayerCount > 0) {
            recordedPrayerCount.toFloat() / totalPrayerCount.toFloat()
        } else {
            0f
        }

    val unrecordedPrayerCount: Int
        get() = (totalPrayerCount - recordedPrayerCount).coerceAtLeast(0)

    val prayerSummaryText: String
        get() = if (totalPrayerCount == 0) {
            "Belum ada daftar salat aktif"
        } else {
            "$recordedPrayerCount dari $totalPrayerCount tercatat"
        }

    val customSummaryText: String
        get() = if (totalCustomCount == 0) {
            "Belum ada aktivitas ibadah custom"
        } else {
            "$recordedCustomCount dari $totalCustomCount tercatat"
        }
}

class HomeViewModel(
    worshipRepository: WorshipRepository,
    reflectionRepository: ReflectionRepository,
    todayProvider: () -> LocalDate = { LocalDate.now() }
) : ViewModel() {

    private val today: LocalDate = todayProvider()

    // shortcut: today is captured once per ViewModel lifetime; add a midnight/resume refresh if the app stays open overnight.
    val uiState: StateFlow<HomeUiState> = combine(
        worshipRepository.observeActiveActivities(),
        worshipRepository.observeLogsForDate(today.toString()),
        reflectionRepository.observeAll()
    ) { activities, logs, reflections ->
        buildHomeUiState(
            today = today,
            activities = activities,
            todayLogs = logs,
            reflections = reflections
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(todayDate = today)
    )

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as ImaniApplication
                HomeViewModel(
                    worshipRepository = app.container.worshipRepository,
                    reflectionRepository = app.container.reflectionRepository
                )
            }
        }
    }
}

internal fun buildHomeUiState(
    today: LocalDate,
    activities: List<ActivityEntity>,
    todayLogs: List<ActivityLogEntity>,
    reflections: List<ReflectionEntity>
): HomeUiState {
    val activeActivities = activities.filter { !it.isArchived }
    val todayKey = today.toString()
    val recordedActivityIds = todayLogs
        .asSequence()
        .filter { !it.isDeleted && it.logDate == todayKey }
        .map { it.activityId }
        .toSet()

    val prayers = activeActivities.filter { it.category == WorshipRepository.CATEGORY_SALAT_WAJIB }
    val customActivities = activeActivities.filter { it.category != WorshipRepository.CATEGORY_SALAT_WAJIB }

    val latestEntry = reflections
        .asSequence()
        .filter { !it.isDeleted }
        .maxWithOrNull(
            compareBy<ReflectionEntity> { it.entryDate }
                .thenBy { it.updatedAt }
        )

    val latestSummary = latestEntry?.let { entry ->
        LatestReflectionSummary(
            id = entry.id,
            entryDateFormatted = formatReflectionDate(entry.entryDate),
            title = entry.title?.trim()?.takeIf { it.isNotEmpty() },
            excerpt = buildReflectionExcerpt(entry.content)
        )
    }

    return HomeUiState(
        todayDate = today,
        recordedPrayerCount = prayers.count { it.id in recordedActivityIds },
        totalPrayerCount = prayers.size,
        recordedCustomCount = customActivities.count { it.id in recordedActivityIds },
        totalCustomCount = customActivities.size,
        latestReflection = latestSummary,
        isLoading = false
    )
}

internal fun buildReflectionExcerpt(content: String, maxLength: Int = 120): String {
    val normalized = content.trim().replace(Regex("\\s+"), " ")
    if (normalized.length <= maxLength) return normalized
    return normalized.take(maxLength).trimEnd() + "…"
}
