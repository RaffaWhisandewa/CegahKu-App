package id.cegahku.app.ui.home

import androidx.compose.material.icons.outlined.Description

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PregnantWoman
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Vaccines
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.cegahku.app.data.DemoRepository
import id.cegahku.app.data.model.HealthWorker
import id.cegahku.app.domain.GrowthStatus
import id.cegahku.app.domain.WhoGrowthCalculator
import id.cegahku.app.ui.components.Avatar
import id.cegahku.app.ui.components.MascotPose
import id.cegahku.app.ui.components.MascotStage
import id.cegahku.app.ui.components.MutedText
import id.cegahku.app.ui.components.SectionHeader
import id.cegahku.app.ui.components.SoftCard
import id.cegahku.app.ui.components.StatusChip
import id.cegahku.app.ui.theme.CardWhite
import id.cegahku.app.ui.theme.Ink
import id.cegahku.app.ui.theme.InkMuted
import id.cegahku.app.ui.theme.Blue
import id.cegahku.app.ui.theme.BlueDark
import id.cegahku.app.ui.theme.BlueLight
import id.cegahku.app.ui.theme.BlueSoft
import id.cegahku.app.ui.theme.PastelButter
import id.cegahku.app.ui.theme.PastelMint
import id.cegahku.app.ui.theme.PastelPink
import id.cegahku.app.ui.theme.PastelSky
import id.cegahku.app.ui.theme.StatusGreen

@Composable
fun HomeScreen(
    onOpenGrowth: () -> Unit,
    onOpenConsultations: () -> Unit,
    onOpenChat: (String) -> Unit,
    onSos: () -> Unit,
    onStartCheck: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenMother: () -> Unit,
) {
    val repo = DemoRepository
    val latest = repo.latest()
    val status = WhoGrowthCalculator.status(latest.zHeightForAge)

    LazyColumn(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 130.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item { Greeting(motherName = repo.mother.name, childName = repo.child.name) }
        item { SearchBox() }
        item {
            HeroCard(
                childName = repo.child.name,
                ageMonths = latest.ageMonths,
                heightCm = latest.heightCm,
                status = status,
                onPrimary = if (status == GrowthStatus.PerluPerhatian) onStartCheck else onOpenGrowth,
            )
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                FeatureCircle("Pertumbuhan", Icons.Outlined.Straighten, PastelPink, onOpenGrowth)
                FeatureCircle("Makan", Icons.Outlined.Restaurant, PastelMint, onStartCheck)
                FeatureCircle("ASI/MP-ASI", Icons.Outlined.WaterDrop, PastelSky, onStartCheck)
                FeatureCircle("Data ibu", Icons.Outlined.PregnantWoman, PastelButter, onOpenMother)
            }
        }
        item { SectionHeader("Tenaga kesehatan online", action = "Lihat semua", onAction = onOpenConsultations) }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(repo.workers) { w ->
                    WorkerCard(w) { repo.openConsultationFor(w)?.let { onOpenChat(it.id) } ?: onStartCheck() }
                }
            }
        }
        item { SectionHeader("Riwayat terakhir", action = "Lihat semua", onAction = onOpenHistory) }
        item {
            SoftCard(Modifier.fillMaxWidth()) {
                repo.recommendations().firstOrNull()?.let { entry ->
                    HistoryRow(Icons.Outlined.Description, "Rekomendasi terakhir", entry.second.title, entry.second.date)
                }
                HistoryRow(Icons.Outlined.Straighten, "Ukur terakhir", "${fmt(latest.heightCm)} cm · ${fmt(latest.weightKg)} kg", "bulan ke-${latest.ageMonths}")
                HistoryRow(Icons.Outlined.Forum, "Konsultasi terakhir", repo.consultations.first().topic, repo.consultations.first().status.label)
                HistoryRow(Icons.Outlined.Vaccines, "Imunisasi berikutnya", "Booster DPT-HB-Hib", "usia 18 bln")
                HistoryRow(Icons.Outlined.Event, "Posyandu", "Posyandu Melati, Desa Sumberagung", "tgl 10")
            }
        }
    }
}

fun fmt(v: Double) = String.format(java.util.Locale.forLanguageTag("id-ID"), "%.1f", v)

