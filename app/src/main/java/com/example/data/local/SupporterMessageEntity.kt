package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "supporter_messages")
data class SupporterMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val supporterName: String,
    val message: String,
    val amountEgp: Int,
    val paymentMethod: String,
    val createdAt: Long = System.currentTimeMillis(),
)
