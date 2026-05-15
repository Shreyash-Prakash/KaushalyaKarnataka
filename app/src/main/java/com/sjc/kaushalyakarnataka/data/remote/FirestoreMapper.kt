package com.sjc.kaushalyakarnataka.data.remote

import com.google.firebase.firestore.DocumentSnapshot
import com.sjc.kaushalyakarnataka.data.model.Review
import com.sjc.kaushalyakarnataka.data.model.ServiceCard
import com.sjc.kaushalyakarnataka.data.model.TradeCategory
import com.sjc.kaushalyakarnataka.data.model.WorkerProfile

object FirestoreMapper {
    fun workerFrom(doc: DocumentSnapshot): WorkerProfile? {
        if (!doc.exists()) return null
        val services = (doc.get("serviceCards") as? List<Map<String, Any>>)?.map {
            ServiceCard(
                id = it["id"] as? String ?: "",
                title = it["title"] as? String ?: "",
                priceLabel = it["priceLabel"] as? String ?: ""
            )
        } ?: emptyList()
        return WorkerProfile(
            id = doc.id,
            name = doc.getString("name") ?: "",
            trade = TradeCategory.fromString(doc.getString("trade") ?: ""),
            location = doc.getString("location") ?: "",
            phone = doc.getString("phone") ?: "",
            photoUri = doc.getString("photoUri") ?: "",
            bio = doc.getString("bio") ?: "",
            genAiBio = doc.getString("genAiBio") ?: "",
            serviceCards = services,
            portfolioPhotos = (doc.get("portfolioPhotos") as? List<String>) ?: emptyList(),
            isVerified = doc.getBoolean("isVerified") ?: false,
            averageRating = doc.getDouble("averageRating") ?: 0.0,
            reviewCount = (doc.getLong("reviewCount") ?: 0L).toInt(),
            ownerUid = doc.getString("ownerUid") ?: "",
            updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis()
        )
    }

    fun workerToMap(profile: WorkerProfile): Map<String, Any?> = mapOf(
        "name" to profile.name,
        "trade" to profile.trade.name,
        "location" to profile.location,
        "phone" to profile.phone,
        "photoUri" to profile.photoUri,
        "bio" to profile.bio,
        "genAiBio" to profile.genAiBio,
        "serviceCards" to profile.serviceCards.map {
            mapOf("id" to it.id, "title" to it.title, "priceLabel" to it.priceLabel)
        },
        "portfolioPhotos" to profile.portfolioPhotos,
        "isVerified" to profile.isVerified,
        "averageRating" to profile.averageRating,
        "reviewCount" to profile.reviewCount,
        "ownerUid" to profile.ownerUid,
        "updatedAt" to profile.updatedAt
    )

    fun reviewFrom(doc: DocumentSnapshot): Review? {
        if (!doc.exists()) return null
        return Review(
            id = doc.id,
            workerId = doc.getString("workerId") ?: "",
            customerName = doc.getString("customerName") ?: "Resident",
            rating = (doc.getLong("rating") ?: 5L).toInt(),
            comment = doc.getString("comment") ?: "",
            createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
        )
    }

    fun reviewToMap(review: Review): Map<String, Any?> = mapOf(
        "workerId" to review.workerId,
        "customerName" to review.customerName,
        "rating" to review.rating,
        "comment" to review.comment,
        "createdAt" to review.createdAt
    )
}
