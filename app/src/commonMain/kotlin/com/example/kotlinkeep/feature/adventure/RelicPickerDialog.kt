package com.example.kotlinkeep.feature.adventure

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.kotlinkeep.core.model.ShopItem
import com.example.kotlinkeep.core.ui.DarkBackground
import com.example.kotlinkeep.core.ui.DarkSurface
import com.example.kotlinkeep.core.ui.EnchantedGold
import com.example.kotlinkeep.core.ui.GameTextPanel
import com.example.kotlinkeep.core.ui.SketchBorderDark
import com.example.kotlinkeep.core.ui.TextMuted
import com.example.kotlinkeep.core.ui.TextWhite
import org.jetbrains.compose.resources.painterResource

/**
 * Dialog listing the relics the player owns so one can be equipped into a slot.
 *
 * Tapping a relic opens [RelicDetailDialog] with its artwork, name and description, where the
 * player confirms with the select button.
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
    var previewRelic by remember { mutableStateOf<ShopItem?>(null) }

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
                                .clickable { previewRelic = relic }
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

    val relic = previewRelic
    if (relic != null) {
        RelicDetailDialog(
            relic = relic,
            onSelect = { onSelect(relic) },
            onDismiss = { previewRelic = null }
        )
    }
}

/**
 * Compact detail card for one relic: artwork, name, description, a select button at the bottom
 * and an X at the top right that goes back to the picker list.
 *
 * @param relic Relic being previewed.
 * @param onSelect Callback that equips the relic into the slot being edited.
 * @param onDismiss Callback that closes this detail and returns to the picker.
 */
@Composable
private fun RelicDetailDialog(
    relic: ShopItem,
    onSelect: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface, RoundedCornerShape(20.dp))
                .border(2.dp, SketchBorderDark, RoundedCornerShape(20.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Relic",
                    color = TextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close relic details",
                        tint = TextWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Image(
                painter = painterResource(relic.imageRes),
                contentDescription = relic.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, SketchBorderDark, RoundedCornerShape(14.dp))
                    .background(DarkBackground)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = relic.name,
                color = TextWhite,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = relic.description.ifBlank { "This relic has no description yet." },
                color = TextMuted,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 160.dp)
                    .verticalScroll(rememberScrollState())
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onSelect,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EnchantedGold,
                    contentColor = DarkBackground
                )
            ) {
                Text(text = "Select", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
