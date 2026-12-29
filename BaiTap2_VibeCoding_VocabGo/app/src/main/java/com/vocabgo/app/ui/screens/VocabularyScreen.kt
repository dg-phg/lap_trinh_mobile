package com.vocabgo.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vocabgo.app.data.local.entity.TopicWithCount
import com.vocabgo.app.data.local.entity.Vocabulary
import com.vocabgo.app.data.local.entity.VocabularyWithProgress
import com.vocabgo.app.ui.components.EmptyStateView
import com.vocabgo.app.ui.components.HskBadge
import com.vocabgo.app.ui.components.PronounceControls
import com.vocabgo.app.ui.theme.PastelCoral
import com.vocabgo.app.ui.theme.PastelMint
import com.vocabgo.app.viewmodel.VocabularyUiState

@Composable
fun VocabularyScreen(
    state: VocabularyUiState,
    isSpeaking: Boolean,
    onSearchChange: (String) -> Unit,
    onSelectHsk: (Int?) -> Unit,
    onSelectTopic: (Long?) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onClearFilters: () -> Unit,
    onSaveVocabulary: (Vocabulary) -> Unit,
    onDeleteVocabulary: (Vocabulary) -> Unit,
    onToggleFavorite: (Vocabulary) -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeak: () -> Unit,
    onPinWordToWidget: (Vocabulary) -> Unit,
    onOpenTopics: () -> Unit,
    onOpenQuiz: () -> Unit
) {
    var detailItem by remember { mutableStateOf<VocabularyWithProgress?>(null) }
    var editingVocab by remember { mutableStateOf<Vocabulary?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingVocab = null
                    showAddDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Thêm từ mới")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Kho từ vựng",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Hiển thị ${state.items.size}/${state.totalCount} từ tiếng Trung",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onOpenTopics) {
                        Icon(Icons.Rounded.Folder, contentDescription = "Quản lý chủ đề")
                    }
                    IconButton(onClick = onOpenQuiz) {
                        Icon(Icons.Rounded.Quiz, contentDescription = "Kiểm tra từ vựng")
                    }
                }
            }

            // Ô tìm kiếm
            OutlinedTextField(
                value = state.filter.query,
                onValueChange = onSearchChange,
                placeholder = { Text("Tìm chữ Hán, Pinyin hoặc nghĩa Việt...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.filter.query.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Xóa tìm kiếm")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Bộ lọc HSK + Yêu thích
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = state.filter.favoritesOnly,
                        onClick = onToggleFavoritesOnly,
                        label = { Text("Yêu thích") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (state.filter.favoritesOnly) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
                item {
                    FilterChip(
                        selected = state.filter.selectedHsk == null,
                        onClick = { onSelectHsk(null) },
                        label = { Text("Tất cả HSK") }
                    )
                }
                items((1..6).toList()) { level ->
                    FilterChip(
                        selected = state.filter.selectedHsk == level,
                        onClick = { onSelectHsk(if (state.filter.selectedHsk == level) null else level) },
                        label = { Text("HSK $level") }
                    )
                }
            }

            // Bộ lọc chủ đề
            if (state.topics.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = state.filter.selectedTopicId == null,
                            onClick = { onSelectTopic(null) },
                            label = { Text("Tất cả chủ đề") }
                        )
                    }
                    items(state.topics, key = { it.topic.topicId }) { item ->
                        FilterChip(
                            selected = state.filter.selectedTopicId == item.topic.topicId,
                            onClick = {
                                onSelectTopic(
                                    if (state.filter.selectedTopicId == item.topic.topicId) null
                                    else item.topic.topicId
                                )
                            },
                            label = { Text("${item.topic.topicName} (${item.wordCount})") }
                        )
                    }
                }
            }

            // Danh sách từ vựng
            if (state.items.isEmpty()) {
                EmptyStateView(
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    title = "Không tìm thấy từ vựng",
                    description = "Hãy thử thay đổi từ khóa tìm kiếm, bộ lọc hoặc thêm từ tiếng Trung mới vào bộ sưu tập của bạn.",
                    actionLabel = "Xóa bộ lọc",
                    onAction = onClearFilters,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.items, key = { it.vocabulary.vocabularyId }) { item ->
                        VocabularyCardItem(
                            item = item,
                            isSpeaking = isSpeaking,
                            onClick = { detailItem = item },
                            onSpeak = { onSpeak(item.vocabulary.chineseWord) },
                            onStopSpeak = onStopSpeak,
                            onToggleFavorite = { onToggleFavorite(item.vocabulary) }
                        )
                    }
                }
            }
        }
    }

    // Dialog xem chi tiết từ vựng
    detailItem?.let { item ->
        VocabularyDetailDialog(
            item = item,
            isSpeaking = isSpeaking,
            onDismiss = { detailItem = null },
            onSpeak = onSpeak,
            onStopSpeak = onStopSpeak,
            onPinToWidget = {
                onPinWordToWidget(item.vocabulary)
            },
            onEdit = {
                detailItem = null
                editingVocab = item.vocabulary
                showAddDialog = true
            },
            onDelete = {
                detailItem = null
                onDeleteVocabulary(item.vocabulary)
            }
        )
    }

    // Dialog Thêm / Sửa từ vựng
    if (showAddDialog) {
        VocabularyEditorDialog(
            initial = editingVocab,
            topics = state.topics,
            onDismiss = { showAddDialog = false },
            onSave = { saved ->
                showAddDialog = false
                onSaveVocabulary(saved)
            }
        )
    }
}

