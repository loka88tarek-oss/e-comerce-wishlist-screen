package com.route.ecommercec20.features.wishlist.data.datasource.api

import com.route.ecommercec20.features.wishlist.data.models.AddToWishlistRequestDto
import com.route.ecommercec20.features.wishlist.data.models.WishlistMutationResponseDto
import com.route.ecommercec20.features.wishlist.data.models.WishlistResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface WishListApiClient {

    @GET("/api/v1/wishlist")
    suspend fun getWithList(): WishlistResponseDto

    @POST("/api/v1/wishlist")
    suspend fun addToWishList(@Body request: AddToWishlistRequestDto): WishlistMutationResponseDto

    @DELETE("/api/v1/wishlist/{productId}")
    suspend fun removeFromWishlist(@Path("productId") productId: String): WishlistMutationResponseDto

}