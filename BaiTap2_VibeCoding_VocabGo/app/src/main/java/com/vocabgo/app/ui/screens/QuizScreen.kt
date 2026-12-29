package com.vocabgo.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vocabgo.app.ui.components.PronounceControls
import com.vocabgo.app.ui.theme.PastelCoral
import com.vocabgo.app.ui.theme.PastelCoralSoft
import com.vocabgo.app.ui.theme.PastelMint
import com.vocabgo.app.ui.theme.PastelMintSoft
import com.vocabgo.app.viewmodel.QuizQuestionType
import com.vocabgo.app.viewmodel.QuizUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    state: QuizUiState,
    isSpeaking: Boolean,
    onSelectType: (QuizQuestionType) -> Unit,
    onSelectHskLevel: (Int?) -> Unit,
    onSelectCount: (Int) -> Unit,
    onStart: () -> Unit,
    onSelectAnswer: (String) -> Unit,
    onNext: () -> Unit,
    onRestart: () -> Unit,
    onBackToSetup: () -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeak: () -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kiểm tra từ vựng") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when {
                !state.isStarted -> {
                    // Màn hình thiết lập bài kiểm tra
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Chọn dạng câu hỏi",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            QuizQuestionType.entries.forEach { type ->
                                val selected = state.selectedType == type
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectType(type) }
                                ) {
                                    Text(
                                        text = type.label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Chọn trình độ HSK",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChip(
                                        selected = state.selectedHskLevel == null,
                                        onClick = { onSelectHskLevel(null) },
                                        label = { Text("Trộn lẫn (HSK 1–6)") }
                                    )
                                }
                                items((1..6).toList()) { level ->
                                    FilterChip(
                                        selected = state.selectedHskLevel == level,
                                        onClick = { onSelectHskLevel(level) },
                                        label = { Text("HSK $level") }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Số lượng câu hỏi",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(5, 10, 15, 20).forEach { count ->
                                    FilterChip(
                                        selected = state.questionCount == count,
                                        onClick = { onSelectCount(count) },
                                        label = { Text("$count câu") }
                                    )
                                }
                            }

                            if (state.errorMessage != null) {
                                Text(
                                    text = state.errorMessage,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            Button(
                                onClick = onStart,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("Bắt đầu kiểm tra", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                state.isFinished -> {
                    // Màn hình tổng kết
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "Hoàn thành bài kiểm tra!",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${state.score} điểm",
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Tỷ lệ chính xác: ${state.accuracyPercent}%",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                QuizMetric("Tổng câu", "${state.totalQuestions}")
                                QuizMetric("Câu đúng", "${state.correctCount}")
                                QuizMetric("Câu sai", "${state.incorrectCount}")
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onBackToSetup,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Chọn dạng khác")
                                }
                                Button(
                                    onClick = onRestart,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Làm lại")
                                }
                            }
                        }
                    }

                    if (state.wrongAnswers.isNotEmpty()) {
                        Text(
                            text = "Danh sách câu trả lời sai (${state.wrongAnswers.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        state.wrongAnswers.forEach { wrong ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${wrong.question.vocabulary.chineseWord} (${wrong.question.vocabulary.pinyin})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                    Text(
                                        text = "Bạn chọn: ${wrong.selectedOption}",
                                        color = PastelCoral
                                    )
                                    Text(
                                        text = "Đáp án đúng: ${wrong.question.correctOption} – ${wrong.question.vocabulary.vietnameseMeaning}",
                                        color = PastelMint,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    // Đang làm câu hỏi
                    val q = state.currentQuestion ?: return@Column
                    val progress = (state.currentIndex + 1).toFloat() / state.totalQuestions.coerceAtLeast(1)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Câu ${state.currentIndex + 1}/${state.totalQuestions}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Đúng: ${state.correctCount}",
                            style = MaterialTheme.typography.titleMedium,
                            color = PastelMint,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        strokeCap = StrokeCap.Round
                    )

                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = q.promptTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = q.promptContent,
                                fontSize = if (q.type == QuizQuestionType.FILL_IN_BLANK) 22.sp else 36.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            q.promptSubtext?.let { sub ->
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // 4 phương án trả lời
                    q.options.forEach { option ->
                        val answered = state.selectedOption != null
                        val isSelected = state.selectedOption == option
                        val isCorrectOption = option == q.correctOption

                        val containerColor = when {
                            !answered -> MaterialTheme.colorScheme.surface
                            isCorrectOption -> PastelMintSoft
                            isSelected -> PastelCoralSoft
                            else -> MaterialTheme.colorScheme.surface
                        }
                        val borderColor = when {
                            !answered -> MaterialTheme.colorScheme.outline
                            isCorrectOption -> PastelMint
                            isSelected -> PastelCoral
                            else -> MaterialTheme.colorScheme.outline
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = containerColor,
                            border = BorderStroke(1.5.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !answered) { onSelectAnswer(option) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                if (answered && isCorrectOption) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PastelMint)
                                } else if (answered && isSelected) {
                                    Icon(Icons.Rounded.Close, contentDescription = null, tint = PastelCoral)
                                }
                            }
                        }
                    }

                    // Giải thích đáp án sau khi chọn
                    if (state.selectedOption != null) {
                        val isCorrect = state.selectedOption == q.correctOption
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCorrect) PastelMintSoft else PastelCoralSoft
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isCorrect) "Chính xác!" else "Chưa đúng!",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCorrect) PastelMint else PastelCoral
                                    )
                                    PronounceControls(
                                        isSpeaking = isSpeaking,
                                        onSpeak = { onSpeak(q.vocabulary.chineseWord) },
                                        onStop = onStopSpeak
                                    )
                                }
                                Text(
                                    text = "${q.vocabulary.chineseWord} (${q.vocabulary.pinyin}) – ${q.vocabulary.vietnameseMeaning}",
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (q.vocabulary.exampleChinese.isNotBlank()) {
                                    Text(
                                        text = "Ví dụ: ${q.vocabulary.exampleChinese} (${q.vocabulary.exampleVietnamese})",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = onNext,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Text(
                                text = if (state.currentIndex < state.questions.lastIndex) "Câu tiếp theo" else "Xem kết quả",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
