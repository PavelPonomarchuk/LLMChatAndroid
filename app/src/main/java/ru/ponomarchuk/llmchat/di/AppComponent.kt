package ru.ponomarchuk.llmchat.di

import android.content.Context
import dagger.BindsInstance
import dagger.Component
import ru.ponomarchuk.llmchat.domain.repository.AuthRepository
import ru.ponomarchuk.llmchat.domain.repository.AuthStorageRepository
import ru.ponomarchuk.llmchat.domain.repository.ChatRepository
import javax.inject.Singleton

@Component(modules = [NetworkModule::class, DataModule::class])
@Singleton
interface AppComponent {

    fun authRepository(): AuthRepository

    fun authStorageRepository(): AuthStorageRepository

    fun chatRepository(): ChatRepository

    @Component.Factory
    interface Factory {
        fun create(@BindsInstance context: Context): AppComponent
    }
}
