package com.mikhail.luxmonitor.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mikhail.luxmonitor.navigation.LuxDestination

@Composable
fun LuxBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        Triple(LuxDestination.Dashboard.route, "Главная", Icons.Default.Home),
        Triple(LuxDestination.Analytics.route, "Аналитика", Icons.Default.BarChart),
        Triple(LuxDestination.Tariffs.route, "Тарифы", Icons.Default.Bolt),
        Triple(LuxDestination.Events.route, "События", Icons.Default.Notifications),
        Triple(LuxDestination.Settings.route, "Настройки", Icons.Default.Settings)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF081A14))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        NavigationBar(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .height(72.dp),
            containerColor = Color(0xFF081A14),
            tonalElevation = 0.dp
        ) {
            items.forEach { (route, label, icon) ->
                val selected = currentRoute == route

                NavigationBarItem(
                    selected = selected,
                    onClick = { onNavigate(route) },
                    icon = {
                        Row(
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        if (selected) Color(0xFFA8ED9A) else Color.Transparent
                                    )
                                    .padding(horizontal = 18.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (selected) Color(0xFF081A14) else Color(0xFFD4DBD7),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    },
                    label = {
                        Text(
                            text = label,
                            color = if (selected) Color(0xFFEAF4EC) else Color(0xFFB2BBB7)
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    }
}