package id.cegahku.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.cegahku.app.data.model.GrowthRecord
import id.cegahku.app.domain.WhoGrowthCalculator
import id.cegahku.app.ui.theme.CardWhite
import id.cegahku.app.ui.theme.InkMuted
import id.cegahku.app.ui.theme.Blue
import id.cegahku.app.ui.theme.Line
import id.cegahku.app.ui.theme.SosRed

/** Kurva z-score tinggi menurut umur, dengan garis batas stunting -2 SD. Garis tergambar perlahan. */
@Composable
fun GrowthChart(records: List<GrowthRecord>, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val progress = remember { Animatable(0f) }
    LaunchedEffect(records.size) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(900))
    }
    val labelStyle = TextStyle(color = InkMuted, fontSize = 10.sp)

    Canvas(modifier) {
        if (records.isEmpty()) return@Canvas
        val left = 30.dp.toPx(); val right = 14.dp.toPx(); val top = 10.dp.toPx(); val bottom = 24.dp.toPx()
        val zMin = -4.0; val zMax = 2.0
        val w = size.width - left - right
        val h = size.height - top - bottom
        fun y(z: Double) = top + ((zMax - z) / (zMax - zMin)).toFloat() * h
        val a0 = records.first().ageMonths; val a1 = records.last().ageMonths
        fun x(a: Int) = left + if (a1 == a0) w / 2 else (a - a0).toFloat() / (a1 - a0) * w

        drawRect(SosRed.copy(alpha = 0.07f), topLeft = Offset(left, y(-2.0)), size = Size(w, y(zMin) - y(-2.0)))
        for (z in -3..1) {
            drawLine(Line, Offset(left, y(z.toDouble())), Offset(left + w, y(z.toDouble())), strokeWidth = 1.dp.toPx())
            val label = if (z > 0) "+$z" else if (z == 0) "0" else "−${-z}"
            drawText(measurer, label, Offset(4.dp.toPx(), y(z.toDouble()) - 7.dp.toPx()), labelStyle)
        }
        drawLine(
            SosRed, Offset(left, y(-2.0)), Offset(left + w, y(-2.0)),
            strokeWidth = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
        )
        drawText(measurer, "batas stunting −2 SD", Offset(left + 6.dp.toPx(), y(-2.0) + 3.dp.toPx()), labelStyle.copy(color = SosRed))

        records.forEach { r ->
            drawText(measurer, "${r.ageMonths}", Offset(x(r.ageMonths) - 5.dp.toPx(), size.height - 16.dp.toPx()), labelStyle)
        }

        val path = Path()
        records.forEachIndexed { i, r ->
            val p = Offset(x(r.ageMonths), y(r.zHeightForAge))
            if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
        }
        clipRect(right = left + w * progress.value + 8.dp.toPx()) {
            drawPath(path, Blue, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            records.forEachIndexed { i, r ->
                val c = Offset(x(r.ageMonths), y(r.zHeightForAge))
                if (i == records.lastIndex) {
                    val (_, color) = statusColors(WhoGrowthCalculator.status(r.zHeightForAge))
                    drawCircle(CardWhite, radius = 8.dp.toPx(), center = c)
                    drawCircle(color, radius = 6.dp.toPx(), center = c)
                } else {
                    drawCircle(Blue, radius = 3.5.dp.toPx(), center = c)
                }
            }
        }
    }
}
