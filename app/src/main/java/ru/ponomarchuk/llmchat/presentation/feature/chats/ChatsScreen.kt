package ru.ponomarchuk.llmchat.presentation.feature.chats

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.ponomarchuk.llmchat.R
import ru.ponomarchuk.llmchat.presentation.common.asString
import ru.ponomarchuk.llmchat.presentation.ds.LlmEmptyState
import ru.ponomarchuk.llmchat.presentation.ds.LlmErrorState
import ru.ponomarchuk.llmchat.presentation.ds.LlmLoader
import ru.ponomarchuk.llmchat.presentation.ds.LlmLogoutDialog
import ru.ponomarchuk.llmchat.presentation.ds.LlmPrimaryButton
import ru.ponomarchuk.llmchat.presentation.ds.LlmToolbar

@Composable
fun ChatsScreen(
    state: ChatsState,
    logoutDialogVisible: Boolean,
    onChatClick: (id: Long, title: String) -> Unit,
    onNewChatClick: () -> Unit,
    onRetry: () -> Unit,
    onLogoutClick: () -> Unit,
    onLogoutDismiss: () -> Unit,
    onLogoutConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            LlmToolbar(
                title = stringResource(R.string.app_name),
                actions = {
                    TextButton(onClick = onLogoutClick) {
                        Text(text = stringResource(R.string.chats_logout))
                    }
                },
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                LlmPrimaryButton(
                    text = stringResource(R.string.chats_new_chat),
                    onClick = onNewChatClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp),
                )
            }
        },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (state) {
            is ChatsState.Loading -> LlmLoader(modifier = contentModifier)
            is ChatsState.Error -> LlmErrorState(
                message = state.message.asString(),
                onRetry = onRetry,
                modifier = contentModifier,
            )
            is ChatsState.Content -> {
                if (state.chats.isEmpty()) {
                    LlmEmptyState(
                        icon = Icons.Outlined.ChatBubbleOutline,
                        title = stringResource(R.string.chats_empty_title),
                        message = stringResource(R.string.chats_empty_message),
                        modifier = contentModifier,
                    )
                } else {
                    LazyColumn(modifier = contentModifier) {
                        items(items = state.chats, key = { it.id }) { chat ->
                            ListItem(
                                headlineContent = {
                                    Text(
                                        text = chat.title,
                                        maxLines = 2,
                                    )
                                },
                                leadingContent = {
                                    Icon(
                                        imageVector = Icons.Outlined.ChatBubbleOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                },
                                trailingContent = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                colors = ListItemDefaults.colors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                ),
                                modifier = Modifier.clickable { onChatClick(chat.id, chat.title) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (logoutDialogVisible) {
        LlmLogoutDialog(
            onConfirm = onLogoutConfirm,
            onDismiss = onLogoutDismiss,
        )
    }
}
