package com.kotlin_backend_app.sprint_boot_backend.security

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component

@Component
class HashEncoder {

    private val bcrypt = BCryptPasswordEncoder()

    fun encode(row: String): String = bcrypt.encode(row)

    fun matches(row: String, hashed: String): Boolean = bcrypt.matches(row, hashed)
}