package com.example.firstapp.notification

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.example.firstapp.AppConstants

object MessageManager {
    private const val PREFS_NAME = AppConstants.PREFS_NAME
    private const val KEY_MESSAGES = AppConstants.KEY_MESSAGES

    val messagesLiveData = MutableLiveData<Set<String>>()

    fun saveMessage(context: Context, message: String) {
        val sharedPrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existingMessages = sharedPrefs.getStringSet(KEY_MESSAGES, mutableSetOf()) ?: mutableSetOf()
        val updatedMessages = existingMessages.toMutableSet()
        updatedMessages.add(message)

        sharedPrefs.edit().putStringSet(KEY_MESSAGES, updatedMessages).apply()
        messagesLiveData.postValue(updatedMessages)
    }

    fun getMessages(context: Context): Set<String> {
        val sharedPrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return sharedPrefs.getStringSet(KEY_MESSAGES, setOf()) ?: setOf()
    }

    fun clearMessages(context: Context) {
        val sharedPrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        sharedPrefs.edit().remove(KEY_MESSAGES).apply()
        messagesLiveData.postValue(setOf())
    }
}