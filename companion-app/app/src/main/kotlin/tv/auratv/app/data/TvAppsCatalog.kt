package tv.auratv.app.data

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class RemoteTvApp(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val fileName: String,
    val sizeBytes: Long,
    val abi: String,
    val url: String,
) {
    val sizeLabel: String
        get() = "%.1f MB".format(sizeBytes / (1024.0 * 1024.0))
}

object TvAppsCatalog {
    const val CATALOG_URL =
        "https://raw.githubusercontent.com/TANUJDHAMA/AuraTV/main/apps/catalog.json"

    fun fetchCatalog(): List<RemoteTvApp> {
        val conn = (URL(CATALOG_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 12_000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) throw IllegalStateException("Catalog HTTP $code")
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val root = JSONObject(body)
            val arr = root.getJSONArray("apps")
            return buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        RemoteTvApp(
                            id = o.optString("id"),
                            name = o.optString("name"),
                            category = o.optString("category", "App"),
                            description = o.optString("description"),
                            fileName = o.optString("fileName"),
                            sizeBytes = o.optLong("sizeBytes", 0L),
                            abi = o.optString("abi", "universal"),
                            url = o.optString("url"),
                        ),
                    )
                }
            }
        } finally {
            conn.disconnect()
        }
    }

    /** Downloads an APK into app cache dir, reporting `(downloadedBytes, totalBytes)`. */
    fun downloadApk(
        context: Context,
        app: RemoteTvApp,
        onProgress: (Long, Long) -> Unit,
    ): File {
        val dir = File(context.cacheDir, "tv_apps").apply { mkdirs() }
        val target = File(dir, app.fileName)
        if (target.exists() && app.sizeBytes > 0 && target.length() == app.sizeBytes) {
            onProgress(app.sizeBytes, app.sizeBytes)
            return target
        }
        val tmp = File(dir, "${app.fileName}.part")
        val conn = (URL(app.url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            requestMethod = "GET"
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) throw IllegalStateException("Download HTTP $code")
            val total = conn.contentLengthLong.takeIf { it > 0 } ?: app.sizeBytes
            var done = 0L
            conn.inputStream.use { input ->
                tmp.outputStream().use { out ->
                    val buf = ByteArray(32 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        out.write(buf, 0, n)
                        done += n
                        onProgress(done, total)
                    }
                }
            }
            if (target.exists()) target.delete()
            tmp.renameTo(target)
            return target
        } catch (t: Throwable) {
            runCatching { tmp.delete() }
            throw t
        } finally {
            conn.disconnect()
        }
    }
}
