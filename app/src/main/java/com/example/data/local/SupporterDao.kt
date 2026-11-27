package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SupporterDao {
    @Query("SELECT * FROM supporter_messages ORDER BY createdAt DESC")
    fun getAllMessages(): Flow<List<SupporterMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: SupporterMessageEntity)

    @Query("DELETE FROM supporter_messages WHERE id = :id")
    suspend fun deleteMessageById(id: Int)
}
