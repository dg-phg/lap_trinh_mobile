package com.vocabgo.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vocabgo.app.ui.components.WeeklyStudyChart
import com.vocabgo.app.ui.theme.PastelAmber
import com.vocabgo.app.ui.theme.PastelAmberSoft
import com.vocabgo.app.ui.theme.PastelBlue
import com.vocabgo.app.ui.theme.PastelBlueSoft
import com.vocabgo.app.ui.theme.PastelMint
import com.vocabgo.app.ui.theme.PastelMintSoft
import com.vocabgo.app.ui.theme.PastelPurple
import com.vocabgo.app.ui.theme.PastelPurpleSoft
import com.vocabgo.app.viewmodel.DashboardUiState
import com.vocabgo.app.viewmodel.HskLevelStat

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onStartFlashcard: () -> Unit,
    onStartFlashcardByHsk: (Int) -> Unit,
    onStartQuiz: () -> Unit,
    onOpenTranslation: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenTopics: () -> Unit,
    onTopicClick: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header lời chào + mục tiêu ngày
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(PastelPurple, PastelBlue)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Xin chào, ${state.userName}!",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Hôm nay bạn có ${state.dueTodayWords} từ cần ôn tập",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                            Surface(
                                onClick = onOpenStatistics,
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.22f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BarChart,
                                    contentDescription = "Thống kê chi tiết",
                                    tint = Color.White,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Mục tiêu hôm nay",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = "${state.todayCompletedWords}/${state.todayTargetWords} từ (${(state.dailyProgress * 100).toInt()}%)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { state.dailyProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.28f),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }
        }

        // 4 thẻ thống kê thực từ Room Database
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMiniCard(
                        title = "Tổng từ vựng",
                        value = "${state.totalWords}",
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        tint = PastelPurple,
                        bg = PastelPurpleSoft,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniCard(
                        title = "Đã ghi nhớ",
                        value = "${state.masteredWords}",
                        icon = Icons.Rounded.CheckCircle,
                        tint = PastelMint,
                        bg = PastelMintSoft,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMiniCard(
                        title = "Chưa ghi nhớ",
                        value = "${state.unmasteredWords}",
                        icon = Icons.Rounded.AutoAwesome,
                        tint = PastelBlue,
                        bg = PastelBlueSoft,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniCard(
                        title = "Cần ôn hôm nay",
                        value = "${state.dueTodayWords}",
                        icon = Icons.Rounded.Schedule,
                        tint = PastelAmber,
                        bg = PastelAmberSoft,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Chọn trình độ HSK 1 - HSK 6 để học Flashcard ngay (lấy cảm hứng từ giao diện lộ trình cấp độ)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Học Flashcard theo trình độ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Chạm vào từng cấp độ HSK để lật thẻ ngay",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.hskStats.forEach { stat ->
                    HskLevelFlashcardRow(
                        stat = stat,
                        onClick = { onStartFlashcardByHsk(stat.level) }
                    )
                }
            }
        }

        // Các nút hành động nhanh
        item {
            Text(
                text = "Học nhanh ngay bây giờ",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionCard(
                    label = "Flashcard",
                    subtitle = "Lật thẻ nhớ từ",
                    icon = Icons.Rounded.Style,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = onStartFlashcard,
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    label = "Kiểm tra",
                    subtitle = "Trắc nghiệm",
                    icon = Icons.Rounded.Quiz,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = onStartQuiz,
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    label = "Dịch câu",
                    subtitle = "Trung ↔ Việt",
                    icon = Icons.Rounded.Translate,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.tertiary,
                    onClick = onOpenTranslation,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Biểu đồ học tập trong tuần (Compose Canvas)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Biểu đồ học tập 7 ngày",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Số từ đã ôn tập mỗi ngày",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = onOpenStatistics) {
                            Text("Chi tiết")
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    WeeklyStudyChart(points = state.weeklyChart)
                }
            }
        }

        // Danh sách chủ đề đang học
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Chủ đề đang học",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onOpenTopics) {
                    Text("Quản lý")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (state.topics.isEmpty()) {
                Text(
                    text = "Chưa có chủ đề nào.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.topics, key = { it.topic.topicId }) { item ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier
                                .width(152.dp)
                                .clickable { onTopicClick(item.topic.topicId) }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Folder,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = item.topic.topicName,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${item.wordCount} từ vựng",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMiniCard(
    title: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    label: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor.copy(alpha = 0.8f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HskLevelFlashcardRow(
    stat: HskLevelStat,
    onClick: () -> Unit
) {
    val levelSubtitle = when (stat.level) {
        1 -> "Hán ngữ 1 • Giao tiếp sơ cấp"
        2 -> "Hán ngữ 2 • Sinh hoạt hằng ngày"
        3 -> "Hán ngữ 3 • Trung cấp nền tảng"
        4 -> "Hán ngữ 4 • Trung cấp nâng cao"
        5 -> "Hán ngữ 5 • Đọc hiểu & công việc"
        else -> "Hán ngữ 6 • Cao cấp thành thạo"
    }
    val accentBg = when (stat.level) {
        1 -> PastelMintSoft
        2 -> PastelBlueSoft
        3 -> PastelPurpleSoft
        4 -> PastelAmberSoft
        5 -> PastelBlueSoft
        else -> PastelPurpleSoft
    }
    val accentColor = when (stat.level) {
        1 -> PastelMint
        2 -> PastelBlue
        3 -> PastelPurple
        4 -> PastelAmber
        5 -> PastelBlue
        else -> PastelPurple
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "HSK\n${stat.level}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = accentColor
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "HSK ${stat.level} – Hán ngữ ${stat.level}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$levelSubtitle  •  ${stat.masteredWords}/${stat.totalWords} từ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            // Vòng tròn tiến độ học (giống phong cách biểu tượng tiến độ tròn trong ảnh mẫu)
            Box(
                modifier = Modifier.size(42.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                Canvas(modifier = Modifier.size(40.dp)) {
                    drawCircle(color = trackColor)
                    if (stat.progress > 0f) {
                        drawArc(
                            color = PastelMint,
                            startAngle = -90f,
                            sweepAngle = 360f * stat.progress.coerceIn(0f, 1f),
                            useCenter = true
                        )
                    }
                    drawCircle(
                        color = PastelMint.copy(alpha = 0.35f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
                Text(
                    text = "${(stat.progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (stat.progress >= 0.5f) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

