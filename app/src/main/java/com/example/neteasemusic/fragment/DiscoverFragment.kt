package com.example.neteasemusic.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.neteasemusic.PlayActivity
import com.example.neteasemusic.adapter.SongAdapter
import com.example.neteasemusic.data.db.AppDatabase
import com.example.neteasemusic.databinding.FragmentDiscoverBinding
import com.example.neteasemusic.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DiscoverFragment : Fragment() {

    private var _binding: FragmentDiscoverBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDiscoverBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerviewSongs.layoutManager = LinearLayoutManager(requireContext())

        val adapter = SongAdapter { song ->
            val intent = Intent(requireContext(), PlayActivity::class.java).apply {
                putExtra("title", song.title)
                putExtra("artist", song.artist)
            }
            startActivity(intent)
        }
        binding.recyclerviewSongs.adapter = adapter

        // 从数据库加载歌曲列表，如果为空则插入初始数据
        lifecycleScope.launch {
            val dao = AppDatabase.getInstance(requireContext()).songDao()
            val songs = withContext(Dispatchers.IO) { dao.getAllSongs() }
            if (songs.isEmpty()) {
                // 首次启动，插入初始歌曲数据
                val initialSongs = listOf(
                    Song(1, "晴天", "周杰伦", "叶惠美", "04:29", "", ""),
                    Song(2, "七里香", "周杰伦", "七里香", "04:58", "", ""),
                    Song(3, "夜曲", "周杰伦", "十一月的萧邦", "03:46", "", ""),
                    Song(4, "稻香", "周杰伦", "魔杰座", "03:43", "", ""),
                    Song(5, "告白气球", "周杰伦", "周杰伦的床边故事", "03:35", "", ""),
                    Song(6, "等你下课", "周杰伦", "等你下课", "04:30", "", ""),
                    Song(7, "说好不哭", "周杰伦", "说好不哭", "03:42", "", ""),
                    Song(8, "Mojito", "周杰伦", "Mojito", "03:05", "", ""),
                )
                withContext(Dispatchers.IO) { dao.insertAll(initialSongs) }
                adapter.submitList(initialSongs)
            } else {
                adapter.submitList(songs)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}