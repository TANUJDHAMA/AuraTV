package tv.auratv.player.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester

/** Favorited channels - long-press OK on any channel to add/remove. */
@Composable
fun FavoritesScreen(store: Store) {
    val favorites by store.favorites.collectAsState()
    val sync by store.syncState.collectAsState()
    val isTv = LocalIsTv.current

    // materialize favorites as channels so the player can hop between them
    val channels = favorites.mapIndexed { i, f -> f.toChannel(i) }
    val firstFocus = remember { FocusRequester() }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Favorites", channels.size, sync)
        if (channels.isEmpty()) {
            EmptyState(
                Icons.Star,
                if (isTv) "No favorites yet.\nLong-press OK on a channel to add it here."
                else "No favorites yet.\nLong-press any channel to add it here."
            )
        } else {
            ChannelGrid(
                channels = channels,
                isFavorite = { url -> favorites.any { it.url == url } },
                onPlay = { store.playFavorite(it) },
                onToggleFavorite = { ch -> store.toggleFavorite(ch) },
                showNumbers = false,
                firstItemFocus = firstFocus
            )
        }
    }
    // D-pad: focus the first favorite as soon as the list is up on TV
    InitialFocus(firstFocus, condition = isTv && channels.isNotEmpty())
}
