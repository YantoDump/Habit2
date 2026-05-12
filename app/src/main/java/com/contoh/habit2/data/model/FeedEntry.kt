package com.contoh.habit2.data.model

data class FeedEntry(
    val activityId: String = "",
    val userId: String = "",
    val username: String = "",
    val habitTitle: String = "",
    val status: String = "", // Done or Missed
    val timestamp: Long = System.currentTimeMillis(),
    val likeCount: Int = 0
)
