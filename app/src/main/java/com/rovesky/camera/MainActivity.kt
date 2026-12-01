package com.rovesky.camera

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.rtsp.RtspMediaSource
import androidx.media3.ui.PlayerView

class MainActivity : AppCompatActivity() {

    private lateinit var playerView: PlayerView
    private lateinit var statusText: TextView
    private var player: ExoPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private val reconnect = Runnable { startPlayer() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        playerView = findViewById(R.id.player_view)
        statusText = findViewById(R.id.status_text)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    override fun onStart() {
        super.onStart()
        startPlayer()
    }

    override fun onStop() {
        super.onStop()
        handler.removeCallbacks(reconnect)
        releasePlayer()
    }

    private fun startPlayer() {
        if (player != null) return
        statusText.setText(R.string.status_connecting)
        statusText.visibility = TextView.VISIBLE

        // RTSP sobre TCP evita a queda de imagem causada por perda de pacotes UDP no Wi-Fi.
        val rtspFactory = RtspMediaSource.Factory()
            .setForceUseRtpTcp(true)
            .setTimeoutMs(10_000)

        val exo = ExoPlayer.Builder(this)
            .setMediaSourceFactory(rtspFactory)
            .build()

        exo.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                when (state) {
                    Player.STATE_READY -> statusText.visibility = TextView.GONE
                    Player.STATE_BUFFERING -> {
                        statusText.setText(R.string.status_connecting)
                        statusText.visibility = TextView.VISIBLE
                    }
                    else -> Unit
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                releasePlayer()
                statusText.setText(R.string.status_reconnecting)
                statusText.visibility = TextView.VISIBLE
                handler.removeCallbacks(reconnect)
                handler.postDelayed(reconnect, Config.RECONNECT_DELAY_MS)
            }
        })

        playerView.player = exo
        exo.setMediaItem(MediaItem.fromUri(Config.RTSP_URL))
        exo.prepare()
        exo.playWhenReady = true
        player = exo
    }

    private fun releasePlayer() {
        player?.release()
        player = null
        playerView.player = null
    }
}
