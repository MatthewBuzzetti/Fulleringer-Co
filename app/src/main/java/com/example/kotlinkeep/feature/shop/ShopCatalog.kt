package com.example.kotlinkeep.feature.shop

import com.example.emptyactivity.feature.gameplay.models.relics.Relic
import com.example.emptyactivity.feature.gameplay.models.relics.RelicRegistry
import com.example.kotlinkeep.core.model.ShopItem
import com.example.kotlinkeep.data.FakeShopRelics

/**
 * The relics the shop sells.
 *
 * Everything here comes from [RelicRegistry], so a relic registered with its gameplay effect
 * (trigger and lambda) is automatically buyable, owned, and usable in a run. Artwork is still
 * resolved from the bundled drawables by id, with the generic relic chest as the fallback.
 */
object ShopCatalog {

    /** The shop item for every registered relic, in registry order. */
    val items: List<ShopItem> = RelicRegistry.allRelics.map(::shopItem)

    /** Turns a gameplay [relic] into the [ShopItem] the shop sells it as. */
    fun shopItem(relic: Relic): ShopItem = ShopItem(
        id = relic.id,
        name = relic.name,
        price = relic.price,
        imageRes = FakeShopRelics.artForId(relic.id),
        description = relic.description
    )
}
