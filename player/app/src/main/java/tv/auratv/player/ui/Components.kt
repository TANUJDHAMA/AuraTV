package tv.auratv.player.ui

import android.os.SystemClock
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * True on portrait phones / narrow screens: the side rail turns into a bottom bar,
 * grids use a smaller minimum tile and fixed-width panels become fluid.
 */
val LocalCompactLayout = staticCompositionLocalOf { false }

/** True when running on an Android TV / Leanback device. */
val LocalIsTv = staticCompositionLocalOf { false }

/**
 * Requests initial focus as soon as the target is attached - the single most
 * important thing for D-pad support: without a focused node, every D-pad
 * press does nothing. Retries a few times while the list is still measuring.
 */
@Composable
fun InitialFocus(requester: FocusRequester, condition: Boolean = true) {
    var launched by remember { mutableStateOf(false) }
    if (condition && !launched) {
        launched = true
        LaunchedEffect(requester) {
            repeat(6) {
                if (runCatching { requester.requestFocus() }.isSuccess) return@LaunchedEffect
                delay(70L)
            }
        }
    }
}

/**
 * Ambient "aura" backdrop painted ONCE via drawWithCache - keeps the rich
 * charcoal-violet AuraTV look with zero continuous per-frame GPU redraw cost,
 * leaving every frame for butter-smooth focus animations and scrolling.
 */
@Composable
fun AuraBackground(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxSize()
            .background(Aura.Background)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val b1 = Brush.radialGradient(
                    colors = listOf(Aura.Magenta.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(0.80f * w, 0.20f * h),
                    radius = 0.44f * w
                )
                val b2 = Brush.radialGradient(
                    colors = listOf(Aura.Violet.copy(alpha = 0.11f), Color.Transparent),
                    center = Offset(0.14f * w, 0.92f * h),
                    radius = 0.42f * w
                )
                val b3 = Brush.radialGradient(
                    colors = listOf(Aura.Coral.copy(alpha = 0.07f), Color.Transparent),
                    center = Offset(0.95f * w, 0.96f * h),
                    radius = 0.30f * w
                )
                onDrawBehind {
                    drawCircle(b1, radius = 0.44f * w, center = Offset(0.80f * w, 0.20f * h))
                    drawCircle(b2, radius = 0.42f * w, center = Offset(0.14f * w, 0.92f * h))
                    drawCircle(b3, radius = 0.30f * w, center = Offset(0.95f * w, 0.96f * h))
                }
            }
    )
}

/**
 * Apple-inspired TV focus visuals: spring scale-up and a crisp Coral -> Magenta -> Violet
 * gradient ring with a soft ambient glow. Runs purely in the draw phase so grids stay
 * buttery smooth on low-RAM TVs.
 */
@Composable
fun Modifier.tvFocusable(
    corner: Dp = 14.dp,
    scale: Float = 1.05f,
    ring: Boolean = true
): Modifier {
    var focused by remember { mutableStateOf(false) }
    val scaleAnim by animateFloatAsState(
        targetValue = if (focused) scale else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "focusScale"
    )
    return this
        .onFocusChanged { focused = it.hasFocus }
        .graphicsLayer {
            scaleX = scaleAnim
            scaleY = scaleAnim
        }
        .drawBehind {
            if (ring && focused) {
                val stroke = 2.dp.toPx()
                val half = stroke / 2f
                val cr = corner.toPx() + half
                // Subtle outer halo glow
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Aura.Coral.copy(alpha = 0.22f),
                            Aura.Magenta.copy(alpha = 0.26f),
                            Aura.Violet.copy(alpha = 0.22f)
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    ),
                    topLeft = Offset(-4.dp.toPx(), -4.dp.toPx()),
                    size = Size(size.width + 8.dp.toPx(), size.height + 8.dp.toPx()),
                    cornerRadius = CornerRadius(cr + 4.dp.toPx(), cr + 4.dp.toPx()),
                    style = Stroke(width = 4.dp.toPx())
                )
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Aura.Coral, Aura.Magenta, Aura.Violet),
                        start = Offset(-half, 0f),
                        end = Offset(size.width + half, 0f)
                    ),
                    topLeft = Offset(-half, -half),
                    size = Size(size.width + stroke, size.height + stroke),
                    cornerRadius = CornerRadius(cr, cr),
                    style = Stroke(width = stroke)
                )
            }
        }
}

/** Live clock, pixel-aligned top-right like AuraTV Home; ticks on the minute. */
@Composable
fun ClockText(
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleMedium
) {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(60_000L - now % 60_000L + 50L)
        }
    }
    Text(
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(now)),
        color = Aura.TextSecondary,
        style = style,
        modifier = modifier
    )
}

/** Glass tray surface used for rails, banners and control bars. */
@Composable
fun Modifier.glassTray(corner: Dp = 18.dp): Modifier =
    background(Aura.Surface.copy(alpha = Aura.GlassAlpha), RoundedCornerShape(corner))
        .border(1.dp, Aura.Border.copy(alpha = 0.8f), RoundedCornerShape(corner))

