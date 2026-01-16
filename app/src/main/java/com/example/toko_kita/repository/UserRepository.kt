package com.example.toko_kita.repository

import com.example.toko_kita.data.dao.UserDao
import com.example.toko_kita.data.entity.UserEntity
import com.example.toko_kita.util.PasswordHasher

class UserRepository(private val userDao: UserDao) {

    suspend fun ensureDefaultOwner() {
        val exists = userDao.findByUsername("owner")
        if (exists == null) {
            userDao.insert(
                UserEntity(
                    name = "Owner",
                    username = "owner",
                    passwordHash = PasswordHasher.hash("owner123"),
                    role = "OWNER",
                    isActive = true
                )
            )
        }
    }

    suspend fun login(username: String, rawPassword: String): UserEntity? {
        val user = userDao.findByUsername(username) ?: return null
        if (!user.isActive) return null
        return if (PasswordHasher.verify(rawPassword, user.passwordHash)) user else null
    }
}
