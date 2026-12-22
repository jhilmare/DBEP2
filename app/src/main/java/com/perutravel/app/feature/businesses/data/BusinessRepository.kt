package com.perutravel.app.feature.businesses.data

import com.perutravel.app.core.common.AppResult
import com.perutravel.app.core.common.DispatcherProvider
import com.perutravel.app.core.network.api.BusinessDto
import com.perutravel.app.core.network.api.PeruTravelApiService
import com.perutravel.app.core.network.toAppError
import com.perutravel.app.feature.businesses.domain.Business
import com.perutravel.app.feature.businesses.domain.BusinessCategory
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

interface BusinessRepository {
    suspend fun getBusinesses(
        category: BusinessCategory? = null,
        region: String? = "Puno",
        query: String? = null,
        lat: Double? = null,
        lng: Double? = null
    ): AppResult<List<Business>>
}

@Singleton
class BusinessRepositoryImpl @Inject constructor(
    private val api: PeruTravelApiService,
    private val dispatchers: DispatcherProvider
) : BusinessRepository {

    override suspend fun getBusinesses(
        category: BusinessCategory?,
        region: String?,
        query: String?,
        lat: Double?,
        lng: Double?
    ): AppResult<List<Business>> = withContext(dispatchers.io) {
        try {
            val remote = api.getBusinesses(
                category = category?.name,
                region = region,
                query = query?.takeIf { it.isNotBlank() },
                lat = lat,
                lng = lng
            )
            AppResult.Success(remote.map { it.toDomain() })
        } catch (t: Throwable) {
            AppResult.Error(t.toAppError())
        }
    }

    private fun BusinessDto.toDomain(): Business = Business(
        id = id,
        name = name,
        description = description,
        category = runCatching { BusinessCategory.valueOf(category) }
            .getOrDefault(BusinessCategory.SERVICIO_COMPLEMENTARIO),
        region = region,
        address = address,
        schedule = schedule,
        contactPhone = contactPhone,
        contactEmail = contactEmail,
        latitude = latitude,
        longitude = longitude,
        photoUrl = photoUrl,
        distanceKm = distanceKm
    )
}
