package com.praisetechzw.netindicator.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light Neumorphic Palette — Soft Ceramic Alabaster-Mist
val NeuBaseLight = Color(0xFFE6ECF2)
val NeuSurfaceElevatedLight = Color(0xFFECF1F6)
val NeuInsetLight = Color(0xFFDCE4EC)
val NeuLightShadowLight = Color(0xFFFFFFFF)
val NeuDarkShadowLight = Color(0xFFBFCBD8)
val NeuRimLight = Color(0xFFF6F9FC)

val PrimaryLight = Color(0xFF007B8A)
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFCDECEF)
val OnPrimaryContainerLight = Color(0xFF002A30)

val SecondaryLight = Color(0xFF4F63D2)
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryContainerLight = Color(0xFFDEE3FA)
val OnSecondaryContainerLight = Color(0xFF101C5A)

val TertiaryLight = Color(0xFF00A896)
val OnTertiaryLight = Color(0xFFFFFFFF)
val TertiaryContainerLight = Color(0xFFC9F2EC)
val OnTertiaryContainerLight = Color(0xFF00362F)

val BackgroundLight = NeuBaseLight
val OnBackgroundLight = Color(0xFF17222C)
val SurfaceLight = NeuBaseLight
val OnSurfaceLight = Color(0xFF17222C)
val SurfaceVariantLight = NeuInsetLight
val OnSurfaceVariantLight = Color(0xFF526273)
val OutlineVariantLight = Color(0xFFC8D3DF)
val ErrorLight = Color(0xFFD63B4B)
val OnErrorLight = Color(0xFFFFFFFF)

// Dark Neumorphic Palette — Matte Machined Slate-Graphite
val NeuBaseDark = Color(0xFF1E242D)
val NeuSurfaceElevatedDark = Color(0xFF232A35)
val NeuInsetDark = Color(0xFF161B22)
val NeuLightShadowDark = Color(0xFF2D3644)
val NeuDarkShadowDark = Color(0xFF10141A)
val NeuRimDark = Color(0xFF343E4E)

val PrimaryDark = Color(0xFF43D9E8)
val OnPrimaryDark = Color(0xFF002A30)
val PrimaryContainerDark = Color(0xFF134852)
val OnPrimaryContainerDark = Color(0xFFB5F4FA)

val SecondaryDark = Color(0xFF8B9BFF)
val OnSecondaryDark = Color(0xFF131D54)
val SecondaryContainerDark = Color(0xFF273161)
val OnSecondaryContainerDark = Color(0xFFE0E5FF)

val TertiaryDark = Color(0xFF3EDBC8)
val OnTertiaryDark = Color(0xFF003730)
val TertiaryContainerDark = Color(0xFF0F4A43)
val OnTertiaryContainerDark = Color(0xFFBDF7EF)

val BackgroundDark = NeuBaseDark
val OnBackgroundDark = Color(0xFFEAF0F6)
val SurfaceDark = NeuBaseDark
val OnSurfaceDark = Color(0xFFEAF0F6)
val SurfaceVariantDark = NeuInsetDark
val OnSurfaceVariantDark = Color(0xFF96A5B6)
val OutlineVariantDark = Color(0xFF2E3744)
val ErrorDark = Color(0xFFFF7280)
val OnErrorDark = Color(0xFF4A0A12)

// Semantic colours for signal quality & data split indicators
val SignalExcellent = Color(0xFF00B96B)
val SignalGood = Color(0xFF4CD964)
val SignalFair = Color(0xFFE6A800)
val SignalPoor = Color(0xFFF57C00)
val SignalBad = Color(0xFFE03E4F)

val WifiAccent = Color(0xFF00A896)
val MobileAccent = Color(0xFFF59E0B)

@Immutable
data class NeumorphicColors(
    val base: Color,
    val surfaceElevated: Color,
    val insetFloor: Color,
    val lightShadow: Color,
    val darkShadow: Color,
    val rimHighlight: Color,
    val isDark: Boolean
)

val LightNeumorphicColors = NeumorphicColors(
    base = NeuBaseLight,
    surfaceElevated = NeuSurfaceElevatedLight,
    insetFloor = NeuInsetLight,
    lightShadow = NeuLightShadowLight,
    darkShadow = NeuDarkShadowLight,
    rimHighlight = NeuRimLight,
    isDark = false
)

val DarkNeumorphicColors = NeumorphicColors(
    base = NeuBaseDark,
    surfaceElevated = NeuSurfaceElevatedDark,
    insetFloor = NeuInsetDark,
    lightShadow = NeuLightShadowDark,
    darkShadow = NeuDarkShadowDark,
    rimHighlight = NeuRimDark,
    isDark = true
)

val LocalNeumorphicColors = staticCompositionLocalOf { LightNeumorphicColors }