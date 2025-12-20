package com.track.team.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.lymors.lycommons.data.viewmodels.FirestoreViewModel
import com.lymors.lycommons.extensions.ScreenExtensions.viewBinding
import com.track.team.R
import com.track.team.databinding.FragmentProjectDetailsBinding
import com.track.team.databinding.ItemMilestoneBinding
import com.track.team.models.MilestoneModel
import com.track.team.models.ProjectModel
import com.track.team.models.MilestoneStatus
import com.track.team.objects.MyPaths
import com.lymors.lycommons.extensions.ScreenExtensions.showToast
import com.lymors.lycommons.utils.MyResult
import com.lymors.lycommons.utils.Utils.setData
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@AndroidEntryPoint
class ProjectDetailsFragment : Fragment() {
    @Inject
    lateinit var firestoreViewModel: FirestoreViewModel

    private val binding by viewBinding(FragmentProjectDetailsBinding::inflate)
    private var project: ProjectModel? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressed()
        }

        val projectKey = arguments?.getString("projectKey")
        if (projectKey != null) {
            loadProjectDetails(projectKey)
        } else {
            showToast("Project not found")
            requireActivity().onBackPressed()
        }
    }

    private fun loadProjectDetails(projectKey: String) {
        lifecycleScope.launch {
            firestoreViewModel.collectAnyModels(MyPaths.projectsPath, ProjectModel::class.java).collect { result ->
                result.whenSuccess { projects ->
                    project = projects.find { it.key == projectKey }
                    project?.let { displayProjectDetails(it) }
                }
                result.whenError {
                    showToast("Failed to load project details")
                }
            }
        }
    }

    private fun displayProjectDetails(project: ProjectModel) {
        binding.apply {
            projectName.text = project.name
            projectDescription.text = project.description
            projectStatus.text = project.status.name.replace("_", " ")
            projectPriority.text = project.priority.name

            // Display dates
            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            startDateText.text = if (project.startDate > 0) dateFormat.format(Date(project.startDate)) else "Not set"
            endDateText.text = if (project.endDate > 0) dateFormat.format(Date(project.endDate)) else "Not set"
            createdAtText.text = if (project.createdAt > 0) dateFormat.format(Date(project.createdAt)) else "Unknown"

            // Setup milestones recycler view
            setupMilestonesRecyclerView(project.milestones)
        }
    }

    private fun setupMilestonesRecyclerView(milestones: List<MilestoneModel>) {
        binding.milestonesRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        binding.milestonesRecyclerView.setData(milestones, ItemMilestoneBinding::inflate) { b, milestone, _ ->
            b.milestoneTitle.text = milestone.title
            b.milestoneDescription.text = milestone.description
            b.milestoneStatus.text = milestone.status.name.replace("_", " ")

            // Display due date
            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            b.milestoneDueDate.text = if (milestone.dueDate > 0) {
                "Due: ${dateFormat.format(Date(milestone.dueDate))}"
            } else {
                "No due date"
            }

            // Set status chip color based on status
            val statusColor = when (milestone.status) {
                MilestoneStatus.UPCOMING -> R.color.primary
                MilestoneStatus.IN_PROGRESS -> R.color.secondary
                MilestoneStatus.COMPLETED -> R.color.task_done
                MilestoneStatus.OVERDUE -> R.color.task_overdue
            }
            b.milestoneStatus.setChipBackgroundColorResource(statusColor)
            b.milestoneStatus.setTextColor(resources.getColor(android.R.color.white))
        }
    }
}
