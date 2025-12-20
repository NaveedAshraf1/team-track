package com.track.team.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.lymors.lycommons.data.viewmodels.FirestoreViewModel
import com.lymors.lycommons.extensions.ScreenExtensions.showToast
import com.lymors.lycommons.extensions.ScreenExtensions.viewBinding
import com.lymors.lycommons.utils.MyResult
import com.lymors.lycommons.utils.Utils.setData
import com.track.team.R
import com.track.team.activities.ProjectDetailsActivity
import com.track.team.databinding.FragmentProjectsBinding
import com.track.team.databinding.ItemProjectBinding
import com.track.team.models.ProjectModel
import com.track.team.objects.MyPaths
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ProjectsFragment : Fragment() {

    @Inject
    lateinit var firestoreViewModel: FirestoreViewModel
    private val binding by viewBinding(FragmentProjectsBinding::inflate)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)

        setupRecyclerView()

        lifecycleScope.launch {
            firestoreViewModel.collectAnyModels(MyPaths.projectsPath, ProjectModel::class.java).collect { result ->
                result.whenSuccess { projects ->
                    binding.projectsRecyclerView.setData(projects, ItemProjectBinding::inflate) { b, item, _ ->
                        b.projectName.text = item.name
                        b.projectDescription.text = item.description
                        val memberNames = item.teamMembers.map { it.name }.filter { it.isNotBlank() }
                        val teamLabel = when {
                            memberNames.isEmpty() -> "No team"
                            memberNames.size == 1 -> "Member: ${memberNames.first()}"
                            memberNames.size == 2 -> "Team: ${memberNames.joinToString(", ")}"
                            else -> "Team: ${memberNames.take(2).joinToString(", ")} (+${memberNames.size - 2})"
                        }
                        b.teamMembersText.text = teamLabel
                        b.projectTasksCount.text = "Milestones: ${item.milestones.size}"

                        val safeProgress = item.progress.toInt().coerceIn(0, 100)
                        b.projectProgressIndicator.progress = safeProgress
                        b.projectProgressText.text = "$safeProgress%"
                        b.root.setOnClickListener {
                            val intent = android.content.Intent(requireContext(), ProjectDetailsActivity::class.java)
                            intent.putExtra(ProjectDetailsActivity.EXTRA_PROJECT_KEY, item.key)
                            startActivity(intent)
                        }
                    }
                }
                result.whenError {
                    showToast(it.message.toString())
                    Log.i("ProjectsFragment", "loadProjects: ${it.message.toString()}")
                }

            }
        }

        binding.addProjectFab.setOnClickListener {
            // Navigate to create project activity
            val intent = android.content.Intent(requireContext(), com.track.team.activities.CreateProjectActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        binding.projectsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
    }
}
