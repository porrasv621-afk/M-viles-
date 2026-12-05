package com.example.crudapp.data.repository

import com.example.crudapp.data.local.dao.UserDao
import com.example.crudapp.data.local.entity.UserEntity
import com.example.crudapp.security.PasswordHasher

class UserRepository(private val userDao: UserDao) {

    suspend fun insertUser(user: UserEntity) {
        userDao.insert(user)
    }

    suspend fun findByEmail(email: String): UserEntity? {
        return userDao.findByEmail(email)
    }

    suspend fun authenticate(
        email: String,
        password: String
    ): UserEntity? {

        val user = userDao.findByEmail(email)
            ?: return null

        if (!user.isActive) {
            return null
        }

        val passwordIsValid = PasswordHasher.verify(
            password,
            user.passwordHash
        )

        return if (passwordIsValid) user else null
    }
}
