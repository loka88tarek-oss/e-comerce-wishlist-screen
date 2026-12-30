package com.route.ecommercec20.features.wishlist.domain.entities

data class WishlistItem(
    val id: String,
    val title: String,
    val imageCover: String,
    val price: Double,
    val priceAfterDiscount: Double = 0.0,
    val rating: Double = 0.0,
    val ratingsQuantity: Int = 0,
    val sold: Long = 0L,
    val quantityInStock: Int = 0,
    val description: String = "",
    val images: List<String> = emptyList(),
    val categoryName: String = "",
    val brandName: String = "",
) {
    val hasDiscount: Boolean
        get() = (priceAfterDiscount > 0.0) && (priceAfterDiscount < price)

    val effectivePrice: Double
        get() = if (hasDiscount) priceAfterDiscount else price

    val isInStock: Boolean
        get() = quantityInStock > 0
}
