package com.example.grocytrack.ui.navigation

sealed class Screen(val route: String) {
    object Calendar : Screen("calendar")
    object Search : Screen("search")
    object Summary : Screen("summary")
    object Settings : Screen("settings")
    object Daily : Screen("daily/{date}") {
        fun createRoute(date: String) = "daily/$date"
    }
    object AddEdit : Screen("add_edit?itemId={itemId}&date={date}") {
        fun createRoute(itemId: Long = 0L, date: String? = null): String {
            val dateParam = date?.let { "&date=$it" } ?: ""
            return "add_edit?itemId=$itemId$dateParam"
        }
    }
}
