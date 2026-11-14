package com.example.kotlinkeep.feature.gameplay

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.emptyactivity.feature.gameplay.models.cards.Card
import com.example.emptyactivity.feature.gameplay.models.cards.Monster
import com.example.emptyactivity.feature.gameplay.models.cards.Potion
import com.example.emptyactivity.feature.gameplay.models.cards.Shield
import com.example.emptyactivity.feature.gameplay.models.cards.Weapon
import com.example.kotlinkeep.core.ui.TealFrame

/**
 * How a card looks: frame colour, background gradient and artwork.
 *
 * @property emoji placeholder artwork used when no image is supplied
 * @property imageRes optional drawable that replaces the emoji later on
 */
internal data class CardStyle(
    val frame: Color,
    val background: Brush,
    val emoji: String,
    @DrawableRes val imageRes: Int? = null
)

// AI was used in determining the original colours.
private val MonsterStyle = CardStyle(
    frame = Color(0xFF4A5566),
    background = Brush.verticalGradient(listOf(Color(0xFFFF9A5A), Color(0xFFD64F86), Color(0xFF6A2F86))),
    emoji = "👹"
)
private val ShieldStyle = CardStyle(
    frame = TealFrame,
    background = Brush.verticalGradient(listOf(Color(0xFF35B7DA), Color(0xFF1B7FA0))),
    emoji = "🛡️"
)
private val PotionStyle = CardStyle(
    frame = Color(0xFF66D96B),
    background = Brush.verticalGradient(listOf(Color(0xFFB07CFF), Color(0xFF7B3FD1), Color(0xFF3E1F7A))),
    emoji = "🧪"
)
private val WeaponStyle = CardStyle(
    frame = Color(0xFFCFD8DC),
    background = Brush.verticalGradient(listOf(Color(0xFFE57373), Color(0xFFC62828), Color(0xFF5D1010))),
    emoji = "🗡️"
)

/** Picks the look of a card from its class. The `when` is exhaustive because Card is sealed. */
internal fun Card.style(): CardStyle = when (this) {
    is Monster -> MonsterStyle
    is Shield -> ShieldStyle
    is Potion -> PotionStyle
    is Weapon -> WeaponStyle
}
