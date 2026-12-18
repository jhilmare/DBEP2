package com.perutravel.app.feature.guide.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perutravel.app.feature.guide.domain.ChecklistItem
import com.perutravel.app.feature.guide.domain.GuideRepository
import com.perutravel.app.feature.guide.domain.TravelTip
import com.perutravel.app.feature.guide.domain.UsefulPhrase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GuideUiState(
    val checklist: List<ChecklistItem> = emptyList(),
    val tips: List<TravelTip> = emptyList(),
    val phrases: List<UsefulPhrase> = emptyList()
) {
    val completedCount: Int get() = checklist.count { it.isChecked }
    val totalCount: Int get() = checklist.size
    val progressFraction: Float
        get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount.toFloat()
}

@HiltViewModel
class GuideViewModel @Inject constructor(
    private val guideRepository: GuideRepository
) : ViewModel() {

    private val tips = guideRepository.getTravelTips()
    private val phrases = guideRepository.getUsefulPhrases()

    init {
        viewModelScope.launch {
            guideRepository.ensureSeedChecklist()
        }
    }

    val uiState: StateFlow<GuideUiState> = guideRepository.observeChecklist()
        .map { items ->
            GuideUiState(
                checklist = items,
                tips = tips,
                phrases = phrases
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = GuideUiState(tips = tips, phrases = phrases)
        )

    fun setChecked(id: String, checked: Boolean) {
        viewModelScope.launch {
            guideRepository.setChecklistChecked(id, checked)
        }
    }

    fun addCustomItem(title: String, category: String) {
        viewModelScope.launch {
            guideRepository.addCustomChecklistItem(title, category)
        }
    }

    fun deleteItem(id: String) {
        viewModelScope.launch {
            guideRepository.deleteChecklistItem(id)
        }
    }
}
