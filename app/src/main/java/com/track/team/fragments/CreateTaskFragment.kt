package com.track.team.fragments

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.lymors.lycommons.data.viewmodels.FirestoreViewModel
import com.lymors.lycommons.extensions.ScreenExtensions.showToast
import com.lymors.lycommons.extensions.ScreenExtensions.viewBinding
import com.lymors.lycommons.utils.MyResult
import com.track.team.R
import com.track.team.databinding.FragmentCreateTaskBinding
import com.track.team.models.ProjectModel
import com.track.team.objects.MyPaths
import com.track.team.models.TaskModel
import com.track.team.models.TaskPriority
import com.track.team.models.UserModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import android.util.Log
import javax.inject.Inject

@AndroidEntryPoint
class CreateTaskFragment : Fragment() {

    @Inject
    lateinit var firestoreViewModel: FirestoreViewModel
    private val binding by viewBinding(FragmentCreateTaskBinding::inflate)
    private var projects = listOf<ProjectModel>()
    private var users = listOf<UserModel>()
    private var selectedDueDate: Date? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup toolbar
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        loadData()
        setupDatePicker()
        setupPriorityToggleGroup()
        setupClickListeners()
    }

    private fun loadData() {
        lifecycleScope.launch {
            firestoreViewModel.collectAnyModels(MyPaths.projectsPath, ProjectModel::class.java).collect { result ->
                result.whenSuccess { projectList ->
                    projects = projectList
                    updateProjectSpinner()
                }
                result.whenError {
                    showToast(it.message.toString())
                    Log.i("CreateTaskFragment", "loadProjects: ${it.message.toString()}")
                }
            }
        }

        lifecycleScope.launch {
            firestoreViewModel.collectAnyModels(MyPaths.usersPath, UserModel::class.java).collect { result ->
                result.whenSuccess { userList ->
                    users = userList
                    updateAssigneeSpinner()
                }
                result.whenError {
                    showToast(it.message.toString())
                    Log.i("CreateTaskFragment", "loadUsers: ${it.message.toString()}")
                }
            }
        }
    }

    private fun updateProjectSpinner() {
        val projectNames = projects.map { it.name }
        val projectAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, projectNames)
        binding.projectSpinner.setAdapter(projectAdapter)
        binding.projectSpinner.setOnItemClickListener { _, _, position, _ ->
            // Project selected
        }
    }
 
    private fun updateAssigneeSpinner() {
        val userNames = users.map { it.name }
        val userAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, userNames)
        binding.assigneeSpinner.setAdapter(userAdapter)
        binding.assigneeSpinner.setOnItemClickListener { _, _, position, _ ->
            // User selected
        }
    }

    private fun setupDatePicker() {
        binding.selectDueDateButton.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePickerDialog = DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    selectedDueDate = calendar.time
                    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                    binding.selectDueDateButton.text = dateFormat.format(selectedDueDate)
                    binding.selectedDateText.text = "Selected: ${dateFormat.format(selectedDueDate)}"
                    binding.selectedDateText.visibility = View.VISIBLE
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            // Set minimum date to today
            datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
            datePickerDialog.show()
        }
    }

    private fun setupPriorityToggleGroup() {
        binding.priorityToggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                // Update button styles based on selection
                updatePriorityButtonStyles(checkedId)
            }
        }
        // Set default selection to Medium
        binding.mediumPriority.isChecked = true
    }

    private fun updatePriorityButtonStyles(selectedId: Int) {
        val buttons = listOf(binding.lowPriority, binding.mediumPriority, binding.highPriority, binding.criticalPriority)
        buttons.forEach { button ->
            val isSelected = button.id == selectedId
            when (button.id) {
                R.id.lowPriority -> {
                    button.setTextColor(if (isSelected) requireContext().getColor(R.color.priority_low) else requireContext().getColor(R.color.md_theme_light_onSurface))
                }
                R.id.mediumPriority -> {
                    button.setTextColor(if (isSelected) requireContext().getColor(R.color.priority_medium) else requireContext().getColor(R.color.md_theme_light_onSurface))
                }
                R.id.highPriority -> {
                    button.setTextColor(if (isSelected) requireContext().getColor(R.color.priority_high) else requireContext().getColor(R.color.md_theme_light_onSurface))
                }
                R.id.criticalPriority -> {
                    button.setTextColor(if (isSelected) requireContext().getColor(R.color.priority_critical) else requireContext().getColor(R.color.md_theme_light_onSurface))
                }
            }
        }
    }

    private fun setupClickListeners() {
        binding.cancelButton.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.saveTaskButton.setOnClickListener {
            createTask()
        }
    }

    private fun createTask() {
        val title = binding.taskTitleEdit.text.toString().trim()
        val description = binding.taskDescriptionEdit.text.toString().trim()

        if (title.isEmpty()) {
            showToast("Task title is required")
            return
        }

        val projectIndex = binding.projectSpinner.text.toString().let { text ->
            projects.indexOfFirst { it.name == text }
        }.takeIf { it != -1 } ?: run {
            showToast("Please select a project")
            return
        }

        val assigneeIndex = binding.assigneeSpinner.text.toString().let { text ->
            users.indexOfFirst { it.name == text }
        }.takeIf { it != -1 } ?: run {
            showToast("Please select an assignee")
            return
        }

        val priority = when (binding.priorityToggleGroup.checkedButtonId) {
            R.id.lowPriority -> TaskPriority.LOW
            R.id.highPriority -> TaskPriority.HIGH
            R.id.criticalPriority -> TaskPriority.CRITICAL
            else -> TaskPriority.MEDIUM
        }

        val task = TaskModel(
            title = title,
            description = description,
            projectKey = projects[projectIndex].key,
            assigneeKey = users[assigneeIndex].key,
            priority = priority,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            dueDate = selectedDueDate?.time ?: 0L
        )

        lifecycleScope.launch {
            val result = firestoreViewModel.uploadAnyModel(MyPaths.tasksPath, task)
            if (result is MyResult.Success) {
                showToast("Task created successfully")
                findNavController().navigateUp()
            } else {
                showToast("Failed to create task")
            }
        }
    }
}
