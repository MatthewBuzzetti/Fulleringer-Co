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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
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
 * The player's relics come from [LocalShopState], so this screen is not handed any data
 * through its arguments.
 *
 * @param navController Navigation controller used by the Start button.
 */
@Composable
fun AdventureScreen(
    navController: NavController
) {
    val ownedRelics = LocalShopState.current?.ownedRelics.orEmpty()
    var selectedIds by remember { mutableStateOf(listOf<String?>(null, null, null)) }
    var activeSlot by remember { mutableStateOf(0) }
    var pickingSlot by remember { mutableStateOf<Int?>(null) }

    val selectedRelics = selectedIds.map { id -> ownedRelics.firstOrNull { it.id == id } }

    // A relic may sit in one slot at a time: equipping it again moves it from the old slot.
    fun equip(slotIndex: Int, relic: ShopItem) {
        val updated = selectedIds.toMutableList()
        val previousSlot = updated.indexOf(relic.id)
        if (previousSlot >= 0) {
            updated[previousSlot] = null
        }
        updated[slotIndex] = relic.id
        selectedIds = updated
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f))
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
            Text(
                text = "Take up to 3 relics into battle",
                color = TextMuted,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(3) { index ->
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

            Text(
                text = "Your relics (${ownedRelics.size})",
                color = TextWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    // the picked relics go with the run (shown above the dungeon row in game)
                    navController.navigate(gameplayRoute(selectedIds))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Start",
                    fontSize = 18.sp
                )
            }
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
                selectedIds = selectedIds.toMutableList().also { it[slotIndex] = null }
                activeSlot = slotIndex
                pickingSlot = null
            },
            onDismiss = { pickingSlot = null }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AdventureScreenPreview() {
    AdventureScreen(navController = rememberNavController())
}
