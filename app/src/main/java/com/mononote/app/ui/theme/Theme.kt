package com.mononote.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val LocalMonoColors = staticCompositionLocalOf { DarkZincColors }
val LocalMonoShapes = staticCompositionLocalOf { MinimalShapes }

object MonoTheme {
    val colors: MonoColorPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalMonoColors.current

    val shapes: MonoShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalMonoShapes.current
}

@Composable
fun MonoNoteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themePalette: String = "ZINC",
    designSystem: String = "MINIMAL",
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val monoColors = when {
        designSystem.equals("MATERIAL_YOU", ignoreCase = true) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val dyn = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            MonoColorPalette(
                background = dyn.background,
                foreground = dyn.onBackground,
                card = dyn.surfaceVariant,
                cardForeground = dyn.onSurfaceVariant,
                popover = dyn.surface,
                popoverForeground = dyn.onSurface,
                primary = dyn.primary,
                primaryForeground = dyn.onPrimary,
                secondary = dyn.secondaryContainer,
                secondaryForeground = dyn.onSecondaryContainer,
                muted = dyn.surfaceContainerHigh,
                mutedForeground = dyn.onSurfaceVariant.copy(alpha = 0.7f),
                border = dyn.outlineVariant,
                input = dyn.surfaceContainer,
                ring = dyn.primary,
                destructive = dyn.error,
                destructiveForeground = dyn.onError
            )
        }
        designSystem.equals("APPLE_GLASS", ignoreCase = true) -> {
            getAppThemePalette("APPLE_GLASS", darkTheme)
        }
        else -> getAppThemePalette(themePalette, darkTheme)
    }

    val monoShapes = getDesignSystemShapes(designSystem)

    val materialColors = if (darkTheme) {
        darkColorScheme(
            background = monoColors.background,
            surface = monoColors.card,
            primary = monoColors.primary,
            onPrimary = monoColors.primaryForeground,
            onBackground = monoColors.foreground,
            onSurface = monoColors.cardForeground,
            outline = monoColors.border
        )
    } else {
        lightColorScheme(
            background = monoColors.background,
            surface = monoColors.card,
            primary = monoColors.primary,
            onPrimary = monoColors.primaryForeground,
            onBackground = monoColors.foreground,
            onSurface = monoColors.cardForeground,
            outline = monoColors.border
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = monoColors.background.toArgb()
            window.navigationBarColor = monoColors.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalMonoColors provides monoColors,
        LocalMonoShapes provides monoShapes
    ) {
        MaterialTheme(
            colorScheme = materialColors,
            typography = Typography,
            content = content
        )
    }
}
