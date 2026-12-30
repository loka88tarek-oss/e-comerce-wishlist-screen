package com.route.ecommercec20.features.wishlist.presentation

import androidx.annotation.StringRes
import com.route.ecommercec20.core.network.AppError

sealed interface WishlistActions {
    data object GetWishlistAction : WishlistActions

    data class AddToWishListAction(val productId: String) : WishlistActions

    data class RemoveFromWishListAction(val productId: String) : WishlistActions

    data class ToggleWishListAction(val productId: String) : WishlistActions
}

sealed interface WishlistUIEvents {
    data class ShowErrorMessage(val error: AppError) : WishlistUIEvents

    data class ShowMessageEvent(@param:StringRes val messageResId: Int) : WishlistUIEvents

    data object SessionExpiredEvent : WishlistUIEvents
}