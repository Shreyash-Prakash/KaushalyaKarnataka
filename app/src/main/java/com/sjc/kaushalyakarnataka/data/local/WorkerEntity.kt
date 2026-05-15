package com.sjc.kaushalyakarnataka.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sjc.kaushalyakarnataka.data.model.ServiceCard
import com.sjc.kaushalyakarnataka.data.model.TradeCategory
import com.sjc.kaushalyakarnataka.data.model.WorkerProfile

@Entity(tableName = "workers")
data class WorkerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val trade: String,
    val location: String,
    val phone: String,
    val photoUri: String,
    val bio: String,
    val genAiBio: String,
    val serviceCards: List<ServiceCard>,
    val portfolioPhotos: List<String>,
    val isVerified: Boolean,
    val averageRating: Double,
    val reviewCount: Int,
    val ownerUid: String,
    val updatedAt: Long
) {
    fun toDomain(): WorkerProfile = WorkerProfile(
        id = id,
        name = name,
        trade = TradeCategory.fromString(trade),
        location = location,
        phone = phone,
        photoUri = photoUri,
        bio = bio,
        genAiBio = genAiBio,
        serviceCards = serviceCards,
        portfolioPhotos = portfolioPhotos,
        isVerified = isVerified,
        averageRating = averageRating,
        reviewCount = reviewCount,
        ownerUid = ownerUid,
        updatedAt = updatedAt
    )

    companion object {
        fun from(profile: WorkerProfile) = WorkerEntity(
            id = profile.id,
            name = profile.name,
            trade = profile.trade.name,
            location = profile.location,
            phone = profile.phone,
            photoUri = profile.photoUri,
            bio = profile.bio,
            genAiBio = profile.genAiBio,
            serviceCards = profile.serviceCards,
            portfolioPhotos = profile.portfolioPhotos,
            isVerified = profile.isVerified,
            averageRating = profile.averageRating,
            reviewCount = profile.reviewCount,
            ownerUid = profile.ownerUid,
            updatedAt = profile.updatedAt
        )
    }
}
