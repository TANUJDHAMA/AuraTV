package tv.auratv.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object AuraColors {
    val Background = Color(0xFF0A0912)
    val Surface = Color(0xFF13111E)
    val SurfaceRaised = Color(0xFF1B182A)
    val Border = Color(0xFF28243C)

    val Coral = Color(0xFFFF7A45)
    val Magenta = Color(0xFFFF3D81)
    val Violet = Color(0xFF7B61FF)
    val Emerald = Color(0xFF2ED573)
    val Danger = Color(0xFFFF4D6D)

    val TextPrimary = Color(0xFFF6F4FF)
    val TextSecondary = Color(0xFFA39DBB)
    val TextMuted = Color(0xFF6B6583)

    val AuraGradient: Brush
        get() = Brush.linearGradient(listOf(Coral, Magenta, Violet))
}

private val AuraColorScheme = darkColorScheme(
    primary = AuraColors.Magenta,
    onPrimary = Color.White,
    secondary = AuraColors.Violet,
    tertiary = AuraColors.Coral,
    background = AuraColors.Background,
    onBackground = AuraColors.TextPrimary,
    surface = AuraColors.Surface,
    onSurface = AuraColors.TextPrimary,
    surfaceVariant = AuraColors.SurfaceRaised,
    onSurfaceVariant = AuraColors.TextSecondary,
    outline = AuraColors.Border,
    error = AuraColors.Danger,
)

@Composable
fun AuraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AuraColorScheme,
        content = content,
    )
}
