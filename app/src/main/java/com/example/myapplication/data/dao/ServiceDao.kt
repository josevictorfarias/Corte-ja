package com.example.myapplication.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.entity.Service
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: Service)

    @Query("SELECT * FROM services WHERE barberId = :barberId")
    fun getServicesByBarber(barberId: Long): Flow<List<Service>>

    @Query("SELECT * FROM services WHERE id = :id")
    suspend fun getServiceById(id: Long): Service?
}
