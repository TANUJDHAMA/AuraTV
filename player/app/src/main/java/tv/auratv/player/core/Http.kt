package tv.auratv.player.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Minimal HTTP facade on OkHttp, used for playlist downloads. */
object Http {
    const val USER_AGENT = "AuraTV-Player/1.0.2 (Android TV; github.com/TANUJDHAMA/AuraTV)"

    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    suspend fun getBytes(url: String, userAgent: String = USER_AGENT): ByteArray =
        withContext(Dispatchers.IO) {
            val req = Request.Builder().url(url)
                .header("User-Agent", userAgent)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) throw IOException("HTTP ${resp.code} for ${resp.request.url.let { it.host }}")
                resp.body?.bytes() ?: throw IOException("Empty body")
            }
        }

    suspend fun getText(url: String, userAgent: String = USER_AGENT): String =
        String(getBytes(url, userAgent), Charsets.UTF_8)
}
