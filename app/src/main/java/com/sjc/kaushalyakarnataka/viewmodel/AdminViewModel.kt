package com.sjc.kaushalyakarnataka.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sjc.kaushalyakarnataka.data.model.WorkerProfile
import com.sjc.kaushalyakarnataka.data.repository.WorkerRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(private val repository: WorkerRepository) : ViewModel() {
    val workers: StateFlow<List<WorkerProfile>> = repository
        .observeWorkers(null)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setVerified(workerId: String, verified: Boolean) {
        viewModelScope.launch {
            repository.setVerified(workerId, verified)
        }
    }

    class Factory(private val repository: WorkerRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AdminViewModel(repository) as T
    }
}
