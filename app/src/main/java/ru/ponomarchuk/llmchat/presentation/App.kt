package ru.ponomarchuk.llmchat.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import ru.ponomarchuk.llmchat.di.AppComponent
import ru.ponomarchuk.llmchat.domain.model.SessionStatus
import ru.ponomarchuk.llmchat.presentation.feature.auth.AuthScreen
import ru.ponomarchuk.llmchat.presentation.feature.auth.AuthViewModel
import ru.ponomarchuk.llmchat.presentation.feature.chat.ChatScreen
import ru.ponomarchuk.llmchat.presentation.feature.chat.ChatViewModel
import ru.ponomarchuk.llmchat.presentation.feature.chats.ChatsScreen
import ru.ponomarchuk.llmchat.presentation.feature.chats.ChatsViewModel
import ru.ponomarchuk.llmchat.presentation.feature.splash.SplashScreen
import ru.ponomarchuk.llmchat.presentation.feature.splash.SplashViewModel
import ru.ponomarchuk.llmchat.presentation.navigation.AuthRoute
import ru.ponomarchuk.llmchat.presentation.navigation.ChatRoute
import ru.ponomarchuk.llmchat.presentation.navigation.ChatsRoute
import ru.ponomarchuk.llmchat.presentation.navigation.SplashRoute

@Composable
fun App(
    component: AppComponent,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
) {
    val navController = rememberNavController()
    val session by component.authStorageRepository().sessionStatus.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()

    LaunchedEffect(session, backStackEntry) {
        val destination = backStackEntry?.destination ?: return@LaunchedEffect
        val onSplash = destination.hasRoute<SplashRoute>()
        val onAuth = destination.hasRoute<AuthRoute>()
        when {
            session == SessionStatus.Unauthorized && !onAuth && !onSplash -> {
                navController.navigate(AuthRoute) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            }
            session == SessionStatus.Authorized && onAuth -> {
                navController.navigate(ChatsRoute) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = SplashRoute,
        modifier = modifier,
    ) {
        composable<SplashRoute> {
            val viewModel: SplashViewModel = viewModel {
                SplashViewModel(component.authStorageRepository())
            }
            val state by viewModel.state.collectAsStateWithLifecycle()
            SplashScreen(
                state = state,
                onFinished = { isAuthorized ->
                    val route = if (isAuthorized) ChatsRoute else AuthRoute
                    navController.navigate(route) {
                        popUpTo<SplashRoute> { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable<AuthRoute> {
            val viewModel: AuthViewModel = viewModel {
                AuthViewModel(
                    authRepository = component.authRepository(),
                    authStorageRepository = component.authStorageRepository(),
                )
            }
            val state by viewModel.state.collectAsStateWithLifecycle()
            AuthScreen(
                state = state,
                onLoginChange = viewModel::onLoginChange,
                onPasswordChange = viewModel::onPasswordChange,
                onLogin = viewModel::onLogin,
                onRegister = viewModel::onRegister,
                onRetry = viewModel::onRetry,
            )
        }

        composable<ChatsRoute> {
            val viewModel: ChatsViewModel = viewModel {
                ChatsViewModel(
                    chatRepository = component.chatRepository(),
                    authStorageRepository = component.authStorageRepository(),
                )
            }
            val state by viewModel.state.collectAsStateWithLifecycle()
            val logoutDialogVisible by viewModel.logoutDialogVisible.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) { viewModel.load() }
            ChatsScreen(
                state = state,
                logoutDialogVisible = logoutDialogVisible,
                onChatClick = { id, title -> navController.navigate(ChatRoute(chatId = id, title = title)) },
                onNewChatClick = { navController.navigate(ChatRoute(chatId = null, title = null)) },
                onRetry = viewModel::retry,
                onLogoutClick = viewModel::onLogoutClick,
                onLogoutDismiss = viewModel::onLogoutDismiss,
                onLogoutConfirm = viewModel::onLogoutConfirm,
            )
        }

        composable<ChatRoute> { entry ->
            val route = entry.toRoute<ChatRoute>()
            val viewModel: ChatViewModel = viewModel(key = "chat-${route.chatId ?: "new"}") {
                ChatViewModel(
                    chatId = route.chatId,
                    title = route.title,
                    chatRepository = component.chatRepository(),
                    authStorageRepository = component.authStorageRepository(),
                )
            }
            val state by viewModel.state.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) { viewModel.load() }
            ChatScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onInputChange = viewModel::onInputChange,
                onSend = viewModel::onSend,
                onRetry = viewModel::retry,
            )
        }
    }
}
