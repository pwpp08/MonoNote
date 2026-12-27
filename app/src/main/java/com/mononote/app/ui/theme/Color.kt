package com.mononote.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Pure Zinc Monochrome Palette
val Zinc50 = Color(0xFFFAFAFA)
val Zinc100 = Color(0xFFF4F4F5)
val Zinc200 = Color(0xFFE4E4E7)
val Zinc300 = Color(0xFFD4D4D8)
val Zinc400 = Color(0xFFA1A1AA)
val Zinc500 = Color(0xFF71717A)
val Zinc600 = Color(0xFF52525B)
val Zinc700 = Color(0xFF3F3F46)
val Zinc800 = Color(0xFF27272A)
val Zinc900 = Color(0xFF18181B)
val Zinc950 = Color(0xFF09090B)

val PureWhite = Color(0xFFFFFFFF)
val PureBlack = Color(0xFF000000)

@Immutable
data class MonoColorPalette(
    val background: Color,
    val foreground: Color,
    val card: Color,
    val cardForeground: Color,
    val popover: Color,
    val popoverForeground: Color,
    val primary: Color,
    val primaryForeground: Color,
    val secondary: Color,
    val secondaryForeground: Color,
    val muted: Color,
    val mutedForeground: Color,
    val border: Color,
    val input: Color,
    val ring: Color,
    val destructive: Color,
    val destructiveForeground: Color,
    val isGlass: Boolean = false
)

// 1. Pure Zinc (Default)
val DarkZincColors = MonoColorPalette(
    background = Zinc950,
    foreground = Zinc50,
    card = Zinc900,
    cardForeground = Zinc50,
    popover = Zinc900,
    popoverForeground = Zinc50,
    primary = Zinc50,
    primaryForeground = Zinc950,
    secondary = Zinc800,
    secondaryForeground = Zinc50,
    muted = Zinc900,
    mutedForeground = Zinc400,
    border = Zinc800,
    input = Zinc800,
    ring = Zinc400,
    destructive = Color(0xFFEF4444),
    destructiveForeground = PureWhite
)

val LightZincColors = MonoColorPalette(
    background = PureWhite,
    foreground = Zinc950,
    card = PureWhite,
    cardForeground = Zinc950,
    popover = PureWhite,
    popoverForeground = Zinc950,
    primary = Zinc950,
    primaryForeground = PureWhite,
    secondary = Zinc100,
    secondaryForeground = Zinc900,
    muted = Zinc100,
    mutedForeground = Zinc500,
    border = Zinc200,
    input = Zinc200,
    ring = Zinc950,
    destructive = Color(0xFFEF4444),
    destructiveForeground = PureWhite
)

// 2. OLED Pure Black
val DarkOledColors = MonoColorPalette(
    background = PureBlack,
    foreground = PureWhite,
    card = Color(0xFF0D0D0D),
    cardForeground = PureWhite,
    popover = Color(0xFF0D0D0D),
    popoverForeground = PureWhite,
    primary = PureWhite,
    primaryForeground = PureBlack,
    secondary = Color(0xFF171717),
    secondaryForeground = PureWhite,
    muted = Color(0xFF141414),
    mutedForeground = Color(0xFF8E8E93),
    border = Color(0xFF222222),
    input = Color(0xFF141414),
    ring = PureWhite,
    destructive = Color(0xFFFF453A),
    destructiveForeground = PureWhite
)

// 3. Liquid Glass (Glassmorphic Frosted Glass)
val DarkLiquidGlassColors = MonoColorPalette(
    background = Color(0xFF0B0E14),
    foreground = Color(0xFFF1F5F9),
    card = Color(0xFF151B26),
    cardForeground = Color(0xFFF8FAFC),
    popover = Color(0xFF151B26),
    popoverForeground = Color(0xFFF8FAFC),
    primary = Color(0xFFE2E8F0),
    primaryForeground = Color(0xFF0B0E14),
    secondary = Color(0xFF1E2638),
    secondaryForeground = Color(0xFFF1F5F9),
    muted = Color(0xFF161E2E),
    mutedForeground = Color(0xFF8B9CB5),
    border = Color(0xFF2A364F),
    input = Color(0xFF1A2234),
    ring = Color(0xFF60A5FA),
    destructive = Color(0xFFF87171),
    destructiveForeground = PureWhite,
    isGlass = true
)

