package tv.auratv.player.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.animateFloatAsState
import kotlinx.coroutines.launch
import tv.auratv.player.core.AppUpdater
import tv.auratv.player.core.PlayerUpdateInfo

/** The four sections of the app - nothing more, nothing less. */
enum class Section(val label: String, val icon: ImageVector) {
    CHANNELS("Channels", Icons.LiveTv),
    CATEGORIES("Categories", Icons.Guide),
    FAVORITES("Favorites", Icons.Star),
    SETTINGS("Settings", Icons.Settings)
}

/**
 * The shell: sleek Apple-glass AuraTV side rail on TV / tablets / landscape phones,
 * frosted bottom navigation bar on portrait phones. No dummy focus traps - D-pad
 * moves naturally between the rail and content items.
 */
@Composable
fun App(store: Store) {
    val compact = LocalCompactLayout.current
    val isTv = LocalIsTv.current
    var sectionName by rememberSaveable { mutableStateOf(Section.CHANNELS.name) }
    val current = Section.valueOf(sectionName)
    val playRequest by store.playRequest.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var availableUpdate by remember { mutableStateOf<PlayerUpdateInfo?>(null) }
    var updating by remember { mutableStateOf(false) }
    var updateProgress by remember { mutableFloatStateOf(0f) }
    var updateStatus by remember { mutableStateOf("") }
    var updateError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        availableUpdate = AppUpdater.checkForUpdate(context)
    }

    Box(Modifier.fillMaxSize()) {
        AuraBackground()

        val insetsMod = if (isTv) {
            Modifier
        } else {
            Modifier
                .statusBarsPadding()
                .navigationBarsPadding()
                .displayCutoutPadding()
                .imePadding()
        }

        val sectionContent: @Composable () -> Unit = {
            AnimatedContent(
                targetState = current,
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 28 }) togetherWith
                        fadeOut(tween(140))
                },
                label = "section",
                modifier = Modifier.fillMaxSize()
            ) { s ->
                when (s) {
                    Section.CHANNELS -> ChannelsScreen(store)
                    Section.CATEGORIES -> CategoriesScreen(store)
                    Section.FAVORITES -> FavoritesScreen(store)
                    Section.SETTINGS -> SettingsScreen(store)
                }
            }
        }

        if (compact) {
            Column(Modifier.fillMaxSize().then(insetsMod)) {
                Box(Modifier.weight(1f).fillMaxWidth()) { sectionContent() }
                BottomBar(current) { sectionName = it.name }
            }
        } else {
            Row(Modifier.fillMaxSize().then(insetsMod)) {
                Rail(current) { sectionName = it.name }
                Box(Modifier.weight(1f).fillMaxHeight()) { sectionContent() }
            }
        }

        playRequest?.let { PlayerScreen(store, it) }

        availableUpdate?.let { upd ->
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Aura.Surface)
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("Update Available", style = MaterialTheme.typography.headlineSmall, color = Aura.TextPrimary)
                    Text(
                        "AuraTV Player v${AppUpdater.currentVersionName(context)} → v${upd.versionName}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Aura.Magenta,
                    )
                    if (upd.changelog.isNotBlank()) {
                        Text(upd.changelog, style = MaterialTheme.typography.bodyMedium, color = Aura.TextSecondary)
                    }
                    if (updating) {
                        LinearProgressIndicator(
                            progress = { updateProgress },
                            color = Aura.Magenta,
                            trackColor = Aura.SurfaceRaised,
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                        )
                        Text(updateStatus, style = MaterialTheme.typography.labelMedium, color = Aura.TextSecondary)
                    } else if (updateError != null) {
                        Text(updateError ?: "", style = MaterialTheme.typography.labelMedium, color = Aura.Danger)
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TvButton(
                            if (updating) "Downloading…" else "Update Now",
                            filled = true,
                            enabled = !updating,
                        ) {
                            scope.launch {
                                updating = true
                                updateError = null
                                updateStatus = "Downloading…"
                                try {
                                    AppUpdater.downloadAndInstall(context, upd) { pct, msg ->
                                        updateProgress = pct
                                        updateStatus = msg
                                    }
                                    updating = false
                                } catch (t: Throwable) {
                                    updating = false
                                    updateError = t.message ?: "Update failed"
                                }
                            }
                        }
                        if (!updating) {
                            TvButton("Later") { availableUpdate = null }
                        }
                    }
                }
            }
        }
    }
}

