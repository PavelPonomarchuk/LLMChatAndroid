package ru.ponomarchuk.llmchat.data.storage

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import ru.ponomarchuk.llmchat.domain.model.Credentials

private val Context.credentialsDataStore by preferencesDataStore(name = "credentials")

/** Локальное защищённое хранение кредов поверх DataStore + Tink. */
class CredentialsLocalSource(
    private val context: Context,
    private val crypto: KeysetCrypto,
) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun read(): Credentials? = runCatching {
        val encoded = context.credentialsDataStore.data.first()[KEY_CREDENTIALS] ?: return null
        val encrypted = Base64.decode(encoded, Base64.NO_WRAP)
        val decrypted = crypto.decrypt(encrypted)
        json.decodeFromString<StoredCredentials>(decrypted.decodeToString()).toDomain()
    }.getOrNull()

    suspend fun write(credentials: Credentials) {
        val plainText = json.encodeToString(StoredCredentials.fromDomain(credentials)).encodeToByteArray()
        val encrypted = crypto.encrypt(plainText)
        val encoded = Base64.encodeToString(encrypted, Base64.NO_WRAP)
        context.credentialsDataStore.edit { preferences ->
            preferences[KEY_CREDENTIALS] = encoded
        }
    }

    suspend fun clear() {
        context.credentialsDataStore.edit { preferences ->
            preferences.remove(KEY_CREDENTIALS)
        }
    }

    private companion object {
        val KEY_CREDENTIALS = stringPreferencesKey("credentials")
    }
}

@Serializable
private data class StoredCredentials(
    val userId: Long,
    val token: String,
) {
    fun toDomain() = Credentials(userId = userId, token = token)

    companion object {
        fun fromDomain(credentials: Credentials) = StoredCredentials(
            userId = credentials.userId,
            token = credentials.token,
        )
    }
}
