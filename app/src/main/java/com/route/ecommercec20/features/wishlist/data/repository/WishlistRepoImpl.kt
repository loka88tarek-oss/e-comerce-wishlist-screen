package com.route.ecommercec20.features.wishlist.data.repository

import com.route.ecommercec20.core.network.AppError
import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.core.network.safeCall
import com.route.ecommercec20.core.utils.isValidProductId
import com.route.ecommercec20.features.wishlist.data.datasource.api.WishListApiClient
import com.route.ecommercec20.features.wishlist.data.mapper.toWishlistItems
import com.route.ecommercec20.features.wishlist.data.mapper.toWishlistProductIds
import com.route.ecommercec20.features.wishlist.data.models.AddToWishlistRequestDto
import com.route.ecommercec20.features.wishlist.domain.entities.WishlistItem
import com.route.ecommercec20.features.wishlist.domain.repository.WishlistRepo
import javax.inject.Inject

class WishlistRepoImpl @Inject constructor(
    private val wishlistApiClient: WishListApiClient,
) : WishlistRepo {

    override suspend fun getWishlist(): Results<List<WishlistItem>> {
        return safeCall {
            Results.Success(wishlistApiClient.getWithList().toWishlistItems())
        }
    }

    override suspend fun addToWishlist(productId: String): Results<List<String>> {
        if (!productId.isValidProductId()) {
            return Results.Fail(
                AppError.BadRequestError(
                    message = "Invalid product ID",
                    error = IllegalArgumentException("Invalid product ID"),
                ),
            )
        }
        return safeCall {
            val response = wishlistApiClient.addToWishList(AddToWishlistRequestDto(productId))
            Results.Success(response.toWishlistProductIds().toList())
        }
    }

    override suspend fun removeFromWishlist(productId: String): Results<List<String>> {
        if (!productId.isValidProductId()) {
            return Results.Fail(
                AppError.BadRequestError(
                    message = "Invalid product ID",
                    error = IllegalArgumentException("Invalid product ID"),
                ),
            )
        }
        return safeCall {
            val response = wishlistApiClient.removeFromWishlist(productId)
            Results.Success(response.toWishlistProductIds().toList())
        }
    }
}