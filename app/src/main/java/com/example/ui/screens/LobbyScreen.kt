package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.ImposterGameState
import com.example.model.Player
import com.example.ui.components.ImposterPrimaryButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.StealthVisorLogo
import com.example.ui.components.StickyBottomBar
import com.example.ui.theme.LocalImposterPalette
import com.example.ui.theme.MonoMediumStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LobbyScreen(
    state: ImposterGameState,
    onAddPlayer: (String) -> Unit,
    onRemovePlayer: (String) -> Unit,
    onDecrementImposter: () -> Unit,
    onIncrementImposter: () -> Unit,
    onOpenHowToPlay: () -> Unit,
    onDismissHowToPlay: () -> Unit,
    onChooseCategory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalImposterPalette.current
    var newPlayerName by remember { mutableStateOf("") }

    val submitPlayer = {
        val trimmed = newPlayerName.trim()
        if (trimmed.isNotEmpty()) {
            onAddPlayer(trimmed)
            newPlayerName = ""
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = palette.surface,
        bottomBar = {
            StickyBottomBar {
                ImposterPrimaryButton(
                    text = stringResource(R.string.choose_category_cta),
                    onClick = onChooseCategory,
                    testTag = "choose_category_button",
                    modifier = Modifier.widthIn(max = 560.dp)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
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
                // Top Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StealthVisorLogo()
                        Column {
                            Text(
                                text = stringResource(R.string.app_name).uppercase(),
                                style = MaterialTheme.typography.displayMedium.copy(
                                    letterSpacing = 2.5.sp
                                ),
                                color = palette.onSurface
                            )
                            Text(
                                text = stringResource(R.string.app_subtitle),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 1.4.sp
                                ),
                                color = palette.onSurfaceMuted
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenHowToPlay,
                        shape = CircleShape,
                        color = palette.surfaceContainer,
                        border = BorderStroke(1.dp, palette.outline),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .testTag("how_to_play_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                contentDescription = stringResource(R.string.how_to_play),
                                tint = palette.onSurfaceContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Players Card
                Surface(
                    color = palette.surfaceContainer,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, palette.outline),
                    modifier = Modifier.fillMaxWidth()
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
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = stringResource(R.string.players_title),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = palette.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.players_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.onSurfaceMuted
                                )
                            }

                            Surface(
                                color = palette.primaryContainer,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.5f)),
                                modifier = Modifier.testTag("player_count_pill")
                            ) {
                                val count = state.players.size
                                val countText = if (count == 1) "1 Player" else "$count Players"
                                Text(
                                    text = countText,
                                    style = MonoMediumStyle.copy(fontSize = 13.sp),
                                    color = palette.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        // Player Chips FlowRow
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.players.forEach { player ->
                                PlayerLobbyChip(
                                    player = player,
                                    canRemove = state.players.size > 3,
                                    onRemove = { onRemovePlayer(player.id) }
                                )
                            }
                        }

                        // Add Player Input Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(CircleShape)
                                    .background(palette.surfaceMuted)
                                    .border(1.dp, palette.outline, CircleShape)
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (newPlayerName.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.add_player_hint),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.onSurfaceMuted
                                    )
                                }
                                BasicTextField(
                                    value = newPlayerName,
                                    onValueChange = { if (it.length <= 16) newPlayerName = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = palette.onSurface
                                    ),
                                    cursorBrush = SolidColor(palette.primaryGlow),
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Words,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = { submitPlayer() }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("add_player_input")
                                )
                            }

                            Surface(
                                onClick = submitPlayer,
                                shape = CircleShape,
                                color = palette.surfaceContainerHigh,
                                border = BorderStroke(1.dp, palette.outlineStrong),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(48.dp)
                                    .testTag("add_player_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = stringResource(R.string.add_player_cd),
                                        tint = palette.onSurface,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Imposter Count Stepper Card
                Surface(
                    color = palette.surfaceContainer,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, palette.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(palette.imposterContainer)
                                        .border(
                                            1.dp,
                                            palette.imposter.copy(alpha = 0.4f),
                                            RoundedCornerShape(14.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TheaterComedy,
                                        contentDescription = null,
                                        tint = palette.imposter,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Column {
                                    Text(
                                        text = stringResource(R.string.imposter_count_title),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = palette.onSurface
                                    )
                                    Text(
                                        text = stringResource(R.string.imposter_count_subtitle),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.onSurfaceMuted
                                    )
                                }
                            }

                            // Stepper Pill
                            Surface(
                                color = palette.surfaceMuted,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, palette.outline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        onClick = onDecrementImposter,
                                        enabled = state.imposterCount > 1,
                                        shape = CircleShape,
                                        color = palette.surfaceContainerHigh,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("decrease_imposter_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Remove,
                                                contentDescription = stringResource(R.string.decrease_imposter_cd),
                                                tint = if (state.imposterCount > 1) palette.onSurface else palette.onSurfaceMuted.copy(alpha = 0.4f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = state.imposterCount.toString(),
                                        style = MonoMediumStyle,
                                        color = palette.imposter,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .width(22.dp)
                                            .testTag("imposter_count_value")
                                    )

                                    Surface(
                                        onClick = onIncrementImposter,
                                        enabled = state.imposterCount < state.maxImposters,
                                        shape = CircleShape,
                                        color = palette.surfaceContainerHigh,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("increase_imposter_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Add,
                                                contentDescription = stringResource(R.string.increase_imposter_cd),
                                                tint = if (state.imposterCount < state.maxImposters) palette.onSurface else palette.onSurfaceMuted.copy(alpha = 0.4f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Info Banner
                        Surface(
                            color = palette.imposterContainer.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, palette.imposter.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = palette.imposter,
                                    modifier = Modifier.size(18.dp)
                                )
                                val warningText = if (state.imposterCount == 1) {
                                    "1 Imposter is ideal for 4–6 players."
                                } else {
                                    "${state.imposterCount} Imposters raise the stakes for 7+ players."
                                }
                                Text(
                                    text = warningText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.onImposterContainer
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (state.showHowToPlay) {
        HowToPlayDialog(onDismiss = onDismissHowToPlay)
    }
}

@Composable
private fun PlayerLobbyChip(
    player: Player,
    canRemove: Boolean,
    onRemove: () -> Unit
) {
    val palette = LocalImposterPalette.current
    Surface(
        color = palette.surfaceContainerHigh,
        shape = CircleShape,
        border = BorderStroke(1.dp, palette.outlineStrong),
        modifier = Modifier.testTag("player_chip_${player.name}")
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PlayerAvatar(
                initial = player.initial,
                colorTone = player.colorTone,
                size = 28.dp,
                textStyle = MaterialTheme.typography.labelMedium
            )
            Text(
                text = player.name,
                style = MaterialTheme.typography.labelMedium,
                color = palette.onSurface
            )
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .clickable(enabled = canRemove, onClick = onRemove)
                    .testTag("remove_player_${player.name}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.remove_player_cd, player.name),
                    tint = if (canRemove) palette.onSurfaceMuted else palette.onSurfaceMuted.copy(alpha = 0.25f),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun HowToPlayDialog(onDismiss: () -> Unit) {
    val palette = LocalImposterPalette.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = palette.surfaceContainer,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, palette.outlineStrong),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 420.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.how_to_play),
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.onSurface
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(palette.surfaceContainerHigh)
                            .testTag("close_how_to_play_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.close_cd),
                            tint = palette.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf(
                        R.string.how_to_play_step_1,
                        R.string.how_to_play_step_2,
                        R.string.how_to_play_step_3,
                        R.string.how_to_play_step_4
                    ).forEach { stepRes ->
                        Text(
                            text = stringResource(stepRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.onSurfaceContainer
                        )
                    }
                }

                ImposterPrimaryButton(
                    text = stringResource(R.string.got_it),
                    onClick = onDismiss,
                    testTag = "got_it_how_to_play_button"
                )
            }
        }
    }
}
