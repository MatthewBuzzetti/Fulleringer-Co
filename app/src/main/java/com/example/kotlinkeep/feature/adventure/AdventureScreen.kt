package com.example.kotlinkeep.feature.adventure

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.kotlinkeep.R
import com.example.kotlinkeep.core.model.ShopItem
import com.example.kotlinkeep.core.ui.DarkBackground
import com.example.kotlinkeep.core.ui.GamePrimaryButton
import com.example.kotlinkeep.core.ui.GameTextPanel
import com.example.kotlinkeep.core.ui.TextMuted
import com.example.kotlinkeep.core.ui.TextWhite
import com.example.kotlinkeep.feature.navigation.gameplayRoute
import com.example.kotlinkeep.feature.shop.LocalShopState

/**
 * Adventure landing screen.
 *
 * The three slots hold the relics taken into a run. Tapping a slot opens a picker with the
 * player's owned relics; each relic can occupy one slot only, so choosing a relic that is
 * already equipped in another slot moves it here instead of duplicating it.
 *
 * The player's relics come from [LocalShopState]. The picked slots are held by the caller so
 * they survive this screen leaving composition, which happens whenever the player switches
 * tabs or leaves for a run and comes back.
 *
 * @param navController Navigation controller used by the Start button.
 * @param selectedIds Relic id per slot, owned by the caller.
 * @param onSelectedIdsChange Applied when a slot is equipped or cleared.
 */
@Composable
fun AdventureScreen(
    navController: NavController,
    selectedIds: List<String?>,
    onSelectedIdsChange: (List<String?>) -> Unit
) {
    val ownedRelics = LocalShopState.current?.ownedRelics.orEmpty()
    var activeSlot by remember { mutableStateOf(0) }
    var pickingSlot by remember { mutableStateOf<Int?>(null) }

    val selectedRelics = List(RELIC_SLOT_COUNT) { index ->
        ownedRelics.firstOrNull { it.id == selectedIds.getOrNull(index) }
    }

    // A relic may sit in one slot at a time: equipping it again moves it from the old slot.
    fun equip(slotIndex: Int, relic: ShopItem) {
        val updated = slotIds(selectedIds)
        val previousSlot = updated.indexOf(relic.id)
        if (previousSlot >= 0) {
            updated[previousSlot] = null
        }
        updated[slotIndex] = relic.id
        onSelectedIdsChange(updated)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground.copy(alpha = 0.85f))
    ) {
        // Upper Wall & Door Section (Brick Wall + Centered Door)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.2f)
                .clipToBounds()
        ) {
            Image(
                painter = painterResource(R.drawable.brick_wall),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Image(
                painter = painterResource(R.drawable.door),
                contentDescription = "Dungeon Door",
                contentScale = ContentScale.Fit,
                alignment = Alignment.BottomCenter,
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = 70.dp)
                    .align(Alignment.BottomCenter)
            )
        }

        // Lower Section on Black Background
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    top = 16.dp,
                    bottom = 100.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameTextPanel(
                text = "Take up to 3 relics into battle",
                color = TextMuted,
                fontSize = 12.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(RELIC_SLOT_COUNT) { index ->
                    RelicSlot(
                        relic = selectedRelics[index],
                        slotNumber = index + 1,
                        onClick = {
                            activeSlot = index
                            pickingSlot = index
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            GameTextPanel(
                text = "Your relics (${ownedRelics.size})",
                color = TextWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            GamePrimaryButton(
                text = "Start",
                onClick = {
                    // the picked relics go with the run (shown above the dungeon row in game)
                    navController.navigate(gameplayRoute(selectedIds))
                },
                fontSize = 18.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
            )
        }
    }

    val slotIndex = pickingSlot
    if (slotIndex != null) {
        RelicPickerDialog(
            ownedRelics = ownedRelics,
            onSelect = { relic ->
                equip(slotIndex, relic)
                activeSlot = slotIndex
                pickingSlot = null
            },
            onClear = {
                onSelectedIdsChange(slotIds(selectedIds).also { it[slotIndex] = null })
                activeSlot = slotIndex
                pickingSlot = null
            },
            onDismiss = { pickingSlot = null }
        )
    }
}

/** How many relics one run can take into the dungeon. */
const val RELIC_SLOT_COUNT = 3

/** The picked slots padded to [RELIC_SLOT_COUNT], so a short list never shifts the others. */
private fun slotIds(ids: List<String?>): MutableList<String?> =
    List(RELIC_SLOT_COUNT) { ids.getOrNull(it) }.toMutableList()

@Preview(showBackground = true)
@Composable
fun AdventureScreenPreview() {
    var selectedIds by remember { mutableStateOf(List<String?>(RELIC_SLOT_COUNT) { null }) }
    AdventureScreen(
        navController = rememberNavController(),
        selectedIds = selectedIds,
        onSelectedIdsChange = { selectedIds = it }
    )
}
