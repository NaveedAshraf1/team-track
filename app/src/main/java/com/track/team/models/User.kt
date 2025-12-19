package com.track.team.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class User(
    @DocumentId val id: String = "",
    val name: String = "",
    val email: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    val role: String = "member", // admin, member
    val avatarUrl: String? = null
)
