package com.example.fitquest.ui.theme

import androidx.compose.ui.graphics.Color

/*
 * FitQuest premium palette.
 * The original color names are kept so every screen that already uses them
 * picks up the new look. Their values follow the original FitQuest colors,
 * tuned for contrast on dark surfaces.
 */

// Surfaces, darkest to lightest
val PrimaryColor = Color(0xFF0F1419)     // App background
val DarkSurface = Color(0xFF16181D)      // Sunken areas, camera footer
val CardBackground = Color(0xFF1E2027)   // Cards and list rows
val SurfaceRaised = Color(0xFF2A2D35)    // Chips, inputs on cards, tracks
val SurfaceHigh = Color(0xFF353943)      // Avatars, selected segments
val NavBarColor = Color(0xFF1A1A2E)      // Bottom navigation bar
val DividerColor = Color(0xFF2A2D35)

// Text
val TertiaryColor = Color(0xFFE8EAED)    // Main text on dark
val TextSecondary = Color(0xFF9A9DA3)    // Secondary text, 4.5:1 on cards
val White = Color(0xFFFFFFFF)
val Gray = Color(0xFF9A9DA3)

// Brand accent: electric blue, used for the main action on each screen
val SecondaryColor = Color(0xFF2D5FF7)
val AccentColor = Color(0xFF7FA2F5)      // Blue for links and small text on dark
val AccentDim = Color(0xFF26458F)        // Lightly trained muscles, soft fills

// Meaning colors
val SuccessColor = Color(0xFF00C853)     // Success, correct answers, done
val SuccessSurface = Color(0xFF0E2A1B)
val GoldColor = Color(0xFFFFAB00)        // XP, levels, streaks, trophies
val GoldSurface = Color(0xFF2E2410)
val WarningColor = Color(0xFFFFAB00)
val ErrorColor = Color(0xFFFF5A52)       // Wrong answers, errors
val ErrorSurface = Color(0xFF2E1414)

// Medals
val MedalGold = Color(0xFFFFAB00)
val MedalSilver = Color(0xFFC9CDD3)
val MedalBronze = Color(0xFFD9925A)

// Kept for older code that still refers to them
val Purple80 = Color(0xFFDDE1E1)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)
val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)
