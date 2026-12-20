package id.cegahku.app.ui.sos

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import id.cegahku.app.R
import id.cegahku.app.ui.components.MutedText
import id.cegahku.app.ui.theme.CardWhite
import id.cegahku.app.ui.theme.SurfaceMuted
import id.cegahku.app.ui.theme.Ink
import id.cegahku.app.ui.theme.InkMuted
import id.cegahku.app.ui.theme.Blue
import id.cegahku.app.ui.theme.BlueSoft
import id.cegahku.app.ui.theme.Line
import id.cegahku.app.ui.theme.SosRed
import id.cegahku.app.ui.theme.SosRedSoft
import id.cegahku.app.ui.theme.StatusGreen
import kotlinx.coroutines.delay

private enum class SosPhase { Siap, HitungMundur, Terkirim }

private val steps = listOf("SOS terkirim", "Diterima rumah sakit", "Ambulans berangkat", "Pasien dijemput")

/**
 * Layar SOS: pilih kondisi, tekan tombol, hitung mundur 5 detik yang bisa dibatalkan,
 * lalu pantau status penjemputan. Di prototipe, perubahan status disimulasikan;
 * versi asli membaca status dari Firestore yang diubah admin rumah sakit.
 */
@Composable
fun SosScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var phase by remember { mutableStateOf(SosPhase.Siap) }
    var count by remember { mutableIntStateOf(5) }
    var stepIndex by remember { mutableIntStateOf(0) }
    var condition by remember { mutableStateOf("Persalinan") }

    LaunchedEffect(phase) {
        when (phase) {
            SosPhase.HitungMundur -> {
                count = 5
                while (count > 0) { delay(1000); count-- }
                stepIndex = 0
                phase = SosPhase.Terkirim
            }
            SosPhase.Terkirim -> {
                for (i in 1..3) { delay(4000); stepIndex = i }
            }
            SosPhase.Siap -> Unit
        }
    }

    Column(
        Modifier.fillMaxSize().background(if (phase == SosPhase.Terkirim) MaterialTheme.colorScheme.background else SosRedSoft)
            .windowInsetsPadding(WindowInsets.statusBars).navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Kembali") }
            Text("Bantuan darurat", style = MaterialTheme.typography.titleLarge)
        }

        AnimatedContent(targetState = phase, label = "fase") { p ->
            when (p) {
                SosPhase.Siap -> ReadyContent(condition, onCondition = { condition = it }, onPress = { phase = SosPhase.HitungMundur })
                SosPhase.HitungMundur -> CountdownContent(count, onCancel = { phase = SosPhase.Siap })
                SosPhase.Terkirim -> SentContent(condition, stepIndex)
            }
        }

        OutlinedButton(
            onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, "tel:112".toUri())) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Icon(Icons.Outlined.Call, contentDescription = null, tint = SosRed)
            Spacer(Modifier.width(8.dp))
            Text("Telepon darurat 112", color = SosRed, fontWeight = FontWeight.SemiBold)
        }
        MutedText("Jika rumah sakit belum merespons atau sinyal hilang, telepon langsung. Aplikasi ini bukan pengganti layanan darurat.")
    }
}

