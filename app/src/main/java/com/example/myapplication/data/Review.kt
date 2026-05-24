package com.example.myapplication.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reviews")
data class Review(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val barberId: Long,
    val clientId: Long,
    val rating: Int, // 1 a 5 estrelas
    val comment: String,
    val timestamp: Long = System.currentTimeMillis()
)