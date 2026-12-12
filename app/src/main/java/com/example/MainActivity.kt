package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.ProEditStudioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProEditStudioTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = "splash") {
                        composable("splash") {
                            SplashScreen(
                                onSplashFinished = {
                                    navController.navigate("onboarding") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("onboarding") {
                            OnboardingScreen(
                                onGetStarted = {
                                    navController.navigate("home") {
                                        popUpTo("onboarding") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("home") {
                            HomeScreen(
                                onNavigateToMediaPicker = { navController.navigate("media_picker") },
                                onNavigateToEditor = { projectId -> navController.navigate("editor/$projectId") },
                                onNavigateToTemplates = { navController.navigate("templates") },
                                onNavigateToPhotoEditor = { navController.navigate("photo_editor") },
                                onNavigateToSettings = { navController.navigate("settings") },
                                onNavigateToPremium = { navController.navigate("premium") }
                            )
                        }
                        composable("media_picker") {
                            MediaPickerScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToEditor = { projectId ->
                                    navController.navigate("editor/$projectId") {
                                        popUpTo("home")
                                    }
                                }
                            )
                        }
                        composable(
                            route = "editor/{projectId}",
                            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val projectId = backStackEntry.arguments?.getString("projectId") ?: "default_proj"
                            EditorScreen(
                                projectId = projectId,
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToExport = { pid -> navController.navigate("export/$pid") }
                            )
                        }
                        composable(
                            route = "export/{projectId}",
                            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val projectId = backStackEntry.arguments?.getString("projectId") ?: "default_proj"
                            ExportScreen(
                                projectId = projectId,
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateHome = {
                                    navController.navigate("home") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("templates") {
                            TemplatesScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToMediaPicker = { navController.navigate("media_picker") }
                            )
                        }
                        composable("photo_editor") {
                            PhotoEditorScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("settings") {
                            SettingsScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToPrivacy = { navController.navigate("privacy") },
                                onNavigateToPremium = { navController.navigate("premium") }
                            )
                        }
                        composable("privacy") {
                            PrivacyPolicyScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("premium") {
                            PremiumScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
