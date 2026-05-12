package com.contoh.habit2.data.model

data class Habit(
    val habitId: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val isPublic: Boolean = true,
    val streakCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
