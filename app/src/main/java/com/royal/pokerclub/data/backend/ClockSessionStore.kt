package com.royal.pokerclub.data.backend

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.edit
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class ClockSessionStore(context: Context) {
    private val preferences = context.getSharedPreferences("royal_clock_session", Context.MODE_PRIVATE)
    private val commandPreferences = context.getSharedPreferences("royal_clock_commands", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    fun read(): String? = runCatching {
        val encrypted = preferences.getString("token", null) ?: return null
        val expiresAt = preferences.getLong("expires_at", 0)
        if (expiresAt <= System.currentTimeMillis()) {
            clear()
            return null
        }
        val iv = Base64.decode(preferences.getString("iv", null), Base64.NO_WRAP)
        val ciphertext = Base64.decode(encrypted, Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, iv))
        String(cipher.doFinal(ciphertext), Charsets.UTF_8)
    }.getOrNull()

    fun save(token: String, expiresAtEpochMillis: Long) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val ciphertext = cipher.doFinal(token.toByteArray(Charsets.UTF_8))
        preferences.edit {
            putString("token", Base64.encodeToString(ciphertext, Base64.NO_WRAP))
            putString("iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            putLong("expires_at", expiresAtEpochMillis)
        }
    }

    fun clear() {
        preferences.edit { clear() }
    }

    fun pendingCommands(): List<PendingClockCommand> = runCatching {
        json.decodeFromString<List<PendingClockCommand>>(commandPreferences.getString("commands", "[]").orEmpty())
    }.getOrDefault(emptyList())

    fun enqueue(command: PendingClockCommand) {
        val commands = pendingCommands().filterNot { it.commandId == command.commandId } + command
        commandPreferences.edit { putString("commands", json.encodeToString(commands)) }
    }

    fun complete(commandId: String) {
        val commands = pendingCommands().filterNot { it.commandId == commandId }
        commandPreferences.edit { putString("commands", json.encodeToString(commands)) }
    }

    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private companion object {
        const val KEY_ALIAS = "royal_clock_admin_session"
    }
}

@Serializable
data class PendingClockCommand(val commandId: String, val command: String, val amountSeconds: Long)
