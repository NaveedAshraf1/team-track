package com.track.team

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.lymors.team.databinding.ActivityMainBinding
import com.lymors.lycommons.extensions.ScreenExtensions.setupBottomNav
import com.lymors.lycommons.utils.MyExtensions.viewBinding
import com.lymors.team.fragments.*
import com.track.team.fragments.TeamFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    val binding by viewBinding(ActivityMainBinding::inflate)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupBottomNav(
            binding.bottomBar,
            binding.frameLayout,
            listOf(DashboardFragment(), ProjectsFragment(), TasksFragment(), TeamFragment(), ProfileFragment())
        )
    }
}