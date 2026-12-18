package com.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class GameState {
    IDLE,
    PLAYING,
    GAME_OVER
}

data class FallingItem(
    val id: Long,
    val xPercent: Float, // 0.1f to 0.9f
    val yPercent: Float, // 0.0f to 1.0f
    val emoji: String,
    val name: String,
    val isBomb: Boolean,
    val points: Int
)

data class PetUiState(
    val currentTab: AppTab = AppTab.PET,
    val skin: KeroSkin = KeroSkin.CLASSIC,
    val mood: KeroMood = KeroMood.HAPPY,
    val hunger: Int = 85,
    val happiness: Int = 90,
    val energy: Int = 95,
    val friendshipLevel: Int = 1,
    val friendshipXp: Int = 30,
    val speechText: String = "こんにちは! I am Kero! ケロケロ~",
    val isSpeechVisible: Boolean = true,
    val bounceTrigger: Long = 0L,
    val heartCount: Int = 0,
    val selectedSnack: SnackItem? = null
)

data class CatchGameUiState(
    val gameState: GameState = GameState.IDLE,
    val score: Int = 0,
    val highScore: Int = 0,
    val lives: Int = 3,
    val combo: Int = 0,
    val isFever: Boolean = false,
    val playerX: Float = 0.5f, // 0f to 1f
    val fallingItems: List<FallingItem> = emptyList(),
    val comboMessage: String? = null
)

data class TongueGameUiState(
    val gameState: GameState = GameState.IDLE,
    val score: Int = 0,
    val highScore: Int = 0,
    val activePadIndex: Int = -1,
    val timeLeft: Int = 20
)

data class LearnUiState(
    val selectedCategory: String = "All",
    val learnedPhraseIds: Set<String> = setOf("p1"),
    val isQuizActive: Boolean = false,
    val quizQuestionIndex: Int = 0,
    val quizScore: Int = 0,
    val quizSelectedAnswer: String? = null,
    val isAnswerChecked: Boolean = false,
    val isQuizComplete: Boolean = false
)

data class ComicUiState(
    val selectedComic: ComicStory? = null,
    val customCaption: String = "Say いただきます before you eat!",
    val selectedStickerRes: Int = R.drawable.kero_main,
    val selectedBgColor: Long = 0xFFFFF9E6
)

class KeroViewModel : ViewModel() {

    private val _petState = MutableStateFlow(PetUiState())
    val petState: StateFlow<PetUiState> = _petState.asStateFlow()

    private val _catchGameState = MutableStateFlow(CatchGameUiState())
    val catchGameState: StateFlow<CatchGameUiState> = _catchGameState.asStateFlow()

    private val _tongueGameState = MutableStateFlow(TongueGameUiState())
    val tongueGameState: StateFlow<TongueGameUiState> = _tongueGameState.asStateFlow()

    private val _learnState = MutableStateFlow(LearnUiState())
    val learnState: StateFlow<LearnUiState> = _learnState.asStateFlow()

    private val _comicState = MutableStateFlow(ComicUiState())
    val comicState: StateFlow<ComicUiState> = _comicState.asStateFlow()

    private var catchGameJob: Job? = null
    private var tongueGameJob: Job? = null
    private var speechJob: Job? = null
    private var moodResetJob: Job? = null

    val snacksList = listOf(
        SnackItem("sushi_salmon", "Salmon Nigiri", "サーモン握り", "🍣", 15, 20, "いただきます! Salmon is my favorite!"),
        SnackItem("onigiri", "Rice Ball", "おにぎり", "🍙", 20, 15, "おいしい! Japanese onigiri energy!"),
        SnackItem("dango", "Mitarashi Dango", "お団子", "🍡", 10, 25, "Sweet and chewy dango! ケロケロ!"),
        SnackItem("ramen", "Tokyo Ramen", "ラーメン", "🍜", 30, 25, "Slurp slurp! ごちそうさまでした!"),
        SnackItem("matcha", "Matcha Tea", "お抹茶", "🍵", 5, 30, "Calm green tea for a green frog!"),
        SnackItem("crunchy_bug", "Crunchy Fly", "ハエのオヤツ", "🪰", 15, 10, "Frog classic delicacy! Crunchy!")
    )

