package com.perutravel.app.di

import android.content.Context
import androidx.room.Room
import com.perutravel.app.BuildConfig
import com.perutravel.app.core.common.DefaultDispatcherProvider
import com.perutravel.app.core.common.DispatcherProvider
import com.perutravel.app.core.database.PeruTravelDatabase
import com.perutravel.app.core.database.dao.BookingDao
import com.perutravel.app.core.database.dao.ChecklistItemDao
import com.perutravel.app.core.database.dao.DestinationDao
import com.perutravel.app.core.database.dao.FavoriteDao
import com.perutravel.app.core.database.dao.ItineraryItemDao
import com.perutravel.app.core.database.dao.ReviewDao
import com.perutravel.app.core.database.dao.TripDao
import com.perutravel.app.core.network.AuthInterceptor
import com.perutravel.app.core.network.NetworkConfig
import com.perutravel.app.core.network.api.PeruTravelApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CoreModule {

    @Provides
    @Singleton
    fun provideDispatcherProvider(): DispatcherProvider = DefaultDispatcherProvider()

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        isLenient = true
    }

    @Provides
    @Singleton
    fun provideNetworkConfig(): NetworkConfig = NetworkConfig()

    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        networkConfig: NetworkConfig,
        okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(networkConfig.baseUrl)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    fun providePeruTravelApiService(retrofit: Retrofit): PeruTravelApiService =
        retrofit.create(PeruTravelApiService::class.java)

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PeruTravelDatabase =
        Room.databaseBuilder(
            context,
            PeruTravelDatabase::class.java,
            PeruTravelDatabase.DATABASE_NAME
        )
            .addMigrations(
                PeruTravelDatabase.MIGRATION_1_2,
                PeruTravelDatabase.MIGRATION_2_3,
                PeruTravelDatabase.MIGRATION_3_4,
                PeruTravelDatabase.MIGRATION_4_5
            )
            .build()

    @Provides
    fun provideDestinationDao(database: PeruTravelDatabase): DestinationDao =
        database.destinationDao()

    @Provides
    fun provideFavoriteDao(database: PeruTravelDatabase): FavoriteDao =
        database.favoriteDao()

    @Provides
    fun provideTripDao(database: PeruTravelDatabase): TripDao =
        database.tripDao()

    @Provides
    fun provideItineraryItemDao(database: PeruTravelDatabase): ItineraryItemDao =
        database.itineraryItemDao()

    @Provides
    fun provideChecklistItemDao(database: PeruTravelDatabase): ChecklistItemDao =
        database.checklistItemDao()

    @Provides
    fun provideBookingDao(database: PeruTravelDatabase): BookingDao =
        database.bookingDao()

    @Provides
    fun provideReviewDao(database: PeruTravelDatabase): ReviewDao =
        database.reviewDao()
}
