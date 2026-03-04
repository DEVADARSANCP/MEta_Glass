package com.metalens.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.core.view.WindowCompat

// ── MetaLens Dark Palette ────────────────────────────────────────────
// Deep blacks with purple glow accents — "light emerging from darkness"

// Purples (gradient family)
val PurpleGlow      = Color(0xFFBB86FC)   // Vibrant purple — primary accent
val PurpleMedium    = Color(0xFF9C5CF7)   // Mid-tone purple — interactive surfaces
val PurpleDeep      = Color(0xFF7B2FDB)   // Deep purple — containers
val PurpleDark      = Color(0xFF3700B3)   // Darkest purple — pressed states
val PurpleSoft      = Color(0xFFD0BCFF)   // Soft lavender — on-container text
val PurpleSubtle    = Color(0xFFE8DEF8)   // Light lavender — subtle highlights

// Blacks
val BlackPure       = Color(0xFF000000)   // True black — deepest background
val BlackDeep       = Color(0xFF0A0A0F)   // Near-black with slight blue tint
val BlackSurface    = Color(0xFF121218)   // Card/surface black
val BlackElevated   = Color(0xFF1C1C24)   // Elevated surface
val BlackOutline    = Color(0xFF2A2A35)   // Borders & outlines

// Whites
val WhitePure       = Color.White
val WhiteText       = Color(0xFFF0F0F5)   // Slightly warm white for body text
val WhiteMuted      = Color(0xFFB0B0C0)   // Muted white for secondary text

// Accent
val ErrorRed        = Color(0xFFCF6679)   // Dark-theme-friendly error red
val ErrorRedDark    = Color(0xFF93000A)   // Error container

// ── Color Scheme ─────────────────────────────────────────────────────
private val MetaLensDarkColorScheme = darkColorScheme(
    // Primary family — the purple glow
    primary             = PurpleGlow,
    onPrimary           = BlackPure,
    primaryContainer    = PurpleDeep,
    onPrimaryContainer  = PurpleSubtle,

    // Secondary family — slightly different purple shade
    secondary           = PurpleMedium,
    onSecondary         = BlackPure,
    secondaryContainer  = PurpleDark,
    onSecondaryContainer = PurpleSoft,

    // Tertiary family — soft lavender
    tertiary            = PurpleSoft,
    onTertiary          = BlackPure,
    tertiaryContainer   = PurpleDark,
    onTertiaryContainer = PurpleSubtle,

    // Error
    error               = ErrorRed,
    onError             = BlackPure,
    errorContainer      = ErrorRedDark,
    onErrorContainer    = Color(0xFFFFDAD6),

    // Backgrounds — deep blacks
    background          = BlackDeep,
    onBackground        = WhiteText,

    // Surfaces — dark cards
    surface             = BlackSurface,
    onSurface           = WhiteText,
    surfaceVariant      = BlackElevated,
    onSurfaceVariant    = WhiteMuted,

    // Outlines
    outline             = BlackOutline,
    outlineVariant      = Color(0xFF1F1F28),

    // Inverse (for snackbars, etc.)
    inverseSurface      = WhiteText,
    inverseOnSurface    = BlackDeep,
    inversePrimary      = PurpleDark,

    // Scrim
    scrim               = BlackPure,
)

// ── Custom Typography ────────────────────────────────────────────────
// Slightly bolder headlines for a premium feel
private val MetaLensTypography = Typography(
    displayLarge  = Typography().displayLarge.copy(fontWeight = FontWeight.Bold, color = WhitePure),
    displayMedium = Typography().displayMedium.copy(fontWeight = FontWeight.Bold, color = WhitePure),
    displaySmall  = Typography().displaySmall.copy(fontWeight = FontWeight.SemiBold, color = WhitePure),
    headlineLarge = Typography().headlineLarge.copy(fontWeight = FontWeight.Bold, color = WhitePure),
    headlineMedium = Typography().headlineMedium.copy(fontWeight = FontWeight.SemiBold, color = WhitePure),
    headlineSmall = Typography().headlineSmall.copy(fontWeight = FontWeight.SemiBold, color = WhiteText),
    titleLarge    = Typography().titleLarge.copy(fontWeight = FontWeight.SemiBold, color = WhitePure),
    titleMedium   = Typography().titleMedium.copy(fontWeight = FontWeight.Medium, color = WhiteText),
    titleSmall    = Typography().titleSmall.copy(fontWeight = FontWeight.Medium, color = WhiteText),
)

// ── Gradient Brushes (available to any screen that wants the purple glow) ──
/** Vertical gradient for backgrounds: black → purple glow → black */
val PurpleGlowGradient = Brush.verticalGradient(
    colors = listOf(
        BlackDeep,
        PurpleDeep.copy(alpha = 0.35f),
        BlackDeep,
    ),
)

/** Radial-style sweep for card highlights */
val PurpleRadialGlow = Brush.radialGradient(
    colors = listOf(
        PurpleMedium.copy(alpha = 0.25f),
        Color.Transparent,
    ),
)

/** Horizontal gradient for top/bottom bars */
val PurpleBarGradient = Brush.horizontalGradient(
    colors = listOf(
        BlackDeep,
        PurpleDeep.copy(alpha = 0.20f),
        BlackDeep,
    ),
)

// ── Theme Composable ─────────────────────────────────────────────────
@Composable
fun MetaLensTheme(content: @Composable () -> Unit) {
    val colorScheme = MetaLensDarkColorScheme

    // Paint the system bars to match our dark theme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = BlackDeep.toArgb()
            window.navigationBarColor = BlackDeep.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MetaLensTypography,
        content = content,
    )
}
