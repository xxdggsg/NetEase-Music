package com.example.neteasemusic

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.neteasemusic.adapter.MainPagerAdapter
import com.example.neteasemusic.databinding.ActivityMainBinding
import com.example.neteasemusic.service.MusicService

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var musicService: MusicService? = null
    private var isBound = false

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as MusicService.MusicBinder
            musicService = binder.getService()
            isBound = true

            // 绑定时显示 MiniPlayer（不依赖 MusicState.currentSong）
            binding.miniPlayer.root.visibility = View.VISIBLE

            // 观察播放状态，更新按钮图标
            musicService?.isPlaying?.observe(this@MainActivity) { playing ->
                val icon = if (playing) android.R.drawable.ic_media_pause
                else android.R.drawable.ic_media_play
                binding.miniPlayer.btnMiniPlayPause.setImageResource(icon)
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            musicService = null
            isBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.viewpager.adapter = MainPagerAdapter(this)

        binding.btnDiscover.setOnClickListener { binding.viewpager.currentItem = 0 }
        binding.btnMine.setOnClickListener { binding.viewpager.currentItem = 1 }
        binding.btnAccount.setOnClickListener { binding.viewpager.currentItem = 2 }

        // 初始隐藏 MiniPlayer
        binding.miniPlayer.root.visibility = View.GONE

        // 绑定 MusicService
        Intent(this, MusicService::class.java).also { intent ->
            bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        }

        // MiniPlayer 播放/暂停按钮
        binding.miniPlayer.btnMiniPlayPause.setOnClickListener {
            musicService?.let {
                if (it.isPlaying.value == true) it.pause() else it.play()
            }
        }

        // 点击 MiniPlayer 跳转播放页
        binding.miniPlayer.root.setOnClickListener {
            startActivity(Intent(this, PlayActivity::class.java))
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isBound) {
            unbindService(serviceConnection)
            isBound = false
        }
    }
}