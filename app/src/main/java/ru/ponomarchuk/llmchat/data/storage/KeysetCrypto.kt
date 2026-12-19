package ru.ponomarchuk.llmchat.data.storage

import android.content.Context
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager

/**
 * Шифрование кредов: AES-256-GCM, ключ keyset хранится в SharedPreferences,
 * мастер-ключ — в Android Keystore.
 */
class KeysetCrypto(context: Context) {

    private val aead: Aead by lazy {
        AeadConfig.register()
        AndroidKeysetManager.Builder()
            .withSharedPref(context, KEYSET_NAME, KEYSET_PREF_FILE)
            .withKeyTemplate(KeyTemplates.get(AES_GCM_TEMPLATE))
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
            .getPrimitive(Aead::class.java)
    }

    fun encrypt(plainText: ByteArray): ByteArray = aead.encrypt(plainText, ASSOCIATED_DATA)

    fun decrypt(cipherText: ByteArray): ByteArray = aead.decrypt(cipherText, ASSOCIATED_DATA)

    private companion object {
        const val KEYSET_PREF_FILE = "llm_chat_keyset"
        const val KEYSET_NAME = "llm_chat_credentials_keyset"
        const val AES_GCM_TEMPLATE = "AES256_GCM"
        const val MASTER_KEY_URI = "android-keystore://llm_chat_master_key"
        val ASSOCIATED_DATA = "llm_chat_credentials".toByteArray()
    }
}
