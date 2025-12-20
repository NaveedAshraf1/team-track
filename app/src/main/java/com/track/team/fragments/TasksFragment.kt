package com.track.team.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.startActivity
import androidx.core.view.WindowInsetsControllerCompat
import com.google.firebase.auth.FirebaseAuth
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.lymors.lycommons.data.viewmodels.FirestoreViewModel
import com.lymors.lycommons.extensions.ScreenExtensions.showToast
import com.lymors.lycommons.extensions.ScreenExtensions.viewBinding
import com.lymors.lycommons.utils.Utils.setData
import com.track.team.R
import com.track.team.databinding.FragmentTasksBinding
import com.track.team.databinding.ItemTaskBinding
import com.track.team.models.MilestoneModel
import com.track.team.models.ProjectModel
import com.track.team.models.TaskModel
import com.track.team.models.TaskPriority
import com.track.team.models.UserModel
import com.track.team.objects.MyPaths
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.jvm.java

@AndroidEntryPoint
class TasksFragment : Fragment() {

    @Inject
    lateinit var firestoreViewModel: FirestoreViewModel

    private val binding by viewBinding(FragmentTasksBinding::inflate)

    private var users: List<UserModel> = emptyList()
    private var projects: List<ProjectModel> = emptyList()
    private var tasks: List<TaskModel> = emptyList()
    private var showOnlyMine: Boolean = false

    private val currentUid: String
        get() = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        setHasOptionsMenu(true)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        // Force status bar text/icons to white
        val window = requireActivity().window
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = false
        window.statusBarColor = ContextCompat.getColor(requireContext(), R.color.primary)

        setupRecyclerView()

        lifecycleScope.launch {
            firestoreViewModel.collectAnyModels(MyPaths.usersPath, UserModel::class.java).collect { result ->
                result.whenSuccess { list ->
                    users = list
                    renderTasks()
                }
                result.whenError {
                    Log.i("TasksFragment", "loadUsers: ${it.message.toString()}")
                }
            }
        }

        lifecycleScope.launch {
            firestoreViewModel.collectAnyModels(MyPaths.projectsPath, ProjectModel::class.java).collect { result ->
                result.whenSuccess { list ->
                    projects = list
                    renderTasks()
                }
                result.whenError {
                    Log.i("TasksFragment", "loadProjects: ${it.message.toString()}")
                }
            }
        }

        lifecycleScope.launch {
            firestoreViewModel.collectAnyModels(MyPaths.tasksPath, TaskModel::class.java).collect { result ->
                result.whenSuccess { list ->
                    tasks = list
                    renderTasks()
                }
                result.whenError {
                    showToast(it.message.toString())
                    Log.i("TasksFragment", "loadTasks: ${it.message.toString()}")
                }
            }
        }

        binding.addTaskFab.setOnClickListener {
            // Navigate to create task activity
            val intent = android.content.Intent(requireContext(), com.track.team.activities.CreateTaskActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        inflater.inflate(R.menu.menu_tasks, menu)
        menu.findItem(R.id.action_filter_my_tasks)?.isChecked = showOnlyMine
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_filter_my_tasks -> {
                showOnlyMine = !showOnlyMine
                item.isChecked = showOnlyMine
                renderTasks()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun renderTasks() {
        if (!isAdded) return

        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val visibleTasks = if (showOnlyMine) tasks.filter { it.assigneeKey == currentUid } else tasks
        binding.tasksRecyclerView.setData(visibleTasks, ItemTaskBinding::inflate) { b, item, _ ->
            b.taskTitle.text = item.title
 
            val project = projects.firstOrNull { it.key == item.projectKey }
            val assignee = users.firstOrNull { it.key == item.assigneeKey }

            // Set default progress (10%)
            b.taskProgressIndicator.progress = 10
            b.taskProgressText.text = "10%"

            // Project / Assignee row
            val showProject = item.projectKey.isNotBlank()
            val showAssignee = item.assigneeKey.isNotBlank()
            b.taskProjectName.visibility = if (showProject) View.VISIBLE else View.GONE
            b.taskAssigneeName.visibility = if (showAssignee) View.VISIBLE else View.GONE
            b.taskProjectName.text = if (showProject) "Project: ${project?.name ?: ""}" else ""
            b.taskAssigneeName.text = if (showAssignee) "Assignee: ${assignee?.name ?: ""}" else ""
            b.taskTopRow.visibility = if (showProject || showAssignee) View.VISIBLE else View.GONE

            // Team members
            val memberNames = project?.teamMembers?.mapNotNull { it.name }.orEmpty()
            b.taskTeamPreview.visibility = if (memberNames.isEmpty()) View.GONE else View.VISIBLE
            b.taskTeamPreview.text = when {
                memberNames.size <= 2 -> "Team: ${memberNames.joinToString(", ")}"
                else -> "Team: ${memberNames.take(2).joinToString(", ")} (+${memberNames.size - 2})"
            }

            // Description
            b.taskDescription.visibility = if (item.description.isBlank()) View.GONE else View.VISIBLE
            b.taskDescription.text = item.description

            // Set priority text
            b.priorityChip.text = item.priority.name
            b.priorityChip.setTextColor(ContextCompat.getColor(requireContext(), getPriorityColorResource(item.priority)))

            b.taskCreatedAt.text = "Created: ${dateFormat.format(Date(item.createdAt))}"

            b.taskDueDate.text = if (item.dueDate > 0) {
                "Due: ${dateFormat.format(Date(item.dueDate))}"
            } else {
                "No due date"
            }

            // Set up milestones RecyclerView
            val milestoneAdapter = MilestoneAdapter(project?.milestones ?: emptyList())
            b.milestonesRecyclerView.adapter = milestoneAdapter
        }
    }

    private inner class MilestoneAdapter(private val milestones: List<MilestoneModel>) : RecyclerView.Adapter<MilestoneAdapter.ViewHolder>() {

        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val title: TextView = itemView.findViewById(R.id.milestoneTitle)
            val createdAt: TextView = itemView.findViewById(R.id.milestoneCreatedAt)
            val dueDate: TextView = itemView.findViewById(R.id.milestoneDueDate)
            val progress: CircularProgressIndicator = itemView.findViewById(R.id.milestoneProgress)
            val progressText: TextView = itemView.findViewById(R.id.milestoneProgressText)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task_milestone, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val milestone = milestones[position]
            holder.title.text = milestone.title
            val dateTimeFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
            holder.createdAt.text = dateTimeFormat.format(Date(milestone.createdAt))
            holder.dueDate.text = if (milestone.dueDate > 0) dateTimeFormat.format(Date(milestone.dueDate)) else "No due"
            holder.progress.progress = milestone.progress
            holder.progressText.text = "${milestone.progress}%"
        }

        override fun getItemCount() = milestones.size
    }

    private fun setupRecyclerView() {
        binding.tasksRecyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun getPriorityColorResource(priority: TaskPriority): Int {
        return when (priority) {
            TaskPriority.LOW -> R.color.priority_low
            TaskPriority.MEDIUM -> R.color.priority_medium
            TaskPriority.HIGH -> R.color.priority_high
            TaskPriority.CRITICAL -> R.color.priority_critical
        }
    }
}
