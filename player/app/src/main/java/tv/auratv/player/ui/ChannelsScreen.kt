package tv.auratv.player.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import tv.auratv.player.core.Channel
import tv.auratv.player.core.SyncState

/**
 * Shared screen header: title, channel-count chip, optional search button,
 * load status / refresh and the pixel-aligned clock top-right.
 */
@Composable
fun ScreenHeader(
    title: String,
    count: Int,
    sync: SyncState?,
    onRefresh: (() -> Unit)? = null,
    onSearchToggle: (() -> Unit)? = null
) {
    val compact = LocalCompactLayout.current
    val hPad = if (compact) 16.dp else 24.dp
    Row(
        Modifier.fillMaxWidth().padding(horizontal = hPad, vertical = if (compact) 12.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.headlineMedium,
            color = Aura.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (count > 0) {
            Spacer(Modifier.width(if (compact) 8.dp else 12.dp))
            Box(
                Modifier
                    .background(Aura.SurfaceRaised, RoundedCornerShape(999.dp))
                    .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    if (compact) "$count" else "$count channels",
                    color = Aura.TextSecondary,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            }
        }
        Spacer(Modifier.weight(1f))
        if (sync?.running == true) {
            SyncPill(if (compact) "Syncing…" else sync.message)
        } else if (onRefresh != null && sync?.error == true) {
            if (!compact) {
                Text("Last load failed", color = Aura.Danger, style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.width(8.dp))
            }
            TvIconButton(Icons.Refresh, "Reload playlist", onClick = onRefresh)
        } else {
            if (onSearchToggle != null) {
                TvIconButton(Icons.Search, "Search channels", onClick = onSearchToggle)
            }
            if (onRefresh != null) {
                TvIconButton(Icons.Refresh, "Reload playlist", onClick = onRefresh)
            }
        }
        if (!compact) {
            Spacer(Modifier.width(8.dp))
            ClockText(style = MaterialTheme.typography.titleLarge)
        }
    }
}

/**
 * Grid of channel tiles used by Channels / Categories / Favorites.
 * Includes generous top & side padding so focused scale/glow rings never clip.
 */
@Composable
fun ChannelGrid(
    channels: List<Channel>,
    isFavorite: (String) -> Boolean,
    onPlay: (index: Int) -> Unit,
    onToggleFavorite: (Channel) -> Boolean,
    modifier: Modifier = Modifier,
    showNumbers: Boolean = true,
    firstItemFocus: FocusRequester? = null
) {
    val compact = LocalCompactLayout.current
    val hPad = if (compact) 16.dp else 24.dp
    LazyVerticalGrid(
        columns = GridCells.Adaptive(if (compact) 148.dp else 196.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = hPad, end = hPad, top = 8.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 18.dp)
    ) {
        itemsIndexed(channels, key = { i, ch -> "$i|${ch.url}" }) { index, ch ->
            ChannelCard(
                number = if (showNumbers) index + 1 else 0,
                name = ch.name,
                logo = ch.logo,
                category = ch.category,
                isFavorite = isFavorite(ch.url),
                focusRequester = if (index == 0) firstItemFocus else null,
                onPlay = { onPlay(index) },
                onToggleFavorite = { onToggleFavorite(ch) }
            )
        }
    }
}

/** "All channels" - the main screen, with instant Apple-glass search. */
@Composable
fun ChannelsScreen(store: Store) {
    val channels by store.channels.collectAsState()
    val favorites by store.favorites.collectAsState()
    val sync by store.syncState.collectAsState()
    val isTv = LocalIsTv.current
    val compact = LocalCompactLayout.current
    val loading = sync?.running == true
    val failed = sync?.error == true

    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val searchFocus = remember { FocusRequester() }
    val firstFocus = remember { FocusRequester() }

    val filtered = remember(channels, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) channels
        else channels.filter {
            it.name.lowercase().contains(q) || it.category.lowercase().contains(q)
        }
    }

    LaunchedEffect(searchOpen) {
        if (searchOpen) runCatching { searchFocus.requestFocus() }
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Channels",
            count = filtered.size,
            sync = sync,
            onRefresh = { store.sync() },
            onSearchToggle = {
                searchOpen = !searchOpen
                if (!searchOpen) query = ""
            }
        )

        AnimatedVisibility(
            visible = searchOpen,
            enter = expandVertically(tween(200)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(160)) + fadeOut(tween(140))
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (compact) 16.dp else 24.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text("Search channel or category…", color = Aura.TextMuted, style = MaterialTheme.typography.bodyMedium)
                    },
                    leadingIcon = {
                        Icon(Icons.Search, contentDescription = null, tint = Aura.Magenta, modifier = Modifier.size(20.dp))
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.bodyLarge,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Aura.TextPrimary,
                        unfocusedTextColor = Aura.TextPrimary,
                        focusedBorderColor = Aura.Magenta,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                        focusedContainerColor = Aura.SurfaceRaised.copy(alpha = 0.92f),
                        unfocusedContainerColor = Aura.Surface.copy(alpha = 0.90f),
                        cursorColor = Aura.Magenta
                    ),
                    modifier = Modifier.weight(1f).focusRequester(searchFocus)
                )
                TvIconButton(Icons.Close, "Close search") {
                    query = ""
                    searchOpen = false
                }
            }
        }

        when {
            filtered.isNotEmpty() -> ChannelGrid(
                channels = filtered,
                isFavorite = { url -> favorites.any { it.url == url } },
                onPlay = { store.playChannel(filtered, it) },
                onToggleFavorite = { store.toggleFavorite(it) },
                firstItemFocus = if (query.isEmpty()) firstFocus else null
            )
            query.isNotBlank() -> EmptyState(Icons.Search, "No channels match \"$query\"")
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                BrandedLoading(sync?.message ?: "Loading…")
            }
            failed -> LoadFailed(sync!!.message) { store.sync() }
            else -> EmptyState(Icons.LiveTv, "No channels.\nCheck the playlist URL in Settings.")
        }
    }
    InitialFocus(firstFocus, condition = isTv && channels.isNotEmpty() && !searchOpen)
}

/** Error state shown when the playlist can't be loaded and there is nothing cached. */
@Composable
fun LoadFailed(message: String, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize().padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth()
        ) {
            Icon(Icons.LiveTv, contentDescription = null, tint = Aura.Danger, modifier = Modifier.size(48.dp))
            Text("Could not load playlist", color = Aura.Danger, style = MaterialTheme.typography.titleLarge)
            Text(
                message,
                color = Aura.TextSecondary,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            TvButton("Retry", filled = true, onClick = onRetry)
        }
    }
}
