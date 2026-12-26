package id.cegahku.app.ui.consultation

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.ui.text.style.TextAlign
import id.cegahku.app.ui.components.SoftCard
import id.cegahku.app.ui.recommendation.RecommendationCard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.cegahku.app.data.DemoRepository
import id.cegahku.app.data.model.ConsultationStatus
import id.cegahku.app.ui.components.Avatar
import id.cegahku.app.ui.components.MutedText
import id.cegahku.app.ui.components.SectionHeader
import id.cegahku.app.ui.theme.CardWhite
import id.cegahku.app.ui.theme.AppBackground
import id.cegahku.app.ui.theme.InkMuted
import id.cegahku.app.ui.theme.Blue
import id.cegahku.app.ui.theme.BlueDark
import id.cegahku.app.ui.theme.BlueSoft
import id.cegahku.app.ui.theme.StatusAmber
import id.cegahku.app.ui.theme.StatusGreen

@Composable
fun ConsultationScreen(onOpenChat: (String) -> Unit, onStartCheck: () -> Unit) {
    val repo = DemoRepository
    LazyColumn(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 130.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Text("Konsultasi", style = MaterialTheme.typography.headlineMedium)
                MutedText("Mulai dari cek gejala dan asupan. Chat terbuka setelah tenaga kesehatan mengirim rekomendasi.")
            }
        }
        item { SectionHeader("Percakapan") }
        items(repo.consultations, key = { it.id }) { c ->
            Surface(shape = RoundedCornerShape(22.dp), color = CardWhite, onClick = { onOpenChat(c.id) }, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Avatar(c.worker.initials)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(c.worker.name, style = MaterialTheme.typography.titleSmall)
                        MutedText(c.messages.lastOrNull()?.text ?: c.topic)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        c.status.label,
                        color = when (c.status) {
                            ConsultationStatus.Ditinjau -> StatusAmber
                            ConsultationStatus.Menunggu -> StatusAmber
                            ConsultationStatus.Dibalas -> Blue
                            ConsultationStatus.Selesai -> InkMuted
                        },
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
        item { SectionHeader("Konsultasi baru", modifier = Modifier.padding(top = 8.dp)) }
        item {
            SoftCard(Modifier.fillMaxWidth()) {
                Text("Mulai dari cek gejala dan asupan", style = MaterialTheme.typography.titleSmall)
                MutedText("Jawab beberapa pertanyaan dulu. Tenaga kesehatan meninjau hasilnya dan mengirim rekomendasi, baru chat terbuka.")
                Button(onClick = onStartCheck) { Text("Mulai cek") }
            }
        }
        item { SectionHeader("Tenaga kesehatan") }
        items(repo.workers, key = { it.id }) { w ->
            Surface(shape = RoundedCornerShape(22.dp), color = CardWhite, onClick = { repo.openConsultationFor(w)?.let { onOpenChat(it.id) } ?: onStartCheck() }, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Avatar(w.initials)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(w.name, style = MaterialTheme.typography.titleSmall)
                        MutedText(w.role)
                    }
                    Text(if (w.online) "Online" else "Offline", color = if (w.online) StatusGreen else InkMuted, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
fun ChatScreen(consultationId: String, onBack: () -> Unit) {
    val repo = DemoRepository
    val c = repo.findConsultation(consultationId)
    var text by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val count = c?.messages?.size ?: 0
    val hasRec = c?.recommendation != null
    LaunchedEffect(count, hasRec) { if (count > 0) listState.animateScrollToItem(if (hasRec) count else count - 1) }

    Column(Modifier.fillMaxSize().background(AppBackground).windowInsetsPadding(WindowInsets.statusBars).imePadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Kembali") }
            if (c != null) {
                Avatar(c.worker.initials, size = 40.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(c.worker.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    MutedText(if (c.worker.online) "Online" else "Offline, balasan bisa lebih lama")
                }
            }
        }
        if (c == null) {
            Text("Percakapan tidak ditemukan.", modifier = Modifier.padding(20.dp))
            return@Column
        }
        if (repo.shareDataInConsultation) {
            Text(
                "Kurva pertumbuhan dan data lahir ${repo.child.name} ikut dibagikan ke tenaga kesehatan ini.",
                color = StatusGreen,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 20.dp).clip(RoundedCornerShape(12.dp)).background(CardWhite).padding(10.dp),
            )
        }
        if (c.locked) {
            // Alur dosen: tidak langsung chat. Chat terkunci sampai tenaga kesehatan mengirim rekomendasi.
            LockedPanel(c.worker.name, onDemo = { repo.simulateRecommendation(c.id) }, modifier = Modifier.weight(1f))
            return@Column
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            c.recommendation?.let { rec -> item { RecommendationCard(rec) } }
            items(c.messages) { m ->
                Box(Modifier.fillMaxWidth(), contentAlignment = if (m.fromMe) Alignment.CenterEnd else Alignment.CenterStart) {
                    Column(
                        Modifier.widthIn(max = 290.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (m.fromMe) Blue else CardWhite)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Text(m.text, color = if (m.fromMe) CardWhite else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium)
                        Text(m.time, color = if (m.fromMe) CardWhite.copy(alpha = 0.75f) else InkMuted, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            if (c.status == ConsultationStatus.Menunggu && c.messages.isNotEmpty()) {
                item { MutedText("Menunggu balasan ${c.worker.name}…") }
            }
        }
        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Tulis pertanyaan…") },
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = CardWhite, unfocusedContainerColor = CardWhite, focusedBorderColor = Blue, unfocusedBorderColor = BlueSoft),
                modifier = Modifier.weight(1f),
                maxLines = 4,
            )
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = CircleShape, color = if (text.isBlank()) BlueSoft else Blue, modifier = Modifier.size(52.dp),
                onClick = { if (text.isNotBlank()) { repo.sendMessage(c.id, text.trim()); text = "" } },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Kirim", tint = if (text.isBlank()) BlueDark else CardWhite)
                }
            }
        }
    }
}

@Composable
private fun LockedPanel(workerName: String, onDemo: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        Box(Modifier.size(72.dp).clip(CircleShape).background(BlueSoft), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Lock, contentDescription = null, tint = BlueDark, modifier = Modifier.size(32.dp))
        }
        Text("Chat terbuka setelah rekomendasi", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Text(
            "Jawaban Anda sudah terkirim ke $workerName. Tenaga kesehatan meninjau hasilnya dulu, lalu mengirim rekomendasi. Setelah itu Anda bisa bertanya lewat chat.",
            color = InkMuted,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        OutlinedButton(onClick = onDemo) { Text("Uji coba: nakes mengirim rekomendasi") }
        MutedText("Tombol uji coba hanya ada di prototipe. Di sistem asli, rekomendasi dikirim dari website tenaga kesehatan.")
    }
}
