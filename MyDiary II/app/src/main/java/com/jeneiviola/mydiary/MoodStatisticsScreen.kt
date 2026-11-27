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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun MoodStatisticsScreen(
    entries: List<DiaryEntry>,
    onBack: () -> Unit
) {
    val cream = Color(0xFFFAF5EF)
    val pink = Color(0xFFE8C5CE)
    val mauve = Color(0xFFC28E9C)
    val brown = Color(0xFF59434A)

    val moods = linkedMapOf(
        "😊" to "Boldog",
        "🥰" to "Szeretetteljes",
        "😐" to "Semleges",
        "😔" to "Szomorú",
        "😡" to "Mérges",
        "😴" to "Fáradt"
    )

    val totalEntries = entries.size

    val moodCounts = entries.groupingBy {
        it.mood
    }.eachCount()

    val mostCommonMood = moodCounts
        .maxByOrNull { it.value }
        ?.key ?: "—"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cream)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        TextButton(onClick = onBack) {
            Text("← Vissza", color = brown)
        }

        Text(
            text = "Hangulatnaplóm",
            fontSize = 34.sp,
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Italic,
            color = brown,
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Ismerd meg jobban önmagad!",
            color = brown,
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = pink
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = totalEntries.toString(),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = brown
                    )

                    Text(
                        text = "Bejegyzés",
                        color = brown
                    )
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = pink
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = mostCommonMood,
                        fontSize = 32.sp
                    )

                    Text(
                        text = "Leggyakoribb",
                        color = brown
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "Hangulataim megoszlása",
                    fontSize = 22.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = brown
                )

                Spacer(modifier = Modifier.height(20.dp))

                if (totalEntries == 0) {
                    Text(
                        text = "Még nincs elegendő adat. Hozd létre az első naplóbejegyzésedet!",
                        color = brown
                    )
                } else {

                    moods.forEach { (emoji, label) ->

                        val count = moodCounts[emoji] ?: 0

                        val ratio =
                            count.toFloat() / totalEntries

                        val percentage =
                            (ratio * 100).roundToInt()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceBetween,
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$emoji $label",
                                fontSize = 16.sp,
                                color = brown
                            )

                            Text(
                                text = "$count db · $percentage%",
                                fontSize = 13.sp,
                                color = brown
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp),
                            color = mauve,
                            trackColor = pink.copy(alpha = 0.3f)
                        )

                        Spacer(
                            modifier = Modifier.height(20.dp)
                        )
                    }
                }
            }
        }
    }
}