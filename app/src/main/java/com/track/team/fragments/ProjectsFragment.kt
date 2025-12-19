package com.lymors.samplestarterproject.ui.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.lymors.lycommons.data.viewmodels.FirestoreViewModel
import com.lymors.samplestarterproject.R
import com.lymors.samplestarterproject.databinding.FragmentProjectsBinding
import com.lymors.lycommons.extensions.ScreenExtensions.viewBinding
import com.lymors.samplestarterproject.data.models.Project
import com.lymors.samplestarterproject.databinding.ItemProjectBinding
import com.lymors.samplestarterproject.objects.MyPaths
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProjectsFragment : Fragment() {

    private val firestoreViewModel: FirestoreViewModel by viewModels()
    private val binding by viewBinding(FragmentProjectsBinding::inflate)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()

        lifecycleScope.launch {
            firestoreViewModel.collectAnyModels(MyPaths.projectsPath, Project::class.java).collect { result ->
                if (result is com.lymors.lycommons.utils.MyResult.Success) {
                    binding.projectsRecyclerView.setData(result.data, ItemProjectBinding::inflate) { b, item, _ ->
                        b.projectName.text = item.name
                        b.projectDescription.text = item.description
                        b.projectTasksCount.text = "Tasks: ${item.taskIds.size}"
                        b.root.setOnClickListener {
                            // TODO: Navigate to project details
                        }
                    }
                }
            }
        }

        binding.addProjectFab.setOnClickListener {
            // Navigate to create project screen
            parentFragmentManager.beginTransaction()
                .replace(R.id.frame_layout, CreateProjectFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun setupRecyclerView() {
        binding.projectsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
    }
}
