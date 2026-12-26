package id.cegahku.app.ui.recommendation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.cegahku.app.data.DemoRepository
import id.cegahku.app.data.model.Recommendation
import id.cegahku.app.ui.components.MutedText
import id.cegahku.app.ui.components.SoftCard
import id.cegahku.app.ui.theme.AppBackground
import id.cegahku.app.ui.theme.BlueDark
import id.cegahku.app.ui.theme.BlueSoft
import id.cegahku.app.ui.theme.CardWhite

/**
 * Rekomendasi dari tenaga kesehatan. Pasien hanya melihat teks saran (gizi yang perlu ditambah, makanan yang
 * dianjurkan), bukan skor, kategori risiko, atau keputusan stunting.
 */
@Composable
fun RecommendationCard(rec: Recommendation, modifier: Modifier = Modifier) {
    SoftCard(modifier.fillMaxWidth(), BlueSoft) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Description, contentDescription = null, tint = BlueDark)
            Spacer(Modifier.width(8.dp))
            Text("Rekomendasi tenaga kesehatan", style = MaterialTheme.typography.titleSmall, color = BlueDark)
        }
        Text(rec.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(rec.text, style = MaterialTheme.typography.bodyMedium)
        MutedText("${rec.byName} · ${rec.byRole} · ${rec.date}")
    }
}

/** Riwayat rekomendasi yang pernah diterima, terbaru di atas. */
@Composable
fun HistoryScreen(onBack: () -> Unit, onOpen: (String) -> Unit) {
    val entries = DemoRepository.recommendations()
    Column(Modifier.fillMaxSize().background(AppBackground).windowInsetsPadding(WindowInsets.statusBars)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Kembali") }
            Text("Riwayat rekomendasi", style = MaterialTheme.typography.titleMedium)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (entries.isEmpty()) {
                item { MutedText("Belum ada rekomendasi. Mulai dari cek gejala dan asupan.") }
            }
            items(entries, key = { it.first.id }) { entry ->
                val consultation = entry.first
                val rec = entry.second
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CardWhite,
                    onClick = { onOpen(consultation.id) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(rec.title, style = MaterialTheme.typography.titleSmall)
                        MutedText(rec.text.lines().drop(1).firstOrNull()?.removePrefix("• ") ?: rec.text)
                        MutedText("${rec.byName} · ${rec.date}")
                    }
                }
            }
        }
    }
}

/** Satu rekomendasi lengkap, dengan jalan pintas ke chat. */
@Composable
fun RecommendationScreen(consultationId: String, onBack: () -> Unit, onOpenChat: (String) -> Unit) {
    val consultation = DemoRepository.findConsultation(consultationId)
    val rec = consultation?.recommendation
    Column(Modifier.fillMaxSize().background(AppBackground).windowInsetsPadding(WindowInsets.statusBars)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Kembali") }
            Text("Rekomendasi", style = MaterialTheme.typography.titleMedium)
        }
        if (consultation == null || rec == null) {
            Text("Rekomendasi tidak ditemukan.", modifier = Modifier.padding(20.dp))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { RecommendationCard(rec) }
                item {
                    Button(onClick = { onOpenChat(consultation.id) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Tanya ${consultation.worker.name} lewat chat")
                    }
                }
                item { MutedText("Rekomendasi ini bukan diagnosis. Kalau gejala bertambah berat, tekan SOS atau datang ke fasilitas kesehatan.") }
            }
        }
    }
}
