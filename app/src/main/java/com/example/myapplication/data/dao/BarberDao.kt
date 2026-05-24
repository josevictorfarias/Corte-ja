package com.example.myapplication.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.entity.BarberProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface BarberDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: BarberProfile)

    @Query("SELECT * FROM barber_profiles WHERE userId = :userId")
    fun getProfileByUserId(userId: Long): Flow<BarberProfile?>

    @Query("SELECT * FROM barber_profiles")
    fun getAllProfiles(): Flow<List<BarberProfile>>
}
