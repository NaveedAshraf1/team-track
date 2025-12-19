package com.track.team.fragments

import android.R
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Timestamp
import com.lymors.lycommons.data.viewmodels.FirestoreViewModel
import com.lymors.lycommons.extensions.ContextExtensions
import com.lymors.team.databinding.FragmentCreateTaskBinding
import com.lymors.lycommons.extensions.ScreenExtensions.viewBinding
import com.lymors.lycommons.utils.MyResult
import com.track.team.models.Project
import com.lymors.team.data.models.Task
import com.track.team.models.User
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.util.*

@AndroidEntryPoint
class CreateTaskFragment : Fragment() {

    private val firestoreViewModel: FirestoreViewModel by viewModels()
    private val binding by viewBinding(FragmentCreateTaskBinding::inflate)
    private var projects = listOf<Project>()
    private var users = listOf<User>()
    private var selectedDueDate: Date? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadData()
        setupDatePicker()
        setupPrioritySelection()

        binding.saveTaskButton.setOnClickListener {
            createTask()
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            firestoreViewModel.collectAnyModels("projects", Project::class.java).collect { result ->
                if (result is MyResult.Success) {
                    projects = result.data
                    updateProjectSpinner()
                }
            }
        }

        lifecycleScope.launch {
            firestoreViewModel.collectAnyModels("users", User::class.java).collect { result ->
                if (result is MyResult.Success) {
                    users = result.data
                    updateAssigneeSpinner()
                }
            }
        }
    }

    private fun updateProjectSpinner() {
        val projectNames = projects.map { it.name }
        val adapter = ArrayAdapter(requireContext(), R.layout.simple_spinner_item, projectNames)
        adapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item)
        binding.projectSpinner.adapter = adapter
    }

    private fun updateAssigneeSpinner() {
        val userNames = users.map { it.name }
        val adapter = ArrayAdapter(requireContext(), R.layout.simple_spinner_item, userNames)
        adapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item)
        binding.assigneeSpinner.adapter = adapter
    }

    private fun setupDatePicker() {
        binding.selectDueDateButton.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    selectedDueDate = calendar.time
                    binding.selectDueDateButton.text = "${dayOfMonth}/${month + 1}/$year"
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePicker.show()
        }
    }

    private fun setupPrioritySelection() {
        // Priority is selected via radio group, no additional setup needed
    }

    private fun createTask() {
        val title = binding.taskTitleEdit.text.toString().trim()
        val description = binding.taskDescriptionEdit.text.toString().trim()
        val projectIndex = binding.projectSpinner.selectedItemPosition
        val assigneeIndex = binding.assigneeSpinner.selectedItemPosition

        if (title.isEmpty()) {
            ContextExtensions.showToast(requireContext(), "Task title is required")
            return
        }

        if (projectIndex == -1 || assigneeIndex == -1) {
            ContextExtensions.showToast(requireContext(), "Select project and assignee")
            return
        }

        val priority = when (binding.priorityRadioGroup.checkedRadioButtonId) {
            R.id.lowPriority -> "low"
            R.id.highPriority -> "high"
            else -> "medium"
        }

        val task = Task(
            title = title,
            description = description,
            projectId = projects[projectIndex].id,
            assigneeId = users[assigneeIndex].id,
            priority = priority,
            dueDate = selectedDueDate?.let { Timestamp(it) }
        )

        lifecycleScope.launch {
            val result = firestoreViewModel.uploadAnyModel("tasks", task)
            if (result is MyResult.Success) {
                ContextExtensions.showToast(requireContext(), "Task created successfully")
                parentFragmentManager.popBackStack()
            } else {
                ContextExtensions.showToast(requireContext(), "Failed to create task")
            }
        }
    }
}
