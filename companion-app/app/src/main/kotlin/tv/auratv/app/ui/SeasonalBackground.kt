package tv.auratv.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.sin
import kotlin.random.Random

private enum class SeasonMode { SNOW, CONFETTI, DIWALI, HOLI, PETALS, STARS }

private data class Particle(
    var x: Float,
    var y: Float,
    val speed: Float,
    val size: Float,
    val phase: Float,
    val color: Color,
    val alpha: Float,
)

private fun currentSeason(): SeasonMode {
    val cal = Calendar.getInstance()
    val month = cal.get(Calendar.MONTH) + 1 // 1..12
    val day = cal.get(Calendar.DAY_OF_MONTH)
    return when {
        (month == 12 && day >= 28) || (month == 1 && day <= 4) -> SeasonMode.CONFETTI
        month == 12 || (month == 1 && day <= 20) -> SeasonMode.SNOW
        month == 3 && day in 1..25 -> SeasonMode.HOLI
        month == 10 && day >= 20 || month == 11 && day <= 20 -> SeasonMode.DIWALI
        month == 2 && day in 10..18 -> SeasonMode.PETALS
        else -> SeasonMode.STARS
    }
}

/**
 * Minimal, low-overhead seasonal background particle layer for the AuraTV companion app.
 * Uses only 22 lightweight shapes updating every ~50ms.
 */
@Composable
fun SeasonalBackground(modifier: Modifier = Modifier) {
    val season = remember { currentSeason() }
    val particles = remember(season) {
        val rng = Random(42)
        val palette = when (season) {
            SeasonMode.SNOW -> listOf(Color.White)
            SeasonMode.CONFETTI -> listOf(Color(0xFFFFD54F), Color(0xFFFF6E6E), Color(0xFF40C4FF), Color(0xFF69F0AE))
            SeasonMode.DIWALI -> listOf(Color(0xFFFFCA28), Color(0xFFFF9100), Color(0xFFFFE082))
            SeasonMode.HOLI -> listOf(Color(0xFFFF3D81), Color(0xFF00E5FF), Color(0xFFFFB300), Color(0xFF7B61FF))
            SeasonMode.PETALS -> listOf(Color(0xFFFFB7C5), Color(0xFFFF85A1))
            SeasonMode.STARS -> listOf(Color(0xFFEAF4FF))
        }
        List(22) { i ->
            Particle(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                speed = when (season) {
                    SeasonMode.STARS -> 0f
                    SeasonMode.DIWALI, SeasonMode.HOLI -> -(0.002f + rng.nextFloat() * 0.003f)
                    else -> 0.0025f + rng.nextFloat() * 0.004f
                },
                size = when (season) {
                    SeasonMode.HOLI -> 9f + rng.nextFloat() * 14f
                    SeasonMode.SNOW -> 2f + rng.nextFloat() * 3.5f
                    else -> 2.5f + rng.nextFloat() * 4f
                },
                phase = rng.nextFloat() * 6.283f,
                color = palette[i % palette.size],
                alpha = when (season) {
                    SeasonMode.HOLI -> 0.10f + rng.nextFloat() * 0.10f
                    SeasonMode.SNOW -> 0.22f + rng.nextFloat() * 0.30f
                    else -> 0.16f + rng.nextFloat() * 0.25f
                },
            )
        }
    }

    var tick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(season) {
        while (true) {
            delay(50L)
            tick++
        }
    }

    val topGlow = remember(season) {
        when (season) {
            SeasonMode.SNOW -> Color(0x2262B6FF)
            SeasonMode.CONFETTI -> Color(0x247B61FF)
            SeasonMode.DIWALI -> Color(0x28FFA726)
            SeasonMode.HOLI -> Color(0x24FF3D81)
            SeasonMode.PETALS -> Color(0x20FF85A1)
            SeasonMode.STARS -> Color(0x187B61FF)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Read tick to trigger redraw
        val t = tick * 0.05f

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(topGlow, Color.Transparent),
                startY = 0f,
                endY = h * 0.45f,
            ),
            size = Size(w, h * 0.45f),
        )

        particles.forEach { p ->
            val drift = (sin(t + p.phase) * 0.015f).toFloat()
            val ny = if (p.speed != 0f) {
                var yy = (p.y + t * p.speed * 18f) % 1f
                if (yy < 0f) yy += 1f
                yy
            } else {
                p.y
            }
            val nx = ((p.x + drift) % 1f + 1f) % 1f
            val a = if (season == SeasonMode.STARS) {
                p.alpha * (0.4f + 0.6f * ((sin(t * 1.3f + p.phase) + 1f) * 0.5f)).toFloat()
            } else {
                p.alpha
            }
            drawCircle(
                color = p.color.copy(alpha = a),
                radius = p.size,
                center = Offset(nx * w, ny * h),
            )
        }
    }
}
