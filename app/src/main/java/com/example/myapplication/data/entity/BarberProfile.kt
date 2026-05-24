package com.example.myapplication.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "barber_profiles")
data class BarberProfile(
    @PrimaryKey val userId: Long,
    val description: String,
    val specialty: String,
    val rating: Float = 0f,
    val photoUri: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)
