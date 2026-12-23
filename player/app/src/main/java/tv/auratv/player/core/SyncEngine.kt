package tv.auratv.player.core

/**
 * Downloads an M3U playlist, parses it and stores the channels.
 * Must be called off the main thread.
 */
object SyncEngine {

    /** Built-in free playlist: iptv-org India (public, no account needed). */
    const val BUILTIN_URL = "https://iptv-org.github.io/iptv/countries/in.m3u"

    suspend fun sync(db: Db, url: String, onProgress: suspend (String) -> Unit): Int {
        onProgress("Downloading playlist…")
        val text = Http.getText(url)
        onProgress("Parsing channels…")
        val entries = M3uParser.parse(text).filter { it.url.isNotBlank() }
        if (entries.isEmpty()) throw IllegalStateException("Playlist contained no channels")
        val channels = entries.mapIndexed { i, e ->
            Channel(i.toLong(), e.name, e.logo, e.group, e.url)
        }
        onProgress("Saving ${channels.size} channels…")
        db.replaceChannels(channels)
        return channels.size
    }
}
