package com.sjc.kaushalyakarnataka.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sjc.kaushalyakarnataka.data.model.Review
import com.sjc.kaushalyakarnataka.data.model.WorkerProfile
import com.sjc.kaushalyakarnataka.data.repository.WorkerRepository
import com.sjc.kaushalyakarnataka.util.GeminiBioGenerator
import com.sjc.kaushalyakarnataka.util.HireNotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class WorkerDetailViewModel(
    private val workerId: String,
    private val repository: WorkerRepository,
    private val bioGenerator: GeminiBioGenerator
) : ViewModel() {
    private val workerFlow = MutableStateFlow<WorkerProfile?>(null)
    private val genAiLoading = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DetailUiState> = combine(
        repository.observeReviews(workerId),
        workerFlow,
        genAiLoading,
        message
    ) { reviews, worker, loading, msg ->
        DetailUiState(
            worker = worker,
            reviews = reviews,
            genAiLoading = loading,
            message = msg
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DetailUiState())

    init {
        viewModelScope.launch {
            workerFlow.value = repository.getWorker(workerId)
        }
    }

    fun hireMe(context: Context, note: String) {
        val worker = workerFlow.value ?: return
        HireNotificationHelper.showHireRequest(context, worker.name, note.ifBlank { "New hire request" })
        message.value = "Hire request sent to ${worker.name}"
    }

    fun submitReview(customerName: String, rating: Int, comment: String) {
        viewModelScope.launch {
            repository.addReview(
                Review(
                    id = UUID.randomUUID().toString(),
                    workerId = workerId,
                    customerName = customerName.ifBlank { "Local Resident" },
                    rating = rating.coerceIn(1, 5),
                    comment = comment
                )
            )
            workerFlow.value = repository.getWorker(workerId)
            message.value = "Review submitted. Thank you!"
        }
    }

    fun generateBio() {
        val worker = workerFlow.value ?: return
        viewModelScope.launch {
            genAiLoading.value = true
            val bio = bioGenerator.generateBio(worker)
            val updated = worker.copy(genAiBio = bio)
            repository.saveWorker(updated)
            workerFlow.value = updated
            genAiLoading.value = false
            message.value = "AI bio generated"
        }
    }

    fun clearMessage() {
        message.value = null
    }

    class Factory(
        private val workerId: String,
        private val repository: WorkerRepository,
        private val bioGenerator: GeminiBioGenerator
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            WorkerDetailViewModel(workerId, repository, bioGenerator) as T
    }
}

data class DetailUiState(
    val worker: WorkerProfile? = null,
    val reviews: List<Review> = emptyList(),
    val genAiLoading: Boolean = false,
    val message: String? = null
)
