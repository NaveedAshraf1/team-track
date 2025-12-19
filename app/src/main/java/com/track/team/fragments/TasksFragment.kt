package com.lymors.samplestarterproject.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.lymors.lycommons.data.viewmodels.FirestoreViewModel
import com.lymors.samplestarterproject.R
import com.lymors.samplestarterproject.databinding.FragmentTasksBinding
import com.lymors.lycommons.extensions.ScreenExtensions.viewBinding
import com.lymors.samplestarterproject.data.models.Column
import com.lymors.samplestarterproject.data.models.Project
import com.lymors.samplestarterproject.data.models.Task
import com.lymors.samplestarterproject.ui.adapters.ColumnAdapter
import com.lymors.samplestarterproject.utils.MyPaths
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TasksFragment : Fragment() {

    @Inject
    lateinit var firestoreViewModel: FirestoreViewModel

    private val binding by viewBinding(FragmentTasksBinding::inflate)
    private lateinit var columnAdapter: ColumnAdapter
    private var allTasks = listOf<Task>()
    private var projects = listOf<Project>()
    private var selectedProjectId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSpinner()

        lifecycleScope.launch {
            combine(
                firestoreViewModel.collectAnyModels("projects", Project::class.java),
                firestoreViewModel.collectAnyModels("tasks", Task::class.java)
            ) { projectsResult, tasksResult ->
                if (projectsResult is com.lymors.lycommons.utils.MyResult.Success &&
                    tasksResult is com.lymors.lycommons.utils.MyResult.Success) {
                    projects = projectsResult.data
                    allTasks = tasksResult.data
                    updateSpinner()
                    updateKanbanBoard()
                }
            }.collect {}
        }

        binding.addTaskFab.setOnClickListener {
            // Navigate to create task screen
            parentFragmentManager.beginTransaction()
                .replace(R.id.frame_layout, CreateTaskFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun setupRecyclerView() {
        columnAdapter = ColumnAdapter(firestoreViewModel)
        binding.kanbanRecyclerView.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.kanbanRecyclerView.adapter = columnAdapter
    }

    private fun setupSpinner() {
        binding.projectFilterSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedProjectId = if (position == 0) null else projects[position - 1].id
                updateKanbanBoard()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun updateSpinner() {
        val projectNames = listOf("All") + projects.map { it.name }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, projectNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.projectFilterSpinner.adapter = adapter
    }

    private fun updateKanbanBoard() {
        val filteredTasks = if (selectedProjectId == null) {
            allTasks
        } else {
            allTasks.filter { it.projectId == selectedProjectId }
        }

        val columns = listOf(
            Column("To Do", filteredTasks.filter { it.status == "todo" }),
            Column("In Progress", filteredTasks.filter { it.status == "in_progress" }),
            Column("Done", filteredTasks.filter { it.status == "done" })
        )

        columnAdapter.updateColumns(columns)
    }
}
