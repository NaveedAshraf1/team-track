package com.track.team.models

data class MilestoneModel(
    var key: String = "",
    var title: String = "",
    var description: String = "",
    var createdBy: String = "",
    var comments: List<CommentModel>  = emptyList<CommentModel>(),
    var progress: Int = 0,
    var createdAt: Long = 0L,
    var dueDate: Long = 0L,
    var completedAt: Long = 0L,
    var status: MilestoneStatus = MilestoneStatus.UPCOMING
)
