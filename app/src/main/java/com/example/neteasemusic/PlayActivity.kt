package com.example.neteasemusic

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.widget.SeekBar
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.neteasemusic.databinding.ActivityPlayBinding
import com.example.neteasemusic.model.Song
import com.example.neteasemusic.service.MusicService
import com.example.neteasemusic.ui.viewmodel.PlayViewModel
import java.util.Locale

class PlayActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlayBinding
    private val playViewModel: PlayViewModel by viewModels()

    private var musicService: MusicService? = null
    private var isBound = false

    // 建立和服务连接的桥梁
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as MusicService.MusicBinder
            musicService = binder.getService()
            isBound = true

            // 观察服务中的播放状态和数据
            musicService?.let { svc ->
                svc.isPlaying.observe(this@PlayActivity) { playing ->
                    binding.btnPlayPause.text = if (playing) "暂停" else "播放"
                }
                svc.currentPosition.observe(this@PlayActivity) { position ->
                    binding.seekbar.progress = position
                    binding.tvCurrentTime.text = formatTime(position)
                }
                svc.duration.observe(this@PlayActivity) { duration ->
                    binding.seekbar.max = duration
                    binding.tvTotalTime.text = formatTime(duration)
                }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            musicService = null
            isBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 设置歌曲信息
        val title = intent.getStringExtra("title") ?: "未知歌曲"
        val artist = intent.getStringExtra("artist") ?: "未知歌手"
        // 更新全局歌曲状态
        MusicState.currentSong = Song(0, title, artist, "", "", "", "")

        // 观察 ViewModel 中的歌曲信息
        playViewModel.songTitle.observe(this) { binding.tvSongTitle.text = it }
        playViewModel.songArtist.observe(this) { binding.tvSongArtist.text = it }

        // 绑定 MusicService
        Intent(this, MusicService::class.java).also { intent ->
            startService(intent)   // 启动服务，防止解绑后被销毁
            bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        }

        // 播放/暂停按钮
        binding.btnPlayPause.setOnClickListener {
            musicService?.let {
                if (it.isPlaying.value == true) {
                    it.pause()
                } else {
                    it.play()
                }
            }
        }

        // 进度条拖动监听
        binding.seekbar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    musicService?.seekTo(progress)
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isBound) {
            unbindService(serviceConnection)
            isBound = false
        }
    }

    private fun formatTime(millis: Int): String {
        val totalSeconds = millis / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }
}