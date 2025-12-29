package dev.usardor.spring_boot_crash_course.database.security

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component

@Component
class HashEncoder {
    private val bcrypt = BCryptPasswordEncoder()

    fun encode(password: String): String = bcrypt.encode(password)!!
    fun matches(raw: String, hashed: String): Boolean = bcrypt.matches(raw, hashed)
}