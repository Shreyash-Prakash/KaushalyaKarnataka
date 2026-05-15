package com.sjc.kaushalyakarnataka.data.repository

import com.sjc.kaushalyakarnataka.data.local.AppDatabase
import com.sjc.kaushalyakarnataka.data.local.ReviewEntity
import com.sjc.kaushalyakarnataka.data.local.WorkerEntity
import com.sjc.kaushalyakarnataka.data.model.Review
import com.sjc.kaushalyakarnataka.data.model.TradeCategory
import com.sjc.kaushalyakarnataka.data.model.WorkerProfile
import com.sjc.kaushalyakarnataka.data.remote.WorkerFirestoreSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class WorkerRepository(
    private val db: AppDatabase,
    private val remote: WorkerFirestoreSource,
    private val useFirebase: Boolean = true
) {
    private val workerDao = db.workerDao()
    private val reviewDao = db.reviewDao()
    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        scope.launch {
            if (workerDao.getById("w1") == null) {
                seedSampleData()
            }
            if (useFirebase) {
                syncFromFirebase()
            }
        }
    }

    fun observeWorkers(category: TradeCategory?): Flow<List<WorkerProfile>> {
        val source = if (category == null) {
            workerDao.observeAll()
        } else {
            workerDao.observeByTrade(category.name)
        }
        return source.map { list -> list.map { it.toDomain() } }
    }

    fun observeReviews(workerId: String): Flow<List<Review>> =
        reviewDao.observeForWorker(workerId).map { list -> list.map { it.toDomain() } }

    suspend fun getWorker(id: String): WorkerProfile? =
        workerDao.getById(id)?.toDomain()

    suspend fun saveWorker(profile: WorkerProfile) {
        val updated = profile.copy(updatedAt = System.currentTimeMillis())
        workerDao.upsert(WorkerEntity.from(updated))
        if (useFirebase) {
            runCatching { remote.upsertWorker(updated) }
        }
    }

    suspend fun deleteWorker(id: String) {
        workerDao.delete(id)
        if (useFirebase) runCatching { remote.deleteWorker(id) }
    }

    suspend fun addReview(review: Review) {
        reviewDao.upsert(ReviewEntity.from(review))
        updateLocalRating(review.workerId)
        if (useFirebase) {
            runCatching { remote.addReview(review) }
        }
    }

    suspend fun setVerified(workerId: String, verified: Boolean) {
        val worker = workerDao.getById(workerId) ?: return
        val updated = worker.copy(isVerified = verified)
        workerDao.upsert(updated)
        if (useFirebase) runCatching { remote.setVerified(workerId, verified) }
    }

    fun leaderboard(category: TradeCategory): Flow<List<WorkerProfile>> =
        observeWorkers(category)

    private suspend fun updateLocalRating(workerId: String) {
        val worker = workerDao.getById(workerId) ?: return
        val avg = reviewDao.averageRating(workerId) ?: 0.0
        val count = reviewDao.countForWorker(workerId)
        workerDao.upsert(
            worker.copy(
                averageRating = avg,
                reviewCount = count,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    private suspend fun seedSampleData() {
        SampleData.workers.forEach { workerDao.upsert(WorkerEntity.from(it)) }
        SampleData.reviews.forEach { reviewDao.upsert(ReviewEntity.from(it)) }
    }

    private fun syncFromFirebase() {
        scope.launch {
            runCatching {
                remote.observeWorkers().collect { remoteWorkers ->
                    if (remoteWorkers.isNotEmpty()) {
                        workerDao.upsertAll(remoteWorkers.map { WorkerEntity.from(it) })
                    }
                }
            }
        }
    }
}
