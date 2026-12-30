package com.route.ecommercec20.features.wishlist.domain.entities

data class WishlistMutationResult(
    val message: String,
    val productIds: Set<String>,
)
