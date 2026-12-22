package com.perutravel.app.feature.businesses.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perutravel.app.core.common.AppResult
import com.perutravel.app.feature.businesses.data.BusinessRepository
import com.perutravel.app.feature.businesses.domain.Business
import com.perutravel.app.feature.businesses.domain.BusinessCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BusinessesUiState(
    val businesses: List<Business> = emptyList(),
    val selectedCategory: BusinessCategory? = null,
    val query: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class BusinessesViewModel @Inject constructor(
    private val businessRepository: BusinessRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BusinessesUiState())
    val uiState: StateFlow<BusinessesUiState> = _uiState.asStateFlow()

    init {
        loadBusinesses()
    }

    fun selectCategory(category: BusinessCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
        loadBusinesses()
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        loadBusinesses()
    }

    fun loadBusinesses() {
        val current = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val result = businessRepository.getBusinesses(
                    category = current.selectedCategory,
                    region = "Puno",
                    query = current.query
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            businesses = result.data,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }

                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.error.userMessage
                        )
                    }
                }
            }
        }
    }
}
