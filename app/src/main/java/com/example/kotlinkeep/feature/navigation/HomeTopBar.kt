package com.example.kotlinkeep.feature.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotlinkeep.core.ui.DarkSurface
import com.example.kotlinkeep.core.ui.EnchantedGold
import com.example.kotlinkeep.core.ui.GameGoldBadge
import com.example.kotlinkeep.core.ui.GameScreenTitle

/**
 * Header shared by all five home pages: the game's name on the left and the player's gold on the
 * right, so the wallet is visible on every tab. The bar does not repeat the page name, since each
 * page names itself.
 *
 * @param gold The player's gold balance, or null before an account is attached.
 */
@Composable
internal fun HomeTopBar(gold: Int?) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GameScreenTitle(
                text = "Kotlin's Keep",
                modifier = Modifier.weight(1f),
                fontSize = 18.sp,
                maxLines = 1
            )
            if (gold != null) {
                GameGoldBadge(gold = gold)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(EnchantedGold.copy(alpha = 0.25f))
        )
    }
}
