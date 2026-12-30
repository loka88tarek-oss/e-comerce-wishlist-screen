package com.route.ecommercec20.features.wishlist.domain.repository

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.wishlist.domain.entities.WishlistItem

interface WishlistRepo {
    suspend fun getWishlist(): Results<List<WishlistItem>>

    suspend fun addToWishlist(productId: String): Results<List<String>>

    suspend fun removeFromWishlist(productId: String): Results<List<String>>
}