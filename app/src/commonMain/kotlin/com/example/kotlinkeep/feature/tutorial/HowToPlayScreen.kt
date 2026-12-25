package com.example.kotlinkeep.feature.tutorial

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotlinkeep.core.ui.DarkBackground
import com.example.kotlinkeep.core.ui.EnchantedGold
import com.example.kotlinkeep.core.ui.GameOutlinedButton
import com.example.kotlinkeep.core.ui.GamePrimaryButton
import com.example.kotlinkeep.core.ui.GameScreenTitle
import com.example.kotlinkeep.core.ui.GameTextPanel
import com.example.kotlinkeep.generated.resources.Res
import com.example.kotlinkeep.generated.resources.darcy
import com.example.kotlinkeep.generated.resources.islam
import com.example.kotlinkeep.generated.resources.matthew
import com.example.kotlinkeep.generated.resources.sean
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * Step-by-step tutorial page, styled like the shop: dark surface panels, boxed text and gold buttons.
 *
 * @param onStartInteractiveTutorial Optional callback that launches the guided popup tutorial.
 */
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
            imageRes = Res.drawable.matthew
        ),
        TutorialStep(
            title = "Rooms & Dealing",
            description = "Each room presents 4 cards. You must interact with 3 of the 4 cards before moving to the next room. Choose your battles and items wisely!",
            imageRes = Res.drawable.darcy
        ),
        TutorialStep(
            title = "Monsters",
            description = "Monsters deal damage equal to the number on their card. Defeat them bare-handed or use equipped weapons to reduce damage.",
            imageRes = Res.drawable.sean
        ),
        TutorialStep(
            title = "Weapons",
            description = "Equip weapons to damage enemies, if the damage exceeds the monster's health, the monster is slain and the weapon loses that much attack.",
            imageRes = Res.drawable.islam
        ),
        TutorialStep(
            title = "Health Potions",
            description = "Drink potions to restore the amount of health written on the card. Be careful, any overhealed health is wasted!",
            imageRes = Res.drawable.matthew
        ),
        TutorialStep(
            title = "Relics",
            description = "Unlock and equip powerful relics from the shop to gain special abilities. Three relics can be equipped per run!",
            imageRes = Res.drawable.darcy
        ),
        TutorialStep(
            title = "Victory & Defeat",
            description = "Survive through the deck until all cards are cleared to win. If your health drops to 0, your adventure ends. Good luck, traveler!",
            imageRes = Res.drawable.sean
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GameScreenTitle(text = "How To Play")

            if (onStartInteractiveTutorial != null) {
                GamePrimaryButton(
                    text = "Play Interactive Tutorial",
                    onClick = onStartInteractiveTutorial,
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(48.dp)
                )
            }

            GameTextPanel(
                text = "Step $currentStep/$totalSteps",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = EnchantedGold
            )

            Image(
                painter = painterResource(stepData.imageRes),
                contentDescription = stepData.title,
                modifier = Modifier
                    .size(150.dp)
                    .padding(8.dp)
            )

            GameTextPanel(
                text = stepData.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            GameTextPanel(
                text = stepData.description,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Two buttons back and forth
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GameOutlinedButton(
                text = "Previous",
                onClick = { if (currentStep > 1) currentStep-- },
                enabled = currentStep > 1,
                modifier = Modifier.weight(1f)
            )

            GamePrimaryButton(
                text = "Next",
                onClick = { if (currentStep < totalSteps) currentStep++ },
                enabled = currentStep < totalSteps,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

data class TutorialStep(
    val title: String,
    val description: String,
    val imageRes: DrawableResource
)
