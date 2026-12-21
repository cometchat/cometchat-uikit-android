package com.cometchat.uikit.compose.presentation.messagelist.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.cometchat.chat.models.BaseMessage
import com.cometchat.uikit.compose.presentation.messagelist.style.CometChatMessageListStyle
import com.cometchat.uikit.compose.presentation.shared.formatters.CometChatTextFormatter
import com.cometchat.uikit.compose.presentation.shared.messagebubble.BubbleFactory
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatMessageBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.LocalEnableMultipleAttachments
import com.cometchat.uikit.core.constants.UIKitConstants

/**
 * The bubble shown above the options popup when a message is long-pressed.
 *
 * It is the list row's bubble with the same style arguments, so a style set on
 * [CometChatMessageListStyle] (per-type, incoming/outgoing, nested) looks the same in the preview
 * as in the row.
 *
 * @param message The long-pressed message.
 * @param alignment Bubble alignment of the preview.
 * @param style The list style the row is rendered with.
 * @param factory Optional bubble factory for the message type.
 * @param timeStampAlignment Where the timestamp is shown.
 * @param textFormatters Text formatters applied to text messages.
 * @param timeFormat Time pattern, or null for the device default.
 * @param dateTimeFormatter Time formatter adapted from the list's date-time callback, or null.
 * @param enableMultipleAttachments Whether multi-attachment messages render as a grid.
 * @param hideReceipts Whether to hide read/delivery receipts.
 * @param hideReactions Whether to hide reactions.
 * @param hideModerationView Whether to hide the moderation view.
 */
@Composable
internal fun PopupPreviewBubble(
    message: BaseMessage,
    alignment: UIKitConstants.MessageBubbleAlignment,
    style: CometChatMessageListStyle,
    factory: BubbleFactory?,
    timeStampAlignment: UIKitConstants.TimeStampAlignment,
    textFormatters: List<CometChatTextFormatter>,
    timeFormat: String?,
    dateTimeFormatter: ((Long) -> String)?,
    enableMultipleAttachments: Boolean,
    hideReceipts: Boolean,
    hideReactions: Boolean,
    hideModerationView: Boolean
) {
    CompositionLocalProvider(LocalEnableMultipleAttachments provides enableMultipleAttachments) {
        CometChatMessageBubble(
            message = message,
            alignment = alignment,
            style = style.messageBubbleStyle,
            factory = factory,
            shouldShowDefaultAvatar = false,
            timeStampAlignment = timeStampAlignment,
            hideModerationView = hideModerationView,
            hideReceipts = hideReceipts,
            hideReactions = hideReactions,
            textFormatters = textFormatters,
            timeFormat = timeFormat,
            dateTimeFormatter = dateTimeFormatter,
            textBubbleStyle = style.textBubbleStyle,
            imageBubbleStyle = style.imageBubbleStyle,
            videoBubbleStyle = style.videoBubbleStyle,
            audioBubbleStyle = style.audioBubbleStyle,
            fileBubbleStyle = style.fileBubbleStyle,
            deleteBubbleStyle = style.deleteBubbleStyle,
            actionBubbleStyle = style.actionBubbleStyle,
            callActionBubbleStyle = style.callActionBubbleStyle,
            meetCallBubbleStyle = style.meetCallBubbleStyle,
            pollBubbleStyle = style.pollBubbleStyle,
            stickerBubbleStyle = style.stickerBubbleStyle,
            collaborativeBubbleStyle = style.collaborativeBubbleStyle,
            incomingMessageBubbleStyle = style.incomingMessageBubbleStyle,
            outgoingMessageBubbleStyle = style.outgoingMessageBubbleStyle
        )
    }
}
