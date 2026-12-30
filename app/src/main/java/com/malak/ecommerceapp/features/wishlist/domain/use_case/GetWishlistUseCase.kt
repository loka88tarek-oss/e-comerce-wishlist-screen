package com.route.ecommercec20.features.wishlist.domain.use_case

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.wishlist.domain.entities.WishlistItem
import com.route.ecommercec20.features.wishlist.domain.repository.WishlistRepo
import javax.inject.Inject

class GetWishlistUseCase @Inject constructor(
    private val wishlistRepo: WishlistRepo
) {
    suspend operator fun invoke(): Results<List<WishlistItem>>
    = wishlistRepo.getWishlist()
}