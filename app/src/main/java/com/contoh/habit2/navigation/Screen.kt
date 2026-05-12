package com.contoh.habit2.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Habits : Screen("habits")
    object CreateHabit : Screen("create_habit")
    object Notifications : Screen("notifications")
    object Profile : Screen("profile")
}
