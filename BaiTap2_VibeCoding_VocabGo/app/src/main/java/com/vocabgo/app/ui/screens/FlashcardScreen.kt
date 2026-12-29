package com.vocabgo.app.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vocabgo.app.data.local.entity.VocabularyWithProgress
import com.vocabgo.app.ui.components.EmptyStateView
import com.vocabgo.app.ui.components.HskBadge
import com.vocabgo.app.ui.components.PronounceControls
import com.vocabgo.app.ui.theme.PastelCoral
import com.vocabgo.app.ui.theme.PastelMint
import com.vocabgo.app.viewmodel.FlashcardFilterMode
import com.vocabgo.app.viewmodel.FlashcardUiState

@Composable
fun FlashcardScreen(
    state: FlashcardUiState,
    isSpeaking: Boolean,
    onFlip: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onShuffle: () -> Unit,
    onMarkRemembered: () -> Unit,
    onMarkForgot: () -> Unit,
    onSelectFilterMode: (FlashcardFilterMode) -> Unit,
    onSelectTopic: (Long?) -> Unit,
    onSelectHsk: (Int?) -> Unit,
    onRestart: () -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeak: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Shuffle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Học bằng Flashcard",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                val progressText = if (state.cards.isEmpty()) "0/0 từ"
                else "${state.currentIndex + 1}/${state.cards.size} từ"
                Text(
                    text = "Tiến độ: $progressText",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            IconButton(onClick = onShuffle) {
                Icon(Icons.Rounded.Shuffle, contentDescription = "Xáo trộn thẻ")
            }
        }

        // Thanh lọc chế độ + HSK
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(FlashcardFilterMode.entries) { mode ->
                FilterChip(
                    selected = state.filterMode == mode,
                    onClick = { onSelectFilterMode(mode) },
                    label = { Text(mode.label) }
                )
            }
            items((1..6).toList()) { lvl ->
                FilterChip(
                    selected = state.selectedHsk == lvl,
                    onClick = { onSelectHsk(if (state.selectedHsk == lvl) null else lvl) },
                    label = { Text("HSK $lvl") }
                )
            }
        }

        // Lọc theo chủ đề
        if (state.topics.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = state.selectedTopicId == null,
                        onClick = { onSelectTopic(null) },
                        label = { Text("Mọi chủ đề") }
                    )
                }
                items(state.topics, key = { it.topic.topicId }) { t ->
                    FilterChip(
                        selected = state.selectedTopicId == t.topic.topicId,
                        onClick = {
                            onSelectTopic(if (state.selectedTopicId == t.topic.topicId) null else t.topic.topicId)
                        },
                        label = { Text(t.topic.topicName) }
                    )
                }
            }
        }

        if (state.cards.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.Style,
                title = "Không có thẻ Flashcard nào",
                description = "Không có từ vựng nào khớp bộ lọc hiện tại. Hãy chọn 'Tất cả từ' hoặc thêm từ vựng mới.",
                actionLabel = "Xem tất cả từ",
                onAction = {
                    onSelectTopic(null)
                    onSelectHsk(null)
                    onSelectFilterMode(FlashcardFilterMode.ALL)
                }
            )
            return@Column
        }

        // Thanh tiến độ
        val ratio = ((state.currentIndex + 1).toFloat() / state.cards.size.toFloat()).coerceIn(0f, 1f)
        LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(6.dp)),
            strokeCap = StrokeCap.Round
        )

        if (state.sessionCompleted) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = PastelMint,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "Hoàn thành phiên Flashcard!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Đã nhớ: ${state.sessionRemembered} từ  •  Chưa nhớ: ${state.sessionForgot} từ",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Các từ chưa nhớ sẽ được ưu tiên hiển thị đầu tiên trong lượt ôn tập tiếp theo.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onRestart,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Ôn tập lại ngay")
                    }
                }
            }
            return@Column
        }

        val card = state.currentCard ?: return@Column

        // Thẻ Flashcard 3D lật mượt
        FlippableFlashcard(
            item = card,
            isFlipped = state.isFlipped,
            isSpeaking = isSpeaking,
            onFlip = onFlip,
            onSpeak = onSpeak,
            onStopSpeak = onStopSpeak
        )

        // Nút điều hướng Trước / Lật thẻ / Tiếp
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onPrevious,
                enabled = state.currentIndex > 0,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Trước")
            }

            OutlinedButton(
                onClick = onFlip,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Flip, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Lật thẻ")
            }

            OutlinedButton(
                onClick = onNext,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Tiếp")
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }

        // Nút đánh giá Đã nhớ / Chưa nhớ (lưu Room Database)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onMarkForgot,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PastelCoral,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Icon(Icons.Rounded.Close, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Chưa nhớ", fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onMarkRemembered,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PastelMint,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Đã nhớ", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FlippableFlashcard(
    item: VocabularyWithProgress,
    isFlipped: Boolean,
    isSpeaking: Boolean,
    onFlip: () -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeak: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "flashcard_flip"
    )
    val v = item.vocabulary

    Card(
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clickable(onClick = onFlip)
    ) {
        if (rotation <= 90f) {
            // Mặt trước
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(22.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HskBadge(level = v.hskLevel)
                    PronounceControls(
                        isSpeaking = isSpeaking,
                        onSpeak = { onSpeak(v.chineseWord) },
                        onStop = onStopSpeak
                    )
                }

                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = v.chineseWord,
                        fontSize = 58.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Chạm vào thẻ để lật xem nghĩa & ví dụ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                item.topicName?.let { topic ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        Text(
                            text = topic,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        } else {
            // Mặt sau (lật ngược lại 180 độ để chữ hiển thị xuôi)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = v.chineseWord,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = v.pinyin,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    PronounceControls(
                        isSpeaking = isSpeaking,
                        onSpeak = { onSpeak(v.chineseWord) },
                        onStop = onStopSpeak
                    )
                }

                Column {
                    Text(
                        text = v.vietnameseMeaning,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (v.wordType.isNotBlank()) {
                        Text(
                            text = "Từ loại: ${v.wordType}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (v.exampleChinese.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Câu ví dụ",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Nghe câu",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { onSpeak(v.exampleChinese) }
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(v.exampleChinese, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            if (v.examplePinyin.isNotBlank()) {
                                Text(v.examplePinyin, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            if (v.exampleVietnamese.isNotBlank()) {
                                Text(v.exampleVietnamese, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
