package ru.ponomarchuk.llmchat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import ru.ponomarchuk.llmchat.presentation.App
import ru.ponomarchuk.llmchat.presentation.theme.LLMChatTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val component = (application as LLMChatApplication).appComponent
        setContent {
            LLMChatTheme {
                App(component = component)
            }
        }
    }
}
