package com.centi.app.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore as AndroidKeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Keeps the API key encrypted on the device. The AES key lives in the Android Keystore
 * (it never leaves secure storage), and only the encrypted text is written to disk.
 */
class KeyStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("centi", Context.MODE_PRIVATE)

    init {
        migrateLegacyKey()
    }

    val apiKey: String
        get() {
            val stored = prefs.getString(KEY_ENCRYPTED, null) ?: return ""
            return try {
                SecretBox.decrypt(stored)
            } catch (e: Exception) {
                ""
            }
        }

    /** Returns false if the key couldn't be stored securely. Never falls back to plain text. */
    fun save(key: String): Boolean {
        val clean = key.trim()
        if (clean.isEmpty()) {
            clear()
            return true
        }
        return try {
            prefs.edit().putString(KEY_ENCRYPTED, SecretBox.encrypt(clean)).apply()
            true
        } catch (e: Exception) {
            false
        }
    }

    fun clear() {
        prefs.edit().remove(KEY_ENCRYPTED).remove(KEY_LEGACY).apply()
    }

    /** Version 0.1 stored the key as plain text. Encrypt it once and delete the old copy. */
    private fun migrateLegacyKey() {
        val legacy = prefs.getString(KEY_LEGACY, null) ?: return
        if (legacy.isNotBlank() && save(legacy)) {
            prefs.edit().remove(KEY_LEGACY).apply()
        } else if (legacy.isBlank()) {
            prefs.edit().remove(KEY_LEGACY).apply()
        }
    }

    private object SecretBox {
        private const val ALIAS = "centi_api_key"
        private const val TRANSFORM = "AES/GCM/NoPadding"
        private const val IV_BYTES = 12

        private fun secretKey(): SecretKey {
            val store = AndroidKeyStore.getInstance("AndroidKeyStore")
            store.load(null)
            val existing = store.getKey(ALIAS, null)
            if (existing is SecretKey) return existing

            val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            generator.init(
                KeyGenParameterSpec.Builder(
                    ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
            )
            return generator.generateKey()
        }

        fun encrypt(plain: String): String {
            val cipher = Cipher.getInstance(TRANSFORM)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey())
            val sealed = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
            return Base64.encodeToString(cipher.iv + sealed, Base64.NO_WRAP)
        }

        fun decrypt(encoded: String): String {
            val raw = Base64.decode(encoded, Base64.NO_WRAP)
            val iv = raw.copyOfRange(0, IV_BYTES)
            val sealed = raw.copyOfRange(IV_BYTES, raw.size)
            val cipher = Cipher.getInstance(TRANSFORM)
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
            return String(cipher.doFinal(sealed), Charsets.UTF_8)
        }
    }

    private companion object {
        const val KEY_ENCRYPTED = "gemini_key_encrypted"
        const val KEY_LEGACY = "gemini_api_key"
    }
}
