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
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import id.imani.app.ui.components.Eyebrow
import id.imani.app.ui.components.ScreenHeader
import id.imani.app.ui.components.SectionHeading
import id.imani.app.ui.components.SoftCard

private data class LessonPreview(
    val title: String,
    val category: String,
    val duration: String,
    val summary: String
)

@Composable
fun LearnScreen(contentPadding: PaddingValues) {
    val categories = listOf("Semua", "Aqidah", "Fiqih", "Akhlak", "Al-Qur'an", "Hadis", "Sirah")
    val lessons = listOf(
        LessonPreview("Mengenal dasar-dasar iman", "Aqidah", "6 menit baca", "Pengantar untuk memahami enam rukun iman dan maknanya dalam kehidupan."),
        LessonPreview("Memahami makna tawakal", "Akhlak", "5 menit baca", "Mengenal tawakal, ikhtiar, dan bagaimana keduanya saling berkaitan."),
        LessonPreview("Pengantar thaharah", "Fiqih", "8 menit baca", "Mengenal konsep bersuci sebagai bagian dari fiqih ibadah.")
    )

    var selectedCategory by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedLesson by remember { mutableStateOf<LessonPreview?>(null) }

    val filteredLessons = lessons.filter { lesson ->
        (selectedCategory == "Semua" || lesson.category == selectedCategory) &&
            (searchQuery.isBlank() || lesson.title.contains(searchQuery, ignoreCase = true))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        ScreenHeader("Learn", "Perluas wawasan Islam, selangkah demi selangkah.")

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Cari materi atau topik...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeading("Continue Learning")
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Eyebrow("LEARNING PATH")
                    Text("Mengenal dasar-dasar Islam", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text("Jalur pengantar untuk membangun pemahaman dasar.", style = MaterialTheme.typography.bodyMedium)
                    Text("Contoh tampilan · progres belajar belum disimpan", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeading("Explore by Category")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.take(4).forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.drop(4).forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) }
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeading("Recommended Materials")
            if (filteredLessons.isEmpty()) {
                Text("Tidak ada materi yang cocok dengan pencarian ini.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                filteredLessons.forEach { lesson ->
                    SoftCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Eyebrow(lesson.category)
                                Text(lesson.title, fontWeight = FontWeight.SemiBold)
                                Text(lesson.duration, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            TextButton(onClick = { selectedLesson = lesson }) {
                                Text("Buka")
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    selectedLesson?.let { lesson ->
        AlertDialog(
            onDismissRequest = { selectedLesson = null },
            title = { Text(lesson.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Eyebrow(lesson.category)
                    Text(lesson.summary)
                    Text("Materi dan referensi lengkap akan diisi melalui proses kurasi konten. Ini masih data contoh.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BookmarkBorder, contentDescription = null)
                        Text("  Bookmark akan tersedia setelah penyimpanan lokal dihubungkan.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedLesson = null }) { Text("Tutup") }
            }
        )
    }
}
