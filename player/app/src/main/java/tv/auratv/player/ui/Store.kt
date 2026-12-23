package tv.auratv.player.ui

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import tv.auratv.player.core.CategoryCurator
import tv.auratv.player.core.Channel
import tv.auratv.player.core.Db
import tv.auratv.player.core.Favorite
import tv.auratv.player.core.PlaybackRequest
import tv.auratv.player.core.SyncEngine
import tv.auratv.player.core.SyncState
import java.io.File

/**
 * The single app state holder. Compose screens read the StateFlows and call
 * the action methods; the Store owns the DB, curated categories, and syncing.
 */
class Store(private val appContext: Context) {

    val db = Db(appContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val channels = MutableStateFlow<List<Channel>>(emptyList())
    val categories = MutableStateFlow<List<Pair<String, Int>>>(emptyList())
    val favorites = MutableStateFlow<List<Favorite>>(emptyList())
    val playlistUrl = MutableStateFlow(SyncEngine.BUILTIN_URL)
    val lastSync = MutableStateFlow(0L)
    val syncState = MutableStateFlow<SyncState?>(null)
    val playRequest = MutableStateFlow<PlaybackRequest?>(null)

    /** Player aspect mode (0 = Fit, 1 = Fill, 2 = Stretch), persisted. */
    val aspectMode = MutableStateFlow(0)

    private fun curateAll(raw: List<Channel>): List<Channel> =
        raw.map { ch -> ch.copy(category = CategoryCurator.curate(ch.category, ch.name)) }

    // ---------- lifecycle ----------

    fun bootstrap() {
        scope.launch {
            val (url, syncedAt, aspect, loaded, favs) = withContext(Dispatchers.IO) {
                val u = db.metaGet("url")?.takeIf { it.isNotBlank() } ?: SyncEngine.BUILTIN_URL
                val l = db.metaGet("lastSync")?.toLongOrNull() ?: 0L
                val a = db.metaGet("aspectMode")?.toIntOrNull()?.coerceIn(0, 2) ?: 0
                val chs = curateAll(db.channels())
                val fvs = db.favorites()
                Tuple5(u, l, a, chs, fvs)
            }
            playlistUrl.value = url
            lastSync.value = syncedAt
            aspectMode.value = aspect
            channels.value = loaded
            categories.value = CategoryCurator.summarize(loaded)
            favorites.value = favs
            if (loaded.isEmpty()) sync()
        }
    }

    private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)

    // ---------- playlist ----------

    fun sync(url: String = playlistUrl.value) {
        val target = url.trim()
        if (!target.startsWith("http")) {
            syncState.value = SyncState(false, "URL must start with http(s)://", error = true)
            return
        }
        scope.launch {
            syncState.value = SyncState(true, "Loading…")
            try {
                SyncEngine.sync(db, target) { msg ->
                    syncState.value = SyncState(true, msg)
                }
                val now = System.currentTimeMillis()
                val loaded = withContext(Dispatchers.IO) {
                    db.metaSet("url", target)
                    db.metaSet("lastSync", now.toString())
                    curateAll(db.channels())
                }
                playlistUrl.value = target
                lastSync.value = now
                channels.value = loaded
                categories.value = CategoryCurator.summarize(loaded)
                syncState.value = null
            } catch (e: Exception) {
                syncState.value = SyncState(false, e.message ?: "Failed to load playlist", error = true)
            }
        }
    }

    // ---------- favorites ----------

    fun isFavorite(url: String): Boolean = favorites.value.any { it.url == url }

    /** Toggles and returns the new state (true = now a favorite). */
    fun toggleFavorite(ch: Channel): Boolean {
        val added = !isFavorite(ch.url)
        // Optimistic UI update so star icon flips instantaneously
        val current = favorites.value
        favorites.value = if (added) {
            (current.filterNot { it.url == ch.url } + Favorite(ch.url, ch.name, ch.logo, ch.category))
                .sortedBy { it.name.lowercase() }
        } else {
            current.filterNot { it.url == ch.url }
        }
        scope.launch(Dispatchers.IO) {
            if (added) db.addFavorite(Favorite(ch.url, ch.name, ch.logo, ch.category))
            else db.removeFavorite(ch.url)
        }
        return added
    }

