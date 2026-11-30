package com.example.kotlinkeep.feature.tutorial

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kotlinkeep.R
import com.example.kotlinkeep.core.ui.DarkBackground
import com.example.kotlinkeep.core.ui.TealFrame
import androidx.compose.foundation.background
import com.example.kotlinkeep.core.ui.DarkBackground
@Composable
fun HowToPlayScreen(
    modifier: Modifier = Modifier,
    onStartInteractiveTutorial: (() -> Unit)? = null
) {
    var currentStep by rememberSaveable { mutableStateOf(1) }
    val totalSteps = 7

    val tutorialSteps = listOf(
        TutorialStep(
            title = "Basics",
            description = "Hack 'n Stack is a deck based dungeon crawling roguelite game, draw through your deck collecting items and defeating monsters, play through the deck to win!",
            imageRes = R.drawable.matthew
        ),
        TutorialStep(
            title = "Rooms & Dealing",
            description = "Each room presents 4 cards. You must interact with 3 of the 4 cards before moving to the next room. Choose your battles and items wisely!",
            imageRes = R.drawable.darcy
        ),
        TutorialStep(
            title = "Monsters",
            description = "Monsters deal damage equal to the number on their card. Defeat them bare-handed or use equipped weapons to reduce damage.",
            imageRes = R.drawable.sean
        ),
        TutorialStep(
            title = "Weapons",
            description = "Equip weapons to damage enemies, if the damage exceeds the monster's health, the monster is slain and the weapon loses that much attack.",
            imageRes = R.drawable.islam
        ),
        TutorialStep(
            title = "Health Potions",
            description = "Drink potions to restore the amount of health written on the card. Be careful, any overhealed health is wasted!",
            imageRes = R.drawable.matthew
        ),
        TutorialStep(
            title = "Relics",
            description = "Unlock and equip powerful relics from the shop to gain special abilities. Three relics can be equipped per run!",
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
            .background(DarkBackground.copy(alpha = 0.85f))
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

            if (onStartInteractiveTutorial != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onStartInteractiveTutorial,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TealFrame
                    ),
                    modifier = Modifier.fillMaxWidth(0.85f)
                ) {
                    Text(
                        "Play Interactive Tutorial",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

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
