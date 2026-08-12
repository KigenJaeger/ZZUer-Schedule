package com.kigenjaeger.zzuer.schedule.data.repository

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.URI
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Serializable
data class SavedLoginCredential(
    val origin: String,
    val usernameField: String,
    val username: String,
    val passwordField: String,
    val password: String
)

/**
 * Keeps the user's opt-in teaching-system login details in encrypted local storage.
 * Credentials are only returned for the exact HTTPS origin that saved them.
 */
@Singleton
class LoginCredentialRepository @Inject constructor(
    @Named("LoginCredentials") private val dataStore: DataStore<Preferences>
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val credentialMutex = Mutex()

    val hasSavedCredentials: Flow<Boolean> = dataStore.data.map { preferences ->
        !preferences[ENCRYPTED_DATA].isNullOrBlank() && !preferences[CRYPTO_IV].isNullOrBlank()
    }

    suspend fun save(
        credential: SavedLoginCredential,
        canPersist: () -> Boolean = { true }
    ): Boolean {
        val normalizedOrigin = normalizeHttpsOrigin(credential.origin) ?: return false
        if (credential.username.isBlank() || credential.password.isBlank()) return false

        val encrypted = encrypt(
            json.encodeToString(credential.copy(origin = normalizedOrigin))
        ) ?: return false

        return credentialMutex.withLock {
            if (!canPersist()) return@withLock false
            dataStore.edit { preferences ->
                preferences[ENCRYPTED_DATA] = encrypted.data
                preferences[CRYPTO_IV] = encrypted.iv
            }
            true
        }
    }

    suspend fun getForUrl(url: String): SavedLoginCredential? {
        val origin = normalizeHttpsOrigin(url) ?: return null
        val preferences = dataStore.data.firstOrNull() ?: return null
        val encryptedData = preferences[ENCRYPTED_DATA] ?: return null
        val iv = preferences[CRYPTO_IV] ?: return null
        val credential = decrypt(encryptedData, iv)
            ?.let { runCatching { json.decodeFromString<SavedLoginCredential>(it) }.getOrNull() }
            ?: return null
        return credential.takeIf { it.origin == origin }
    }

    suspend fun clear() {
        credentialMutex.withLock {
            dataStore.edit { preferences ->
                preferences.remove(ENCRYPTED_DATA)
                preferences.remove(CRYPTO_IV)
            }
        }
    }

    private fun normalizeHttpsOrigin(url: String): String? = runCatching {
        val uri = URI(url)
        if (!uri.scheme.equals("https", ignoreCase = true) || uri.host.isNullOrBlank()) return null
        URI("https", null, uri.host.lowercase(), uri.port, null, null, null).toString().removeSuffix("/")
    }.getOrNull()

    private fun encrypt(value: String): EncryptedValue? = runCatching {
        val cipher = Cipher.getInstance(TRANSFORMATION).apply {
            init(Cipher.ENCRYPT_MODE, getSecretKey())
        }
        EncryptedValue(
            data = Base64.encodeToString(cipher.doFinal(value.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP),
            iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        )
    }.getOrNull()

    private fun decrypt(data: String, iv: String): String? = runCatching {
        val cipher = Cipher.getInstance(TRANSFORMATION).apply {
            init(
                Cipher.DECRYPT_MODE,
                getSecretKey(),
                GCMParameterSpec(128, Base64.decode(iv, Base64.NO_WRAP))
            )
        }
        String(cipher.doFinal(Base64.decode(data, Base64.NO_WRAP)), Charsets.UTF_8)
    }.getOrNull()

    private fun getSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE).run {
            init(
                KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .build()
            )
            generateKey()
        }
    }

    private data class EncryptedValue(val data: String, val iv: String)

    private companion object {
        val ENCRYPTED_DATA = stringPreferencesKey("encrypted_login")
        val CRYPTO_IV = stringPreferencesKey("login_crypto_iv")
        const val KEY_ALIAS = "ShiguangLoginCredentialKey"
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}
