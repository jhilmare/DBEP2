package com.perutravel.app.feature.destination.data

import com.perutravel.app.core.common.DispatcherProvider
import com.perutravel.app.core.database.dao.DestinationDao
import com.perutravel.app.core.database.dao.FavoriteDao
import com.perutravel.app.core.database.entity.FavoriteEntity
import com.perutravel.app.feature.destination.domain.Destination
import com.perutravel.app.feature.destination.domain.DestinationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DestinationRepositoryImpl @Inject constructor(
    private val destinationDao: DestinationDao,
    private val favoriteDao: FavoriteDao,
    private val dispatchers: DispatcherProvider
) : DestinationRepository {

    override fun observeDestinations(): Flow<List<Destination>> =
        destinationDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeDestinationById(id: String): Flow<Destination?> =
        destinationDao.observeById(id).map { it?.toDomain() }

    override fun observeFavoriteIds(): Flow<Set<String>> =
        favoriteDao.observeFavoriteIds().map { it.toSet() }

    override fun observeIsFavorite(destinationId: String): Flow<Boolean> =
        favoriteDao.observeIsFavorite(destinationId)

    override suspend fun ensureSeedData() = withContext(dispatchers.io) {
        if (destinationDao.count() == 0) {
            destinationDao.upsertAll(DemoDestinationCatalog.items)
        }
    }

    override suspend fun toggleFavorite(destinationId: String) = withContext(dispatchers.io) {
        val isCurrentlyFavorite = favoriteDao.observeIsFavorite(destinationId).first()
        if (isCurrentlyFavorite) {
            favoriteDao.removeFavorite(destinationId)
        } else {
            favoriteDao.addFavorite(
                FavoriteEntity(
                    destinationId = destinationId,
                    addedAtEpochMillis = System.currentTimeMillis()
                )
            )
        }
    }
}
