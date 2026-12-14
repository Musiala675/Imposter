package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.WordDecks
import com.example.model.AvatarColorTone
import com.example.model.CategoryId
import com.example.model.GameStage
import com.example.model.GuessOutcome
import com.example.model.ImposterGameState
import com.example.model.Player
import com.example.model.QuestionPair
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class ImposterGameViewModel : ViewModel() {

    private val defaultPlayers = listOf(
        Player(id = "p_sarah", name = "Sarah", colorTone = AvatarColorTone.PRIMARY),
        Player(id = "p_omar", name = "Omar", colorTone = AvatarColorTone.CYAN),
        Player(id = "p_layla", name = "Layla", colorTone = AvatarColorTone.PINK),
        Player(id = "p_tariq", name = "Tariq", colorTone = AvatarColorTone.AMBER),
        Player(id = "p_noor", name = "Noor", colorTone = AvatarColorTone.CREWMATE)
    )

    private var colorCycleIndex = 5
    private var timerJob: Job? = null
    private var lastSecretWord: String? = null

    private val _uiState = MutableStateFlow(
        ImposterGameState(
            players = defaultPlayers,
            imposterCount = 1,
            selectedCategoryId = CategoryId.ANIME
        )
    )
    val uiState: StateFlow<ImposterGameState> = _uiState.asStateFlow()

    fun addPlayer(rawName: String) {
        val trimmed = rawName.trim().take(16)
        if (trimmed.isEmpty()) return

        val tones = AvatarColorTone.entries
        val tone = tones[colorCycleIndex % tones.size]
        colorCycleIndex++

        val newPlayer = Player(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            colorTone = tone
        )

        _uiState.update { state ->
            if (state.players.size >= 12) return@update state
            val updatedPlayers = state.players + newPlayer
            val maxImp = minOf(3, maxOf(1, (updatedPlayers.size - 1) / 2))
            state.copy(
                players = updatedPlayers,
                imposterCount = state.imposterCount.coerceIn(1, maxImp)
            )
        }
    }

    fun removePlayer(playerId: String) {
        _uiState.update { state ->
            if (state.players.size <= 3) return@update state
            val updatedPlayers = state.players.filterNot { it.id == playerId }
            val maxImp = minOf(3, maxOf(1, (updatedPlayers.size - 1) / 2))
            state.copy(
                players = updatedPlayers,
                imposterCount = state.imposterCount.coerceIn(1, maxImp)
            )
        }
    }

    fun incrementImposters() {
        _uiState.update { state ->
            val next = (state.imposterCount + 1).coerceAtMost(state.maxImposters)
            state.copy(imposterCount = next)
        }
    }

    fun decrementImposters() {
        _uiState.update { state ->
            val next = (state.imposterCount - 1).coerceAtLeast(1)
            state.copy(imposterCount = next)
        }
    }

    fun openHowToPlay() {
        _uiState.update { it.copy(showHowToPlay = true) }
    }

    fun dismissHowToPlay() {
        _uiState.update { it.copy(showHowToPlay = false) }
    }

    fun goToCategorySelection() {
        _uiState.update { it.copy(stage = GameStage.CATEGORY_SELECTION) }
    }

    fun backToLobby() {
        stopTimer()
        _uiState.update { it.copy(stage = GameStage.LOBBY) }
    }

    fun selectCategory(categoryId: CategoryId) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun mixAllRandomCategory() {
        _uiState.update { state ->
            val allIds = WordDecks.categories.map { it.id }
            val candidates = allIds.filter { it != state.selectedCategoryId }
            val picked = (candidates.ifEmpty { allIds }).random()
            state.copy(selectedCategoryId = picked)
        }
    }

    fun startRound() {
        stopTimer()
        _uiState.update { state ->
            val category = WordDecks.byId(state.selectedCategoryId)
            val wordCandidates = category.words.filter { it != lastSecretWord }.ifEmpty { category.words }
            val chosenWord = wordCandidates.random()
            lastSecretWord = chosenWord

            val effectiveImposterCount = state.imposterCount.coerceIn(1, state.maxImposters)
            val chosenImposters = state.players
                .shuffled()
                .take(effectiveImposterCount)
                .map { it.id }
                .toSet()

            val pairs = buildQuestionPairs(state.players)
            val decoys = category.words
                .filter { it != chosenWord }
                .shuffled()
                .take(3)
            val guessOptions = (listOf(chosenWord) + decoys).shuffled()

            state.copy(
                stage = GameStage.PRIVACY_CURTAIN,
                currentRevealIndex = 0,
                imposterIds = chosenImposters,
                secretWord = chosenWord,
                timerSecondsLeft = DISCUSSION_DURATION_SECONDS,
                isTimerRunning = false,
                questionPairs = pairs,
                currentPairIndex = 0,
                votesByPlayerId = emptyMap(),
                selectedSuspectId = null,
                isImposterRevealed = false,
                guessOptions = guessOptions,
                selectedGuessWord = null,
                guessOutcome = GuessOutcome.PENDING
            )
        }
    }

    fun revealCurrentRole() {
        _uiState.update { state ->
            if (state.stage != GameStage.PRIVACY_CURTAIN) return@update state
            state.copy(stage = GameStage.ROLE_REVEAL)
        }
    }

    fun hideAndPassToNext() {
        val currentState = _uiState.value
        if (currentState.stage != GameStage.ROLE_REVEAL) return

        val nextIndex = currentState.currentRevealIndex + 1
        if (nextIndex < currentState.players.size) {
            _uiState.update {
                it.copy(
                    stage = GameStage.PRIVACY_CURTAIN,
                    currentRevealIndex = nextIndex
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    stage = GameStage.DISCUSSION,
                    timerSecondsLeft = DISCUSSION_DURATION_SECONDS,
                    isTimerRunning = true
                )
            }
            startTimerLoop()
        }
    }

    fun toggleTimer() {
        val currentlyRunning = _uiState.value.isTimerRunning
        if (currentlyRunning) {
            stopTimer()
            _uiState.update { it.copy(isTimerRunning = false) }
        } else {
            if (_uiState.value.timerSecondsLeft == 0) {
                _uiState.update { it.copy(timerSecondsLeft = DISCUSSION_DURATION_SECONDS) }
            }
            _uiState.update { it.copy(isTimerRunning = true) }
            startTimerLoop()
        }
    }

    fun resetTimer() {
        _uiState.update { it.copy(timerSecondsLeft = DISCUSSION_DURATION_SECONDS) }
    }

    fun nextQuestionPair() {
        _uiState.update { state ->
            if (state.questionPairs.isEmpty()) return@update state
            val nextIdx = (state.currentPairIndex + 1) % state.questionPairs.size
            state.copy(currentPairIndex = nextIdx)
        }
    }

    fun startVoting() {
        stopTimer()
        _uiState.update {
            it.copy(
                stage = GameStage.VOTING,
                isTimerRunning = false
            )
        }
    }

    fun selectSuspect(playerId: String) {
        _uiState.update { state ->
            if (state.isImposterRevealed) return@update state
            val updatedVotes = state.players.associate { p ->
                p.id to if (p.id == playerId) 1 else 0
            }
            state.copy(
                selectedSuspectId = playerId,
                votesByPlayerId = updatedVotes
            )
        }
    }

    fun revealImposter() {
        _uiState.update { state ->
            state.copy(isImposterRevealed = true)
        }
    }

    fun pickFinalGuess(word: String) {
        _uiState.update { state ->
            if (state.guessOutcome != GuessOutcome.PENDING) return@update state
            val outcome = if (word == state.secretWord) {
                GuessOutcome.IMPOSTER_STOLE_WIN
            } else {
                GuessOutcome.CREWMATES_WIN
            }
            state.copy(
                selectedGuessWord = word,
                guessOutcome = outcome
            )
        }
    }

    fun playAgain() {
        stopTimer()
        _uiState.update { state ->
            state.copy(
                stage = GameStage.LOBBY,
                roundNumber = state.roundNumber + 1,
                currentRevealIndex = 0,
                imposterIds = emptySet(),
                secretWord = "",
                votesByPlayerId = emptyMap(),
                selectedSuspectId = null,
                isImposterRevealed = false,
                selectedGuessWord = null,
                guessOutcome = GuessOutcome.PENDING
            )
        }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                var shouldStop = false
                _uiState.update { state ->
                    if (!state.isTimerRunning || state.stage != GameStage.DISCUSSION) {
                        shouldStop = true
                        state
                    } else if (state.timerSecondsLeft > 1) {
                        state.copy(timerSecondsLeft = state.timerSecondsLeft - 1)
                    } else {
                        shouldStop = true
                        state.copy(timerSecondsLeft = 0, isTimerRunning = false)
                    }
                }
                if (shouldStop) break
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun buildQuestionPairs(players: List<Player>): List<QuestionPair> {
        if (players.size < 2) return emptyList()
        val shuffled = players.shuffled()
        return shuffled.mapIndexed { index, asker ->
            val target = shuffled[(index + 1) % shuffled.size]
            QuestionPair(asker = asker, target = target)
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
    }

    companion object {
        const val DISCUSSION_DURATION_SECONDS = 180
    }
}
