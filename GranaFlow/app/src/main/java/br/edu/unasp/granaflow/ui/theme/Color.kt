package br.edu.unasp.granaflow.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val Green900 = Color(0xFF1A4D2E)
val Green700 = Color(0xFF23633C)
val Green500 = Color(0xFF2F8A52)
val Mint = Color(0xFF4ADE80)
val MintSoft = Color(0xFFE8F7EE)
val Navy = Color(0xFF232A3B)
val NavyMuted = Color(0xFF9AA3B5)
val Coral = Color(0xFFE5484D)
val CoralSoft = Color(0xFFFDECEC)
val Sky = Color(0xFF2B6CB0)
val SkySoft = Color(0xFFE8F1FA)
val Orange = Color(0xFFE8743B)
val OrangeSoft = Color(0xFFFDF0E8)

@Immutable
data class GranaColors(
    val background: Color,
    val surface: Color,
    val field: Color,
    val ink: Color,
    val muted: Color,
    val line: Color,
    val primary: Color,
    val onPrimary: Color,
    val mint: Color,
    val mintSoft: Color,
    val navy: Color,
    val income: Color,
    val expense: Color,
    val expenseSoft: Color,
    val isDark: Boolean
)

val LightGranaColors = GranaColors(
    background = Color(0xFFF5F7F6),
    surface = Color.White,
    field = Color(0xFFF5F7FA),
    ink = Color(0xFF111827),
    muted = Color(0xFF6B7280),
    line = Color(0xFFE8ECEF),
    primary = Green900,
    onPrimary = Color.White,
    mint = Mint,
    mintSoft = MintSoft,
    navy = Navy,
    income = Green700,
    expense = Coral,
    expenseSoft = CoralSoft,
    isDark = false
)

val DarkGranaColors = GranaColors(
    background = Color(0xFF0E1412),
    surface = Color(0xFF18201D),
    field = Color(0xFF222B27),
    ink = Color(0xFFF1F5F3),
    muted = Color(0xFF9AA6A0),
    line = Color(0xFF2A3430),
    primary = Green500,
    onPrimary = Color.White,
    mint = Mint,
    mintSoft = Color(0xFF1E3A2A),
    navy = Color(0xFF1B2130),
    income = Mint,
    expense = Color(0xFFFF6B6F),
    expenseSoft = Color(0xFF3A2224),
    isDark = true
)

val LocalGranaColors = staticCompositionLocalOf { LightGranaColors }
