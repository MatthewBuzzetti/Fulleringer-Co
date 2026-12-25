package com.example.kotlinkeep.feature.shop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotlinkeep.core.model.ShopItem
import com.example.kotlinkeep.core.ui.DarkSurface
import com.example.kotlinkeep.core.ui.GameTextPanel
import com.example.kotlinkeep.core.ui.SketchBorderDark
import com.example.kotlinkeep.core.ui.TextMuted

/**
 * Stateless 2-column grid rendering all shop items.
 *
 * @param items List of [ShopItem] objects to render in the grid.
 * @param ownedIds Ids of the relics the player already bought.
 * @param gold Gold the player currently owns, used to flag unaffordable relics.
 * @param onItemClick Callback triggered when an item card is clicked.
 * @param modifier Layout modifier applied to the outer container.
 */
@Composable
fun ShopGrid(
    items: List<ShopItem>,
    ownedIds: Set<String>,
    gold: Int,
    onItemClick: (ShopItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .border(2.dp, SketchBorderDark, RoundedCornerShape(24.dp))
            .background(DarkSurface, RoundedCornerShape(24.dp))
            .padding(12.dp)
    ) {
        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                GameTextPanel(
                    text = "No relics match your search.",
                    fontSize = 15.sp,
                    color = TextMuted
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items, key = { it.id }) { item ->
                    ShopCard(
                        item = item,
                        owned = item.id in ownedIds,
                        canAfford = gold >= item.price,
                        onClick = { onItemClick(item) }
                    )
                }
            }
        }
    }
}
