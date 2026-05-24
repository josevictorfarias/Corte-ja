package com.example.myapplication.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientId: Long,
    val barberId: Long,
    val dateMillis: Long,
    val timeSlot: String,
    val totalPrice: Double,
    val status: String, // "PENDING", "ACCEPTED", etc.
    val isAtHome: Boolean = false,
    val clientAddress: String = "",
    // Campos de seleção múltipla
    val hasHaircut: Boolean = false,
    val hasBeard: Boolean = false,
    val hasEyebrow: Boolean = false
)