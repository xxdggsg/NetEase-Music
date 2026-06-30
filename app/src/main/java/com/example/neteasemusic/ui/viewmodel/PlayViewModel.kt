package com.example.neteasemusic.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class PlayViewModel : ViewModel() {

    private val _songTitle = MutableLiveData("未知歌曲")
    val songTitle: LiveData<String> = _songTitle

    private val _songArtist = MutableLiveData("未知歌手")
    val songArtist: LiveData<String> = _songArtist

    fun setSongInfo(title: String, artist: String) {
        _songTitle.value = title
        _songArtist.value = artist
    }
}