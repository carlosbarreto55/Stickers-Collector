package com.example.fwc_2026.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fwc_2026.ui.navigation.Screen
import com.example.fwc_2026.ui.screens.allcards.AllCardsScreen
import com.example.fwc_2026.ui.screens.missingcards.MissingCardsScreen
import com.example.fwc_2026.ui.screens.repeatedcards.RepeatedCardsScreen
import com.example.fwc_2026.ui.theme.FWC2026Theme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FWC2026Theme {
                StickerTrackerApp()
            }
        }
    }
}

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object AllCards : BottomNavItem(
        route = Screen.AllCards.route,
        title = "All",
        icon = Icons.Default.Home
    )
    data object MissingCards : BottomNavItem(
        route = Screen.MissingCards.route,
        title = "Missing",
        icon = Icons.Default.List
    )
    data object RepeatedCards : BottomNavItem(
        route = Screen.RepeatedCards.route,
        title = "Repeated",
        icon = Icons.Default.Refresh
    )
}

@Composable
fun StickerTrackerApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomNavItems = listOf(
        BottomNavItem.AllCards,
        BottomNavItem.MissingCards,
        BottomNavItem.RepeatedCards
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true

                    NavigationBarItem(
                        icon = { Icon(imageVector = item.icon, contentDescription = item.title) },
                        label = { Text(text = item.title) },
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.AllCards.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.AllCards.route) {
                AllCardsScreen()
            }
            composable(Screen.MissingCards.route) {
                MissingCardsScreen()
            }
            composable(Screen.RepeatedCards.route) {
                RepeatedCardsScreen()
            }
        }
    }
}
