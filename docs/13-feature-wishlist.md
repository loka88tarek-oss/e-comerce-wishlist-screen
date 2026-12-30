# Feature Deep Dive: Wishlist (End-to-End)

> Ground truth: `app/src/main/java/com/route/ecommercec20/features/wishlist/`, `core/di/WishlistModule.kt`, `MainActivity.kt`, and `features/commerce/presentation/`.
> Status: **Implemented end-to-end** (API client, DTOs, Mapper, Repository, Domain Entities & UseCases, Hilt DI, `@Singleton WishlistViewModel` with optimistic UI, `WishlistView` & state composables, cross-screen heart synchronization, and EN/AR localization).

---

## 1. Package & File Layout (`features/wishlist/`)

| Layer | File | Responsibility |
| :--- | :--- | :--- |
| **DI** | `core/di/WishlistModule.kt` | `@Binds WishlistRepoImpl -> WishlistRepo` and `@Provides @Singleton WishListApiClient`. |
| **Data (API)** | `data/datasource/api/WishListApiClient.kt` | Retrofit `/api/v1/wishlist` endpoints (`GET`, `POST`, `DELETE /{productId}`). |
| **Data (DTOs)** | `data/models/AddToWishlistRequestDto.kt` | Request body for `POST /api/v1/wishlist` (`productId: String`). |
| **Data (DTOs)** | `data/models/WishlistResponseDto.kt` | Response wrapper for `GET /api/v1/wishlist` (`status`, `count`, `data: List<WishlistProductDto?>?` with nested `WishlistProductDto`, `CategoryDto`, `BrandDto`, `SubCategoryDto`). |
| **Data (DTOs)** | `data/models/WishlistMutationResponseDto.kt` | Response wrapper for `POST /api/v1/wishlist` and `DELETE /api/v1/wishlist/{productId}` (`status`, `message`, `data: List<String?>?`). |
| **Data (Mapper)** | `data/mapper/WishlistMapper.kt` | Pure Kotlin extension mappers (`toWishlistItems`, `toWishlistItem`, `toWishlistProductIds`, `toWishlistMutationResult`) with HTTPS URL sanitization and numeric clamping. |
| **Data (Repo)** | `data/repository/WishlistRepoImpl.kt` | Implements `WishlistRepo` with `javax.inject.Inject`, `isValidProductId()` fail-fast validation, and `safeCall`. |
| **Domain (Entities)** | `domain/entities/WishlistItem.kt` | Pure Kotlin domain entity with computed `hasDiscount`, `effectivePrice`, and `isInStock`. |
| **Domain (Entities)** | `domain/entities/WishlistMutationResult.kt` | Pure Kotlin mutation result (`message`, `productIds: Set<String>`). |
| **Domain (Repo)** | `domain/repository/WishlistRepo.kt` | Contract: `getWishlist()`, `addToWishlist(productId)`, `removeFromWishlist(productId)`. |
| **Domain (UseCases)** | `domain/use_case/GetWishlistUseCase.kt`<br/>`domain/use_case/AddToWishlistUseCase.kt`<br/>`domain/use_case/RemoveFromWishlistUseCase.kt` | Constructor-injected `@Inject` use cases delegating to `WishlistRepo`. |
| **Presentation (MVI)** | `presentation/WishlistState.kt` | Immutable UI state (`wishlistStatus`, `items`, `wishlistIds`, `pendingProductIds`, `itemCount`, `filteredItems(searchQuery)`). |
| **Presentation (MVI)** | `presentation/WishlistActions.kt` | `WishlistActions` intents and `WishlistUIEvents` one-shot events. |
| **Presentation (VM)** | `presentation/WishlistViewModel.kt` | `@Singleton` `BaseViewModel` managing shared wishlist state, optimistic mutations, per-product version conflict resolution, and rollback. |
| **Presentation (UI)** | `presentation/WishlistView.kt` | `WishlistView` & `WishlistContent` tab screen hosted in `MainShellView`. |
| **Presentation (UI)** | `presentation/composables/WishlistItemCard.kt` | Horizontal wishlist product card with Coil 3 thumbnail, heart remove button, rating, discount pricing, and Add-to-Cart / Out-of-Stock CTA. |
| **Presentation (UI)** | `presentation/composables/WishlistStates.kt` | `WishlistShimmerList`, `WishlistEmptyState`, `WishlistSearchEmptyState`, and `WishlistErrorState`. |

---

## 2. Network, DTOs, Repository & Mappers

### 2.1 Retrofit Endpoints (`WishListApiClient.kt`)
All requests automatically include the `token: <jwt>` header via `AuthInterceptor`.

