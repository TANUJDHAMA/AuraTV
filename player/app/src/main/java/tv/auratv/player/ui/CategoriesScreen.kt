package tv.auratv.player.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Category display name: blank group-title becomes "Other". */
private fun categoryName(raw: String): String = raw.ifBlank { "Other" }

/**
 * Two-pane category browser on TV / tablets (list left, grid right); on phones the
 * categories become a horizontally scrollable pill strip above the grid.
 */
@Composable
fun CategoriesScreen(store: Store) {
    val categories by store.categories.collectAsState()
    val channels by store.channels.collectAsState()
    val favorites by store.favorites.collectAsState()
    val sync by store.syncState.collectAsState()
    val compact = LocalCompactLayout.current
    val isTv = LocalIsTv.current

    var selected by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(categories) {
        if (categories.isNotEmpty() && categories.none { it.first == selected }) {
            selected = categories.first().first
        }
    }

    val filtered = remember(channels, selected) {
        if (selected == null) emptyList() else channels.filter { it.category == selected }
    }

    val firstCatFocus = remember { FocusRequester() }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Categories", channels.size, sync)
        when {
            categories.isNotEmpty() && !compact -> Row(Modifier.fillMaxSize()) {
                // left pane: sleek category list with generous inset so focus border never clips
                LazyColumn(
                    modifier = Modifier
                        .width(if (isTv) 264.dp else 216.dp)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(start = 24.dp, end = 12.dp, top = 10.dp, bottom = 28.dp)
                ) {
                    itemsIndexed(categories, key = { _, c -> c.first }) { index, (name, count) ->
                        CategoryRow(
                            name = categoryName(name),
                            count = count,
                            selected = name == selected,
                            onClick = { selected = name },
                            modifier = if (index == 0) Modifier.focusRequester(firstCatFocus) else Modifier
                        )
                    }
                }
                // right pane: crossfades smoothly when switching categories
                AnimatedContent(
                    targetState = selected,
                    transitionSpec = {
                        (fadeIn(tween(200)) + slideInVertically(tween(200)) { it / 28 }) togetherWith
                            fadeOut(tween(120))
                    },
                    label = "catGrid",
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) { cat ->
                    val list = remember(channels, cat) {
                        if (cat == null) emptyList() else channels.filter { it.category == cat }
                    }
                    if (list.isEmpty()) {
                        EmptyState(Icons.Guide, "This category is empty.")
                    } else {
                        ChannelGrid(
                            channels = list,
                            isFavorite = { url -> favorites.any { it.url == url } },
                            onPlay = { store.playChannel(list, it) },
                            onToggleFavorite = { store.toggleFavorite(it) }
                        )
                    }
                }
            }
            categories.isNotEmpty() && compact -> Column(Modifier.fillMaxSize()) {
                // phone: compact horizontal chips + grid underneath
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(categories, key = { _, c -> c.first }) { index, (name, count) ->
                        CategoryChip(
                            name = categoryName(name),
                            count = count,
                            selected = name == selected,
                            onClick = { selected = name },
                            modifier = if (index == 0) Modifier.focusRequester(firstCatFocus) else Modifier
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    if (filtered.isEmpty()) {
                        EmptyState(Icons.Guide, "This category is empty.")
                    } else {
                        ChannelGrid(
                            channels = filtered,
                            isFavorite = { url -> favorites.any { it.url == url } },
                            onPlay = { store.playChannel(filtered, it) },
                            onToggleFavorite = { store.toggleFavorite(it) }
                        )
                    }
                }
            }
            sync?.running == true -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                BrandedLoading(sync?.message ?: "Loading…")
            }
            else -> EmptyState(Icons.Guide, "No channels.\nCheck the playlist URL in Settings.")
        }
    }
    // D-pad: start on the first category on TV
    InitialFocus(firstCatFocus, condition = isTv && categories.isNotEmpty())
}

@Composable
private fun CategoryRow(
    name: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    val barAlpha by animateFloatAsState(if (selected) 1f else 0f, tween(220), label = "catBar")
    val rowBg by animateColorAsState(
        when {
            focused -> Aura.SurfaceRaised.copy(alpha = 0.96f)
            selected -> Aura.Surface.copy(alpha = 0.92f)
            else -> Color.Transparent
        },
        tween(150),
        label = "catBg"
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .onFocusChanged { focused = it.hasFocus }
            .tvFocusable(corner = 10.dp, scale = 1.03f)
            .clip(RoundedCornerShape(10.dp))
            .background(rowBg, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(width = 3.dp, height = 22.dp)
                .alpha(barAlpha)
                .background(Aura.Gradient, RoundedCornerShape(2.dp))
        )
        Spacer(Modifier.width(10.dp))
        Text(
            name,
            color = if (focused || selected) Aura.TextPrimary else Aura.TextSecondary,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            "$count",
            color = if (selected || focused) Aura.Magenta else Aura.TextMuted,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
private fun CategoryChip(
    name: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) Aura.Magenta.copy(alpha = 0.22f) else Aura.Surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            name,
            color = if (selected) Aura.TextPrimary else Aura.TextSecondary,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1
        )
        Text(
            "$count",
            color = if (selected) Aura.Magenta else Aura.TextMuted,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
