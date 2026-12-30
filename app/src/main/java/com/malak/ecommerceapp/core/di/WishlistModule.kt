package com.route.ecommercec20.core.di

import com.route.ecommercec20.features.wishlist.data.datasource.api.WishListApiClient
import com.route.ecommercec20.features.wishlist.data.repository.WishlistRepoImpl
import com.route.ecommercec20.features.wishlist.domain.repository.WishlistRepo
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class WishlistModule {

    @Binds
    abstract fun bindWishlistRepo(wishlistRepoImpl: WishlistRepoImpl): WishlistRepo

    companion object {
        @Provides
        @Singleton
        fun provideWishlistApiClient(retrofit: Retrofit): WishListApiClient {
            return retrofit.create(WishListApiClient::class.java)
        }
    }
}