package com.mikhail.luxmonitor.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mikhail.luxmonitor.navigation.LuxDestination

@Composable
fun LuxBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        Triple(LuxDestination.Dashboard.route, "Главная", Icons.Default.Home),
        Triple(LuxDestination.Analytics.route, "Аналитик", Icons.Default.BarChart),
        Triple(LuxDestination.Tariffs.route, "Тарифы", Icons.Default.Bolt),
        Triple(LuxDestination.Events.route, "События", Icons.Default.Notifications),
        Triple(LuxDestination.Settings.route, "Настройк", Icons.Default.Settings)
    )

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth()
    ) {
        val compact = maxWidth < 380.dp
        val veryCompact = maxWidth < 340.dp

        val outerHPadding = when {
            veryCompact -> 4.dp
            compact -> 6.dp
            else -> 10.dp
        }

        val outerVPadding = when {
            veryCompact -> 4.dp
            compact -> 5.dp
            else -> 8.dp
        }

        val barHeight = when {
            veryCompact -> 54.dp
            compact -> 58.dp
            else -> 72.dp
        }

        val iconSize = when {
            veryCompact -> 19.dp
            compact -> 20.dp
            else -> 24.dp
        }

        val textSize = when {
            veryCompact -> 9.sp
            compact -> 10.sp
            else -> 11.sp
        }

        val corner = when {
            veryCompact -> 18.dp
            compact -> 20.dp
            else -> 24.dp
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF081A14))
                .padding(horizontal = outerHPadding, vertical = outerVPadding)
        ) {
            NavigationBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(corner))
                    .height(barHeight),
                containerColor = Color(0xFF081A14),
                tonalElevation = 0.dp
            ) {
                items.forEach { (route, label, icon) ->
                    val selected = currentRoute == route

                    NavigationBarItem(
                        selected = selected,
                        onClick = { onNavigate(route) },
                        alwaysShowLabel = true,
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                modifier = Modifier.size(iconSize)
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                fontSize = textSize,
                                maxLines = 1,
                                overflow = TextOverflow.Clip
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF062114),
                            selectedTextColor = Color(0xFFFFFFFF),
                            indicatorColor = Color(0xFF9BFF78),
                            unselectedIconColor = Color(0xFFD9E0DB),
                            unselectedTextColor = Color(0xFFD9E0DB)
                        )
                    )
                }
            }
        }
    }
}
