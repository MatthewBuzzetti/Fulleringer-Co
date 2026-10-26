package com.example.emptyactivity.data

import com.example.emptyactivity.core.model.CardKind
import com.example.emptyactivity.core.model.DungeonCardUi

// this is the starting board, that has one card of each kind.
internal val DungeonCardRow = listOf(DungeonCardUi("ORC", 6, CardKind.MONSTER, "👹"),  DungeonCardUi("SHIELD", 7, CardKind.SHIELD, "🛡️"), DungeonCardUi("POTION", 5, CardKind.POTION, "🧪"), DungeonCardUi("GOLD", 9, CardKind.GOLD, "🪙"))
