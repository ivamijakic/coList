package com.example.colist.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = Purple40,
    onPrimary = Color.White,
    primaryContainer = PurpleContainer,
    onPrimaryContainer = OnPurpleContainer,
    secondary = Plum40,
    onSecondary = Color.White,
    secondaryContainer = PlumContainer,
    onSecondaryContainer = OnPlumContainer,
    tertiary = Rose40,
    onTertiary = Color.White,
    tertiaryContainer = RoseContainer,
    onTertiaryContainer = OnRoseContainer,
    background = LavenderBg,
    onBackground = InkOnLavender,
    surface = LavenderBg,
    onSurface = InkOnLavender,
    surfaceVariant = LavenderVariant,
    onSurfaceVariant = OnLavenderVariant,
    surfaceContainer = LavenderCard,
    surfaceContainerHighest = LavenderCardHigh,
    outline = OutlineLight
)

private val DarkColors = darkColorScheme(
    primary = Purple80,
    onPrimary = OnPurple80,
    primaryContainer = PurpleContainerDark,
    onPrimaryContainer = PurpleContainer,
    secondary = Plum80,
    secondaryContainer = PlumContainerDark,
    onSecondaryContainer = PlumContainer,
    tertiary = Rose80,
    background = DarkBg,
    onBackground = InkOnDark,
    surface = DarkBg,
    onSurface = InkOnDark,
    surfaceVariant = DarkVariant,
    onSurfaceVariant = OnDarkVariant,
    surfaceContainer = DarkCard,
    surfaceContainerHighest = DarkCardHigh,
    outline = OutlineDark
)

@Composable
fun CoListTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = darkTheme
        }
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}