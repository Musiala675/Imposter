package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GuessOutcome
import com.example.model.ImposterGameState
import com.example.model.Player
import com.example.ui.components.ImposterPrimaryButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.StickyBottomBar
import com.example.ui.theme.LocalImposterPalette
import com.example.ui.theme.MonoSmallStyle

@Composable
fun VotingScreen(
    state: ImposterGameState,
    onSelectSuspect: (String) -> Unit,
    onRevealImposter: () -> Unit,
    onPickGuess: (String) -> Unit,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalImposterPalette.current
    val imposters = state.players.filter { it.id in state.imposterIds }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = palette.surface,
        bottomBar = {
            StickyBottomBar {
                if (state.isImposterRevealed) {
                    ImposterPrimaryButton(
                        text = stringResource(R.string.play_again_cta),
                        onClick = onPlayAgain,
                        leadingIcon = Icons.Rounded.Replay,
                        testTag = "play_again_button",
                        modifier = Modifier.widthIn(max = 560.dp)
                    )
                } else {
                    ImposterPrimaryButton(
                        text = stringResource(R.string.reveal_imposter_cta),
                        onClick = onRevealImposter,
                        enabled = state.selectedSuspectId != null,
                        containerColor = palette.imposter,
                        contentColor = palette.onImposter,
                        testTag = "reveal_imposter_button",
                        modifier = Modifier.widthIn(max = 560.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header
                Column(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.voting_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = palette.onSurface
                    )
                    Text(
                        text = stringResource(R.string.voting_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.onSurfaceMuted
                    )
                }

                // 2-Column Player Avatar Voting Grid
                val rows = state.players.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { player ->
                                val isSelected = state.selectedSuspectId == player.id
                                val voteCount = state.votesByPlayerId[player.id] ?: 0
                                VotePlayerCard(
                                    player = player,
                                    isSelected = isSelected,
                                    voteCount = voteCount,
                                    enabled = !state.isImposterRevealed,
                                    onClick = { onSelectSuspect(player.id) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Dramatic Reveal Spotlight Card
                AnimatedVisibility(
                    visible = state.isImposterRevealed,
                    enter = fadeIn() + expandVertically()
                ) {
                    DramaticRevealSpotlightCard(
                        imposters = imposters,
                        secretWord = state.secretWord,
                        guessOptions = state.guessOptions,
                        selectedGuessWord = state.selectedGuessWord,
                        guessOutcome = state.guessOutcome,
                        wasSuspectImposter = state.selectedSuspectId in state.imposterIds,
                        onPickGuess = onPickGuess
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun VotePlayerCard(
    player: Player,
    isSelected: Boolean,
    voteCount: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalImposterPalette.current

    Surface(
        onClick = onClick,
        enabled = enabled,
        color = palette.surfaceContainer,
        shape = RoundedCornerShape(24.dp),
        border = if (isSelected) {
            BorderStroke(2.dp, palette.imposter)
        } else {
            BorderStroke(1.dp, palette.outline)
        },
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("vote_card_${player.name}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlayerAvatar(
                    initial = player.initial,
                    colorTone = player.colorTone,
                    size = 40.dp,
                    textStyle = MaterialTheme.typography.headlineSmall,
                    overrideBackground = if (isSelected) palette.imposter else null,
                    overrideContent = if (isSelected) palette.onImposter else null
                )

                // Radio Ring
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) palette.imposter else palette.surfaceContainer)
                        .border(
                            width = 2.dp,
                            color = if (isSelected) palette.imposter else palette.outlineStrong,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(palette.onImposter)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.onSurface,
                    modifier = Modifier.weight(1f)
                )
                val votesLabel = if (voteCount == 1) "1 vote" else "$voteCount votes"
                Text(
                    text = votesLabel,
                    style = MonoSmallStyle,
                    color = if (isSelected) palette.imposter else palette.onSurfaceMuted
                )
            }
        }
    }
}

@Composable
private fun DramaticRevealSpotlightCard(
    imposters: List<Player>,
    secretWord: String,
    guessOptions: List<String>,
    selectedGuessWord: String?,
    guessOutcome: GuessOutcome,
    wasSuspectImposter: Boolean,
    onPickGuess: (String) -> Unit
) {
    val palette = LocalImposterPalette.current
    val primaryImposter = imposters.firstOrNull()
    val imposterNames = imposters.joinToString(", ") { it.name }

    Surface(
        color = palette.surfaceContainer,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, palette.imposter.copy(alpha = 0.8f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dramatic_reveal_card")
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (primaryImposter != null) {
                        PlayerAvatar(
                            initial = primaryImposter.initial,
                            colorTone = primaryImposter.colorTone,
                            size = 48.dp,
                            textStyle = MaterialTheme.typography.headlineMedium,
                            overrideBackground = palette.imposter,
                            overrideContent = palette.onImposter
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(
                                if (imposters.size > 1) R.string.the_imposters_were
                                else R.string.the_imposter_was
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.4.sp
                            ),
                            color = palette.imposter
                        )
                        Text(
                            text = imposterNames,
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.onSurface,
                            modifier = Modifier.testTag("revealed_imposter_name")
                        )
                    }
                }

                Surface(
                    color = palette.crewmateContainer,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, palette.crewmate.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = secretWord,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.onCrewmateContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (!wasSuspectImposter) {
                Surface(
                    color = palette.imposterContainer.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.imposter.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "The group voted out a Crewmate! $imposterNames slipped past the vote.",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.onImposterContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = palette.outline)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.imposter_final_guess),
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.onSurface
                    )

                    val (statusText, statusColor) = when (guessOutcome) {
                        GuessOutcome.PENDING -> stringResource(R.string.steal_the_win) to palette.onSurfaceMuted
                        GuessOutcome.IMPOSTER_STOLE_WIN -> stringResource(R.string.imposter_stole_win) to palette.imposter
                        GuessOutcome.CREWMATES_WIN -> stringResource(R.string.crewmates_win) to palette.crewmate
                    }

                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        modifier = Modifier.testTag("guess_status_text")
                    )
                }

                val optionRows = guessOptions.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    optionRows.forEach { rowOptions ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowOptions.forEach { option ->
                                val isPicked = option == selectedGuessWord
                                val isActualSecret = option == secretWord
                                val hasOutcome = guessOutcome != GuessOutcome.PENDING

                                val (bgColor, borderColor, textColor) = when {
                                    isPicked && isActualSecret -> Triple(
                                        palette.crewmateContainer,
                                        palette.crewmate,
                                        palette.onCrewmateContainer
                                    )
                                    isPicked && !isActualSecret -> Triple(
                                        palette.imposterContainer,
                                        palette.imposter,
                                        palette.onImposterContainer
                                    )
                                    hasOutcome && isActualSecret -> Triple(
                                        palette.crewmateContainer.copy(alpha = 0.5f),
                                        palette.crewmate.copy(alpha = 0.6f),
                                        palette.onCrewmateContainer
                                    )
                                    else -> Triple(
                                        palette.surfaceMuted,
                                        palette.outline,
                                        palette.onSurface
                                    )
                                }

                                Surface(
                                    onClick = { onPickGuess(option) },
                                    enabled = !hasOutcome,
                                    color = bgColor,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, borderColor),
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .minimumInteractiveComponentSize()
                                        .testTag("guess_option_$option")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = textColor
                                        )
                                    }
                                }
                            }
                            if (rowOptions.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
