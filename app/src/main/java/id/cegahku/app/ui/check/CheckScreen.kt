package id.cegahku.app.ui.check

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.cegahku.app.data.DemoRepository
import id.cegahku.app.data.model.AnswerLevel
import id.cegahku.app.ui.components.MutedText
import id.cegahku.app.ui.components.SoftCard
import id.cegahku.app.ui.theme.AppBackground
import id.cegahku.app.ui.theme.Blue
import id.cegahku.app.ui.theme.BlueDark
import id.cegahku.app.ui.theme.BlueSoft
import id.cegahku.app.ui.theme.CardWhite

/**
 * Cek gejala dan asupan: orang tua menjawab pertanyaan tentang gejala, riwayat penyakit, lingkungan, dan asupan makan anak.
 * Data ibu (tinggi, LILA, Hb, penyakit, risiko) tidak diisi di sini karena diisi tenaga kesehatan.
 * Jawaban dikirim ke tenaga kesehatan; hasilnya berupa rekomendasi, bukan diagnosis.
 */
@Composable
fun CheckScreen(onBack: () -> Unit, onSubmitted: (String) -> Unit) {
    val repo = DemoRepository
    val answers = remember { mutableStateMapOf<String, AnswerLevel>() }
    var note by remember { mutableStateOf("") }
    val groups = repo.checkQuestions.groupBy { it.group }
    val total = repo.checkQuestions.size

    Column(Modifier.fillMaxSize().background(AppBackground).windowInsetsPadding(WindowInsets.statusBars).imePadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Kembali") }
            Text("Cek gejala dan asupan", style = MaterialTheme.typography.titleMedium)
        }
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SoftCard(Modifier.fillMaxWidth()) {
                    Text("Untuk ${repo.child.name} · ${repo.latest().ageMonths} bulan", style = MaterialTheme.typography.titleSmall)
                    MutedText("Jawaban dikirim ke tenaga kesehatan untuk ditinjau. Setelah rekomendasi diterima, chat dengan tenaga kesehatan terbuka.")
                    MutedText("Data ibu (tinggi, LILA, Hb, penyakit) diisi oleh tenaga kesehatan, jadi tidak perlu Anda isi.")
                }
            }
            groups.forEach { (group, questions) ->
                item(key = "group-$group") {
                    Text(group, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
                }
                items(questions, key = { it.id }) { q ->
                    QuestionCard(text = q.text, selected = answers[q.id], onSelect = { answers[q.id] = it })
                }
            }
            item {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Keluhan lain (boleh dikosongkan)") },
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardWhite,
                        unfocusedContainerColor = CardWhite,
                        focusedBorderColor = Blue,
                        unfocusedBorderColor = BlueSoft,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4,
                )
            }
        }
        Column(
            Modifier.fillMaxWidth().background(CardWhite).navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = { onSubmitted(repo.submitCheck(answers.toMap(), note)) },
                enabled = answers.size == total,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (answers.size == total) "Kirim ke tenaga kesehatan" else "Jawab semua pertanyaan (${answers.size}/$total)")
            }
            MutedText("Hasilnya berupa rekomendasi dari tenaga kesehatan, bukan diagnosis.")
        }
    }
}

@Composable
private fun QuestionCard(text: String, selected: AnswerLevel?, onSelect: (AnswerLevel) -> Unit) {
    SoftCard(Modifier.fillMaxWidth()) {
        Text(text, style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AnswerLevel.values().forEach { level ->
                val on = selected == level
                Surface(shape = RoundedCornerShape(12.dp), color = if (on) Blue else BlueSoft, onClick = { onSelect(level) }) {
                    Text(
                        level.label,
                        color = if (on) CardWhite else BlueDark,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}
