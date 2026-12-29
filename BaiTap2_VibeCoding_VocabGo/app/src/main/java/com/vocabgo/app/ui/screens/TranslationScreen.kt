package com.vocabgo.app.ui.screens

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vocabgo.app.data.local.database.SampleData
import com.vocabgo.app.data.local.entity.Vocabulary
import com.vocabgo.app.translation.TranslationDirection
import com.vocabgo.app.translation.TranslationMode
import com.vocabgo.app.ui.components.HskBadge
import com.vocabgo.app.ui.components.PronounceControls
import com.vocabgo.app.viewmodel.TranslationUiState

@Composable
fun TranslationScreen(
    state: TranslationUiState,
    savedCount: Int,
    isSpeaking: Boolean,
    onInputChange: (String) -> Unit,
    onClearInput: () -> Unit,
    onPickSuggestion: (Vocabulary) -> Unit,
    onSwapDirection: () -> Unit,
    onSelectMode: (TranslationMode) -> Unit,
    onTranslate: () -> Unit,
    onPickSample: (String, TranslationDirection) -> Unit,
    onToggleAnalysis: () -> Unit,
    onSaveSentence: () -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeak: () -> Unit,
    onCopied: () -> Unit,
    onVoiceError: (String) -> Unit,
    onOpenSavedSentences: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var isListeningInline by remember { mutableStateOf(false) }
    var inlineRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            try {
                inlineRecognizer?.destroy()
            } catch (_: Exception) {
            }
            inlineRecognizer = null
        }
    }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()?.trim()
            if (!spoken.isNullOrEmpty()) {
                onPickSample(spoken, state.direction)
            }
        }
    }

    val startInlineRecognizer: () -> Unit = {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onVoiceError("Hãy cài ứng dụng 'Google' hoặc 'Speech Recognition & Synthesis from Google' trên CH Play để dùng giọng nói.")
        } else {
            val localeTag = if (state.direction == TranslationDirection.ZH_TO_VI) "zh-CN" else "vi-VN"
            try {
                inlineRecognizer?.destroy()
                val sr = SpeechRecognizer.createSpeechRecognizer(context)
                inlineRecognizer = sr
                sr.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) { isListeningInline = true }
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() { isListeningInline = false }
                    override fun onError(error: Int) {
                        isListeningInline = false
                        onVoiceError("Không nhận diện được giọng nói. Hãy thử nói lại gần micro hơn.")
                    }
                    override fun onResults(results: Bundle?) {
                        isListeningInline = false
                        val spoken = results
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            ?.trim()
                        if (!spoken.isNullOrEmpty()) {
                            onPickSample(spoken, state.direction)
                        }
                    }
                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
                }
                isListeningInline = true
                sr.startListening(intent)
            } catch (_: Exception) {
                isListeningInline = false
                onVoiceError("Hãy cài 'Google' trên CH Play và bật quyền Micro để dùng nhập giọng nói.")
            }
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startInlineRecognizer()
        } else {
            onVoiceError("Vui lòng cấp quyền Micro (RECORD_AUDIO) để nhập bằng giọng nói.")
        }
    }

    val startVoiceInput: () -> Unit = {
        if (isListeningInline) {
            try {
                inlineRecognizer?.stopListening()
            } catch (_: Exception) {
            }
            isListeningInline = false
        } else {
            val localeTag = if (state.direction == TranslationDirection.ZH_TO_VI) "zh-CN" else "vi-VN"
            val prompt = if (state.direction == TranslationDirection.ZH_TO_VI) {
                "Hãy nói câu tiếng Trung Giản thể..."
            } else {
                "Hãy nói câu tiếng Việt..."
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
                putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
            }
            try {
                voiceLauncher.launch(intent)
            } catch (_: ActivityNotFoundException) {
                // Fallback: dùng SpeechRecognizer trực tiếp trong app nếu máy không có Google popup
                val hasAudioPerm = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                if (hasAudioPerm) {
                    startInlineRecognizer()
                } else {
                    audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "DỊCH THUẬT & PHÂN TÍCH CÂU",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tra từ Hán/Pinyin/Việt & dịch câu linh hoạt",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(
                onClick = onOpenSavedSentences,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Rounded.Bookmarks, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Đã lưu ($savedCount)")
            }
        }

        // 2 chế độ dịch hoạt động sẵn sàng (chỉ hiện Gemini AI nếu người dùng thực sự đã cấu hình API key)
        val visibleModes = TranslationMode.entries.filter { mode ->
            mode != TranslationMode.GEMINI_AI || state.isGeminiConfigured
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(visibleModes) { mode ->
                FilterChip(
                    selected = state.mode == mode,
                    onClick = { onSelectMode(mode) },
                    label = {
                        val label = when (mode) {
                            TranslationMode.SMART_ONLINE -> "Dịch nhanh (Online)"
                            TranslationMode.OFFLINE_DEMO -> "Từ điển Offline"
                            TranslationMode.GEMINI_AI -> "Gemini AI"
                        }
                        Text(label)
                    }
                )
            }
        }

        // Khu vực chọn ngôn ngữ nguồn / đích + nút đảo chiều
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = state.direction.sourceLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }

                IconButton(onClick = onSwapDirection) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = "Đảo chiều ngôn ngữ",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = state.direction.targetLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Ô nhập nội dung + nút Dán / Xóa / Dịch
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = state.inputText,
                    onValueChange = onInputChange,
                    placeholder = {
                        Text(
                            if (state.direction == TranslationDirection.ZH_TO_VI)
                                "Nhập chữ Hán, Pinyin hoặc câu bất kỳ..."
                            else
                                "Nhập từ hoặc câu tiếng Việt bất kỳ..."
                        )
                    },
                    trailingIcon = {
                        if (state.inputText.isNotEmpty()) {
                            IconButton(onClick = onClearInput) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Xóa nội dung")
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    clipboard.getText()?.text?.let { pasted ->
                                        if (pasted.isNotBlank()) onInputChange(pasted)
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.ContentPaste, contentDescription = "Dán từ bộ nhớ tạm")
                            }
                        }
                    },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Gợi ý từ điển tức thì kiểu Hanzii Dict khi người dùng đang gõ
                if (state.liveSuggestions.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            state.liveSuggestions.forEachIndexed { idx, vocab ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onPickSuggestion(vocab) }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${vocab.chineseWord}  (${vocab.pinyin})",
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = vocab.vietnameseMeaning,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                    HskBadge(level = vocab.hskLevel)
                                }
                                if (idx < state.liveSuggestions.lastIndex) {
                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = startVoiceInput,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Nhập bằng giọng nói",
                            tint = if (isListeningInline) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isListeningInline) "Đang nghe..." else "Nói")
                    }

                    Button(
                        onClick = onTranslate,
                        enabled = !state.isLoading,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Đang dịch & phân tích...")
                        } else {
                            Icon(Icons.Rounded.Translate, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Dịch & Phân tích", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Gợi ý câu mẫu nhanh
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Câu mẫu thử nhanh:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SampleData.sampleSentences.take(6)) { sample ->
                    val label = if (state.direction == TranslationDirection.ZH_TO_VI) {
                        sample.chineseSentence
                    } else {
                        sample.vietnameseTranslation
                    }
                    SuggestionChip(
                        onClick = { onPickSample(label, state.direction) },
                        label = { Text(label, maxLines = 1) }
                    )
                }
            }
        }

        // Thông báo lỗi nếu có
        if (state.errorMessage != null) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Text(
                    text = state.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        // Khu vực hiển thị kết quả dịch
        state.resultAnalysis?.let { analysis ->
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Text(
                                text = state.providerLabel ?: "Kết quả dịch",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                maxLines = 1
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        PronounceControls(
                            isSpeaking = isSpeaking,
                            onSpeak = { onSpeak(analysis.chineseSentence) },
                            onStop = onStopSpeak
                        )
                    }

                    Text(
                        text = analysis.chineseSentence,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (analysis.pinyin.isNotBlank()) {
                        Text(
                            text = analysis.pinyin,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    HorizontalDivider()
                    Text(
                        text = "Bản dịch tiếng Việt:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = analysis.vietnameseTranslation,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val textToCopy = "${analysis.chineseSentence}\n${analysis.pinyin}\n${analysis.vietnameseTranslation}"
                                clipboard.setText(AnnotatedString(textToCopy))
                                onCopied()
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Chép")
                        }

                        OutlinedButton(
                            onClick = onSaveSentence,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = if (state.isSavedCurrent) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (state.isSavedCurrent) "Đã lưu" else "Lưu câu")
                        }

                        Button(
                            onClick = onToggleAnalysis,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (state.showAnalysisPanel) "Ẩn phân tích" else "Phân tích câu")
                        }
                    }
                }
            }

            // Khu vực Phân tích câu chi tiết
            if (state.showAnalysisPanel) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Phân tích từ vựng & ngữ pháp",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (analysis.words.isNotEmpty()) {
                            Text(
                                text = "Từ vựng trong câu (chạm loa để nghe):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            analysis.words.forEach { token ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (token.pinyin.isNotBlank()) "${token.word}  •  ${token.pinyin}" else token.word,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = buildString {
                                                    append(token.meaning)
                                                    if (token.wordType.isNotBlank()) append(" (${token.wordType})")
                                                },
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onSpeak(token.word) }) {
                                            Icon(
                                                Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = "Nghe phát âm từ",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (analysis.grammarExplanation.isNotBlank()) {
                            HorizontalDivider()
                            Text(
                                text = "Cấu trúc ngữ pháp:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = analysis.grammarExplanation,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        if (analysis.similarExample.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Ví dụ tương tự:",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = analysis.similarExample,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
