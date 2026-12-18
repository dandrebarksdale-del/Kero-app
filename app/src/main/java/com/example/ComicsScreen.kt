package com.example

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.KeroGold
import com.example.ui.theme.KeroTealContainer
import com.example.ui.theme.KeroTealPrimary
import com.example.ui.theme.MitaPurple
import com.example.ui.theme.MitaPurpleContainer

@Composable
fun ComicsScreen(
    viewModel: KeroViewModel,
    soundPlayer: SoundEffectPlayer,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    val comicState by viewModel.comicState.collectAsState()

    Column(modifier = modifier.fillMaxSize()) {
        androidx.compose.material3.TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = { Text("Original Comics & Memes", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                modifier = Modifier.testTag("comic_tab_gallery")
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text("Meme Studio", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                modifier = Modifier.testTag("comic_tab_studio")
            )
        }

        if (selectedSubTab == 0) {
            ComicGallerySection(viewModel, soundPlayer)
        } else {
            MemeStudioSection(viewModel, soundPlayer, comicState)
        }
    }

    // Full screen image viewer dialog
    comicState.selectedComic?.let { comic ->
        Dialog(onDismissRequest = { viewModel.selectComic(null) }) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = comic.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        IconButton(onClick = { viewModel.selectComic(null) }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Image(
                        painter = painterResource(id = comic.imageRes),
                        contentDescription = comic.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = comic.description,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun ComicGallerySection(
    viewModel: KeroViewModel,
    soundPlayer: SoundEffectPlayer
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(viewModel.comicsList) { story ->
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        soundPlayer.playPoke()
                        viewModel.selectComic(story)
                    }
                    .testTag("comic_card_${story.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = story.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = KeroTealContainer
                        ) {
                            Text(
                                text = story.dateText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = KeroTealPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = story.subtitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MitaPurple
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black.copy(alpha = 0.05f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = story.imageRes),
                            contentDescription = story.title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = story.description,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "Tap to view full strip 🔍",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = KeroTealPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MemeStudioSection(
    viewModel: KeroViewModel,
    soundPlayer: SoundEffectPlayer,
    comicState: ComicUiState
) {
    val stickers = listOf(
        Pair("Kero", R.drawable.kero_main),
        Pair("Mita-Kero", R.drawable.kero_mita),
        Pair("Mita", R.drawable.char_mita),
        Pair("Mia", R.drawable.char_mia),
        Pair("Glove", R.drawable.item_glove),
        Pair("Badge", R.drawable.badge_mia_2026)
    )

    val bgColors = listOf(
        Pair("Cream", 0xFFFFF9E6),
        Pair("Mint", 0xFFE2F7EF),
        Pair("Lavender", 0xFFF5E6F6),
        Pair("Sky", 0xFFE3F2FD),
        Pair("Dark Comic", 0xFF212121)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Live Meme Preview Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(comicState.selectedBgColor)),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .border(2.dp, Color.Black, RoundedCornerShape(20.dp))
                .testTag("meme_preview_canvas")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Speech Bubble
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = androidx.compose.foundation.BorderStroke(2.dp, Color.Black),
                    shadowElevation = 4.dp
                ) {
                    Text(
                        text = comicState.customCaption.ifEmpty { "..." },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = Color.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }

                // Character Sticker
                Image(
                    painter = painterResource(id = comicState.selectedStickerRes),
                    contentDescription = "Meme Character",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(150.dp)
                )

                Text(
                    text = "★ KERO COMICS ★",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = if (comicState.selectedBgColor == 0xFF212121L) Color.White else Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Caption Input Field
        OutlinedTextField(
            value = comicState.customCaption,
            onValueChange = { viewModel.updateMemeCaption(it) },
            label = { Text("Meme / Speech Caption") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("meme_caption_input"),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Select Sticker Row
        Text(
            text = "Select Character Sticker:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(stickers) { (name, res) ->
                val isSelected = comicState.selectedStickerRes == res
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) KeroTealContainer else MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        if (isSelected) 2.dp else 1.dp,
                        if (isSelected) KeroTealPrimary else Color.LightGray
                    ),
                    modifier = Modifier
                        .clickable {
                            soundPlayer.playPoke()
                            viewModel.updateMemeSticker(res)
                        }
                        .testTag("sticker_btn_$name")
                ) {
                    Column(
                        modifier = Modifier.padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = res),
                            contentDescription = name,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(text = name, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Preset Punchlines Button Row
        val punchlines = listOf(
            "Say いただきます BEFORE you eat!",
            "Bro your old animations are funny!",
            "Calling 9kage on cam!",
            "ケロケロ! Ribbit!",
            "ANTI NICE TL!"
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(punchlines) { line ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clickable {
                        soundPlayer.playBounce()
                        viewModel.updateMemeCaption(line)
                    }
                ) {
                    Text(
                        text = line,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
