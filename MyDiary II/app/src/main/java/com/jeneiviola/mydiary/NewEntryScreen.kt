package com.jeneiviola.mydiary

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeneiviola.mydiary.ui.theme.MyDiaryTheme

@Composable
fun NewEntryScreen(
    onBack: () -> Unit = {},
    onSave: (String, String, String, String?) -> Unit =
        { _, _, _, _ -> },
    existingEntry: DiaryEntry? = null
) {
    val isEditing = existingEntry != null
    val context = LocalContext.current

    var title by rememberSaveable(existingEntry?.id) {
        mutableStateOf(existingEntry?.title ?: "")
    }

    var content by rememberSaveable(existingEntry?.id) {
        mutableStateOf(existingEntry?.description ?: "")
    }

    var selectedMood by rememberSaveable(existingEntry?.id) {
        mutableStateOf(existingEntry?.mood ?: "😊")
    }

    var imageUri by rememberSaveable(existingEntry?.id) {
        mutableStateOf(existingEntry?.imageUri)
    }

    var imageError by remember {
        mutableStateOf<String?>(null)
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                imageUri = uri.toString()
                imageError = null

            } catch (e: SecurityException) {
                imageError = "A kép nem menthető tartósan. Válassz másik képet."
            }
        }
    }

    val moods = listOf("😊", "🥰", "😐", "😔", "😡", "😴")

    val cream = Color(0xFFFAF5EF)
    val pink = Color(0xFFE8C5CE)
    val mauve = Color(0xFFC28E9C)
    val brown = Color(0xFF59434A)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cream)
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Vissza", color = brown)
        }

        Text(
            text = if (isEditing)
                "Bejegyzés szerkesztése"
            else
                "Kedves Naplóm...",
            fontSize = if (isEditing) 28.sp else 34.sp,
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Italic,
            color = brown,
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = if (isEditing)
                "Módosítsd a korábbi gondolataidat!"
            else
                "Mesélj a mai napodról!",
            color = brown,
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )

        Spacer(modifier = Modifier.height(28.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Bejegyzés címe") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Milyen a hangulatod?",
            fontSize = 20.sp,
            fontFamily = FontFamily.Serif,
            color = brown
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            moods.forEach { mood ->
                FilledTonalButton(
                    onClick = { selectedMood = mood },
                    modifier = Modifier.size(46.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (selectedMood == mood)
                            pink else Color.White
                    )
                ) {
                    Text(mood, fontSize = 22.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Mai gondolataim...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Emlékek",
            fontSize = 20.sp,
            fontFamily = FontFamily.Serif,
            color = brown
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = {
                photoPicker.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = if (imageUri == null)
                    "📷 Fénykép hozzáadása"
                else
                    "📷 Fénykép cseréje",
                color = brown
            )
        }

        if (imageUri != null) {
            Spacer(modifier = Modifier.height(12.dp))

            imageUri?.let { uri ->
                DiaryImage(imageUri = uri)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = pink
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "✓ Fénykép csatolva",
                        color = brown
                    )

                    TextButton(
                        onClick = {
                            imageUri = null
                            imageError = null
                        }
                    ) {
                        Text("Eltávolítás", color = brown)
                    }
                }
            }
        }

        imageError?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                onSave(
                    title.trim(),
                    content.trim(),
                    selectedMood,
                    imageUri
                )
            },
            enabled = title.isNotBlank() && content.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = mauve,
                contentColor = Color(0xFF33252A)
            )
        ) {
            Text(
                text = if (isEditing)
                    "Módosítások mentése"
                else
                    "Bejegyzés mentése",
                fontSize = 18.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NewEntryPreview() {
    MyDiaryTheme {
        NewEntryScreen()
    }
}