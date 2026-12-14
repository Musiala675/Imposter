package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Player
import com.example.ui.theme.LocalImposterPalette
import com.example.ui.theme.MonoMediumStyle
import kotlinx.coroutines.launch

@Composable
fun PrivacyCurtainScreen(
    player: Player,
    playerIndex: Int,
    totalPlayers: Int,
    onRevealRole: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalImposterPalette.current
    val scope = rememberCoroutineScope()
    var isHolding by remember(player.id) { mutableStateOf(false) }
    val holdProgress = remember(player.id) { Animatable(0f) }

    val pulseTransition = rememberInfiniteTransition(label = "avatar_pulse")
    val outerPulse by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "outer_ring_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.surface),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Progress Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = palette.surfaceContainer,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, palette.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VisibilityOff,
                            contentDescription = null,
                            tint = palette.primaryGlow,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.privacy_screen_badge),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.onSurfaceContainer
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.player_of_total, playerIndex + 1, totalPlayers),
                    style = MonoMediumStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
                    color = palette.onSurfaceMuted,
                    modifier = Modifier.testTag("privacy_player_counter")
                )
            }

            // Center Focus: Glowing Avatar Badge & Instruction
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.padding(vertical = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .scale(outerPulse)
                        .clip(CircleShape)
                        .background(palette.primaryContainer.copy(alpha = 0.55f))
                        .border(1.dp, palette.primary.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(112.dp)
                            .clip(CircleShape)
                            .background(palette.primary)
                            .border(2.dp, palette.primaryGlow, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = player.initial,
                            style = MaterialTheme.typography.displayMedium,
                            color = palette.onPrimary
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.widthIn(max = 320.dp)
                ) {
                    Text(
                        text = stringResource(R.string.pass_phone_to, player.name),
                        style = MaterialTheme.typography.headlineLarge,
                        color = palette.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("pass_phone_title")
                    )
                    Text(
                        text = stringResource(R.string.nobody_looking_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.onSurfaceMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Bottom Tactile Hold-to-Reveal Trigger
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.height(22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = isHolding,
                        enter = fadeIn(tween(150)),
                        exit = fadeOut(tween(180))
                    ) {
                        Text(
                            text = stringResource(R.string.keep_holding_hint),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.primaryGlow
                        )
                    }
                }

                val btnScale = if (isHolding) 0.97f else 1f
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .scale(btnScale)
                        .clip(CircleShape)
                        .background(palette.primary)
                        .semantics {
                            role = Role.Button
                            onLongClick {
                                onRevealRole()
                                true
                            }
                        }
                        .pointerInput(player.id) {
                            detectTapGestures(
                                onPress = {
                                    isHolding = true
                                    val job = scope.launch {
                                        holdProgress.snapTo(0f)
                                        holdProgress.animateTo(
                                            targetValue = 1f,
                                            animationSpec = tween(durationMillis = 480)
                                        )
                                        if (holdProgress.value >= 0.99f) {
                                            isHolding = false
                                            onRevealRole()
                                        }
                                    }
                                    val released = tryAwaitRelease()
                                    isHolding = false
                                    if (released && holdProgress.value < 0.99f) {
                                        job.cancel()
                                        scope.launch {
                                            holdProgress.animateTo(0f, tween(160))
                                        }
                                    } else if (!released) {
                                        job.cancel()
                                        scope.launch {
                                            holdProgress.animateTo(0f, tween(160))
                                        }
                                    }
                                }
                            )
                        }
                        .testTag("tap_hold_reveal_button"),
                    contentAlignment = Alignment.CenterStart
                ) {
                    // Tactile progress sweep fill inside the button
                    if (holdProgress.value > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(holdProgress.value.coerceIn(0f, 1f))
                                .background(palette.primaryGlow.copy(alpha = 0.45f))
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = palette.onPrimary,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(22.dp)
                        )
                        Text(
                            text = stringResource(R.string.tap_hold_reveal),
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.onPrimary
                        )
                    }
                }
            }
        }
    }
}
