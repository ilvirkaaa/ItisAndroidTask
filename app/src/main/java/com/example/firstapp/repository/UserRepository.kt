package com.example.firstapp.repository

import android.content.Context
import com.example.firstapp.data.local.AppDatabase
import com.example.firstapp.data.local.UserEntity
import java.util.Date

class UserRepository(context: Context) {
    private val userDao = AppDatabase.getDatabase(context).userDao()

    suspend fun registerUser(username: String, password: String, email: String): Boolean {
        val existingUser = userDao.getUserByUsername(username)
        return if (existingUser == null) {
            userDao.insertUser(UserEntity(username = username, password = password, email = email))
            true
        } else {
            false
        }
    }

    suspend fun loginUser(username: String, password: String): UserEntity? {
        val user = userDao.getUser(username, password)
        if (user != null && user.deletedAt != null) {
            val sevenDaysAgo = Date(System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000)
            if (user.deletedAt!!.before(sevenDaysAgo)) {
                userDao.updateUser(user.copy(deletedAt = null))
                return null
            }
            return user
        }
        return user
    }

    suspend fun deleteAccount(user: UserEntity) {
        userDao.updateUser(user.copy(deletedAt = Date()))
    }

    suspend fun restoreAccount(user: UserEntity) {
        userDao.updateUser(user.copy(deletedAt = null))
    }

    suspend fun permanentDelete(user: UserEntity) {
        userDao.updateUser(user.copy(deletedAt = Date(0)))
    }

    suspend fun getUserById(id: Long): UserEntity? = userDao.getUserById(id)


}