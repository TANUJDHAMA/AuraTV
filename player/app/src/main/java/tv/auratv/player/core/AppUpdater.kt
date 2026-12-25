package tv.auratv.player.core

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class PlayerUpdateInfo(
    val versionName: String,
    val versionCode: Long,
    val apkUrl: String,
    val changelog: String,
)

object AppUpdater {
    private const val VERSIONS_URL =
        "https://raw.githubusercontent.com/TANUJDHAMA/AuraTV/main/versions.json"

    fun currentVersionCode(context: Context): Long {
        val pi = context.packageManager.getPackageInfo(context.packageName, 0)
        return if (Build.VERSION.SDK_INT >= 28) pi.longVersionCode else @Suppress("DEPRECATION") pi.versionCode.toLong()
    }

    fun currentVersionName(context: Context): String =
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"

    suspend fun checkForUpdate(context: Context): PlayerUpdateInfo? = withContext(Dispatchers.IO) {
        val conn = (URL(VERSIONS_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000
            readTimeout = 10_000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
        }
        try {
            if (conn.responseCode !in 200..299) return@withContext null
            val root = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val p = root.optJSONObject("player") ?: return@withContext null
            val code = p.optLong("versionCode", 0L)
            val url = p.optString("apkUrl")
            if (url.isBlank() || code <= currentVersionCode(context)) return@withContext null
            PlayerUpdateInfo(
                versionName = p.optString("versionName", ""),
                versionCode = code,
                apkUrl = url,
                changelog = p.optString("changelog", ""),
            )
        } catch (_: Throwable) {
            null
        } finally {
            conn.disconnect()
        }
    }

    suspend fun downloadAndInstall(
        context: Context,
        info: PlayerUpdateInfo,
        onProgress: (Float, String) -> Unit,
    ) {
        val file = withContext(Dispatchers.IO) {
            val dir = File(context.cacheDir, "updates").apply { mkdirs() }
            val target = File(dir, "AuraTV-Player-v${info.versionName}.apk")
            val tmp = File(dir, "AuraTV-Player-v${info.versionName}.apk.part")
            val conn = (URL(info.apkUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 60_000
                instanceFollowRedirects = true
            }
            try {
                if (conn.responseCode !in 200..299) throw IllegalStateException("HTTP ${conn.responseCode}")
                val total = conn.contentLengthLong
                var done = 0L
                conn.inputStream.use { inp ->
                    tmp.outputStream().use { out ->
                        val buf = ByteArray(32 * 1024)
                        while (true) {
                            val n = inp.read(buf)
                            if (n <= 0) break
                            out.write(buf, 0, n)
                            done += n
                            val pct = if (total > 0) (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
                            onProgress(pct, "Downloading ${(pct * 100).toInt()}%…")
                        }
                    }
                }
                if (target.exists()) target.delete()
                tmp.renameTo(target)
                target
            } catch (t: Throwable) {
                runCatching { tmp.delete() }
                throw t
            } finally {
                conn.disconnect()
            }
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
