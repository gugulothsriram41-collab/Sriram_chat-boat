package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Semantic chat-specific color tokens extending MaterialTheme.colorScheme. */
@Immutable
data class ChatPalette(
    val incomingBubble: Color,
    val incomingBubbleText: Color,
    val incomingBubbleBorder: Color,
    val outgoingBubble: Color,
    val outgoingBubbleText: Color,
    val outgoingTranslateContainer: Color,
    val outgoingTranslateContent: Color,
    val outgoingTranslateActiveContainer: Color,
    val outgoingTranslateActiveContent: Color,
    val onlineDot: Color,
    val canvasPatternTint: Color,
    val dividerPill: Color,
    val dividerPillText: Color,
    val isDark: Boolean,
)

private val LightChatPalette = ChatPalette(
    incomingBubble = IncomingBubbleLight,
    incomingBubbleText = IncomingBubbleTextLight,
    incomingBubbleBorder = IncomingBubbleBorderLight,
    outgoingBubble = OutgoingBubbleLight,
    outgoingBubbleText = OutgoingBubbleTextLight,
    outgoingTranslateContainer = Color(0x26FFFFFF),
    outgoingTranslateContent = Color(0xFFFFFFFF),
    outgoingTranslateActiveContainer = Color(0xFFFEF3C7),
    outgoingTranslateActiveContent = Color(0xFF78350F),
    onlineDot = OnlineDotLight,
    canvasPatternTint = Color(0x0A0F766E),
    dividerPill = Color(0xFFE3ECE9),
    dividerPillText = Color(0xFF47605C),
    isDark = false,
)

private val DarkChatPalette = ChatPalette(
    incomingBubble = IncomingBubbleDark,
    incomingBubbleText = IncomingBubbleTextDark,
    incomingBubbleBorder = IncomingBubbleBorderDark,
    outgoingBubble = OutgoingBubbleDark,
    outgoingBubbleText = OutgoingBubbleTextDark,
    outgoingTranslateContainer = Color(0x29FFFFFF),
    outgoingTranslateContent = Color(0xFFE6FFFA),
    outgoingTranslateActiveContainer = Color(0xFF452408),
    outgoingTranslateActiveContent = Color(0xFFFDE68A),
    onlineDot = OnlineDotDark,
    canvasPatternTint = Color(0x142DD4BF),
    dividerPill = Color(0xFF1A2A2F),
    dividerPillText = Color(0xFF9AB2AE),
    isDark = true,
)

val LocalChatPalette = staticCompositionLocalOf { LightChatPalette }

private val LightColorScheme: ColorScheme = lightColorScheme(
    primary = TealPrimaryLight,
    onPrimary = TealOnPrimaryLight,
    primaryContainer = TealContainerLight,
    onPrimaryContainer = TealOnContainerLight,
    secondary = SlateSecondaryLight,
    onSecondary = SlateOnSecondaryLight,
    secondaryContainer = SlateContainerLight,
    onSecondaryContainer = SlateOnContainerLight,
    tertiary = AmberTertiaryLight,
    onTertiary = AmberOnTertiaryLight,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = AmberOnContainerLight,
    background = CanvasLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceMutedLight,
    outline = OutlineLight,
)

private val DarkColorScheme: ColorScheme = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = TealOnPrimaryDark,
    primaryContainer = TealContainerDark,
    onPrimaryContainer = TealOnContainerDark,
    secondary = SlateSecondaryDark,
    onSecondary = SlateOnSecondaryDark,
    secondaryContainer = SlateContainerDark,
    onSecondaryContainer = SlateOnContainerDark,
    tertiary = AmberTertiaryDark,
    onTertiary = AmberOnTertiaryDark,
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = AmberOnContainerDark,
    background = CanvasDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceMutedDark,
    outline = OutlineDark,
)

val MiniChatShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MiniChatTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val targetScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val targetPalette = if (darkTheme) DarkChatPalette else LightChatPalette

    // Gently cross-fade surface tones when toggling between light and dark themes
    val animSpec = tween<Color>(durationMillis = 240)
    val background by animateColorAsState(targetScheme.background, animSpec, label = "bg")
    val surface by animateColorAsState(targetScheme.surface, animSpec, label = "surface")
    val onSurface by animateColorAsState(targetScheme.onSurface, animSpec, label = "onSurface")

    val colorScheme = targetScheme.copy(
        background = background,
        surface = surface,
        onSurface = onSurface,
    )

    CompositionLocalProvider(LocalChatPalette provides targetPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MiniChatTypography,
            shapes = MiniChatShapes,
            content = content,
        )
    }
}

object MiniChatThemeTokens {
    val chat: ChatPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalChatPalette.current
}