    val phrasesList = listOf(
        JapanesePhrase(
            "p1",
            "いただきます",
            "Itadakimasu",
            "I humbly receive / Let's eat!",
            "Dining",
            "Say this with hands together before every meal to show gratitude for the food and chef!",
            "いただきます"
        ),
        JapanesePhrase(
            "p2",
            "ごちそうさまでした",
            "Gochisousama deshita",
            "Thank you for the delicious meal!",
            "Dining",
            "Said right after finishing a meal. It means 'It was quite a feast!'",
            "ごちそうさまでした"
        ),
        JapanesePhrase(
            "p3",
            "けろけろ",
            "Kero kero",
            "Ribbit ribbit (frog croak)",
            "Sounds",
            "The Japanese onomatopoeia for frog sounds! This is where Kero's name comes from!",
            "けろけろ"
        ),
        JapanesePhrase(
            "p4",
            "かわいい",
            "Kawaii",
            "Super cute / Adorable",
            "Expressions",
            "One of the most famous Japanese words worldwide. Used for cute pets, mascots, and friends!",
            "かわいい"
        ),
        JapanesePhrase(
            "p5",
            "おいしい",
            "Oishii",
            "Delicious / Yummy",
            "Dining",
            "Expresses that food tastes amazing! Kero says this whenever eating sushi.",
            "おいしい"
        ),
        JapanesePhrase(
            "p6",
            "こんにちは",
            "Konnichiwa",
            "Hello / Good afternoon",
            "Greetings",
            "Standard polite Japanese greeting used during daytime hours.",
            "こんにちは"
        ),
        JapanesePhrase(
            "p7",
            "ありがとう",
            "Arigatou",
            "Thank you",
            "Greetings",
            "Warm expression of gratitude between friends and loved ones.",
            "ありがとう"
        ),
        JapanesePhrase(
            "p8",
            "すごい",
            "Sugoi",
            "Amazing / Incredible!",
            "Expressions",
            "Used to express genuine amazement and cheer for high scores!",
            "すごい"
        ),
        JapanesePhrase(
            "p9",
            "がんばって",
            "Ganbatte",
            "Do your best! / You can do it!",
            "Expressions",
            "Cheering phrase used to encourage friends during games or challenges.",
            "がんばって"
        )
    )