/** Frosted glass side rail with the unique AuraTV Player TV+Play mark and hairline border. */
@Composable
private fun Rail(current: Section, onSelect: (Section) -> Unit) {
    val isTv = LocalIsTv.current
    Row(Modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(if (isTv) 122.dp else 94.dp)
                .fillMaxHeight()
                .background(Aura.Surface.copy(alpha = 0.84f))
                .padding(vertical = if (isTv) 22.dp else 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (isTv) 10.dp else 6.dp)
        ) {
            // Logo mark with subtle ambient halo
            Box(contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .size(if (isTv) 68.dp else 52.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(Aura.Magenta.copy(alpha = 0.22f), Color.Transparent)
                            ),
                            RoundedCornerShape(999.dp)
                        )
                )
                Icon(
                    Icons.LogoMark,
                    contentDescription = "AuraTV Player",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(if (isTv) 58.dp else 44.dp)
                )
            }
            Spacer(Modifier.height(if (isTv) 14.dp else 6.dp))
            Section.entries.forEach { s ->
                RailItem(s, current == s, onSelect)
            }
        }
        // Subtle Apple-glass hairline divider
        Box(
            Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(Color.White.copy(alpha = 0.06f))
        )
    }
}

@Composable
private fun RailItem(section: Section, selected: Boolean, onSelect: (Section) -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val indicatorAlpha by animateFloatAsState(
        if (selected) 1f else 0f, tween(220), label = "railIndicator"
    )
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .size(width = 3.5.dp, height = 34.dp)
                .alpha(indicatorAlpha)
                .background(Aura.Gradient, RoundedCornerShape(topEnd = 3.dp, bottomEnd = 3.dp))
        )
        val shape = RoundedCornerShape(14.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .height(68.dp)
                .onFocusChanged { focused = it.isFocused || it.hasFocus }
                .tvFocusable(corner = 14.dp, scale = 1.04f)
                .clip(shape)
                .background(
                    when {
                        focused -> Aura.SurfaceRaised.copy(alpha = 0.96f)
                        selected -> Color.White.copy(alpha = 0.07f)
                        else -> Color.Transparent
                    },
                    shape
                )
                .border(
                    width = if (selected && !focused) 0.5.dp else 0.dp,
                    color = if (selected && !focused) Color.White.copy(alpha = 0.12f) else Color.Transparent,
                    shape = shape
                )
                .clickable { onSelect(section) },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                if (section == Section.FAVORITES && selected) Icons.StarFilled else section.icon,
                contentDescription = section.label,
                tint = when {
                    focused -> Aura.TextPrimary
                    selected -> Aura.Magenta
                    else -> Aura.TextMuted
                },
                modifier = Modifier.size(25.dp)
            )
            Spacer(Modifier.height(5.dp))
            Text(
                section.label,
                color = when {
                    focused -> Aura.TextPrimary
                    selected -> Aura.TextPrimary
                    else -> Aura.TextMuted
                },
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Phone / narrow-screen navigation: frosted glass bottom bar. */
@Composable
private fun BottomBar(current: Section, onSelect: (Section) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.07f)))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Aura.Surface.copy(alpha = 0.94f))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Section.entries.forEach { s ->
                BottomNavItem(s, current == s, Modifier.weight(1f)) { onSelect(s) }
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    section: Section,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onSelect: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                if (selected) Color.White.copy(alpha = 0.08f) else Color.Transparent,
                shape
            )
            .clickable { onSelect() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            if (section == Section.FAVORITES && selected) Icons.StarFilled else section.icon,
            contentDescription = section.label,
            tint = if (selected) Aura.Magenta else Aura.TextMuted,
            modifier = Modifier.size(22.dp)
        )
        Text(
            section.label,
            color = if (selected) Aura.TextPrimary else Aura.TextMuted,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
