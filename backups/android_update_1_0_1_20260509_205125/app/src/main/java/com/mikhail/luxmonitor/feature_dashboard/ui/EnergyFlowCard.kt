package com.mikhail.luxmonitor.feature_dashboard.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class EnergyFlowCardState(
    val statusText: String = "Normal",
    val statusSubText: String = "В мережі",

    val pvVoltageText: String = "0 V",
    val gridVoltageText: String = "0 V",
    val loadPowerText: String = "0.00 кВт",
    val batteryPercentText: String = "0%",
    val batteryRemainingText: String = "-- кВт·год",
    val batteryTempText: String = "--°",
    val upsVoltageText: String = "0 V",

    val batteryTemperatureText: String = "--°",
    val inverterTemperatureText: String = "--°",
    val heatsink1TemperatureText: String = "--°",
    val heatsink2TemperatureText: String = "--°",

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
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val bg = Color(0xFF2A2D33)
    val lineColor = Color(0xFFD7DADF)
    val activeGreen = Color(0xFF8AE35F)
    val valueGreen = Color(0xFF8AE35F)
    val textMain = Color.White
    val textSub = Color(0xFFD0D4DA)
    val textMuted = Color(0xFFB4BAC2)
    val warningColor = Color(0xFFFFD84A)

    val cardPadding = if (compact) 10.dp else 14.dp
    val graphHeight = if (compact) 258.dp else 300.dp
    val nodeWidth = if (compact) 86.dp else 104.dp
    val nodeIcon = if (compact) 27.dp else 34.dp
    val nodeTitleSize = if (compact) 12.sp else 14.sp
    val nodeValueSize = if (compact) 18.sp else 23.sp
    val nodeSubSize = if (compact) 10.sp else 11.sp
    val centerWidth = if (compact) 92.dp else 118.dp
    val centerHeight = if (compact) 104.dp else 132.dp

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(if (compact) 22.dp else 26.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(cardPadding),
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Інвертор",
                        color = textMain,
                        fontSize = if (compact) 15.sp else 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Схема потоків",
                        color = textMuted,
                        fontSize = if (compact) 11.sp else 12.sp
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = state.statusText,
                        color = if (state.showWarning) warningColor else activeGreen,
                        fontSize = if (compact) 15.sp else 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = state.statusSubText,
                        color = textMuted,
                        fontSize = if (compact) 11.sp else 12.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(graphHeight)
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(18f, 10f), 0f)
                    val stroke = if (compact) 3.2f else 4f

                    val w = size.width
                    val h = size.height

                    val inverterX = w * 0.5f
                    val inverterY = h * 0.42f

                    val pvX = w * 0.17f
                    val pvY = h * 0.17f

                    val gridX = w * 0.83f
                    val gridY = h * 0.17f

                    val batX = w * 0.17f
                    val batY = h * 0.60f

                    val loadX = w * 0.83f
                    val loadY = h * 0.60f

                    val upsX = w * 0.50f
                    val upsY = h * 0.84f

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
                        val arrow = if (compact) 12f else 16f
                        val half = if (compact) 8f else 10f

                        if (toRight) {
                            drawLine(c, Offset(x - arrow, y - half), Offset(x, y), stroke)
                            drawLine(c, Offset(x - arrow, y + half), Offset(x, y), stroke)
                        } else {
                            drawLine(c, Offset(x + arrow, y - half), Offset(x, y), stroke)
                            drawLine(c, Offset(x + arrow, y + half), Offset(x, y), stroke)
                        }
                    }

                    val sideOffset = if (compact) 30f else 40f
                    val invOffset = if (compact) 66f else 86f
                    val arrowOffset = if (compact) 72f else 92f

                    drawDashedLine(
                        start = Offset(pvX + sideOffset, pvY + 38f),
                        end = Offset(inverterX - invOffset, inverterY - 10f),
                        active = state.pvActive
                    )
                    drawArrow(true, inverterX - arrowOffset, inverterY - 10f, state.pvActive)

                    drawDashedLine(
                        start = Offset(gridX - sideOffset, gridY + 38f),
                        end = Offset(inverterX + invOffset, inverterY - 10f),
                        active = state.gridActive
                    )
                    drawArrow(false, inverterX + arrowOffset, inverterY - 10f, state.gridActive)

                    drawDashedLine(
                        start = Offset(batX + sideOffset, batY - 6f),
                        end = Offset(inverterX - invOffset, inverterY + 26f),
                        active = state.batteryChargeActive || state.batteryDischargeActive
                    )
                    if (state.batteryDischargeActive) {
                        drawArrow(true, inverterX - arrowOffset, inverterY + 26f, true)
                    } else {
                        drawArrow(false, batX + sideOffset + 16f, batY - 6f, state.batteryChargeActive)
                    }

                    drawDashedLine(
                        start = Offset(inverterX + invOffset, inverterY + 28f),
                        end = Offset(loadX - sideOffset, loadY - 6f),
                        active = state.loadActive
                    )
                    drawArrow(true, loadX - sideOffset - 8f, loadY - 6f, state.loadActive)

                    drawDashedLine(
                        start = Offset(inverterX, inverterY + if (compact) 58f else 74f),
                        end = Offset(upsX, upsY - if (compact) 30f else 36f),
                        active = state.upsActive
                    )

                    val c = if (state.upsActive) activeGreen else lineColor
                    drawLine(
                        color = c,
                        start = Offset(upsX - 10f, upsY - if (compact) 44f else 52f),
                        end = Offset(upsX, upsY - if (compact) 30f else 36f),
                        strokeWidth = stroke
                    )
                    drawLine(
                        color = c,
                        start = Offset(upsX + 10f, upsY - if (compact) 44f else 52f),
                        end = Offset(upsX, upsY - if (compact) 30f else 36f),
                        strokeWidth = stroke
                    )
                }

                FlowNode(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 4.dp, y = if (compact) 22.dp else 26.dp),
                    nodeWidth = nodeWidth,
                    iconSize = nodeIcon,
                    titleSize = nodeTitleSize,
                    valueSize = nodeValueSize,
                    subSize = nodeSubSize,
                    icon = { Icon(Icons.Default.SolarPower, null, tint = Color.White, modifier = Modifier.size(nodeIcon)) },
                    title = "PV",
                    value = state.pvVoltageText,
                    subValue = null,
                    valueColor = valueGreen,
                    titleColor = textSub
                )

                FlowNode(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-2).dp, y = if (compact) 22.dp else 26.dp),
                    nodeWidth = nodeWidth,
                    iconSize = nodeIcon,
                    titleSize = nodeTitleSize,
                    valueSize = nodeValueSize,
                    subSize = nodeSubSize,
                    icon = { Icon(Icons.Default.Bolt, null, tint = Color.White, modifier = Modifier.size(nodeIcon)) },
                    title = "GRID",
                    value = state.gridVoltageText,
                    subValue = null,
                    valueColor = valueGreen,
                    titleColor = textSub,
                    alignEnd = true
                )

                InverterCenterNode(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = if (compact) (-20).dp else (-24).dp),
                    width = centerWidth,
                    height = centerHeight
                )

                FlowNode(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = 2.dp, y = if (compact) 26.dp else 30.dp),
                    nodeWidth = nodeWidth,
                    iconSize = nodeIcon,
                    titleSize = nodeTitleSize,
                    valueSize = nodeValueSize,
                    subSize = nodeSubSize,
                    icon = { Icon(Icons.Default.BatteryChargingFull, null, tint = Color.White, modifier = Modifier.size(nodeIcon)) },
                    title = "BAT",
                    value = state.batteryPercentText,
                    subValue = state.batteryRemainingText,
                    valueColor = valueGreen,
                    titleColor = textSub
                )

                FlowNode(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .offset(x = (-2).dp, y = if (compact) 26.dp else 30.dp),
                    nodeWidth = nodeWidth,
                    iconSize = nodeIcon,
                    titleSize = nodeTitleSize,
                    valueSize = nodeValueSize,
                    subSize = nodeSubSize,
                    icon = { Icon(Icons.Default.Home, null, tint = Color.White, modifier = Modifier.size(nodeIcon)) },
                    title = "Load",
                    value = state.loadPowerText,
                    subValue = null,
                    valueColor = valueGreen,
                    titleColor = textSub,
                    alignEnd = true
                )

                FlowNode(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = if (compact) (-2).dp else (-4).dp),
                    nodeWidth = nodeWidth,
                    iconSize = if (compact) 22.dp else 26.dp,
                    titleSize = if (compact) 11.sp else 12.sp,
                    valueSize = if (compact) 15.sp else 17.sp,
                    subSize = nodeSubSize,
                    icon = { Icon(Icons.Default.Power, null, tint = Color.White, modifier = Modifier.size(if (compact) 22.dp else 26.dp)) },
                    title = "UPS",
                    value = state.upsVoltageText,
                    subValue = null,
                    valueColor = valueGreen,
                    titleColor = textSub,
                    center = true
                )
            }

            ThermalCard(
                battery = state.batteryTemperatureText,
                inverter = state.inverterTemperatureText,
                heatsink1 = state.heatsink1TemperatureText,
                heatsink2 = state.heatsink2TemperatureText,
                compact = compact
            )
        }
    }
}

