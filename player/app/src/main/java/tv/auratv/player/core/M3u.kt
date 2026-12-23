package tv.auratv.player.core

data class M3uEntry(
    val name: String,
    val url: String,
    val logo: String?,
    val group: String
)

/**
 * Streaming-friendly M3U parser: one line at a time, no regex on the whole
 * document. Handles tvg-name / tvg-logo / group-title and #EXTGRP.
 */
object M3uParser {

    private val LOGO_RE = Regex("""tvg-logo\s*=\s*"([^"]*)"""")
    private val GROUP_RE = Regex("""group-title\s*=\s*"([^"]*)"""")
    private val TVG_NAME_RE = Regex("""tvg-name\s*=\s*"([^"]*)"""")

    fun parse(text: String): List<M3uEntry> {
        var pendingName: String? = null
        var pendingLogo: String? = null
        var pendingGroup: String? = null
        var currentGroup = ""
        val entries = ArrayList<M3uEntry>(1024)
        text.lineSequence().forEach { raw ->
            val line = raw.trim()
            if (line.isEmpty()) return@forEach
            if (line.startsWith("#EXTINF")) {
                val comma = line.lastIndexOf(',')
                val name = (if (comma >= 0) line.substring(comma + 1) else "").trim()
                val attrs = if (comma >= 0) line.substring(0, comma) else line
                fun attr(re: Regex): String? = re.find(attrs)?.groupValues?.get(1)?.trim()?.takeIf { it.isNotEmpty() }
                pendingName = name.takeIf { it.isNotBlank() } ?: attr(TVG_NAME_RE) ?: "Channel"
                pendingLogo = attr(LOGO_RE)
                pendingGroup = attr(GROUP_RE)
            } else if (line.startsWith("#EXTGRP")) {
                val g = line.substringAfter(':', "").trim()
                if (g.isNotEmpty()) currentGroup = g
            } else if (!line.startsWith("#")) {
                val n = pendingName
                if (n != null) {
                    entries.add(M3uEntry(n, line, pendingLogo, pendingGroup ?: currentGroup))
                    pendingName = null
                }
            }
        }
        return entries
    }
}
