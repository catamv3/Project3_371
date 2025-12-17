package com.example.project3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.project3.data.database.AppDatabase
import com.example.project3.data.entities.UserType
import com.example.project3.data.repository.GameProgressRepository
import com.example.project3.data.repository.SettingsRepository
import com.example.project3.data.repository.ThemePreference
import com.example.project3.data.repository.settingsDataStore
import com.example.project3.data.repository.UserRepository
import com.example.project3.ui.navigation.Screen
import com.example.project3.ui.screens.*
import com.example.project3.ui.theme.Project3Theme
import com.example.project3.viewmodels.*

/**
 * Main Activity - Entry point of the application.
 * Sets up navigation and dependency injection for repositories and ViewModels.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize database and repositories
        val database = AppDatabase.getDatabase(applicationContext)
        val userRepository = UserRepository(database.userDao())
        val gameProgressRepository = GameProgressRepository(database.gameProgressDao())
        val settingsRepository = SettingsRepository(applicationContext.settingsDataStore)

        setContent {
            Project3Theme {
                KodableKidsApp(
                    userRepository = userRepository,
                    gameProgressRepository = gameProgressRepository,
                    settingsRepository = settingsRepository
                )
            }
        }
    }
}

/**
 * Main app composable that sets up navigation and ViewModels.
 */
@Composable
fun KodableKidsApp(
    userRepository: UserRepository,
    gameProgressRepository: GameProgressRepository,
    settingsRepository: SettingsRepository
) {
    val navController = rememberNavController()

    // Create ViewModelFactory
    val viewModelFactory = remember {
        ViewModelFactory(userRepository, gameProgressRepository, settingsRepository)
    }

    // Initialize ViewModels
    val authViewModel: AuthViewModel = viewModel(factory = viewModelFactory)
    val gameViewModel: GameViewModel = viewModel(factory = viewModelFactory)
    val profileViewModel: ProfileViewModel = viewModel(factory = viewModelFactory)
    val settingsViewModel: SettingsViewModel = viewModel(factory = viewModelFactory)

    val themePreference by settingsViewModel.themePreference.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themePreference) {
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
        ThemePreference.SYSTEM -> systemDark
    }

    // Track current user
    val currentUser by authViewModel.currentUser.collectAsState()

    Project3Theme(darkTheme = darkTheme) {
        NavHost(
            navController = navController,
            startDestination = Screen.Welcome.route
        ) {
            // Welcome Screen
            composable(Screen.Welcome.route) {
                WelcomeScreen(
                    onSignInClick = {
                        navController.navigate(Screen.Login.route)
                    },
                    onSignUpClick = {
                        navController.navigate(Screen.SignUp.route)
                    }
                )
            }

        // Login Screen
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onLoginSuccess = { isParent ->
                    val destination = if (isParent) Screen.ParentHome.route else Screen.KidHome.route
                    navController.navigate(destination) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }

        // Sign Up Screen
        composable(Screen.SignUp.route) {
            SignUpScreen(
                authViewModel = authViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onSignUpSuccess = { isParent ->
                    val destination = if (isParent) Screen.ParentHome.route else Screen.KidHome.route
                    navController.navigate(destination) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }

        // Kid Home Screen
        composable(Screen.KidHome.route) {
            currentUser?.let { user ->
                if (user.userType == UserType.KID) {
                    KidHomeScreen(
                        currentUser = user,
                        profileViewModel = profileViewModel,
                        onPlayGame = {
                            navController.navigate(Screen.GameLevels.route)
                        },
                        onSettings = {
                            navController.navigate(Screen.Settings.route)
                        },
                        onLogout = {
                            authViewModel.logout()
                            navController.navigate(Screen.Welcome.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }

        // Parent Home Screen
        composable(Screen.ParentHome.route) {
            currentUser?.let { user ->
                if (user.userType == UserType.PARENT) {
                    ParentHomeScreen(
                        currentUser = user,
                        profileViewModel = profileViewModel,
                        onSettings = {
                            navController.navigate(Screen.Settings.route)
                        },
                        onChildClick = { kidId ->
                            navController.navigate(Screen.ChildDetail.createRoute(kidId))
                        },
                        onLogout = {
                            authViewModel.logout()
                            navController.navigate(Screen.Welcome.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }

        // Game Levels Selection
        composable(Screen.GameLevels.route) {
            GameSelectionScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onGameSelected = { level, gameNumber ->
                    navController.navigate(Screen.Game.createRoute(level, gameNumber))
                }
            )
        }

        // Game Screen
        composable(
            route = Screen.Game.route,
            arguments = listOf(
                navArgument("level") { type = NavType.IntType },
                    navArgument("gameNumber") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val level = backStackEntry.arguments?.getInt("level") ?: 1
            val gameNumber = backStackEntry.arguments?.getInt("gameNumber") ?: 1

            currentUser?.let { user ->
                GameScreen(
                    level = level,
                    gameNumber = gameNumber,
                    currentUser = user,
                    gameViewModel = gameViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onGameComplete = {
                        navController.popBackStack()
                    }
                )
            }
        }

        // Settings Screen
        composable(Screen.Settings.route) {
            currentUser?.let { user ->
                SettingsScreen(
                    currentUser = user,
                    settingsViewModel = settingsViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate(Screen.Welcome.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }

        // Child Detail Screen (for parents to view individual child progress)
        composable(
            route = Screen.ChildDetail.route,
            arguments = listOf(
                navArgument("kidId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val kidId = backStackEntry.arguments?.getInt("kidId") ?: 0
            // Note: This screen would need to be implemented similarly to KidHomeScreen
            // but showing read-only progress for parents
            // For now, we'll navigate back
            LaunchedEffect(Unit) {
                navController.popBackStack()
            }
        }
    }
}
}