val LightLiquidGlassColors = MonoColorPalette(
    background = Color(0xFFEEF2F6),
    foreground = Color(0xFF0F172A),
    card = Color(0xFFFFFFFF),
    cardForeground = Color(0xFF0F172A),
    popover = Color(0xFFFFFFFF),
    popoverForeground = Color(0xFF0F172A),
    primary = Color(0xFF0F172A),
    primaryForeground = Color(0xFFFFFFFF),
    secondary = Color(0xFFE2E8F0),
    secondaryForeground = Color(0xFF0F172A),
    muted = Color(0xFFF1F5F9),
    mutedForeground = Color(0xFF64748B),
    border = Color(0xFFCBD5E1),
    input = Color(0xFFE2E8F0),
    ring = Color(0xFF3B82F6),
    destructive = Color(0xFFEF4444),
    destructiveForeground = PureWhite,
    isGlass = true
)

// 4. Nordic Slate
val DarkNordicColors = MonoColorPalette(
    background = Color(0xFF0F172A),
    foreground = Color(0xFFF8FAFC),
    card = Color(0xFF1E293B),
    cardForeground = Color(0xFFF8FAFC),
    popover = Color(0xFF1E293B),
    popoverForeground = Color(0xFFF8FAFC),
    primary = Color(0xFFF8FAFC),
    primaryForeground = Color(0xFF0F172A),
    secondary = Color(0xFF334155),
    secondaryForeground = Color(0xFFF8FAFC),
    muted = Color(0xFF1E293B),
    mutedForeground = Color(0xFF94A3B8),
    border = Color(0xFF334155),
    input = Color(0xFF334155),
    ring = Color(0xFF94A3B8),
    destructive = Color(0xFFEF4444),
    destructiveForeground = PureWhite
)

// 5. Cyber Terminal
val DarkCyberColors = MonoColorPalette(
    background = Color(0xFF0D1117),
    foreground = Color(0xFFE6EDF3),
    card = Color(0xFF161B22),
    cardForeground = Color(0xFFE6EDF3),
    popover = Color(0xFF161B22),
    popoverForeground = Color(0xFFE6EDF3),
    primary = Color(0xFFE6EDF3),
    primaryForeground = Color(0xFF0D1117),
    secondary = Color(0xFF21262D),
    secondaryForeground = Color(0xFFE6EDF3),
    muted = Color(0xFF161B22),
    mutedForeground = Color(0xFF8B949E),
    border = Color(0xFF30363D),
    input = Color(0xFF21262D),
    ring = Color(0xFF58A6FF),
    destructive = Color(0xFFF85149),
    destructiveForeground = PureWhite
)

// 6. Warm Sepia / Editorial
val DarkSepiaColors = MonoColorPalette(
    background = Color(0xFF161412),
    foreground = Color(0xFFF5EBE6),
    card = Color(0xFF221E1A),
    cardForeground = Color(0xFFF5EBE6),
    popover = Color(0xFF221E1A),
    popoverForeground = Color(0xFFF5EBE6),
    primary = Color(0xFFF5EBE6),
    primaryForeground = Color(0xFF161412),
    secondary = Color(0xFF302B26),
    secondaryForeground = Color(0xFFF5EBE6),
    muted = Color(0xFF221E1A),
    mutedForeground = Color(0xFFA89F96),
    border = Color(0xFF3D3630),
    input = Color(0xFF302B26),
    ring = Color(0xFFA89F96),
    destructive = Color(0xFFE5534B),
    destructiveForeground = PureWhite
)

val LightSepiaColors = MonoColorPalette(
    background = Color(0xFFFAF7F2),
    foreground = Color(0xFF241E19),
    card = Color(0xFFFFFFFF),
    cardForeground = Color(0xFF241E19),
    popover = Color(0xFFFFFFFF),
    popoverForeground = Color(0xFF241E19),
    primary = Color(0xFF241E19),
    primaryForeground = Color(0xFFFAF7F2),
    secondary = Color(0xFFEFE8DD),
    secondaryForeground = Color(0xFF241E19),
    muted = Color(0xFFF4ECE1),
    mutedForeground = Color(0xFF7A6F65),
    border = Color(0xFFDFD6C9),
    input = Color(0xFFEFE8DD),
    ring = Color(0xFF241E19),
    destructive = Color(0xFFDC2626),
    destructiveForeground = PureWhite
)