/**
 * Channel tile for the grids: 16:9 logo box that fills whatever cell the
 * grid gives it, with number + favorite badges and the channel name
 * underneath in full 10-foot-readable type.
 * OK = play, long-press OK = toggle favorite (with a toast).
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun ChannelCard(
    number: Int,
    name: String,
    logo: String?,
    category: String,
    isFavorite: Boolean,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Boolean
) {
    val context = LocalContext.current
    var focused by remember { mutableStateOf(false) }
    // long-press tracking: dpad-held OK sends repeated KeyDowns with rising
    // repeatCount - we fire the favorite once, deduped against every other
    // path (touch long-press, keyboard hold) by an 800ms window.
    var centerDownAt by remember { mutableLongStateOf(0L) }
    var longFired by remember { mutableStateOf(false) }
    var lastLongToggle by remember { mutableLongStateOf(0L) }

    fun toggleFavoriteOnce() {
        val now = SystemClock.elapsedRealtime()
        if (now - lastLongToggle < 800L) return
        lastLongToggle = now
        val added = onToggleFavorite()
        Toast.makeText(
            context,
            if (added) "Added to favorites" else "Removed from favorites",
            Toast.LENGTH_SHORT
        ).show()
    }

    Column(modifier = modifier) {
        val cardShape = RoundedCornerShape(16.dp)
        // Smooth spring scale + soft ambient lift on focus
        val scaleAnim by animateFloatAsState(
            targetValue = if (focused) 1.055f else 1f,
            animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
            label = "cardScale"
        )
        val glowAlpha by animateFloatAsState(
            targetValue = if (focused) 1f else 0f,
            animationSpec = tween(180),
            label = "cardGlow"
        )
        val bgColor = if (focused) Aura.SurfaceRaised else Aura.Surface.copy(alpha = 0.90f)
        val titleColor = if (focused) Aura.TextPrimary else Aura.TextSecondary
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .graphicsLayer {
                    scaleX = scaleAnim
                    scaleY = scaleAnim
                }
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .onFocusChanged { focused = it.isFocused || it.hasFocus }
                .drawWithCache {
                    val stroke = 2.dp.toPx()
                    val half = stroke / 2f
                    val cr = 16.dp.toPx() + half
                    val ringBrush = Brush.linearGradient(
                        colors = listOf(Aura.Coral, Aura.Magenta, Aura.Violet),
                        start = Offset(-half, 0f),
                        end = Offset(size.width + half, size.height)
                    )
                    onDrawBehind {
                        if (glowAlpha > 0.02f) {
                            drawRoundRect(
                                brush = ringBrush,
                                alpha = glowAlpha,
                                topLeft = Offset(-half, -half),
                                size = Size(size.width + stroke, size.height + stroke),
                                cornerRadius = CornerRadius(cr, cr),
                                style = Stroke(width = stroke)
                            )
                        }
                    }
                }
                .onPreviewKeyEvent { e ->
                    val isCenter = e.key == Key.DirectionCenter ||
                        e.key == Key.Enter || e.key == Key.NumPadEnter
                    val isMenuOrFav = e.nativeKeyEvent.keyCode == 82 || // KEYCODE_MENU
                        e.nativeKeyEvent.keyCode == 185 || // KEYCODE_PROG_YELLOW
                        e.nativeKeyEvent.keyCode == 174    // KEYCODE_BOOKMARK
                    val repeat = e.nativeKeyEvent.repeatCount
                    when (e.type) {
                        KeyEventType.KeyDown -> when {
                            isMenuOrFav && repeat == 0 -> {
                                toggleFavoriteOnce()
                                true
                            }
                            isCenter && repeat == 0 -> {
                                centerDownAt = SystemClock.elapsedRealtime()
                                longFired = false
                                false
                            }
                            isCenter && !longFired &&
                                SystemClock.elapsedRealtime() - centerDownAt > 500 -> {
                                longFired = true
                                toggleFavoriteOnce()
                                true
                            }
                            else -> false
                        }
                        KeyEventType.KeyUp -> if (isCenter && longFired) {
                            longFired = false
                            true
                        } else false
                        else -> false
                    }
                }
                .clip(cardShape)
                .background(bgColor)
                .border(
                    width = 1.dp,
                    color = if (focused) Color.Transparent else Color.White.copy(alpha = 0.08f),
                    shape = cardShape
                )
                .combinedClickable(
                    onClick = onPlay,
                    onLongClick = { toggleFavoriteOnce() }
                ),
            contentAlignment = Alignment.Center
        ) {
            val imageRequest = remember(logo) {
                ImageRequest.Builder(context)
                    .data(logo)
                    .size(256, 144)
                    .crossfade(100)
                    .allowRgb565(true)
                    .build()
            }
            AsyncImage(
                model = imageRequest,
                contentDescription = name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .alpha(if (focused) 1f else 0.90f)
            )
            if (number > 0) {
                Text(
                    "$number",
                    color = Aura.TextPrimary,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(7.dp)
                        .background(Color.Black.copy(alpha = 0.58f), RoundedCornerShape(7.dp))
                        .border(0.5.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(7.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            // One-tap favorite badge (always visible when favorited or focused; easy touch target on mobile)
            val isTv = LocalIsTv.current
            if (isFavorite || !isTv || focused) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            if (isFavorite) Aura.Magenta.copy(alpha = 0.28f)
                            else Color.Black.copy(alpha = 0.36f)
                        )
                        .border(
                            0.5.dp,
                            if (isFavorite) Aura.Magenta.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.12f),
                            CircleShape
                        )
                        .clickable { toggleFavoriteOnce() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (isFavorite) Icons.StarFilled else Icons.Star,
                        contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                        tint = if (isFavorite) Color(0xFFFF88B5) else Color.White.copy(alpha = 0.65f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(
            name,
            color = titleColor,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (category.isNotBlank()) {
            Text(
                category,
                color = Aura.TextMuted,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Small icon button with the gradient TV focus ring; 48dp remote target. */
