package tv.auratv.player.core

/** One live TV channel. */
data class Channel(
    val dbId: Long,
    val name: String,
    val logo: String?,
    val category: String,        // curated display category
    val url: String
)

/** A favorited channel, kept playable even across playlist refreshes. */
data class Favorite(
    val url: String,
    val name: String,
    val logo: String?,
    val category: String
) {
    fun toChannel(index: Int): Channel =
        Channel(dbId = index.toLong(), name = name, logo = logo, category = CategoryCurator.curate(category), url = url)
}

/** Progress/status of a playlist load. */
data class SyncState(
    val running: Boolean = false,
    val message: String = "",
    val error: Boolean = false
)

/** A request to start playback; the channel hopper lets the remote swap channels. */
data class PlaybackRequest(
    val url: String,
    val title: String,
    val logo: String?,
    val channels: List<Channel>,
    val channelIndex: Int
)

/**
 * Collapses messy M3U group-title strings (e.g. "News;General", "Movies/Drama",
 * "Undefined", dozens of tiny duplicates) into a clean, curated set of categories.
 */
object CategoryCurator {

    val ORDER = listOf(
        "News",
        "Entertainment",
        "Movies",
        "Sports",
        "Music",
        "Kids",
        "Infotainment",
        "Devotional",
        "Business",
        "General",
        "Other"
    )

    fun curate(raw: String, channelName: String = ""): String {
        val parts = raw.lowercase()
            .split(';', ',', '/', '|')
            .map { it.trim() }
            .filter { it.isNotEmpty() && it != "undefined" && it != "uncategorized" }
        val hay = (parts.joinToString(" ") + " " + channelName.lowercase())

        fun has(vararg keys: String) = keys.any { hay.contains(it) }

        // Check primary M3U group tags first (more accurate than guessing from name)
        val groupOnly = parts.joinToString(" ")
        fun gHas(vararg keys: String) = keys.any { groupOnly.contains(it) }

        return when {
            gHas("news", "samachar") -> "News"
            gHas("sport", "cricket", "football") -> "Sports"
            gHas("movie", "cinema", "film") -> "Movies"
            gHas("music", "song", "mtv", "vh1") -> "Music"
            gHas("kid", "cartoon", "anime", "animation", "family") -> "Kids"
            gHas("religio", "devotion", "spirit", "bhakti", "aastha", "sanskar") -> "Devotional"
            gHas("business", "finance", "econom", "market") -> "Business"
            gHas("docu", "educat", "science", "nature", "travel", "cook", "food", "lifestyle", "culture", "history", "outdoor", "auto", "tech", "weather", "shop", "health") -> "Infotainment"
            gHas("entertain", "comedy", "drama", "series", "classic", "show", "tv") -> "Entertainment"
            gHas("general", "regional", "national", "public") -> "General"
            // Fallback heuristics from channel name when group-title is empty/undefined
            has("news", "samachar", "aaj tak", "abp", "ndtv", "india tv", "republic", "times now", "zee news", "cnn", "bbc") -> "News"
            has("sport", "espn", "sony ten", "star sports", "dd sports", "cricket") -> "Sports"
            has("movie", "cinema", "flix", "pictures", "b4u movies", "zee cinema", "sony max", "star gold") -> "Movies"
            has("music", "9xm", "9x jalwa", "mtv", "b4u music", "zoom", "mastiii", "zing", "beats") -> "Music"
            has("kid", "cartoon", "pogo", "nick", "disney", "hungama", "sonic", "discovery kids") -> "Kids"
            has("bhakti", "aastha", "sanskar", "satsang", "ishwar", "sadhna", "dharma", "divya", "peace", "gospel", "qtv", "madani") -> "Devotional"
            has("cnbc", "bloomberg", "et now", "zee business", "business") -> "Business"
            has("discovery", "nat geo", "animal planet", "history", "science", "dd kisan", "gyan", "swayam", "epic") -> "Infotainment"
            has("star plus", "colors", "sony", "zee tv", "sab", "dangal", "shemaroo", "star bharat", "etv", "sun tv", "asianet", "dd national") -> "Entertainment"
            groupOnly.isNotBlank() -> "Other"
            else -> "General"
        }
    }

    /** Returns ordered `(categoryName, count)` pairs for non-empty curated categories. */
    fun summarize(channels: List<Channel>): List<Pair<String, Int>> {
        val counts = HashMap<String, Int>()
        for (ch in channels) {
            counts[ch.category] = (counts[ch.category] ?: 0) + 1
        }
        return ORDER.mapNotNull { cat -> counts[cat]?.let { cat to it } }
    }
}
