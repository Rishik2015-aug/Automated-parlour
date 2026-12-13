package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BlushContainer
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberBg
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusEmeraldBg
import com.example.ui.theme.StatusRose
import com.example.ui.theme.StatusRoseBg
import com.example.ui.theme.WarmSand

@Composable
fun GlowCard(
    modifier: Modifier = Modifier,
    containerColor: Color = Color(0xFFF4F6F9),
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        content = content,
    )
}

@Composable
fun MintHeroPassCard(
    topLabel: String,
    mainValue: String,
    bottomTitle: String,
    bottomSubtitle: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF5CEFA8), Color(0xFF1AC7C0)),
                ),
            ),
    ) {
        // Signature white geometric ring motif on the right edge (matching reference card)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val ringCenter = Offset(size.width * 0.90f, size.height * 0.56f)
            drawCircle(
                color = Color.White.copy(alpha = 0.92f),
                radius = size.height * 0.36f,
                center = ringCenter,
                style = Stroke(width = size.height * 0.19f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.14f),
                radius = size.height * 0.58f,
                center = Offset(size.width * 0.18f, size.height * 0.08f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = topLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF112620).copy(alpha = 0.72f),
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = mainValue,
                    style = MaterialTheme.typography.displayMedium,
                    color = Color(0xFF11201C),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = bottomTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFF112620).copy(alpha = 0.85f),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = bottomSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF112620).copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun MintWaveSplineChart(
    labels: List<String>,
    values: List<Float>,
    highlightValueText: String,
    modifier: Modifier = Modifier,
) {
    val maxVal = (values.maxOrNull() ?: 10f).coerceAtLeast(1f)
    val minVal = (values.minOrNull() ?: 0f).coerceAtMost(maxVal * 0.6f)
    val span = (maxVal - minVal).coerceAtLeast(1f)
    var selectedIdx by remember { mutableIntStateOf((values.size / 2).coerceIn(0, (values.size - 1).coerceAtLeast(0))) }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (values.size < 2) return@Canvas
                val stepX = size.width / (values.size - 1)
                val topPad = 24f
                val bottomPad = 14f
                val usableH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                val pts = values.mapIndexed { idx, v ->
                    val x = idx * stepX
                    val y = topPad + usableH * (1f - ((v - minVal) / span).coerceIn(0.05f, 1f))
                    Offset(x, y)
                }

                // Soft mint-to-transparent gradient wave fill
                val areaPath = Path().apply {
                    moveTo(pts.first().x, size.height)
                    lineTo(pts.first().x, pts.first().y)
                    for (i in 1 until pts.size) {
                        val p0 = pts[i - 1]
                        val p1 = pts[i]
                        val cx = (p0.x + p1.x) / 2f
                        cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                    }
                    lineTo(pts.last().x, size.height)
                    close()
                }
                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF4CE6A0).copy(alpha = 0.28f), Color.Transparent),
                    ),
                )

                // Crisp dark obsidian smooth curve stroke (signature look of Bottom-Left mockup)
                val curvePath = Path().apply {
                    moveTo(pts.first().x, pts.first().y)
                    for (i in 1 until pts.size) {
                        val p0 = pts[i - 1]
                        val p1 = pts[i]
                        val cx = (p0.x + p1.x) / 2f
                        cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                    }
                }
                drawPath(
                    path = curvePath,
                    color = Color(0xFF181D24),
                    style = Stroke(width = 5f, cap = StrokeCap.Round),
                )

                // Highlight dot
                val activePt = pts.getOrElse(selectedIdx) { pts.last() }
                drawCircle(color = Color(0xFF1AC7BE).copy(alpha = 0.28f), radius = 18f, center = activePt)
                drawCircle(color = Color(0xFF1AC7BE), radius = 9f, center = activePt)
                drawCircle(color = Color.White, radius = 4f, center = activePt)
            }

            // Floating callout pill at top-center
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp),
            ) {
                Text(
                    text = highlightValueText,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF181D24),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            labels.forEachIndexed { idx, label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (idx == selectedIdx) Color(0xFF181D24) else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (idx == selectedIdx) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { selectedIdx = idx }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = backgroundColor,
        shape = CircleShape,
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

fun statusColors(status: String): Pair<Color, Color> = when (status.uppercase()) {
    "CONFIRMED", "COMPLETED", "ACTIVE", "BOOKED", "SENT", "LIVE", "RESOLVED", "READ", "DELIVERED", "OPENED_WHATSAPP" ->
        StatusEmeraldBg to StatusEmerald
    "PENDING", "WAITLIST", "SCHEDULED", "FOLLOWUP_SENT", "REPLIED", "SANDBOX", "SANDBOX_QUEUED", "TRIAL", "NEW" ->
        StatusAmberBg to StatusAmber
    "CANCELLED", "SUSPENDED", "PAST_DUE", "NEEDS_FOLLOWUP", "FAILED", "INACTIVE" ->
        StatusRoseBg to StatusRose
    else -> BlushContainer to BlushPink
}

@Composable
fun LotusPetalBackdrop(
    modifier: Modifier = Modifier,
    petalColor: Color = BlushPink,
    mandalaColor: Color = ChampagneGold,
) {
    Canvas(modifier = modifier) {
        // Subtle lotus mandala watermark in top-right and bottom-left
        val topRightCenter = Offset(size.width * 0.88f, size.height * 0.22f)
        val bottomLeftCenter = Offset(size.width * 0.10f, size.height * 0.84f)
        listOf(topRightCenter to (size.minDimension * 0.30f), bottomLeftCenter to (size.minDimension * 0.26f)).forEach { (center, radius) ->
            for (i in 0 until 12) {
                val angleRad = Math.toRadians(i * 30.0)
                val tipX = center.x + (radius * kotlin.math.cos(angleRad)).toFloat()
                val tipY = center.y + (radius * kotlin.math.sin(angleRad)).toFloat()
                drawCircle(
                    color = mandalaColor.copy(alpha = 0.08f),
                    radius = radius * 0.28f,
                    center = Offset((center.x + tipX) / 2f, (center.y + tipY) / 2f),
                    style = Stroke(width = 1.8f),
                )
            }
            drawCircle(
                color = mandalaColor.copy(alpha = 0.09f),
                radius = radius * 0.22f,
                center = center,
                style = Stroke(width = 1.6f),
            )
        }
        // Floating soft rose petals
        val petalPoints = listOf(
            Triple(0.14f, 0.16f, 11f),
            Triple(0.32f, 0.09f, 8f),
            Triple(0.74f, 0.14f, 12f),
            Triple(0.86f, 0.42f, 9f),
            Triple(0.22f, 0.68f, 10f),
            Triple(0.65f, 0.78f, 11f),
        )
        petalPoints.forEach { (fx, fy, r) ->
            val cx = size.width * fx
            val cy = size.height * fy
            drawOval(
                color = petalColor.copy(alpha = 0.16f),
                topLeft = Offset(cx - r, cy - r * 0.55f),
                size = Size(r * 2f, r * 1.1f),
            )
        }
    }
}

@Composable
fun NumberedPillarBadge(
    number: Int,
    backgroundColor: Color = BlushPink,
    contentColor: Color = Color.White,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = backgroundColor,
        modifier = modifier.size(28.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "$number",
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun CircularDaysRing(
    days: Int,
    targetDays: Int,
    ringColor: Color = ForestGreen,
    modifier: Modifier = Modifier,
) {
    val progress = (days.toFloat() / targetDays.coerceAtLeast(1).toFloat()).coerceIn(0.15f, 1f)
    Box(
        modifier = modifier.size(48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 6.5f, cap = StrokeCap.Round)
            val pad = 5f
            val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
            drawArc(
                color = ringColor.copy(alpha = 0.16f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = arcSize,
                style = stroke,
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = arcSize,
                style = stroke,
            )
        }
        Text(
            text = "$days",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun QuickReplyChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedBg: Color = ForestGreen,
    selectedFg: Color = Color.White,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) selectedBg else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) selectedBg else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) selectedFg else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
        )
    }
}

@Composable
fun KpiMetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentBg: Color,
    accentTint: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    GlowCard(
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
        ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(accentBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentTint,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentTint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun WeeklyBookingsBarChart(
    labels: List<String>,
    values: List<Int>,
    modifier: Modifier = Modifier,
) {
    var selectedIdx by remember { mutableIntStateOf(values.indices.lastOrNull() ?: 0) }
    val maxVal = (values.maxOrNull() ?: 1).coerceAtLeast(1)

    GlowCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Weekly Bookings", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Tap any day to inspect slot volume",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusPill(
                    text = "${labels.getOrElse(selectedIdx) { "" }}: ${values.getOrElse(selectedIdx) { 0 }} bookings",
                    backgroundColor = ForestGreenContainer,
                    contentColor = ForestGreen,
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                labels.forEachIndexed { idx, label ->
                    val v = values.getOrElse(idx) { 0 }
                    val ratio = (v.toFloat() / maxVal.toFloat()).coerceIn(0.12f, 1f)
                    val isSelected = idx == selectedIdx
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedIdx = idx },
                    ) {
                        Text(
                            text = "$v",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height((86 * ratio).dp)
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                .background(
                                    if (isSelected) {
                                        Brush.verticalGradient(listOf(ForestGreen, Color(0xFF33785E)))
                                    } else {
                                        Brush.verticalGradient(listOf(BlushPink.copy(alpha = 0.72f), BlushContainer))
                                    },
                                ),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyRevenueLineChart(
    months: List<String>,
    revenuesInK: List<Float>,
    modifier: Modifier = Modifier,
) {
    val maxRev = (revenuesInK.maxOrNull() ?: 10f).coerceAtLeast(1f)
    GlowCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Monthly Revenue Trend", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Steady growth across facials & bridal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusPill(
                    text = "₹${"%.1f".format(revenuesInK.lastOrNull() ?: 0f)}k",
                    backgroundColor = BlushContainer,
                    contentColor = BlushPink,
                )
            }
            Spacer(Modifier.height(14.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
            ) {
                if (revenuesInK.size < 2) return@Canvas
                val stepX = size.width / (revenuesInK.size - 1)
                val topPad = 14f
                val bottomPad = 12f
                val usableHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                val points = revenuesInK.mapIndexed { idx, value ->
                    val x = idx * stepX
                    val y = topPad + usableHeight * (1f - (value / maxRev).coerceIn(0f, 1f))
                    Offset(x, y)
                }

                // Grid lines
                for (i in 0..2) {
                    val gy = topPad + usableHeight * (i / 2f)
                    drawLine(
                        color = WarmSand,
                        start = Offset(0f, gy),
                        end = Offset(size.width, gy),
                        strokeWidth = 2f,
                    )
                }

                val fillPath = Path().apply {
                    moveTo(points.first().x, size.height - bottomPad)
                    points.forEach { lineTo(it.x, it.y) }
                    lineTo(points.last().x, size.height - bottomPad)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(ForestGreen.copy(alpha = 0.25f), Color.Transparent),
                    ),
                )

                val linePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        val prev = points[i - 1]
                        val curr = points[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }
                drawPath(
                    path = linePath,
                    color = ForestGreen,
                    style = Stroke(width = 6f, cap = StrokeCap.Round),
                )

                points.forEachIndexed { idx, pt ->
                    val isLast = idx == points.lastIndex
                    drawCircle(
                        color = if (isLast) BlushPink else ForestGreen,
                        radius = if (isLast) 9f else 6f,
                        center = pt,
                    )
                    drawCircle(color = Color.White, radius = 3.5f, center = pt)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                months.forEach { m ->
                    Text(m, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun CustomerSplitDonutCard(
    returningCount: Int,
    newCount: Int,
    inactiveCount: Int,
    modifier: Modifier = Modifier,
) {
    val total = (returningCount + newCount + inactiveCount).coerceAtLeast(1)
    val returningSweep = 360f * returningCount / total
    val newSweep = 360f * newCount / total
    val inactiveSweep = 360f - returningSweep - newSweep

    GlowCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("New vs Returning Customers", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Box(
                    modifier = Modifier.size(106.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = Stroke(width = 24f, cap = StrokeCap.Butt)
                        val pad = 14f
                        val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
                        val topLeft = Offset(pad, pad)
                        drawArc(ForestGreen, -90f, returningSweep, false, topLeft, arcSize, style = stroke)
                        drawArc(BlushPink, -90f + returningSweep, newSweep, false, topLeft, arcSize, style = stroke)
                        drawArc(ChampagneGold, -90f + returningSweep + newSweep, inactiveSweep, false, topLeft, arcSize, style = stroke)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${(returningCount * 100) / total}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = ForestGreen,
                        )
                        Text(
                            text = "Repeat",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LegendDotRow("Returning & VIP", returningCount, ForestGreen)
                    LegendDotRow("New Guests", newCount, BlushPink)
                    LegendDotRow("Win-Back Needed", inactiveCount, ChampagneGold)
                }
            }
        }
    }
}

@Composable
private fun LegendDotRow(label: String, count: Int, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
        Text(
            text = "$count",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun PopularServicesCard(
    services: List<Pair<String, Long>>,
    modifier: Modifier = Modifier,
) {
    val maxCount = (services.maxOfOrNull { it.second } ?: 1L).coerceAtLeast(1L)
    GlowCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Most Popular Services", style = MaterialTheme.typography.titleMedium)
            services.take(5).forEachIndexed { idx, (name, count) ->
                val fraction = (count.toFloat() / maxCount.toFloat()).coerceIn(0.1f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "$count bookings",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForestGreen,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(WarmSand),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(if (idx == 0) ForestGreen else BlushPink),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ParlourGoogleMapsCard(
    parlourName: String,
    address: String,
    city: String,
    latitude: Double,
    longitude: Double,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val fullAddress = listOf(address, city).filter { it.isNotBlank() }.joinToString(", ")

    GlowCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Default.Map, contentDescription = null, tint = ForestGreen)
                    Text("Google Maps Salon Pin", style = MaterialTheme.typography.titleMedium)
                }
                StatusPill("Maps Ready", StatusEmeraldBg, StatusEmerald)
            }

            // Styled Map Preview Canvas with road grid and parlour location pin
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFEAF3EC)),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Stylized map blocks & avenues
                    drawRoundRect(
                        color = Color(0xFFDCEBE0),
                        topLeft = Offset(18f, 18f),
                        size = Size(size.width * 0.34f, size.height * 0.42f),
                        cornerRadius = CornerRadius(12f, 12f),
                    )
                    drawRoundRect(
                        color = Color(0xFFF6E7EB),
                        topLeft = Offset(size.width * 0.62f, 22f),
                        size = Size(size.width * 0.32f, size.height * 0.50f),
                        cornerRadius = CornerRadius(12f, 12f),
                    )
                    // Roads
                    drawLine(Color.White, Offset(0f, size.height * 0.55f), Offset(size.width, size.height * 0.35f), strokeWidth = 14f)
                    drawLine(Color.White, Offset(size.width * 0.48f, 0f), Offset(size.width * 0.55f, size.height), strokeWidth = 12f)
                    drawLine(Color(0xFFFDF2D6), Offset(0f, size.height * 0.80f), Offset(size.width, size.height * 0.72f), strokeWidth = 9f)
                    // Pulse ring around salon pin
                    val center = Offset(size.width * 0.51f, size.height * 0.46f)
                    drawCircle(BlushPink.copy(alpha = 0.22f), radius = 38f, center = center)
                    drawCircle(ForestGreen.copy(alpha = 0.16f), radius = 22f, center = center)
                }
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ForestGreen,
                        shadowElevation = 6.dp,
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Parlour location pin",
                            tint = BlushContainer,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(24.dp),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.94f),
                        shadowElevation = 2.dp,
                    ) {
                        Text(
                            text = parlourName.ifBlank { "Glow Beauty Parlour" },
                            style = MaterialTheme.typography.labelSmall,
                            color = ForestGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            Text(
                text = "$fullAddress (${"%.4f".format(latitude)}, ${"%.4f".format(longitude)})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        val uri = Uri.parse("geo:$latitude,$longitude?q=${Uri.encode("$parlourName, $fullAddress")}")
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Open Google Maps")
                }
                OutlinedButton(
                    onClick = {
                        val mapsLink = "https://www.google.com/maps/search/?api=1&query=${Uri.encode("$parlourName, $fullAddress")}"
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Visit $parlourName! Directions on Google Maps: $mapsLink")
                        }
                        runCatching { context.startActivity(Intent.createChooser(shareIntent, "Share Salon Pin")) }
                    },
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share salon location", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
