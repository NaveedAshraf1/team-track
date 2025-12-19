package com.track.team.fragments

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.lymors.team.R
import com.lymors.team.models.Project

class ProjectsAdapter : RecyclerView.Adapter<ProjectsAdapter.ProjectViewHolder>() {

    private var projects = listOf<Project>()

    fun updateProjects(newProjects: List<Project>) {
        projects = newProjects
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProjectViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_project, parent, false)
        return ProjectViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProjectViewHolder, position: Int) {
        val project = projects[position]
        holder.bind(project)
    }

    override fun getItemCount(): Int = projects.size

    class ProjectViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameText: TextView = itemView.findViewById(R.id.projectName)
        private val descriptionText: TextView = itemView.findViewById(R.id.projectDescription)
        private val tasksCountText: TextView = itemView.findViewById(R.id.projectTasksCount)

        fun bind(project: Project) {
            nameText.text = project.name
            descriptionText.text = project.description
            tasksCountText.text = "Tasks: ${project.taskIds.size}"
        }
    }
}
