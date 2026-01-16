package com.example.toko_kita.util

import java.security.MessageDigest
import java.util.Base64

object PasswordHasher {
    // salt sederhana untuk tugas (nanti bisa dibuat per-user)
    private const val SALT = "TOKO_KITA_SALT_V1"

    fun hash(rawPassword: String): String {
        val bytes = (rawPassword + SALT).toByteArray(Charsets.UTF_8)
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return Base64.getEncoder().encodeToString(digest)
    }

    fun verify(rawPassword: String, passwordHash: String): Boolean {
        return hash(rawPassword) == passwordHash
    }
}
