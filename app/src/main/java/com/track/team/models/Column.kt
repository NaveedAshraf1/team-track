package com.track.team.models

import com.lymors.team.data.models.Task

data class Column(
    val title: String,
    val tasks: List<Task>
)
