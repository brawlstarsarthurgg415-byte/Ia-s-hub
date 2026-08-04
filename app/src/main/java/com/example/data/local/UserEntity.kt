package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val name: String,
    val avatarInitials: String,
    val avatarColorHex: Long = 0xFF6750A4,
    val isCurrentSession: Boolean = false,
    val preferredAiId: String = "gemini-3.5-flash",
    val themePreference: String = "LIGHT" // "LIGHT", "DARK", "SYSTEM"
)
