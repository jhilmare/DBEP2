package com.perutravel.app.feature.guide.data

import com.perutravel.app.core.common.DispatcherProvider
import com.perutravel.app.core.database.dao.ChecklistItemDao
import com.perutravel.app.core.database.entity.ChecklistItemEntity
import com.perutravel.app.feature.guide.domain.ChecklistItem
import com.perutravel.app.feature.guide.domain.GuideRepository
import com.perutravel.app.feature.guide.domain.TravelTip
import com.perutravel.app.feature.guide.domain.UsefulPhrase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GuideRepositoryImpl @Inject constructor(
    private val checklistItemDao: ChecklistItemDao,
    private val dispatchers: DispatcherProvider
) : GuideRepository {

    override fun observeChecklist(): Flow<List<ChecklistItem>> =
        checklistItemDao.observeAll().map { entities ->
            entities.map { entity ->
                ChecklistItem(
                    id = entity.id,
                    category = entity.category,
                    title = entity.title,
                    isChecked = entity.isChecked,
                    isCustom = entity.isCustom
                )
            }
        }

    override fun getTravelTips(): List<TravelTip> = GuideLocalCatalog.tips

    override fun getUsefulPhrases(): List<UsefulPhrase> = GuideLocalCatalog.phrases

    override suspend fun ensureSeedChecklist() = withContext(dispatchers.io) {
        if (checklistItemDao.count() == 0) {
            checklistItemDao.upsertAll(GuideLocalCatalog.defaultChecklist)
        }
    }

    override suspend fun setChecklistChecked(id: String, checked: Boolean) =
        withContext(dispatchers.io) {
            checklistItemDao.setChecked(id, checked)
        }

    override suspend fun addCustomChecklistItem(title: String, category: String) =
        withContext(dispatchers.io) {
            val cleanTitle = title.trim()
            if (cleanTitle.isEmpty()) return@withContext
            checklistItemDao.upsert(
                ChecklistItemEntity(
                    id = UUID.randomUUID().toString(),
                    category = category.trim().ifEmpty { "Personal" },
                    title = cleanTitle,
                    isChecked = false,
                    isCustom = true
                )
            )
        }

    override suspend fun deleteChecklistItem(id: String) = withContext(dispatchers.io) {
        checklistItemDao.deleteById(id)
    }
}
