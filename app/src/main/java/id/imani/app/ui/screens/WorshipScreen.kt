package id.imani.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.imani.app.data.local.entity.ActivityEntity
import id.imani.app.data.repository.WorshipRepository
import id.imani.app.ui.components.ScreenHeader
import id.imani.app.ui.components.SectionHeading
import id.imani.app.ui.components.SoftCard
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun WorshipScreen(
    contentPadding: PaddingValues,
    viewModel: WorshipViewModel = viewModel(factory = WorshipViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val historyState by viewModel.historyUiState.collectAsState()
    var showFormDialog by remember { mutableStateOf(false) }
    var editingActivity by remember { mutableStateOf<ActivityEntity?>(null) }
    var archivingActivity by remember { mutableStateOf<ActivityEntity?>(null) }
    var loggingNumericItem by remember { mutableStateOf<WorshipItemUi?>(null) }
    var loggingNoteItem by remember { mutableStateOf<WorshipItemUi?>(null) }

    LaunchedEffect(Unit) {
        viewModel.refreshDate()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ScreenHeader("Worship", "Catat aktivitas sesuai kebiasaanmu")

        DateSelectorCard(
            selectedDate = uiState.selectedDate,
            isToday = uiState.isToday,
            canGoNext = uiState.canGoNext,
            onPreviousDay = { viewModel.selectPreviousDay() },
            onNextDay = { viewModel.selectNextDay() },
            onSelectToday = { viewModel.selectToday() }
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeading("Salat lima waktu")
            SoftCard {
                if (uiState.isLoading && uiState.prayers.isEmpty()) {
                    Text(
                        text = "Memuat daftar salat...",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        uiState.prayers.forEachIndexed { index, prayer ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .clickable { viewModel.toggleChecklist(prayer) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (prayer.isRecorded) {
                                        Icons.Default.CheckCircle
                                    } else {
                                        Icons.Default.RadioButtonUnchecked
                                    },
                                    contentDescription = prayer.statusText,
                                    tint = if (prayer.isRecorded) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Text(
                                    text = prayer.activity.name,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 12.dp),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = prayer.statusText,
                                    color = if (prayer.isRecorded) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                                IconButton(
                                    onClick = { viewModel.openHistory(prayer.activity) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = "Riwayat ${prayer.activity.name}",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (index != uiState.prayers.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeading("My Activities")
            if (!uiState.isLoading && uiState.customActivities.isEmpty()) {
                SoftCard {
                    Text(
                        text = "Belum ada aktivitas custom. Tambahkan aktivitas sesuai kebiasaanmu.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                uiState.customActivities.forEach { item ->
                    CustomActivityCard(
                        item = item,
                        onToggleChecklist = { viewModel.toggleChecklist(item) },
                        onIncrement = { viewModel.incrementCounter(item) },
                        onDecrement = { viewModel.decrementCounter(item) },
                        onOpenNumericInput = { loggingNumericItem = item },
                        onOpenNoteInput = { loggingNoteItem = item },
                        onHistory = { viewModel.openHistory(item.activity) },
                        onEdit = {
                            editingActivity = item.activity
                            showFormDialog = true
                        }
                    )
                }
            }
        }

        OutlinedButton(
            onClick = {
                editingActivity = null
                showFormDialog = true
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Text("  Tambah aktivitas")
        }
        Spacer(Modifier.height(4.dp))
    }

    if (showFormDialog) {
        ActivityFormDialog(
            initialActivity = editingActivity,
            onDismiss = {
                showFormDialog = false
                editingActivity = null
            },
            onSave = { name, trackingType, unit, targetValue ->
                val current = editingActivity
                if (current == null) {
                    viewModel.createCustomActivity(name, trackingType, unit, targetValue)
                } else {
                    viewModel.updateCustomActivity(current.id, name, trackingType, unit, targetValue)
                }
                showFormDialog = false
                editingActivity = null
            },
            onRequestArchive = { activity ->
                showFormDialog = false
                editingActivity = null
                archivingActivity = activity
            }
        )
    }

    archivingActivity?.let { activity ->
        AlertDialog(
            onDismissRequest = { archivingActivity = null },
            title = { Text("Arsipkan aktivitas?") },
            text = {
                Text("\"${activity.name}\" akan disembunyikan dari daftar harian. Catatan yang sudah tersimpan tetap aman.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.archiveActivity(activity.id)
                        archivingActivity = null
                    }
                ) {
                    Text("Arsipkan", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { archivingActivity = null }) {
                    Text("Batal")
                }
            }
        )
    }

    historyState?.let { history ->
        ActivityHistoryDialog(
            history = history,
            onDismiss = { viewModel.closeHistory() }
        )
    }

    loggingNumericItem?.let { item ->
        LogValueDialog(
            item = item,
            onDismiss = { loggingNumericItem = null },
            onSave = { value ->
                viewModel.saveNumericLog(item, value)
                loggingNumericItem = null
            },
            onClear = {
                viewModel.clearLog(item)
                loggingNumericItem = null
            }
        )
    }

    loggingNoteItem?.let { item ->
        LogNoteDialog(
            item = item,
            onDismiss = { loggingNoteItem = null },
            onSave = { note ->
                viewModel.saveNoteLog(item, note)
                loggingNoteItem = null
            },
            onClear = {
                viewModel.clearLog(item)
                loggingNoteItem = null
            }
        )
    }
}

@Composable
private fun DateSelectorCard(
    selectedDate: LocalDate,
    isToday: Boolean,
    canGoNext: Boolean,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onSelectToday: () -> Unit
) {
    SoftCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onPreviousDay) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Hari sebelumnya"
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isToday) "Hari ini" else formatRelativeLabel(selectedDate),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = formatIndonesianFullDate(selectedDate),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                IconButton(
                    onClick = onNextDay,
                    enabled = canGoNext
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Hari berikutnya"
                    )
                }
            }

            if (!isToday) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TextButton(
                        onClick = onSelectToday,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text("Hari ini")
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityHistoryDialog(
    history: ActivityHistoryUiState,
    onDismiss: () -> Unit
) {
    val isNotes = history.activity.trackingType == WorshipRepository.TYPE_NOTES

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Riwayat · ${history.activity.name}")
                Text(
                    text = "${history.entries.size} hari terakhir",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 340.dp)
            ) {
                items(history.entries, key = { it.date.toString() }) { entry ->
                    val statusLabel = formatHistoryStatusLabel(history.activity, entry)
                    val noteText = entry.log?.note?.trim().orEmpty()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatHistoryDate(entry.date),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = if (isNotes && entry.isRecorded) "Tercatat" else statusLabel,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (entry.isRecorded) FontWeight.Medium else FontWeight.Normal,
                                color = if (entry.isRecorded) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        if (isNotes && entry.isRecorded && noteText.isNotEmpty()) {
                            Text(
                                text = noteText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}

@Composable
private fun CustomActivityCard(
    item: WorshipItemUi,
    onToggleChecklist: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onOpenNumericInput: () -> Unit,
    onOpenNoteInput: () -> Unit,
    onHistory: () -> Unit,
    onEdit: () -> Unit
) {
    val activity = item.activity
    val type = activity.trackingType
    val isChecklist = type == WorshipRepository.TYPE_CHECKLIST
    val isCounter = type == WorshipRepository.TYPE_COUNTER
    val isNumericDialog = type == WorshipRepository.TYPE_QUANTITY || type == WorshipRepository.TYPE_DURATION
    val isNotes = type == WorshipRepository.TYPE_NOTES

    val cardClickModifier = when {
        isChecklist -> Modifier.clickable(onClick = onToggleChecklist)
        isNumericDialog -> Modifier.clickable(onClick = onOpenNumericInput)
        isNotes -> Modifier.clickable(onClick = onOpenNoteInput)
        else -> Modifier
    }

    SoftCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(cardClickModifier)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isChecklist) {
                Icon(
                    imageVector = if (item.isRecorded) {
                        Icons.Default.CheckCircle
                    } else {
                        Icons.Default.RadioButtonUnchecked
                    },
                    contentDescription = item.statusText,
                    tint = if (item.isRecorded) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(end = 12.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(activity.name, fontWeight = FontWeight.SemiBold)
                Text(
                    text = formatActivitySubtitle(item),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = if (item.isRecorded) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            if (isCounter) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onDecrement,
                        enabled = item.currentValue > 0.0,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Remove,
                            contentDescription = "Kurangi ${activity.name}"
                        )
                    }
                    Text(
                        text = formatCounterProgress(item),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    IconButton(
                        onClick = onIncrement,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Tambah ${activity.name}"
                        )
                    }
                }
            } else if (isNumericDialog || isNotes) {
                Text(
                    text = if (item.isRecorded) "Ubah" else "Catat",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            IconButton(
                onClick = onHistory,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Default.History,
                    contentDescription = "Riwayat ${activity.name}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = onEdit,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Edit ${activity.name}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActivityFormDialog(
    initialActivity: ActivityEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, trackingType: String, unit: String?, targetValue: Double?) -> Unit,
    onRequestArchive: (ActivityEntity) -> Unit
) {
    var name by remember(initialActivity) { mutableStateOf(initialActivity?.name.orEmpty()) }
    var trackingType by remember(initialActivity) {
        mutableStateOf(initialActivity?.trackingType ?: WorshipRepository.TYPE_CHECKLIST)
    }
    var targetText by remember(initialActivity) {
        mutableStateOf(initialActivity?.targetValue?.let(::formatNumber).orEmpty())
    }
    var unit by remember(initialActivity) { mutableStateOf(initialActivity?.unit.orEmpty()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val showTargetField = trackingType == WorshipRepository.TYPE_COUNTER ||
        trackingType == WorshipRepository.TYPE_QUANTITY ||
        trackingType == WorshipRepository.TYPE_DURATION
    val showUnitField = trackingType == WorshipRepository.TYPE_COUNTER ||
        trackingType == WorshipRepository.TYPE_QUANTITY

    val typeOptions = listOf(
        WorshipRepository.TYPE_CHECKLIST to "Checklist",
        WorshipRepository.TYPE_COUNTER to "Counter",
        WorshipRepository.TYPE_QUANTITY to "Jumlah",
        WorshipRepository.TYPE_DURATION to "Durasi",
        WorshipRepository.TYPE_NOTES to "Catatan"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialActivity == null) "Tambah aktivitas" else "Edit aktivitas")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorText = null
                    },
                    label = { Text("Nama aktivitas") },
                    singleLine = true,
                    isError = errorText != null && name.isBlank(),
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Tipe pencatatan",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        typeOptions.forEach { (typeValue, label) ->
                            FilterChip(
                                selected = trackingType == typeValue,
                                onClick = {
                                    trackingType = typeValue
                                    errorText = null
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                if (showTargetField) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = targetText,
                            onValueChange = {
                                targetText = it
                                errorText = null
                            },
                            label = {
                                Text(
                                    if (trackingType == WorshipRepository.TYPE_DURATION) {
                                        "Target menit (opsional)"
                                    } else {
                                        "Target (opsional)"
                                    }
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        if (showUnitField) {
                            OutlinedTextField(
                                value = unit,
                                onValueChange = {
                                    unit = it
                                    errorText = null
                                },
                                label = { Text("Satuan (opsional)") },
                                placeholder = { Text("halaman") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (initialActivity != null) {
                    TextButton(
                        onClick = { onRequestArchive(initialActivity) },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = "Arsipkan aktivitas",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when (val result = validateActivityForm(name, trackingType, unit, targetText)) {
                        is ValidationResult.Invalid -> errorText = result.message
                        is ValidationResult.Valid -> onSave(
                            result.value.name,
                            result.value.trackingType,
                            result.value.unit,
                            result.value.targetValue
                        )
                    }
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
private fun LogValueDialog(
    item: WorshipItemUi,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit,
    onClear: () -> Unit
) {
    val isDuration = item.activity.trackingType == WorshipRepository.TYPE_DURATION
    val unitLabel = if (isDuration) "menit" else item.activity.unit?.takeIf { it.isNotBlank() }
    val fieldLabel = if (isDuration) "Durasi" else "Jumlah"

    var valueText by remember(item) {
        mutableStateOf(if (item.isRecorded) formatNumber(item.currentValue) else "")
    }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(item.activity.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = valueText,
                    onValueChange = {
                        valueText = it
                        errorText = null
                    },
                    label = {
                        Text(if (unitLabel != null) "$fieldLabel ($unitLabel)" else fieldLabel)
                    },
                    placeholder = {
                        Text(if (isDuration) "Contoh: 15" else "Contoh: 3")
                    },
                    singleLine = true,
                    isError = errorText != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (item.isRecorded) {
                    TextButton(
                        onClick = onClear,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = "Hapus catatan hari ini",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when (val result = validatePositiveNumberInput(valueText, fieldLabel)) {
                        is ValidationResult.Invalid -> errorText = result.message
                        is ValidationResult.Valid -> onSave(result.value)
                    }
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
private fun LogNoteDialog(
    item: WorshipItemUi,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    onClear: () -> Unit
) {
    var noteText by remember(item) {
        mutableStateOf(item.todayLog?.note.orEmpty())
    }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(item.activity.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = {
                        noteText = it
                        errorText = null
                    },
                    label = { Text("Catatan harian") },
                    placeholder = { Text("Tulis catatan singkat...") },
                    minLines = 3,
                    maxLines = 5,
                    isError = errorText != null,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (item.isRecorded) {
                    TextButton(
                        onClick = onClear,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = "Hapus catatan hari ini",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when (val result = validateNoteInput(noteText)) {
                        is ValidationResult.Invalid -> errorText = result.message
                        is ValidationResult.Valid -> onSave(result.value)
                    }
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

private fun formatCounterProgress(item: WorshipItemUi): String {
    val current = formatNumber(item.currentValue)
    val target = item.activity.targetValue
    return if (target != null && target > 0.0) {
        "$current / ${formatNumber(target)}"
    } else {
        current
    }
}

private val indonesianLocale: Locale = Locale.forLanguageTag("id-ID")
private val fullDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", indonesianLocale)
private val shortHistoryDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEE, d MMM", indonesianLocale)

private fun formatIndonesianFullDate(date: LocalDate): String =
    date.format(fullDateFormatter)

private fun formatRelativeLabel(date: LocalDate, today: LocalDate = LocalDate.now()): String =
    when (date) {
        today -> "Hari ini"
        today.minusDays(1) -> "Kemarin"
        else -> date.toString()
    }

private fun formatHistoryDate(date: LocalDate, today: LocalDate = LocalDate.now()): String =
    when (date) {
        today -> "Hari ini · ${date.format(shortHistoryDateFormatter)}"
        today.minusDays(1) -> "Kemarin · ${date.format(shortHistoryDateFormatter)}"
        else -> date.format(shortHistoryDateFormatter)
    }
