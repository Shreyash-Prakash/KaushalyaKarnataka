package com.sjc.kaushalyakarnataka.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sjc.kaushalyakarnataka.data.model.TradeCategory
import com.sjc.kaushalyakarnataka.data.model.WorkerProfile
import com.sjc.kaushalyakarnataka.data.repository.WorkerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(private val repository: WorkerRepository) : ViewModel() {
    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<TradeCategory?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeWorkers(null),
        searchQuery,
        selectedCategory
    ) { workers, query, category ->
        var filtered = workers
        if (category != null) {
            filtered = filtered.filter { it.trade == category }
        }
        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            filtered = filtered.filter {
                it.name.lowercase().contains(q) ||
                    it.location.lowercase().contains(q) ||
                    it.trade.displayName.lowercase().contains(q)
            }
        }
        HomeUiState(
            workers = filtered.sortedByDescending { it.averageRating },
            searchQuery = query,
            selectedCategory = category
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    fun setSearch(query: String) {
        searchQuery.value = query
    }

    fun setCategory(category: TradeCategory?) {
        selectedCategory.value = category
    }

    class Factory(private val repository: WorkerRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            HomeViewModel(repository) as T
    }
}

data class HomeUiState(
    val workers: List<WorkerProfile> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: TradeCategory? = null,
    val isLoading: Boolean = false
)
