package com.example.kotlinkeep.feature.adventure

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotlinkeep.core.model.ShopItem
import com.example.kotlinkeep.core.ui.DarkSurface
import com.example.kotlinkeep.core.ui.EnchantedGold
import com.example.kotlinkeep.core.ui.GameTextPanel
import com.example.kotlinkeep.core.ui.TextMuted
import com.example.kotlinkeep.core.ui.TextWhite

/**
 * Dialog listing the relics the player owns so one can be equipped into a slot.
 *
 * @param ownedRelics Every relic the signed-in player bought in the shop.
 * @param onSelect Callback triggered with the relic the player picked.
 * @param onClear Callback that empties the slot being edited.
 * @param onDismiss Callback triggered when the dialog is dismissed without a choice.
 */
@Composable
fun RelicPickerDialog(
    ownedRelics: List<ShopItem>,
    onSelect: (ShopItem) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            GameTextPanel(
                text = "Choose a relic",
                fontSize = 18.sp,
                color = TextWhite,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            if (ownedRelics.isEmpty()) {
                GameTextPanel(
                    text = "You don't own any relics yet. Buy one in the Shop first.",
                    color = TextMuted,
                    fontSize = 14.sp
                )
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                    items(ownedRelics, key = { it.id }) { relic ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(relic) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(relic.imageRes),
                                contentDescription = relic.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 56.dp, height = 40.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            GameTextPanel(text = relic.name, color = TextWhite, fontSize = 14.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Close", color = EnchantedGold)
            }
        },
        dismissButton = {
            if (ownedRelics.isNotEmpty()) {
                TextButton(onClick = onClear) {
                    Text(text = "Clear slot", color = TextMuted)
                }
            }
        }
    )
}
