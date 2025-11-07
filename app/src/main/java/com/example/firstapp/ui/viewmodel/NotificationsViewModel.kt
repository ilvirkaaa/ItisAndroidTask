package com.example.firstapp.ui.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

enum class NotificationImportance {
    LOW, MEDIUM, HIGH, MAX
}

class NotificationsViewModel : ViewModel() {

    val notificationTitle = mutableStateOf("")
    val notificationText = mutableStateOf("")
    val expandLongText = mutableStateOf(false)
    val replyActionEnabled = mutableStateOf(false)
    val openMainOnClick = mutableStateOf(false)
    val selectedPriority = mutableStateOf(NotificationImportance.MEDIUM)

    val userMessages = mutableStateListOf<String>()

    private val notificationsMap = mutableMapOf<Int, String>()

    fun addUserMessage(message: String) {
        if (message.isNotBlank()) {
            userMessages.add(message)
        }
    }

    fun saveNotification(id: Int, text: String) {
        notificationsMap[id] = text
    }

    fun getNotificationText(id: Int): String? {
        return notificationsMap[id]
    }

    fun updateNotificationText(id: Int, newText: String): Boolean {
        return if (notificationsMap.containsKey(id)) {
            notificationsMap[id] = newText
            true
        } else {
            false
        }
    }

    fun clearNotifications() {
        notificationsMap.clear()
    }
}
