package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WordDecks
import com.example.model.CategoryId
import com.example.model.WordCategory
import com.example.ui.components.ImposterPrimaryButton
import com.example.ui.components.StickyBottomBar
import com.example.ui.components.categoryVisualSpec
import com.example.ui.theme.LocalImposterPalette
import com.example.ui.theme.MonoSmallStyle

@Composable
fun CategorySelectionScreen(
    selectedCategoryId: CategoryId,
    onSelectCategory: (CategoryId) -> Unit,
    onMixAllRandom: () -> Unit,
    onBack: () -> Unit,
    onStartRound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalImposterPalette.current

    BackHandler(onBack = onBack)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = palette.surface,
        bottomBar = {
            StickyBottomBar {
                ImposterPrimaryButton(
                    text = stringResource(R.string.start_round_cta),
                    onClick = onStartRound,
                    testTag = "start_round_button",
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Navigation Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = palette.surfaceContainer,
                        border = BorderStroke(1.dp, palette.outline),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .testTag("back_to_lobby_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.back_to_lobby_cd),
                                tint = palette.onSurfaceContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.select_category_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = palette.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.size(48.dp))
                }

                // Mix All (Random) Shuffle Banner
                val mixInteraction = remember { MutableInteractionSource() }
                val mixPressed by mixInteraction.collectIsPressedAsState()
                val mixScale by animateFloatAsState(
                    targetValue = if (mixPressed) 0.97f else 1f,
                    animationSpec = tween(durationMillis = 100),
                    label = "mix_all_scale"
                )
                Surface(
                    onClick = onMixAllRandom,
                    interactionSource = mixInteraction,
                    color = palette.primaryContainer,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(mixScale)
                        .testTag("mix_all_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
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
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = null,
                                    tint = palette.onPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(R.string.mix_all_title),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = palette.onPrimaryContainer
                                )
                                Text(
                                    text = stringResource(R.string.mix_all_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = palette.onPrimaryContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // 2-Column Category Grid (chunked rows with IntrinsicSize.Max for equal card heights)
                val rows = WordDecks.categories.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { category ->
                                CategoryCard(
                                    category = category,
                                    isSelected = category.id == selectedCategoryId,
                                    onClick = { onSelectCategory(category.id) },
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

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun CategoryCard(
    category: WordCategory,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalImposterPalette.current
    val spec = categoryVisualSpec(category.id, palette)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "category_card_scale"
    )

    val borderStroke = if (isSelected) {
        BorderStroke(2.dp, palette.primary)
    } else {
        BorderStroke(1.dp, spec.accent.copy(alpha = 0.4f))
    }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        color = palette.surfaceContainer,
        shape = RoundedCornerShape(24.dp),
        border = borderStroke,
        modifier = modifier
            .scale(scale)
            .testTag("category_card_${category.id.name}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(spec.container)
                        .border(1.dp, spec.accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = spec.icon,
                        contentDescription = null,
                        tint = spec.accent,
                        modifier = Modifier.size(24.dp)
                    )
                }

                if (isSelected) {
                    Surface(
                        color = palette.primary,
                        shape = CircleShape
                    ) {
                        Text(
                            text = stringResource(R.string.selected_badge),
                            style = MonoSmallStyle,
                            color = palette.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.onSurface
                )
                Text(
                    text = "${category.displayedWordCount} words",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.onSurfaceMuted
                )
            }
        }
    }
}
