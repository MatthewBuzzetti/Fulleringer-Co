package com.example.kotlinkeep.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Gradient screen heading shared by every screen: purple to gold serif text with a soft glow.
 *
 * @param text Heading text.
 * @param modifier Modifier applied to the heading.
 * @param fontSize Text size, larger for main screens and smaller for overlays.
 * @param maxLines Maximum number of lines before the heading is ellipsised.
 */
@OptIn(ExperimentalTextApi::class)
@Composable
fun GameScreenTitle(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 28.sp,
    maxLines: Int = Int.MAX_VALUE
) {
    Text(
        text = text,
        modifier = modifier,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(
            brush = Brush.horizontalGradient(
                colors = listOf(ArcanePurpleLight, EnchantedGold, PriceOrange)
            ),
            fontSize = fontSize,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Serif,
            letterSpacing = 2.sp,
            shadow = Shadow(
                color = ArcanePurpleLight.copy(alpha = 0.6f),
                offset = Offset(2f, 3f),
                blurRadius = 8f
            )
        )
    )
}

/**
 * Boxed text used across the app for headings, descriptions and status lines.
 *
 * The text sits on a dark rounded surface with a thin border, matching the panels used by the
 * shop and item detail screens.
 *
 * @param text Text to display.
 * @param modifier Modifier applied to the panel.
 * @param fontSize Text size.
 * @param fontWeight Optional font weight override.
 * @param fontFamily Optional font family override.
 * @param color Text colour.
 * @param textAlign Optional text alignment; when set the text fills the panel so it can align.
 * @param background Panel fill colour.
 * @param borderColor Panel border colour.
 * @param cornerRadius Panel corner radius.
 * @param contentPadding Padding between the panel edges and the text.
 */
@Composable
fun GameTextPanel(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 14.sp,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    color: Color = TextWhite,
    textAlign: TextAlign? = null,
    background: Color = DarkSurface,
    borderColor: Color = SketchBorderDark,
    cornerRadius: Dp = 16.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(background, shape)
            .border(1.dp, borderColor, shape)
            .padding(contentPadding)
    ) {
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = fontWeight,
            fontFamily = fontFamily,
            color = color,
            textAlign = textAlign,
            modifier = if (textAlign != null) Modifier.fillMaxWidth() else Modifier
        )
    }
}

/**
 * Rounded dark panel with a gold border, used to group content such as the game over summary.
 *
 * @param modifier Modifier applied to the panel.
 * @param borderColor Panel border colour.
 * @param content Content stacked inside the panel.
 */
@Composable
fun GamePanel(
    modifier: Modifier = Modifier,
    borderColor: Color = SketchBorderDark,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(DarkSurface, shape)
            .border(1.dp, borderColor, shape)
            .padding(16.dp)
    ) {
        content()
    }
}

/**
 * Filled gold button used for the main action on a screen.
 *
 * @param text Button label.
 * @param onClick Callback triggered when the button is pressed.
 * @param modifier Modifier applied to the button.
 * @param enabled Whether the button can be pressed.
 * @param fontSize Label text size.
 */
@Composable
fun GamePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fontSize: TextUnit = 16.sp
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = EnchantedGold,
            contentColor = DarkBackground,
            disabledContainerColor = EnchantedGold.copy(alpha = 0.3f),
            disabledContentColor = DarkBackground.copy(alpha = 0.6f)
        )
    ) {
        Text(text = text, fontSize = fontSize, fontWeight = FontWeight.Bold)
    }
}

/**
 * Outlined gold button used for secondary actions such as stepping back in the tutorial.
 *
 * @param text Button label.
 * @param onClick Callback triggered when the button is pressed.
 * @param modifier Modifier applied to the button.
 * @param enabled Whether the button can be pressed.
 */
@Composable
fun GameOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (enabled) EnchantedGold else TextMuted.copy(alpha = 0.4f)
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = EnchantedGold,
            disabledContentColor = TextMuted.copy(alpha = 0.6f)
        )
    ) {
        Text(text = text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

/**
 * Dark single line text field used for search and form input.
 *
 * @param value Current text.
 * @param onValueChange Callback triggered when the text changes.
 * @param placeholder Hint shown while the field is empty.
 * @param modifier Modifier applied to the field.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(text = placeholder, color = TextMuted) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            focusedTextColor = TextWhite,
            unfocusedTextColor = TextWhite,
            focusedContainerColor = DarkSurface,
            unfocusedContainerColor = DarkSurface,
            cursorColor = EnchantedGold,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        modifier = modifier
    )
}

/**
 * The player's gold balance: a coin, the amount and "Gold" on a dark surface with a gold border.
 *
 * Used by the shared top bar, so the wallet looks the same on every home page.
 *
 * @param gold Amount of gold the player owns.
 * @param modifier Modifier applied to the badge.
 */
@Composable
fun GameGoldBadge(
    gold: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(DarkBackground, RoundedCornerShape(14.dp))
            .border(2.dp, EnchantedGold, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "🪙", fontSize = 14.sp)
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "$gold Gold",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = EnchantedGold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
