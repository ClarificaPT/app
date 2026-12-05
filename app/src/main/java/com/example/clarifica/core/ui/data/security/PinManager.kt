package com.example.clarifica.core.ui.data.security

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PinManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("secure_pin_storage", Context.MODE_PRIVATE)

    companion object {
        private const val ITERATIONS = 50_000
        private const val KEY_LENGTH = 256
        private const val MAX_ATTEMPTS = 5
        private const val LOCKOUT_DURATION_MS = 30_000L // 30 seconds
    }

    suspend fun savePin(uid: String, pin: String) = withContext(Dispatchers.Default) {
        val saltBytes = ByteArray(16)
        SecureRandom().nextBytes(saltBytes)
        val salt = Base64.encodeToString(saltBytes, Base64.NO_WRAP)

        val hashBytes = pbkdf2(pin.toCharArray(), saltBytes, ITERATIONS, KEY_LENGTH)
        val hash = Base64.encodeToString(hashBytes, Base64.NO_WRAP)

        prefs.edit {
            putString("pin_hash_$uid", hash)
            putString("pin_salt_$uid", salt)
            putInt("failed_attempts_$uid", 0)
            putLong("lockout_until_$uid", 0L)
        }
    }

    suspend fun verifyPin(uid: String, pin: String): PinVerificationResult = withContext(Dispatchers.Default) {
        val lockoutUntil = prefs.getLong("lockout_until_$uid", 0L)
        val currentTime = System.currentTimeMillis()
        if (currentTime < lockoutUntil) {
            val remainingSecs = ((lockoutUntil - currentTime) / 1000).coerceAtLeast(1)
            return@withContext PinVerificationResult.LockedOut(remainingSecs)
        }

        val storedHash = prefs.getString("pin_hash_$uid", null) ?: return@withContext PinVerificationResult.NoPinFound
        val storedSalt = prefs.getString("pin_salt_$uid", null) ?: return@withContext PinVerificationResult.NoPinFound

        val saltBytes = Base64.decode(storedSalt, Base64.NO_WRAP)
        val inputHashBytes = pbkdf2(pin.toCharArray(), saltBytes, ITERATIONS, KEY_LENGTH)

        val storedHashBytes = Base64.decode(storedHash, Base64.NO_WRAP)

        val isValid = MessageDigest.isEqual(inputHashBytes, storedHashBytes)

        if (isValid) {
            prefs.edit {
                putInt("failed_attempts_$uid", 0)
                putLong("lockout_until_$uid", 0L)
            }
            PinVerificationResult.Success
        } else {
            val attempts = prefs.getInt("failed_attempts_$uid", 0) + 1
            if (attempts >= MAX_ATTEMPTS) {
                val lockoutTime = currentTime + LOCKOUT_DURATION_MS
                prefs.edit {
                    putInt("failed_attempts_$uid", attempts)
                    putLong("lockout_until_$uid", lockoutTime)
                }
                PinVerificationResult.LockedOut(LOCKOUT_DURATION_MS / 1000)
            } else {
                prefs.edit {
                    putInt("failed_attempts_$uid", attempts)
                }
                PinVerificationResult.InvalidPin(MAX_ATTEMPTS - attempts)
            }
        }
    }

    fun hasPin(uid: String): Boolean {
        return prefs.contains("pin_hash_$uid")
    }

    fun clearPin(uid: String) {
        prefs.edit {
            remove("pin_hash_$uid")
            remove("pin_salt_$uid")
            remove("failed_attempts_$uid")
            remove("lockout_until_$uid")
        }
    }

    private fun pbkdf2(password: CharArray, salt: ByteArray, iterations: Int, keyLength: Int): ByteArray {
        val spec = PBEKeySpec(password, salt, iterations, keyLength)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return factory.generateSecret(spec).encoded
    }
}

sealed class PinVerificationResult {
    object Success : PinVerificationResult()
    data class InvalidPin(val remainingAttempts: Int) : PinVerificationResult()
    data class LockedOut(val remainingSeconds: Long) : PinVerificationResult()
    object NoPinFound : PinVerificationResult()
}