    val characterList = listOf(
        CharacterLore(
            "kero",
            "Kero",
            "The Frog Protagonist",
            "\"Say いただきます BEFORE you eat!\"",
            "The adorable, wide-eyed frog star! Known for learning Japanese customs, loving sushi, and starring in viral shorts. Always joyful and hungry for adventures.",
            listOf("Loves Sushi", "Big Eyes", "Polite Eater", "Ribbit Star"),
            cutenessScore = 100,
            chaosScore = 35,
            appetiteScore = 95,
            imageRes = R.drawable.kero_main
        ),
        CharacterLore(
            "mita",
            "Mita",
            "Mia's Spirited Kid",
            "\"Let's jump into the adventure!\"",
            "Mia's beloved kid with iconic deep purple hair, a cute sprout ponytail, and giant shiny eyes. Overflowing with curious wonder and cheerful mischief.",
            listOf("Purple Hair", "Sprout Ponytail", "Energetic", "Pure Wonder"),
            cutenessScore = 98,
            chaosScore = 65,
            appetiteScore = 80,
            imageRes = R.drawable.char_mita
        ),
        CharacterLore(
            "mita_kero",
            "Mita-Kero",
            "Cosplay Fusion",
            "\"Look! I'm a froggy friend too!\"",
            "When Mita transformed into the round, cuddly Kero body shape while keeping her vibrant purple hair and blue outfit! Double the cuteness.",
            listOf("Cosplay", "Round Buddy", "Super Rare", "Ribbit"),
            cutenessScore = 99,
            chaosScore = 40,
            appetiteScore = 85,
            imageRes = R.drawable.kero_mita
        ),
        CharacterLore(
            "mia",
            "Mia",
            "The Artist & Mom",
            "\"Creating worlds, one sketch at a time.\"",
            "The stylish, creative soul behind the universe. Calm, observant, and with a signature chic black outfit and iconic wide-eyed artistic expression.",
            listOf("Artist", "Creator", "Mia 2026", "Stylish"),
            cutenessScore = 90,
            chaosScore = 20,
            appetiteScore = 70,
            imageRes = R.drawable.char_mia
        ),
        CharacterLore(
            "screaming_red",
            "Red Reaction Bro",
            "Comedy & Meme Legend",
            "\"BRO YOUR OLD ANIMATIONS ARE FUNNY AS FUCK!\"",
            "The intensely expressive red animated character famous for dramatic wide-mouth screaming reactions, comedy reviews, and calling 9kage on cam!",
            listOf("High Energy", "Meme King", "Loud & Funny", "No Filter"),
            cutenessScore = 60,
            chaosScore = 100,
            appetiteScore = 90,
            imageRes = R.drawable.comic_calling_kage
        ),
        CharacterLore(
            "anti_nice_glove",
            "Anti Nice Fist",
            "The Punchy Sidekick",
            "\"ANTI NICE TL on the sleeve!\"",
            "The golden foam punch glove sporting the legendary 'ANTI NICE TL' wristband. Always ready to throw high fives, thumbs ups, and power punches.",
            listOf("Punchy", "Golden Fist", "Cheerleader", "Hype"),
            cutenessScore = 75,
            chaosScore = 80,
            appetiteScore = 30,
            imageRes = R.drawable.item_glove
        ),
        CharacterLore(
            "kero_squad",
            "The Squad",
            "The Whole Crew",
            "\"We're looking down at Kero!\"",
            "The complete ensemble featuring Kero looking up at Mita, Red Glove, yellow birds, the teal cat, and all the feline buddies together.",
            listOf("Squad Goals", "Friendship", "Poster Stars", "Chaos Crew"),
            cutenessScore = 95,
            chaosScore = 85,
            appetiteScore = 90,
            imageRes = R.drawable.poster_kero_squad
        )
    )

    val comicsList = listOf(
        ComicStory(
            "c1",
            "The Viral Reaction",
            "\"Bro your old animations are funny as fuck\"",
            "YouTube Shorts / Meme",
            R.drawable.meme_kero_shorts,
            "The hilarious screenshot celebrating Kero learning Japanese dining etiquette while the red guy loses his mind laughing!",
            "\"Say いただきます BEFORE you eat!\""
        ),
        ComicStory(
            "c2",
            "Calling 9kage on Cam",
            "The 4-Panel Comic Strip",
            "Original Strip",
            R.drawable.comic_calling_kage,
            "Red guy enjoying a snack, a blue-hat visitor arrives, dramatic screaming ensues, and emergency call to 9kage on cam is placed!",
            "\"Calling 9kage on cam right now!\""
        ),
        ComicStory(
            "c3",
            "The Squad Gathering",
            "Looking Down at Kero",
            "Group Poster",
            R.drawable.poster_kero_squad,
            "Kero gazes upwards with pure curiosity while Mita, the red glove, and all friends peek down from above.",
            "\"Kero looking up at the whole gang!\""
        ),
        ComicStory(
            "c4",
            "MIA 2026 RST Badge",
            "Official Creative Seal",
            "Emblem",
            R.drawable.badge_mia_2026,
            "The signature artistic badge representing the Mia 2026 creative era with blue spherical highlights.",
            "\"Mia.2026 RST Edition\""
        )
    )

    // Tab Navigation
    fun setTab(tab: AppTab) {
        _petState.update { it.copy(currentTab = tab) }
    }

