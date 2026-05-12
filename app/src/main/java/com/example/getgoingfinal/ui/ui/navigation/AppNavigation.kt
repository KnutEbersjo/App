package com.example.getgoingfinal.ui.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.getgoingfinal.ui.ui.screens.ChatScreen
import com.example.getgoingfinal.ui.ui.screens.DashboardScreen
import com.example.getgoingfinal.ui.ui.screens.GoalsScreen
import com.example.getgoingfinal.ui.ui.screens.ProgressScreen
import com.example.getgoingfinal.viewmodel.AppViewModel

// Sealed class som definierar appens skärmar
sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Home", Icons.Default.Home)
    object Goals : Screen("goals", "Goals", Icons.Default.Flag)
    object Chat : Screen("chat", "Log", Icons.Default.ChatBubble)
    object Progress : Screen("progress", "Progress", Icons.Default.BarChart)
}

@Composable
fun AppNavigation(viewModel: AppViewModel = viewModel()) {

    // NavController hanterar navigation mellan skärmar
    val navController = rememberNavController()

    // Lista över alla skärmar i bottenmenyn
    val screens = listOf(Screen.Dashboard, Screen.Goals, Screen.Chat, Screen.Progress)

    // Håll koll på aktuell skärm
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Scaffold med bottom bar
    Scaffold(
        bottomBar = {
            NavigationBar {
                screens.forEach { screen ->

                    // Varje item i navigation bar
                    NavigationBarItem(
                        selected = currentRoute == screen.route, // markera aktuell skärm
                        onClick = {
                            // Navigera till vald skärm
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true // spara state för tidigare skärm
                                }
                                launchSingleTop = true   // förhindra duplicering
                                restoreState = true      // återställ state om tidigare sparat
                            }
                        },
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) }
                    )
                }
            }
        }
    ) { padding ->

        // NavHost innehåller alla skärmar och deras composables
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(padding) // ta hänsyn till Scaffold padding
        ) {
            composable(Screen.Dashboard.route) { DashboardScreen(viewModel) }
            composable(Screen.Goals.route) { GoalsScreen(viewModel) }
            composable(Screen.Chat.route) { ChatScreen(viewModel) }
            composable(Screen.Progress.route) { ProgressScreen(viewModel) }
        }
    }
}