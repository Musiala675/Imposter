package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.Player
import com.example.model.WordCategory
import com.example.ui.components.CategoryBadgePill
import com.example.ui.components.ImposterPrimaryButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.theme.LocalImposterPalette

@Composable
fun RoleRevealScreen(
    player: Player,
    isImposter: Boolean,
    category: WordCategory,
    secretWord: String,
    fellowImposters: List<Player>,
    onHideAndPass: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalImposterPalette.current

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
            // Top Player Identity
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PlayerAvatar(
                        initial = player.initial,
                        colorTone = player.colorTone,
                        size = 32.dp,
                        textStyle = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = player.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.onSurface
                    )
                }

                Surface(
                    color = if (isImposter) palette.imposterContainer else palette.crewmateContainer,
                    shape = CircleShape,
                    border = BorderStroke(
                        1.dp,
                        if (isImposter) palette.imposter.copy(alpha = 0.6f)
                        else palette.crewmate.copy(alpha = 0.5f)
                    )
                ) {
                    Text(
                        text = stringResource(
                            if (isImposter) R.string.role_imposter else R.string.role_crewmate
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isImposter) palette.onImposterContainer else palette.onCrewmateContainer,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("role_badge")
                    )
                }
            }

            // Center Role Reveal Card (4A Crewmate vs 4B Imposter)
            if (isImposter) {
                ImposterRoleCard(
                    category = category,
                    fellowImposters = fellowImposters,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                CrewmateRoleCard(
                    category = category,
                    secretWord = secretWord,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Bottom Action
            ImposterPrimaryButton(
                text = stringResource(R.string.got_it_hide_pass),
                onClick = onHideAndPass,
                leadingIcon = Icons.Rounded.VisibilityOff,
                containerColor = if (isImposter) palette.imposter else palette.crewmate,
                contentColor = if (isImposter) palette.onImposter else palette.onCrewmate,
                testTag = "hide_and_pass_button"
            )
        }
    }
}

@Composable
private fun CrewmateRoleCard(
    category: WordCategory,
    secretWord: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalImposterPalette.current
    Surface(
        color = palette.surfaceContainer,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, palette.crewmate),
        modifier = modifier.testTag("crewmate_role_card")
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            CategoryBadgePill(
                categoryId = category.id,
                label = "Category: ${category.title}",
                overrideAccent = palette.crewmate,
                overrideContainer = palette.crewmateContainer,
                overrideOnContainer = palette.onCrewmateContainer
            )

            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(palette.crewmateContainer)
                    .border(1.dp, palette.crewmate.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = palette.crewmate,
                    modifier = Modifier.size(34.dp)
                )
            }

            Surface(
                color = palette.surfaceMuted,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, palette.crewmate.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.secret_word_label),
                        style = MaterialTheme.typography.labelMedium.copy(
                            letterSpacing = 2.sp
                        ),
                        color = palette.crewmate
                    )
                    Text(
                        text = secretWord,
                        style = MaterialTheme.typography.displayMedium,
                        color = palette.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("secret_word_text")
                    )
                }
            }

            Text(
                text = stringResource(R.string.crewmate_tip),
                style = MaterialTheme.typography.bodyLarge,
                color = palette.onSurfaceContainer,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ImposterRoleCard(
    category: WordCategory,
    fellowImposters: List<Player>,
    modifier: Modifier = Modifier
) {
    val palette = LocalImposterPalette.current
    Surface(
        color = palette.surfaceContainer,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, palette.imposter),
        modifier = modifier.testTag("imposter_role_card")
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(palette.imposterContainer)
                    .border(2.dp, palette.imposter, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.TheaterComedy,
                    contentDescription = null,
                    tint = palette.imposter,
                    modifier = Modifier.size(38.dp)
                )
            }

            Text(
                text = stringResource(R.string.you_are_imposter),
                style = MaterialTheme.typography.displayMedium.copy(
                    letterSpacing = 1.5.sp
                ),
                color = palette.imposter,
                textAlign = TextAlign.Center
            )

            CategoryBadgePill(
                categoryId = category.id,
                label = "Category: ${category.title}",
                overrideAccent = palette.imposter,
                overrideContainer = palette.imposterContainer,
                overrideOnContainer = palette.onImposterContainer
            )

            Surface(
                color = palette.surfaceMuted,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, palette.imposter.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.imposter_tip),
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.onSurface,
                        textAlign = TextAlign.Center
                    )
                    if (fellowImposters.isNotEmpty()) {
                        val names = fellowImposters.joinToString(", ") { it.name }
                        Text(
                            text = "Partner in crime: $names",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.onImposterContainer,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
