package tv.auratv.player.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import tv.auratv.player.core.AppUpdater
import tv.auratv.player.core.SyncEngine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** One screen of settings: playlist, data and the AuraTV about card. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(store: Store) {
    val url by store.playlistUrl.collectAsState()
    val sync by store.syncState.collectAsState()
    val channels by store.channels.collectAsState()
    val favorites by store.favorites.collectAsState()
    val lastSync by store.lastSync.collectAsState()
    val compact = LocalCompactLayout.current
    val isTv = LocalIsTv.current
    val hPad = if (compact) 16.dp else 24.dp

    var text by remember(url) { mutableStateOf(url) }
    val loadButtonFocus = remember { FocusRequester() }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Settings", 0, sync)

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = hPad),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(Modifier.fillMaxWidth().widthIn(max = 680.dp)) {
                    Text("Playlist", color = Aura.Magenta, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(8.dp))
                    TvTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = "M3U playlist URL",
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TvButton(
                            "Load playlist",
                            filled = true,
                            enabled = text.isNotBlank() && sync?.running != true,
                            modifier = Modifier.focusRequester(loadButtonFocus)
                        ) { store.sync(text) }
                        TvButton("Built-in (iptv-org India)") {
                            text = SyncEngine.BUILTIN_URL
                            store.sync(SyncEngine.BUILTIN_URL)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    when {
                        sync?.running == true -> SyncPill(sync!!.message)
                        sync?.error == true -> Text(
                            sync!!.message,
                            color = Aura.Danger,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 3
                        )
                        else -> {
                            val whenText = if (lastSync > 0) {
                                " · updated " + SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()).format(Date(lastSync))
                            } else ""
                            Text(
                                "Loaded ${channels.size} channels$whenText",
                                color = Aura.TextSecondary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            item {
                val ctx = LocalContext.current
                Column(Modifier.fillMaxWidth().widthIn(max = 680.dp)) {
                    Text("Favorites Config", color = Aura.Magenta, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TvButton("Load Top 100", filled = true) {
                            store.loadTop100Favorites { count ->
                                Toast.makeText(ctx, "Loaded $count curated favorites", Toast.LENGTH_SHORT).show()
                            }
                        }
                        TvButton("Import JSON") {
                            store.importFavoritesJson { msg ->
                                Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                        TvButton("Export JSON") {
                            store.exportFavoritesJson { msg ->
                                Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                        TvButton("Clear (${favorites.size})") {
                            store.clearFavorites()
                            Toast.makeText(ctx, "Cleared favorites", Toast.LENGTH_SHORT).show()
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Config file: Android/data/tv.auratv.player/files/favorites.json",
                        color = Aura.TextMuted,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            // ---- About card, AuraTV project branding ----
            item { AboutCard() }
        }
    }
    // D-pad: start on the primary action on TV
    InitialFocus(loadButtonFocus, condition = isTv)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AboutCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    fun openUrl(url: String) {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
            .background(Aura.Surface.copy(alpha = 0.9f), RoundedCornerShape(16.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .size(60.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(Aura.Magenta.copy(alpha = 0.18f), Color.Transparent)
                            ),
                            RoundedCornerShape(999.dp)
                        )
                )
                Icon(
                    Icons.LogoMark, contentDescription = "AuraTV",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(50.dp)
                )
            }
            Column {
                Text(
                    "AuraTV Player",
                    style = MaterialTheme.typography.titleLarge,
                    color = Aura.TextPrimary
                )
                Text(
                    "1.0.2 · part of the AuraTV project",
                    style = MaterialTheme.typography.labelMedium,
                    color = Aura.TextSecondary
                )
            }
        }
        Text(
            "A fast, light IPTV player for Android TV & mobile - live channels, categories " +
                "and favorites, powered by the signature AuraTV experience.\n" +
                "Plays any M3U playlist; the built-in free playlist is iptv-org India. " +
                "Playback: Media3 ExoPlayer with the FFmpeg audio extension.",
            color = Aura.TextSecondary,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            "Built with ❤️ by TANUJ DHAMA",
            color = Aura.TextPrimary,
            style = MaterialTheme.typography.labelLarge
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { openUrl("https://github.com/TANUJDHAMA/AuraTV") }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Github, contentDescription = "GitHub", tint = Aura.TextSecondary, modifier = Modifier.size(16.dp))
                Text("GitHub", color = Aura.TextSecondary, style = MaterialTheme.typography.labelMedium)
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { openUrl("https://t.me/hr_dhama") }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Telegram, contentDescription = "Telegram", tint = Aura.TextSecondary, modifier = Modifier.size(16.dp))
                Text("Contact: TG", color = Aura.TextSecondary, style = MaterialTheme.typography.labelMedium)
            }
            TvButton(
                text = if (checking) "Checking…" else "Check for updates",
                enabled = !checking,
            ) {
                scope.launch {
                    checking = true
                    val upd = AppUpdater.checkForUpdate(context)
                    checking = false
                    val msg = if (upd != null) {
                        "Update v${upd.versionName} available — restart app to install"
                    } else {
                        "Up to date (v${AppUpdater.currentVersionName(context)})"
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
