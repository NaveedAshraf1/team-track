package com.track.team.models



data class TaskModel(
    var key: String = "",
    var title: String = "",
    var description: String = "",
    var projectKey: String = "",
    var assigneeKey: String = "",
    var priority: TaskPriority = TaskPriority.MEDIUM,
    var estimatedHours: Float? = null,
    var comments: List<CommentModel> = emptyList(),
    var createdAt: Long = 0L,
    var updatedAt: Long = 0L,
    var assigneeTimeSuggestion: Long = 0L,
    var workerTimeSuggestion: Long = 0L,
    var dueDate: Long = 0L,
    var startDate: Long = 0L,
    var completedAt: Long = 0L,
)


enum class TaskPriority {
    LOW, MEDIUM, HIGH, CRITICAL
}

