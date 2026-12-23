package tv.auratv.player.ui

import android.os.SystemClock
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import tv.auratv.player.PlayerKeyBridge
import tv.auratv.player.core.PlaybackRequest
import tv.auratv.player.core.PlayerFactory

/**
 * Aspect modes cycled by the on-screen Aspect button.
 *   Fit      - whole picture always visible (letterbox / pillarbox)
 *   Fill     - fills the screen, edges cropped  (RESIZE_MODE_ZOOM)
 *   Stretch  - fills the screen, distortion ignored (RESIZE_MODE_FILL)
 */
val ASPECT_LABELS = listOf("Fit", "Fill", "Stretch")
private fun aspectModeOf(index: Int) = when (index % 3) {
    1 -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
    2 -> AspectRatioFrameLayout.RESIZE_MODE_FILL
    else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
}

private const val KEYCODE_CHANNEL_UP = 166
private const val KEYCODE_CHANNEL_DOWN = 167
private const val KEYCODE_MENU = 82

/**
 * Fullscreen playback designed for both TV remotes (D-pad / CH+ / CH- / Menu)
 * and touch devices (tap anywhere to toggle controls, Prev/Next/Aspect/Favorite/Close).
 */
@UnstableApi
@Composable
fun PlayerScreen(store: Store, initialRequest: PlaybackRequest) {
    val context = LocalContext.current
    val isTv = LocalIsTv.current
    val compact = LocalCompactLayout.current
    var request by remember { mutableStateOf(initialRequest) }
    var error by remember { mutableStateOf<String?>(null) }
    var bannerVisible by remember { mutableStateOf(true) }
    var controlsVisible by remember { mutableStateOf(false) }
    var buffering by remember { mutableStateOf(false) }
    var aspectChip by remember { mutableStateOf<String?>(null) }
    var interaction by remember { mutableStateOf(0) }
    var retryCount by remember { mutableStateOf(0) }
    var centerDownAt by remember { mutableLongStateOf(0L) }
    var longPressFired by remember { mutableStateOf(false) }
    val aspectIndex by store.aspectMode.collectAsState()
    val favorites by store.favorites.collectAsState()

    val player = remember { PlayerFactory.create(context, isLive = true) }
    val playerView = remember {
        PlayerView(context).apply {
            useController = false
            setShutterBackgroundColor(0xFF0A0912.toInt())
            isFocusable = false
            isFocusableInTouchMode = false
        }
    }

    val rootFocus = remember { FocusRequester() }
    val aspectFocus = remember { FocusRequester() }
    val retryFocus = remember { FocusRequester() }

    // Apply aspect mode reliably to both PlayerView AND its inner AspectRatioFrameLayout
    fun applyAspectMode(view: PlayerView, modeIndex: Int) {
        val mode = aspectModeOf(modeIndex)
        view.resizeMode = mode
        view.findViewById<AspectRatioFrameLayout>(androidx.media3.ui.R.id.exo_content_frame)
            ?.setResizeMode(mode)
        view.post {
            view.requestLayout()
            view.invalidate()
        }
    }

    LaunchedEffect(aspectIndex) { applyAspectMode(playerView, aspectIndex) }

    LaunchedEffect(request.url) {
        playerView.player = player
        error = null
        retryCount = 0
        player.setMediaItem(MediaItem.fromUri(request.url))
        player.prepare()
        player.playWhenReady = true
        playerView.setKeepScreenOn(true)
    }

    LaunchedEffect(request.url, bannerVisible, interaction) {
        if (bannerVisible && !controlsVisible) {
            delay(5000)
            bannerVisible = false
        }
    }
    LaunchedEffect(controlsVisible, interaction) {
        if (controlsVisible) {
            delay(7000)
            controlsVisible = false
            bannerVisible = false
        }
    }
    LaunchedEffect(controlsVisible) {
        if (!controlsVisible && isTv) runCatching { rootFocus.requestFocus() }
    }
    LaunchedEffect(aspectChip, interaction) {
        if (aspectChip != null) {
            delay(1400)
            aspectChip = null
        }
    }
    LaunchedEffect(Unit) {
        if (isTv) {
            repeat(6) {
                if (runCatching { rootFocus.requestFocus() }.isSuccess) return@LaunchedEffect
                delay(70)
            }
        }
    }
    LaunchedEffect(error) {
        if (error != null && isTv) {
            repeat(6) {
                if (runCatching { retryFocus.requestFocus() }.isSuccess) return@LaunchedEffect
                delay(70)
            }
        }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                buffering = state == Player.STATE_BUFFERING
            }
            override fun onPlayerError(err: PlaybackException) {
                buffering = false
                if (retryCount < 3) {
                    retryCount++
                    playerView.postDelayed({ player.prepare() }, 3000L)
                } else {
                    error = err.errorCodeName
                }
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    fun zap(delta: Int) {
        val list = request.channels
        if (list.isEmpty()) return
        val next = (request.channelIndex + delta).mod(list.size)
        val ch = list[next]
        request = request.copy(url = ch.url, title = ch.name, logo = ch.logo, channelIndex = next)
        bannerVisible = true
        interaction++
    }

    fun cycleAspect() {
        val next = (aspectIndex + 1) % 3
        store.setAspectMode(next)
        aspectChip = "Aspect: ${ASPECT_LABELS[next]}"
        interaction++
    }

    fun toggleFavoriteCurrent() {
        val ch = request.channels.getOrNull(request.channelIndex) ?: return
        val added = store.toggleFavorite(ch)
        Toast.makeText(
            context,
            if (added) "Added to favorites" else "Removed from favorites",
            Toast.LENGTH_SHORT
        ).show()
        bannerVisible = true
        interaction++
    }

    fun toggleOverlay() {
        val show = !controlsVisible
        controlsVisible = show
        bannerVisible = show
        interaction++
    }

    // Bulletproof Activity-level remote key bridge: CH+ / CH- ALWAYS zap
    // immediately without needing to press OK first, even if focus wasn't on rootFocus.
    DisposableEffect(Unit) {
        PlayerKeyBridge.handler = { ev ->
            val kc = ev.keyCode
            val repeat0 = ev.repeatCount == 0
            val isDown = ev.action == android.view.KeyEvent.ACTION_DOWN
            val isUp = ev.action == android.view.KeyEvent.ACTION_UP
            when {
                kc == KEYCODE_CHANNEL_UP && isDown && repeat0 -> { zap(1); true }
                kc == KEYCODE_CHANNEL_DOWN && isDown && repeat0 -> { zap(-1); true }
                (kc == KEYCODE_CHANNEL_UP || kc == KEYCODE_CHANNEL_DOWN) && isUp -> true
                !controlsVisible && error == null && kc == android.view.KeyEvent.KEYCODE_DPAD_UP && isDown && repeat0 -> { zap(1); true }
                !controlsVisible && error == null && kc == android.view.KeyEvent.KEYCODE_DPAD_DOWN && isDown && repeat0 -> { zap(-1); true }
                !controlsVisible && error == null && (kc == android.view.KeyEvent.KEYCODE_DPAD_UP || kc == android.view.KeyEvent.KEYCODE_DPAD_DOWN) && isUp -> true
                kc == KEYCODE_MENU && isUp -> { toggleOverlay(); true }
                else -> false
            }
        }
        onDispose {
            PlayerKeyBridge.handler = null
        }
    }

    val safeMod = if (isTv) Modifier else Modifier.statusBarsPadding().navigationBarsPadding().displayCutoutPadding()

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(rootFocus)
            .focusable()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { toggleOverlay() }
            .onPreviewKeyEvent { e ->
                val kc = e.nativeKeyEvent.keyCode
                val isCenter = e.key == Key.DirectionCenter ||
                    e.key == Key.Enter || e.key == Key.NumPadEnter
                val repeat0 = e.nativeKeyEvent.repeatCount == 0
                when (e.type) {
                    KeyEventType.KeyDown -> when {
                        kc == KEYCODE_CHANNEL_UP && repeat0 -> { zap(1); true }
                        kc == KEYCODE_CHANNEL_DOWN && repeat0 -> { zap(-1); true }
                        e.key == Key.DirectionUp && !controlsVisible && repeat0 -> { zap(1); true }
                        e.key == Key.DirectionDown && !controlsVisible && repeat0 -> { zap(-1); true }
                        isCenter && !controlsVisible -> {
                            if (repeat0) {
                                centerDownAt = SystemClock.elapsedRealtime()
                                longPressFired = false
                            } else if (!longPressFired &&
                                SystemClock.elapsedRealtime() - centerDownAt > 600
                            ) {
                                longPressFired = true
                                toggleFavoriteCurrent()
                            }
                            true
                        }
                        else -> false
                    }
                    KeyEventType.KeyUp -> when {
                        kc == KEYCODE_CHANNEL_UP || kc == KEYCODE_CHANNEL_DOWN -> true
                        e.key == Key.DirectionUp && !controlsVisible -> true
                        e.key == Key.DirectionDown && !controlsVisible -> true
                        isCenter && !controlsVisible -> {
                            if (!longPressFired) {
                                controlsVisible = true
                                bannerVisible = true
                                interaction++
                            }
                            true
                        }
                        kc == KEYCODE_MENU -> { toggleOverlay(); true }
                        else -> false
                    }
                    else -> false
                }
            }
    ) {
        AndroidView(
            factory = { playerView },
            update = { applyAspectMode(it, aspectIndex) },
            modifier = Modifier.fillMaxSize()
        )

        // ---- top info banner ----
        AnimatedVisibility(
            visible = bannerVisible,
            enter = slideInVertically(initialOffsetY = { -it / 2 }) + fadeIn(tween(200)),
            exit = slideOutVertically(targetOffsetY = { -it / 2 }) + fadeOut(tween(180)),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            InfoBanner(
                request = request,
                isFavorite = favorites.any { it.url == request.url },
                aspectLabel = ASPECT_LABELS[aspectIndex % 3],
                compact = compact,
                modifier = safeMod
            )
        }

        // ---- transient aspect chip ----
        AnimatedVisibility(
            visible = aspectChip != null,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(250)),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Box(Modifier.fillMaxWidth().padding(top = 96.dp), contentAlignment = Alignment.TopCenter) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Aura.Surface.copy(alpha = 0.95f))
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        aspectChip ?: "",
                        color = Aura.TextPrimary,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }

        // ---- buffering pill ----
        if (buffering && error == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Row(
                    Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Aura.Surface.copy(alpha = 0.92f))
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(strokeWidth = 2.5.dp, modifier = Modifier.size(18.dp), color = Aura.Magenta)
                    Text("Buffering…", color = Aura.TextSecondary, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // ---- bottom: control bar (works for both TV D-pad and touch) ----
        AnimatedVisibility(
            visible = controlsVisible,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(tween(180)),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(tween(160)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            ControlBar(
                aspectLabel = ASPECT_LABELS[aspectIndex % 3],
                isFavorite = favorites.any { it.url == request.url },
                aspectFocus = aspectFocus,
                isTv = isTv,
                compact = compact,
                onPrev = { zap(-1) },
                onNext = { zap(1) },
                onCycleAspect = { cycleAspect() },
                onToggleFavorite = { toggleFavoriteCurrent() },
                onClose = { store.closePlayer() },
                modifier = safeMod
            )
        }

        // ---- remote hints (TV only) ----
        AnimatedVisibility(
            visible = isTv && bannerVisible && !controlsVisible,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(160)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Box(Modifier.fillMaxWidth().padding(bottom = 20.dp), contentAlignment = Alignment.BottomCenter) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Aura.Surface.copy(alpha = 0.9f))
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    RemoteHints(
                        "CH + / −" to "channel",
                        "Up / Down" to "channel",
                        "OK" to "controls",
                        "Hold OK" to "favorite",
                        "Back" to "exit"
                    )
                }
            }
        }

        // ---- error card ----
        error?.let { msg ->
            ErrorCard(msg, retryFocus) {
                error = null
                retryCount = 0
                player.prepare()
            }
        }
    }

    BackHandler {
        if (controlsVisible) {
            controlsVisible = false
            bannerVisible = false
        } else store.closePlayer()
    }

    DisposableEffect(Unit) {
        onDispose {
            player.stop()
            player.release()
        }
    }
}

