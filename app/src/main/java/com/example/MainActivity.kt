package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.KeroGold
import com.example.ui.theme.KeroTealContainer
import com.example.ui.theme.KeroTealPrimary
import com.example.ui.theme.MitaPurple
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private var soundPlayer: SoundEffectPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val player = SoundEffectPlayer(this)
        soundPlayer = player

        setContent {
            MyApplicationTheme {
                KeroMainApp(soundPlayer = player)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayer?.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeroMainApp(
    soundPlayer: SoundEffectPlayer,
    viewModel: KeroViewModel = viewModel()
) {
    val petState by viewModel.petState.collectAsState()

    // Handle back button: if not on Home Pet screen, navigate back to Home
    BackHandler(enabled = petState.currentTab != AppTab.PET) {
        viewModel.setTab(AppTab.PET)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.testTag("app_title_bar")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(KeroTealContainer)
                                .clickable {
                                    soundPlayer.playRibbit()
                                    soundPlayer.speak("ケロケロ!")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.kero_main),
                                contentDescription = "Kero Icon",
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Kero",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 19.sp,
                                    color = KeroTealPrimary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "ケロ",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MitaPurple
                                )
                            }
                            Text(
                                text = when (petState.currentTab) {
                                    AppTab.PET -> "Interactive Buddy & Care"
                                    AppTab.GAMES -> "Sushi Catch & Arcade"
                                    AppTab.LEARN -> "Learn Japanese With Kero"
                                    AppTab.CAST -> "Mita, Mia & The Squad"
                                    AppTab.COMICS -> "Comics & Meme Studio"
                                },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    // Quick Ribbit Voice Button
                    IconButton(
                        onClick = {
                            soundPlayer.playRibbit()
                            soundPlayer.speak("ケロケロ! いただきます!")
                        },
                        modifier = Modifier.testTag("top_ribbit_btn")
                    ) {
                        Icon(
                            Icons.Default.Hearing,
                            contentDescription = "Ribbit",
                            tint = KeroTealPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                val navItems = listOf(
                    Triple(AppTab.PET, Icons.Default.Pets, "Kero"),
                    Triple(AppTab.GAMES, Icons.Default.SportsEsports, "Arcade"),
                    Triple(AppTab.LEARN, Icons.Default.Translate, "Learn"),
                    Triple(AppTab.CAST, Icons.Default.Groups, "Universe"),
                    Triple(AppTab.COMICS, Icons.Default.Collections, "Comics")
                )

                navItems.forEach { (tab, icon, label) ->
                    val isSelected = petState.currentTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            soundPlayer.playPoke()
                            viewModel.setTab(tab)
                        },
                        icon = {
                            Icon(icon, contentDescription = label)
                        },
                        label = {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = KeroTealPrimary,
                            selectedTextColor = KeroTealPrimary,
                            indicatorColor = KeroTealContainer
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (petState.currentTab) {
                AppTab.PET -> PetScreen(
                    viewModel = viewModel,
                    soundPlayer = soundPlayer
                )
                AppTab.GAMES -> GamesScreen(
                    viewModel = viewModel,
                    soundPlayer = soundPlayer
                )
                AppTab.LEARN -> LearnJapaneseScreen(
                    viewModel = viewModel,
                    soundPlayer = soundPlayer
                )
                AppTab.CAST -> CastScreen(
                    viewModel = viewModel,
                    soundPlayer = soundPlayer
                )
                AppTab.COMICS -> ComicsScreen(
                    viewModel = viewModel,
                    soundPlayer = soundPlayer
                )
            }
        }
    }
}
