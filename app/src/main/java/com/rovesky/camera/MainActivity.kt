package com.rovesky.camera

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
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
        if (savedInstanceState == null) Updater.check(this)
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

    // Botão Menu (ou Settings) do controle abre a configuração.
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_MENU || keyCode == KeyEvent.KEYCODE_SETTINGS) {
            startActivity(Intent(this, SettingsActivity::class.java))
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun currentUrl(): String? {
        val p = getSharedPreferences(Config.PREFS, MODE_PRIVATE)
        val ip = p.getString("ip", "").orEmpty()
        if (ip.isEmpty()) return null
        return Config.buildUrl(
            ip = ip,
            port = p.getString("port", "554").orEmpty(),
            user = p.getString("user", "").orEmpty(),
            password = p.getString("password", "").orEmpty(),
            channel = p.getString("channel", "1").orEmpty(),
            subtype = p.getString("subtype", "1").orEmpty()
        )
    }

    private fun startPlayer() {
        if (player != null) return

        val url = currentUrl()
        if (url == null) {
            statusText.setText(R.string.status_not_configured)
            statusText.visibility = TextView.VISIBLE
            startActivity(Intent(this, SettingsActivity::class.java))
            return
        }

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
        exo.setMediaItem(MediaItem.fromUri(url))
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
