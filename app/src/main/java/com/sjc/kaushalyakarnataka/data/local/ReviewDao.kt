package com.sjc.kaushalyakarnataka.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReviewDao {
    @Query("SELECT * FROM reviews WHERE workerId = :workerId ORDER BY createdAt DESC")
    fun observeForWorker(workerId: String): Flow<List<ReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(review: ReviewEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(reviews: List<ReviewEntity>)

    @Query("SELECT AVG(rating) FROM reviews WHERE workerId = :workerId")
    suspend fun averageRating(workerId: String): Double?

    @Query("SELECT COUNT(*) FROM reviews WHERE workerId = :workerId")
    suspend fun countForWorker(workerId: String): Int
}
