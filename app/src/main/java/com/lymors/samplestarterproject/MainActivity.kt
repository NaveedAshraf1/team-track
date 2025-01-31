package com.lymors.samplestarterproject

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.lymors.lycommons.data.viewmodels.MainViewModel
import com.lymors.lycommons.extensions.MyExtensions.viewBinding
import com.lymors.lycommons.extensions.ScreenExtensions.setupBottomNav
import com.lymors.samplestarterproject.databinding.ActivityMainBinding
import com.lymors.samplestarterproject.fragments.DashboardFragment
import com.lymors.samplestarterproject.fragments.FirstFragment
import com.lymors.samplestarterproject.fragments.SecondFragment
import com.lymors.samplestarterproject.fragments.ThirdFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    val binding by viewBinding(ActivityMainBinding::inflate)

    @Inject
    lateinit var mainViewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
        mainViewModel.collectSingleModel("he",UserModel::class.java)
        }

    setupBottomNav(binding.bottomBar,binding.frameLayout, listOf(FirstFragment(),SecondFragment(),ThirdFragment(),DashboardFragment()))
    }

}