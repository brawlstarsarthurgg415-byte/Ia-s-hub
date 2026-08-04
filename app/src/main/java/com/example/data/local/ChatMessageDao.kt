package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages WHERE aiId = :aiId AND userEmail = :userEmail ORDER BY timestamp ASC")
    fun getMessagesForAiAndUser(aiId: String, userEmail: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages WHERE isBookmarked = 1 AND userEmail = :userEmail ORDER BY timestamp DESC")
    fun getBookmarkedMessagesForUser(userEmail: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Query("UPDATE chat_messages SET feedback = :feedback WHERE id = :messageId")
    suspend fun updateFeedback(messageId: Long, feedback: Int)

    @Query("UPDATE chat_messages SET isBookmarked = :isBookmarked WHERE id = :messageId")
    suspend fun updateBookmark(messageId: Long, isBookmarked: Boolean)

    @Query("DELETE FROM chat_messages WHERE aiId = :aiId AND userEmail = :userEmail")
    suspend fun clearHistoryForAiAndUser(aiId: String, userEmail: String)

    @Query("DELETE FROM chat_messages WHERE userEmail = :userEmail")
    suspend fun clearAllUserHistory(userEmail: String)
}
