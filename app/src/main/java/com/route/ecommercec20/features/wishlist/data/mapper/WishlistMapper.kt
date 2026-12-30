package com.route.ecommercec20.features.wishlist.data.mapper

import com.route.ecommercec20.features.wishlist.data.models.WishlistMutationResponseDto
import com.route.ecommercec20.features.wishlist.data.models.WishlistResponseDto
import com.route.ecommercec20.features.wishlist.domain.entities.WishlistItem
import com.route.ecommercec20.features.wishlist.domain.entities.WishlistMutationResult
import java.net.URI

private val WHITESPACE_REGEX = Regex("\\s+")

fun WishlistResponseDto.toWishlistItems(): List<WishlistItem> =
    data.orEmpty().mapNotNull { it?.toWishlistItem() }

fun WishlistResponseDto.WishlistProductDto.toWishlistItem(): WishlistItem? {
    val resolvedId = id?.trim()?.takeIf { it.isNotEmpty() }
        ?: mongoId?.trim()?.takeIf { it.isNotEmpty() }
        ?: return null
    val cover = sanitizeImageUrl(imageCover).orEmpty()
    val gallery = buildOrderedImages(cover, images)

    return WishlistItem(
        id = resolvedId,
        title = title.orEmpty().trim(),
        imageCover = cover,
        price = price.safeNonNegative(),
        priceAfterDiscount = priceAfterDiscount.safeNonNegative(),
        rating = ratingsAverage.safeRating(),
        ratingsQuantity = (ratingsQuantity ?: 0).coerceAtLeast(0),
        sold = (sold ?: 0L).coerceAtLeast(0L),
        quantityInStock = (quantity ?: 0).coerceAtLeast(0),
        description = normalizeWhitespace(description),
        images = gallery,
        categoryName = category?.name.orEmpty().trim(),
        brandName = brand?.name.orEmpty().trim(),
    )
}

fun WishlistMutationResponseDto.toWishlistProductIds(): Set<String> =
    data.orEmpty()
        .mapNotNullTo(linkedSetOf()) { it?.trim()?.takeIf(String::isNotEmpty) }

fun WishlistMutationResponseDto.toWishlistMutationResult(): WishlistMutationResult =
    WishlistMutationResult(
        message = message.orEmpty().trim(),
        productIds = toWishlistProductIds(),
    )

private fun buildOrderedImages(
    imageCover: String,
    images: List<String?>?,
): List<String> = buildList {
    sanitizeImageUrl(imageCover)?.let(::add)
    images.orEmpty().forEach { url ->
        sanitizeImageUrl(url)?.let(::add)
    }
}.distinct()

private fun sanitizeImageUrl(raw: String?): String? {
    val candidate = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val uri = runCatching { URI(candidate) }.getOrNull() ?: return null
    val hasValidScheme = uri.scheme.equals("https", ignoreCase = true)
    val hasValidHost = !uri.host.isNullOrBlank()
    return candidate.takeIf { hasValidScheme && hasValidHost }
}

private fun Double?.safeNonNegative(): Double =
    this?.takeIf { it.isFinite() }?.coerceAtLeast(0.0) ?: 0.0

private fun Double?.safeRating(): Double =
    this?.takeIf { it.isFinite() }?.coerceIn(0.0, 5.0) ?: 0.0

private fun normalizeWhitespace(raw: String?): String =
    raw.orEmpty().replace(WHITESPACE_REGEX, " ").trim()
