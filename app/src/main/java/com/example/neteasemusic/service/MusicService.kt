package com.example.neteasemusic.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.os.Binder
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.lifecycle.MutableLiveData
import com.example.neteasemusic.PlayActivity
import com.example.neteasemusic.R

class MusicService : Service() {

    inner class MusicBinder : Binder() {
        fun getService(): MusicService = this@MusicService
    }

    private val binder = MusicBinder()
    private var mediaPlayer: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())

    val isPlaying: MutableLiveData<Boolean> = MutableLiveData(false)
    val currentPosition: MutableLiveData<Int> = MutableLiveData(0)
    val duration: MutableLiveData<Int> = MutableLiveData(0)

    companion object {
        const val ACTION_PLAY_PAUSE = "com.example.neteasemusic.PLAY_PAUSE"
        const val CHANNEL_ID = "music_playback"
        const val NOTIFICATION_ID = 1
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()

        mediaPlayer = MediaPlayer.create(applicationContext, R.raw.lies)?.apply {
            this@MusicService.duration.value = this.duration

            setOnCompletionListener {
                this@MusicService.isPlaying.value = false
                this@MusicService.currentPosition.value = 0
            }
        }

        handler.post(object : Runnable {
            override fun run() {
                mediaPlayer?.let { mp ->
                    if (mp.isPlaying) {
                        currentPosition.value = mp.currentPosition
                    }
                }
                handler.postDelayed(this, 500)
            }
        })
    }

    fun play() {
        mediaPlayer?.start()
        isPlaying.value = true
        updateNotification()
    }

    fun pause() {
        mediaPlayer?.pause()
        isPlaying.value = false
        updateNotification()
    }

    fun seekTo(position: Int) {
        mediaPlayer?.seekTo(position)
        currentPosition.value = position
    }

    override fun onDestroy() {
        stopForeground(true)
        handler.removeCallbacksAndMessages(null)
        mediaPlayer?.release()
        mediaPlayer = null
        super.onDestroy()
    }

    // ----- 通知栏相关方法 -----

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "音乐播放",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "音乐播放控制"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun updateNotification() {
        // 播放/暂停按钮的 Intent
        val playPauseIntent = Intent(this, MusicService::class.java).apply {
            action = ACTION_PLAY_PAUSE
        }
        val playPausePendingIntent = PendingIntent.getService(
            this, 0, playPauseIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 点击通知进入播放页的 Intent
        val contentIntent = Intent(this, PlayActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this, 0, contentIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 根据播放状态显示不同的按钮图标
        val playPauseIcon = if (isPlaying.value == true) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
        val playPauseText = if (isPlaying.value == true) "暂停" else "播放"

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("正在播放")
            .setContentText("音乐播放中...")
            .setContentIntent(contentPendingIntent)
            .addAction(playPauseIcon, playPauseText, playPausePendingIntent)  // 添加按钮
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        startForeground(NOTIFICATION_ID, notification)
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY_PAUSE -> {
                if (isPlaying.value == true) pause() else play()
            }
        }
        return START_STICKY
    }



}