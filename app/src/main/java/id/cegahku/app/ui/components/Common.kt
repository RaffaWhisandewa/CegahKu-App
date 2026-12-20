package id.cegahku.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.cegahku.app.domain.GrowthStatus
import id.cegahku.app.ui.theme.CardWhite
import id.cegahku.app.ui.theme.InkMuted
import id.cegahku.app.ui.theme.Blue
import id.cegahku.app.ui.theme.BlueDark
import id.cegahku.app.ui.theme.BlueSoft
import id.cegahku.app.ui.theme.SosRed
import id.cegahku.app.ui.theme.SosRedSoft
import id.cegahku.app.ui.theme.StatusAmber
import id.cegahku.app.ui.theme.StatusAmberSoft
import id.cegahku.app.ui.theme.StatusGreen
import id.cegahku.app.ui.theme.StatusGreenSoft

@Composable
fun Avatar(initials: String, modifier: Modifier = Modifier, size: Dp = 44.dp, bg: Color = BlueSoft, fg: Color = BlueDark) {
    Box(modifier.size(size).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        Text(initials, color = fg, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
    }
}

fun statusColors(status: GrowthStatus): Pair<Color, Color> = when (status) {
    GrowthStatus.SesuaiUmur -> StatusGreenSoft to StatusGreen
    GrowthStatus.PerluDipantau -> StatusAmberSoft to StatusAmber
    GrowthStatus.PerluPerhatian -> SosRedSoft to SosRed
}

@Composable
fun StatusChip(status: GrowthStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = statusColors(status)
    Row(
        modifier.clip(RoundedCornerShape(50)).background(bg).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(fg))
        Spacer(Modifier.width(6.dp))
        Text(status.label, color = fg, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, action: String? = null, onAction: () -> Unit = {}) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        if (action != null) {
            Text(
                action,
                color = Blue,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onAction).padding(6.dp),
            )
        }
    }
}

/** Kartu putih bersudut besar, dipakai hampir di semua layar. */
@Composable
fun SoftCard(modifier: Modifier = Modifier, color: Color = CardWhite, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier = modifier, shape = RoundedCornerShape(24.dp), color = color) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
fun MutedText(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier = modifier, color = InkMuted, style = MaterialTheme.typography.bodySmall)
}