    // Pet Interactions
    fun setSkin(skin: KeroSkin) {
        _petState.update { it.copy(skin = skin) }
        showSpeech("Yay! New look for Kero! ✨")
    }

    fun pokeKero(soundPlayer: SoundEffectPlayer? = null) {
        val quotes = listOf(
            "ケロケロ! Ribbit!",
            "Don't tickle my tummy! Hehe~",
            "Kero loves you!",
            "Bouncy frog powers activate!",
            "いただきます! Got any sushi?",
            "Sugoi! You poked me!"
        )
        soundPlayer?.playPoke()
        _petState.update {
            val newXp = it.friendshipXp + 5
            val newLevel = if (newXp >= 100) it.friendshipLevel + 1 else it.friendshipLevel
            val finalXp = if (newXp >= 100) newXp - 100 else newXp
            it.copy(
                mood = KeroMood.POKED,
                bounceTrigger = System.currentTimeMillis(),
                happiness = (it.happiness + 5).coerceAtMost(100),
                friendshipLevel = newLevel,
                friendshipXp = finalXp,
                heartCount = it.heartCount + 1
            )
        }
        showSpeech(quotes.random())

        moodResetJob?.cancel()
        moodResetJob = viewModelScope.launch {
            delay(1200)
            _petState.update { it.copy(mood = KeroMood.HAPPY) }
        }
    }

    fun petKero(soundPlayer: SoundEffectPlayer? = null) {
        soundPlayer?.playSparkle()
        _petState.update {
            it.copy(
                happiness = (it.happiness + 8).coerceAtMost(100),
                heartCount = it.heartCount + 3,
                mood = KeroMood.HAPPY
            )
        }
        showSpeech("Purrrr... wait, frogs don't purr! Kero kero! ❤️")
    }

    fun feedSnack(snack: SnackItem, soundPlayer: SoundEffectPlayer? = null) {
        soundPlayer?.playChomp()
        soundPlayer?.speak(snack.jpName)

        _petState.update {
            val newHunger = (it.hunger + snack.hungerBoost).coerceAtMost(100)
            val newHappiness = (it.happiness + snack.happinessBoost).coerceAtMost(100)
            val newXp = it.friendshipXp + 15
            val newLevel = if (newXp >= 100) it.friendshipLevel + 1 else it.friendshipLevel
            val finalXp = if (newXp >= 100) newXp - 100 else newXp

            it.copy(
                hunger = newHunger,
                happiness = newHappiness,
                mood = KeroMood.EATING,
                friendshipLevel = newLevel,
                friendshipXp = finalXp,
                selectedSnack = snack,
                bounceTrigger = System.currentTimeMillis()
            )
        }

        showSpeech(snack.soundPhrase)

        moodResetJob?.cancel()
        moodResetJob = viewModelScope.launch {
            delay(1800)
            _petState.update { it.copy(mood = KeroMood.HAPPY, selectedSnack = null) }
        }
    }

    private fun showSpeech(text: String) {
        speechJob?.cancel()
        _petState.update { it.copy(speechText = text, isSpeechVisible = true) }
        speechJob = viewModelScope.launch {
            delay(4000)
            _petState.update { it.copy(isSpeechVisible = false) }
        }
    }