@Composable
private fun ThermalCard(
    battery: String,
    inverter: String,
    heatsink1: String,
    heatsink2: String,
    compact: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFF202328),
                shape = RoundedCornerShape(if (compact) 16.dp else 18.dp)
            )
            .padding(
                horizontal = if (compact) 12.dp else 14.dp,
                vertical = if (compact) 10.dp else 12.dp
            )
    ) {
        Text(
            text = "Температури",
            color = Color.White,
            fontSize = if (compact) 14.sp else 15.sp,
            fontWeight = FontWeight.SemiBold
        )

        Box(modifier = Modifier.height(if (compact) 7.dp else 9.dp))

        ThermalRow("АКБ", battery, compact)
        ThermalRow("Інвертор", inverter, compact)
        ThermalRow("Радіатор1", heatsink1, compact)
        ThermalRow("Радіатор2", heatsink2, compact)
    }
}

@Composable
private fun ThermalRow(
    label: String,
    value: String,
    compact: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = Color(0xFFD0D4DA),
            fontSize = if (compact) 12.sp else 13.sp
        )
        Text(
            text = value,
            color = Color(0xFFFFD84A),
            fontSize = if (compact) 13.sp else 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun FlowNode(
    modifier: Modifier = Modifier,
    nodeWidth: androidx.compose.ui.unit.Dp,
    iconSize: androidx.compose.ui.unit.Dp,
    titleSize: androidx.compose.ui.unit.TextUnit,
    valueSize: androidx.compose.ui.unit.TextUnit,
    subSize: androidx.compose.ui.unit.TextUnit,
    icon: @Composable () -> Unit,
    title: String,
    value: String,
    subValue: String?,
    valueColor: Color,
    titleColor: Color,
    alignEnd: Boolean = false,
    center: Boolean = false
) {
    Column(
        modifier = modifier.width(nodeWidth),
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
            fontSize = titleSize,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = valueSize,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        if (subValue != null) {
            Text(
                text = subValue,
                color = titleColor,
                fontSize = subSize,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun InverterCenterNode(
    modifier: Modifier = Modifier,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp
) {
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .background(
                color = Color(0xFFEAECEF),
                shape = RoundedCornerShape(18.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(
                    width = if (width < 100.dp) 24.dp else 30.dp,
                    height = if (width < 100.dp) 36.dp else 44.dp
                )
                .background(Color(0xFF21242A), RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(if (width < 100.dp) 10.dp else 12.dp)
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
    inactiveColor: Color,
    compact: Boolean
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(if (compact) 9.dp else 12.dp)
                .background(
                    color = if (active) activeColor else inactiveColor.copy(alpha = 0.35f),
                    shape = CircleShape
                )
        )
        Box(modifier = Modifier.width(if (compact) 4.dp else 6.dp))
        Text(
            text = text,
            color = if (active) Color.White else inactiveColor,
            fontSize = if (compact) 11.sp else 13.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
