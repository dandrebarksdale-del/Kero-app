package com.example

import androidx.annotation.DrawableRes

enum class AppTab(val title: String, val jpTitle: String) {
    PET("Kero", "ケロ"),
    GAMES("Arcade", "あそぶ"),
    LEARN("Japanese", "にほんご"),
    CAST("Universe", "なかま"),
    COMICS("Comics", "まんが")
}

enum class KeroSkin(val label: String, val subtitle: String, @DrawableRes val imageRes: Int) {
    CLASSIC("Classic Kero", "The original wide-eyed frog", R.drawable.kero_main),
    MITA_KERO("Mita-Kero", "Purple haired cutie form", R.drawable.kero_mita),
    GOLDEN("Golden Kero", "Star of the Squad poster", R.drawable.kero_main) // can apply golden tint or styling
}

enum class KeroMood {
    HAPPY,
    EATING,
    POKED,
    CHEERING,
    DANCING
}

data class SnackItem(
    val id: String,
    val name: String,
    val jpName: String,
    val emoji: String,
    val hungerBoost: Int,
    val happinessBoost: Int,
    val soundPhrase: String
)

data class JapanesePhrase(
    val id: String,
    val japanese: String,
    val romaji: String,
    val english: String,
    val category: String,
    val culturalNote: String,
    val audioText: String
)

data class CharacterLore(
    val id: String,
    val name: String,
    val role: String,
    val quote: String,
    val bio: String,
    val tags: List<String>,
    val cutenessScore: Int,
    val chaosScore: Int,
    val appetiteScore: Int,
    @DrawableRes val imageRes: Int
)

data class ComicStory(
    val id: String,
    val title: String,
    val subtitle: String,
    val dateText: String,
    @DrawableRes val imageRes: Int,
    val description: String,
    val memeQuote: String
)
