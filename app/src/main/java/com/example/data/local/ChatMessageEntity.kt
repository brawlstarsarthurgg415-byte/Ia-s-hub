package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val aiId: String,
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val isError: Boolean = false,
    val feedback: Int = 0, // 0 = None, 1 = Liked (👍), -1 = Disliked (👎)
    val isBookmarked: Boolean = false,
    val userEmail: String = "guest@aihub.app"
)
