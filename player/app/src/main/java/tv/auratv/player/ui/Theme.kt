package tv.auratv.player.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * AuraTV design system - the exact palette shared by every app of the
 * AuraTV project (launcher + companion + player), so the whole family
 * looks like one product.
 */
object Aura {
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

    /** Signature accent sweep used across the project. */
    val Gradient = Brush.linearGradient(listOf(Coral, Magenta, Violet))

    /** Same sweep, horizontal - for pills, buttons and focus rings. */
    val GradientH = Brush.linearGradient(
        colors = listOf(Coral, Magenta, Violet),
        start = Offset.Zero,
        end = Offset(Float.MAX_VALUE, 0f)
    )

    /** Glass tray like the launcher's 24dp dock. */
    val Glass = Color(0xFF13111E)
    val GlassAlpha = 0.92f
}

private val colorScheme = darkColorScheme(
    primary = Aura.Magenta,
    onPrimary = Color.White,
    primaryContainer = Aura.SurfaceRaised,
    onPrimaryContainer = Aura.TextPrimary,
    secondary = Aura.Violet,
    onSecondary = Color.White,
    tertiary = Aura.Coral,
    onTertiary = Color.White,
    background = Aura.Background,
    onBackground = Aura.TextPrimary,
    surface = Aura.Surface,
    onSurface = Aura.TextPrimary,
    surfaceVariant = Aura.SurfaceRaised,
    onSurfaceVariant = Aura.TextSecondary,
    surfaceTint = Aura.Magenta,
    outline = Aura.Border,
    error = Aura.Danger,
    onError = Color.White
)

/**
 * Type tuned for crisp 10-foot TV legibility AND comfortable mobile reading.
 */
private val tvTypography = Typography(
    displaySmall = TextStyle(fontSize = 44.sp, fontWeight = FontWeight.Bold, lineHeight = 50.sp),
    headlineMedium = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp),
    headlineSmall = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.SemiBold, lineHeight = 30.sp),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 26.sp),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium, lineHeight = 21.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 21.sp),
    labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Medium, lineHeight = 19.sp),
    labelMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, lineHeight = 18.sp),
    labelSmall = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, lineHeight = 16.sp)
)

@Composable
fun TvTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colorScheme, typography = tvTypography, content = content)
}
