package com.track.team.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.lymors.lycommons.data.viewmodels.FirestoreViewModel
import com.lymors.lycommons.utils.Utils.setData
import com.track.team.R
import com.track.team.databinding.ItemProjectBinding
import com.track.team.models.ProjectModel
import com.track.team.objects.MyPaths
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ProjectSelectionBottomSheet : BottomSheetDialogFragment() {

    @Inject
    lateinit var firestoreViewModel: FirestoreViewModel

    private var onProjectSelected: ((ProjectModel) -> Unit)? = null

    companion object {
        fun newInstance(onProjectSelected: (ProjectModel) -> Unit): ProjectSelectionBottomSheet {
            val fragment = ProjectSelectionBottomSheet()
            fragment.onProjectSelected = onProjectSelected
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_project_selection, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.rvProjects)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        loadProjects(recyclerView)
    }

    private fun loadProjects(recyclerView: RecyclerView) {
        lifecycleScope.launch {
            firestoreViewModel.collectAnyModels(MyPaths.projectsPath, ProjectModel::class.java)
                .collect { result ->
                    result.whenSuccess { list ->
                        recyclerView.setData(list, ItemProjectBinding::inflate) { b, item, _ ->
                            b.projectName.text = item.name
                            b.projectDescription.text = item.description
                            val memberNames = item.teamMembers.map { it.name }.filter { it.isNotBlank() }
                            val teamLabel = when {
                                memberNames.isEmpty() -> "Team: 0"
                                memberNames.size <= 2 -> "Team: ${memberNames.joinToString(", ")}"
                                else -> "Team: ${memberNames.take(2).joinToString(", ")} (+${memberNames.size - 2})"
                            }
                            b.teamMembersText.text = teamLabel
                            b.projectTasksCount.text = "Milestones: ${item.milestones.size}"

                            b.root.setOnClickListener {
                                onProjectSelected?.invoke(item)
                                dismiss()
                            }
                        }
                    }
                    result.whenError {
                        dismiss()
                    }
                }
        }
    }
}