    fun clearFavorites() {
        favorites.value = emptyList()
        scope.launch(Dispatchers.IO) { db.clearFavorites() }
    }

    /** External app-scoped config path (no storage permissions needed). */
    fun favoritesConfigFile(): File {
        val dir = appContext.getExternalFilesDir(null) ?: appContext.filesDir
        return File(dir, "favorites.json")
    }

    private fun parseFavoritesJson(raw: String): List<Favorite> {
        val arr = JSONArray(raw)
        val out = ArrayList<Favorite>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val url = o.optString("url").trim()
            val name = o.optString("name").trim()
            if (url.isEmpty() || name.isEmpty()) continue
            val logo = o.optString("logo").takeIf { it.isNotBlank() && it != "null" }
            val cat = o.optString("category").ifBlank { "General" }
            out.add(Favorite(url, name, logo, CategoryCurator.curate(cat, name)))
        }
        return out
    }

    /** Loads the bundled curated Top 100 channels into Favorites (replaces empty or merges). */
    fun loadTop100Favorites(onDone: (Int) -> Unit) {
        scope.launch {
            val list = withContext(Dispatchers.IO) {
                val json = appContext.assets.open("top100_favorites.json").bufferedReader().use { it.readText() }
                val parsed = parseFavoritesJson(json)
                parsed.forEach { db.addFavorite(it) }
                db.favorites()
            }
            favorites.value = list
            onDone(list.size)
        }
    }

    /** Imports favorites from `<externalFilesDir>/favorites.json`. */
    fun importFavoritesJson(onResult: (String) -> Unit) {
        scope.launch {
            val msg = withContext(Dispatchers.IO) {
                val file = favoritesConfigFile()
                if (!file.exists()) return@withContext "No favorites.json found in app folder"
                try {
                    val parsed = parseFavoritesJson(file.readText())
                    if (parsed.isEmpty()) return@withContext "favorites.json is empty"
                    parsed.forEach { db.addFavorite(it) }
                    "Imported ${parsed.size} favorites"
                } catch (e: Exception) {
                    "Import failed: ${e.message ?: "invalid JSON"}"
                }
            }
            favorites.value = withContext(Dispatchers.IO) { db.favorites() }
            onResult(msg)
        }
    }

    /** Exports current favorites to `<externalFilesDir>/favorites.json`. */
    fun exportFavoritesJson(onResult: (String) -> Unit) {
        scope.launch {
            val msg = withContext(Dispatchers.IO) {
                try {
                    val current = db.favorites()
                    val arr = JSONArray()
                    current.forEach { f ->
                        arr.put(JSONObject().apply {
                            put("name", f.name)
                            put("url", f.url)
                            put("logo", f.logo ?: JSONObject.NULL)
                            put("category", f.category)
                        })
                    }
                    val file = favoritesConfigFile()
                    file.parentFile?.mkdirs()
                    file.writeText(arr.toString(2))
                    "Exported ${current.size} favorites to favorites.json"
                } catch (e: Exception) {
                    "Export failed: ${e.message}"
                }
            }
            onResult(msg)
        }
    }

    // ---------- playback ----------

    fun playChannel(list: List<Channel>, index: Int) {
        val ch = list.getOrNull(index) ?: return
        playRequest.value = PlaybackRequest(ch.url, ch.name, ch.logo, list, index)
    }

    fun playFavorite(index: Int) {
        val list = favorites.value.mapIndexed { i, f -> f.toChannel(i) }
        playChannel(list, index)
    }

    fun closePlayer() { playRequest.value = null }

    // ---------- player prefs ----------

    fun setAspectMode(mode: Int) {
        aspectMode.value = mode
        scope.launch(Dispatchers.IO) { db.metaSet("aspectMode", mode.toString()) }
    }
}
