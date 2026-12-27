package com.fernando.grokhelper.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.fernando.grokhelper.model.Conversation
import kotlinx.coroutines.flow.Flow


@Dao
interface ConversationDao {
    @Insert
    suspend fun insert(conversation: Conversation): Long   // returns new id

    @Query("SELECT * FROM conversations ORDER BY updatedAt DESC")
    fun getAllConversations(): Flow<List<Conversation>>

    @Query("SELECT * FROM conversations WHERE id = :id LIMIT 1")
    suspend fun getConversation(id: Long): Conversation?

    @Query("UPDATE conversations SET title = :title, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateTitleAndTimestamp(id: Long, title: String, updatedAt: Long)

    @Query("UPDATE conversations SET updatedAt = :updatedAt WHERE id = :id")
    suspend fun touch(id: Long, updatedAt: Long)

    @Query("DELETE FROM conversations")
    suspend fun clearAll()
}