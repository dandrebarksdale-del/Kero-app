package com.example

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.KeroGold
import com.example.ui.theme.KeroGoldContainer
import com.example.ui.theme.KeroTealContainer
import com.example.ui.theme.KeroTealPrimary
import com.example.ui.theme.MitaPurple
import com.example.ui.theme.MitaPurpleContainer

@Composable
fun LearnJapaneseScreen(
    viewModel: KeroViewModel,
    soundPlayer: SoundEffectPlayer,
    modifier: Modifier = Modifier
) {
    val learnState by viewModel.learnState.collectAsState()
    val categories = listOf("All", "Dining", "Sounds", "Greetings", "Expressions")

    val filteredPhrases = if (learnState.selectedCategory == "All") {
        viewModel.phrasesList
    } else {
        viewModel.phrasesList.filter { it.category == learnState.selectedCategory }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top Banner: Channel homage to @KeroLearnsJapanese
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = KeroTealContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(KeroTealPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🐸", fontSize = 26.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "@KeroLearnsJapanese",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = KeroTealPrimary
                    )
                    Text(
                        text = "Master polite phrases, etiquette, and frog sounds!",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = {
                        soundPlayer.playSparkle()
                        viewModel.startQuiz()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MitaPurple),
                    modifier = Modifier.testTag("start_quiz_button")
                ) {
                    Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Quiz", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quiz Dialog Modal if active
        if (learnState.isQuizActive) {
            QuizSection(
                viewModel = viewModel,
                soundPlayer = soundPlayer,
                learnState = learnState
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Category Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories) { cat ->
                FilterChip(
                    selected = learnState.selectedCategory == cat,
                    onClick = { viewModel.setLearnCategory(cat) },
                    label = { Text(cat, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = KeroTealPrimary,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("cat_chip_$cat")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Phrase Cards List
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredPhrases) { phrase ->
                val isLearned = learnState.learnedPhraseIds.contains(phrase.id)

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (isLearned) KeroTealPrimary.copy(alpha = 0.5f) else Color.Transparent,
                            RoundedCornerShape(18.dp)
                        )
                        .testTag("phrase_card_${phrase.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = phrase.japanese,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${phrase.romaji}  •  ${phrase.english}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = KeroTealPrimary
                                )
                            }

                            // Audio Listen Button
                            IconButton(
                                onClick = {
                                    soundPlayer.playPoke()
                                    soundPlayer.speak(phrase.audioText, isJapanese = true)
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(KeroTealContainer)
                                    .size(38.dp)
                                    .testTag("speak_btn_${phrase.id}")
                            ) {
                                Icon(
                                    Icons.Default.VolumeUp,
                                    contentDescription = "Pronounce",
                                    tint = KeroTealPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            // Learned Toggle Checkbox Button
                            IconButton(
                                onClick = {
                                    soundPlayer.playSparkle()
                                    viewModel.toggleLearned(phrase.id)
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isLearned) KeroGoldContainer else MaterialTheme.colorScheme.surfaceVariant)
                                    .size(38.dp)
                                    .testTag("learn_btn_${phrase.id}")
                            ) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Mark Learned",
                                    tint = if (isLearned) Color(0xFF8B5A00) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Cultural Note
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "💡 ${phrase.culturalNote}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizSection(
    viewModel: KeroViewModel,
    soundPlayer: SoundEffectPlayer,
    learnState: LearnUiState
) {
    val currentPhrase = viewModel.phrasesList.getOrNull(learnState.quizQuestionIndex)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MitaPurpleContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kero's Mini Quiz (Question ${learnState.quizQuestionIndex + 1}/5)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MitaPurple
                )
                IconButton(
                    onClick = { viewModel.closeQuiz() },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = MitaPurple)
                }
            }

            if (!learnState.isQuizComplete && currentPhrase != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "What does \"${currentPhrase.japanese}\" (${currentPhrase.romaji}) mean?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Answer options (the correct answer + 2 distractors)
                val options = listOf(
                    currentPhrase.english,
                    "Good morning to friends",
                    "Let's play arcade games"
                ).shuffled()

                options.forEach { option ->
                    val isSelected = learnState.quizSelectedAnswer == option
                    val isCorrect = option == currentPhrase.english

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            learnState.isAnswerChecked && isCorrect -> Color(0xFFC8E6C9)
                            learnState.isAnswerChecked && isSelected && !isCorrect -> Color(0xFFFFCDD2)
                            isSelected -> Color.White
                            else -> Color.White.copy(alpha = 0.6f)
                        },
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) MitaPurple else Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                viewModel.selectQuizAnswer(option)
                            }
                    ) {
                        Text(
                            text = option,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (!learnState.isAnswerChecked) {
                        Button(
                            onClick = { viewModel.checkQuizAnswer(soundPlayer) },
                            enabled = learnState.quizSelectedAnswer != null,
                            colors = ButtonDefaults.buttonColors(containerColor = MitaPurple),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Check Answer", fontSize = 12.sp)
                        }
                    } else {
                        Button(
                            onClick = { viewModel.nextQuizQuestion() },
                            colors = ButtonDefaults.buttonColors(containerColor = KeroTealPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Next Question ➔", fontSize = 12.sp)
                        }
                    }
                }
            } else {
                // Quiz Complete
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🎉 Quiz Complete! Score: ${learnState.quizScore} / 100",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MitaPurple
                    )
                    Text(
                        text = "Kero is proud of you! すばらしい!",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.closeQuiz() },
                        colors = ButtonDefaults.buttonColors(containerColor = MitaPurple),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Finish", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
