package com.mikhail.luxmonitor.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.getValue
import com.mikhail.luxmonitor.core.ui.components.LuxBottomBar
import com.mikhail.luxmonitor.core.ui.components.LuxTopBar
import com.mikhail.luxmonitor.feature_dashboard.ui.AnalyticsScreen
import com.mikhail.luxmonitor.feature_dashboard.ui.DashboardScreen
import com.mikhail.luxmonitor.feature_dashboard.ui.EventsScreen
import com.mikhail.luxmonitor.feature_dashboard.ui.TariffsScreen
import com.mikhail.luxmonitor.feature_settings.ui.SettingsScreen

@Composable
fun LuxNavigation() {
    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: LuxDestination.Dashboard.route

    val bg = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0A2019),
            Color(0xFF102B21),
            Color(0xFFF0F2EE),
            Color(0xFFF4F6F2)
        )
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
    ) {
        val isWide = maxWidth > 600.dp
        val contentMaxWidth = if (isWide) 430.dp else 500.dp

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Scaffold(
                modifier = Modifier.widthIn(max = contentMaxWidth),
                containerColor = Color.Transparent,
                topBar = { LuxTopBar() },
                bottomBar = {
                    LuxBottomBar(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = LuxDestination.Dashboard.route,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable(LuxDestination.Dashboard.route) {
                        DashboardScreen()
                    }

                    composable(LuxDestination.Analytics.route) {
                        AnalyticsScreen()
                    }

                    composable(LuxDestination.Tariffs.route) {
                        TariffsScreen()
                    }

                    composable(LuxDestination.Events.route) {
                        EventsScreen()
                    }

                    composable(LuxDestination.Settings.route) {
                        SettingsScreen()
                    }
                }
            }
        }
    }
}