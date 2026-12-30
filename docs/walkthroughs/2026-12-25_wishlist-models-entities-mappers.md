# Walkthrough: Wishlist DTOs, Domain Entities & Mappers

- **Date:** 2026-12-25
- **Summary:** Implemented the Wishlist data and domain model foundation under `features/wishlist/`, adding three Gson-annotated Retrofit DTOs (`AddToWishlistRequestDto`, `WishlistResponseDto`, `WishlistMutationResponseDto`), two pure Kotlin domain entities (`WishlistItem` with computed discount/stock helpers and `WishlistMutationResult`), and `WishlistMapper.kt` with `id`/`_id` fallback resolution, HTTPS-only URL sanitization, ordered gallery deduplication, whitespace normalization, and finite/non-negative numeric clamping.

---

## Files Changed

### Created
- `app/src/main/java/com/route/ecommercec20/features/wishlist/data/models/AddToWishlistRequestDto.kt`
- `app/src/main/java/com/route/ecommercec20/features/wishlist/data/models/WishlistResponseDto.kt`
- `app/src/main/java/com/route/ecommercec20/features/wishlist/data/models/WishlistMutationResponseDto.kt`
- `app/src/main/java/com/route/ecommercec20/features/wishlist/domain/entities/WishlistItem.kt`
- `app/src/main/java/com/route/ecommercec20/features/wishlist/domain/entities/WishlistMutationResult.kt`
- `app/src/main/java/com/route/ecommercec20/features/wishlist/data/mapper/WishlistMapper.kt`

### Modified
- None (`WishListApiClient.kt` was intentionally left untouched as it is being edited separately).

---

## API Changes
- **DTOs added for `/api/v1/wishlist`:**
  - `AddToWishlistRequestDto(productId: String)` — `POST /api/v1/wishlist` request body.
  - `WishlistResponseDto(status, count, data: List<WishlistProductDto?>?)` — `GET /api/v1/wishlist` response with nested `WishlistProductDto`, `CategoryDto`, `BrandDto`, and `SubCategoryDto`.
  - `WishlistMutationResponseDto(status, message, data: List<String?>?)` — `POST /api/v1/wishlist` & `DELETE /api/v1/wishlist/{productId}` response.
- **Mapper (`WishlistMapper.kt`):** `toWishlistItems()`, `toWishlistItem()`, `toWishlistProductIds()`, `toWishlistMutationResult()` with HTTPS-only `sanitizeImageUrl()` and numeric clamping (`safeNonNegative()`, `safeRating()`, non-negative integer/long coercion).
- **Retrofit client:** `WishListApiClient.kt` was not modified in this task.

---

## Composables
- No new or modified composables (`docs/04-theme-and-ui-components.md` unchanged).

---

## DI
- No new Hilt modules or bindings (`docs/08-dependency-injection.md` unchanged).

---

## Routing
- No new `@Serializable` routes or `NavHost` entries (`docs/03-routing.md` unchanged).

---

## Localization
- No new `strings.xml` EN/AR keys added.

---

## Storage
- No new `LocalKey` DataStore keys added.

---

## Build / Manifest / Keep Rules
- No changes to `gradle/libs.versions.toml`, `AndroidManifest.xml`, or `rules.keep`.

---

## Verification
- Verified all 6 Kotlin source files directly against the documentation updates during Stage 5 sync.

---

## Testing
- Stage 3 QA was not requested for this task.

---

## Known Limitations / Follow-Ups
- Wire `WishListApiClient.kt` endpoints to the new DTOs once user edits are complete.
- Implement `WishlistRepo` / `WishlistRepoImpl`, Wishlist UseCases, `WishlistModule` Hilt bindings, and `WishlistViewModel` + `WishlistView` UI integration.
