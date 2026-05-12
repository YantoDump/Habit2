package com.contoh.habit2.data.model

data class HabitLog(
    val logId: String = "",
    val date: String = "", // Format: yyyy-MM-dd
    val status: String = "Done" // Done or Missed
)
