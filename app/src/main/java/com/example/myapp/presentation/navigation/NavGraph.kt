package com.example.myapp.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myapp.presentation.focus.FocusScreen
import com.example.myapp.presentation.gelisim.GelisimScreen
import com.example.myapp.presentation.habits.AllHabitsScreen
import com.example.myapp.presentation.home.HomeScreen
import com.example.myapp.presentation.notes.NotesScreen
import com.example.myapp.ui.theme.NeonBackground
import com.example.myapp.ui.theme.NeonCyan
import com.example.myapp.ui.theme.NeonSurface
import com.example.myapp.ui.theme.TextDimmed
import com.example.myapp.ui.theme.TextGray

/**
 * Navigasyon rotalarını tanımlayan sealed class.
 */
sealed class Screen(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Home : Screen(
        route = "home",
        label = "Ana Sayfa",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    )

    data object AllHabits : Screen(
        route = "all_habits",
        label = "Alışkanlıklar",
        selectedIcon = Icons.AutoMirrored.Filled.List,
        unselectedIcon = Icons.AutoMirrored.Outlined.List
    )

    data object Gelisim : Screen(
        route = "gelisim",
        label = "Gelişim",
        selectedIcon = Icons.Filled.Star,
        unselectedIcon = Icons.Outlined.Star
    )

    data object Odak : Screen(
        route = "odak",
        label = "Odak",
        selectedIcon = Icons.Filled.Create,
        unselectedIcon = Icons.Outlined.Create
    )
}

/** Navigasyon çubuğunda gösterilecek sekmeler */
private val bottomNavItems = listOf(Screen.Home, Screen.AllHabits, Screen.Gelisim, Screen.Odak)

/** Gizli rota — bottom bar'da gösterilmez */
private const val NOTES_ROUTE = "notes_screen"

/**
 * Ana ekran — Bottom Navigation Bar + NavHost.
 */
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    Scaffold(
        containerColor = NeonBackground,
        bottomBar = {
            // Notlar sayfasında bottom bar'ı gizle
            if (currentRoute != NOTES_ROUTE) {
                NavigationBar(
                    containerColor = NeonSurface,
                    contentColor = NeonCyan
                ) {
                    bottomNavItems.forEach { screen ->
                        val isSelected = currentDestination?.hierarchy?.any {
                            it.route == screen.route
                        } == true

                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                    contentDescription = screen.label
                                )
                            },
                            label = {
                                Text(
                                    text = screen.label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NeonCyan,
                                selectedTextColor = NeonCyan,
                                unselectedIconColor = TextDimmed,
                                unselectedTextColor = TextGray,
                                indicatorColor = NeonCyan.copy(alpha = 0.12f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = Screen.Home.route) {
                HomeScreen(
                    onNavigateToNotes = {
                        navController.navigate(NOTES_ROUTE)
                    }
                )
            }
            composable(route = Screen.AllHabits.route) {
                AllHabitsScreen()
            }
            composable(route = Screen.Gelisim.route) {
                GelisimScreen()
            }
            composable(route = Screen.Odak.route) {
                FocusScreen()
            }
            // Gizli rota — bottom bar'da yok
            composable(route = NOTES_ROUTE) {
                NotesScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
