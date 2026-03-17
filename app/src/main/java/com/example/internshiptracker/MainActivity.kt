package com.example.internshiptracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.internshiptracker.data.AppDatabase
import com.example.internshiptracker.data.InternshipRepository
import com.example.internshiptracker.ui.*
import com.example.internshiptracker.ui.theme.InternshipTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = AppDatabase.getDatabase(this)
        val repository = InternshipRepository(database.internshipDao())
        val viewModelFactory = InternshipViewModelFactory(repository)

        setContent {
            val viewModel: InternshipViewModel = viewModel(factory = viewModelFactory)
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()

            InternshipTrackerTheme(darkTheme = isDarkTheme) {
                val navController = rememberNavController()
                val currentUser by viewModel.currentUser.collectAsState()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = if (currentUser == null) "signin" else "home",
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Auth Flow
                        composable("signin") {
                            SignInScreen(
                                viewModel = viewModel,
                                onNavigateToSignUp = { 
                                    viewModel.clearAuthState()
                                    navController.navigate("signup") 
                                },
                                onAuthenticated = {
                                    navController.navigate("home") {
                                        popUpTo("signin") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("signup") {
                            SignUpScreen(
                                viewModel = viewModel,
                                onNavigateToSignIn = { 
                                    viewModel.clearAuthState()
                                    navController.popBackStack() 
                                }
                            )
                        }

                        // App Flow
                        composable("home") {
                            HomeDashboardScreen(
                                viewModel = viewModel,
                                onNavigateToAll = { navController.navigate("list") },
                                onNavigateToAdd = { navController.navigate("add") },
                                onNavigateToAnalytics = { navController.navigate("analytics") },
                                onSignOut = {
                                    viewModel.signOut()
                                    navController.navigate("signin") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("list") {
                            ApplicationsListScreen(
                                viewModel = viewModel,
                                onNavigateToDetail = { id -> navController.navigate("detail/$id") },
                                onNavigateToAdd = { navController.navigate("add") }
                            )
                        }
                        composable("add") {
                            AddApplicationScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("analytics") {
                            AnalyticsScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            "detail/{applicationId}",
                            arguments = listOf(navArgument("applicationId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val applicationId = backStackEntry.arguments?.getLong("applicationId") ?: 0L
                            ApplicationDetailScreen(
                                applicationId = applicationId,
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
