package com.sjc.kaushalyakarnataka.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sjc.kaushalyakarnataka.data.model.ServiceCard
import com.sjc.kaushalyakarnataka.data.model.TradeCategory
import com.sjc.kaushalyakarnataka.data.model.WorkerProfile
import com.sjc.kaushalyakarnataka.data.repository.WorkerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class WorkerEditViewModel(
    private val workerId: String?,
    private val repository: WorkerRepository
) : ViewModel() {
    private val _profile = MutableStateFlow(WorkerProfile(id = workerId.orEmpty()))
    val profile: StateFlow<WorkerProfile> = _profile.asStateFlow()
    private val _saved = MutableStateFlow(false)
    val saved = _saved.asStateFlow()

    init {
        if (!workerId.isNullOrBlank()) {
            viewModelScope.launch {
                repository.getWorker(workerId)?.let { _profile.value = it }
            }
        }
    }

    fun update(block: (WorkerProfile) -> WorkerProfile) {
        _profile.value = block(_profile.value)
    }

    fun addServiceCard(title: String, price: String) {
        if (title.isBlank()) return
        val card = ServiceCard(UUID.randomUUID().toString(), title, price)
        _profile.value = _profile.value.copy(
            serviceCards = _profile.value.serviceCards + card
        )
    }

    fun removeServiceCard(id: String) {
        _profile.value = _profile.value.copy(
            serviceCards = _profile.value.serviceCards.filterNot { it.id == id }
        )
    }

    fun addPortfolioPhoto(uri: String) {
        _profile.value = _profile.value.copy(
            portfolioPhotos = (_profile.value.portfolioPhotos + uri).distinct().take(10)
        )
    }

    fun save() {
        viewModelScope.launch {
            val current = _profile.value
            val id = current.id.ifBlank { UUID.randomUUID().toString() }
            repository.saveWorker(current.copy(id = id, trade = current.trade))
            _saved.value = true
        }
    }

    class Factory(
        private val workerId: String?,
        private val repository: WorkerRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            WorkerEditViewModel(workerId, repository) as T
    }
}
