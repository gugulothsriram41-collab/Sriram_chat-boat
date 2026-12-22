package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ChatMessage
import com.example.ui.theme.MiniChatThemeTokens
import com.example.ui.theme.NotoSansTeluguFamily
import com.example.ui.theme.PlusJakartaSansFamily

/**
 * Reusable chat message bubble with left/right alignment, asymmetric speech corners,
 * optional offline English ↔ Telugu translation toggle, and timestamp display.
 */
@Composable
fun ChatBubble(
    message: ChatMessage,
    showSenderHeader: Boolean,
    showAvatar: Boolean,
    onToggleTranslate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val chatColors = MiniChatThemeTokens.chat
    val isMe = message.isFromMe

    val bubbleShape = if (isMe) {
        RoundedCornerShape(
            topStart = 20.dp,
            topEnd = 20.dp,
            bottomStart = 20.dp,
            bottomEnd = 6.dp,
        )
    } else {
        RoundedCornerShape(
            topStart = 20.dp,
            topEnd = 20.dp,
            bottomStart = 6.dp,
            bottomEnd = 20.dp,
        )
    }

    val bubbleColor = if (isMe) chatColors.outgoingBubble else chatColors.incomingBubble
    val bubbleTextColor = if (isMe) chatColors.outgoingBubbleText else chatColors.incomingBubbleText
    val bubbleBorder = if (isMe) null else BorderStroke(1.dp, chatColors.incomingBubbleBorder)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("chat_bubble_${message.id}"),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom,
    ) {
        // Reserve consistent leading avatar column for incoming messages
        if (!isMe) {
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .padding(bottom = 22.dp),
                contentAlignment = Alignment.BottomStart,
            ) {
                if (showAvatar) {
                    Image(
                        painter = painterResource(id = R.drawable.img_avatar_ravi),
                        contentDescription = stringResource(R.string.avatar_ravi_cd),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape),
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
        }

        Column(
            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 310.dp),
        ) {
            if (showSenderHeader && !isMe) {
                Text(
                    text = message.sender,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 6.dp, bottom = 3.dp),
                )
            }

            Surface(
                shape = bubbleShape,
                color = bubbleColor,
                border = bubbleBorder,
                shadowElevation = if (isMe) 1.dp else 0.5.dp,
                modifier = Modifier.animateContentSize(
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                ),
            ) {
                Column(
                    modifier = Modifier.padding(
                        start = 14.dp,
                        end = 14.dp,
                        top = 11.dp,
                        bottom = if (message.hasTranslation) 6.dp else 11.dp,
                    ),
                ) {
                    AnimatedContent(
                        targetState = message.isTranslated && message.hasTranslation,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "message_language_switch",
                    ) { showingTelugu ->
                        val textStyle = if (showingTelugu) {
                            MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = NotoSansTeluguFamily,
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                            )
                        } else {
                            MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = PlusJakartaSansFamily,
                            )
                        }

                        Text(
                            text = if (showingTelugu && message.teluguText != null) {
                                message.teluguText
                            } else {
                                message.englishText
                            },
                            style = textStyle,
                            color = bubbleTextColor,
                        )
                    }

                    if (message.hasTranslation) {
                        Spacer(modifier = Modifier.height(4.dp))
                        TranslateTogglePill(
                            messageId = message.id,
                            isFromMe = isMe,
                            isTranslated = message.isTranslated,
                            onClick = { onToggleTranslate(message.id) },
                        )
                    }
                }
            }

            // Timestamp row displayed below each message bubble
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(
                    top = 3.dp,
                    start = if (isMe) 0.dp else 6.dp,
                    end = if (isMe) 4.dp else 0.dp,
                ),
            ) {
                Text(
                    text = message.timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("timestamp_${message.id}"),
                )
                if (isMe) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.DoneAll,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

/**
 * Compact pill button inside translatable bubbles that switches English ↔ Telugu offline.
 * Preserves a full 48.dp interactive touch target for accessibility.
 */
@Composable
private fun TranslateTogglePill(
    messageId: String,
    isFromMe: Boolean,
    isTranslated: Boolean,
    onClick: () -> Unit,
) {
    val chatColors = MiniChatThemeTokens.chat

    val targetContainer = when {
        isFromMe && isTranslated -> chatColors.outgoingTranslateActiveContainer
        isFromMe -> chatColors.outgoingTranslateContainer
        isTranslated -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val targetContent = when {
        isFromMe && isTranslated -> chatColors.outgoingTranslateActiveContent
        isFromMe -> chatColors.outgoingTranslateContent
        isTranslated -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.primary
    }

    val containerColor by animateColorAsState(targetContainer, label = "translate_bg")
    val contentColor by animateColorAsState(targetContent, label = "translate_fg")

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(
                role = Role.Button,
                onClick = onClick,
            )
            .testTag("translate_button_$messageId"),
        contentAlignment = Alignment.CenterStart,
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = containerColor,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Translate,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (isTranslated) {
                        stringResource(R.string.action_show_original)
                    } else {
                        stringResource(R.string.action_translate)
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = contentColor,
                )
                if (isTranslated) {
                    Text(
                        text = " • ${stringResource(R.string.translated_badge)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = NotoSansTeluguFamily,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = contentColor.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}