@Composable
fun TvIconButton(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    tint: Color = Aura.TextSecondary,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .size(44.dp)
            .onFocusChanged { focused = it.hasFocus }
            .tvFocusable(corner = 999.dp, scale = 1.08f)
            .clip(CircleShape)
            .background(if (focused) Aura.SurfaceRaised else Color.Transparent, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon, contentDescription = contentDescription,
            tint = if (focused) Aura.TextPrimary else tint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun EmptyState(icon: ImageVector, text: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(Modifier.size(140.dp).background(Aura.Violet.copy(alpha = 0.10f), CircleShape))
            Icon(
                icon, contentDescription = null,
                tint = Aura.TextMuted, modifier = Modifier.size(54.dp)
            )
        }
        Text(
            text,
            color = Aura.TextSecondary,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
    }
}

/** Status pill for playlist loads - spinner + message in a glass chip. */
@Composable
fun SyncPill(text: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Aura.Surface)
            .border(1.dp, Aura.Border, RoundedCornerShape(999.dp))
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CircularProgressIndicator(
            strokeWidth = 2.dp,
            modifier = Modifier.size(16.dp),
            color = Aura.Magenta
        )
        Text(text, color = Aura.TextSecondary, style = MaterialTheme.typography.labelLarge)
    }
}

/** Branded first-run / loading panel: breathing AuraTV logo + message. */
@Composable
fun BrandedLoading(message: String, modifier: Modifier = Modifier) {
    // One tiny, isolated animation clock that exists only while a playlist
    // is actually downloading - nothing else in the app animates forever.
    val t = rememberInfiniteTransition(label = "boot")
    val pulse by t.animateFloat(
        0.97f, 1.03f,
        infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(160.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(Aura.Magenta.copy(alpha = 0.18f), Color.Transparent)
                        ),
                        CircleShape
                    )
            )
            Icon(
                Icons.LogoMark, contentDescription = "AuraTV",
                tint = Color.Unspecified,
                modifier = Modifier.size(120.dp).scale(pulse)
            )
        }
        Text(
            message,
            color = Aura.TextSecondary,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
fun TvTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Aura.TextSecondary) },
        singleLine = true,
        modifier = modifier,
        textStyle = MaterialTheme.typography.bodyLarge,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Aura.TextPrimary,
            unfocusedTextColor = Aura.TextPrimary,
            focusedBorderColor = Aura.Magenta,
            focusedContainerColor = Aura.SurfaceRaised,
            unfocusedBorderColor = Aura.Border,
            cursorColor = Aura.Magenta,
            unfocusedContainerColor = Aura.Surface
        )
    )
}

/** Primary action button; filled ones use the signature gradient. 48dp+ tall. */
@Composable
fun TvButton(
    text: String,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .onFocusChanged { focused = it.hasFocus }
            .tvFocusable(corner = 14.dp, scale = 1.04f)
            .clip(shape)
            .drawBehind {
                if (filled && enabled) {
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Aura.Coral, Aura.Magenta, Aura.Violet),
                            start = Offset.Zero,
                            end = Offset(size.width, 0f)
                        ),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                    )
                }
            }
            .then(
                if (filled && enabled) Modifier
                else Modifier.background(
                    when {
                        !enabled -> Aura.SurfaceRaised.copy(alpha = 0.55f)
                        focused -> Aura.SurfaceRaised.copy(alpha = 0.95f)
                        else -> Aura.SurfaceRaised.copy(alpha = 0.45f)
                    },
                    shape
                )
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = when {
                !enabled -> Aura.TextMuted
                filled -> Color.White
                focused -> Aura.TextPrimary
                else -> Aura.TextSecondary
            },
            style = MaterialTheme.typography.labelLarge
        )
    }
}

/** Rounded "key chip" row used by the remote-hint bars. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RemoteHints(vararg hints: Pair<String, String>) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(26.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        hints.forEach { (key, action) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier
                        .background(Aura.SurfaceRaised, RoundedCornerShape(7.dp))
                        .border(1.dp, Aura.Border, RoundedCornerShape(7.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        key, color = Aura.TextPrimary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Text(action, color = Aura.TextSecondary, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