@Composable
private fun Greeting(motherName: String, childName: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Avatar(motherName.split(" ").take(2).joinToString("") { it.take(1) })
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Halo, Bu ${motherName.substringBefore(" ")}", color = InkMuted, style = MaterialTheme.typography.bodySmall)
            Text("Bagaimana kabar $childName hari ini?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Surface(shape = CircleShape, color = CardWhite, modifier = Modifier.size(44.dp), onClick = {}) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Notifications, contentDescription = "Notifikasi", tint = Ink)
                Box(Modifier.size(8.dp).offset(7.dp, (-8).dp).clip(CircleShape).background(Color(0xFFD0453B)))
            }
        }
    }
}

@Composable
private fun SearchBox() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = RoundedCornerShape(18.dp), color = CardWhite, modifier = Modifier.weight(1f).height(52.dp)) {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Search, contentDescription = null, tint = InkMuted)
                Spacer(Modifier.width(10.dp))
                Text("Cari artikel, gejala, tenaga kesehatan", color = InkMuted, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.width(10.dp))
        Surface(shape = RoundedCornerShape(16.dp), color = Blue, modifier = Modifier.size(52.dp), onClick = {}) {
            Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Tune, contentDescription = "Filter", tint = CardWhite) }
        }
    }
}

@Composable
private fun HeroCard(childName: String, ageMonths: Int, heightCm: Double, status: GrowthStatus, onPrimary: () -> Unit) {
    Surface(shape = RoundedCornerShape(28.dp), color = Blue, shadowElevation = 10.dp, modifier = Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(236.dp).background(Brush.linearGradient(listOf(BlueLight, Blue)))) {
            // lingkaran dekoratif di belakang maskot
            Box(Modifier.size(190.dp).align(Alignment.BottomEnd).offset(x = 30.dp, y = 40.dp).clip(CircleShape).background(CardWhite.copy(alpha = 0.14f)))
            Box(Modifier.size(110.dp).align(Alignment.TopEnd).offset(x = 20.dp, y = (-30).dp).clip(CircleShape).background(CardWhite.copy(alpha = 0.10f)))

            Column(Modifier.fillMaxWidth(0.58f).fillMaxHeight().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("$childName · $ageMonths bulan", color = CardWhite, style = MaterialTheme.typography.titleLarge)
                StatusChip(status)
                Text(
                    if (status == GrowthStatus.PerluPerhatian) "Tinggi $childName perlu dipantau lebih dekat. Isi cek gejala dan asupan ya."
                    else "Tinggi ${fmt(heightCm)} cm. Ukur lagi bulan depan.",
                    color = CardWhite.copy(alpha = 0.92f),
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = onPrimary,
                    colors = ButtonDefaults.buttonColors(containerColor = CardWhite, contentColor = BlueDark),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(if (status == GrowthStatus.PerluPerhatian) "Cek gejala dan asupan" else "Catat pertumbuhan", fontWeight = FontWeight.SemiBold)
                }
            }
            MascotStage(
                pose = MascotPose.forStatus(status),
                modifier = Modifier.align(Alignment.BottomEnd).width(170.dp).height(222.dp).padding(end = 6.dp),
            )
        }
    }
}

@Composable
private fun FeatureCircle(label: String, icon: ImageVector, bg: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(78.dp).clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(vertical = 4.dp)) {
        Box(Modifier.size(60.dp).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Ink, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

@Composable
private fun WorkerCard(worker: HealthWorker, onChat: () -> Unit) {
    Surface(shape = RoundedCornerShape(22.dp), color = CardWhite, modifier = Modifier.width(220.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    Avatar(worker.initials, bg = BlueSoft)
                    Box(
                        Modifier.size(12.dp).align(Alignment.BottomEnd).clip(CircleShape)
                            .background(CardWhite).padding(2.dp).clip(CircleShape)
                            .background(if (worker.online) StatusGreen else InkMuted),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(worker.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    MutedText(worker.role)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(if (worker.online) "Online" else "Offline", color = if (worker.online) StatusGreen else InkMuted, style = MaterialTheme.typography.labelMedium)
                Surface(shape = RoundedCornerShape(12.dp), color = BlueSoft, onClick = onChat) {
                    Text("Tanya", color = BlueDark, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp))
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(icon: ImageVector, title: String, value: String, meta: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(BlueSoft), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = BlueDark, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            MutedText(title)
            Text(value, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        MutedText(meta)
    }
}
