package com.example.emptyactivity.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.emptyactivity.R

@Composable
fun HowToPlayScreen(
    modifier: Modifier = Modifier
) {
    var currentStep by rememberSaveable { mutableStateOf(1) }
    val totalSteps = 7

    val tutorialSteps = listOf(
        TutorialStep(
            title = "Welcome to Scoundrel",
            description = "Scoundrel is a mini-rogue-lite card game played with a standard deck of cards (excluding jokers). Manage your health, weapons, and potions as you clear rooms of monsters and loot.",
            imageRes = R.drawable.matthew
        ),
        TutorialStep(
            title = "Rooms & Dealing",
            description = "Each room presents 4 cards. You must interact with 3 of the 4 cards before moving to the next room. Choose your battles and items wisely!",
            imageRes = R.drawable.darcy
        ),
        TutorialStep(
            title = "Monsters (Spades & Clubs)",
            description = "Monsters deal damage equal to their face value (2-10, Jack/Queen/King = 10, Ace = 11). Defeat them bare-handed or use equipped weapons to reduce damage.",
            imageRes = R.drawable.sean
        ),
        TutorialStep(
            title = "Weapons (Diamonds)",
            description = "Equip weapons to slash monsters for less damage. A weapon can slay monsters lower than its durability or last used attack value, but remember weapon degradation rules!",
            imageRes = R.drawable.islam
        ),
        TutorialStep(
            title = "Health Potions (Hearts)",
            description = "Drink potions to restore health up to your maximum (usually 20 HP). But be careful: you cannot drink a potion immediately after fighting a monster in the same room if you took damage!",
            imageRes = R.drawable.matthew
        ),
        TutorialStep(
            title = "Relics & Gear",
            description = "Unlock and equip powerful relics from the shop to gain special abilities, such as defeating 1 HP monsters instantly or boosting your stats.",
            imageRes = R.drawable.darcy
        ),
        TutorialStep(
            title = "Victory & Defeat",
            description = "Survive through the deck until all cards are cleared to win. If your health drops to 0, your adventure ends. Good luck, traveler!",
            imageRes = R.drawable.sean
        )
    )

    val stepData = tutorialSteps.getOrNull(currentStep - 1) ?: tutorialSteps[0]

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "How To Play",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Step $currentStep/$totalSteps",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Illustration / Image
            Image(
                painter = painterResource(stepData.imageRes),
                contentDescription = stepData.title,
                modifier = Modifier
                    .size(160.dp)
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stepData.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stepData.description,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }

        // Two buttons back and forth
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = {
                    if (currentStep > 1) {
                        currentStep--
                    }
                },
                enabled = currentStep > 1
            ) {
                Text("Previous")
            }

            Button(
                onClick = {
                    if (currentStep < totalSteps) {
                        currentStep++
                    }
                },
                enabled = currentStep < totalSteps
            ) {
                Text("Next")
            }
        }
    }
}

data class TutorialStep(
    val title: String,
    val description: String,
    val imageRes: Int
)
