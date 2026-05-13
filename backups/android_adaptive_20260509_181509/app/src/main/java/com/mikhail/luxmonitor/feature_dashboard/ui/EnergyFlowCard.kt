package com.mikhail.luxmonitor.feature_dashboard.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max

data class EnergyFlowCardState(
    val statusText: String = "Normal",
    val statusSubText: String = "В мережі",

    val pvVoltageText: String = "0 V",
    val gridVoltageText: String = "0 V",
    val loadPowerText: String = "0.00 кВт",
    val batteryPercentText: String = "0%",
    val batteryTempText: String = "--°",
    val upsVoltageText: String = "0 V",

    val pvActive: Boolean = false,
    val gridActive: Boolean = false,
    val loadActive: Boolean = false,
    val batteryChargeActive: Boolean = false,
    val batteryDischargeActive: Boolean = false,
    val upsActive: Boolean = false,

    val showWarning: Boolean = false
)

@Composable
fun EnergyFlowCardV2(
    state: EnergyFlowCardState,
    modifier: Modifier = Modifier
) {
    val bg = Color(0xFF2A2D33)
    val panel = Color(0xFF34383F)
    val lineColor = Color(0xFFD7DADF)
    val activeGreen = Color(0xFF8AE35F)
    val valueGreen = Color(0xFF8AE35F)
    val textMain = Color.White
    val textSub = Color(0xFFD0D4DA)
    val textMuted = Color(0xFFB4BAC2)
    val warningColor = Color(0xFFFFD84A)
    val dangerColor = Color(0xFFFF5B5B)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Інвертор",
                        color = textMain,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Схема потоків",
                        color = textMuted,
                        fontSize = 12.sp
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = state.statusText,
                        color = if (state.showWarning) warningColor else activeGreen,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = state.statusSubText,
                        color = textMuted,
                        fontSize = 12.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
            ) {
                Canvas(
                    modifier = Modifier.matchParentSize()
                ) {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(18f, 10f), 0f)
                    val stroke = 4f

                    val w = size.width
                    val h = size.height

                    val inverterX = w * 0.5f
                    val inverterY = h * 0.43f

                    val pvX = w * 0.16f
                    val pvY = h * 0.18f

                    val gridX = w * 0.84f
                    val gridY = h * 0.18f

                    val batX = w * 0.16f
                    val batY = h * 0.60f

                    val loadX = w * 0.84f
                    val loadY = h * 0.60f

                    val upsX = w * 0.50f
                    val upsY = h * 0.80f

                    fun drawDashedLine(start: Offset, end: Offset, active: Boolean) {
                        drawLine(
                            color = if (active) activeGreen else lineColor,
                            start = start,
                            end = end,
                            strokeWidth = stroke,
                            pathEffect = dash
                        )
                    }

                    fun drawArrow(toRight: Boolean, x: Float, y: Float, active: Boolean) {
                        val c = if (active) activeGreen else lineColor
                        if (toRight) {
                            drawLine(c, Offset(x - 16f, y - 10f), Offset(x, y), stroke)
                            drawLine(c, Offset(x - 16f, y + 10f), Offset(x, y), stroke)
                        } else {
                            drawLine(c, Offset(x + 16f, y - 10f), Offset(x, y), stroke)
                            drawLine(c, Offset(x + 16f, y + 10f), Offset(x, y), stroke)
                        }
                    }

                    // PV -> inverter
                    drawDashedLine(
                        start = Offset(pvX + 40f, pvY + 42f),
                        end = Offset(inverterX - 86f, inverterY - 10f),
                        active = state.pvActive
                    )
                    drawArrow(
                        toRight = true,
                        x = inverterX - 92f,
                        y = inverterY - 10f,
                        active = state.pvActive
                    )

                    // GRID -> inverter
                    drawDashedLine(
                        start = Offset(gridX - 40f, gridY + 42f),
                        end = Offset(inverterX + 86f, inverterY - 10f),
                        active = state.gridActive
                    )
                    drawArrow(
                        toRight = false,
                        x = inverterX + 92f,
                        y = inverterY - 10f,
                        active = state.gridActive
                    )

                    // battery <-> inverter
                    drawDashedLine(
                        start = Offset(batX + 42f, batY - 6f),
                        end = Offset(inverterX - 86f, inverterY + 26f),
                        active = state.batteryChargeActive || state.batteryDischargeActive
                    )
                    if (state.batteryDischargeActive) {
                        drawArrow(
                            toRight = true,
                            x = inverterX - 92f,
                            y = inverterY + 26f,
                            active = true
                        )
                    } else {
                        drawArrow(
                            toRight = false,
                            x = batX + 58f,
                            y = batY - 6f,
                            active = state.batteryChargeActive
                        )
                    }

                    // inverter -> load
                    drawDashedLine(
                        start = Offset(inverterX + 86f, inverterY + 28f),
                        end = Offset(loadX - 44f, loadY - 6f),
                        active = state.loadActive
                    )
                    drawArrow(
                        toRight = true,
                        x = loadX - 50f,
                        y = loadY - 6f,
                        active = state.loadActive
                    )

                    // inverter -> ups
                    drawDashedLine(
                        start = Offset(inverterX, inverterY + 74f),
                        end = Offset(upsX, upsY - 36f),
                        active = state.upsActive
                    )
                    drawLine(
                        color = if (state.upsActive) activeGreen else lineColor,
                        start = Offset(upsX - 10f, upsY - 52f),
                        end = Offset(upsX, upsY - 36f),
                        strokeWidth = stroke
                    )
                    drawLine(
                        color = if (state.upsActive) activeGreen else lineColor,
                        start = Offset(upsX + 10f, upsY - 52f),
                        end = Offset(upsX, upsY - 36f),
                        strokeWidth = stroke
                    )
                }

                // PV
                FlowNode(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 4.dp, y = 28.dp),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.SolarPower,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    },
                    title = "PV",
                    value = state.pvVoltageText,
                    valueColor = valueGreen,
                    titleColor = textSub
                )

                // GRID
                FlowNode(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-2).dp, y = 28.dp),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    },
                    title = "GRID",
                    value = state.gridVoltageText,
                    valueColor = valueGreen,
                    titleColor = textSub,
                    alignEnd = true
                )

                // Inverter center
                InverterCenterNode(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-18).dp)
                )

                // BAT
                FlowNode(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = 2.dp, y = 34.dp),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.BatteryChargingFull,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    },
                    title = "BAT",
                    value = state.batteryPercentText,
                    valueColor = valueGreen,
                    titleColor = textSub
                )

                // LOAD
                FlowNode(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .offset(x = (-2).dp, y = 34.dp),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    },
                    title = "Load",
                    value = state.loadPowerText,
                    valueColor = valueGreen,
                    titleColor = textSub,
                    alignEnd = true
                )

                // UPS
                FlowNode(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = (-8).dp),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Power,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    },
                    title = "UPS Enable",
                    value = state.upsVoltageText,
                    valueColor = valueGreen,
                    titleColor = textSub,
                    center = true
                )

                // Bottom left state block
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(y = (-6).dp)
                        .background(
                            color = Color(0xFF202328),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusDot(
                        text = "Normal",
                        active = !state.showWarning,
                        activeColor = activeGreen,
                        inactiveColor = textMuted
                    )

                    Box(modifier = Modifier.width(10.dp))

                    StatusDot(
                        text = "Warning",
                        active = state.showWarning,
                        activeColor = warningColor,
                        inactiveColor = textMuted
                    )

                    Box(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .background(
                                color = if (state.showWarning) dangerColor.copy(alpha = 0.15f) else panel,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = state.batteryTempText,
                            color = if (state.showWarning) dangerColor else warningColor,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FlowNode(
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    title: String,
    value: String,
    valueColor: Color,
    titleColor: Color,
    alignEnd: Boolean = false,
    center: Boolean = false
) {
    Column(
        modifier = modifier.width(104.dp),
        horizontalAlignment = when {
            center -> Alignment.CenterHorizontally
            alignEnd -> Alignment.End
            else -> Alignment.Start
        }
    ) {
        icon()
        Text(
            text = title,
            color = titleColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun InverterCenterNode(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(width = 118.dp, height = 132.dp)
            .background(
                color = Color(0xFFEAECEF),
                shape = RoundedCornerShape(18.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 30.dp, height = 44.dp)
                .background(Color(0xFF21242A), RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(Color(0xFF8AE35F), RoundedCornerShape(2.dp))
            )
        }
    }
}

@Composable
private fun StatusDot(
    text: String,
    active: Boolean,
    activeColor: Color,
    inactiveColor: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(
                    color = if (active) activeColor else inactiveColor.copy(alpha = 0.35f),
                    shape = CircleShape
                )
        )
        Box(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            color = if (active) Color.White else inactiveColor,
            fontSize = 13.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}