@Composable
private fun VocabularyCardItem(
    item: VocabularyWithProgress,
    isSpeaking: Boolean,
    onClick: () -> Unit,
    onSpeak: () -> Unit,
    onStopSpeak: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val v = item.vocabulary
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = v.chineseWord,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    HskBadge(level = v.hskLevel)
                    if (item.isMastered) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = PastelMint.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "Đã nhớ",
                                style = MaterialTheme.typography.labelMedium,
                                color = PastelMint,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = v.pinyin,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = v.vietnameseMeaning,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = listOfNotNull(item.topicName, v.wordType.takeIf { it.isNotBlank() }).joinToString(" • "),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (v.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Yêu thích",
                        tint = if (v.isFavorite) PastelCoral else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PronounceControls(
                    isSpeaking = isSpeaking,
                    onSpeak = onSpeak,
                    onStop = onStopSpeak
                )
            }
        }
    }
}

@Composable
private fun VocabularyDetailDialog(
    item: VocabularyWithProgress,
    isSpeaking: Boolean,
    onDismiss: () -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeak: () -> Unit,
    onPinToWidget: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val v = item.vocabulary
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(v.chineseWord, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text(v.pinyin, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
                PronounceControls(
                    isSpeaking = isSpeaking,
                    onSpeak = { onSpeak(v.chineseWord) },
                    onStop = onStopSpeak
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HskBadge(level = v.hskLevel)
                    if (!item.topicName.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = item.topicName,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Text("Nghĩa tiếng Việt: ${v.vietnameseMeaning}", fontWeight = FontWeight.SemiBold)
                if (v.wordType.isNotBlank()) {
                    Text("Từ loại: ${v.wordType}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (v.exampleChinese.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Câu ví dụ", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                TextButton(onClick = { onSpeak(v.exampleChinese) }) {
                                    Text("Nghe câu")
                                }
                            }
                            Text(v.exampleChinese, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                            if (v.examplePinyin.isNotBlank()) {
                                Text(v.examplePinyin, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (v.exampleVietnamese.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(v.exampleVietnamese, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = onPinToWidget,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.PushPin, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ghim từ này ra màn hình chính")
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Xóa", color = MaterialTheme.colorScheme.error)
                }
                OutlinedButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Sửa")
                }
                Button(onClick = onDismiss) {
                    Text("Đóng")
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VocabularyEditorDialog(
    initial: Vocabulary?,
    topics: List<TopicWithCount>,
    onDismiss: () -> Unit,
    onSave: (Vocabulary) -> Unit
) {
    var chineseWord by remember { mutableStateOf(initial?.chineseWord ?: "") }
    var pinyin by remember { mutableStateOf(initial?.pinyin ?: "") }
    var meaning by remember { mutableStateOf(initial?.vietnameseMeaning ?: "") }
    var wordType by remember { mutableStateOf(initial?.wordType ?: "Danh từ") }
    var exampleZh by remember { mutableStateOf(initial?.exampleChinese ?: "") }
    var examplePinyin by remember { mutableStateOf(initial?.examplePinyin ?: "") }
    var exampleVi by remember { mutableStateOf(initial?.exampleVietnamese ?: "") }
    var hskLevel by remember { mutableIntStateOf(initial?.hskLevel ?: 1) }
    var selectedTopicId by remember { mutableStateOf(initial?.topicId ?: topics.firstOrNull()?.topic?.topicId) }
    var topicMenuExpanded by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val selectedTopicName = topics.firstOrNull { it.topic.topicId == selectedTopicId }?.topic?.topicName ?: "Chưa chọn"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initial == null) "Thêm từ vựng mới" else "Chỉnh sửa từ vựng")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = chineseWord,
                    onValueChange = { chineseWord = it; errorText = null },
                    label = { Text("Chữ Hán *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pinyin,
                    onValueChange = { pinyin = it; errorText = null },
                    label = { Text("Pinyin có dấu thanh *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = meaning,
                    onValueChange = { meaning = it; errorText = null },
                    label = { Text("Nghĩa tiếng Việt *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = wordType,
                    onValueChange = { wordType = it },
                    label = { Text("Từ loại (VD: Động từ, Danh từ)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Cấp độ HSK", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items((1..6).toList()) { lvl ->
                        FilterChip(
                            selected = hskLevel == lvl,
                            onClick = { hskLevel = lvl },
                            label = { Text("HSK $lvl") }
                        )
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = topicMenuExpanded,
                    onExpandedChange = { topicMenuExpanded = !topicMenuExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedTopicName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Chủ đề") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = topicMenuExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = topicMenuExpanded,
                        onDismissRequest = { topicMenuExpanded = false }
                    ) {
                        topics.forEach { t ->
                            DropdownMenuItem(
                                text = { Text(t.topic.topicName) },
                                onClick = {
                                    selectedTopicId = t.topic.topicId
                                    topicMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = exampleZh,
                    onValueChange = { exampleZh = it },
                    label = { Text("Câu ví dụ tiếng Trung") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = examplePinyin,
                    onValueChange = { examplePinyin = it },
                    label = { Text("Pinyin câu ví dụ") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = exampleVi,
                    onValueChange = { exampleVi = it },
                    label = { Text("Nghĩa tiếng Việt câu ví dụ") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (chineseWord.isBlank() || pinyin.isBlank() || meaning.isBlank()) {
                        errorText = "Vui lòng nhập đầy đủ Chữ Hán, Pinyin và Nghĩa tiếng Việt."
                        return@Button
                    }
                    onSave(
                        Vocabulary(
                            vocabularyId = initial?.vocabularyId ?: 0L,
                            chineseWord = chineseWord.trim(),
                            pinyin = pinyin.trim(),
                            vietnameseMeaning = meaning.trim(),
                            wordType = wordType.trim().ifBlank { "Từ vựng" },
                            exampleChinese = exampleZh.trim(),
                            examplePinyin = examplePinyin.trim(),
                            exampleVietnamese = exampleVi.trim(),
                            hskLevel = hskLevel,
                            topicId = selectedTopicId,
                            isFavorite = initial?.isFavorite ?: false,
                            createdAt = initial?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                }
            ) {
                Text("Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}