    // Game 1: Catch Sushi Game
    fun startCatchGame() {
        catchGameJob?.cancel()
        _catchGameState.update {
            it.copy(
                gameState = GameState.PLAYING,
                score = 0,
                lives = 3,
                combo = 0,
                isFever = false,
                playerX = 0.5f,
                fallingItems = emptyList()
            )
        }

        catchGameJob = viewModelScope.launch {
            var nextSpawnTime = 0L
            val emojis = listOf(
                Triple("🍣", "Sushi", 10),
                Triple("🍙", "Onigiri", 15),
                Triple("🍡", "Dango", 20),
                Triple("🍜", "Ramen", 25),
                Triple("🍵", "Matcha", 15)
            )

            while (_catchGameState.value.gameState == GameState.PLAYING) {
                delay(40) // ~25 FPS game loop
                val now = System.currentTimeMillis()

                // Spawn new item
                if (now >= nextSpawnTime) {
                    val isBomb = Random.nextFloat() < 0.25f
                    val chosen = emojis.random()
                    val newItem = FallingItem(
                        id = now + Random.nextLong(1000),
                        xPercent = Random.nextFloat() * 0.8f + 0.1f,
                        yPercent = 0.0f,
                        emoji = if (isBomb) "🌶️" else chosen.first,
                        name = if (isBomb) "Spicy Bomb" else chosen.second,
                        isBomb = isBomb,
                        points = if (isBomb) 0 else chosen.third
                    )
                    _catchGameState.update { it.copy(fallingItems = it.fallingItems + newItem) }
                    nextSpawnTime = now + (if (_catchGameState.value.isFever) 500 else 850)
                }

                // Update falling items
                val current = _catchGameState.value
                val updatedItems = mutableListOf<FallingItem>()
                var newScore = current.score
                var newLives = current.lives
                var newCombo = current.combo
                var isFever = current.isFever
                var comboMsg: String? = current.comboMessage

                val fallSpeed = if (isFever) 0.035f else 0.022f

                for (item in current.fallingItems) {
                    val newY = item.yPercent + fallSpeed

                    // Check catch at bottom (around yPercent 0.82 to 0.94)
                    if (newY in 0.80f..0.94f) {
                        val distance = kotlin.math.abs(item.xPercent - current.playerX)
                        if (distance < 0.16f) { // Caught!
                            if (item.isBomb) {
                                newLives -= 1
                                newCombo = 0
                                isFever = false
                                comboMsg = "Ouch! Spicy!"
                            } else {
                                newCombo += 1
                                val multiplier = if (isFever) 2 else 1
                                newScore += item.points * multiplier
                                if (newCombo % 5 == 0) {
                                    isFever = true
                                    comboMsg = "FEVER MODE! いただきます!"
                                } else {
                                    comboMsg = "${newCombo}x COMBO!"
                                }
                            }
                            continue // Caught item removed
                        }
                    }

                    if (newY <= 1.05f) {
                        updatedItems.add(item.copy(yPercent = newY))
                    } else {
                        // Missed food item
                        if (!item.isBomb && !isFever) {
                            newCombo = 0
                        }
                    }
                }

                if (newLives <= 0) {
                    val high = maxOf(newScore, current.highScore)
                    _catchGameState.update {
                        it.copy(
                            gameState = GameState.GAME_OVER,
                            score = newScore,
                            highScore = high,
                            lives = 0,
                            fallingItems = emptyList()
                        )
                    }
                    break
                } else {
                    _catchGameState.update {
                        it.copy(
                            score = newScore,
                            lives = newLives,
                            combo = newCombo,
                            isFever = isFever,
                            fallingItems = updatedItems,
                            comboMessage = comboMsg
                        )
                    }
                }
            }
        }
    }

    fun setPlayerX(xPercent: Float) {
        _catchGameState.update { it.copy(playerX = xPercent.coerceIn(0.08f, 0.92f)) }
    }

    fun stopCatchGame() {
        catchGameJob?.cancel()
        _catchGameState.update { it.copy(gameState = GameState.IDLE, fallingItems = emptyList()) }
    }

    // Game 2: Tongue Dash (Reflex)
    fun startTongueGame() {
        tongueGameJob?.cancel()
        _tongueGameState.update {
            it.copy(
                gameState = GameState.PLAYING,
                score = 0,
                timeLeft = 20,
                activePadIndex = Random.nextInt(4)
            )
        }

        tongueGameJob = viewModelScope.launch {
            while (_tongueGameState.value.gameState == GameState.PLAYING) {
                delay(1000)
                val current = _tongueGameState.value
                val newTime = current.timeLeft - 1
                if (newTime <= 0) {
                    val high = maxOf(current.score, current.highScore)
                    _tongueGameState.update {
                        it.copy(
                            gameState = GameState.GAME_OVER,
                            timeLeft = 0,
                            highScore = high,
                            activePadIndex = -1
                        )
                    }
                    break
                } else {
                    _tongueGameState.update {
                        it.copy(
                            timeLeft = newTime,
                            activePadIndex = Random.nextInt(4)
                        )
                    }
                }
            }
        }
    }

