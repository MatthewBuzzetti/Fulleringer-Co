package com.example.kotlinkeep.feature.about

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotlinkeep.R
import com.example.kotlinkeep.core.ui.DarkBackground
import com.example.kotlinkeep.core.ui.DarkSurface
import com.example.kotlinkeep.core.ui.GameTextPanel
import com.example.kotlinkeep.core.ui.SketchBorderDark
import com.example.kotlinkeep.core.ui.TextMuted
@Composable
fun AboutUsScreen(
    modifier: Modifier = Modifier
) {
    val teamMembers = remember {
        listOf(
            TeamMember(
                name = "Matthew \"Busy Bee\" Buzzetti",
                description = "Sarah leads our creative team and brings years of experience in design and branding.",
                imageRes = R.drawable.matthew
            ),
            TeamMember(
                name = "Darcy \"Claude Commando\" Dilio",
                description = "Michael is our product specialist, focused on building simple and enjoyable experiences.",
                imageRes = R.drawable.darcy
            ),
            TeamMember(
                name = "\"Sean LePage\"",
                description = "Emily works closely with our customers to make sure every experience feels personal.",
                imageRes = R.drawable.sean
            ),
            TeamMember(
                name = "Islam \"Diversity Hire\" Muhammed",
                description = "Emily works closely with our customers to make sure every experience feels personal.",
                imageRes = R.drawable.islam
            ),
            TeamMember(
                name = "Sarah Johnson",
                description = "Sarah leads our creative team and brings years of experience in design and branding.",
                imageRes = R.drawable.matthew
            ),
            TeamMember(
                name = "Michael Chen",
                description = "Michael is our product specialist, focused on building simple and enjoyable experiences.",
                imageRes = R.drawable.darcy
            ),
            TeamMember(
                name = "Emily Williams",
                description = "Emily works closely with our customers to make sure every experience feels personal.",
                imageRes = R.drawable.sean
            ),
            TeamMember(
                name = "Emily Williams",
                description = "Emily works closely with our customers to make sure every experience feels personal.",
                imageRes = R.drawable.islam
            )
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground.copy(alpha = 0.85f)),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            AboutHero()
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                GameTextPanel(
                    text = "Meet Our Team",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                GameTextPanel(
                    text = "The people behind what we do.",
                    fontSize = 14.sp,
                    color = TextMuted,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        items(teamMembers) { member ->
            TeamMemberRow(
                member = member,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
    }
}

@Composable
private fun CounterSection() {
    var clickCount by rememberSaveable { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Button pressed: $clickCount times",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                clickCount++
            }
        ) {
            Text("Press Me")
        }
    }
}

@Composable
private fun AboutHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.matthew),
            contentDescription = "About us",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.75f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(24.dp)
        ) {
            GameTextPanel(
                text = "About Us",
                fontSize = 26.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            GameTextPanel(
                text = "We build meaningful experiences with people at the heart of everything we do.",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun TeamMemberRow(
    member: TeamMember,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(DarkSurface, RoundedCornerShape(20.dp))
            .border(2.dp, SketchBorderDark, RoundedCornerShape(20.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(member.imageRes),
            contentDescription = member.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(16.dp))
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GameTextPanel(
                text = member.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth()
            )

            GameTextPanel(
                text = member.description,
                fontSize = 12.sp,
                color = TextMuted,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

data class TeamMember(
    val name: String,
    val description: String,
    @DrawableRes val imageRes: Int
)
