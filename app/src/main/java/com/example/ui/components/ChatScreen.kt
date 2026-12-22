package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.ChatUiState
import com.example.ui.theme.MiniChatThemeTokens
import kotlinx.coroutines.launch

/**
 * Single-screen chat interface combining the top bar, scrollable message stream
 * with subtle canvas texture, automatic scroll-to-latest behavior, and fixed bottom composer.
 */
@Composable
fun ChatScreen(
    uiState: ChatUiState,
    onDraftChanged: (String) -> Unit,
    onSendMessage: () -> Unit,
    onToggleTranslation: (String) -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val chatColors = MiniChatThemeTokens.chat

    // Automatically scroll to the newest message whenever a new message is sent
    LaunchedEffect(uiState.scrollSignal) {
        if (uiState.scrollSignal > 0 && uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(index = uiState.messages.size)
        }
    }

    // Show a subtle jump-to-bottom button only when scrolled away from the newest messages
    val showScrollToLatest by remember {
        derivedStateOf {
            val totalItems = listState.layoutInfo.totalItemsCount
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 0 && lastVisible < totalItems - 2
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ChatTopBar(
                isDarkTheme = uiState.isDarkTheme,
                onToggleTheme = onToggleTheme,
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .drawBehind {
                        // Subtle dot-grid texture for quiet tactile depth behind message bubbles
                        val step = 26.dp.toPx()
                        val dotRadius = 1.25.dp.toPx()
                        var y = step / 2f
                        while (y < size.height) {
                            var x = step / 2f
                            while (x < size.width) {
                                drawCircle(
                                    color = chatColors.canvasPatternTint,
                                    radius = dotRadius,
                                    center = Offset(x, y),
                                )
                                x += step
                            }
                            y += step
                        }
                    },
                contentAlignment = Alignment.TopCenter,
            ) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(
                        start = 14.dp,
                        end = 14.dp,
                        top = 14.dp,
                        bottom = 20.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .testTag("chat_message_list"),
                ) {
                    item(key = "day_divider") {
                        DayDividerPill(label = stringResource(R.string.day_divider_today))
                    }

                    itemsIndexed(
                        items = uiState.messages,
                        key = { _, message -> message.id },
                    ) { index, message ->
                        val previousMessage = uiState.messages.getOrNull(index - 1)
                        val nextMessage = uiState.messages.getOrNull(index + 1)

                        val showSenderHeader = previousMessage == null ||
                            previousMessage.sender != message.sender
                        val showAvatar = nextMessage == null ||
                            nextMessage.sender != message.sender

                        ChatBubble(
                            message = message,
                            showSenderHeader = showSenderHeader,
                            showAvatar = showAvatar,
                            onToggleTranslate = onToggleTranslation,
                            modifier = Modifier.animateItem(),
                        )
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = showScrollToLatest,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut(),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 14.dp),
                ) {
                    SmallFloatingActionButton(
                        onClick = {
                            coroutineScope.launch {
                                listState.animateScrollToItem(index = uiState.messages.size)
                            }
                        },
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("scroll_to_latest_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.scroll_to_latest_cd),
                        )
                    }
                }
            }

            MessageInput(
                text = uiState.draftText,
                canSend = uiState.canSend,
                onTextChange = onDraftChanged,
                onSend = onSendMessage,
            )
        }
    }
}

@Composable
private fun DayDividerPill(label: String) {
    val chatColors = MiniChatThemeTokens.chat

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = chatColors.dividerPill,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = chatColors.dividerPillText,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
            )
        }
    }
}
