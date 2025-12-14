package com.example.project3.ui.navigation

/**
 * Sealed class representing all navigation routes in the app.
 * Provides type-safe navigation with compile-time checking.
 */
sealed class Screen(val route: String) {
    data object Welcome : Screen("welcome")
    data object Login : Screen("login")
    data object SignUp : Screen("signup")
    data object KidHome : Screen("kid_home")
    data object ParentHome : Screen("parent_home")
    data object GameLevels : Screen("game_levels")
    data object Game : Screen("game/{level}/{gameNumber}") {
        fun createRoute(level: Int, gameNumber: Int) = "game/$level/$gameNumber"
    }
    data object Settings : Screen("settings")
    data object ChildDetail : Screen("child_detail/{kidId}") {
        fun createRoute(kidId: Int) = "child_detail/$kidId"
    }
}
