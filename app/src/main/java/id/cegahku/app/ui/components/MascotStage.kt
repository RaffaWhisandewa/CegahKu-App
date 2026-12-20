package id.cegahku.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import id.cegahku.app.R
import id.cegahku.app.domain.GrowthStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Pose maskot ibu dan anak (gambar di res/drawable-nodpi). */
enum class MascotPose(@DrawableRes val res: Int, val description: String) {
    Melambai(R.drawable.maskot_melambai, "Ibu dan anak melambai"),
    Gandeng(R.drawable.maskot_ibu_anak_pita, "Ibu dan anak bergandengan di samping pita ukur"),
    Ukur(R.drawable.maskot_ukur, "Ibu mengukur tinggi anak"),
    Peluk(R.drawable.maskot_peluk, "Ibu memeluk anak"),
    Anak(R.drawable.maskot_anak, "Anak tersenyum"),
    Ibu(R.drawable.maskot_ibu, "Ibu tersenyum");

    companion object {
        fun forStatus(status: GrowthStatus) = when (status) {
            GrowthStatus.SesuaiUmur -> Melambai
            GrowthStatus.PerluDipantau -> Gandeng
            GrowthStatus.PerluPerhatian -> Peluk
        }
    }
}

/**
 * Panggung maskot beranimasi.
 * Urutan pembuka: anak masuk sambil melompat, ibu muncul di sebelahnya,
 * lalu berganti ke pose sesuai status dan bergerak naik turun pelan seperti bernapas.
 * Ketuk maskot untuk membuatnya melompat kecil.
 */
@Composable
fun MascotStage(
    pose: MascotPose,
    modifier: Modifier = Modifier,
    playIntro: Boolean = true,
) {
    // 0 = belum tampil, 1 = anak masuk, 2 = ibu muncul, 3 = pose bersama
    var step by rememberSaveable { mutableIntStateOf(if (playIntro) 0 else 3) }
    LaunchedEffect(Unit) {
        if (step < 3) {
            delay(150); step = 1
            delay(850); step = 2
            delay(1000); step = 3
        }
    }

    val childX by animateFloatAsState(
        targetValue = if (step >= 1) 0f else -260f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow),
        label = "anakMasuk",
    )
    val motherAlpha by animateFloatAsState(if (step >= 2) 1f else 0f, tween(600), label = "ibuMuncul")
    val motherScale by animateFloatAsState(if (step >= 2) 1f else 0.9f, tween(600), label = "ibuSkala")

    val breathe by rememberInfiniteTransition(label = "napas").animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "napasY",
    )
    val jump = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Box(
        modifier
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                scope.launch {
                    jump.animateTo(-28f, tween(160))
                    jump.animateTo(0f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMedium))
                }
            }
            .graphicsLayer { translationY = (breathe + jump.value) * density },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Crossfade(targetState = step >= 3, animationSpec = tween(500), label = "keBersama") { together ->
            if (together) {
                Crossfade(targetState = pose, animationSpec = tween(450), label = "gantiPose") { p ->
                    Image(
                        painter = painterResource(p.res),
                        contentDescription = p.description,
                        contentScale = ContentScale.Fit,
                        alignment = Alignment.BottomCenter,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            } else {
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.Bottom) {
                    Image(
                        painter = painterResource(R.drawable.maskot_anak),
                        contentDescription = "Anak",
                        contentScale = ContentScale.Fit,
                        alignment = Alignment.BottomCenter,
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight(0.62f)
                            .graphicsLayer { translationX = childX * density },
                    )
                    Image(
                        painter = painterResource(R.drawable.maskot_ibu),
                        contentDescription = "Ibu",
                        contentScale = ContentScale.Fit,
                        alignment = Alignment.BottomCenter,
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight()
                            .graphicsLayer {
                                alpha = motherAlpha
                                scaleX = motherScale; scaleY = motherScale
                                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)
                            },
                    )
                }
            }
        }
    }
}