/** Channel info glass card: logo, LIVE pill, name/category, position, aspect, clock. */
@Composable
private fun InfoBanner(
    request: PlaybackRequest,
    isFavorite: Boolean,
    aspectLabel: String,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.72f))
            .padding(horizontal = if (compact) 16.dp else 24.dp, vertical = if (compact) 12.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (request.logo != null) {
            AsyncImage(
                model = request.logo,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(width = if (compact) 52.dp else 72.dp, height = if (compact) 32.dp else 42.dp)
            )
            Spacer(Modifier.width(12.dp))
        }
        val pulse = rememberInfiniteTransition(label = "livePulse")
        val dotAlpha by pulse.animateFloat(
            initialValue = 1f,
            targetValue = 0.35f,
            animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
            label = "liveDot"
        )
        Row(
            Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Aura.Gradient)
                .padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                Modifier
                    .size(6.dp)
                    .background(Color.White.copy(alpha = dotAlpha), RoundedCornerShape(999.dp))
            )
            Text("LIVE", color = Color.White, style = MaterialTheme.typography.labelSmall)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                request.title,
                color = Aura.TextPrimary,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val ch = request.channels.getOrNull(request.channelIndex)
            if (ch != null) {
                Text(
                    "${ch.category.ifBlank { "Live TV" }}  ·  ${request.channelIndex + 1} / ${request.channels.size}  ·  $aspectLabel",
                    color = Aura.TextSecondary,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (isFavorite) {
            Icon(Icons.Star, contentDescription = "Favorite", tint = Aura.Magenta, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
        }
        if (!compact) {
            ClockText(style = MaterialTheme.typography.titleMedium)
        }
    }
}

/** Bottom control tray with Prev/Next/Aspect/Favorite/Exit for TV & touch. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ControlBar(
    aspectLabel: String,
    isFavorite: Boolean,
    aspectFocus: FocusRequester,
    isTv: Boolean,
    compact: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onCycleAspect: () -> Unit,
    onToggleFavorite: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        if (isTv) {
            repeat(6) {
                if (runCatching { aspectFocus.requestFocus() }.isSuccess) return@LaunchedEffect
                delay(70)
            }
        }
    }
    Box(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 20.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        FlowRow(
            Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Aura.Surface.copy(alpha = 0.94f))
                .border(1.dp, Aura.Border.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ControlBarButton(
                label = if (compact) "" else "Prev",
                icon = Icons.Prev,
                onClick = onPrev
            )
            ControlBarButton(
                label = "Aspect: $aspectLabel",
                icon = Icons.Aspect,
                modifier = Modifier.focusRequester(aspectFocus),
                onClick = onCycleAspect
            )
            ControlBarButton(
                label = if (compact) "" else if (isFavorite) "Saved" else "Favorite",
                icon = Icons.Star,
                tint = if (isFavorite) Aura.Magenta else Aura.TextSecondary,
                onClick = onToggleFavorite
            )
            ControlBarButton(
                label = if (compact) "" else "Next",
                icon = Icons.Next,
                onClick = onNext
            )
            ControlBarButton(
                label = if (compact) "" else "Exit",
                icon = Icons.Close,
                onClick = onClose
            )
        }
    }
}

@Composable
private fun ControlBarButton(
    label: String,
    icon: ImageVector,
    tint: Color = Aura.TextSecondary,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .onFocusChanged { focused = it.hasFocus }
            .tvFocusable(corner = 10.dp, scale = 1.05f)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (focused) Aura.SurfaceRaised else Aura.SurfaceRaised.copy(alpha = 0.45f),
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = if (label.isEmpty()) 14.dp else 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            icon, contentDescription = label.ifEmpty { "Control" },
            tint = if (focused) Aura.TextPrimary else tint,
            modifier = Modifier.size(20.dp)
        )
        if (label.isNotEmpty()) {
            Text(
                label,
                color = if (focused) Aura.TextPrimary else tint,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

/** Error card with retry, in the AuraTV glass style. */
@Composable
private fun ErrorCard(message: String, retryFocus: FocusRequester, onRetry: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Aura.Surface)
                .border(1.dp, Aura.Border, RoundedCornerShape(18.dp))
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Stream error", color = Aura.Danger, style = MaterialTheme.typography.headlineSmall)
            Text(
                message, color = Aura.TextSecondary,
                style = MaterialTheme.typography.bodyMedium, maxLines = 3,
                textAlign = TextAlign.Center
            )
            TvButton("Retry", onClick = onRetry, filled = true, modifier = Modifier.focusRequester(retryFocus))
        }
    }
}
