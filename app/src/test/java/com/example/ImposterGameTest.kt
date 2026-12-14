package com.example

import com.example.data.WordDecks
import com.example.model.CategoryId
import com.example.model.GameStage
import com.example.model.GuessOutcome
import com.example.viewmodel.ImposterGameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImposterGameTest {

    @Test
    fun `lobby enforces minimum 3 players and clamps imposters`() {
        val vm = ImposterGameViewModel()
        assertEquals(5, vm.uiState.value.players.size)
        assertEquals(1, vm.uiState.value.imposterCount)

        vm.addPlayer("Zayd")
        vm.addPlayer("Maya")
        assertEquals(7, vm.uiState.value.players.size)

        vm.incrementImposters()
        vm.incrementImposters()
        assertEquals(3, vm.uiState.value.imposterCount)

        // Remove down to 3 players
        repeat(6) {
            val firstId = vm.uiState.value.players.first().id
            vm.removePlayer(firstId)
        }
        assertEquals(3, vm.uiState.value.players.size)
        assertEquals(1, vm.uiState.value.imposterCount)
    }

    @Test
    fun `full round loop distributes roles and resolves voting guess`() {
        val vm = ImposterGameViewModel()
        vm.goToCategorySelection()
        assertEquals(GameStage.CATEGORY_SELECTION, vm.uiState.value.stage)

        vm.selectCategory(CategoryId.VIDEO_GAMES)
        vm.startRound()

        val initialRound = vm.uiState.value
        assertEquals(GameStage.PRIVACY_CURTAIN, initialRound.stage)
        assertEquals(1, initialRound.imposterIds.size)
        assertTrue(WordDecks.byId(CategoryId.VIDEO_GAMES).words.contains(initialRound.secretWord))
        assertEquals(4, initialRound.guessOptions.size)
        assertTrue(initialRound.guessOptions.contains(initialRound.secretWord))

        // Pass phone through all 5 players
        repeat(5) { idx ->
            assertEquals(GameStage.PRIVACY_CURTAIN, vm.uiState.value.stage)
            assertEquals(idx, vm.uiState.value.currentRevealIndex)
            vm.revealCurrentRole()
            assertEquals(GameStage.ROLE_REVEAL, vm.uiState.value.stage)
            vm.hideAndPassToNext()
        }

        // Discussion phase
        assertEquals(GameStage.DISCUSSION, vm.uiState.value.stage)
        assertEquals(5, vm.uiState.value.questionPairs.size)
        val firstPair = vm.uiState.value.currentPair
        vm.nextQuestionPair()
        assertFalse(firstPair == vm.uiState.value.currentPair)

        // Voting & Dramatic Reveal
        vm.startVoting()
        assertEquals(GameStage.VOTING, vm.uiState.value.stage)

        val imposterId = vm.uiState.value.imposterIds.first()
        vm.selectSuspect(imposterId)
        vm.revealImposter()
        assertTrue(vm.uiState.value.isImposterRevealed)

        val secretWord = vm.uiState.value.secretWord
        vm.pickFinalGuess(secretWord)
        assertEquals(GuessOutcome.IMPOSTER_STOLE_WIN, vm.uiState.value.guessOutcome)

        // Play again preserves players and increments round
        vm.playAgain()
        assertEquals(GameStage.LOBBY, vm.uiState.value.stage)
        assertEquals(2, vm.uiState.value.roundNumber)
        assertEquals(5, vm.uiState.value.players.size)
    }
}