@Composable
private fun ReadyContent(condition: String, onCondition: (String) -> Unit, onPress: () -> Unit) {
    val pulse by rememberInfiniteTransition(label = "denyut").animateFloat(
        1f, 1.12f, infiniteRepeatable(tween(1000), RepeatMode.Reverse), label = "denyutSkala",
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.fillMaxWidth()) {
        Text("Apa yang terjadi?", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Persalinan", "Kejadian darurat").forEach { option ->
                val selected = option == condition
                Surface(
                    onClick = { onCondition(option) },
                    shape = RoundedCornerShape(50),
                    color = if (selected) SosRed else CardWhite,
                ) {
                    Text(option, color = if (selected) CardWhite else Ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
                }
            }
        }
        Box(Modifier.size(240.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(200.dp).graphicsLayer { scaleX = pulse; scaleY = pulse }.clip(CircleShape).background(SosRed.copy(alpha = 0.18f)))
            Surface(onClick = onPress, shape = CircleShape, color = SosRed, shadowElevation = 12.dp, modifier = Modifier.size(170.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("SOS", color = CardWhite, fontSize = 44.sp, fontWeight = FontWeight.Bold)
                        Text("tekan untuk minta jemputan", color = CardWhite.copy(alpha = 0.9f), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        MutedText("Lokasi Anda dikirim otomatis ke rumah sakit.")
    }
}

@Composable
private fun CountdownContent(count: Int, onCancel: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
        Text("SOS terkirim dalam", style = MaterialTheme.typography.titleMedium)
        Box(Modifier.size(200.dp).clip(CircleShape).background(SosRed), contentAlignment = Alignment.Center) {
            AnimatedContent(targetState = count, label = "angka") { n ->
                Text("$n", color = CardWhite, fontSize = 86.sp, fontWeight = FontWeight.Bold)
            }
        }
        Button(
            onClick = onCancel,
            colors = ButtonDefaults.buttonColors(containerColor = Ink),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(56.dp),
        ) { Text("Batalkan", fontWeight = FontWeight.SemiBold) }
        MutedText("Terpencet tidak sengaja? Tekan Batalkan sebelum hitungan selesai.")
    }
}

@Composable
private fun SentContent(condition: String, stepIndex: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
        Surface(shape = RoundedCornerShape(24.dp), color = BlueSoft, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.maskot_peluk), contentDescription = "Ibu memeluk anak", contentScale = ContentScale.Fit, modifier = Modifier.size(96.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Tenang, bantuan sedang diproses", style = MaterialTheme.typography.titleMedium)
                    MutedText("$condition · RS Mitra Sehat")
                }
            }
        }
        MiniMap(Modifier.fillMaxWidth().height(150.dp))
        Surface(shape = RoundedCornerShape(24.dp), color = CardWhite, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Status penjemputan", style = MaterialTheme.typography.titleSmall)
                steps.forEachIndexed { i, label ->
                    val done = i <= stepIndex
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (done) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (done) StatusGreen else Line,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(label, color = if (done) Ink else InkMuted, fontWeight = if (i == stepIndex) FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
                MutedText("Simulasi prototipe: status berganti tiap 4 detik.")
            }
        }
    }
}

/** Peta ilustrasi sederhana (bukan peta asli). Versi asli memakai Google Maps atau OSM. */
@Composable
private fun MiniMap(modifier: Modifier) {
    Box(modifier.clip(RoundedCornerShape(24.dp)).background(SurfaceMuted)) {
        Canvas(Modifier.fillMaxSize()) {
            val road = CardWhite
            drawLine(road, Offset(0f, size.height * 0.55f), Offset(size.width, size.height * 0.55f), strokeWidth = 14.dp.toPx())
            drawLine(road, Offset(size.width * 0.3f, 0f), Offset(size.width * 0.3f, size.height), strokeWidth = 14.dp.toPx())
            drawLine(road, Offset(size.width * 0.75f, 0f), Offset(size.width * 0.75f, size.height), strokeWidth = 14.dp.toPx())
            val rs = Offset(size.width * 0.75f, size.height * 0.2f)
            val me = Offset(size.width * 0.3f, size.height * 0.8f)
            drawLine(
                Blue, rs, Offset(rs.x, size.height * 0.55f), strokeWidth = 3.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
            )
            drawLine(
                Blue, Offset(rs.x, size.height * 0.55f), Offset(me.x, size.height * 0.55f), strokeWidth = 3.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
            )
            drawLine(
                Blue, Offset(me.x, size.height * 0.55f), me, strokeWidth = 3.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
            )
            drawCircle(Blue, radius = 11.dp.toPx(), center = rs)
            drawCircle(SosRed.copy(alpha = 0.25f), radius = 18.dp.toPx(), center = me)
            drawCircle(SosRed, radius = 8.dp.toPx(), center = me)
        }
        MutedText("Ilustrasi lokasi, bukan peta asli", Modifier.align(Alignment.BottomStart).padding(12.dp))
    }
}