| HTTP | Path | Function Signature | Request / Response |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/wishlist` | `suspend fun getWithList(): WishlistResponseDto` | Returns full wishlisted product objects. |
| `POST` | `/api/v1/wishlist` | `suspend fun addToWishList(@Body request: AddToWishlistRequestDto): WishlistMutationResponseDto` | Body: `AddToWishlistRequestDto(productId)`. Returns updated product ID list. |
| `DELETE` | `/api/v1/wishlist/{productId}` | `suspend fun removeFromWishlist(@Path("productId") productId: String): WishlistMutationResponseDto` | Returns updated product ID list. |

### 2.2 Repository Hardening (`WishlistRepoImpl.kt`)
- Annotated with `@javax.inject.Inject` and bound via `WishlistModule.bindWishlistRepo`.
- `addToWishlist(productId)` and `removeFromWishlist(productId)` validate `productId.isValidProductId()` (`core/utils/Validation.kt`, regex `^[a-zA-Z0-9_-]{1,64}$`) before issuing any network call; invalid IDs fail fast with `AppError.BadRequestError("Invalid product ID", IllegalArgumentException("Invalid product ID"))`.
- Wraps all API calls in `safeCall`.

### 2.3 Domain Entities (`domain/entities/`)
Pure Kotlin models with zero Gson, Retrofit, or Android framework imports:

- **`WishlistItem`**: `id`, `title`, `imageCover`, `price`, `priceAfterDiscount = 0.0`, `rating = 0.0`, `ratingsQuantity = 0`, `sold = 0L`, `quantityInStock = 0`, `description = ""`, `images = emptyList()`, `categoryName = ""`, `brandName = ""`.
  - Computed properties: `hasDiscount` (`priceAfterDiscount > 0.0 && priceAfterDiscount < price`), `effectivePrice` (`if (hasDiscount) priceAfterDiscount else price`), `isInStock` (`quantityInStock > 0`).
- **`WishlistMutationResult`**: `message: String`, `productIds: Set<String>`.

### 2.4 Mapper & Defensive Hardening (`WishlistMapper.kt`)
- **ID resolution:** `WishlistProductDto.toWishlistItem()` resolves `id` first, falling back to `_id` (`mongoId`); drops items where both are null/blank.
- **HTTPS-only image URLs (`sanitizeImageUrl`):** Parses raw URLs with `java.net.URI` and accepts only `https` scheme with a non-blank host.
- **Deduplicated ordered gallery (`buildOrderedImages`):** Places sanitized `imageCover` first, appends sanitized `images`, and deduplicates with `.distinct()`.
- **Numeric clamping:** `safeNonNegative()` (finite & `>= 0.0`) for prices, `safeRating()` (finite & `0.0..5.0`) for rating, and `.coerceAtLeast(0)` / `.coerceAtLeast(0L)` for counts.
- **Whitespace normalization (`normalizeWhitespace`):** Collapses consecutive whitespace in `description` into single spaces and trims `title`, `categoryName`, and `brandName`.

---

## 3. MVI Contract & `@Singleton WishlistViewModel`

### 3.1 State, Actions & UI Events

```kotlin
data class WishlistState(
    val wishlistStatus: Resources<List<WishlistItem>> = Resources.Initial(),
    val items: List<WishlistItem> = emptyList(),
    val wishlistIds: Set<String> = emptySet(),
    val pendingProductIds: Set<String> = emptySet(),
) {
    val itemCount: Int get() = items.size
    fun filteredItems(searchQuery: String): List<WishlistItem> // case-insensitive match on title, categoryName, brandName
}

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
```

### 3.2 Optimistic UI & Concurrency Behavior (`WishlistViewModel.kt`)
- **Singleton scope:** Annotated with `@Singleton` (matching `CartViewModel`) and field-injected into `MainActivity` so a single source of truth for `wishlistIds` and `items` is shared across `WishlistView`, `HomeView`, `ProductListView`, and `ProductDetailsView`.
- **Per-product mutation versioning:** Tracks `mutationVersions: MutableMap<String, Long>` per `productId`. Stale responses from superseded rapid toggles are ignored (`if (mutationVersions[productId] != version) return@launch`).
- **Pending-aware merging (`mergeIdsWithPending`):** When server IDs return from `GET`/`POST`/`DELETE`, any product still in `pendingProductIds` retains its local optimistic membership so in-flight toggles on other products are not overwritten.
- **Optimistic Add:** Immediately adds `productId` to `wishlistIds` and `pendingProductIds`. On success, merges server IDs, emits `ShowMessageEvent(R.string.wishlist_added_message)`, and triggers `getWishlist(silent = true)` to hydrate full `WishlistItem` metadata for the Wishlist tab. On failure, rolls back `wishlistIds` and emits `emitError(...)`.
- **Optimistic Remove:** Captures `removedIndex` and `removedItem`, immediately removes the item from `items` and `wishlistIds`. On success, merges server IDs and emits `ShowMessageEvent(R.string.wishlist_removed_message)`. On failure, restores `removedItem` at `removedIndex.coerceIn(0, size)` and re-adds `productId` to `wishlistIds`.
- **Session reset:** `clearSession()` resets `isLoadingWishlist`, clears `mutationVersions`, and resets `state.value = WishlistState()`.

---

## 4. Presentation Layer & Cross-Screen Wiring

### 4.1 `WishlistView` & State Composables
- **`WishlistView` / `WishlistContent`:** Renders inside `MainShellView`'s `HomeTab.WISHLIST` slot (reusing `RouteBrandHeader`'s `searchQuery`). Switches on `state.wishlistStatus.status`:
  - `INITIAL` / `LOADING` → `WishlistShimmerList` (5 shimmer card placeholders)
  - `ERROR` → `WishlistErrorState` (with retry button dispatching `GetWishlistAction`)
  - `SUCCESS` with `state.items.isEmpty()` → `WishlistEmptyState` (with "Start Shopping" CTA switching `MainShellView` to `HomeTab.HOME`)
  - `SUCCESS` with `filteredItems.isEmpty()` → `WishlistSearchEmptyState`
  - `SUCCESS` with items → `LazyColumn` of `WishlistItemCard` (`key = { it.id }`)
- **`WishlistItemCard`:** Displays a `120.dp` Coil 3 thumbnail, single-line title, shared `FavoriteCircleButton(isFavorite = true)` for removal, star rating + review count (or `R.string.wishlist_no_rating`), formatted EGP effective price with strikethrough original price when discounted, and an `Add to Cart` / `Out of stock` CTA button.

### 4.2 Global Wiring & Cross-Screen Heart Sync (`MainActivity.kt`)
- `MainActivity` injects both `cartViewModel: CartViewModel` and `wishlistViewModel: WishlistViewModel` and passes them into `AppNavigation`.
- `LoginRoute.onHomeNav` triggers both `cartViewModel.doAction(CartActions.GetCartAction)` and `wishlistViewModel.doAction(WishlistActions.GetWishlistAction)`.
- `AppNavigation` collects `wishlistViewModel.uiEvents` and displays localized snackbars via the root `SnackbarHost` (suppressed while on auth screens).
- `wishlistIds = wishlistState.wishlistIds` and `onToggleWishlist = { wishlistViewModel.doAction(WishlistActions.ToggleWishListAction(it)) }` are passed into:
  - `HomeView` (overrides local `state.favoriteProductIds` when provided)
  - `ProductListView` (overrides local `state.favoriteProductIds` when provided)
  - `ProductDetailsView` (overrides local `state.isWishlisted` when provided)
- Tapping a `WishlistItemCard` navigates to `ProductDetailsRoute(productId)`. Tapping `Add to Cart` invokes the hoisted `onAddToCart(productId, effectivePrice)` callback wired to `CartViewModel`.

---

## 5. `testTag` Summary

| `testTag` | Composable | Purpose |
| :--- | :--- | :--- |
| `screen_wishlist_tab` | `WishlistContent` | Root container for Wishlist tab |
| `wishlist_list` | `WishlistContent` | Populated `LazyColumn` of wishlist items |
| `wishlist_item_<id>` | `WishlistItemCard` | Individual wishlist card container |
| `wishlist_favorite_<id>` | `WishlistItemCard` / `FavoriteCircleButton` | Heart button to remove item from wishlist |
| `wishlist_add_to_cart_<id>` | `WishlistItemCard` | "Add to Cart" / "Out of stock" CTA button |
| `wishlist_loading_shimmer` | `WishlistShimmerList` | 5-item shimmer skeleton list |
| `wishlist_empty_view` | `WishlistEmptyState` | Empty wishlist state container |
| `wishlist_start_shopping_button` | `WishlistEmptyState` | "Start Shopping" button switching to Home tab |
| `wishlist_search_empty_view` | `WishlistSearchEmptyState` | No search matches state container |
| `wishlist_error_view` | `WishlistErrorState` | Error state container |
| `wishlist_retry_button` | `WishlistErrorState` | Retry button on load error |

---

## 6. Known Limitations & Security Audit Follow-Ups

From the Stage 4 Security Audit (PASS WITH WARNINGS — 0 Critical, 0 High):
- **Medium (`SessionExpiredEvent` handling):** `MainActivity.kt` currently leaves `WishlistUIEvents.SessionExpiredEvent` as a no-op comment. Wire it (alongside `CartUIEvents`) to clear token/session state (`wishlistViewModel.clearSession()`, `cartViewModel.clearSession()`) and navigate back to `LoginRoute` clearing the back stack.
- **Low (`clearSession()` concurrency/epoch guard):** Adding a monotonic `sessionEpoch` counter in `WishlistViewModel` will ensure in-flight coroutines started before `clearSession()` cannot repopulate state after logout.
- **Low (cold-start `init` fetch):** `WishlistViewModel.init` dispatches `GetWishlistAction` immediately on singleton creation (prior to login when unauthenticated). Defer initial fetch until post-auth (or guard on non-blank token) in a future session-lifecycle pass.
- **Info (R8 keep rules):** Add explicit `-keep` rules for `com.route.ecommercec20.features.wishlist.data.models.**` in `proguard-rules.pro` before enabling R8 minification for release builds.
