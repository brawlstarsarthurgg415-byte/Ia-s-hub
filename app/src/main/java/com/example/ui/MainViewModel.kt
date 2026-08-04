package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiRepository
import com.example.data.local.AppDatabase
import com.example.data.local.ChatMessageEntity
import com.example.data.local.UserEntity
import com.example.model.AiCategory
import com.example.model.AiPersona
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    CATALOG,
    SAVED_CONVERSATIONS,
    PROFILE
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = AiRepository(db.chatMessageDao(), db.userDao())

    val personas = repository.availablePersonas

    val currentUser: StateFlow<UserEntity?> = repository.getCurrentUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _currentTab = MutableStateFlow(AppTab.CATALOG)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _selectedCategory = MutableStateFlow(AiCategory.ALL)
    val selectedCategory: StateFlow<AiCategory> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedPersona = MutableStateFlow<AiPersona?>(null)
    val selectedPersona: StateFlow<AiPersona?> = _selectedPersona.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessageEntity>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessageEntity>> = _chatMessages.asStateFlow()

    private val _bookmarkedMessages = MutableStateFlow<List<ChatMessageEntity>>(emptyList())
    val bookmarkedMessages: StateFlow<List<ChatMessageEntity>> = _bookmarkedMessages.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _customInstruction = MutableStateFlow<String?>(null)
    val customInstruction: StateFlow<String?> = _customInstruction.asStateFlow()

    private val _customTemperature = MutableStateFlow<Float?>(null)
    val customTemperature: StateFlow<Float?> = _customTemperature.asStateFlow()

    init {
        // Observe currentUser to load their chat messages & saved bookmarks
        viewModelScope.launch {
            currentUser.collectLatest { user ->
                val email = user?.email ?: "guest@aihub.app"
                _selectedPersona.value?.let { persona ->
                    observeChatMessages(persona.id, email)
                }
                observeBookmarkedMessages(email)
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun selectCategory(category: AiCategory) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectPersona(persona: AiPersona?) {
        _selectedPersona.value = persona
        _customInstruction.value = persona?.systemInstruction
        _customTemperature.value = persona?.temperature
        if (persona != null) {
            val userEmail = currentUser.value?.email ?: "guest@aihub.app"
            observeChatMessages(persona.id, userEmail)
        }
    }

    private fun observeChatMessages(aiId: String, email: String) {
        viewModelScope.launch {
            repository.getChatMessages(aiId, email).collectLatest { messages ->
                _chatMessages.value = messages
            }
        }
    }

    private fun observeBookmarkedMessages(email: String) {
        viewModelScope.launch {
            repository.getBookmarkedMessages(email).collectLatest { bookmarks ->
                _bookmarkedMessages.value = bookmarks
            }
        }
    }

    fun sendMessage(text: String) {
        val currentPersona = _selectedPersona.value ?: return
        if (text.isBlank() || _isGenerating.value) return

        val userEmail = currentUser.value?.email ?: "guest@aihub.app"

        viewModelScope.launch {
            _isGenerating.value = true
            repository.sendMessage(
                persona = currentPersona,
                userText = text.trim(),
                userEmail = userEmail,
                customInstruction = _customInstruction.value,
                customTemperature = _customTemperature.value
            )
            _isGenerating.value = false
        }
    }

    fun setFeedback(messageId: Long, feedback: Int) {
        viewModelScope.launch {
            repository.updateFeedback(messageId, feedback)
        }
    }

    fun toggleBookmark(messageId: Long, currentIsBookmarked: Boolean) {
        viewModelScope.launch {
            repository.toggleBookmark(messageId, currentIsBookmarked)
        }
    }

    fun clearChatHistory() {
        val currentPersona = _selectedPersona.value ?: return
        val userEmail = currentUser.value?.email ?: "guest@aihub.app"
        viewModelScope.launch {
            repository.clearHistory(currentPersona.id, userEmail)
        }
    }

    fun updateSettings(instruction: String, temp: Float) {
        _customInstruction.value = instruction
        _customTemperature.value = temp
    }

    // Account functions
    fun loginOrRegister(email: String, name: String) {
        viewModelScope.launch {
            repository.registerOrLoginUser(email, name)
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logoutCurrentUser()
        }
    }
}
