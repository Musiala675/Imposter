package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ImposterPalette

enum class AvatarColorTone {
    PRIMARY,
    CYAN,
    PINK,
    AMBER,
    CREWMATE,
    BLUE,
    LIME;

    fun background(palette: ImposterPalette): Color = when (this) {
        PRIMARY -> palette.primary
        CYAN -> palette.cyan
        PINK -> palette.pink
        AMBER -> palette.amber
        CREWMATE -> palette.crewmate
        BLUE -> palette.blue
        LIME -> palette.lime
    }

    fun content(palette: ImposterPalette): Color = when (this) {
        PRIMARY -> palette.onPrimary
        CYAN -> palette.onCyan
        PINK -> palette.onPink
        AMBER -> palette.onAmber
        CREWMATE -> palette.onCrewmate
        BLUE -> palette.onBlue
        LIME -> palette.onLime
    }
}

data class Player(
    val id: String,
    val name: String,
    val colorTone: AvatarColorTone
) {
    val initial: String
        get() = name.trim().firstOrNull()?.uppercase() ?: "?"
}

enum class CategoryId {
    ANIME,
    TV_MOVIES,
    FOOTBALL,
    FOOD_DRINKS,
    VIDEO_GAMES,
    COUNTRIES_CITIES,
    CELEBRITIES_ATHLETES,
    ANIMALS
}

data class WordCategory(
    val id: CategoryId,
    val title: String,
    val displayedWordCount: Int,
    val words: List<String>
)

data class QuestionPair(
    val asker: Player,
    val target: Player
)

enum class GameStage {
    LOBBY,
    CATEGORY_SELECTION,
    PRIVACY_CURTAIN,
    ROLE_REVEAL,
    DISCUSSION,
    VOTING
}

enum class GuessOutcome {
    PENDING,
    IMPOSTER_STOLE_WIN,
    CREWMATES_WIN
}

data class ImposterGameState(
    val stage: GameStage = GameStage.LOBBY,
    val players: List<Player> = emptyList(),
    val imposterCount: Int = 1,
    val selectedCategoryId: CategoryId = CategoryId.ANIME,
    val roundNumber: Int = 1,
    val currentRevealIndex: Int = 0,
    val imposterIds: Set<String> = emptySet(),
    val secretWord: String = "",
    val timerSecondsLeft: Int = 180,
    val isTimerRunning: Boolean = false,
    val questionPairs: List<QuestionPair> = emptyList(),
    val currentPairIndex: Int = 0,
    val votesByPlayerId: Map<String, Int> = emptyMap(),
    val selectedSuspectId: String? = null,
    val isImposterRevealed: Boolean = false,
    val guessOptions: List<String> = emptyList(),
    val selectedGuessWord: String? = null,
    val guessOutcome: GuessOutcome = GuessOutcome.PENDING,
    val showHowToPlay: Boolean = false
) {
    val maxImposters: Int
        get() = minOf(3, maxOf(1, (players.size - 1) / 2))

    val currentPlayerToReveal: Player?
        get() = players.getOrNull(currentRevealIndex)

    val isCurrentPlayerImposter: Boolean
        get() = currentPlayerToReveal?.id?.let { it in imposterIds } == true

    val currentPair: QuestionPair?
        get() = questionPairs.getOrNull(currentPairIndex)
}
