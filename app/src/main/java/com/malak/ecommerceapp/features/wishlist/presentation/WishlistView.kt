package com.route.ecommercec20.features.wishlist.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.core.base.Status
import com.route.ecommercec20.core.network.AppError
import com.route.ecommercec20.core.theme.AppTheme
import com.route.ecommercec20.core.theme.AppTypo
import com.route.ecommercec20.features.wishlist.domain.entities.WishlistItem
import com.route.ecommercec20.features.wishlist.presentation.composables.WishlistEmptyState
import com.route.ecommercec20.features.wishlist.presentation.composables.WishlistErrorState
import com.route.ecommercec20.features.wishlist.presentation.composables.WishlistItemCard
import com.route.ecommercec20.features.wishlist.presentation.composables.WishlistSearchEmptyState
import com.route.ecommercec20.features.wishlist.presentation.composables.WishlistShimmerList

@Composable
fun WishlistView(
    searchQuery: String,
    state: WishlistState,
    onAction: (WishlistActions) -> Unit,
    onProductClick: (String) -> Unit,
    onAddToCart: (productId: String, unitPrice: Double) -> Unit,
    onStartShopping: () -> Unit,
    modifier: Modifier = Modifier,
) {
    WishlistContent(
        searchQuery = searchQuery,
        state = state,
        onRetry = { onAction(WishlistActions.GetWishlistAction) },
        onProductClick = onProductClick,
        onRemoveFromWishlist = { productId ->
            onAction(WishlistActions.RemoveFromWishListAction(productId))
        },
        onAddToCart = onAddToCart,
        onStartShopping = onStartShopping,
        modifier = modifier,
    )
}

@Composable
internal fun WishlistContent(
    searchQuery: String,
    state: WishlistState,
    onRetry: () -> Unit,
    onProductClick: (String) -> Unit,
    onRemoveFromWishlist: (String) -> Unit,
    onAddToCart: (productId: String, unitPrice: Double) -> Unit,
    onStartShopping: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val filteredItems = remember(state.items, searchQuery) {
        state.filteredItems(searchQuery)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_wishlist_tab"),
    ) {
        when (state.wishlistStatus.status) {
            Status.INITIAL,
            Status.LOADING,
            -> WishlistShimmerList()

            Status.ERROR -> WishlistErrorState(
                message = state.wishlistStatus.error?.message,
                onRetry = onRetry,
            )

            Status.SUCCESS -> {
                when {
                    state.items.isEmpty() -> WishlistEmptyState(
                        onStartShopping = onStartShopping,
                    )

                    filteredItems.isEmpty() -> WishlistSearchEmptyState()

                    else -> LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("wishlist_list"),
                    ) {
                        items(
                            items = filteredItems,
                            key = { it.id },
                        ) { item ->
                            WishlistItemCard(
                                item = item,
                                onCardClick = { onProductClick(item.id) },
                                onRemoveClick = { onRemoveFromWishlist(item.id) },
                                onAddToCartClick = { onAddToCart(item.id, item.effectivePrice) },
                            )
                        }
                    }
                }
            }
        }
    }
}

private val previewWishlistItems = listOf(
    WishlistItem(
        id = "1",
        title = "Nike Air Jordan",
        imageCover = "",
        price = 1500.0,
        priceAfterDiscount = 1200.0,
        rating = 4.8,
        ratingsQuantity = 124,
        quantityInStock = 15,
    ),
    WishlistItem(
        id = "2",
        title = "Classic Leather Backpack",
        imageCover = "",
        price = 950.0,
        rating = 4.5,
        ratingsQuantity = 42,
        quantityInStock = 8,
    ),
    WishlistItem(
        id = "3",
        title = "Wireless Headphones Pro",
        imageCover = "",
        price = 2200.0,
        rating = 0.0,
        quantityInStock = 0,
    ),
)

@Preview(showBackground = true)
@Composable
private fun WishlistPopulatedPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        WishlistContent(
            searchQuery = "",
            state = WishlistState(
                wishlistStatus = Resources.Success(previewWishlistItems),
                items = previewWishlistItems,
                wishlistIds = previewWishlistItems.map { it.id }.toSet(),
            ),
            onRetry = {},
            onProductClick = {},
            onRemoveFromWishlist = {},
            onAddToCart = { _, _ -> },
            onStartShopping = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WishlistLoadingPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        WishlistContent(
            searchQuery = "",
            state = WishlistState(wishlistStatus = Resources.Loading()),
            onRetry = {},
            onProductClick = {},
            onRemoveFromWishlist = {},
            onAddToCart = { _, _ -> },
            onStartShopping = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WishlistEmptyPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        WishlistContent(
            searchQuery = "",
            state = WishlistState(
                wishlistStatus = Resources.Success(emptyList()),
                items = emptyList(),
            ),
            onRetry = {},
            onProductClick = {},
            onRemoveFromWishlist = {},
            onAddToCart = { _, _ -> },
            onStartShopping = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WishlistErrorPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        WishlistContent(
            searchQuery = "",
            state = WishlistState(
                wishlistStatus = Resources.Error(AppError.InternetConnectionError),
            ),
            onRetry = {},
            onProductClick = {},
            onRemoveFromWishlist = {},
            onAddToCart = { _, _ -> },
            onStartShopping = {},
        )
    }
}
