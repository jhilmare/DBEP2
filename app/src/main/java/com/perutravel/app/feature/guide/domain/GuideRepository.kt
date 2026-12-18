package com.perutravel.app.feature.guide.domain

import kotlinx.coroutines.flow.Flow

interface GuideRepository {
    fun observeChecklist(): Flow<List<ChecklistItem>>
    fun getTravelTips(): List<TravelTip>
    fun getUsefulPhrases(): List<UsefulPhrase>
    suspend fun ensureSeedChecklist()
    suspend fun setChecklistChecked(id: String, checked: Boolean)
    suspend fun addCustomChecklistItem(title: String, category: String)
    suspend fun deleteChecklistItem(id: String)
}