    fun tapLilyPad(index: Int, soundPlayer: SoundEffectPlayer? = null) {
        val current = _tongueGameState.value
        if (current.gameState != GameState.PLAYING) return

        if (index == current.activePadIndex) {
            soundPlayer?.playBounce()
            val newScore = current.score + 10
            val nextPad = (0..3).filter { it != index }.random()
            _tongueGameState.update {
                it.copy(score = newScore, activePadIndex = nextPad)
            }
        } else {
            soundPlayer?.vibrate(20, 100)
        }
    }

    // Learn Japanese
    fun toggleLearned(phraseId: String) {
        _learnState.update {
            val set = it.learnedPhraseIds.toMutableSet()
            if (set.contains(phraseId)) set.remove(phraseId) else set.add(phraseId)
            it.copy(learnedPhraseIds = set)
        }
    }

    fun setLearnCategory(cat: String) {
        _learnState.update { it.copy(selectedCategory = cat) }
    }

    fun startQuiz() {
        val questions = phrasesList.shuffled().take(5)
        _learnState.update {
            it.copy(
                isQuizActive = true,
                quizQuestionIndex = 0,
                quizScore = 0,
                quizSelectedAnswer = null,
                isAnswerChecked = false,
                isQuizComplete = false
            )
        }
    }

    fun selectQuizAnswer(answer: String) {
        if (_learnState.value.isAnswerChecked) return
        _learnState.update { it.copy(quizSelectedAnswer = answer) }
    }

    fun checkQuizAnswer(soundPlayer: SoundEffectPlayer? = null) {
        val current = _learnState.value
        if (current.quizSelectedAnswer == null || current.isAnswerChecked) return
        val currentPhrase = phrasesList.getOrNull(current.quizQuestionIndex) ?: return
        val isCorrect = current.quizSelectedAnswer == currentPhrase.english

        if (isCorrect) {
            soundPlayer?.playCheer()
            _learnState.update {
                it.copy(
                    quizScore = it.quizScore + 20,
                    isAnswerChecked = true
                )
            }
        } else {
            soundPlayer?.vibrate(60, 200)
            _learnState.update { it.copy(isAnswerChecked = true) }
        }
    }

    fun nextQuizQuestion() {
        val current = _learnState.value
        val nextIdx = current.quizQuestionIndex + 1
        if (nextIdx >= 5 || nextIdx >= phrasesList.size) {
            _learnState.update { it.copy(isQuizComplete = true) }
        } else {
            _learnState.update {
                it.copy(
                    quizQuestionIndex = nextIdx,
                    quizSelectedAnswer = null,
                    isAnswerChecked = false
                )
            }
        }
    }

    fun closeQuiz() {
        _learnState.update { it.copy(isQuizActive = false) }
    }

    // Comics & Meme Creator
    fun selectComic(comic: ComicStory?) {
        _comicState.update { it.copy(selectedComic = comic) }
    }

    fun updateMemeCaption(caption: String) {
        _comicState.update { it.copy(customCaption = caption) }
    }

    fun updateMemeSticker(stickerRes: Int) {
        _comicState.update { it.copy(selectedStickerRes = stickerRes) }
    }

    fun updateMemeBg(color: Long) {
        _comicState.update { it.copy(selectedBgColor = color) }
    }

    override fun onCleared() {
        super.onCleared()
        catchGameJob?.cancel()
        tongueGameJob?.cancel()
        speechJob?.cancel()
        moodResetJob?.cancel()
    }
}
