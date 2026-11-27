package com.jeneiviola.mydiary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DiaryDetailScreen(
    entry: DiaryEntry,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val cream = Color(0xFFFAF5EF)
    val mauve = Color(0xFFC28E9C)
    val brown = Color(0xFF59434A)

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cream)
            .safeDrawingPadding()
            .padding(20.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Vissza", color = brown)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = entry.mood,
                fontSize = 48.sp,
                modifier = Modifier.align(
                    Alignment.CenterHorizontally
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = entry.date,
                fontSize = 14.sp,
                color = brown,
                modifier = Modifier.align(
                    Alignment.CenterHorizontally
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = entry.title,
                fontSize = 30.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = brown
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Text(
                    text = entry.description,
                    fontSize = 16.sp,
                    lineHeight = 25.sp,
                    color = brown,
                    modifier = Modifier.padding(20.dp)
                )
            }

            entry.imageUri?.let { uri ->

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Emlékek",
                    fontSize = 22.sp,
                    fontFamily = FontFamily.Serif,
                    color = brown
                )

                Spacer(modifier = Modifier.height(12.dp))

                DiaryImage(imageUri = uri)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onEdit,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = mauve,
                contentColor = brown
            )
        ) {
            Text("Szerkesztés")
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = {
                showDeleteDialog = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "Bejegyzés törlése",
                color = brown
            )
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            containerColor = cream,
            title = {
                Text(
                    "Bejegyzés törlése",
                    color = brown
                )
            },
            text = {
                Text(
                    "Biztosan törölni szeretnéd ezt a naplóbejegyzést? A művelet nem vonható vissza.",
                    color = brown
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = mauve
                    )
                ) {
                    Text("Törlés")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text("Mégse", color = brown)
                }
            }
        )
    }
}