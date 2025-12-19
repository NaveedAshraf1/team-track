package com.track.team.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.lymors.lycommons.data.viewmodels.FirestoreViewModel
import com.lymors.team.databinding.FragmentDashboardBinding
import com.lymors.lycommons.extensions.ScreenExtensions.viewBinding
import com.lymors.lycommons.utils.MyResult
import com.track.team.models.Project
import com.lymors.team.data.models.Task
import com.track.team.objects.MyPaths
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DashboardFragment : Fragment() {

    private val firestoreViewModel: FirestoreViewModel by viewModels()
    private val binding by viewBinding(FragmentDashboardBinding::inflate)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set welcome message with user name
        val currentUser = FirebaseAuth.getInstance().currentUser
        val userName = currentUser?.displayName ?: currentUser?.email ?: "User"
        binding.welcomeText.text = "Welcome to TeamTrack, $userName!"

        lifecycleScope.launch {
            combine(
                firestoreViewModel.collectAnyModels(MyPaths.projectsPath, Project::class.java),
                firestoreViewModel.collectAnyModels(MyPaths.tasksPath, Task::class.java)
            ) { projectsResult, tasksResult ->
                if (projectsResult is MyResult.Success &&
                    tasksResult is MyResult.Success) {
                    val totalProjects = projectsResult.data.size
                    val totalTasks = tasksResult.data.size
                    val completedTasks = tasksResult.data.count { it.status == "done" }

                    // Update UI
                    binding.projectsCount.text = totalProjects.toString()
                    binding.tasksCount.text = totalTasks.toString()
                    binding.completedTasksCount.text = completedTasks.toString()
                }
            }.collect {}
        }
    }

}