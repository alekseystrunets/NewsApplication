package com.example.newsapplication.core.security

import java.security.SecureRandom
import java.security.spec.KeySpec
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

interface PasswordHasher {
    fun hash(password: String): String
    fun verify(password: String, storedHash: String): Boolean
}

class Pbkdf2PasswordHasher(
    private val iterations: Int = DEFAULT_ITERATIONS,
    private val keyLength: Int = DEFAULT_KEY_LENGTH,
    private val saltBytes: Int = DEFAULT_SALT_BYTES
) : PasswordHasher {

    private val random = SecureRandom()

    override fun hash(password: String): String {
        val salt = ByteArray(saltBytes).also { random.nextBytes(it) }
        val hash = pbkdf2(password, salt)
        return "${salt.toHex()}$SEPARATOR${hash.toHex()}"
    }

    override fun verify(
        password: String,
        storedHash: String,
    ): Boolean {
        val parts = storedHash.split(SEPARATOR)
        if (parts.size != 2) return false
        val salt = parts[0].fromHex() ?: return false
        val expected = parts[1].fromHex() ?: return false
        val actual = pbkdf2(password, salt)
        return constantTimeEquals(
            expected,
            actual,
        )
    }

    private fun pbkdf2(
        password: String,
        salt: ByteArray,
    ): ByteArray {
        val spec: KeySpec = PBEKeySpec(password.toCharArray(), salt, iterations, keyLength)
        val factory = SecretKeyFactory.getInstance(ALGORITHM)
        return factory.generateSecret(spec).encoded
    }

    private fun constantTimeEquals(
        a: ByteArray,
        b: ByteArray,
    ): Boolean {
        if (a.size != b.size) return false
        var result = 0
        for (i in a.indices) {
            result = result or (a[i].toInt() xor b[i].toInt())
        }
        return result == 0
    }

    private fun ByteArray.toHex(): String = joinToString("") { HEX_FORMAT.format(it) }

    private fun String.fromHex(): ByteArray? {
        if (length % 2 != 0) return null
        return runCatching {
            chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        }.getOrNull()
    }

    private companion object {
        const val ALGORITHM = "PBKDF2WithHmacSHA256"
        const val HEX_FORMAT = "%02x"
        const val SEPARATOR = ":"
        const val DEFAULT_ITERATIONS = 120_000
        const val DEFAULT_KEY_LENGTH = 256
        const val DEFAULT_SALT_BYTES = 16
    }
}
