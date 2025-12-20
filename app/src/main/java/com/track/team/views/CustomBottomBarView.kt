package com.track.team.views

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.track.team.R
import com.track.team.databinding.ViewCustomBottomBarBinding

class CustomBottomBarView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    private val binding = ViewCustomBottomBarBinding.inflate(LayoutInflater.from(context), this, true)
    private var navController: NavController? = null
    private var selectedTab = Tab.PROJECTS

    enum class Tab {
        PROJECTS, TASKS, TEAM
    }

    init {
        setupClickListeners()
        updateTabSelection(selectedTab)
    }

    fun setupWithNavController(navController: NavController) {
        this.navController = navController
    }

    fun setSelectedTab(tab: Tab) {
        selectedTab = tab
        updateTabSelection(tab)
    }

    private fun setupClickListeners() {
        binding.projectsTab.setOnClickListener {
            navigateToTab(Tab.PROJECTS)
        }

        binding.tasksTab.setOnClickListener {
            navigateToTab(Tab.TASKS)
        }

        binding.teamTab.setOnClickListener {
            navigateToTab(Tab.TEAM)
        }
    }

    private fun navigateToTab(tab: Tab) {
        if (selectedTab == tab) return

        val navController = navController ?: return

        when (tab) {
            Tab.PROJECTS -> {
                navController.navigate(R.id.projectsFragment)
            }
            Tab.TASKS -> {
                navController.navigate(R.id.tasksFragment)
            }
            Tab.TEAM -> {
                navController.navigate(R.id.teamFragment)
            }
        }

        setSelectedTab(tab)
    }

    private fun updateTabSelection(selectedTab: Tab) {
        // Reset all tabs to unselected state
        resetAllTabs()

        // Set selected tab to active state
        when (selectedTab) {
            Tab.PROJECTS -> {
                binding.projectsIcon.setColorFilter(ContextCompat.getColor(context, R.color.primary))
                binding.projectsText.setTextColor(ContextCompat.getColor(context, R.color.primary))
            }
            Tab.TASKS -> {
                binding.tasksIcon.setColorFilter(ContextCompat.getColor(context, R.color.primary))
                binding.tasksText.setTextColor(ContextCompat.getColor(context, R.color.primary))
            }
            Tab.TEAM -> {
                binding.teamIcon.setColorFilter(ContextCompat.getColor(context, R.color.primary))
                binding.teamText.setTextColor(ContextCompat.getColor(context, R.color.primary))
            }
        }
    }

    private fun resetAllTabs() {
        val inactiveColor = ContextCompat.getColor(context, R.color.text_secondary)

        binding.projectsIcon.setColorFilter(inactiveColor)
        binding.projectsText.setTextColor(inactiveColor)

        binding.tasksIcon.setColorFilter(inactiveColor)
        binding.tasksText.setTextColor(inactiveColor)

        binding.teamIcon.setColorFilter(inactiveColor)
        binding.teamText.setTextColor(inactiveColor)
    }

    fun getSelectedTab(): Tab = selectedTab
}
