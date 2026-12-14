package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RamenDining
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AvatarColorTone
import com.example.model.CategoryId
import com.example.ui.theme.ImposterPalette
import com.example.ui.theme.LocalImposterPalette

/**
 * Custom Material Symbols style crossed-swords vector matching the Stitch "swords" icon for Anime.
 */
val SwordsIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Swords",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = androidx.compose.ui.graphics.SolidColor(Color.Black),
            pathBuilder = {
                moveTo(6.92f, 5f)
                lineTo(14f, 12.08f)
                lineTo(16.12f, 9.96f)
                lineTo(14f, 7.84f)
                lineTo(15.41f, 6.43f)
                lineTo(17.54f, 8.55f)
                lineTo(19.07f, 7.02f)
                lineTo(20.48f, 8.43f)
                lineTo(18.95f, 9.96f)
                lineTo(20.36f, 11.37f)
                lineTo(18.95f, 12.78f)
                lineTo(17.54f, 11.37f)
                lineTo(15.41f, 13.5f)
                lineTo(19.95f, 18.04f)
                lineTo(18.54f, 19.45f)
                lineTo(14f, 14.91f)
                lineTo(9.46f, 19.45f)
                lineTo(8.05f, 18.04f)
                lineTo(12.59f, 13.5f)
                lineTo(5.5f, 6.41f)
                verticalLineTo(5f)
                horizontalLineTo(6.92f)
                close()
                moveTo(17.08f, 5f)
                horizontalLineTo(18.5f)
                verticalLineTo(6.41f)
                lineTo(15.33f, 9.58f)
                lineTo(13.91f, 8.16f)
                lineTo(17.08f, 5f)
                close()
                moveTo(5.05f, 11.37f)
                lineTo(6.46f, 9.96f)
                lineTo(4.93f, 8.43f)
                lineTo(6.34f, 7.02f)
                lineTo(7.87f, 8.55f)
                lineTo(10f, 6.43f)
                lineTo(11.41f, 7.84f)
                lineTo(9.29f, 9.96f)
                lineTo(11.41f, 12.08f)
                lineTo(10f, 13.5f)
                lineTo(7.87f, 11.37f)
                lineTo(6.46f, 12.78f)
                lineTo(5.05f, 11.37f)
                close()
            }
        )
    }.build()
}

data class CategoryVisualSpec(
    val icon: ImageVector,
    val accent: Color,
    val container: Color,
    val onContainer: Color
)

fun categoryVisualSpec(id: CategoryId, palette: ImposterPalette): CategoryVisualSpec = when (id) {
    CategoryId.ANIME -> CategoryVisualSpec(
        icon = SwordsIcon,
        accent = palette.primaryGlow,
        container = palette.primaryContainer,
        onContainer = palette.onPrimaryContainer
    )
    CategoryId.TV_MOVIES -> CategoryVisualSpec(
        icon = Icons.Rounded.Movie,
        accent = palette.amber,
        container = palette.amberContainer,
        onContainer = palette.onAmberContainer
    )
    CategoryId.FOOTBALL -> CategoryVisualSpec(
        icon = Icons.Rounded.SportsSoccer,
        accent = palette.crewmate,
        container = palette.crewmateContainer,
        onContainer = palette.onCrewmateContainer
    )
    CategoryId.FOOD_DRINKS -> CategoryVisualSpec(
        icon = Icons.Rounded.RamenDining,
        accent = palette.imposter,
        container = palette.imposterContainer,
        onContainer = palette.onImposterContainer
    )
    CategoryId.VIDEO_GAMES -> CategoryVisualSpec(
        icon = Icons.Rounded.SportsEsports,
        accent = palette.cyan,
        container = palette.cyanContainer,
        onContainer = palette.onCyanContainer
    )
    CategoryId.COUNTRIES_CITIES -> CategoryVisualSpec(
        icon = Icons.Rounded.Public,
        accent = palette.blue,
        container = palette.blueContainer,
        onContainer = palette.onBlueContainer
    )
    CategoryId.CELEBRITIES_ATHLETES -> CategoryVisualSpec(
        icon = Icons.Rounded.Mic,
        accent = palette.pink,
        container = palette.pinkContainer,
        onContainer = palette.onPinkContainer
    )
    CategoryId.ANIMALS -> CategoryVisualSpec(
        icon = Icons.Rounded.Pets,
        accent = palette.lime,
        container = palette.limeContainer,
        onContainer = palette.onLimeContainer
    )
}

