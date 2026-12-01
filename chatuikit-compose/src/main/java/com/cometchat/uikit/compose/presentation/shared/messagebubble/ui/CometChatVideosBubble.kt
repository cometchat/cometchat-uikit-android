package com.cometchat.uikit.compose.presentation.shared.messagebubble.ui

import com.cometchat.uikit.compose.presentation.shared.layoutdirection.CometChatDirectionRoot
import com.cometchat.uikit.core.CometChatLayoutDirection
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.cometchat.chat.models.Attachment
import com.cometchat.chat.models.MediaMessage
import com.cometchat.uikit.compose.presentation.shared.formatters.CometChatTextFormatter
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatVideosBubbleStyle
import com.cometchat.uikit.core.constants.UIKitConstants

/**
 * Renders every video attachment of [message] as a grid with play badges. Part of the ENG-36737
 * per-type multi-attachment bubbles; see [MediaBubbleContent] for the shared grid.
 *
 * @param message The [MediaMessage] whose video attachments are rendered
 * @param alignment The bubble alignment (LEFT, RIGHT, or CENTER)
 * @param style Style configuration for the media grid + caption
 * @param caption Optional caption (defaults to the message caption, shown under the grid)
 * @param onMediaClick Callback when a video is tapped (index, attachment)
 * @param onMoreClick Callback when the "+N" overflow tile is tapped (all attachments)
 * @param onLongClick Callback when the bubble is long-pressed
 */
@Composable
public fun CometChatVideosBubble(
    message: MediaMessage,
    alignment: UIKitConstants.MessageBubbleAlignment,
    modifier: Modifier = Modifier,
    style: CometChatVideosBubbleStyle = when (alignment) {
        UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatVideosBubbleStyle.outgoing()
        else -> CometChatVideosBubbleStyle.incoming()
    },
    caption: String? = message.caption,
    textFormatters: List<CometChatTextFormatter> = emptyList(),
    onMediaClick: ((Int, Attachment) -> Unit)? = null,
    onMoreClick: ((List<Attachment>) -> Unit)? = null,
    layoutDirection: CometChatLayoutDirection? = null,
    onLongClick: (() -> Unit)? = null
) {
    CometChatDirectionRoot(layoutDirection) {
        // Every attachment stays in the grid — a kind-mismatched one (server-sent mixed payload)
        // renders as a broken tile in MediaTile rather than being dropped.
        // Keyed on the local paths too: a MediaReady (G9) swaps in attachments that carry one.
        val videos = remember(message.id, localPathsKey(message)) { resolveAttachments(message) }
        val thumbnailUrl = remember(message.id) { message.thumbnailUrl() }
        MediaBubbleContent(
            videos, style.toGridAppearance(), isVideo = true, caption,
            onMediaClick, onMoreClick, onLongClick,
            firstTileThumbnailUrl = thumbnailUrl,
            isEdited = message.editedAt > 0, modifier = modifier,
            message = message, alignment = alignment, textFormatters = textFormatters
        )
    }
}

/**
 * The 6.3.0 signature, kept for binary compatibility (6.4.0 added `layoutDirection`).
 */
@Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
@Composable
public fun CometChatVideosBubble(
    message: MediaMessage,
    alignment: UIKitConstants.MessageBubbleAlignment,
    modifier: Modifier = Modifier,
    style: CometChatVideosBubbleStyle = when (alignment) { UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatVideosBubbleStyle.outgoing() else -> CometChatVideosBubbleStyle.incoming() },
    caption: String? = message.caption,
    textFormatters: List<CometChatTextFormatter> = emptyList(),
    onMediaClick: ((Int, Attachment) -> Unit)? = null,
    onMoreClick: ((List<Attachment>) -> Unit)? = null,
    onLongClick: (() -> Unit)? = null
) {
    CometChatVideosBubble(
        message = message,
        alignment = alignment,
        modifier = modifier,
        style = style,
        caption = caption,
        textFormatters = textFormatters,
        onMediaClick = onMediaClick,
        onMoreClick = onMoreClick,
        onLongClick = onLongClick
    )
}
