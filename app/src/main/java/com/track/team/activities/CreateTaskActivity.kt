package com.track.team.activities

import android.app.ProgressDialog
import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.lymors.lycommons.data.viewmodels.FirestoreViewModel
import com.lymors.lycommons.extensions.ViewExtensions.attachDateTimePicker
import com.lymors.lycommons.utils.MyExtensions.setOptions
import com.lymors.lycommons.utils.MyExtensions.showToast
import com.track.team.R
import com.track.team.databinding.ActivityCreateTaskBinding
import com.track.team.fragments.ProjectSelectionBottomSheet
import com.track.team.fragments.UserSelectionBottomSheet
import com.track.team.models.ProjectModel
import com.track.team.models.TaskModel
import com.track.team.models.TaskPriority
import com.track.team.models.UserModel
import com.track.team.objects.MyPaths
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class CreateTaskActivity : AppCompatActivity() {
    @Inject
    lateinit var firestoreViewModel: FirestoreViewModel

    private lateinit var binding: ActivityCreateTaskBinding
    private var projects = listOf<ProjectModel>()
    private var users = listOf<UserModel>()
    private var selectedDueDate: Date? = null
    private var selectedProject: ProjectModel? = null
    private var selectedAssignee: UserModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        loadData()
        setupPriorityOptions()
        setupDueDatePicker()
        setupClickListeners()
    }

    private fun loadData() {
        lifecycleScope.launch {
            firestoreViewModel.collectAnyModels(MyPaths.projectsPath, ProjectModel::class.java).collect { result ->
                result.whenSuccess { projectList ->
                    projects = projectList
                }
                result.whenError {
                    showToast(it.message.toString())
                    Log.i("CreateTaskActivity", "loadProjects: ${it.message.toString()}")
                }
            }
        }

        lifecycleScope.launch {
            firestoreViewModel.collectAnyModels(MyPaths.usersPath, UserModel::class.java).collect { result ->
                result.whenSuccess { userList ->
                    users = userList
                }
                result.whenError {
                    showToast(it.message.toString())
                    Log.i("CreateTaskActivity", "loadUsers: ${it.message.toString()}")
                }
            }
        }
    }

    private fun setupPriorityOptions() {
        binding.priorityEdit.setOptions(listOf("LOW", "MEDIUM", "HIGH", "CRITICAL"))
    }

    private fun setupDueDatePicker() {
        val pattern = "dd-MM-yyyy HH:mm"
        val dateFormat = SimpleDateFormat(pattern, Locale.getDefault())

        binding.dueDateEdit.attachDateTimePicker { cal ->
            selectedDueDate = cal.time
            binding.dueDateEdit.setText(dateFormat.format(cal.time))
        }

        binding.dueDateEdit.setOnClickListener {
            binding.dueDateEdit.attachDateTimePicker { cal ->
                selectedDueDate = cal.time
                binding.dueDateEdit.setText(dateFormat.format(cal.time))
            }
        }
    }

    private fun setupClickListeners() {
        val openProjectPicker = {
            ProjectSelectionBottomSheet.newInstance { project ->
                selectedProject = project
                binding.projectEdit.setText(project.name)
            }.show(supportFragmentManager, "ProjectSelectionBottomSheet")
        }

        val openAssigneePicker = {
            UserSelectionBottomSheet.newInstance { user ->
                selectedAssignee = user
                binding.assigneeEdit.setText(user.name)
            }.show(supportFragmentManager, "UserSelectionBottomSheet")
        }

        binding.projectEdit.setOnClickListener { openProjectPicker() }
        binding.assigneeEdit.setOnClickListener { openAssigneePicker() }

        binding.projectInputLayout.setEndIconOnClickListener { openProjectPicker() }
        binding.assigneeInputLayout.setEndIconOnClickListener { openAssigneePicker() }
        binding.dueDateInputLayout.setEndIconOnClickListener { binding.dueDateEdit.performClick() }

        binding.cancelButton.setOnClickListener {
            finish()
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

        val project = selectedProject ?: run {
            showToast("Please select a project")
            return
        }

        val assignee = selectedAssignee ?: run {
            showToast("Please select an assignee")
            return
        }

        val priority = when (binding.priorityEdit.text?.toString()?.trim()?.uppercase(Locale.getDefault())) {
            "LOW" -> TaskPriority.LOW
            "HIGH" -> TaskPriority.HIGH
            "CRITICAL" -> TaskPriority.CRITICAL
            else -> TaskPriority.MEDIUM
        }

        val dialog = ProgressDialog(this)
        dialog.setMessage("Creating task...")
        dialog.setCancelable(false)
        dialog.show()

        val task = TaskModel(
            title = title,
            description = description,
            projectKey = project.key,
            assigneeKey = assignee.key,
            priority = priority,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            dueDate = selectedDueDate?.time ?: 0L
        )

        lifecycleScope.launch {
            val result = firestoreViewModel.uploadAnyModel(MyPaths.tasksPath, task)
            dialog.dismiss()
            result.whenSuccess {
                showToast("Task created successfully")
                finish()
            }
            result.whenError {
                showToast(it.message.toString())
            }
        }
    }
}
