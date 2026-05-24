package com.example.myapplication.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.myapplication.data.entity.Appointment
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {
    @Insert
    suspend fun insertAppointment(appointment: Appointment)

    @Query("SELECT * FROM appointments WHERE clientId = :clientId")
    fun getAppointmentsForClient(clientId: Long): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments WHERE barberId = :barberId")
    fun getAppointmentsForBarber(barberId: Long): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments WHERE barberId = :barberId AND dateMillis = :dateMillis AND timeSlot = :timeSlot AND status != 'CANCELLED'")
    suspend fun checkConflict(barberId: Long, dateMillis: Long, timeSlot: String): Appointment?

    @Update
    suspend fun updateAppointment(appointment: Appointment)
}
