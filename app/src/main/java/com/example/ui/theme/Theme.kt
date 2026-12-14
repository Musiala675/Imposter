package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ImposterPalette(
    val surface: Color = SurfaceObsidian,
    val onSurface: Color = OnSurfaceSnow,
    val surfaceContainer: Color = SurfaceContainerIndigo,
    val onSurfaceContainer: Color = OnSurfaceContainerTint,
    val surfaceContainerHigh: Color = SurfaceContainerHighSlate,
    val onSurfaceContainerHigh: Color = OnSurfaceContainerHigh,
    val surfaceMuted: Color = SurfaceMutedDark,
    val onSurfaceMuted: Color = OnSurfaceMuted,
    val outline: Color = OutlineSubtle,
    val outlineStrong: Color = OutlineStrong,
    val primary: Color = PrimaryViolet,
    val onPrimary: Color = OnPrimaryWhite,
    val primaryContainer: Color = PrimaryContainerDeep,
    val onPrimaryContainer: Color = OnPrimaryContainerLavender,
    val primaryGlow: Color = PrimaryGlow,
    val imposter: Color = ImposterCoral,
    val onImposter: Color = OnImposterDark,
    val imposterContainer: Color = ImposterContainerCrimson,
    val onImposterContainer: Color = OnImposterContainerRose,
    val crewmate: Color = CrewmateEmerald,
    val onCrewmate: Color = OnCrewmateDark,
    val crewmateContainer: Color = CrewmateContainerForest,
    val onCrewmateContainer: Color = OnCrewmateContainerMint,
    val amber: Color = AmberGold,
    val onAmber: Color = OnAmberDark,
    val amberContainer: Color = AmberContainerBrown,
    val onAmberContainer: Color = OnAmberContainerPeach,
    val cyan: Color = CyanElectric,
    val onCyan: Color = OnCyanDark,
    val cyanContainer: Color = CyanContainerTeal,
    val onCyanContainer: Color = OnCyanContainerIce,
    val blue: Color = BlueCobalt,
    val onBlue: Color = OnBlueDark,
    val blueContainer: Color = BlueContainerNavy,
    val onBlueContainer: Color = OnBlueContainerSky,
    val pink: Color = PinkMagenta,
    val onPink: Color = OnPinkDark,
    val pinkContainer: Color = PinkContainerPlum,
    val onPinkContainer: Color = OnPinkContainerBlush,
    val lime: Color = LimeAcid,
    val onLime: Color = OnLimeDark,
    val limeContainer: Color = LimeContainerMoss,
    val onLimeContainer: Color = OnLimeContainerSprout
)

val LocalImposterPalette = staticCompositionLocalOf { ImposterPalette() }

private val ImposterDarkColorScheme = darkColorScheme(
    primary = PrimaryViolet,
    onPrimary = OnPrimaryWhite,
    primaryContainer = PrimaryContainerDeep,
    onPrimaryContainer = OnPrimaryContainerLavender,
    secondary = CyanElectric,
    onSecondary = OnCyanDark,
    secondaryContainer = CyanContainerTeal,
    onSecondaryContainer = OnCyanContainerIce,
    tertiary = ImposterCoral,
    onTertiary = OnImposterDark,
    tertiaryContainer = ImposterContainerCrimson,
    onTertiaryContainer = OnImposterContainerRose,
    background = SurfaceObsidian,
    onBackground = OnSurfaceSnow,
    surface = SurfaceObsidian,
    onSurface = OnSurfaceSnow,
    surfaceVariant = SurfaceContainerIndigo,
    onSurfaceVariant = OnSurfaceMuted,
    surfaceContainer = SurfaceContainerIndigo,
    surfaceContainerHigh = SurfaceContainerHighSlate,
    surfaceContainerLow = SurfaceMutedDark,
    outline = OutlineSubtle,
    outlineVariant = OutlineStrong,
    error = ImposterCoral,
    onError = OnImposterDark,
    errorContainer = ImposterContainerCrimson,
    onErrorContainer = OnImposterContainerRose
)

val ImposterShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun ImposterTheme(
    content: @Composable () -> Unit
) {
    val palette = ImposterPalette()
    CompositionLocalProvider(LocalImposterPalette provides palette) {
        MaterialTheme(
            colorScheme = ImposterDarkColorScheme,
            typography = ImposterTypography,
            shapes = ImposterShapes,
            content = content
        )
    }
}
