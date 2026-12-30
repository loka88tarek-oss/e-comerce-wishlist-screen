package com.route.ecommercec20.features.wishlist.data.models

import com.google.gson.annotations.SerializedName

data class WishlistMutationResponseDto(
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("data")
    val data: List<String?>? = null,
)
