package com.perutravel.app.di

import com.perutravel.app.feature.auth.data.AuthRepositoryImpl
import com.perutravel.app.feature.auth.domain.AuthRepository
import com.perutravel.app.feature.booking.data.BookingRepositoryImpl
import com.perutravel.app.feature.booking.domain.BookingRepository
import com.perutravel.app.feature.businesses.data.BusinessRepository
import com.perutravel.app.feature.businesses.data.BusinessRepositoryImpl
import com.perutravel.app.feature.destination.data.DestinationRepositoryImpl
import com.perutravel.app.feature.destination.data.ReviewRepositoryImpl
import com.perutravel.app.feature.destination.domain.DestinationRepository
import com.perutravel.app.feature.destination.domain.ReviewRepository
import com.perutravel.app.feature.guide.data.GuideRepositoryImpl
import com.perutravel.app.feature.guide.domain.GuideRepository
import com.perutravel.app.feature.planner.data.TripRepositoryImpl
import com.perutravel.app.feature.planner.domain.TripRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindBookingRepository(
        impl: BookingRepositoryImpl
    ): BookingRepository

    @Binds
    @Singleton
    abstract fun bindBusinessRepository(
        impl: BusinessRepositoryImpl
    ): BusinessRepository

    @Binds
    @Singleton
    abstract fun bindDestinationRepository(
        impl: DestinationRepositoryImpl
    ): DestinationRepository

    @Binds
    @Singleton
    abstract fun bindReviewRepository(
        impl: ReviewRepositoryImpl
    ): ReviewRepository

    @Binds
    @Singleton
    abstract fun bindTripRepository(
        impl: TripRepositoryImpl
    ): TripRepository

    @Binds
    @Singleton
    abstract fun bindGuideRepository(
        impl: GuideRepositoryImpl
    ): GuideRepository
}
