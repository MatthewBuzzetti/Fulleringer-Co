package com.example.emptyactivity.feature.gameplay

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.example.emptyactivity.core.model.DungeonCardUi

// drag and drop (partially Ai-generated)
// how it pretty much works: each card reports its screen rectangle; while dragging, a COPY of the
// card is drawn in an overlay at the top of the root Box; on release I check which
// slot rectangle contains the copy's centre and validate the drop with canDrop().
// In order to have this done I also needed to have the global Pixel Positioning of the
// element on screen (which explains the multiple calls for onGloballyPositioned()


data class DragState(val card: DungeonCardUi, val fromIndex: Int, val topLeft: Offset, val size: IntSize)
