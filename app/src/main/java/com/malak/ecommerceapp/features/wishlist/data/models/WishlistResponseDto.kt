package com.route.ecommercec20.features.wishlist.data.models

import com.google.gson.annotations.SerializedName

data class WishlistResponseDto(
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("count")
    val count: Int? = null,
    @SerializedName("data")
    val data: List<WishlistProductDto?>? = null,
) {
    data class WishlistProductDto(
        @SerializedName("_id")
        val mongoId: String? = null,
        @SerializedName("id")
        val id: String? = null,
        @SerializedName("title")
        val title: String? = null,
        @SerializedName("slug")
        val slug: String? = null,
        @SerializedName("description")
        val description: String? = null,
        @SerializedName("price")
        val price: Double? = null,
        @SerializedName("priceAfterDiscount")
        val priceAfterDiscount: Double? = null,
        @SerializedName("imageCover")
        val imageCover: String? = null,
        @SerializedName("images")
        val images: List<String?>? = null,
        @SerializedName("ratingsAverage")
        val ratingsAverage: Double? = null,
        @SerializedName("ratingsQuantity")
        val ratingsQuantity: Int? = null,
        @SerializedName("sold")
        val sold: Long? = null,
        @SerializedName("quantity")
        val quantity: Int? = null,
        @SerializedName("category")
        val category: CategoryDto? = null,
        @SerializedName("brand")
        val brand: BrandDto? = null,
        @SerializedName("subcategory")
        val subcategory: List<SubCategoryDto?>? = null,
        @SerializedName("createdAt")
        val createdAt: String? = null,
        @SerializedName("updatedAt")
        val updatedAt: String? = null,
    )

    data class CategoryDto(
        @SerializedName("_id")
        val id: String? = null,
        @SerializedName("name")
        val name: String? = null,
        @SerializedName("slug")
        val slug: String? = null,
        @SerializedName("image")
        val image: String? = null,
    )

    data class BrandDto(
        @SerializedName("_id")
        val id: String? = null,
        @SerializedName("name")
        val name: String? = null,
        @SerializedName("slug")
        val slug: String? = null,
        @SerializedName("image")
        val image: String? = null,
    )

    data class SubCategoryDto(
        @SerializedName("_id")
        val id: String? = null,
        @SerializedName("name")
        val name: String? = null,
        @SerializedName("slug")
        val slug: String? = null,
        @SerializedName("category")
        val category: String? = null,
    )
}