// 7. Apple Liquid Glass (Vibrant frosted glass & iOS blur style)
val DarkAppleLiquidGlassColors = MonoColorPalette(
    background = Color(0xFF0C0F17),
    foreground = Color(0xFFF2F5F9),
    card = Color(0x28FFFFFF),
    cardForeground = Color(0xFFFFFFFF),
    popover = Color(0x38FFFFFF),
    popoverForeground = Color(0xFFFFFFFF),
    primary = Color(0xFFFFFFFF),
    primaryForeground = Color(0xFF0C0F17),
    secondary = Color(0x1FFFFFFF),
    secondaryForeground = Color(0xFFFFFFFF),
    muted = Color(0x14FFFFFF),
    mutedForeground = Color(0xFF8B949E),
    border = Color(0x33FFFFFF),
    input = Color(0x1FFFFFFF),
    ring = Color(0xFF0A84FF),
    destructive = Color(0xFFFF453A),
    destructiveForeground = PureWhite,
    isGlass = true
)

val LightAppleLiquidGlassColors = MonoColorPalette(
    background = Color(0xFFF2F2F7),
    foreground = Color(0xFF1C1C1E),
    card = Color(0xCCFFFFFF),
    cardForeground = Color(0xFF1C1C1E),
    popover = Color(0xEAFFFFFF),
    popoverForeground = Color(0xFF1C1C1E),
    primary = Color(0xFF007AFF),
    primaryForeground = PureWhite,
    secondary = Color(0x33E5E5EA),
    secondaryForeground = Color(0xFF1C1C1E),
    muted = Color(0x20E5E5EA),
    mutedForeground = Color(0xFF8E8E93),
    border = Color(0x2E000000),
    input = Color(0x22E5E5EA),
    ring = Color(0xFF007AFF),
    destructive = Color(0xFFFF3B30),
    destructiveForeground = PureWhite,
    isGlass = true
)

@Immutable
data class MonoShapes(
    val cardCornerRadius: Dp = 10.dp,
    val buttonCornerRadius: Dp = 8.dp,
    val inputCornerRadius: Dp = 8.dp,
    val badgeCornerRadius: Dp = 9999.dp,
    val isPill: Boolean = false,
    val isGlassTranslucent: Boolean = false
)

val MinimalShapes = MonoShapes(
    cardCornerRadius = 10.dp,
    buttonCornerRadius = 8.dp,
    inputCornerRadius = 8.dp,
    badgeCornerRadius = 9999.dp,
    isPill = false,
    isGlassTranslucent = false
)

val AppleGlassPillShapes = MonoShapes(
    cardCornerRadius = 24.dp,
    buttonCornerRadius = 9999.dp,
    inputCornerRadius = 20.dp,
    badgeCornerRadius = 9999.dp,
    isPill = true,
    isGlassTranslucent = true
)

val MaterialYouExpressiveShapes = MonoShapes(
    cardCornerRadius = 22.dp,
    buttonCornerRadius = 22.dp,
    inputCornerRadius = 16.dp,
    badgeCornerRadius = 12.dp,
    isPill = false,
    isGlassTranslucent = false
)

fun getDesignSystemShapes(system: String): MonoShapes {
    return when (system.uppercase()) {
        "APPLE_GLASS" -> AppleGlassPillShapes
        "MATERIAL_YOU" -> MaterialYouExpressiveShapes
        else -> MinimalShapes
    }
}

fun getAppThemePalette(themeName: String, isDark: Boolean): MonoColorPalette {
    return when (themeName.uppercase()) {
        "OLED" -> if (isDark) DarkOledColors else LightZincColors
        "LIQUID_GLASS", "GLASS" -> if (isDark) DarkLiquidGlassColors else LightLiquidGlassColors
        "APPLE_GLASS" -> if (isDark) DarkAppleLiquidGlassColors else LightAppleLiquidGlassColors
        "NORDIC" -> if (isDark) DarkNordicColors else LightZincColors
        "CYBER" -> if (isDark) DarkCyberColors else LightZincColors
        "SEPIA" -> if (isDark) DarkSepiaColors else LightSepiaColors
        else -> if (isDark) DarkZincColors else LightZincColors
    }
}
