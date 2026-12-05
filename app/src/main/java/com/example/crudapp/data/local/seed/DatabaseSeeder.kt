package com.example.crudapp.data.local.seed

import com.example.crudapp.data.local.entity.UserEntity
import com.example.crudapp.data.local.entity.UserRole
import com.example.crudapp.data.repository.UserRepository
import com.example.crudapp.security.PasswordHasher

object DatabaseSeeder {

    suspend fun seedInitialData(userRepository: UserRepository) {

        seedUser(
            userRepository = userRepository,
            name = "Administrador",
            email = "admin@crud.com",
            password = "Admin2026*",
            role = UserRole.ADMIN
        )

        seedUser(
            userRepository = userRepository,
            name = "Usuario Demo",
            email = "usuario@crud.com",
            password = "Usuario2026*",
            role = UserRole.USUARIO
        )
    }

    // Solo inserta el usuario si todavía no existe (evita duplicados al reabrir la app)
    private suspend fun seedUser(
        userRepository: UserRepository,
        name: String,
        email: String,
        password: String,
        role: UserRole
    ) {
        if (userRepository.findByEmail(email) != null) return

        userRepository.insertUser(
            UserEntity(
                name = name,
                email = email,
                passwordHash = PasswordHasher.hash(password),
                role = role
            )
        )
    }
}
