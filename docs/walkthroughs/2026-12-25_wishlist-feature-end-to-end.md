# Walkthrough: Wishlist Feature End-to-End & Cross-Screen Heart Sync

## Date
2026-12-25

## Summary
Completed the Wishlist feature end-to-end across data, domain, DI, and presentation layers in `features/wishlist/`, and wired global wishlist synchronization across the application. Implemented `WishlistRepoImpl` (with `javax.inject.Inject` and `isValidProductId()` fail-fast validation), `WishlistModule`, `@Singleton WishlistViewModel` (with optimistic add/remove, per-product mutation versioning, pending-aware server reconciliation, and index-preserving rollback), `WishlistState`, `WishlistActions`/`WishlistUIEvents`, `WishlistView`, `WishlistItemCard`, and `WishlistStates` (shimmer, empty, search-empty, and error states). Hoisted `WishlistViewModel` in `MainActivity.kt` alongside `CartViewModel` to synchronize heart icons across `HomeView`, `ProductListView`, `ProductDetailsView`, and `WishlistView`, added `onStartShopping` tab switching in `MainShellView`, and added full EN/AR localization strings.

## Files Changed
- **Created:**
  - `app/src/main/java/com/route/ecommercec20/core/di/WishlistModule.kt`
  - `app/src/main/java/com/route/ecommercec20/features/wishlist/data/datasource/api/WishListApiClient.kt`
  - `app/src/main/java/com/route/ecommercec20/features/wishlist/data/repository/WishlistRepoImpl.kt`
  - `app/src/main/java/com/route/ecommercec20/features/wishlist/domain/repository/WishlistRepo.kt`
  - `app/src/main/java/com/route/ecommercec20/features/wishlist/domain/use_case/GetWishlistUseCase.kt`
  - `app/src/main/java/com/route/ecommercec20/features/wishlist/domain/use_case/AddToWishlistUseCase.kt`
  - `app/src/main/java/com/route/ecommercec20/features/wishlist/domain/use_case/RemoveFromWishlistUseCase.kt`
  - `app/src/main/java/com/route/ecommercec20/features/wishlist/presentation/WishlistState.kt`
  - `app/src/main/java/com/route/ecommercec20/features/wishlist/presentation/WishlistActions.kt`
  - `app/src/main/java/com/route/ecommercec20/features/wishlist/presentation/WishlistViewModel.kt`
  - `app/src/main/java/com/route/ecommercec20/features/wishlist/presentation/composables/WishlistItemCard.kt`
  - `app/src/main/java/com/route/ecommercec20/features/wishlist/presentation/composables/WishlistStates.kt`
- **Modified:**
  - `app/src/main/java/com/route/ecommercec20/features/wishlist/presentation/WishlistView.kt`
  - `app/src/main/java/com/route/ecommercec20/MainActivity.kt`
  - `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/main/MainShellView.kt`
  - `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/home/HomeView.kt`
  - `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/product_list/ProductListView.kt`
  - `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/product_details/ProductDetailsView.kt`
  - `app/src/main/res/values/strings.xml`
  - `app/src/main/res/values-ar/strings.xml`
- **Docs Updated:**
  - `docs/13-feature-wishlist.md`
  - `docs/08-dependency-injection.md`
  - `docs/09-network-layer.md`
  - `docs/03-routing.md`
  - `docs/04-theme-and-ui-components.md`
  - `docs/LLD.md`
  - `docs/README.md`
  - `docs/walkthroughs/README.md`
  - `docs/walkthroughs/2026-12-25_wishlist-feature-end-to-end.md`

## API Changes
- `WishListApiClient` (`features/wishlist/data/datasource/api/WishListApiClient.kt`):
  - `GET /api/v1/wishlist` (`getWithList(): WishlistResponseDto`)
  - `POST /api/v1/wishlist` (`addToWishList(@Body request: AddToWishlistRequestDto): WishlistMutationResponseDto`)
  - `DELETE /api/v1/wishlist/{productId}` (`removeFromWishlist(@Path("productId") productId: String): WishlistMutationResponseDto`)
