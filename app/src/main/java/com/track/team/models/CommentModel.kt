package com.track.team.models

data class CommentModel(
    var message: String = "",
    var commentBy: String = "",
    var createAt: Long = 0L,
)