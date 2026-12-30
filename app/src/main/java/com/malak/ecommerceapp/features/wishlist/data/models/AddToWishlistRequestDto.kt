package com.route.ecommercec20.features.wishlist.data.models

import com.google.gson.annotations.SerializedName

data class AddToWishlistRequestDto(
    @SerializedName("productId")
    val productId: String,
)
