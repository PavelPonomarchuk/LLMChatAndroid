package ru.ponomarchuk.llmchat.di

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import ru.ponomarchuk.llmchat.data.repository.AuthRepositoryImpl
import ru.ponomarchuk.llmchat.data.repository.AuthStorageRepositoryImpl
import ru.ponomarchuk.llmchat.data.repository.ChatRepositoryImpl
import ru.ponomarchuk.llmchat.data.storage.CredentialsLocalSource
import ru.ponomarchuk.llmchat.data.storage.KeysetCrypto
import ru.ponomarchuk.llmchat.domain.repository.AuthRepository
import ru.ponomarchuk.llmchat.domain.repository.AuthStorageRepository
import ru.ponomarchuk.llmchat.domain.repository.ChatRepository
import javax.inject.Singleton

@Module
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindAuthStorageRepository(impl: AuthStorageRepositoryImpl): AuthStorageRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(impl: ChatRepositoryImpl): ChatRepository

    companion object {

        @Provides
        @Singleton
        fun provideKeysetCrypto(context: Context): KeysetCrypto = KeysetCrypto(context)

        @Provides
        @Singleton
        fun provideCredentialsLocalSource(context: Context, crypto: KeysetCrypto): CredentialsLocalSource =
            CredentialsLocalSource(context = context, crypto = crypto)
    }
}
