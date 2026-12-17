package app.threedollars.di

import app.threedollars.domain.repository.AddressRepository
import app.threedollars.domain.repository.AppConfigRepository
import app.threedollars.domain.repository.AppRepository
import app.threedollars.domain.repository.CouponRepository
import app.threedollars.domain.repository.ReviewRepository
import app.threedollars.domain.repository.SnsLinkRepository
import app.threedollars.domain.repository.StoreMessageRepository
import app.threedollars.domain.repository.StorePostRepository
import app.threedollars.domain.repository.StorePreferenceRepository
import app.threedollars.domain.repository.StoreRepository
import app.threedollars.domain.repository.UserRepository
import app.threedollars.repository.AddressRepositoryImpl
import app.threedollars.repository.AppConfigRepositoryImpl
import app.threedollars.repository.AppRepositoryImpl
import app.threedollars.repository.CouponRepositoryImpl
import app.threedollars.repository.ReviewRepositoryImpl
import app.threedollars.repository.SnsLinkRepositoryImpl
import app.threedollars.repository.StoreMessageRepositoryImpl
import app.threedollars.repository.StorePostRepositoryImpl
import app.threedollars.repository.StorePreferenceRepositoryImpl
import app.threedollars.repository.StoreRepositoryImpl
import app.threedollars.repository.UserRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
abstract class RepositoryModule {

    @Binds
    @Singleton
    internal abstract fun provideUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    internal abstract fun provideStoreRepository(impl: StoreRepositoryImpl): StoreRepository

    @Binds
    @Singleton
    internal abstract fun provideReviewRepository(impl: ReviewRepositoryImpl): ReviewRepository

    @Binds
    @Singleton
    abstract fun provideAppConfigRepository(impl: AppConfigRepositoryImpl): AppConfigRepository

    @Binds
    @Singleton
    internal abstract fun provideStorePostRepository(impl: StorePostRepositoryImpl): StorePostRepository

    @Binds
    @Singleton
    internal abstract fun provideSnsLinkRepository(impl: SnsLinkRepositoryImpl): SnsLinkRepository

    @Binds
    @Singleton
    internal abstract fun provideCouponRepository(impl: CouponRepositoryImpl): CouponRepository

    @Binds
    @Singleton
    internal abstract fun provideAddressRepository(impl: AddressRepositoryImpl): AddressRepository

    @Binds
    @Singleton
    internal abstract fun provideStorePreferenceRepository(impl: StorePreferenceRepositoryImpl): StorePreferenceRepository

    @Binds
    @Singleton
    internal abstract fun provideStoreMessageRepository(impl: StoreMessageRepositoryImpl): StoreMessageRepository

    @Binds
    @Singleton
    internal abstract fun provideAppRepository(impl: AppRepositoryImpl): AppRepository
}
