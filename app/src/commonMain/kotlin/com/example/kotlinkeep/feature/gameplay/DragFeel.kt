package com.example.kotlinkeep.feature.gameplay

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.example.kotlinkeep.core.model.SlotId

// How a picked-up card feels: it leans in the direction it's being moved, and every place it
// could be dropped pulses gently so the player sees their options before reaching them.

// the most a dragged card leans, in degrees
private const val MAX_TILT = 12f

// degrees of lean per pixel the finger moved since the last drag event
private const val TILT_PER_PIXEL = 0.5f

// one half of a pulse (fade in, or fade out)
private const val PULSE_MILLIS = 550

// the pulse goes between these two strengths of the highlight colour
private const val PULSE_LOW = 0.25f
private const val PULSE_HIGH = 0.8f

/** How far a card leans when the finger moved [dx] pixels sideways. */
internal fun dragTilt(dx: Float): Float = (dx * TILT_PER_PIXEL).coerceIn(-MAX_TILT, MAX_TILT)

/**
 * Every place the card picked up from [source] could be dropped right now: the hero area slots
 * for a room or backpack card, the room cells for a held weapon.
 */
internal fun validTargets(
    source: DragSource,
    canDrop: (DragSource, DropTarget) -> Boolean,
    roomSize: Int = 4
): List<DropTarget> {
    val candidates = if (source is DragSource.Hand) {
        List(roomSize) { DropTarget.RoomCell(it) }
    } else {
        SlotId.entries.map { DropTarget.Slot(it) }
    }
    return candidates.filter { canDrop(source, it) }
}

/**
 * A value that pulses between [PULSE_LOW] and [PULSE_HIGH] while [active], and is 0 otherwise.
 * Nothing runs while it's not active.
 */
@Composable
internal fun rememberPulse(active: Boolean): Float {
    val pulse = remember { Animatable(0f) }
    LaunchedEffect(active) {
        if (!active) {
            pulse.snapTo(0f)
            return@LaunchedEffect
        }
        pulse.snapTo(PULSE_LOW)
        while (true) {
            pulse.animateTo(PULSE_HIGH, tween(PULSE_MILLIS, easing = FastOutSlowInEasing))
            pulse.animateTo(PULSE_LOW, tween(PULSE_MILLIS, easing = FastOutSlowInEasing))
        }
    }
    return pulse.value
}

/**
 * Goes from 0 to 1 with a little bounce when a card is picked up: how far it has lifted off the
 * board. Starts again from 0 every time it enters the composition (every pickup).
 */
@Composable
internal fun rememberLift(): Float {
    val lift = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        lift.animateTo(1f, spring(dampingRatio = LIFT_BOUNCE, stiffness = Spring.StiffnessMedium))
    }
    return lift.value
}

// below 1 the lift overshoots a little before settling
private const val LIFT_BOUNCE = 0.55f
