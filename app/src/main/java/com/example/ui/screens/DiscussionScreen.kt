package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.QuestionPair
import com.example.model.WordCategory
import com.example.ui.components.CategoryBadgePill
import com.example.ui.components.ImposterPrimaryButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.StickyBottomBar
import com.example.ui.theme.LocalImposterPalette
import com.example.ui.theme.MonoLargeStyle
import com.example.viewmodel.ImposterGameViewModel
import java.util.Locale

@Composable
fun DiscussionScreen(
    roundNumber: Int,
    category: WordCategory,
    timerSecondsLeft: Int,
    isTimerRunning: Boolean,
    currentPair: QuestionPair?,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onNextPair: () -> Unit,
    onStartVoting: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalImposterPalette.current

    val total = ImposterGameViewModel.DISCUSSION_DURATION_SECONDS.toFloat()
    val rawFraction = (timerSecondsLeft / total).coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = rawFraction * 360f,
        animationSpec = tween(durationMillis = 300),
        label = "timer_ring_sweep"
    )

    val ringColor = when {
        timerSecondsLeft <= 15 -> palette.imposter
        timerSecondsLeft <= 45 -> palette.amber
        else -> palette.primary
    }

    val mins = timerSecondsLeft / 60
    val secs = timerSecondsLeft % 60
    val timeText = String.format(Locale.US, "%02d:%02d", mins, secs)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = palette.surface,
        bottomBar = {
            StickyBottomBar {
                ImposterPrimaryButton(
                    text = stringResource(R.string.start_voting_cta),
                    onClick = onStartVoting,
                    testTag = "start_voting_button",
                    modifier = Modifier.widthIn(max = 560.dp)
                )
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
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.round_label, roundNumber),
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.6.sp
                            ),
                            color = palette.onSurfaceMuted
                        )
                        Text(
                            text = stringResource(R.string.discussion_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = palette.onSurface
                        )
                    }

                    CategoryBadgePill(
                        categoryId = category.id,
                        label = category.title,
                        usePrimaryStyle = true
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Circular Countdown Timer
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier.size(192.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokePx = 10.dp.toPx()
                            val inset = strokePx / 2f
                            val arcSize = Size(size.width - strokePx, size.height - strokePx)
                            val topLeft = Offset(inset, inset)

                            drawArc(
                                color = palette.outline,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )

                            if (animatedSweep > 0f) {
                                drawArc(
                                    color = ringColor,
                                    startAngle = -90f,
                                    sweepAngle = animatedSweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = timeText,
                                style = MonoLargeStyle.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                color = palette.onSurface,
                                modifier = Modifier.testTag("timer_display")
                            )
                            Text(
                                text = stringResource(R.string.time_left),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 1.6.sp
                                ),
                                color = palette.onSurfaceMuted
                            )
                        }
                    }

                    // Pause / Reset Controls
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onToggleTimer,
                            color = palette.surfaceContainer,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, palette.outlineStrong),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("pause_resume_timer_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = palette.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(
                                        if (isTimerRunning) R.string.pause else R.string.resume
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.onSurface
                                )
                            }
                        }

                        Surface(
                            onClick = onResetTimer,
                            color = palette.surfaceContainer,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, palette.outline),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("reset_timer_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = palette.onSurfaceMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.reset),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.onSurfaceMuted
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Suggested Pairings Card
                Surface(
                    color = palette.surfaceContainer,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, palette.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.suggested_pairings),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 1.6.sp
                                ),
                                color = palette.primaryGlow
                            )
                            Text(
                                text = stringResource(R.string.pairings_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.onSurfaceMuted,
                                textAlign = TextAlign.Center
                            )
                        }

                        if (currentPair != null) {
                            Surface(
                                color = palette.surfaceMuted,
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, palette.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    PlayerAvatar(
                                        initial = currentPair.asker.initial,
                                        colorTone = currentPair.asker.colorTone,
                                        size = 36.dp,
                                        textStyle = MaterialTheme.typography.labelMedium
                                    )

                                    Text(
                                        text = stringResource(
                                            R.string.asks_label,
                                            currentPair.asker.name,
                                            currentPair.target.name
                                        ),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = palette.onSurface,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 12.dp)
                                            .testTag("pair_text")
                                    )

                                    PlayerAvatar(
                                        initial = currentPair.target.initial,
                                        colorTone = currentPair.target.colorTone,
                                        size = 36.dp,
                                        textStyle = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = onNextPair,
                            color = palette.surfaceContainerHigh,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, palette.outlineStrong),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("next_pair_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = null,
                                    tint = palette.primaryGlow,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(20.dp)
                                )
                                Text(
                                    text = stringResource(R.string.next_question_pair),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
