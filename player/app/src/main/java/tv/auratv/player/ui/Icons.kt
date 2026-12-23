package tv.auratv.player.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Hand-drawn 24dp icons - no icon library, no extra dex weight.
 * [LogoMark] is the official AuraTV prism "A" TV mark, ported 1:1 from the
 * project's ic_launcher_foreground.xml so the player wears the same logo
 * as the launcher and the companion app.
 */
object Icons {

    private fun build(name: String, vararg paths: String): ImageVector =
        ImageVector.Builder(
            name = name, defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            for (p in paths) {
                addPath(
                    pathData = PathParser().parsePathString(p).toNodes(),
                    fill = SolidColor(Color.White)
                )
            }
        }.build()

    val LiveTv by lazy { build(
        "live_tv",
        "M21 6h-7.6l3.3-3.3 -0.7 -0.7 -4 4 -4 -4 -0.7 0.7 3.3 3.3H3c-1.1 0 -2 0.9 -2 2v12c0 1.1 0.9 2 2 2h18c1.1 0 2 -0.9 2 -2V8c0-1.1-0.9-2-2-2zm0 14H3V8h18v12z",
        "M9 10v8l7-4z"
    ) }

    val Guide by lazy { build(
        "guide",
        "M3 5h18v2H3zM7 11h14v2H7zM7 17h14v2H7z",
        "M3.5 11.5h1.8v1.8H3.5z",
        "M3.5 17.5h1.8v1.8H3.5z"
    ) }

    val Star by lazy { build("star", "M22 9.24l-7.19-0.62L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21 12 17.27 18.18 21l-1.64-7.03L22 9.24zM12 15.4l-3.76 2.27 1-4.28-3.32-2.88 4.36-0.38L12 6.1l1.71 4.04 4.36 0.38-3.32 2.88 1 4.28L12 15.4z") }

    val Settings by lazy { build(
        "settings",
        "M19.14 12.94c0.04-0.3 0.06-0.61 0.06-0.94 0-0.32-0.02-0.64-0.07-0.94l2.03-1.58c0.18-0.14 0.23-0.41 0.12-0.61l-1.92-3.32c-0.12-0.22-0.37-0.29-0.59-0.22l-2.39 0.96c-0.5-0.38-1.03-0.7-1.62-0.94L14.4 2.81c-0.04-0.24-0.24-0.41-0.48-0.41h-3.84c-0.24 0-0.43 0.17-0.47 0.41L9.25 5.35C8.66 5.59 8.12 5.92 7.63 6.29L5.24 5.33c-0.22-0.08-0.47 0-0.59 0.22L2.74 8.87C2.62 9.08 2.66 9.34 2.86 9.48l2.03 1.58C2.84 11.36 2.8 11.69 2.8 12s0.02 0.64 0.07 0.94l-2.03 1.58c-0.18 0.14-0.23 0.41-0.12 0.61l1.92 3.32c0.12 0.22 0.37 0.29 0.59 0.22l2.39-0.96c0.5 0.38 1.03 0.7 1.62 0.94l0.36 2.54c0.04 0.24 0.23 0.41 0.47 0.41h3.84c0.24 0 0.44-0.17 0.47-0.41l0.36-2.54c0.59-0.24 1.13-0.56 1.62-0.94l2.39 0.96c0.22 0.08 0.47 0 0.59-0.22l1.92-3.32c0.12-0.22 0.07-0.47-0.12-0.61l-2.01-1.58z",
        "M12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z"
    ) }

    val Refresh by lazy { build(
        "refresh",
        "M17.65 6.35A7.96 7.96 0 0 0 12 4c-4.42 0-7.99 3.58-8 8s3.57 8 8 8c3.73 0 6.84-2.55 7.73-6h-2.08A5.99 5.99 0 0 1 12 18c-3.31 0-6-2.69-6-6s2.69-6 6-6c1.66 0 3.14 0.69 4.22 1.78L13 11h7V4l-2.35 2.35z"
    ) }

    /** Aspect: clean fullscreen / resize frame icon. */
    val Aspect by lazy { build(
        "aspect",
        "M19 12h-2v3h-3v2h5v-5zM7 9h3V7H5v5h2V9zm14-6H3c-1.1 0-2 0.9-2 2v14c0 1.1 0.9 2 2 2h18c1.1 0 2-0.9 2-2V5c0-1.1-0.9-2-2-2zm0 16.01H3V4.99h18v14.02z"
    ) }

    val Prev by lazy { build(
        "prev",
        "M15.41 7.41L14 6l-6 6 6 6 1.41-1.41L10.83 12z"
    ) }

    val Next by lazy { build(
        "next",
        "M10 6L8.59 7.41 13.17 12l-4.58 4.59L10 18l6-6z"
    ) }

    val Close by lazy { build(
        "close",
        "M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z"
    ) }

    val Clock by lazy { build(
        "clock",
        "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20zm0 18a8 8 0 1 1 0-16 8 8 0 0 1 0 16zm0.5-13H11v6l5.2 3.1 0.8-1.3-4.5-2.7V7z"
    ) }

