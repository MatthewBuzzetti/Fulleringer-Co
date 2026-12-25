package com.example.kotlinkeep.feature.gameplay

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.example.emptyactivity.feature.gameplay.models.cards.Card
import com.example.emptyactivity.feature.gameplay.models.cards.Monster
import com.example.emptyactivity.feature.gameplay.models.cards.Potion
import com.example.emptyactivity.feature.gameplay.models.cards.Shield
import com.example.emptyactivity.feature.gameplay.models.cards.Weapon
import com.example.kotlinkeep.core.ui.ArcanePurpleLight
import com.example.kotlinkeep.core.ui.DarkBackground
import com.example.kotlinkeep.core.ui.DarkSurface
import com.example.kotlinkeep.core.ui.TealFrame
import org.jetbrains.compose.resources.DrawableResource

/**
 * How a card looks. Every card has the same dark body (matching the rest of the app); only its
 * [accent] colour changes with the card type, so the four types are told apart at a glance.
 *
 * @property accent frame, glow and value badge colour of this card type
 * @property emoji placeholder artwork used when no image is supplied
 * @property valueIcon small symbol next to the value, saying what the number does
 * @property imageRes optional drawable that replaces the emoji later on
 */
internal data class CardStyle(
    val accent: Color,
    val emoji: String,
    val valueIcon: String,
    val imageRes: DrawableResource? = null
) {
    /** Dark body, lightly tinted with the accent at the top. */
    val background: Brush
        get() = Brush.verticalGradient(
            listOf(lerp(DarkSurface, accent, BODY_TINT), DarkSurface, DarkBackground)
        )
}

// how much of the accent colour tints the top of the card body
private const val BODY_TINT = 0.3f

private val MonsterRed = Color(0xFFE5484D)
private val WeaponSteel = Color(0xFFCFD8DC)

private val MonsterStyle = CardStyle(accent = MonsterRed, emoji = "👹", valueIcon = "💀")
private val WeaponStyle = CardStyle(accent = WeaponSteel, emoji = "🗡️", valueIcon = "⚔")
private val ShieldStyle = CardStyle(accent = TealFrame, emoji = "🛡️", valueIcon = "🛡")
private val PotionStyle = CardStyle(accent = ArcanePurpleLight, emoji = "🧪", valueIcon = "♥")

/** Picks the look of a card from its class. The `when` is exhaustive because Card is sealed. */
internal fun Card.style(): CardStyle = when (this) {
    is Monster -> MonsterStyle
    is Shield -> ShieldStyle
    is Potion -> PotionStyle
    is Weapon -> WeaponStyle
}
