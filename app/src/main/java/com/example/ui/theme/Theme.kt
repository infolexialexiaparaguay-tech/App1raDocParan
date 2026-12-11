package com.example.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val LocalLexiaIsDark = compositionLocalOf { true }

object ThemePreferences {
    private const val PREFS_NAME = "lexia_ui_prefs"
    private const val KEY_DARK_THEME = "is_dark_theme"

    fun isDarkTheme(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_DARK_THEME, true)
    }

    fun setDarkTheme(context: Context, isDark: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DARK_THEME, isDark)
            .apply()
    }
}

private val DarkColorScheme = darkColorScheme(
    primary = GoldSoft,
    onPrimary = GoldTextInk,
    primaryContainer = Navy700,
    onPrimaryContainer = CreamHeadline,
    secondary = GoldPrimary,
    onSecondary = GoldTextInk,
    secondaryContainer = Color(0xFF282216),
    onSecondaryContainer = GoldSoft,
    tertiary = GoldSoft,
    onTertiary = GoldTextInk,
    background = Navy950,
    onBackground = CreamText,
    surface = Navy900,
    onSurface = CreamText,
    surfaceVariant = Navy800,
    onSurfaceVariant = CreamMuted,
    outline = Color(0x4DE4CB93),
    outlineVariant = Color(0x28E4CB93),
    error = StatusUrgentBright,
    onError = Color(0xFF1A0A08),
    inverseSurface = WarmPaperLight,
    inverseOnSurface = InkDark
)

private val LightColorScheme = lightColorScheme(
    primary = Navy900,
    onPrimary = CreamHeadline,
    primaryContainer = CreamBadgeFill,
    onPrimaryContainer = Navy900,
    secondary = GoldDeep,
    onSecondary = GoldTextInk,
    secondaryContainer = CreamSoft,
    onSecondaryContainer = GoldMutedInk,
    tertiary = GoldPrimary,
    onTertiary = GoldTextInk,
    background = CreamShellLight,
    onBackground = InkDark,
    surface = WarmPaperLight,
    onSurface = InkWarm,
    surfaceVariant = CreamSoft,
    onSurfaceVariant = InkMutedWarm,
    outline = LineWarm,
    outlineVariant = LineCream,
    error = StatusUrgent,
    onError = WarmPaperLight,
    inverseSurface = Navy900,
    inverseOnSurface = CreamText
)

@Composable
private fun animateLexiaColor(target: Color): Color {
    val color by animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 320),
        label = "lexia_theme_color"
    )
    return color
}

@Composable
private fun animatedColorScheme(target: ColorScheme): ColorScheme = target.copy(
    primary = animateLexiaColor(target.primary),
    onPrimary = animateLexiaColor(target.onPrimary),
    primaryContainer = animateLexiaColor(target.primaryContainer),
    onPrimaryContainer = animateLexiaColor(target.onPrimaryContainer),
    secondary = animateLexiaColor(target.secondary),
    onSecondary = animateLexiaColor(target.onSecondary),
    secondaryContainer = animateLexiaColor(target.secondaryContainer),
    onSecondaryContainer = animateLexiaColor(target.onSecondaryContainer),
    background = animateLexiaColor(target.background),
    onBackground = animateLexiaColor(target.onBackground),
    surface = animateLexiaColor(target.surface),
    onSurface = animateLexiaColor(target.onSurface),
    surfaceVariant = animateLexiaColor(target.surfaceVariant),
    onSurfaceVariant = animateLexiaColor(target.onSurfaceVariant),
    outline = animateLexiaColor(target.outline)
)

@Composable
fun LexiaPyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Preserve LexiaPy corporate palette
    content: @Composable () -> Unit
) {
    val baseScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val colorScheme = animatedColorScheme(baseScheme)

    CompositionLocalProvider(LocalLexiaIsDark provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