@Composable
fun StealthVisorLogo(
    modifier: Modifier = Modifier,
    containerSize: Dp = 44.dp
) {
    val palette = LocalImposterPalette.current
    Box(
        modifier = modifier
            .size(containerSize)
            .clip(RoundedCornerShape(16.dp))
            .background(palette.primaryContainer)
            .border(1.dp, palette.primary.copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            val sx = size.width / 24f
            val sy = size.height / 24f
            val strokeColor = palette.primaryGlow

            // Outer visor silhouette matching SVG path M4 9.5C4 7.5 7.5 6 12 6C16.5 6 20 7.5 20 9.5V12.5C20 16.5 16.5 19 12 19C7.5 19 4 16.5 4 12.5V9.5Z
            val maskPath = Path().apply {
                moveTo(4f * sx, 9.5f * sy)
                cubicTo(4f * sx, 7.5f * sy, 7.5f * sx, 6f * sy, 12f * sx, 6f * sy)
                cubicTo(16.5f * sx, 6f * sy, 20f * sx, 7.5f * sy, 20f * sx, 9.5f * sy)
                lineTo(20f * sx, 12.5f * sy)
                cubicTo(20f * sx, 16.5f * sy, 16.5f * sx, 19f * sy, 12f * sx, 19f * sy)
                cubicTo(7.5f * sx, 19f * sy, 4f * sx, 16.5f * sy, 4f * sx, 12.5f * sy)
                close()
            }
            drawPath(
                path = maskPath,
                color = strokeColor,
                style = Stroke(width = 2f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Left eye slit
            val leftEye = Path().apply {
                moveTo(7.5f * sx, 12f * sy)
                cubicTo(8.5f * sx, 11.2f * sy, 9.8f * sx, 11.2f * sy, 10.5f * sx, 12f * sy)
            }
            drawPath(
                path = leftEye,
                color = strokeColor,
                style = Stroke(width = 2f * sx, cap = StrokeCap.Round)
            )

            // Right eye slit
            val rightEye = Path().apply {
                moveTo(13.5f * sx, 12f * sy)
                cubicTo(14.2f * sx, 11.2f * sy, 15.5f * sx, 11.2f * sy, 16.5f * sx, 12f * sy)
            }
            drawPath(
                path = rightEye,
                color = strokeColor,
                style = Stroke(width = 2f * sx, cap = StrokeCap.Round)
            )

            // Mouth slit
            drawLine(
                color = strokeColor,
                start = Offset(10f * sx, 15.5f * sy),
                end = Offset(14f * sx, 15.5f * sy),
                strokeWidth = 1.8f * sx,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun PlayerAvatar(
    initial: String,
    colorTone: AvatarColorTone,
    size: Dp,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
    overrideBackground: Color? = null,
    overrideContent: Color? = null
) {
    val palette = LocalImposterPalette.current
    val bg = overrideBackground ?: colorTone.background(palette)
    val fg = overrideContent ?: colorTone.content(palette)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = textStyle,
            color = fg
        )
    }
}

@Composable
fun ImposterPrimaryButton(
    text: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalImposterPalette.current.primary,
    contentColor: Color = LocalImposterPalette.current.onPrimary,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "button_press_scale"
    )

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.45f),
            disabledContentColor = contentColor.copy(alpha = 0.6f)
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .scale(scale)
            .testTag(testTag)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(20.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun StickyBottomBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    val palette = LocalImposterPalette.current
    Surface(
        color = palette.surface.copy(alpha = 0.96f),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                thickness = 1.dp,
                color = palette.outline,
                modifier = Modifier.align(Alignment.TopCenter)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

@Composable
fun CategoryBadgePill(
    categoryId: CategoryId,
    label: String,
    modifier: Modifier = Modifier,
    usePrimaryStyle: Boolean = false,
    overrideAccent: Color? = null,
    overrideContainer: Color? = null,
    overrideOnContainer: Color? = null
) {
    val palette = LocalImposterPalette.current
    val spec = categoryVisualSpec(categoryId, palette)
    val container = overrideContainer ?: if (usePrimaryStyle) palette.primaryContainer else spec.container
    val onContainer = overrideOnContainer ?: if (usePrimaryStyle) palette.onPrimaryContainer else spec.onContainer
    val border = overrideAccent ?: if (usePrimaryStyle) palette.primary.copy(alpha = 0.6f) else spec.accent.copy(alpha = 0.5f)
    val iconTint = overrideAccent ?: if (usePrimaryStyle) palette.primaryGlow else spec.accent

    Surface(
        color = container,
        contentColor = onContainer,
        shape = CircleShape,
        border = BorderStroke(1.dp, border),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = spec.icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}
