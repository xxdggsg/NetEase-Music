package com.example.neteasemusic.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.neteasemusic.service.MusicService

class MusicNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // 通过 Intent 传递的 action 来区分操作
        // 简单,直接复用启动服务的方式获取 MusicService 实例

        val action = intent.action

    }
}