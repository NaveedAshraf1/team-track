package com.track.team.activities

import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.SeekBar
import android.app.DatePickerDialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import com.lymors.lycommons.data.viewmodels.FirestoreViewModel
import com.lymors.lycommons.utils.MyExtensions.showToast
import com.lymors.lycommons.utils.Utils.setData
import com.track.team.databinding.ActivityProjectDetailsBinding
import com.track.team.databinding.ItemMilestoneBinding
import com.track.team.databinding.ItemUserBinding
import com.track.team.fragments.UserSelectionBottomSheet
import com.track.team.models.MilestoneModel
import com.track.team.models.MilestoneStatus
import com.track.team.models.ProjectModel
import com.track.team.models.UserModel
import com.track.team.objects.MyPaths
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.UUID
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class ProjectDetailsActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PROJECT_KEY = "projectKey"
    }

    private lateinit var binding: ActivityProjectDetailsBinding
    @Inject
    lateinit var firestoreViewModel: FirestoreViewModel
    private val firestore by lazy { FirebaseFirestore.getInstance() }

    private var projectKey: String? = null
    private var currentProject: ProjectModel? = null
    private var users: List<UserModel> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProjectDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val projectKey = intent.getStringExtra(EXTRA_PROJECT_KEY)
        if (projectKey.isNullOrBlank()) {
            showToast("Project not found")
            finish()
            return
        }

        this.projectKey = projectKey

        binding.btnAddMember.setOnClickListener {
            openAddMember()
        }

        binding.btnAddMilestone.setOnClickListener {
            openAddMilestone()
        }

        loadUsers()
        loadProjectDetails(projectKey)
    }

    private fun loadUsers() {
        lifecycleScope.launch {
            firestoreViewModel.collectAnyModels(MyPaths.usersPath, UserModel::class.java).collect { result ->
                result.whenSuccess { list ->
                    users = list
                    currentProject?.let { displayProjectDetails(it) }
                }
            }
        }
    }

    private fun loadProjectDetails(projectKey: String) {
        lifecycleScope.launch {
            firestoreViewModel.collectAnyModels(MyPaths.projectsPath, ProjectModel::class.java).collect { result ->
                result.whenSuccess { projects ->
                    val project = projects.find { it.key == projectKey }
                    if (project == null) {
                        showToast("Project not found")
                        finish()
                    } else {
                        displayProjectDetails(project)
                    }
                }
                result.whenError {
                    showToast("Failed to load project details")
                }
            }
        }
    }

    private fun displayProjectDetails(project: ProjectModel) {
        currentProject = project
        binding.projectName.text = project.name

        if (project.description.isBlank()) {
            binding.projectDescription.visibility = View.GONE
        } else {
            binding.projectDescription.visibility = View.VISIBLE
            binding.projectDescription.text = project.description
        }

        binding.projectStatus.text = project.status.name.replace("_", " ")
        binding.projectPriority.text = project.priority.name

        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        binding.startDateText.text = if (project.startDate > 0) dateFormat.format(Date(project.startDate)) else "Not set"
        binding.endDateText.text = if (project.endDate > 0) dateFormat.format(Date(project.endDate)) else "Not set"
        binding.createdAtText.text = if (project.createdAt > 0) dateFormat.format(Date(project.createdAt)) else "Unknown"

        setupMembersRecyclerView(project.teamMembers)
        setupMilestonesRecyclerView(project.milestones)
    }

    private fun setupMembersRecyclerView(members: List<UserModel>) {
        binding.teamRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.teamRecyclerView.setData(members, ItemUserBinding::inflate) { b, user, _ ->
            b.userName.text = user.name
            b.userEmail.text = user.email
            b.userRole.text = "Tap to remove"

            b.root.setOnClickListener {
                confirmRemoveMember(user)
            }
        }
    }

    private fun openAddMember() {
        UserSelectionBottomSheet.newInstance { user ->
            val project = currentProject
            if (project == null) {
                showToast("Project not loaded")
                return@newInstance
            }

            if (project.teamMembers.any { it.key == user.key }) {
                showToast("Member already added")
                return@newInstance
            }

            val updated = project.copy(teamMembers = project.teamMembers + user)
            persistProject(updated)
        }.show(supportFragmentManager, "UserSelectionBottomSheet")
    }

    private fun confirmRemoveMember(user: UserModel) {
        val project = currentProject ?: return
        AlertDialog.Builder(this)
            .setTitle("Remove member")
            .setMessage("Remove ${user.name} from this project?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Remove") { _, _ ->
                val updated = project.copy(teamMembers = project.teamMembers.filterNot { it.key == user.key })
                persistProject(updated)
            }
            .show()
    }

    private fun persistProject(updated: ProjectModel) {
        val key = projectKey
        if (key.isNullOrBlank()) {
            showToast("Project key missing")
            return
        }

        firestore.collection(MyPaths.projectsPath)
            .document(key)
            .set(updated)
            .addOnSuccessListener {
                currentProject = updated
                setupMembersRecyclerView(updated.teamMembers)
                setupMilestonesRecyclerView(updated.milestones)
                showToast("Updated")
            }
            .addOnFailureListener { e ->
                showToast(e.message ?: "Failed")
            }
    }

    private fun setupMilestonesRecyclerView(milestones: List<MilestoneModel>) {
        if (milestones.isEmpty()) {
            binding.milestonesEmptyText.visibility = View.VISIBLE
            binding.milestonesRecyclerView.visibility = View.GONE
        } else {
            binding.milestonesEmptyText.visibility = View.GONE
            binding.milestonesRecyclerView.visibility = View.VISIBLE
        }

        binding.milestonesRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.milestonesRecyclerView.setData(milestones, ItemMilestoneBinding::inflate) { b, milestone, _ ->
            b.milestoneTitle.text = milestone.title
            if (milestone.description.isBlank()) {
                b.milestoneDescription.visibility = View.GONE
            } else {
                b.milestoneDescription.visibility = View.VISIBLE
                b.milestoneDescription.text = milestone.description
            }

            val safeProgress = milestone.progress.coerceIn(0, 100)
            b.milestoneProgress.progress = safeProgress
            b.milestoneProgressText.text = "$safeProgress%"
            b.milestoneAssignee.visibility = View.GONE

            val createdByName = users.firstOrNull { it.key == milestone.createdBy }?.name
            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            val createdAtText = if (milestone.createdAt > 0) dateFormat.format(Date(milestone.createdAt)) else "Unknown"
            val createdByText = if (milestone.createdBy.isBlank()) "Unknown" else (createdByName ?: "Unknown")
            if (milestone.createdAt > 0 || milestone.createdBy.isNotBlank()) {
                b.milestoneCreatedInfo.visibility = View.VISIBLE
                b.milestoneCreatedInfo.text = "Created: $createdAtText • By: $createdByText"
            } else {
                b.milestoneCreatedInfo.visibility = View.GONE
            }

            if (milestone.completedAt > 0) {
                b.milestoneCompletedInfo.visibility = View.VISIBLE
                b.milestoneCompletedInfo.text = "Completed: ${dateFormat.format(Date(milestone.completedAt))}"
            } else {
                b.milestoneCompletedInfo.visibility = View.GONE
            }

            b.milestoneStatus.text = milestone.status.name.replace("_", " ")

            b.milestoneDueDate.text = if (milestone.dueDate > 0) {
                "Due: ${dateFormat.format(Date(milestone.dueDate))}"
            } else {
                "No due date"
            }

            val statusColor = when (milestone.status) {
                MilestoneStatus.UPCOMING -> com.track.team.R.color.primary
                MilestoneStatus.IN_PROGRESS -> com.track.team.R.color.secondary
                MilestoneStatus.COMPLETED -> com.track.team.R.color.task_done
                MilestoneStatus.OVERDUE -> com.track.team.R.color.task_overdue
            }
            b.milestoneStatus.setChipBackgroundColorResource(statusColor)
            b.milestoneStatus.setTextColor(resources.getColor(android.R.color.white))

            val progressColor = when {
                milestone.status == MilestoneStatus.COMPLETED || safeProgress >= 100 -> com.track.team.R.color.task_done
                milestone.status == MilestoneStatus.OVERDUE -> com.track.team.R.color.task_overdue
                safeProgress >= 70 -> com.track.team.R.color.priority_high
                safeProgress >= 35 -> com.track.team.R.color.priority_medium
                else -> com.track.team.R.color.priority_low
            }
            b.milestoneProgress.setIndicatorColor(getColor(progressColor))

            b.root.setOnClickListener {
                openUpdateMilestoneProgress(milestone)
            }
        }
    }

    private fun openAddMilestone() {
        val project = currentProject
        if (project == null) {
            showToast("Project not loaded")
            return
        }

        var selectedAssigneeKey: String = ""
        var selectedDueDate: Long = 0L

        val titleEdit = EditText(this).apply {
            hint = "Milestone title"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        }

        val descEdit = EditText(this).apply {
            hint = "Description (optional)"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        }

        val dueDateEdit = EditText(this).apply {
            hint = "Due date (optional)"
            isFocusable = false
            isClickable = true
            inputType = InputType.TYPE_NULL
        }

        val assigneeEdit = EditText(this).apply {
            hint = "Assignee (optional)"
            isFocusable = false
            isClickable = true
            inputType = InputType.TYPE_NULL
        }

        val pickDueDate = {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    cal.set(year, month, dayOfMonth, 0, 0, 0)
                    selectedDueDate = cal.timeInMillis
                    val df = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                    dueDateEdit.setText(df.format(Date(selectedDueDate)))
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        val pickAssignee = {
            UserSelectionBottomSheet.newInstance { user ->
                selectedAssigneeKey = user.key
                assigneeEdit.setText(user.name)
            }.show(supportFragmentManager, "UserSelectionBottomSheet")
        }

        dueDateEdit.setOnClickListener { pickDueDate() }
        assigneeEdit.setOnClickListener { pickAssignee() }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (16 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
            addView(titleEdit)
            addView(descEdit)
            addView(dueDateEdit)
            addView(assigneeEdit)
        }

        AlertDialog.Builder(this)
            .setTitle("Add milestone")
            .setView(container)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Add") { _, _ ->
                val title = titleEdit.text?.toString()?.trim().orEmpty()
                val desc = descEdit.text?.toString()?.trim().orEmpty()
                if (title.isBlank()) {
                    showToast("Title required")
                    return@setPositiveButton
                }

                val uid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
                val now = System.currentTimeMillis()

                val milestone = MilestoneModel(
                    key = UUID.randomUUID().toString(),
                    title = title,
                    description = desc,
                    createdBy = uid,
                    createdAt = now,
                    dueDate = selectedDueDate,
                    progress = 0,
                    status = MilestoneStatus.UPCOMING
                )

                val updated = project.copy(milestones = project.milestones + milestone)
                persistProject(updated)
            }
            .show()
    }

    private fun openUpdateMilestoneProgress(milestone: MilestoneModel) {
        val project = currentProject ?: return

        val seekBar = SeekBar(this).apply {
            max = 100
            progress = milestone.progress.coerceIn(0, 100)
        }

        val progressText = EditText(this).apply {
            isEnabled = false
            setText("${seekBar.progress}%")
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                progressText.setText("${progress}%")
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (16 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
            addView(progressText)
            addView(seekBar)
        }

        AlertDialog.Builder(this)
            .setTitle("Update progress")
            .setView(container)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->
                val newProgress = seekBar.progress.coerceIn(0, 100)
                val now = System.currentTimeMillis()
                val newStatus = when {
                    newProgress >= 100 -> MilestoneStatus.COMPLETED
                    newProgress > 0 -> MilestoneStatus.IN_PROGRESS
                    else -> MilestoneStatus.UPCOMING
                }

                val updatedMilestone = milestone.copy(
                    progress = newProgress,
                    status = newStatus,
                    completedAt = if (newStatus == MilestoneStatus.COMPLETED) {
                        if (milestone.completedAt > 0) milestone.completedAt else now
                    } else {
                        0L
                    }
                )

                val updatedList = project.milestones.map { if (it.key == milestone.key) updatedMilestone else it }
                persistProject(project.copy(milestones = updatedList))
            }
            .show()
    }
}
