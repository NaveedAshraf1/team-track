package com.track.team.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp

data class UserModel(
    var key: String = "",
    var name: String = "",
    var email: String = "",
)
