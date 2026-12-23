package tv.auratv.player

import android.content.pm.PackageManager
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import tv.auratv.player.ui.App
import tv.auratv.player.ui.LocalCompactLayout
import tv.auratv.player.ui.LocalIsTv
import tv.auratv.player.ui.Store
import tv.auratv.player.ui.TvTheme

/**
 * Activity-level remote key hook so CH+ / CH- / D-pad zap ALWAYS works while
 * fullscreen video is open, regardless of which Compose node holds focus.
 */
object PlayerKeyBridge {
    @Volatile var handler: ((KeyEvent) -> Boolean)? = null
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Persistent disk & tuned memory cache so channel logos load instantly
        // on every launch after the first visit (even ignoring short CDN TTLs).
        Coil.setImageLoader(
            ImageLoader.Builder(applicationContext)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .respectCacheHeaders(false)
                .memoryCache {
                    MemoryCache.Builder(applicationContext)
                        .maxSizePercent(0.20)
                        .build()
                }
                .diskCache {
                    DiskCache.Builder()
                        .directory(cacheDir.resolve("logo_cache"))
                        .maxSizeBytes(40L * 1024L * 1024L) // 40 MB persistent logo cache
                        .build()
                }
                .crossfade(false)
                .build()
        )

        enableEdgeToEdge()
        setContent {
            TvTheme {
                val store = remember { Store(applicationContext) }
                LaunchedEffect(Unit) { store.bootstrap() }

                val configuration = LocalConfiguration.current
                val base = LocalDensity.current
                val isTv = remember {
                    packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
                }

                val uiScale = remember(
                    configuration.screenWidthDp, configuration.screenHeightDp, isTv
                ) {
                    if (!isTv) return@remember 1f
                    val longSide = maxOf(configuration.screenWidthDp, configuration.screenHeightDp)
                        .coerceAtLeast(1)
                    if (longSide > 1280) (longSide / 1280f).coerceIn(1f, 2f) else 1f
                }
                val effectiveWidthDp = configuration.screenWidthDp / uiScale
                val compact = !isTv && effectiveWidthDp < 600f

                CompositionLocalProvider(
                    LocalDensity provides Density(base.density * uiScale, base.fontScale.coerceAtMost(1.2f)),
                    LocalCompactLayout provides compact,
                    LocalIsTv provides isTv
                ) {
                    App(store)
                }
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val h = PlayerKeyBridge.handler
        if (h != null && h(event)) return true
        return super.dispatchKeyEvent(event)
    }
}
