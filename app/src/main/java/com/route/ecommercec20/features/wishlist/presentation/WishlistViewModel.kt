package com.route.ecommercec20.features.wishlist.presentation

import androidx.lifecycle.viewModelScope
import com.route.ecommercec20.R
import com.route.ecommercec20.core.base.BaseViewModel
import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.core.network.AppError
import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.wishlist.domain.use_case.AddToWishlistUseCase
import com.route.ecommercec20.features.wishlist.domain.use_case.GetWishlistUseCase
import com.route.ecommercec20.features.wishlist.domain.use_case.RemoveFromWishlistUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WishlistViewModel @Inject constructor(
    private val getWishlistUseCase: GetWishlistUseCase,
    private val addToWishlistUseCase: AddToWishlistUseCase,
    private val removeFromWishlistUseCase: RemoveFromWishlistUseCase,
) : BaseViewModel<WishlistState, WishlistActions, WishlistUIEvents>() {

    private var isLoadingWishlist = false
    private val mutationVersions = mutableMapOf<String, Long>()

    init {
        doAction(WishlistActions.GetWishlistAction)
    }

    override fun createState(): WishlistState = WishlistState()

    override fun doAction(action: WishlistActions) {
        when (action) {
            WishlistActions.GetWishlistAction -> getWishlist(silent = false)
            is WishlistActions.AddToWishListAction -> addToWishlist(action.productId)
            is WishlistActions.RemoveFromWishListAction -> removeFromWishlist(action.productId)
            is WishlistActions.ToggleWishListAction -> toggleWishlist(action.productId)
        }
    }

    fun clearSession() {
        isLoadingWishlist = false
        mutationVersions.clear()
        state.value = WishlistState()
    }

    private fun getWishlist(silent: Boolean) {
        if (isLoadingWishlist) return
        isLoadingWishlist = true
        if (!silent) {
            state.update { it.copy(wishlistStatus = Resources.Loading()) }
        }

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { getWishlistUseCase() }
            isLoadingWishlist = false

            when (result) {
                is Results.Success -> {
                    val serverItems = result.data.orEmpty()
                    state.update { current ->
                        val mergedIds = mergeIdsWithPending(
                            serverIds = serverItems.mapTo(linkedSetOf()) { it.id },
                            current = current,
                        )
                        val mergedItems = serverItems.filter { it.id in mergedIds }
                        current.copy(
                            wishlistStatus = Resources.Success(mergedItems),
                            items = mergedItems,
                            wishlistIds = mergedIds,
                        )
                    }
                }

                is Results.Fail -> {
                    if (!silent) {
                        state.update { current ->
                            current.copy(wishlistStatus = Resources.Error(result.error))
                        }
                        emitError(result.error)
                    }
                }
            }
        }
    }

    private fun toggleWishlist(productId: String) {
        if (productId in state.value.wishlistIds) {
            removeFromWishlist(productId)
        } else {
            addToWishlist(productId)
        }
    }

    private fun addToWishlist(productId: String) {
        if (productId in state.value.wishlistIds) return

        val version = nextVersion(productId)
        state.update { current ->
            current.copy(
                wishlistIds = current.wishlistIds + productId,
                pendingProductIds = current.pendingProductIds + productId,
            )
        }

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { addToWishlistUseCase(productId) }
            if (mutationVersions[productId] != version) return@launch

            when (result) {
                is Results.Success -> {
                    val serverIds = result.data.orEmpty().toSet()
                    state.update { current ->
                        val remainingPending = current.pendingProductIds - productId
                        val nextIds = mergeIdsWithPending(
                            serverIds = serverIds + productId,
                            current = current.copy(pendingProductIds = remainingPending),
                        )
                        current.copy(
                            wishlistIds = nextIds,
                            pendingProductIds = remainingPending,
                        )
                    }
                    emitNavigation(WishlistUIEvents.ShowMessageEvent(R.string.wishlist_added_message))
                    getWishlist(silent = true)
                }

                is Results.Fail -> {
                    state.update { current ->
                        current.copy(
                            wishlistIds = current.wishlistIds - productId,
                            pendingProductIds = current.pendingProductIds - productId,
                        )
                    }
                    emitError(result.error)
                }
            }
        }
    }

    private fun removeFromWishlist(productId: String) {
        val currentSnapshot = state.value
        if (productId !in currentSnapshot.wishlistIds &&
            currentSnapshot.items.none { it.id == productId }
        ) {
            return
        }

        val removedIndex = currentSnapshot.items.indexOfFirst { it.id == productId }
        val removedItem = currentSnapshot.items.getOrNull(removedIndex)
        val version = nextVersion(productId)

        state.update { current ->
            val updatedItems = current.items.filterNot { it.id == productId }
            current.copy(
                items = updatedItems,
                wishlistIds = current.wishlistIds - productId,
                pendingProductIds = current.pendingProductIds + productId,
                wishlistStatus = if (current.wishlistStatus is Resources.Success) {
                    Resources.Success(updatedItems)
                } else {
                    current.wishlistStatus
                },
            )
        }

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { removeFromWishlistUseCase(productId) }
            if (mutationVersions[productId] != version) return@launch

            when (result) {
                is Results.Success -> {
                    val serverIds = result.data.orEmpty().toSet()
                    state.update { current ->
                        val remainingPending = current.pendingProductIds - productId
                        val nextIds = mergeIdsWithPending(
                            serverIds = serverIds - productId,
                            current = current.copy(pendingProductIds = remainingPending),
                        )
                        val updatedItems = current.items.filter { it.id in nextIds }
                        current.copy(
                            items = updatedItems,
                            wishlistIds = nextIds,
                            pendingProductIds = remainingPending,
                            wishlistStatus = if (current.wishlistStatus is Resources.Success) {
                                Resources.Success(updatedItems)
                            } else {
                                current.wishlistStatus
                            },
                        )
                    }
                    emitNavigation(WishlistUIEvents.ShowMessageEvent(R.string.wishlist_removed_message))
                }

                is Results.Fail -> {
                    state.update { current ->
                        val restoredItems = if (
                            removedItem != null &&
                            current.items.none { it.id == removedItem.id }
                        ) {
                            current.items.toMutableList().apply {
                                val insertAt = removedIndex.coerceIn(0, size)
                                add(insertAt, removedItem)
                            }
                        } else {
                            current.items
                        }
                        current.copy(
                            items = restoredItems,
                            wishlistIds = current.wishlistIds + productId,
                            pendingProductIds = current.pendingProductIds - productId,
                            wishlistStatus = if (current.wishlistStatus is Resources.Success) {
                                Resources.Success(restoredItems)
                            } else {
                                current.wishlistStatus
                            },
                        )
                    }
                    emitError(result.error)
                }
            }
        }
    }

    private fun mergeIdsWithPending(
        serverIds: Set<String>,
        current: WishlistState,
    ): Set<String> {
        if (current.pendingProductIds.isEmpty()) return serverIds
        val merged = serverIds.toMutableSet()
        current.pendingProductIds.forEach { pendingId ->
            if (pendingId in current.wishlistIds) {
                merged.add(pendingId)
            } else {
                merged.remove(pendingId)
            }
        }
        return merged.toSet()
    }

    private fun nextVersion(productId: String): Long {
        val next = (mutationVersions[productId] ?: 0L) + 1L
        mutationVersions[productId] = next
        return next
    }

    private fun emitError(error: AppError?) {
        if (error == null) return
        when (error) {
            is AppError.UnauthorizedError -> emitNavigation(WishlistUIEvents.SessionExpiredEvent)
            else -> emitNavigation(WishlistUIEvents.ShowErrorMessage(error))
        }
    }
}
