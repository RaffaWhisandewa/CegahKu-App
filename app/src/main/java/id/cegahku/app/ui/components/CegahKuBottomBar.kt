package id.cegahku.app.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChildCare
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.cegahku.app.ui.navigation.Routes
import id.cegahku.app.ui.theme.CardWhite
import id.cegahku.app.ui.theme.InkMuted
import id.cegahku.app.ui.theme.Blue
import id.cegahku.app.ui.theme.SosRed

private val SosSlot = 72.dp

private data class Tab(val route: String, val label: String, val icon: ImageVector, val description: String = label)

private val tabs = listOf(
    Tab(Routes.HOME, "Beranda", Icons.Outlined.Home),
    Tab(Routes.GROWTH, "Anak", Icons.Outlined.ChildCare),
    Tab(Routes.CONSULT, "Konsul", Icons.Outlined.Forum, "Konsultasi"),
    Tab(Routes.PROFILE, "Profil", Icons.Outlined.Person),
)

/** Navigasi bawah berbentuk pil, dengan tombol SOS merah di tengah yang selalu terlihat. */
@Composable
fun CegahKuBottomBar(current: String?, onSelect: (String) -> Unit, onSos: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp)) {
        Surface(
            shape = RoundedCornerShape(34.dp),
            color = CardWhite,
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth().height(68.dp).align(Alignment.BottomCenter),
        ) {
            Row(
                Modifier.padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Kiri dan kanan masing-masing setengah lebar sisa, tengah selalu kosong untuk SOS
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    TabButton(tabs[0], current == tabs[0].route) { onSelect(tabs[0].route) }
                    TabButton(tabs[1], current == tabs[1].route) { onSelect(tabs[1].route) }
                }
                Spacer(Modifier.width(SosSlot))
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    TabButton(tabs[2], current == tabs[2].route) { onSelect(tabs[2].route) }
                    TabButton(tabs[3], current == tabs[3].route) { onSelect(tabs[3].route) }
                }
            }
        }
        SosFab(onSos, Modifier.align(Alignment.BottomCenter).offset(y = (-26).dp))
    }
}

@Composable
private fun TabButton(tab: Tab, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) Blue else CardWhite)
            .clickable(onClick = onClick)
            .animateContentSize()
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(tab.icon, contentDescription = tab.description, tint = if (selected) CardWhite else InkMuted, modifier = Modifier.size(20.dp))
        if (selected) {
            Spacer(Modifier.width(4.dp))
            Text(tab.label, color = CardWhite, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1, softWrap = false)
        }
    }
}

@Composable
private fun SosFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val pulse by rememberInfiniteTransition(label = "sos").animateFloat(
        initialValue = 1f, targetValue = 1.18f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse), label = "sosPulse",
    )
    Box(modifier.size(76.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(62.dp)
                .graphicsLayer { scaleX = pulse; scaleY = pulse; alpha = 0.25f }
                .clip(CircleShape).background(SosRed),
        )
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = SosRed,
            shadowElevation = 8.dp,
            border = BorderStroke(4.dp, CardWhite),
            modifier = Modifier.size(64.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("SOS", color = CardWhite, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}
