package com.perutravel.app.feature.destination.data

import com.perutravel.app.core.common.DispatcherProvider
import com.perutravel.app.core.database.dao.ReviewDao
import com.perutravel.app.core.database.entity.ReviewEntity
import com.perutravel.app.feature.destination.domain.Review
import com.perutravel.app.feature.destination.domain.ReviewRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReviewRepositoryImpl @Inject constructor(
    private val reviewDao: ReviewDao,
    private val dispatchers: DispatcherProvider
) : ReviewRepository {

    override fun observeAllReviews(): Flow<List<Review>> =
        reviewDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeReviewsForDestination(destinationId: String): Flow<List<Review>> =
        reviewDao.observeByDestination(destinationId).map { list -> list.map { it.toDomain() } }

    override suspend fun ensureSeedReviews() = withContext(dispatchers.io) {
        if (reviewDao.count() == 0) {
            reviewDao.insertAllIgnore(seedReviews)
        }
    }

    override suspend fun saveReview(review: Review) = withContext(dispatchers.io) {
        reviewDao.upsert(
            ReviewEntity(
                id = review.id,
                destinationId = review.destinationId,
                userId = review.userId,
                userName = review.userName.trim(),
                rating = review.rating.coerceIn(1, 5),
                comment = review.comment.trim(),
                createdAtIso = review.createdAtIso
            )
        )
    }

    override suspend fun deleteReview(reviewId: String) = withContext(dispatchers.io) {
        reviewDao.deleteById(reviewId)
    }

    private fun ReviewEntity.toDomain(): Review = Review(
        id = id,
        destinationId = destinationId,
        userId = userId,
        userName = userName,
        rating = rating,
        comment = comment,
        createdAtIso = createdAtIso
    )

    companion object {
        private val seedReviews = listOf(
            ReviewEntity(
                id = "rev-mp-1",
                destinationId = "machu-picchu",
                userId = "seed_camila",
                userName = "Camila Quispe",
                rating = 5,
                comment = "Salir al amanecer vale totalmente la pena. Llevar ponchos por si llueve.",
                createdAtIso = "2026-11-18"
            ),
            ReviewEntity(
                id = "rev-mp-2",
                destinationId = "machu-picchu",
                userId = "seed_mateo",
                userName = "Mateo Salazar",
                rating = 5,
                comment = "Organización clara y vistas impresionantes. Recomiendo aclimatar un día antes.",
                createdAtIso = "2026-11-29"
            ),
            ReviewEntity(
                id = "rev-lt-1",
                destinationId = "lago-titicaca",
                userId = "seed_lucia",
                userName = "Lucía Mamani",
                rating = 5,
                comment = "El cielo azul del altiplano y la hospitalidad en Taquile son inolvidables.",
                createdAtIso = "2026-12-04"
            ),
            ReviewEntity(
                id = "rev-lt-2",
                destinationId = "lago-titicaca",
                userId = "seed_diego",
                userName = "Diego Flores",
                rating = 4,
                comment = "Gran experiencia en las islas Uros. Llevar efectivo en soles para artesanías.",
                createdAtIso = "2026-12-10"
            ),
            ReviewEntity(
                id = "rev-cc-1",
                destinationId = "canon-colca",
                userId = "seed_valeria",
                userName = "Valeria Paredes",
                rating = 5,
                comment = "El mirador de la Cruz del Cóndor temprano ofrece vistas espectaculares.",
                createdAtIso = "2026-11-25"
            ),
            ReviewEntity(
                id = "rev-l69-1",
                destinationId = "huaraz-laguna-69",
                userId = "seed_andres",
                userName = "Andrés Vega",
                rating = 5,
                comment = "Caminata exigente por la altura, pero el agua turquesa recompensa cada paso.",
                createdAtIso = "2026-10-30"
            ),
            ReviewEntity(
                id = "rev-lima-1",
                destinationId = "lima-centro-barranco",
                userId = "seed_sofia",
                userName = "Sofía Mendoza",
                rating = 4,
                comment = "Atardecer increíble desde Barranco y comida excelente en cada esquina.",
                createdAtIso = "2026-12-02"
            ),
            ReviewEntity(
                id = "rev-iq-1",
                destinationId = "iquitos-amazonas",
                userId = "seed_carlos",
                userName = "Carlos Ríos",
                rating = 5,
                comment = "Biodiversidad increíble en el Amazonas. No olvidar repelente y ropa ligera.",
                createdAtIso = "2026-11-12"
            )
        )
    }
}
