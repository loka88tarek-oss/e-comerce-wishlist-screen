package com.route.ecommercec20.features.wishlist.presentation

import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.features.wishlist.domain.entities.WishlistItem

data class WishlistState(
    val wishlistStatus: Resources<List<WishlistItem>> = Resources.Initial(),
    val items: List<WishlistItem> = emptyList(),
    val wishlistIds: Set<String> = emptySet(),
    val pendingProductIds: Set<String> = emptySet(),
) {
    val itemCount: Int
        get() = items.size

    fun filteredItems(searchQuery: String): List<WishlistItem> {
        val query = searchQuery.trim()
        if (query.isEmpty()) return items
        return items.filter { item ->
            item.title.contains(query, ignoreCase = true) ||
                item.categoryName.contains(query, ignoreCase = true) ||
                item.brandName.contains(query, ignoreCase = true)
        }
    }
}
