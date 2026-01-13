package com.example.climbdiary.ui

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import com.example.climbdiary.data.FontOption
import com.example.climbdiary.data.ThemeMode
import com.example.climbdiary.data.UserSettings
import com.example.climbdiary.data.WorkoutEntryEntity
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
private val monthFormatter = DateTimeFormatter.ofPattern("yyyy MMM")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: WorkoutViewModel,
    onAddEntry: () -> Unit,
    onEntryClick: (Long) -> Unit,
    onSettingsClick: () -> Unit
) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val visibleMonth by viewModel.visibleMonth.collectAsState()
    val datesWithEntries by viewModel.datesWithEntries.collectAsState()
    val entries by viewModel.entriesForSelectedDate.collectAsState()
    val settings by viewModel.settings.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddEntry) {
                Text("+")
            }
        },
        topBar = {
            TopAppBar(
                title = { Text("Climb Diary") },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(imageVector = Icons.Filled.Settings, contentDescription = "Settings")
                    }
                    IconButton(onClick = { /* TODO: search */ }) {
                        Icon(imageVector = Icons.Filled.Search, contentDescription = "Search")
                    }
                    IconButton(onClick = { /* TODO: view options */ }) {
                        Icon(imageVector = Icons.Filled.MoreVert, contentDescription = "View options")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            MonthHeader(
                month = visibleMonth,
                onPrevious = viewModel::showPreviousMonth,
                onNext = viewModel::showNextMonth
            )
            Spacer(modifier = Modifier.height(8.dp))
            CalendarGrid(
                month = visibleMonth,
                selectedDate = selectedDate,
                datesWithEntries = datesWithEntries,
                showMarkers = settings.showCalendarMarkers,
                onDateSelected = viewModel::selectDate
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Records on ${selectedDate.format(dateFormatter)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (entries.isEmpty()) {
                Text(
                    text = "No workouts yet. Tap + to add a record.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(entries) { entry ->
                        EntryCard(
                            entry = entry,
                            textStyle = diaryTextStyle(
                                settings = settings,
                                base = MaterialTheme.typography.bodyMedium
                            ),
                            onClick = { onEntryClick(entry.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthHeader(
    month: YearMonth,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        TextButton(onClick = onPrevious) {
            Text("<")
        }
        Text(
            text = month.atDay(1).format(monthFormatter),
            style = MaterialTheme.typography.titleLarge
        )
        TextButton(onClick = onNext) {
            Text(">")
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CalendarGrid(
    month: YearMonth,
    selectedDate: LocalDate,
    datesWithEntries: Set<LocalDate>,
    showMarkers: Boolean,
    onDateSelected: (LocalDate) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DayOfWeek.values().forEach { day ->
                Text(
                    text = day.name.take(3),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        val days = remember(month) { buildCalendarDays(month) }
        val rows = (days.size / 7).coerceAtLeast(1)
        val gridHeight = (rows * 40 + (rows - 1) * 4).dp
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            userScrollEnabled = false,
            modifier = Modifier
                .fillMaxWidth()
                .height(gridHeight)
        ) {
            items(days.size) { index ->
                val day = days[index]
                if (day == null) {
                    Box(modifier = Modifier.size(40.dp))
                } else {
                    val isSelected = day == selectedDate
                    val hasEntry = showMarkers && datesWithEntries.contains(day)
                    CalendarDayCell(
                        date = day,
                        isSelected = isSelected,
                        hasEntry = hasEntry,
                        onClick = { onDateSelected(day) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    date: LocalDate,
    isSelected: Boolean,
    hasEntry: Boolean,
    onClick: () -> Unit
) {
    val background = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }
    Column(
        modifier = Modifier
            .size(40.dp)
            .background(background, MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
        if (hasEntry) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.shapes.small
                    )
            )
        }
    }
}

private fun buildCalendarDays(month: YearMonth): List<LocalDate?> {
    val firstOfMonth = month.atDay(1)
    val firstDayIndex = (firstOfMonth.dayOfWeek.value - DayOfWeek.MONDAY.value + 7) % 7
    val totalDays = month.lengthOfMonth()
    val days = mutableListOf<LocalDate?>()
    repeat(firstDayIndex) { days.add(null) }
    for (day in 1..totalDays) {
        days.add(month.atDay(day))
    }
    val remainder = days.size % 7
    if (remainder != 0) {
        repeat(7 - remainder) { days.add(null) }
    }
    return days
}

@Composable
private fun EntryCard(
    entry: WorkoutEntryEntity,
    textStyle: TextStyle,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = entry.details,
                style = textStyle,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEntryScreen(
    viewModel: WorkoutViewModel,
    onDone: () -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var details by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(LocalDate.now()) }
    var showError by remember { mutableStateOf(false) }
    val settings by viewModel.settings.collectAsState()
    val inputTextStyle = diaryTextStyle(
        settings = settings,
        base = MaterialTheme.typography.bodyLarge
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("Add Workout") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DateRow(
                date = date,
                onPrevious = { date = date.minusDays(1) },
                onNext = { date = date.plusDays(1) }
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Workout title") },
                textStyle = inputTextStyle,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = details,
                onValueChange = { details = it },
                label = { Text("Details (sets, time, notes)") },
                textStyle = inputTextStyle,
                modifier = Modifier.fillMaxWidth(),
                minLines = 4
            )
            if (showError) {
                Text(
                    text = "Title and details are required.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Button(
                onClick = {
                    if (title.isBlank() || details.isBlank()) {
                        showError = true
                    } else {
                        viewModel.addEntry(date, title, details)
                        onDone()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }
        }
    }
}

@Composable
private fun DateRow(
    date: LocalDate,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        TextButton(onClick = onPrevious) {
            Text("Prev")
        }
        Text(
            text = date.format(dateFormatter),
            style = MaterialTheme.typography.titleMedium
        )
        TextButton(onClick = onNext) {
            Text("Next")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    entryId: Long,
    viewModel: WorkoutViewModel,
    onBack: () -> Unit
) {
    val entryState = produceState<WorkoutEntryEntity?>(initialValue = null, entryId) {
        value = viewModel.getEntryById(entryId)
    }
    val settings by viewModel.settings.collectAsState()
    val contentTextStyle = diaryTextStyle(
        settings = settings,
        base = MaterialTheme.typography.bodyLarge
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("Workout Detail") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (entryState.value == null) {
                Text("Loading...")
            } else {
                val entry = entryState.value!!
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = LocalDate.ofEpochDay(entry.dateEpochDay).format(dateFormatter),
                    style = MaterialTheme.typography.bodyMedium
                )
                Divider()
                Text(
                    text = entry.details,
                    style = contentTextStyle
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onBack) {
                    Text("Back")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onNavigateTo: (String) -> Unit
) {
    val items = listOf(
        "앱 소개" to "settings/about",
        "테마 설정" to "settings/theme",
        "글자 스타일" to "settings/text-style",
        "화면 잠금" to "settings/lock",
        "앱 평가하기" to "settings/rate"
    )
    Scaffold(
        topBar = { TopAppBar(title = { Text("설정") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            items.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateTo(item.second) }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.first,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                if (index != items.lastIndex) {
                    Divider()
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onBack) {
                Text("뒤로가기")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSettingsScreen(
    viewModel: WorkoutViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val themeOptions = listOf(
        ThemeMode.SYSTEM to "시스템 설정",
        ThemeMode.LIGHT to "라이트 모드",
        ThemeMode.DARK to "다크 모드"
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("테마 설정") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "테마",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            themeOptions.forEach { (mode, label) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.setThemeMode(mode) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = settings.themeMode == mode,
                        onClick = { viewModel.setThemeMode(mode) }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = label, style = MaterialTheme.typography.bodyLarge)
                }
            }
            Divider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "달력 기록 표시",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "달력에서 기록이 있는 날짜에 표시를 보입니다.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Switch(
                    checked = settings.showCalendarMarkers,
                    onCheckedChange = { enabled ->
                        viewModel.setShowCalendarMarkers(enabled)
                    }
                )
            }
            TextButton(onClick = onBack) {
                Text("뒤로가기")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextStyleSettingsScreen(
    viewModel: WorkoutViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val context = LocalContext.current
    val sizeRange = 14f..20f
    var sizeValue by remember(settings.textSizeSp) { mutableStateOf(settings.textSizeSp) }
    val fontOptions = listOf(
        FontOption.SYSTEM to "기본",
        FontOption.SANS_SERIF to "산세리프",
        FontOption.SERIF to "세리프",
        FontOption.MONOSPACE to "고정폭",
        FontOption.CURSIVE to "필기체"
    )
    val customFontLabel = settings.customFontUri?.let { "커스텀 폰트 사용" } ?: "커스텀 폰트 (추가 필요)"
    val currentFontLabel = when (settings.fontOption) {
        FontOption.SYSTEM -> "기본"
        FontOption.SANS_SERIF -> "산세리프"
        FontOption.SERIF -> "세리프"
        FontOption.MONOSPACE -> "고정폭"
        FontOption.CURSIVE -> "필기체"
        FontOption.CUSTOM -> customFontLabel
    }
    var isFontMenuExpanded by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.setCustomFontUri(uri.toString())
            viewModel.setFontOption(FontOption.CUSTOM)
        }
    }
    val onSelectFont: (FontOption) -> Unit = { option ->
        if (option == FontOption.CUSTOM && settings.customFontUri == null) {
            launcher.launch(arrayOf("font/ttf", "font/otf", "*/*"))
        } else {
            viewModel.setFontOption(option)
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("글자 스타일") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "글자 크기",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "크기: ${sizeValue.toInt()}sp",
                style = MaterialTheme.typography.bodyLarge
            )
            Slider(
                value = sizeValue,
                onValueChange = { value ->
                    val rounded = value.roundToInt().coerceIn(14, 20).toFloat()
                    sizeValue = rounded
                    viewModel.setTextSizeSp(rounded)
                },
                valueRange = sizeRange,
                steps = 5
            )
            Divider()
            Text(
                text = "글꼴",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            ExposedDropdownMenuBox(
                expanded = isFontMenuExpanded,
                onExpandedChange = { isFontMenuExpanded = !isFontMenuExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = currentFontLabel,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("글꼴 선택") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isFontMenuExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = isFontMenuExpanded,
                    onDismissRequest = { isFontMenuExpanded = false }
                ) {
                    (fontOptions + (FontOption.CUSTOM to customFontLabel)).forEach { (option, label) ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                onSelectFont(option)
                                isFontMenuExpanded = false
                            }
                        )
                    }
                }
            }
            TextButton(
                onClick = { launcher.launch(arrayOf("font/ttf", "font/otf", "*/*")) }
            ) {
                Text("커스텀 폰트 추가/변경")
            }
            if (settings.customFontUri != null) {
                Text(
                    text = "커스텀 폰트 선택됨",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Divider()
            Text(
                text = "미리보기",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "오늘 운동: 풀업 5세트, 코어 10분",
                style = diaryTextStyle(settings, MaterialTheme.typography.bodyLarge)
            )
            Text(
                text = "메모: 손가락 스트레칭 5분 추가",
                style = diaryTextStyle(settings, MaterialTheme.typography.bodyLarge)
            )
            TextButton(onClick = onBack) {
                Text("뒤로가기")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingDetailScreen(
    title: String,
    description: String,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(title) }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = description, style = MaterialTheme.typography.bodyLarge)
            TextButton(onClick = onBack) {
                Text("뒤로가기")
            }
        }
    }
}

@Composable
private fun diaryTextStyle(settings: UserSettings, base: TextStyle): TextStyle {
    val context = LocalContext.current
    val customTypeface = remember(settings.customFontUri) {
        settings.customFontUri?.let { uriString ->
            runCatching {
                val uri = Uri.parse(uriString)
                context.contentResolver.openFileDescriptor(uri, "r")?.use { descriptor ->
                    Typeface.Builder(descriptor.fileDescriptor).build()
                }
            }.getOrNull()
        }
    }
    val fontFamily = when (settings.fontOption) {
        FontOption.SYSTEM -> FontFamily.Default
        FontOption.SANS_SERIF -> FontFamily.SansSerif
        FontOption.SERIF -> FontFamily.Serif
        FontOption.MONOSPACE -> FontFamily.Monospace
        FontOption.CURSIVE -> FontFamily.Cursive
        FontOption.CUSTOM -> customTypeface?.let { FontFamily(it) } ?: FontFamily.Default
    }
    return base.copy(fontSize = settings.textSizeSp.sp, fontFamily = fontFamily)
}
