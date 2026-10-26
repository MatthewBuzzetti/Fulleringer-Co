package com.example.emptyactivity.core.model

import androidx.annotation.DrawableRes

/**
 * Display data for one card .
 *
 * @property name the name shown on the cards
 * @property value number shown in the top-right banner (its the attack or amount)
 * @property kind the card type (this will be used more later)
 * @property emoji placeholder artwork used when no image is supplied
 * @property imageRes optional drawable that replaces the emoji later on
 */
data class DungeonCardUi(
    val name: String,
    val value: Int,
    val kind: CardKind,
    val emoji: String,
    @DrawableRes val imageRes: Int? = null,
)
