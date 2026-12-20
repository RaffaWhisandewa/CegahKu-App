package id.cegahku.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CegahKuColors = lightColorScheme(
    primary = Blue,
    onPrimary = CardWhite,
    primaryContainer = BlueSoft,
    onPrimaryContainer = BlueDark,
    secondary = StatusGreen,
    background = AppBackground,
    onBackground = Ink,
    surface = CardWhite,
    onSurface = Ink,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkMuted,
    outline = Line,
    error = SosRed,
)

/** Tema CegahKu: selalu terang, latar putih kebiruan dengan aksen biru. */
@Composable
fun CegahKuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CegahKuColors,
        typography = CegahKuTypography,
        content = content,
    )
}
