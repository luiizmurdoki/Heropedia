package br.com.heropedia.core.designsystem

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import br.com.heropedia.core.model.Attribute
import br.com.heropedia.core.model.PowerStats
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Gráfico dos seis atributos, de 0 a 100. */
@Composable
fun PowerRadar(stats: PowerStats, color: Color, modifier: Modifier = Modifier) {
    val attributes = Attribute.entries
    val names = attributes.map { stringResource(it.label) }
    val description = attributes.indices.joinToString { "${names[it]} ${stats[attributes[it]]}" }
    val measurer = rememberTextMeasurer()
    val nameStyle = MaterialTheme.typography.labelSmall.copy(color = HeroColors.TextMuted)
    val valueStyle = MaterialTheme.typography.titleSmall.copy(color = HeroColors.Text)
    val labels = attributes.mapIndexed { i, it ->
        measurer.measure(names[i], nameStyle) to measurer.measure(stats[it].toString(), valueStyle)
    }
    val inspection = LocalInspectionMode.current
    val grow = remember(stats) { Animatable(if (inspection) 1f else 0f) }
    LaunchedEffect(stats) { grow.animateTo(1f, tween(900)) }

    Canvas(modifier.fillMaxWidth().aspectRatio(1.35f).semantics { contentDescription = description }) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.height / 2 - 40.dp.toPx()
        fun point(index: Int, fraction: Float): Offset {
            val angle = -PI / 2 + index * 2 * PI / attributes.size
            return center + Offset(cos(angle).toFloat(), sin(angle).toFloat()) * (radius * fraction)
        }
        fun polygon(fraction: (Int) -> Float) = Path().apply {
            attributes.indices.forEach { i ->
                val p = point(i, fraction(i))
                if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
            }
            close()
        }
        listOf(1f / 3, 2f / 3, 1f).forEach { ring -> drawPath(polygon { ring }, HeroColors.Outline, style = Stroke(1.dp.toPx())) }
        attributes.indices.forEach { drawLine(HeroColors.Outline, center, point(it, 1f), 1.dp.toPx()) }

        val shape = polygon { i -> (stats[attributes[i]] / 100f).coerceIn(.04f, 1f) * grow.value }
        drawPath(shape, color.copy(alpha = .3f))
        drawPath(shape, color, style = Stroke(2.5.dp.toPx(), join = StrokeJoin.Round))

        labels.forEachIndexed { i, (name, value) ->
            val anchor = point(i, 1f)
            val width = maxOf(name.size.width, value.size.width)
            val height = name.size.height + value.size.height
            val gap = 8.dp.toPx()
            val left = when {
                anchor.x < center.x - 1 -> anchor.x - gap - width
                anchor.x > center.x + 1 -> anchor.x + gap
                else -> anchor.x - width / 2f
            }
            val top = when (i) {
                0 -> anchor.y - gap / 2 - height
                attributes.size / 2 -> anchor.y + gap / 2
                else -> anchor.y - height / 2f
            }
            fun x(text: TextLayoutResult) = left + (width - text.size.width) / 2f
            drawText(value, topLeft = Offset(x(value), top))
            drawText(name, topLeft = Offset(x(name), top + value.size.height))
        }
    }
}
