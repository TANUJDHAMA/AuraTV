package tv.auratv.player.core

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory

/**
 * Builds a tuned ExoPlayer: lean TV buffers, cross-protocol redirects and
 * the FFmpeg extension as fallback audio renderer (loaded only if the
 * native library binds; the app runs fine without it).
 */
object PlayerFactory {

    @UnstableApi
    fun create(context: Context, isLive: Boolean): ExoPlayer {
        val renderersFactory = DefaultRenderersFactory(context).apply {
            setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON)
            setEnableDecoderFallback(true)
        }

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ if (isLive) 10_000 else 15_000,
                /* maxBufferMs = */ if (isLive) 45_000 else 50_000,
                /* bufferForPlaybackMs = */ if (isLive) 1_500 else 2_500,
                /* bufferForPlaybackAfterRebufferMs = */ if (isLive) 2_000 else 5_000
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val http = DefaultHttpDataSource.Factory()
            .setUserAgent(Http.USER_AGENT)
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(20_000)

        val mediaSourceFactory = DefaultMediaSourceFactory(
            DefaultDataSource.Factory(context, http)
        )

        val player = ExoPlayer.Builder(context, renderersFactory)
            .setMediaSourceFactory(mediaSourceFactory)
            .setLoadControl(loadControl)
            .setSeekBackIncrementMs(10_000)
            .setSeekForwardIncrementMs(10_000)
            .build()

        player.setAudioAttributes(
            AudioAttributes.Builder()
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                .setUsage(C.USAGE_MEDIA)
                .build(),
            /* handleAudioFocus = */ true
        )
        player.setWakeMode(C.WAKE_MODE_NETWORK)
        return player
    }
}
