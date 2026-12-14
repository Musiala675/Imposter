package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.WordDecks
import com.example.model.GameStage
import com.example.ui.screens.CategorySelectionScreen
import com.example.ui.screens.DiscussionScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.PrivacyCurtainScreen
import com.example.ui.screens.RoleRevealScreen
import com.example.ui.screens.VotingScreen
import com.example.ui.theme.ImposterTheme
import com.example.ui.theme.LocalImposterPalette
import com.example.ui.theme.SurfaceObsidian
import com.example.viewmodel.ImposterGameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val darkScrim = SurfaceObsidian.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(darkScrim),
            navigationBarStyle = SystemBarStyle.dark(darkScrim)
        )
        setContent {
            ImposterTheme {
                ImposterApp()
            }
        }
    }
}

@Composable
fun ImposterApp(
    gameViewModel: ImposterGameViewModel = viewModel()
) {
    val state by gameViewModel.uiState.collectAsStateWithLifecycle()
    val palette = LocalImposterPalette.current
    var showLeaveRoundConfirm by remember { mutableStateOf(false) }

    val inActiveRound = state.stage == GameStage.PRIVACY_CURTAIN ||
        state.stage == GameStage.ROLE_REVEAL ||
        state.stage == GameStage.DISCUSSION ||
        state.stage == GameStage.VOTING

    BackHandler(enabled = inActiveRound) {
        showLeaveRoundConfirm = true
    }

    Surface(
        color = palette.surface,
        modifier = Modifier.fillMaxSize()
    ) {
        AnimatedContent(
            targetState = Pair(state.stage, state.currentRevealIndex),
            transitionSpec = {
                fadeIn(tween(200)) togetherWith fadeOut(tween(160))
            },
            label = "game_stage_transition"
        ) { (stage, _) ->
            when (stage) {
                GameStage.LOBBY -> {
                    LobbyScreen(
                        state = state,
                        onAddPlayer = gameViewModel::addPlayer,
                        onRemovePlayer = gameViewModel::removePlayer,
                        onDecrementImposter = gameViewModel::decrementImposters,
                        onIncrementImposter = gameViewModel::incrementImposters,
                        onOpenHowToPlay = gameViewModel::openHowToPlay,
                        onDismissHowToPlay = gameViewModel::dismissHowToPlay,
                        onChooseCategory = gameViewModel::goToCategorySelection
                    )
                }

                GameStage.CATEGORY_SELECTION -> {
                    CategorySelectionScreen(
                        selectedCategoryId = state.selectedCategoryId,
                        onSelectCategory = gameViewModel::selectCategory,
                        onMixAllRandom = gameViewModel::mixAllRandomCategory,
                        onBack = gameViewModel::backToLobby,
                        onStartRound = gameViewModel::startRound
                    )
                }

                GameStage.PRIVACY_CURTAIN -> {
                    val currentPlayer = state.currentPlayerToReveal
                    if (currentPlayer != null) {
                        PrivacyCurtainScreen(
                            player = currentPlayer,
                            playerIndex = state.currentRevealIndex,
                            totalPlayers = state.players.size,
                            onRevealRole = gameViewModel::revealCurrentRole
                        )
                    }
                }

                GameStage.ROLE_REVEAL -> {
                    val currentPlayer = state.currentPlayerToReveal
                    if (currentPlayer != null) {
                        val category = WordDecks.byId(state.selectedCategoryId)
                        val fellowImposters = if (state.isCurrentPlayerImposter) {
                            state.players.filter { it.id in state.imposterIds && it.id != currentPlayer.id }
                        } else {
                            emptyList()
                        }
                        RoleRevealScreen(
                            player = currentPlayer,
                            isImposter = state.isCurrentPlayerImposter,
                            category = category,
                            secretWord = state.secretWord,
                            fellowImposters = fellowImposters,
                            onHideAndPass = gameViewModel::hideAndPassToNext
                        )
                    }
                }

                GameStage.DISCUSSION -> {
                    val category = WordDecks.byId(state.selectedCategoryId)
                    DiscussionScreen(
                        roundNumber = state.roundNumber,
                        category = category,
                        timerSecondsLeft = state.timerSecondsLeft,
                        isTimerRunning = state.isTimerRunning,
                        currentPair = state.currentPair,
                        onToggleTimer = gameViewModel::toggleTimer,
                        onResetTimer = gameViewModel::resetTimer,
                        onNextPair = gameViewModel::nextQuestionPair,
                        onStartVoting = gameViewModel::startVoting
                    )
                }

                GameStage.VOTING -> {
                    VotingScreen(
                        state = state,
                        onSelectSuspect = gameViewModel::selectSuspect,
                        onRevealImposter = gameViewModel::revealImposter,
                        onPickGuess = gameViewModel::pickFinalGuess,
                        onPlayAgain = gameViewModel::playAgain
                    )
                }
            }
        }
    }

    if (showLeaveRoundConfirm) {
        LeaveRoundDialog(
            onStay = { showLeaveRoundConfirm = false },
            onLeave = {
                showLeaveRoundConfirm = false
                gameViewModel.backToLobby()
            }
        )
    }
}

@Composable
private fun LeaveRoundDialog(
    onStay: () -> Unit,
    onLeave: () -> Unit
) {
    val palette = LocalImposterPalette.current
    Dialog(onDismissRequest = onStay) {
        Surface(
            color = palette.surfaceContainer,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, palette.outlineStrong),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Leave Current Round?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.onSurface
                )
                Text(
                    text = "Returning to the lobby will end this round and reset everyone's secret roles.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.onSurfaceContainer
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onStay,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, palette.outlineStrong),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Stay",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.onSurface
                        )
                    }
                    Button(
                        onClick = onLeave,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.imposter,
                            contentColor = palette.onImposter
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "End Round",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
