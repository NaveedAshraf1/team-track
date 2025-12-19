package com.track.team.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class Project(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val createdBy: String = "", // user id
    @ServerTimestamp val createdAt: Timestamp? = null,
    val teamMemberIds: List<String> = emptyList(),
    val taskIds: List<String> = emptyList(),
    val status: String = "active" // active, completed, archived
)
