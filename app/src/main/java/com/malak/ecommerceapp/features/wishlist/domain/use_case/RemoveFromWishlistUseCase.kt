package com.route.ecommercec20.features.wishlist.domain.use_case

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.wishlist.domain.repository.WishlistRepo
import javax.inject.Inject

class RemoveFromWishlistUseCase @Inject constructor(
    private val wishlistRepo: WishlistRepo
) {
    suspend operator fun invoke(productId: String): Results<List<String>>
    = wishlistRepo.removeFromWishlist(productId)
}