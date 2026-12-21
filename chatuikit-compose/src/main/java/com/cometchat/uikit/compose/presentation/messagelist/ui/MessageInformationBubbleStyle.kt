package com.cometchat.uikit.compose.presentation.messagelist.ui

import androidx.compose.runtime.Composable
import com.cometchat.uikit.compose.presentation.messagelist.style.CometChatMessageListStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatMessageBubbleStyle

/**
 * Builds the bubble style the message information sheet renders its message with, from the
 * message list's own style.
 *
 * The sheet always shows the message right-aligned, so it takes the outgoing look. Container
 * fields come from [CometChatMessageListStyle.outgoingMessageBubbleStyle] (or
 * [CometChatMessageBubbleStyle.outgoing] when that is unset). Each per-type style is the one nested
 * in the outgoing style, else the list-level one, the same rule a list row follows.
 *
 * @return The style to hand to the sheet, or `null` when the list style sets neither an outgoing
 *   bubble style nor any list-level per-type style, so the sheet keeps its default look.
 */
@Composable
internal fun CometChatMessageListStyle.messageInformationBubbleStyle(): CometChatMessageBubbleStyle? {
    val outgoing = outgoingMessageBubbleStyle
    if (
        outgoing == null &&
        textBubbleStyle == null && imageBubbleStyle == null && videoBubbleStyle == null &&
        audioBubbleStyle == null && fileBubbleStyle == null && deleteBubbleStyle == null &&
        pollBubbleStyle == null && stickerBubbleStyle == null &&
        collaborativeBubbleStyle == null && meetCallBubbleStyle == null
    ) {
        return null
    }
    val base = outgoing ?: CometChatMessageBubbleStyle.outgoing()
    return CometChatMessageBubbleStyle(
        backgroundColor = base.backgroundColor,
        cornerRadius = base.cornerRadius,
        topStartCornerRadius = base.topStartCornerRadius,
        topEndCornerRadius = base.topEndCornerRadius,
        bottomStartCornerRadius = base.bottomStartCornerRadius,
        bottomEndCornerRadius = base.bottomEndCornerRadius,
        strokeWidth = base.strokeWidth,
        strokeColor = base.strokeColor,
        padding = base.padding,
        senderNameTextColor = base.senderNameTextColor,
        senderNameTextStyle = base.senderNameTextStyle,
        threadIndicatorTextColor = base.threadIndicatorTextColor,
        threadIndicatorTextStyle = base.threadIndicatorTextStyle,
        threadIndicatorIconTint = base.threadIndicatorIconTint,
        timestampTextColor = base.timestampTextColor,
        timestampTextStyle = base.timestampTextStyle,
        dateStyle = base.dateStyle,
        messageReceiptStyle = base.messageReceiptStyle,
        avatarStyle = base.avatarStyle,
        reactionStyle = base.reactionStyle,
        mentionStyle = base.mentionStyle,
        moderationViewStyle = base.moderationViewStyle,
        aiAssistantBubbleStyle = base.aiAssistantBubbleStyle,
        messagePreviewStyle = base.messagePreviewStyle,
        textBubbleStyle = base.textBubbleStyle ?: textBubbleStyle,
        imageBubbleStyle = base.imageBubbleStyle ?: imageBubbleStyle,
        videoBubbleStyle = base.videoBubbleStyle ?: videoBubbleStyle,
        fileBubbleStyle = base.fileBubbleStyle ?: fileBubbleStyle,
        audioBubbleStyle = base.audioBubbleStyle ?: audioBubbleStyle,
        deleteBubbleStyle = base.deleteBubbleStyle ?: deleteBubbleStyle,
        stickerBubbleStyle = base.stickerBubbleStyle ?: stickerBubbleStyle,
        pollBubbleStyle = base.pollBubbleStyle ?: pollBubbleStyle,
        collaborativeBubbleStyle = base.collaborativeBubbleStyle ?: collaborativeBubbleStyle,
        meetCallBubbleStyle = base.meetCallBubbleStyle ?: meetCallBubbleStyle
    ).also {
        it.hasDefaultBackground = base.hasDefaultBackground
        it.hasDefaultTimestampColor = base.hasDefaultTimestampColor
        it.sideStyle = base
    }
}
