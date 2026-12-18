package id.imani.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.imani.app.ui.components.ScreenHeader
import id.imani.app.ui.components.SectionHeading
import id.imani.app.ui.components.SoftCard

private data class PrayerPreview(val name: String, val recorded: Boolean)
private data class ActivityPreview(val name: String, val progress: String, val detail: String)

@Composable
fun WorshipScreen(contentPadding: PaddingValues) {
    var showAddInfo by remember { mutableStateOf(false) }
    val prayers = listOf(
        PrayerPreview("Subuh", true),
        PrayerPreview("Zuhur", true),
        PrayerPreview("Asar", false),
        PrayerPreview("Magrib", false),
        PrayerPreview("Isya", false)
    )
    val activities = listOf(
        ActivityPreview("Membaca Al-Qur'an", "3 / 5", "halaman · contoh data"),
        ActivityPreview("Dzikir pagi", "Selesai", "checklist · contoh data"),
        ActivityPreview("Belajar agama", "15", "menit · contoh data")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ScreenHeader("Worship", "Catat aktivitas sesuai kebiasaanmu.")

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeading("Salat lima waktu")
            SoftCard {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    prayers.forEachIndexed { index, prayer ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (prayer.recorded) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (prayer.recorded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                prayer.name,
                                modifier = Modifier.weight(1f).padding(start = 12.dp),
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                if (prayer.recorded) "Tercatat" else "Belum dicatat",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (index != prayers.lastIndex) {
                            androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        }
                    }
                }
            }
            Text(
                "Status di atas hanya contoh tampilan, bukan catatan ibadah sebenarnya.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeading("My Activities")
            activities.forEach { activity ->
                SoftCard {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(activity.name, fontWeight = FontWeight.SemiBold)
                            Text(activity.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(activity.progress, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { showAddInfo = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Text("  Tambah aktivitas")
        }
        Spacer(Modifier.height(4.dp))
    }

    if (showAddInfo) {
        AlertDialog(
            onDismissRequest = { showAddInfo = false },
            title = { Text("Custom activity") },
            text = {
                Text("Form tambah, edit, dan hapus aktivitas akan dihubungkan ke Room pada tahap implementasi database. Untuk sekarang, layar ini masih memakai data contoh.")
            },
            confirmButton = {
                TextButton(onClick = { showAddInfo = false }) { Text("Mengerti") }
            }
        )
    }
}
