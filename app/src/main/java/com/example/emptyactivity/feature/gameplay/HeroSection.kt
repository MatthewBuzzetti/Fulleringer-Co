package com.example.emptyactivity.feature.gameplay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import com.example.emptyactivity.core.model.DungeonCardUi
import com.example.emptyactivity.core.model.SlotId

/**
 * The hero area: a Row of left slot, hero card and right slot. Each of the three reports its
 * screen rectangle through onSlotBounds the MainGameScreen can work out where a card was put.
 *
 * @param heroName current text of the name field (its hoisted)
 * @param onHeroNameChange called as the user types
 * @param slotContents cards currently placed in the side slots
 * @param onSlotBounds receives (slot, rectangle in screen pixels) whenever a slot is laid out
 */

@Composable
internal fun HeroSection(
    hp: Int,
    maxHp: Int,
    heroName: String,
    onHeroNameChange: (String) -> Unit,
    slotContents: Map<SlotId, DungeonCardUi>,
    onSlotBounds: (SlotId, Rect) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // AI: onGloballyPositioned comes BEFORE rotate so we record the unrotated rectangle
            EmptySlot(
                emoji = "🧤",
                content = slotContents[SlotId.LEFT],
                modifier = Modifier
                    .weight(1f)
                    .onGloballyPositioned { onSlotBounds(SlotId.LEFT, it.boundsInRoot()) }, // Ai

            )
            HeroCard(
                hp = hp,
                maxHp = maxHp,
                heroName = heroName,
                onHeroNameChange = onHeroNameChange,
                modifier = Modifier
                    .weight(1.1f)
                    .onGloballyPositioned { onSlotBounds(SlotId.HERO, it.boundsInRoot()) }, // ai
            )
            EmptySlot(
                emoji = "🧤",
                content = slotContents[SlotId.RIGHT],
                modifier = Modifier
                    .weight(1f)
                    .onGloballyPositioned { onSlotBounds(SlotId.RIGHT, it.boundsInRoot()) }, // ai

            )
        }
    }
}
