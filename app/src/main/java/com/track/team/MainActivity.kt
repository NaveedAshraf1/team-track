package com.track.team

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.track.team.auth.LoginActivity
import com.track.team.databinding.ActivityMainBinding
import com.track.team.fragments.ProjectsFragment
import com.track.team.fragments.TasksFragment
import com.track.team.fragments.TeamFragment
import com.lymors.lycommons.extensions.ScreenExtensions.setupBottomNav
import com.google.firebase.auth.FirebaseAuth
import com.lymors.lycommons.utils.MyExtensions.viewBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    val binding by viewBinding(ActivityMainBinding::inflate)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setupBottomNavigation()

        // Handle tab selection from intent
        val selectTab = intent.getIntExtra("SELECT_TAB", -1)
        if (selectTab >= 0) {
            binding.bottomNavigation.selectTabAt(selectTab)
        }
    }

    private fun setupBottomNavigation() {
        val fragmentsList = listOf(
            ProjectsFragment(),
            TasksFragment(),
            TeamFragment()
        )

        setupBottomNav(
            binding.bottomNavigation,
            binding.frameLayout,
            fragmentsList
        )
    }
}