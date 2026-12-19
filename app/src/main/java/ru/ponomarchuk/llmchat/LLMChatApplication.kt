package ru.ponomarchuk.llmchat

import android.app.Application
import ru.ponomarchuk.llmchat.di.AppComponent
import ru.ponomarchuk.llmchat.di.DaggerAppComponent

class LLMChatApplication : Application() {

    val appComponent: AppComponent by lazy {
        DaggerAppComponent.factory().create(this)
    }
}
