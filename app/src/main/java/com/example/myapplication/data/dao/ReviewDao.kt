package com.example.myapplication.data.dao

import androidx.room.*
import com.example.myapplication.data.entity.Review
import kotlinx.coroutines.flow.Flow

@Dao // Essa anotação avisa ao Room que isso é um DAO
interface ReviewDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: Review)

    @Query("SELECT * FROM reviews WHERE barberId = :barberId")
    fun getReviewsForBarber(barberId: Long): Flow<List<Review>>

    @Query("SELECT AVG(rating) FROM reviews WHERE barberId = :barberId")
    fun getAverageRating(barberId: Long): Flow<Double?>
}