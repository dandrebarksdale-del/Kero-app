package com.example

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.KeroGold
import com.example.ui.theme.KeroGoldContainer
import com.example.ui.theme.KeroTealContainer
import com.example.ui.theme.KeroTealPrimary
import com.example.ui.theme.MitaPurple
import com.example.ui.theme.MitaPurpleContainer
import kotlin.math.roundToInt

data class SoundboardItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val color: Color,
    val action: (SoundEffectPlayer) -> Unit
)

@Composable
fun GamesScreen(
    viewModel: KeroViewModel,
    soundPlayer: SoundEffectPlayer,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Sushi Catch", "Tongue Dash", "Meme Sounds")

    Column(modifier = modifier.fillMaxSize()) {
        androidx.compose.material3.TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedSubTab == index,
                    onClick = { selectedSubTab = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedSubTab == index) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    },
                    modifier = Modifier.testTag("game_subtab_$index")
                )
            }
        }

        when (selectedSubTab) {
            0 -> SushiCatchGameSection(viewModel, soundPlayer)
            1 -> TongueDashGameSection(viewModel, soundPlayer)
            2 -> MemeSoundboardSection(soundPlayer)
        }
    }
}

@Composable
fun SushiCatchGameSection(
    viewModel: KeroViewModel,
    soundPlayer: SoundEffectPlayer
) {
    val state by viewModel.catchGameState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Stats bar (Score, High Score, Lives)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = KeroTealContainer
            ) {
                Text(
                    text = "Score: ${state.score} 🍣",
                    fontWeight = FontWeight.Bold,
                    color = KeroTealPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 14.sp
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = KeroGoldContainer
            ) {
                Text(
                    text = "High: ${state.highScore} 🏆",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6B4800),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 14.sp
                )
            }

            // Lives
            Row {
                repeat(3) { i ->
                    Text(
                        text = if (i < state.lives) "❤️" else "🖤",
                        fontSize = 16.sp,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                }
            }
        }

        if (state.comboMessage != null) {
            Text(
                text = state.comboMessage ?: "",
                fontWeight = FontWeight.Bold,
                color = if (state.isFever) MitaPurple else KeroTealPrimary,
                fontSize = 15.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Play Area Box
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    if (state.isFever) {
                        Brush.verticalGradient(
                            listOf(Color(0xFFFFF0F5), Color(0xFFE7D2E7))
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(Color(0xFFE8F6F1), Color(0xFFD0EDE2))
                        )
                    }
                )
                .border(2.dp, KeroTealPrimary.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .pointerInput(state.gameState) {
                    if (state.gameState == GameState.PLAYING) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val pct = change.position.x / size.width
                            viewModel.setPlayerX(pct)
                        }
                    }
                }
                .pointerInput(state.gameState) {
                    if (state.gameState == GameState.PLAYING) {
                        detectTapGestures { offset ->
                            val pct = offset.x / size.width
                            viewModel.setPlayerX(pct)
                        }
                    }
                }
                .testTag("catch_game_area")
        ) {
            val fieldWidth = maxWidth
            val fieldHeight = maxHeight

            if (state.gameState == GameState.PLAYING) {
                // Falling Items
                state.fallingItems.forEach { item ->
                    val xOffset = fieldWidth * item.xPercent - 20.dp
                    val yOffset = fieldHeight * item.yPercent

                    Box(
                        modifier = Modifier
                            .offset(x = xOffset, y = yOffset)
                            .size(42.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.emoji,
                            fontSize = 28.sp
                        )
                    }
                }

                // Player Kero Basket at bottom
                val playerOffset = (fieldWidth * state.playerX) - 36.dp
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = playerOffset, y = (-12).dp)
                        .size(72.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.kero_main),
                        contentDescription = "Kero Basket",
                        modifier = Modifier.size(68.dp)
                    )
                }
            } else if (state.gameState == GameState.IDLE) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.kero_main),
                        contentDescription = null,
                        modifier = Modifier.size(110.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "いただきます! Catch",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = KeroTealPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Slide Kero left and right to catch delicious sushi, onigiri, and treats! Watch out for spicy wasabi bombs 🌶️!",
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            soundPlayer.playBounce()
                            viewModel.startCatchGame()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = KeroTealPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("start_catch_game_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start Catching!", fontWeight = FontWeight.Bold)
                    }
                }
            } else if (state.gameState == GameState.GAME_OVER) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "ごちそうさまでした!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = MitaPurple
                    )
                    Text(
                        text = "Game Over! Feast Complete!",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Final Score: ${state.score} 🍣",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = KeroTealPrimary
                    )
                    if (state.score >= state.highScore && state.score > 0) {
                        Text(
                            text = "🎉 NEW HIGH SCORE! 🎉",
                            fontWeight = FontWeight.Bold,
                            color = KeroGold,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            soundPlayer.playCheer()
                            viewModel.startCatchGame()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = KeroTealPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("play_again_catch_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Play Again", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Drag or tap left/right to move Kero",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun TongueDashGameSection(
    viewModel: KeroViewModel,
    soundPlayer: SoundEffectPlayer
) {
    val state by viewModel.tongueGameState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = KeroTealContainer
            ) {
                Text(
                    text = "Score: ${state.score} 🪰",
                    fontWeight = FontWeight.Bold,
                    color = KeroTealPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 14.sp
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MitaPurpleContainer
            ) {
                Text(
                    text = "Time: ${state.timeLeft}s ⏱️",
                    fontWeight = FontWeight.Bold,
                    color = MitaPurple,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 14.sp
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = KeroGoldContainer
            ) {
                Text(
                    text = "Best: ${state.highScore}",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6B4800),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (state.gameState == GameState.PLAYING) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Center Kero
                    Image(
                        painter = painterResource(id = R.drawable.kero_main),
                        contentDescription = "Kero center",
                        modifier = Modifier.size(90.dp)
                    )

                    // 4 Lily Pads positioned in corners
                    val padLabels = listOf("Top Left", "Top Right", "Bottom Left", "Bottom Right")
                    val padAlignments = listOf(
                        Alignment.TopStart,
                        Alignment.TopEnd,
                        Alignment.BottomStart,
                        Alignment.BottomEnd
                    )

                    padAlignments.forEachIndexed { index, align ->
                        val isActive = state.activePadIndex == index
                        Box(
                            modifier = Modifier
                                .align(align)
                                .size(96.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isActive) KeroGoldContainer else KeroTealContainer
                                )
                                .border(
                                    3.dp,
                                    if (isActive) KeroGold else KeroTealPrimary,
                                    CircleShape
                                )
                                .clickable {
                                    viewModel.tapLilyPad(index, soundPlayer)
                                }
                                .testTag("lily_pad_$index"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (isActive) "🪰" else "🌿",
                                    fontSize = if (isActive) 34.sp else 26.sp
                                )
                                if (isActive) {
                                    Text(
                                        text = "TAP!",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF8B5A00),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (state.gameState == GameState.IDLE) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Tongue Dash: Bug Reflex",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = KeroTealPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Bugs pop up on the 4 lily pads around Kero. Tap the active bug pad as fast as possible before the timer runs out!",
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            soundPlayer.playBounce()
                            viewModel.startTongueGame()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = KeroTealPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("start_tongue_game_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start Tongue Dash!", fontWeight = FontWeight.Bold)
                    }
                }
            } else if (state.gameState == GameState.GAME_OVER) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Time's Up!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = MitaPurple
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Final Bug Catch Score: ${state.score} 🪰",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = KeroTealPrimary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            soundPlayer.playCheer()
                            viewModel.startTongueGame()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = KeroTealPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("play_again_tongue_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Play Again", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun MemeSoundboardSection(soundPlayer: SoundEffectPlayer) {
    val soundItems = listOf(
        SoundboardItem(
            "scream",
            "RED GUY SCREAM!",
            "\"BRO YOUR OLD ANIMATIONS ARE...\"",
            "😱",
            Color(0xFFE53935)
        ) { sp ->
            sp.playScream()
            sp.speak("Bro your old animations are funny as heck!", isJapanese = false)
        },
        SoundboardItem(
            "calling_kage",
            "CALLING 9KAGE",
            "\"Calling 9kage on cam!\"",
            "📱",
            Color(0xFF1E88E5)
        ) { sp ->
            sp.playRibbit()
            sp.speak("Calling 9kage on cam!", isJapanese = false)
        },
        SoundboardItem(
            "itadakimasu",
            "ITADAKIMASU!",
            "いただきます! (Before eating)",
            "🍣",
            KeroTealPrimary
        ) { sp ->
            sp.playCheer()
            sp.speak("いただきます")
        },
        SoundboardItem(
            "gochisousama",
            "GOCHISOUSAMA!",
            "ごちそうさまでした! (After meal)",
            "🙏",
            MitaPurple
        ) { sp ->
            sp.playCheer()
            sp.speak("ごちそうさまでした")
        },
        SoundboardItem(
            "kero_croak",
            "KEROKERO!",
            "ケロケロ! Frog Voice",
            "🐸",
            Color(0xFF43A047)
        ) { sp ->
            sp.playRibbit()
            sp.speak("けろけろ")
        },
        SoundboardItem(
            "boing",
            "SPRING BOING!",
            "Classic cartoon bounce",
            "🌀",
            KeroGold
        ) { sp ->
            sp.playBounce()
        },
        SoundboardItem(
            "sparkle",
            "ANIME SPARKLE",
            "Sugoi & Kawaii shine",
            "✨",
            Color(0xFFAB47BC)
        ) { sp ->
            sp.playSparkle()
            sp.speak("かわいい")
        },
        SoundboardItem(
            "chomp",
            "CHOMP CRUNCH!",
            "Delicious bite sound",
            "🍱",
            Color(0xFFFB8C00)
        ) { sp ->
            sp.playChomp()
            sp.speak("おいしい")
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Campaign, contentDescription = null, tint = KeroTealPrimary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Meme & Voice Soundboard",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
        Text(
            text = "Tap any button for funny audio, speech, and haptic effects!",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(soundItems) { item ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = item.color.copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, item.color.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .clickable { item.action(soundPlayer) }
                        .testTag("soundboard_btn_${item.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = item.emoji, fontSize = 32.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = item.color,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.subtitle,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
