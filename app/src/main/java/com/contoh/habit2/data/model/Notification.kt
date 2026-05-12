package com.contoh.habit2.data.model

data class Notification(
    val notificationId: String = "",
    val type: String = "", // like, follow, reminder, streak
    val message: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val fromUserId: String = ""
)
