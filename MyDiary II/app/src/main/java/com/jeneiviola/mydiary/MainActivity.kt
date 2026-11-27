package com.jeneiviola.mydiary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeneiviola.mydiary.ui.theme.MyDiaryTheme
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.coroutines.launch

@Entity(tableName = "diary_entries")
data class DiaryEntry(
    val date: String,
    val title: String,
    val description: String,
    val mood: String,
    val imageUri: String? = null,
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0
)

private val Cream = Color(0xFFFAF5EF)
private val Pink = Color(0xFFE8C5CE)
private val Mauve = Color(0xFFC28E9C)
private val Brown = Color(0xFF59434A)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = DiaryDatabase.getDatabase(this)
        val dao = database.diaryDao()

        setContent {
            MyDiaryTheme {

                var showNewEntry by rememberSaveable {
                    mutableStateOf(false)
                }

                var isEditing by remember {
                    mutableStateOf(false)
                }

                var selectedEntry by remember {
                    mutableStateOf<DiaryEntry?>(null)
                }

                var searchQuery by rememberSaveable {
                    mutableStateOf("")
                }

                var showStatistics by rememberSaveable {
                    mutableStateOf(false)
                }

                val entriesFlow = remember {
                    dao.getAllEntries()
                }

                val entries by entriesFlow.collectAsState(
                    initial = emptyList()
                )

                val scope = rememberCoroutineScope()

                BackHandler(
                    enabled = showNewEntry ||
                            selectedEntry != null ||
                            isEditing ||
                            showStatistics
                ) {
                    when {
                        showStatistics -> showStatistics = false
                        isEditing -> isEditing = false
                        showNewEntry -> showNewEntry = false
                        else -> selectedEntry = null
                    }
                }

                val currentEntry = selectedEntry

                when {

                    showStatistics -> {
                        MoodStatisticsScreen(
                            entries = entries,
                            onBack = {
                                showStatistics = false
                            }
                        )
                    }

                    isEditing && currentEntry != null -> {
                        NewEntryScreen(
                            existingEntry = currentEntry,
                            onBack = {
                                isEditing = false
                            },
                            onSave = { title, content, mood, imageUri ->

                                val updatedEntry = currentEntry.copy(
                                    title = title,
                                    description = content,
                                    mood = mood,
                                    imageUri = imageUri
                                )

                                scope.launch {
                                    dao.update(updatedEntry)
                                    selectedEntry = updatedEntry
                                    isEditing = false
                                }
                            }
                        )
                    }

                    showNewEntry -> {
                        NewEntryScreen(
                            onBack = {
                                showNewEntry = false
                            },
                            onSave = { title, content, mood, imageUri ->

                                val date = java.text.SimpleDateFormat(
                                    "yyyy. MMMM d.",
                                    java.util.Locale("hu", "HU")
                                ).format(java.util.Date())

                                scope.launch {
                                    dao.insert(
                                        DiaryEntry(
                                            date = date,
                                            title = title,
                                            description = content,
                                            mood = mood,
                                            imageUri = imageUri
                                        )
                                    )

                                    searchQuery = ""
                                    showNewEntry = false
                                }
                            }
                        )
                    }

                    currentEntry != null -> {
                        DiaryDetailScreen(
                            entry = currentEntry,
                            onBack = {
                                selectedEntry = null
                            },
                            onEdit = {
                                isEditing = true
                            },
                            onDelete = {
                                scope.launch {
                                    dao.delete(currentEntry)
                                    selectedEntry = null
                                }
                            }
                        )
                    }

                    else -> {
                        DiaryHomeScreen(
                            entries = entries,
                            searchQuery = searchQuery,
                            onSearchChange = {
                                searchQuery = it
                            },
                            onNewEntry = {
                                showNewEntry = true
                            },
                            onEntryClick = { entry ->
                                selectedEntry = entry
                            },
                            onStatistics = {
                                showStatistics = true
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DiaryHomeScreen(
    entries: List<DiaryEntry> = emptyList(),
    searchQuery: String = "",
    onSearchChange: (String) -> Unit = {},
    onNewEntry: () -> Unit = {},
    onEntryClick: (DiaryEntry) -> Unit = {},
    onStatistics: () -> Unit = {}
) {

    val filteredEntries = remember(entries, searchQuery) {

        if (searchQuery.isBlank()) {
            entries
        } else {
            entries.filter { entry ->
                entry.title.contains(
                    searchQuery.trim(),
                    ignoreCase = true
                ) ||
                        entry.description.contains(
                            searchQuery.trim(),
                            ignoreCase = true
                        )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .safeDrawingPadding()
            .imePadding()
            .padding(20.dp)
    ) {
        Text(
            text = "MyDiary",
            fontSize = 42.sp,
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Italic,
            color = Brown,
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )

        Text(
            text = "A hely, ahol önmagad lehetsz.",
            fontSize = 14.sp,
            color = Brown,
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Pink
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {

                Text(
                    text = "Kedves Naplóm...",
                    fontSize = 22.sp,
                    fontFamily = FontFamily.Serif,
                    color = Brown
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Hogyan telt a mai napod?",
                    color = Brown
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Naplóbejegyzéseim",
            fontSize = 22.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = Brown
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = {
                Text("Keresés a bejegyzések között...")
            },
            leadingIcon = {
                Text("🔍")
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            onSearchChange("")
                        }
                    ) {
                        Text("✕", color = Brown)
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Mauve,
                unfocusedBorderColor = Brown.copy(alpha = 0.4f),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedTextColor = Brown,
                unfocusedTextColor = Brown
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (searchQuery.isNotBlank()) {
            Text(
                text = "${filteredEntries.size} találat",
                fontSize = 13.sp,
                color = Brown
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filteredEntries.isEmpty()) {
                item {
                    Text(
                        text = if (entries.isEmpty())
                            "Még nincs naplóbejegyzésed."
                        else
                            "Nincs a keresésnek megfelelő bejegyzés.",
                        color = Brown
                    )
                }
            }

            items(
                count = filteredEntries.size,
                key = { index -> filteredEntries[index].id }
            ) { index ->

                val entry = filteredEntries[index]

                DiaryCard(
                    date = entry.date,
                    title = entry.title,
                    description = entry.description,
                    mood = entry.mood,
                    onClick = {
                        onEntryClick(entry)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onStatistics,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "📊 Hangulatstatisztika",
                color = Brown,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onNewEntry,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Mauve,
                contentColor = Color(0xFF33252A)
            )
        ) {
            Text(
                text = "+ Új bejegyzés",
                fontSize = 18.sp
            )
        }
    }
}

@Composable
fun DiaryCard(
    date: String,
    title: String,
    description: String,
    mood: String,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = date,
                    fontSize = 12.sp,
                    color = Brown
                )

                Text(
                    text = mood,
                    fontSize = 20.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                fontSize = 20.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = Brown
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = description,
                fontSize = 14.sp,
                color = Brown
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DiaryPreview() {
    MyDiaryTheme {
        DiaryHomeScreen()
    }
}