package com.example.kotlinkeep.feature.tutorial

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.kotlinkeep.core.ui.DarkBackground
import com.example.kotlinkeep.core.ui.DarkSurface
import com.example.kotlinkeep.core.ui.GamePrimaryButton
import com.example.kotlinkeep.core.ui.GameTextPanel
import com.example.kotlinkeep.core.ui.GlowOrange
import com.example.kotlinkeep.core.ui.Gold
import com.example.kotlinkeep.core.ui.TealFrame
import com.example.kotlinkeep.core.ui.TextMuted

/**
 * Overlay component displayed over the gameplay view during guided tutorial mode.
 *
 * @param step current tutorial step
 * @param onNextStep called when the player clicks 'Got It' / 'Next'
 * @param onSkipTutorial called when the player clicks 'Skip Tutorial'
 */
@Composable
fun TutorialOverlay(
    step: InteractiveTutorialStep,
    onNextStep: () -> Unit,
    onSkipTutorial: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stepInfo = getTutorialStepInfo(step)
    val totalSteps = InteractiveTutorialStep.entries.size
    val stepIndex = step.ordinal + 1

    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(15f)
    ) {
        // Top tutorial banner/dialog card
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 80.dp, start = 16.dp, end = 16.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, TealFrame, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = DarkSurface.copy(alpha = 0.95f),
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GameTextPanel(
                            text = "Tutorial $stepIndex/$totalSteps",
                            color = GlowOrange,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(
                            onClick = onSkipTutorial,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text(
                                "Skip Tutorial",
                                fontSize = 10.sp,
                                color = TextMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    GameTextPanel(
                        text = stepInfo.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    GameTextPanel(
                        text = stepInfo.description,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        background = DarkBackground,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    GameTextPanel(
                        text = stepInfo.actionPrompt,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Gold,
                        borderColor = GlowOrange.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // For info-only steps, present an explicit 'Got It' / 'Next' / 'Start Adventure!' button to advance
                    if (step == InteractiveTutorialStep.WELCOME ||
                        step == InteractiveTutorialStep.WEAPON_EXPLANATION ||
                        step == InteractiveTutorialStep.SHIELD_EXPLANATION ||
                        step == InteractiveTutorialStep.BACKPACK_EXPLANATION ||
                        step == InteractiveTutorialStep.POTION_BOTTLE_EXPLANATION ||
                        step == InteractiveTutorialStep.COMPLETED
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        GamePrimaryButton(
                            text = when (step) {
                                InteractiveTutorialStep.WELCOME -> "Got It"
                                InteractiveTutorialStep.COMPLETED -> "Start Adventure!"
                                else -> "Next"
                            },
                            onClick = onNextStep,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
