package com.route.ecommercec20.features.wishlist.presentation.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.route.ecommercec20.R
import com.route.ecommercec20.core.composobles.FavoriteCircleButton
import com.route.ecommercec20.core.composobles.HorizontalSpacing
import com.route.ecommercec20.core.composobles.VerticalSpacing
import com.route.ecommercec20.core.theme.AppTheme
import com.route.ecommercec20.core.theme.AppTypo
import com.route.ecommercec20.core.utils.PriceFormatter
import com.route.ecommercec20.features.wishlist.domain.entities.WishlistItem

@Composable
fun WishlistItemCard(
    item: WishlistItem,
    onCardClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onAddToCartClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val formattedEffectivePrice = remember(item.effectivePrice) {
        PriceFormatter.formatAmount(item.effectivePrice)
    }
    val formattedOriginalPrice = remember(item.price) {
        PriceFormatter.formatAmount(item.price)
    }
    val formattedRating = remember(item.rating) {
        PriceFormatter.formatRating(item.rating)
    }
    val formattedRatingsCount = remember(item.ratingsQuantity) {
        PriceFormatter.formatCount(item.ratingsQuantity.toLong())
    }
    val ratingContentDescription = if (item.rating > 0.0) {
        stringResource(id = R.string.cd_wishlist_rating, formattedRating)
    } else {
        stringResource(id = R.string.wishlist_no_rating)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("wishlist_item_${item.id}")
            .clip(MaterialTheme.shapes.large)
            .clickable(role = Role.Button, onClick = onCardClick),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(item.imageCover)
                    .crossfade(true)
                    .build(),
                contentDescription = stringResource(
                    id = R.string.cd_wishlist_product_image,
                    item.title,
                ),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(120.dp)
                    .fillMaxHeight()
                    .heightIn(min = 120.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = MaterialTheme.shapes.large,
                    ),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    4.HorizontalSpacing()
                    FavoriteCircleButton(
                        isFavorite = true,
                        onClick = onRemoveClick,
                        testTag = "wishlist_favorite_${item.id}",
                    )
                }

                2.VerticalSpacing()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics(mergeDescendants = true) {
                            contentDescription = ratingContentDescription
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (item.rating > 0.0) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(16.dp),
                        )
                        4.HorizontalSpacing()
                        Text(
                            text = if (item.ratingsQuantity > 0) {
                                stringResource(
                                    id = R.string.product_details_rating_summary,
                                    formattedRating,
                                    formattedRatingsCount,
                                )
                            } else {
                                formattedRating
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else {
                        Text(
                            text = stringResource(id = R.string.wishlist_no_rating),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                8.VerticalSpacing()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = stringResource(
                                id = R.string.product_price_egp,
                                formattedEffectivePrice,
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (item.hasDiscount) {
                            Text(
                                text = stringResource(
                                    id = R.string.product_price_egp,
                                    formattedOriginalPrice,
                                ),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    textDecoration = TextDecoration.LineThrough,
                                ),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    8.HorizontalSpacing()

                    Button(
                        onClick = onAddToCartClick,
                        enabled = item.isInStock,
                        shape = MaterialTheme.shapes.large,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 36.dp)
                            .testTag("wishlist_add_to_cart_${item.id}"),
                    ) {
                        Text(
                            text = stringResource(
                                id = if (item.isInStock) {
                                    R.string.wishlist_add_to_cart
                                } else {
                                    R.string.wishlist_out_of_stock
                                },
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WishlistItemCardPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        WishlistItemCard(
            item = WishlistItem(
                id = "1",
                title = "Nike Air Jordan Classic",
                imageCover = "",
                price = 1500.0,
                priceAfterDiscount = 1200.0,
                rating = 4.8,
                ratingsQuantity = 245,
                quantityInStock = 10,
            ),
            onCardClick = {},
            onRemoveClick = {},
            onAddToCartClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WishlistItemCardOutOfStockPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        WishlistItemCard(
            item = WishlistItem(
                id = "2",
                title = "Cotton Hoodie",
                imageCover = "",
                price = 850.0,
                rating = 0.0,
                quantityInStock = 0,
            ),
            onCardClick = {},
            onRemoveClick = {},
            onAddToCartClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
