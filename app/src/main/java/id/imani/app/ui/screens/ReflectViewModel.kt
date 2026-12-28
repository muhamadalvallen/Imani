package id.imani.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.imani.app.ImaniApplication
import id.imani.app.data.local.entity.ReflectionEntity
import id.imani.app.data.repository.ReflectionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class ReflectUiState(
    val entries: List<ReflectionEntity> = emptyList(),
    val isLoading: Boolean = true
)

class ReflectViewModel(
    private val repository: ReflectionRepository
) : ViewModel() {

    val uiState: StateFlow<ReflectUiState> = repository.observeAll()
        .map { entries ->
            ReflectUiState(entries = entries, isLoading = false)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ReflectUiState()
        )

    fun saveEntry(
        editingEntryId: String?,
        title: String?,
        content: String
    ) {
        viewModelScope.launch {
            if (editingEntryId == null) {
                repository.createEntry(title = title, content = content)
            } else {
                repository.updateEntry(
                    entryId = editingEntryId,
                    title = title,
                    content = content
                )
            }
        }
    }

    fun deleteEntry(entryId: String) {
        viewModelScope.launch {
            repository.deleteEntry(entryId)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as ImaniApplication
                ReflectViewModel(app.container.reflectionRepository)
            }
        }
    }
}

internal data class ValidatedReflectionInput(
    val title: String?,
    val content: String
)

internal fun validateReflectionInput(
    title: String,
    content: String
): ValidationResult<ValidatedReflectionInput> {
    val trimmedContent = content.trim()
    if (trimmedContent.isEmpty()) {
        return ValidationResult.Invalid("Isi jurnal tidak boleh kosong.")
    }
    return ValidationResult.Valid(
        ValidatedReflectionInput(
            title = title.trim().takeIf { it.isNotEmpty() },
            content = trimmedContent
        )
    )
}

private val reflectionIndonesianLocale: Locale = Locale.forLanguageTag("id-ID")
private val reflectionDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", reflectionIndonesianLocale)

internal fun formatReflectionDate(entryDate: String): String =
    runCatching { LocalDate.parse(entryDate).format(reflectionDateFormatter) }
        .getOrDefault(entryDate)
