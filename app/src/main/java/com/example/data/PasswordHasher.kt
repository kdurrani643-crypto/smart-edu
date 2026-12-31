package com.example.data

import android.os.Build
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Performs salted PBKDF2 password hashing and constant-time verification.
 * Uses PBKDF2WithHmacSHA256 on API 26+ with explicit algorithm tagging and
 * graceful PBKDF2WithHmacSHA1 compatibility on API 24-25.
 */
object PasswordHasher {
    private const val SALT_BYTES = 16
    private const val KEY_LENGTH_BITS = 256
    private const val ITERATIONS = 100_000
    private const val ALG_SHA256 = "PBKDF2WithHmacSHA256"
    private const val ALG_SHA1 = "PBKDF2WithHmacSHA1"

    private val random = SecureRandom()

    fun generateSalt(): String {
        val salt = ByteArray(SALT_BYTES)
        random.nextBytes(salt)
        return encodeBase64(salt)
    }

    fun hashPassword(password: String, saltBase64: String): String {
        val algorithm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ALG_SHA256 else ALG_SHA1
        val derived = deriveKey(password, saltBase64, algorithm, ITERATIONS)
        return "$algorithm$$ITERATIONS$${encodeBase64(derived)}"
    }

    fun verifyPassword(password: String, saltBase64: String, storedHash: String): Boolean {
        val parts = storedHash.split('$')
        if (parts.size != 3) return false
        val algorithm = parts[0]
        if (algorithm != ALG_SHA256 && algorithm != ALG_SHA1) return false
        val iterations = parts[1].toIntOrNull() ?: return false
        if (iterations < 1_000 || iterations > 500_000) return false
        val expected = decodeBase64(parts[2]) ?: return false
        val actual = deriveKey(password, saltBase64, algorithm, iterations)
        return MessageDigest.isEqual(expected, actual)
    }

    private fun deriveKey(
        password: String,
        saltBase64: String,
        algorithm: String,
        iterations: Int
    ): ByteArray {
        val salt = decodeBase64(saltBase64) ?: ByteArray(0)
        val chars = password.toCharArray()
        return try {
            val spec = PBEKeySpec(chars, salt, iterations, KEY_LENGTH_BITS)
            val factory = SecretKeyFactory.getInstance(algorithm)
            factory.generateSecret(spec).encoded
        } finally {
            chars.fill('\u0000')
        }
    }

    private fun encodeBase64(bytes: ByteArray): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Base64.getEncoder().encodeToString(bytes)
        } else {
            android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
        }

    private fun decodeBase64(value: String): ByteArray? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Base64.getDecoder().decode(value)
        } else {
            android.util.Base64.decode(value, android.util.Base64.NO_WRAP)
        }
    } catch (_: IllegalArgumentException) {
        null
    }
}
