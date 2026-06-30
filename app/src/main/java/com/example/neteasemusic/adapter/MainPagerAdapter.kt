package com.example.neteasemusic.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.neteasemusic.fragment.AccountFragment
import com.example.neteasemusic.fragment.DiscoverFragment
import com.example.neteasemusic.fragment.MineFragment

class MainPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> DiscoverFragment()
            1 -> MineFragment()
            2 -> AccountFragment()
            else -> DiscoverFragment()
        }
    }
}