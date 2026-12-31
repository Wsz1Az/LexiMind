package com.portfolio.leximind

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.portfolio.leximind.databinding.ActivityMainBinding
import com.portfolio.leximind.ui.ImportFragment
import com.portfolio.leximind.ui.MainFragment
import com.portfolio.leximind.ui.WordListFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = MainPagerAdapter(this)
        binding.viewPager.adapter = adapter
        
        // Optional: Offscreen limit to keep fragments alive
        binding.viewPager.offscreenPageLimit = 2
    }

    private inner class MainPagerAdapter(activity: AppCompatActivity) : FragmentStateAdapter(activity) {
        override fun getItemCount(): Int = 3

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> MainFragment()
                1 -> ImportFragment()
                else -> WordListFragment()
            }
        }
    }
}
