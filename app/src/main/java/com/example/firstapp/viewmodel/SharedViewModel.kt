package com.example.firstapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.firstapp.data.local.UserEntity
import com.example.firstapp.repository.UserRepository
import com.example.firstapp.utils.PreferencesHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SharedViewModel(application: Application) : AndroidViewModel(application) {
    private val userRepository = UserRepository(application)
    private val prefs = PreferencesHelper(application)

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    init {
        viewModelScope.launch {
            loadSession()
        }
    }

    private suspend fun loadSession() {
        val userId = prefs.getUserId()
        if (userId != -1L) {
            val user = userRepository.getUserById(userId)
            if (user != null && user.deletedAt == null) {
                _currentUser.value = user
            } else {
                prefs.clearUserId()
            }
        }
    }

    suspend fun register(username: String, password: String, email: String): Boolean {
        return userRepository.registerUser(username, password, email)
    }

    suspend fun login(username: String, password: String): UserEntity? {
        val user = userRepository.loginUser(username, password)
        if (user != null && user.deletedAt == null) {
            _currentUser.value = user
            prefs.saveUserId(user.id)
        }
        return user
    }

    suspend fun logout() {
        _currentUser.value = null
        prefs.clearUserId()
    }

    suspend fun deleteAccount() {
        _currentUser.value?.let {
            userRepository.deleteAccount(it)
            logout()
        }
    }

    suspend fun restoreAccount() {
        _currentUser.value?.let {
            userRepository.restoreAccount(it)
            prefs.saveUserId(it.id)
        }
    }

    suspend fun permanentDelete() {
        _currentUser.value?.let {
            userRepository.permanentDelete(it)
            logout()
        }
    }

    fun setCurrentUser(user: UserEntity) {
        _currentUser.value = user
    }
}