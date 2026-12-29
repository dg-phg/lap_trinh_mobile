package com.vocabgo.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vocabgo.app.viewmodel.DailyChartPoint

@Composable
fun WeeklyStudyChart(
    points: List<DailyChartPoint>,
    modifier: Modifier = Modifier
) {
    val barColor = MaterialTheme.colorScheme.primary
    val secondaryBarColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val maxVal = (points.maxOfOrNull { maxOf(it.completedWords, it.targetWords) } ?: 10).coerceAtLeast(5)

    Column(modifier = modifier.fillMaxWidth()) {
        if (points.isEmpty()) {
            Text(
                text = "Chưa có dữ liệu học tập trong tuần.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { pt ->
                Text(
                    text = "${pt.completedWords}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (pt.completedWords > 0) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        ) {
            val count = points.size
            if (count == 0) return@Canvas
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.48f).coerceAtMost(28.dp.toPx())
            val corner = CornerRadius(8.dp.toPx(), 8.dp.toPx())

            points.forEachIndexed { index, point ->
                val left = index * slotWidth + (slotWidth - barWidth) / 2f
                // Nền cột
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = corner
                )
                // Cột giá trị thực tế
                val ratio = (point.completedWords.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                val barHeight = (size.height * ratio).coerceAtLeast(if (point.completedWords > 0) 8.dp.toPx() else 0f)
                if (barHeight > 0f) {
                    val isLast = index == count - 1
                    drawRoundRect(
                        color = if (isLast) barColor else secondaryBarColor,
                        topLeft = Offset(left, size.height - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = corner
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            points.forEachIndexed { index, pt ->
                Text(
                    text = pt.dayLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (index == points.lastIndex) FontWeight.Bold else FontWeight.Normal,
                    color = if (index == points.lastIndex) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
