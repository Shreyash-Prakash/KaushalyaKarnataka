package com.sjc.kaushalyakarnataka.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sjc.kaushalyakarnataka.data.model.Review

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey val id: String,
    val workerId: String,
    val customerName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long
) {
    fun toDomain() = Review(id, workerId, customerName, rating, comment, createdAt)

    companion object {
        fun from(review: Review) = ReviewEntity(
            id = review.id,
            workerId = review.workerId,
            customerName = review.customerName,
            rating = review.rating,
            comment = review.comment,
            createdAt = review.createdAt
        )
    }
}