    val Github by lazy { build(
        "github",
        "M12 2C6.48 2 2 6.58 2 12.26c0 4.53 2.87 8.37 6.84 9.73 0.5 0.1 0.68-0.22 0.68-0.49l-0.01-1.72c-2.78 0.62-3.37-1.37-3.37-1.37-0.45-1.18-1.11-1.5-1.11-1.5-0.91-0.64 0.07-0.62 0.07-0.62 1 0.07 1.53 1.06 1.53 1.06 0.89 1.57 2.34 1.12 2.91 0.86 0.09-0.66 0.35-1.12 0.63-1.38-2.22-0.26-4.56-1.14-4.56-5.07 0-1.12 0.39-2.03 1.03-2.75-0.1-0.26-0.45-1.3 0.1-2.7 0 0 0.84-0.28 2.75 1.05a9.36 9.36 0 0 1 5 0c1.91-1.33 2.75-1.05 2.75-1.05 0.55 1.4 0.2 2.44 0.1 2.7 0.64 0.72 1.03 1.63 1.03 2.75 0 3.94-2.34 4.8-4.57 5.06 0.36 0.32 0.68 0.94 0.68 1.9l-0.01 2.82c0 0.27 0.18 0.6 0.69 0.49A10.27 10.27 0 0 0 22 12.26C22 6.58 17.52 2 12 2z"
    ) }

    val Telegram by lazy { build(
        "telegram",
        "M21.9 4.6 18.9 19c-0.2 1-0.8 1.2-1.6 0.8l-4.5-3.3-2.2 2.1c-0.24 0.24-0.45 0.45-0.9 0.45l0.32-4.6 8.4-7.6c0.36-0.32-0.08-0.5-0.56-0.18L7.1 13.2 2.7 11.8c-0.95-0.3-0.97-0.95 0.2-1.4l17.7-6.8c0.8-0.3 1.5 0.18 1.3 1z"
    ) }

    val Search by lazy { build(
        "search",
        "M15.5 14h-0.79l-0.28-0.27A6.47 6.47 0 0 0 16 9.5 6.5 6.5 0 1 0 9.5 16c1.61 0 3.09-0.59 4.23-1.57l0.27 0.28v0.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z"
    ) }

    val StarFilled by lazy { build(
        "star_filled",
        "M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z"
    ) }

    /** Distinctive AuraTV Player TV + Live Play mark (matches ic_launcher_foreground.xml). */
    val LogoMark: ImageVector by lazy {
        fun nodes(d: String) = PathParser().parsePathString(d).toNodes()
        val b = ImageVector.Builder(
            name = "auratv_player_logo", defaultWidth = 64.dp, defaultHeight = 64.dp,
            viewportWidth = 108f, viewportHeight = 108f
        )
        // Dark glass TV bezel
        b.addPath(
            pathData = nodes("M21,28 h66 a8,8 0 0 1 8,8 v36 a8,8 0 0 1 -8,8 h-66 a8,8 0 0 1 -8,-8 v-36 a8,8 0 0 1 8,-8 z"),
            fill = SolidColor(Color(0xEB120E24))
        )
        // Inner ambient glow
        b.addPath(
            pathData = nodes("M23,30 h62 a6,6 0 0 1 6,6 v32 a6,6 0 0 1 -6,6 h-62 a6,6 0 0 1 -6,-6 v-32 a6,6 0 0 1 6,-6 z"),
            fill = Brush.radialGradient(
                colors = listOf(Color(0x55FF3D81), Color(0x2E7B61FF), Color(0x000B0916)),
                center = Offset(50f, 52f), radius = 36f
            )
        )
        // Glossy gradient frame stroke
        b.addPath(
            pathData = nodes("M21,28 h66 a8,8 0 0 1 8,8 v36 a8,8 0 0 1 -8,8 h-66 a8,8 0 0 1 -8,-8 v-36 a8,8 0 0 1 8,-8 z"),
            stroke = Brush.linearGradient(
                colors = listOf(Color(0xFFFF8F5E), Color(0xE6FFFFFF), Color(0xFF9A83FF)),
                start = Offset(14f, 28f), end = Offset(94f, 80f)
            ),
            strokeLineWidth = 3.2f
        )
        // Minimalist TV stand feet + bar
        b.addPath(
            pathData = nodes("M37,80 L32,87"),
            stroke = SolidColor(Color(0xCCFF7A45)),
            strokeLineWidth = 3.4f,
            strokeLineCap = StrokeCap.Round
        )
        b.addPath(
            pathData = nodes("M71,80 L76,87"),
            stroke = SolidColor(Color(0xCC7B61FF)),
            strokeLineWidth = 3.4f,
            strokeLineCap = StrokeCap.Round
        )
        b.addPath(
            pathData = nodes("M42,87 L66,87"),
            stroke = Brush.linearGradient(
                colors = listOf(Color(0xFFFF7A45), Color(0xFFFFFFFF), Color(0xFF7B61FF)),
                start = Offset(42f, 87f), end = Offset(66f, 87f)
            ),
            strokeLineWidth = 2.8f,
            strokeLineCap = StrokeCap.Round
        )
        // Vibrant Play triangle inside TV screen
        b.addPath(
            pathData = nodes("M44,41 C44,39.2 46,38.1 47.6,39.1 L67.8,51.6 C69.3,52.5 69.3,54.7 67.8,55.6 L47.6,68.1 C46,69.1 44,68 44,66.2 Z"),
            fill = Brush.linearGradient(
                colors = listOf(Color(0xFFFF7A45), Color(0xFFFF3D81), Color(0xFF7B61FF)),
                start = Offset(44f, 39f), end = Offset(69f, 68f)
            )
        )
        // Live dot top-right inside screen
        b.addPath(
            pathData = nodes("M81,38.5 m-3.2,0 a3.2,3.2 0 1,0 6.4,0 a3.2,3.2 0 1,0 -6.4,0"),
            fill = SolidColor(Color(0xFFFF4D6D))
        )
        b.build()
    }
}
