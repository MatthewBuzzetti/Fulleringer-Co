package com.example.kotlinkeep.feature.shop

import com.example.emptyactivity.feature.gameplay.models.relics.Relic
import com.example.emptyactivity.feature.gameplay.models.relics.RelicRegistry
import com.example.kotlinkeep.core.model.ShopItem

/**
 * The relics the shop sells.
 *
 * Everything here comes from [RelicRegistry]: a relic's name, description, artwork and price are
 * defined once, next to its gameplay effect. Registering a relic is enough to make it buyable,
 * ownable and usable in a run.
 */
object ShopCatalog {

    /** The shop item for every registered relic, in registry order. */
    val items: List<ShopItem> = RelicRegistry.allRelics.map(::shopItem)

    /** Turns a gameplay [relic] into the [ShopItem] the shop sells it as. */
    fun shopItem(relic: Relic): ShopItem = ShopItem(
        id = relic.id,
        name = relic.name,
        price = relic.price,
        imageRes = relic.imageRes,
        description = relic.description
    )
}
