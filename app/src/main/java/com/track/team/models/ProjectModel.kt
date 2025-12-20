package com.track.team.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp

data class ProjectModel(
    var key: String = "",
    var name: String = "",
    var description: String = "",
    var projectKey: String = "", // project key like "PROJ"
    var createdBy: String = "", // user id
    var status: ProjectStatus = ProjectStatus.PLANNING,
    var priority: ProjectPriority = ProjectPriority.MEDIUM,
    var teamMembers: List<UserModel> = emptyList(),
    var milestones: List<MilestoneModel> = emptyList(),
    var startDate: Long = 0L,
    var dueDate: Long = 0L,
    var endDate: Long = 0L,
    var createdAt: Long = 0L,
    var updatedAt: Long = 0L,
    var progress: Float = 0f, // 0-100
)


enum class ProjectStatus {
    PLANNING, IN_PROGRESS, ON_HOLD, COMPLETED, CANCELLED, ARCHIVED
}

enum class ProjectPriority {
    LOW, MEDIUM, HIGH, CRITICAL
}

enum class ProjectVisibility {
    PRIVATE, TEAM, PUBLIC
}

enum class MilestoneStatus {
    UPCOMING, IN_PROGRESS, COMPLETED, OVERDUE
}
