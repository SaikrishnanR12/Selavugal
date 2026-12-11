package com.sai.selavugal.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val Paper = Color(0xFFEDE6D6)
val PaperRaised = Color(0xFFF5F0E4)
val Ink = Color(0xFF24211B)
val InkSoft = Color(0xFF6B6452)
val Rule = Color(0xFFC9BFA6)

// Brand accents — no green anywhere, matches the app's neon violet/blue logo
val Violet = Color(0xFF5B4FE0)
val VioletDeep = Color(0xFF3A2FA8)
val VioletGlow = Color(0xFF8C7BFF)
val Teal = Color(0xFF17B8C4)
val TealGlow = Color(0xFF5EE6D9)
val StampRed = Color(0xFFE5484D)
val TodayBlue = Color(0xFF2F6FED)
val Gold = Color(0xFFF2A93B)
val GoldGlow = Color(0xFFFFD073)

// Scoped exception to the "no green" rule above: used ONLY for "+amount" savings additions,
// per an explicit request — not a general brand accent.
val SavingsGreen = Color(0xFF2E9E5B)

// Neutrals for glass/elevated surfaces on top of gradients
val GlassWhite = Color(0x33FFFFFF)
val GlassWhiteSoft = Color(0x1AFFFFFF)
val OnGradient = Color(0xFFFFFFFF)
val OnGradientSoft = Color(0xCCFFFFFF)

/**
 * Reusable gradient brushes for the "come to life" redesign — hero cards,
 * FAB, chart fills. Kept to the existing violet/teal/gold/red brand set
 * (no green) so everything stays on-brand.
 */
object Gradients {
    val Hero = Brush.linearGradient(listOf(VioletDeep, Violet, Color(0xFF6E5BFF)))
    val HeroNight = Brush.linearGradient(listOf(Color(0xFF120B3E), VioletDeep, Violet))
    val TealFade = Brush.linearGradient(listOf(Teal, TealGlow))
    val GoldFade = Brush.linearGradient(listOf(Gold, GoldGlow))
    val RedFade = Brush.linearGradient(listOf(StampRed, Color(0xFFFF7A7E)))
    val VioletFade = Brush.linearGradient(listOf(Violet, VioletGlow))

    fun bar(color: Color) = Brush.verticalGradient(listOf(color, color.copy(alpha = 0.55f)))

    /** Picks a status gradient for the smart budget ring: teal = comfortable, gold = tight, red = over. */
    fun forBudgetFraction(usedFraction: Float): Brush = when {
        usedFraction >= 1f -> RedFade
        usedFraction >= 0.85f -> GoldFade
        else -> TealFade
    }
}
