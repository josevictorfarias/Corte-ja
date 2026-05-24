package com.example.myapplication.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val email: String,
    val password: String,
    val phone: String,
    val role: String,      // "CLIENT" ou "BARBER"
    val address: String = "",
    val isMobile: Boolean = false,
    val profileImageUrl: String? = null
)