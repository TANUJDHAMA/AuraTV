package tv.auratv.app.data

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class RemoteVersionInfo(
    val versionName: String,
    val versionCode: Long,
    val apkUrl: String,
    val changelog: String,
)

data class VersionsManifest(
    val launcher: RemoteVersionInfo?,
    val companion: RemoteVersionInfo?,
    val player: RemoteVersionInfo?,
)

object AppUpdater {
    const val VERSIONS_URL =
        "https://raw.githubusercontent.com/TANUJDHAMA/AuraTV/main/versions.json"

    fun currentVersionCode(context: Context): Long {
        val pi = context.packageManager.getPackageInfo(context.packageName, 0)
        return if (Build.VERSION.SDK_INT >= 28) pi.longVersionCode else @Suppress("DEPRECATION") pi.versionCode.toLong()
    }

    fun currentVersionName(context: Context): String =
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"

    fun fetchManifest(): VersionsManifest {
        val conn = (URL(VERSIONS_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000
            readTimeout = 10_000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) throw IllegalStateException("HTTP $code")
            val root = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            fun parse(key: String): RemoteVersionInfo? {
                val o = root.optJSONObject(key) ?: return null
                val url = o.optString("apkUrl")
                if (url.isBlank()) return null
                return RemoteVersionInfo(
                    versionName = o.optString("versionName", ""),
                    versionCode = o.optLong("versionCode", 0L),
                    apkUrl = url,
                    changelog = o.optString("changelog", ""),
                )
            }
            return VersionsManifest(
                launcher = parse("launcher"),
                companion = parse("companion"),
                player = parse("player"),
            )
        } finally {
            conn.disconnect()
        }
    }

    fun downloadUpdateApk(
        context: Context,
        info: RemoteVersionInfo,
        fileName: String,
        onProgress: (Long, Long) -> Unit,
    ): File {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val target = File(dir, fileName)
        val tmp = File(dir, "$fileName.part")
        val conn = (URL(info.apkUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            requestMethod = "GET"
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) throw IllegalStateException("Download HTTP $code")
            val total = conn.contentLengthLong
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

    fun promptInstallApk(context: Context, apkFile: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
