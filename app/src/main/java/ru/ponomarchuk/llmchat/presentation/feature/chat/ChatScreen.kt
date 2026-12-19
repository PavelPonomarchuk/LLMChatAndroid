package ru.ponomarchuk.llmchat.presentation.feature.chat

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.ponomarchuk.llmchat.R
import ru.ponomarchuk.llmchat.presentation.common.asString
import ru.ponomarchuk.llmchat.presentation.ds.ChatBubble
import ru.ponomarchuk.llmchat.presentation.ds.LlmEmptyState
import ru.ponomarchuk.llmchat.presentation.ds.LlmErrorState
import ru.ponomarchuk.llmchat.presentation.ds.LlmIconButton
import ru.ponomarchuk.llmchat.presentation.ds.LlmLoader
import ru.ponomarchuk.llmchat.presentation.ds.LlmTextField
import ru.ponomarchuk.llmchat.presentation.ds.LlmToolbar
import ru.ponomarchuk.llmchat.presentation.ds.ThinkingBubble

@Composable
fun ChatScreen(
    state: ChatState,
    onBack: () -> Unit,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = when (state) {
        is ChatState.Content -> state.title ?: stringResource(R.string.chats_new_chat)
        else -> stringResource(R.string.chats_new_chat)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            LlmToolbar(
                title = title,
                navigationIcon = {
                    LlmIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.chat_back),
                        onClick = onBack,
                    )
                },
            )
        },
        bottomBar = {
            if (state is ChatState.Content) {
                ChatInputBar(
                    input = state.input,
                    enabled = !state.isSending,
                    onInputChange = onInputChange,
                    onSend = onSend,
                )
            }
        },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (state) {
            is ChatState.Loading -> LlmLoader(modifier = contentModifier)
            is ChatState.Error -> LlmErrorState(
                message = state.message.asString(),
                onRetry = onRetry,
                modifier = contentModifier,
            )
            is ChatState.Content -> MessageList(
                messages = state.messages,
                isSending = state.isSending,
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun MessageList(
    messages: List<MessageUi>,
    isSending: Boolean,
    modifier: Modifier = Modifier,
) {
    if (messages.isEmpty() && !isSending) {
        LlmEmptyState(
            icon = Icons.Outlined.Forum,
            title = stringResource(R.string.chat_empty_title),
            message = stringResource(R.string.chat_empty_message),
            modifier = modifier,
        )
        return
    }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size, isSending) {
        val lastIndex = messages.lastIndex + if (isSending) 1 else 0
        if (lastIndex >= 0) {
            listState.animateScrollToItem(lastIndex)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier,
    ) {
        items(items = messages, key = { it.uid }) { message ->
            ChatBubble(
                text = message.text,
                time = message.time,
                isQuestion = message.isQuestion,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
        }
        if (isSending) {
            item(key = "thinking") {
                ThinkingBubble(
                    text = stringResource(R.string.chat_thinking),
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun ChatInputBar(
    input: String,
    enabled: Boolean,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            LlmTextField(
                value = input,
                onValueChange = onInputChange,
                placeholder = stringResource(R.string.chat_input_hint),
                enabled = enabled,
                singleLine = false,
                maxLines = 5,
                modifier = Modifier.weight(1f),
            )
            LlmIconButton(
                icon = Icons.AutoMirrored.Filled.Send,
                contentDescription = stringResource(R.string.chat_send),
                onClick = onSend,
                enabled = enabled && input.isNotBlank(),
                modifier = Modifier.padding(start = 4.dp),
            )
        }
    }
}
