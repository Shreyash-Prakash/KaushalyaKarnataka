package com.sjc.kaushalyakarnataka.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.sjc.kaushalyakarnataka.data.model.Review
import com.sjc.kaushalyakarnataka.data.model.WorkerProfile
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class WorkerFirestoreSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val workers = firestore.collection("workers")
    private val reviews = firestore.collection("reviews")

    fun observeWorkers(): Flow<List<WorkerProfile>> = callbackFlow {
        var registration: ListenerRegistration? = null
        try {
            registration = workers.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { FirestoreMapper.workerFrom(it) } ?: emptyList()
                trySend(list)
            }
        } catch (_: Exception) {
            trySend(emptyList())
        }
        awaitClose { registration?.remove() }
    }

    fun observeReviews(workerId: String): Flow<List<Review>> = callbackFlow {
        var registration: ListenerRegistration? = null
        try {
            registration = reviews
                .whereEqualTo("workerId", workerId)
                .addSnapshotListener { snapshot, _ ->
                    val list = snapshot?.documents?.mapNotNull { FirestoreMapper.reviewFrom(it) } ?: emptyList()
                    trySend(list.sortedByDescending { it.createdAt })
                }
        } catch (_: Exception) {
            trySend(emptyList())
        }
        awaitClose { registration?.remove() }
    }

    suspend fun upsertWorker(profile: WorkerProfile) {
        val id = profile.id.ifBlank { UUID.randomUUID().toString() }
        workers.document(id).set(FirestoreMapper.workerToMap(profile.copy(id = id))).await()
    }

    suspend fun deleteWorker(id: String) {
        workers.document(id).delete().await()
    }

    suspend fun addReview(review: Review) {
        val id = review.id.ifBlank { UUID.randomUUID().toString() }
        reviews.document(id).set(FirestoreMapper.reviewToMap(review.copy(id = id))).await()
        recalculateRating(review.workerId)
    }

    suspend fun setVerified(workerId: String, verified: Boolean) {
        workers.document(workerId).update("isVerified", verified).await()
    }

    private suspend fun recalculateRating(workerId: String) {
        val docs = reviews.whereEqualTo("workerId", workerId).get().await()
        val ratings = docs.mapNotNull { (it.getLong("rating"))?.toInt() }
        val avg = if (ratings.isEmpty()) 0.0 else ratings.average()
        workers.document(workerId).update(
            mapOf(
                "averageRating" to avg,
                "reviewCount" to ratings.size,
                "updatedAt" to System.currentTimeMillis()
            )
        ).await()
    }
}