- `WishlistRepoImpl` guards `addToWishlist` and `removeFromWishlist` with `productId.isValidProductId()` fail-fast validation before issuing network requests.

## Composables
- No new shared `core/composobles/` primitives added (reused `FavoriteCircleButton`, `shimmerEffect`, `VerticalSpacing`, `HorizontalSpacing`, and `PriceFormatter`).
- Feature-scoped composables added in `features/wishlist/presentation/`: `WishlistView`/`WishlistContent`, `WishlistItemCard`, `WishlistShimmerList`, `WishlistEmptyState`, `WishlistSearchEmptyState`, and `WishlistErrorState`.
- Updated `docs/04-theme-and-ui-components.md` with 10 new Wishlist `testTag` entries and 13 EN/AR string entries.

## DI
- Added `WishlistModule` (`core/di/WishlistModule.kt`) installed in `SingletonComponent`:
  - `@Binds bindWishlistRepo(WishlistRepoImpl): WishlistRepo`
  - `@Provides @Singleton provideWishlistApiClient(Retrofit): WishListApiClient`
- Added constructor-injected `GetWishlistUseCase`, `AddToWishlistUseCase`, `RemoveFromWishlistUseCase`, and `@Singleton WishlistViewModel` (field-injected in `MainActivity`).

## Routing
- No new `@Serializable` routes added.
- Updated `MainShellView` `wishlistContent` slot signature to `(searchQuery: String, onStartShopping: () -> Unit)` where `onStartShopping` switches `selectedTab = HomeTab.HOME`.
- Wired `WishlistView.onProductClick` in `MainActivity.kt` to navigate to `ProductDetailsRoute(productId)` and `LoginRoute.onHomeNav` to dispatch `WishlistActions.GetWishlistAction`.

## Localization
- Added 13 EN/AR string keys in `values/strings.xml` and `values-ar/strings.xml`: `wishlist_add_to_cart`, `wishlist_out_of_stock`, `wishlist_no_rating`, `wishlist_empty_title`, `wishlist_empty_subtitle`, `wishlist_start_shopping`, `wishlist_search_empty_title`, `wishlist_search_empty_subtitle`, `wishlist_error_title`, `wishlist_added_message`, `wishlist_removed_message`, `cd_wishlist_product_image`, `cd_wishlist_rating`.

## Storage
- No new `LocalKey` DataStore keys added (reuses existing `LocalKey.TOKEN` via `AuthInterceptor`).

## Build / Manifest / Keep Rules
- No changes to `gradle/libs.versions.toml`, `AndroidManifest.xml`, or `proguard-rules.pro`.

## Verification
- `./gradlew compileDebugKotlin testDebugUnitTest lintDebug` — `BUILD SUCCESSFUL` (0 errors, 1 unit test passed).
- Stage 4 Security Audit (`security-audit-agent`): **PASS WITH WARNINGS** (0 Critical, 0 High, 1 Medium, 2 Low, 1 Info).

## Testing
- Existing unit test suite executed via `testDebugUnitTest` (1 passed). Stage 3 QA testing was skipped per workflow defaults (not explicitly requested).

## Known Limitations / Follow-Ups
- **Medium (Security Audit):** Handle `WishlistUIEvents.SessionExpiredEvent` in `MainActivity.kt` by clearing token/session state and navigating to `LoginRoute` (clearing back stack).
- **Low (Security Audit):** Add a monotonic session epoch guard to `WishlistViewModel.clearSession()` so in-flight coroutines started before logout cannot write stale state.
- **Low (Security Audit):** Defer `WishlistViewModel.init` fetch until after authentication instead of firing on cold start before login.
- **Info (Security Audit):** Add explicit R8 `-keep` rules for `features.wishlist.data.models.**` before enabling release minification.
