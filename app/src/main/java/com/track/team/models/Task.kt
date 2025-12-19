package com.lymors.team.data.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class Task(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val projectId: String = "",
    val assigneeId: String = "",
    val status: String = "todo", // todo, in_progress, done
    val priority: String = "medium", // low, medium, high
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val dueDate: Timestamp? = null
)
