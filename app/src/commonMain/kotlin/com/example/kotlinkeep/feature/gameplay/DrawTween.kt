package com.example.kotlinkeep.feature.gameplay

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import com.example.emptyactivity.feature.gameplay.models.cards.Card
import kotlin.math.roundToInt

// The "draw" animation: every card that newly appears in the dungeon row (the first deal, a
// refill after clearing a room, a mulligan) flies face-down from the deck pile to its cell and
// flips over as it lands. The real card in the cell stays hidden until its flight is done.

// how long one card takes from the deck to its cell
private const val FLIGHT_MILLIS = 520

// delay between the cards of one draw, so they leave the deck one after another
private const val STAGGER_MILLIS = 110

// the first deal of a run starts after the screen's fade-in (about 300ms)
private const val FIRST_DEAL_DELAY_MILLIS = 350

// the flight shrinks the card to this size at the deck, and grows it to full size in the cell
private const val START_SCALE = 0.55f

// the deck pile is tilted by this many degrees; the flying card starts at the same tilt
private const val DECK_TILT = -8f

// the flip over starts at this point of the flight (0..1); the face shows from FACE_AT on
private const val FLIP_FROM = 0.62f
private const val FACE_AT = 0.81f

/**
 * Indices of the cards in [current] that were not in the room before ([previous]), i.e. the
 * cards that were just drawn from the deck. A card that only changed (a weakened monster keeps
 * its id) or stayed where it was is not new.
 */
internal fun newlyDrawn(previous: List<Card?>, current: List<Card?>): List<Int> {
    val before = previous.mapNotNull { it?.id }.toSet()
    return current.indices.filter { i -> current[i]?.let { it.id !in before } ?: false }
}

/** One card flying from the deck to room cell [index]. */
internal data class CardFlight(val id: Int, val index: Int, val card: Card, val delayMillis: Int)

/**
 * Keeps track of the cards flying from the deck. [sync] is called with the room on every
 * recomposition; it only does something when the room really changed, so calling it again with
 * the same room is harmless.
 */
internal class DrawFlights {
    private var lastRoom: List<Card?>? = null
    private var nextId = 0
    private val inFlight = mutableListOf<CardFlight>()

    // bumped when a card lands, so the screen redraws without it
    private var landedCount by mutableIntStateOf(0)

    /** Starts a flight for every newly drawn card in [room] and returns the cards in the air. */
    fun sync(room: List<Card?>): List<CardFlight> {
        // reading the counter makes the caller recompose when a card lands
        landedCount
        if (room !== lastRoom) {
            // the first deal waits for the screen to finish fading in
            val start = if (lastRoom == null) FIRST_DEAL_DELAY_MILLIS else 0
            val drawn = newlyDrawn(lastRoom.orEmpty(), room)
            // a cell that got a new card replaces whatever was still flying to it
            inFlight.removeAll { it.index in drawn }
            drawn.forEachIndexed { order, index ->
                inFlight += CardFlight(nextId++, index, room[index]!!, start + order * STAGGER_MILLIS)
            }
            lastRoom = room
        }
        return inFlight.toList()
    }

    /** Called when a flight is over: its card shows in the cell from now on. */
    fun land(flight: CardFlight) {
        if (inFlight.remove(flight)) landedCount++
    }
}

/**
 * Draws one flying card on top of the board.
 *
 * @param deck where the deck pile is on screen (null until it has been laid out)
 * @param cell where the target room cell is on screen (null until it has been laid out)
 * @param rootOrigin where the board starts on screen, to turn screen positions into offsets
 */
@Composable
internal fun CardFlightView(
    flight: CardFlight,
    deck: Rect?,
    cell: Rect?,
    rootOrigin: Offset,
    onLanded: (CardFlight) -> Unit
) {
    val progress = remember { Animatable(0f) }
    val currentOnLanded by rememberUpdatedState(onLanded)
    LaunchedEffect(flight.id) {
        progress.animateTo(
            1f,
            tween(FLIGHT_MILLIS, delayMillis = flight.delayMillis, easing = LinearEasing)
        )
        currentOnLanded(flight)
    }
    if (deck == null || cell == null) return

    val p = progress.value
    // ease the movement, so the card leaves the deck quickly and settles into the cell
    val move = 1f - (1f - p) * (1f - p) * (1f - p)
    val start = deck.center - Offset(cell.width / 2f, cell.height / 2f)
    val topLeft = lerp(start, cell.topLeft, move) - rootOrigin
    val showFace = p >= FACE_AT
    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .zIndex(5f)
            .offset { IntOffset(topLeft.x.roundToInt(), topLeft.y.roundToInt()) }
            .size(with(density) { cell.width.toDp() }, with(density) { cell.height.toDp() })
            .graphicsLayer {
                val scale = mix(START_SCALE, 1f, move)
                scaleX = scale
                scaleY = scale
                rotationZ = mix(DECK_TILT, 0f, move)
                // turn the back away (0..90 degrees), then bring the face round (-90..0 degrees)
                rotationY = if (showFace) {
                    mix(-90f, 0f, ((p - FACE_AT) / (1f - FACE_AT)).coerceIn(0f, 1f))
                } else {
                    mix(0f, 90f, ((p - FLIP_FROM) / (FACE_AT - FLIP_FROM)).coerceIn(0f, 1f))
                }
                cameraDistance = 12f * density.density
            }
    ) {
        if (showFace) {
            DungeonCard(flight.card, Modifier.fillMaxSize())
        } else {
            CardBack(Modifier.fillMaxSize())
        }
    }
}

/** The value [t] of the way from [from] to [to] (t = 0 gives from, t = 1 gives to). */
private fun mix(from: Float, to: Float, t: Float): Float = from + (to - from) * t
