package com.cometchat.uikit.compose.presentation.shared.messagebubble

import com.cometchat.uikit.compose.presentation.shared.snackbar.showKitSnackbar
import com.cometchat.uikit.compose.presentation.shared.utils.toPlusCount
import com.cometchat.uikit.compose.presentation.shared.utils.toLocalizedString
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.text.rememberTextMeasurer
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.Call
import com.cometchat.chat.models.AIAssistantMessage
import com.cometchat.chat.models.Action
import com.cometchat.chat.models.BaseMessage
import com.cometchat.chat.models.CustomMessage
import com.cometchat.chat.models.MediaMessage
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.presentation.shared.formatters.CometChatTextFormatter
import com.cometchat.uikit.compose.presentation.shared.mediaselection.cometchatFileProviderAuthority
import com.cometchat.uikit.compose.presentation.shared.mentions.MentionTextStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.aiassistantbubble.CometChatAIAssistantBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.aiassistantbubble.CometChatAIAssistantBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatActionBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatAudioBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatAudiosBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatCallActionBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatCollaborativeBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatDeleteBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatFileBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatFilesBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatImageBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatImagesBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatMeetCallBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatPollBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatStickerBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatTextBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatVideoBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatVideosBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatActionBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatAudioBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatCallActionBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatCollaborativeBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatDeleteBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatFileBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatImageBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatImagesBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatVideosBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatAudiosBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.isImage
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.isVideo
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.resolveAttachments
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatVoiceNoteBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatFilesBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.LocalEnableMultipleAttachments
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.LocalAudiosPauseIconTint
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.audioBubbleAlignmentDefault
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.resolveAudioWaveColors
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.isVoiceNote
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatMeetCallBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatPollBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatStickerBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatTextBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatVideoBubble
import com.cometchat.uikit.compose.R
import com.cometchat.uikit.compose.presentation.shared.baseelements.avatar.CometChatAvatar
import com.cometchat.uikit.compose.presentation.shared.baseelements.avatar.CometChatAvatarStyle
import com.cometchat.uikit.compose.presentation.imageviewer.ui.CometChatImageViewerActivity
import com.cometchat.uikit.compose.calls.CometChatCallActivity
import com.cometchat.uikit.compose.presentation.shared.baseelements.date.CometChatDate
import com.cometchat.uikit.compose.presentation.shared.baseelements.date.defaultTimePattern
import com.cometchat.uikit.compose.presentation.shared.baseelements.date.DateStyle
import com.cometchat.uikit.compose.presentation.shared.baseelements.date.Pattern
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatMessageBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.isDefault
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.mergeWithBase
import com.cometchat.uikit.compose.presentation.shared.messagepreview.CometChatMessagePreview
import com.cometchat.uikit.compose.presentation.shared.messagepreview.CometChatMessagePreviewStyle
import com.cometchat.uikit.compose.presentation.shared.receipts.CometChatReceipts
import com.cometchat.uikit.compose.presentation.shared.receipts.CometChatReceiptsStyle
import com.cometchat.uikit.compose.presentation.shared.receipts.MessageReceiptUtils
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.CometChatUIKit
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.domain.model.StreamMessage
import com.cometchat.uikit.core.utils.CometChatLogger
import kotlin.math.roundToInt
import kotlin.reflect.KProperty1

// ============================================================================
// Leading View Resolution API
// ============================================================================

/**
 * Represents the result of leading view resolution.
 *
 * This sealed class encapsulates the three possible outcomes when resolving
 * which leading view to display in a message bubble:
 *
 * - [CustomLeadingView]: A custom leading view was explicitly provided
 * - [FactoryLeadingView]: The factory's default leading view should be used
 * - [NoLeadingView]: No leading view should be displayed
 *
 * This abstraction allows the resolution logic to be tested independently
 * of Compose runtime, as it doesn't require actual composable functions.
 */
sealed public class LeadingViewResolution {
    /**
     * Indicates that a custom leading view was explicitly provided.
     *
     * When this result is returned, the custom leading view should always
     * be rendered, regardless of [shouldShowDefaultAvatar] or factory configuration.
     *
     * **Validates: Requirements 1.2** - Custom LeadingView Providers Override Default Behavior
     */
    public object CustomLeadingView : LeadingViewResolution()

    /**
     * Indicates that the factory's default leading view should be used.
     *
     * This result is returned when:
     * - No custom leading view is provided
     * - [shouldShowDefaultAvatar] is true
     *
     * The actual factory leading view may still be null if the factory
     * doesn't provide one for the given message type.
     */
    public object FactoryLeadingView : LeadingViewResolution()

    /**
     * Indicates that no leading view should be displayed.
     *
     * This result is returned when:
     * - No custom leading view is provided
     * - [shouldShowDefaultAvatar] is false
     *
     * **Validates: Requirements 1.1** - Outgoing Messages Never Show Default Avatar
     */
    public object NoLeadingView : LeadingViewResolution()
}

/**
 * Resolves which leading view should be displayed in a message bubble.
 *
 * This function implements the leading view resolution logic as defined in the
 * design document for the message-list-avatar-parity feature. The resolution
 * follows a strict priority order:
 *
 * 1. **Custom leadingView provider**: If [hasCustomLeadingView] is true,
 *    returns [LeadingViewResolution.CustomLeadingView]. The custom view
 *    is always used regardless of other parameters.
 *
 * 2. **shouldShowDefaultAvatar check**: If [hasCustomLeadingView] is false
 *    and [shouldShowDefaultAvatar] is false, returns [LeadingViewResolution.NoLeadingView].
 *    This hides avatars for outgoing messages or user conversations.
 *
 * 3. **Factory's getLeadingView**: If [hasCustomLeadingView] is false and
 *    [shouldShowDefaultAvatar] is true, returns [LeadingViewResolution.FactoryLeadingView].
 *    The factory's default leading view (typically an avatar) will be used.
 *
 * ## Property 2: Custom LeadingView Providers Override Default Behavior
 *
 * *For any* message with any alignment, when a custom leadingView slot provider
 * is explicitly passed, the custom leading view SHALL be rendered regardless
 * of avatar visibility configuration.
 *
 * **Validates: Requirements 1.2**
 *
 * @param hasCustomLeadingView Whether a custom leading view composable was provided
 * @param shouldShowDefaultAvatar Whether the factory's default avatar should be shown.
 *   This is typically computed based on message alignment, conversation type, and hideAvatar flag.
 * @return The resolution result indicating which leading view to use
 *
 * @see LeadingViewResolution
 * @see resolveLeadingViewWithFactory
 */
internal fun resolveLeadingView(
    hasCustomLeadingView: Boolean,
    shouldShowDefaultAvatar: Boolean
): LeadingViewResolution {
    return when {
        hasCustomLeadingView -> LeadingViewResolution.CustomLeadingView
        !shouldShowDefaultAvatar -> LeadingViewResolution.NoLeadingView
        else -> LeadingViewResolution.FactoryLeadingView
    }
}

/**
 * Resolves which leading view should be displayed in a message bubble,
 * considering whether the factory provides a non-null leading view.
 *
 * This function extends [resolveLeadingView] by adding support for
 * **Property 3: Custom Factory Leading Views Override Visibility Settings**.
 *
 * The resolution follows this priority order:
 *
 * 1. **Custom leadingView provider**: If [hasCustomLeadingView] is true,
 *    returns [LeadingViewResolution.CustomLeadingView]. The custom view
 *    is always used regardless of other parameters.
 *
 * 2. **Factory provides non-null leading view**: If [factoryProvidesLeadingView] is true,
 *    returns [LeadingViewResolution.FactoryLeadingView]. This allows custom factories
 *    to override the default avatar visibility settings.
 *
 * 3. **shouldShowDefaultAvatar check**: If [hasCustomLeadingView] is false,
 *    [factoryProvidesLeadingView] is false, and [shouldShowDefaultAvatar] is false,
 *    returns [LeadingViewResolution.NoLeadingView].
 *
 * 4. **Default factory leading view**: If none of the above conditions are met,
 *    returns [LeadingViewResolution.FactoryLeadingView].
 *
 * ## Property 3: Custom Factory Leading Views Override Visibility Settings
 *
 * *For any* message where the BubbleFactory returns a non-null leading view,
 * that leading view SHALL be rendered regardless of the shouldShowDefaultAvatar flag.
 *
 * **Validates: Requirements 1.3, 4.2**
 *
 * @param hasCustomLeadingView Whether a custom leading view composable was provided
 *   via the leadingView parameter in CometChatMessageBubble
 * @param factoryProvidesLeadingView Whether the BubbleFactory's getLeadingView()
 *   returns a non-null composable for the current message
 * @param shouldShowDefaultAvatar Whether the default avatar should be shown.
 *   This is typically computed based on message alignment, conversation type, and hideAvatar flag.
 * @return The resolution result indicating which leading view to use
 *
 * @see LeadingViewResolution
 * @see resolveLeadingView
 */
internal fun resolveLeadingViewWithFactory(
    hasCustomLeadingView: Boolean,
    factoryProvidesLeadingView: Boolean,
    shouldShowDefaultAvatar: Boolean
): LeadingViewResolution {
    return when {
        // Priority 1: Custom leadingView provider always takes precedence
        hasCustomLeadingView -> LeadingViewResolution.CustomLeadingView
        // Priority 2: Factory-provided leading view overrides visibility settings
        factoryProvidesLeadingView -> LeadingViewResolution.FactoryLeadingView
        // Priority 3: Respect shouldShowDefaultAvatar for default behavior
        !shouldShowDefaultAvatar -> LeadingViewResolution.NoLeadingView
        // Priority 4: Use factory's default leading view
        else -> LeadingViewResolution.FactoryLeadingView
    }
}

/**
 * Tap handler for the "+N" reactions overflow chip (ENG-58567). CometChatMessageList provides one
 * that opens the reaction list on the "All" tab, so the chip no longer shares
 * `onAddMoreReactionsClick` with the add-reaction button. Surfaces that provide none (pinned/saved
 * lists, a standalone bubble) keep the previous fallback to `onAddMoreReactionsClick`.
 */
internal val LocalOnReactionOverflowClick = compositionLocalOf<((BaseMessage) -> Unit)?> { null }

// ============================================================================
// Internal Content Renderer
// ============================================================================

/**
 * Internal content renderer for CometChatMessageBubble.
 *
 * Provides default content rendering for all standard message types without
 * requiring external factory configuration. This makes CometChatMessageBubble
 * self-contained and usable standalone.
 *
 * The renderer handles the following message categories:
 * - Standard messages (text, image, video, audio, file)
 * - Deleted messages (takes precedence over original type)
 * - Action messages (group member events)
 * - Call messages (audio/video calls)
 * - Meeting messages
 * - Custom extension messages (polls, stickers, document, whiteboard)
 *
 * When a message type is not recognized, the renderer returns false to indicate
 * that a fallback should be used.
 *
 * Example usage:
 * ```kotlin
 * val rendered = InternalContentRenderer.renderContent(
 *     message = message,
 *     alignment = alignment,
 *     styles = BubbleStyles(
 *         textBubbleStyle = CometChatTextBubbleStyle.incoming()
 *     )
 * )
 * if (!rendered) {
 *     FallbackBubble(message)
 * }
 * ```
 *
 * @see BubbleStyles
 * @see CometChatMessageBubble
 */
internal object InternalContentRenderer {

    /**
     * Log tag for warning messages.
     */
    private const val TAG = "InternalContentRenderer"

    /**
     * Message type constants for custom extensions.
     * These match the extension types used in ComposeBubbleFactory implementations.
     */
    // Max individual reaction chips shown on a bubble before the rest collapse into a "+N" chip,
    // matching chatuikit-kotlin's InternalContentRenderer.REACTION_LIMIT (ENG-39506).
    private const val REACTION_LIMIT = 4
    internal const val EXTENSION_POLLS = "extension_poll"
    internal const val EXTENSION_STICKER = "extension_sticker"
    internal const val EXTENSION_DOCUMENT = "extension_document"
    internal const val EXTENSION_WHITEBOARD = "extension_whiteboard"

    /**
     * Renders the appropriate content view for the given message.
     *
     * The rendering follows this priority:
     * 1. Deleted messages (deletedAt > 0) always render as DeleteBubble
     * 2. Standard messages (category "message") render based on type
     * 3. Action messages (category "action") render as ActionBubble
     * 4. Call messages (category "call") render as CallActionBubble
     * 5. Meeting messages render as MeetCallBubble
     * 6. Custom messages (category "custom") render based on extension type
     *
     * When a message type is not recognized, a warning is logged for debugging
     * and false is returned to trigger fallback rendering.
     *
     * @param message The message to render
     * @param alignment The bubble alignment (LEFT, RIGHT, CENTER)
     * @param styles Container holding all bubble style overrides
     * @param textFormatters List of text formatters for text messages
     * @param onLongClick Callback when the bubble is long-pressed (propagates to parent message bubble)
     * @param onMentionClick Callback when a user mention is clicked in text messages
     * @param onMentionAllClick Callback when "mention all" (@all) is clicked in text messages
     * @param mentionTextStyle Optional custom style for mentions in text messages
     * @return true if content was rendered, false if type is unknown
     */
    @Composable
    fun renderContent(
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        styles: BubbleStyles,
        textFormatters: List<CometChatTextFormatter> = emptyList(),
        onLongClick: (() -> Unit)? = null,
        onMentionClick: ((User) -> Unit)? = null,
        onMentionAllClick: (() -> Unit)? = null,
        mentionTextStyle: MentionTextStyle? = null
    ): Boolean {
        // Extract messageBubbleStyle from BubbleStyles for merging into alignment-based defaults
        val messageBubbleStyle = styles.messageBubbleStyle

        // Check for deleted message first (takes precedence)
        if (message.deletedAt > 0) {
            renderDeleteBubble(message, alignment, styles, messageBubbleStyle)
            return true
        }

        val rendered = when (message.category) {
            CometChatConstants.CATEGORY_MESSAGE -> renderStandardMessage(message, alignment, styles, messageBubbleStyle, textFormatters, onLongClick, onMentionClick, onMentionAllClick, mentionTextStyle)
            CometChatConstants.CATEGORY_ACTION -> renderActionMessage(message, alignment, styles, messageBubbleStyle)
            CometChatConstants.CATEGORY_CALL -> renderCallMessage(message, alignment, styles, messageBubbleStyle)
            CometChatConstants.CATEGORY_CUSTOM -> {
                // Meeting messages are custom messages with type "meeting"
                if (message.type == UIKitConstants.MessageType.MEETING) {
                    renderMeetingMessage(message, alignment, styles, messageBubbleStyle, onLongClick)
                } else {
                    renderCustomMessage(message, alignment, styles, messageBubbleStyle, onLongClick)
                }
            }
            UIKitConstants.MessageCategory.AGENTIC -> renderAIAssistantMessage(message, alignment, styles)
            UIKitConstants.MessageCategory.STREAM -> renderAIAssistantMessage(message, alignment, styles)
            UIKitConstants.MessageCategory.CARD -> renderCardMessage(message, alignment, styles, messageBubbleStyle, onLongClick)
            else -> {
                logUnknownType(message)
                false
            }
        }

        // Log warning if rendering failed (unknown type within a known category)
        if (!rendered) {
            logUnknownType(message)
        }

        return rendered
    }

    /**
     * Determines if the message type should use minimal slot views.
     *
     * Action and call messages render minimally without header, footer, 
     * reactions, etc. This is because these message types are system messages 
     * that don't need the full bubble chrome.
     *
     * Note: Deleted messages are NOT minimal - they should still show the
     * header view (sender name) and status info view (timestamp, receipt).
     * Only the content view is replaced with the delete bubble.
     *
     * Note: Meeting messages are NOT minimal - they show avatar in leading view
     * for LEFT-aligned messages (incoming). They are aligned based on sender like regular messages.
     *
     * @param message The message to check
     * @return true if the message should use minimal slots, false otherwise
     */
    fun shouldUseMinimalSlots(message: BaseMessage): Boolean {
        // Deleted messages should NOT use minimal slots - they show header and status info
        // Only action and call messages use minimal slots
        // Meeting messages are NOT minimal - they show avatar and other slots
        return when (message.category) {
            CometChatConstants.CATEGORY_ACTION -> true
            CometChatConstants.CATEGORY_CALL -> true
            else -> false
        }
    }

    /**
     * Determines if the message is a meeting message.
     *
     * Meeting messages are custom messages with type "meeting" that represent
     * group audio/video call invitations. They have their own self-contained
     * bubble (CometChatMeetCallBubble) that includes timestamp internally,
     * so the outer status info view should be hidden.
     *
     * @param message The message to check
     * @return true if the message is a meeting message, false otherwise
     */
    fun isMeetingMessage(message: BaseMessage): Boolean {
        return message.category == CometChatConstants.CATEGORY_CUSTOM &&
               message.type == UIKitConstants.MessageType.MEETING
    }

    /**
     * Determines if the status info view should be hidden for this message.
     *
     * Status info view (timestamp + receipt) should be hidden for:
     * - Messages that use minimal slots (action, call)
     * - Meeting messages (they have timestamp in the bubble itself)
     * - AIAssistantMessage instances (includes StreamMessage since it extends AIAssistantMessage)
     *
     * @param message The message to check
     * @param useMinimalSlots Whether the message uses minimal slots
     * @return true if status info should be hidden, false otherwise
     */
    fun shouldHideStatusInfo(message: BaseMessage, useMinimalSlots: Boolean): Boolean {
        return useMinimalSlots || isMeetingMessage(message) || message is AIAssistantMessage
    }

    // ========================================================================
    // Logging helpers
    // ========================================================================

    /**
     * Logs a warning for unknown message types.
     *
     * This is called when internal rendering encounters a message type that
     * is not recognized, helping developers debug issues with custom message types.
     *
     * @param message The message with unknown type
     */
    private fun logUnknownType(message: BaseMessage) {
        CometChatLogger.w(TAG, "Unknown message type: category=${message.category}, type=${message.type}")
    }

    /**
     * Logs a warning when a safe cast fails.
     *
     * This is called when a message cannot be cast to the expected type,
     * which may indicate a data inconsistency or SDK issue.
     *
     * @param message The message that failed to cast
     * @param expectedType The expected type name
     */
    private fun logCastFailure(message: BaseMessage, expectedType: String) {
        CometChatLogger.w(TAG, "Failed to cast message to $expectedType: category=${message.category}, type=${message.type}, actualClass=${message.javaClass.simpleName}")
    }

    // ========================================================================
    // File download & open helpers
    // ========================================================================

    /**
     * Determines whether the download icon should be shown for a file message.
     *
     * The icon is shown whenever there is a remote file to fetch. We intentionally do NOT hide it
     * for files that already exist locally — tapping the icon always re-downloads, so a user can
     * grab the file again on demand.
     * - If the message has no attachment (local outgoing file) → hide download icon
     * - If the attachment has no remote URL → hide download icon
     * - Otherwise → show download icon
     *
     * @param mediaMessage The media message to check
     * @return true if the download icon should be shown
     */
    private fun shouldShowDownloadIcon(mediaMessage: MediaMessage): Boolean {
        // No attachment means it's a local outgoing file — no download needed
        val attachment = mediaMessage.attachment ?: return false
        if (attachment.fileUrl.isNullOrEmpty()) return false

        return true
    }

    /**
     * Opens a file attachment when the file bubble is clicked.
     *
     * Matches the Java reference behavior:
     * 1. If the file exists locally (from metadata "path") → open with FileProvider + ACTION_VIEW
     * 2. Otherwise → open the remote URL with ACTION_VIEW using the attachment's MIME type
     *
     * @param context The Android context
     * @param mediaMessage The media message containing the file
     */
    @androidx.annotation.VisibleForTesting
    internal fun openFileAttachment(context: android.content.Context, mediaMessage: MediaMessage) {
        // Try local file first — on the offline path the SDK's downloaded copy first (G9).
        try {
            val offlineLocal = (com.cometchat.uikit.core.utils.MediaSourceResolver.resolve(mediaMessage.attachment)
                as? com.cometchat.uikit.core.utils.MediaSource.Local)?.path
            val metadata = mediaMessage.metadata
            if (offlineLocal != null) {
                // D-330: the SDK's copy sits in noBackupFilesDir, which no FileProvider path covers,
                // so open a cache copy of it instead (never getUriForFile on the SDK file). Only a
                // file inside the SDK's media folder is opened (BEH-MEDIA-21).
                val local = com.cometchat.uikit.core.utils.MediaViewerSource.localFile(context, offlineLocal)
                if (local != null) {
                    val attachment = mediaMessage.attachment
                    com.cometchat.uikit.compose.presentation.imageviewer.ui.ViewerLocalMedia.openLocalCopy(
                        context,
                        local,
                        attachment?.fileName?.takeIf { it.isNotEmpty() } ?: local.name,
                        attachment?.fileMimeType ?: "*/*"
                    )
                    return
                }
            } else if (metadata != null && metadata.has("path")) {
                val path = metadata.getString("path")
                if (!path.isNullOrEmpty()) {
                    val file = java.io.File(path)
                    if (file.exists()) {
                        val uri = androidx.core.content.FileProvider.getUriForFile(
                            context,
                            context.cometchatFileProviderAuthority,
                            file
                        )
                        val mimeType = mediaMessage.attachment?.fileMimeType ?: "*/*"
                        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                            setDataAndType(uri, mimeType)
                            flags = android.content.Intent.FLAG_ACTIVITY_NO_HISTORY or
                                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                            addCategory(android.content.Intent.CATEGORY_DEFAULT)
                        }
                        if (intent.resolveActivity(context.packageManager) != null) {
                            context.startActivity(intent)
                        }
                        return
                    }
                }
            }
        } catch (e: Exception) {
            CometChatLogger.w(TAG, "Failed to open local file: ${e.message}")
        }

        // Fall back to remote URL
        // Offline on, an http(s) URL only, never a path from the message (BEH-MEDIA-21).
        val attachment = mediaMessage.attachment ?: return
        val fileUrl = com.cometchat.uikit.core.utils.MediaViewerSource.openableUrl(attachment)
        if (fileUrl.isEmpty()) return
        val mimeType = attachment.fileMimeType ?: "*/*"
        try {
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                setDataAndType(android.net.Uri.parse(fileUrl), mimeType)
                flags = android.content.Intent.FLAG_ACTIVITY_NO_HISTORY
                addCategory(android.content.Intent.CATEGORY_DEFAULT)
            }
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
            }
        } catch (e: Exception) {
            CometChatLogger.w(TAG, "Failed to open remote file: ${e.message}")
        }
    }

    /**
     * Downloads a single file attachment at the given index from a MediaMessage.
     *
     * Uses Android's [DownloadManager] to enqueue the download with a visible
     * notification, matching the behavior of the Java and Kotlin UI Kit implementations.
     *
     * For API 29+ (scoped storage), files are saved to the app-specific downloads directory.
     * For older APIs, files are saved to the public downloads directory.
     *
     * @param context The Android context
     * @param mediaMessage The media message containing file attachment(s)
     * @param index The index of the attachment to download
     */
    @androidx.annotation.VisibleForTesting
    internal fun downloadFileAttachment(
        context: android.content.Context,
        mediaMessage: MediaMessage,
        index: Int,
        direction: androidx.compose.ui.unit.LayoutDirection? = null
    ) {
        val attachments = getAttachmentsList(mediaMessage)
        val attachment = attachments.getOrNull(index) ?: return
        val fileUrl = attachment.fileUrl ?: return
        if (fileUrl.isEmpty()) return
        val baseName = attachment.fileName?.takeIf { it.isNotEmpty() }
            ?: "file_${System.currentTimeMillis()}"
        // Offline on (D-324): the local copy is saved with no network call; else today's download.
        if (com.cometchat.uikit.compose.presentation.imageviewer.ui.ViewerLocalMedia
                .downloadAttachment(context, attachment, baseName, direction = direction)
        ) return
        // Resolve against on-disk files so the tap always downloads, even if a same-named file
        // already exists (a fresh copy is saved with a (1)/(2)… suffix rather than being skipped).
        enqueueDownload(context, fileUrl, resolveUniqueFileName(context, baseName, mutableSetOf()))
    }

    /**
     * Downloads all file attachments from a MediaMessage.
     *
     * @param context The Android context
     * @param mediaMessage The media message containing file attachment(s)
     */
    private fun downloadAllFileAttachments(
        context: android.content.Context,
        mediaMessage: MediaMessage,
        direction: androidx.compose.ui.unit.LayoutDirection? = null
    ) {
        val attachments = getAttachmentsList(mediaMessage)
        // Shared across the batch: queued downloads have not been written to disk yet, so a plain
        // File.exists() check can't see them. Without this every unnamed file would fall back to the
        // same System.currentTimeMillis() value (the loop runs in <1 ms) and any duplicate name would
        // collide on the same destination — DownloadManager then fails all but the first. Reserving
        // each resolved name guarantees a distinct destination per file so every one downloads.
        val reservedNames = mutableSetOf<String>()
        var savedLocal = false
        attachments.forEachIndexed { index, attachment ->
            val fileUrl = attachment.fileUrl ?: return@forEachIndexed
            if (fileUrl.isEmpty()) return@forEachIndexed
            val baseName = attachment.fileName?.takeIf { it.isNotEmpty() }
                ?: "file_${System.currentTimeMillis()}_$index"
            // Offline on (D-324): each file's local copy is saved with no network call (one message
            // for the batch); the rest take today's download.
            if (com.cometchat.uikit.compose.presentation.imageviewer.ui.ViewerLocalMedia
                    .downloadAttachment(context, attachment, baseName, showToast = false)
            ) {
                savedLocal = true
                return@forEachIndexed
            }
            enqueueDownload(context, fileUrl, resolveUniqueFileName(context, baseName, reservedNames))
        }
        if (savedLocal) {
            context.showKitSnackbar(context.getString(R.string.cometchat_downloading), direction)
        }
    }

    /**
     * Resolves a destination file name that does not clash with a file already in the downloads
     * directory or with another name already [reserved] in the current batch, appending a
     * `(1)`, `(2)`… suffix before the extension when needed. This keeps every tap on the download
     * button an actual download — an existing copy is never a reason to skip.
     *
     * @param context The Android context
     * @param fileName The desired file name
     * @param reserved Names already claimed by earlier files in the same batch (mutated here)
     * @return A file name unique against both disk and [reserved]
     */
    private fun resolveUniqueFileName(
        context: android.content.Context,
        fileName: String,
        reserved: MutableSet<String>
    ): String {
        val dir = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS)
        } else {
            android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
        }
        val dotIndex = fileName.lastIndexOf('.')
        val base = if (dotIndex > 0) fileName.substring(0, dotIndex) else fileName
        val extension = if (dotIndex > 0) fileName.substring(dotIndex) else ""

        var candidate = fileName
        var counter = 1
        while (reserved.contains(candidate) || (dir != null && java.io.File(dir, candidate).exists())) {
            candidate = "$base($counter)$extension"
            counter++
        }
        reserved.add(candidate)
        return candidate
    }

    /**
     * Enqueues a file download using Android's [DownloadManager].
     *
     * @param context The Android context
     * @param fileUrl The URL of the file to download
     * @param fileName The name to save the file as
     */
    private fun enqueueDownload(context: android.content.Context, fileUrl: String, fileName: String) {
        try {
            val request = android.app.DownloadManager.Request(android.net.Uri.parse(fileUrl))
            request.setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                request.setDestinationInExternalFilesDir(context, android.os.Environment.DIRECTORY_DOWNLOADS, fileName)
            } else {
                request.setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_DOWNLOADS, fileName)
            }
            val manager = context.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as? android.app.DownloadManager
            manager?.enqueue(request)
        } catch (e: Exception) {
            CometChatLogger.w(TAG, "Failed to enqueue file download: ${e.message}")
        }
    }

    /**
     * Extracts the list of attachments from a MediaMessage.
     * Checks metadata for multiple attachments first, then falls back to the single attachment.
     *
     * @param mediaMessage The media message
     * @return List of attachments (may be empty)
     */
    private fun getAttachmentsList(mediaMessage: MediaMessage): List<com.cometchat.chat.models.Attachment> {
        // Prefer the SDK-parsed multi-attachment list. Multi-file messages are sent via the native
        // setAttachments (plural), NOT a metadata "attachments" array — so this must mirror the
        // render path (resolveAttachments). Without it the fallbacks below return only the single
        // primary attachment and a multi-file message downloads just its first file.
        mediaMessage.attachments?.takeIf { it.isNotEmpty() }?.let { return it }

        // Check metadata for multiple attachments (legacy grid path)
        try {
            val metadata = mediaMessage.metadata
            if (metadata != null && metadata.has("attachments")) {
                val attachmentsArray = metadata.getJSONArray("attachments")
                val result = mutableListOf<com.cometchat.chat.models.Attachment>()
                for (i in 0 until attachmentsArray.length()) {
                    val json = attachmentsArray.getJSONObject(i)
                    val attachment = com.cometchat.chat.models.Attachment().apply {
                        fileUrl = json.optString("url", "")
                        fileName = json.optString("fileName", "")
                        fileExtension = json.optString("extension", "")
                        fileMimeType = json.optString("mimeType", "")
                        fileSize = json.optLong("size", 0).toInt()
                    }
                    result.add(attachment)
                }
                if (result.isNotEmpty()) return result
            }
        } catch (_: Exception) { }

        // Fall back to single attachment
        val attachment = mediaMessage.attachment
        return if (attachment != null) listOf(attachment) else emptyList()
    }

    /** Opens a single image attachment in the in-app image viewer. */
    private fun openImageViewer(context: android.content.Context, attachment: com.cometchat.chat.models.Attachment) {
        openImageViewer(context, listOf(attachment), 0)
    }

    /**
     * Opens a set of image attachments in the in-app image viewer, starting at [startIndex] with
     * swipe navigation through the rest (multi-attachment grid preview).
     */
    @androidx.annotation.VisibleForTesting
    internal fun openImageViewer(
        context: android.content.Context,
        attachments: List<com.cometchat.chat.models.Attachment>,
        startIndex: Int
    ) {
        // Offline on (D-324, BEH-MEDIA-18): each page's local copy first, then its URL — so a queued
        // own image (local copy, no URL yet) opens too. Offline off: today's URLs.
        val sources = attachments.map { com.cometchat.uikit.core.utils.MediaViewerSource.of(it) }
        // Keep all four lists parallel (urls included) — dropping empty-url entries here would
        // shift pages against fileNames/mimeTypes and against the grid's tile indices.
        if (sources.none { it.isNotEmpty() }) return
        context.startActivity(
            CometChatImageViewerActivity.createIntent(
                context = context,
                imageUrls = sources,
                fileNames = attachments.map { it.fileName.orEmpty() },
                mimeTypes = attachments.map { it.fileMimeType.orEmpty() },
                startIndex = startIndex.coerceIn(0, attachments.lastIndex)
            )
        )
    }

    /** Opens a single video attachment in the in-app (non full-screen) video player. */
    private fun openVideoViewer(context: android.content.Context, attachment: com.cometchat.chat.models.Attachment) {
        openVideoViewer(context, listOf(attachment), 0)
    }

    /**
     * Opens a set of video attachments in the in-app (non full-screen) video player, starting at
     * [startIndex] with swipe navigation through the rest (multi-attachment message).
     */
    @androidx.annotation.VisibleForTesting
    internal fun openVideoViewer(
        context: android.content.Context,
        attachments: List<com.cometchat.chat.models.Attachment>,
        startIndex: Int
    ) {
        // Offline on (D-324, BEH-MEDIA-18): each video's local copy first, then its URL. Offline
        // off: today's URLs.
        val sources = attachments.map { com.cometchat.uikit.core.utils.MediaViewerSource.of(it) }
        // Keep all four lists parallel (urls included) — dropping empty-url entries here would
        // shift pages against fileNames/mimeTypes and against the grid's tile indices.
        if (sources.none { it.isNotEmpty() }) return
        context.startActivity(
            com.cometchat.uikit.compose.presentation.imageviewer.ui.CometChatVideoViewerActivity.createIntent(
                context = context,
                videoUrls = sources,
                fileNames = attachments.map { it.fileName.orEmpty() },
                mimeTypes = attachments.map { it.fileMimeType?.takeIf { m -> m.isNotEmpty() } ?: "video/*" },
                startIndex = startIndex.coerceIn(0, attachments.lastIndex)
            )
        )
    }

    // ========================================================================
    // Private render methods
    // ========================================================================

    /**
     * Renders standard message types (text, image, video, audio, file).
     *
     * Uses provided style from BubbleStyles or falls back to alignment-based defaults.
     * Safe casting is used to convert BaseMessage to the appropriate type.
     * If a cast fails, a warning is logged and false is returned.
     *
     * @param message The message to render (must be category "message")
     * @param alignment The bubble alignment (LEFT, RIGHT, CENTER)
     * @param styles Container holding all bubble style overrides
     * @param messageBubbleStyle Base style for merging
     * @param textFormatters List of text formatters for text messages
     * @param onLongClick Callback when the bubble is long-pressed
     * @param onMentionClick Callback when a user mention is clicked
     * @param onMentionAllClick Callback when "mention all" is clicked
     * @param mentionTextStyle Optional custom style for mentions
     * @return true if content was rendered, false if type is unknown or cast fails
     */
    @Composable
    private fun renderStandardMessage(
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        styles: BubbleStyles,
        messageBubbleStyle: CometChatMessageBubbleStyle?,
        textFormatters: List<CometChatTextFormatter> = emptyList(),
        onLongClick: (() -> Unit)? = null,
        onMentionClick: ((User) -> Unit)? = null,
        onMentionAllClick: (() -> Unit)? = null,
        mentionTextStyle: MentionTextStyle? = null
    ): Boolean {
        when (message.type) {
            CometChatConstants.MESSAGE_TYPE_TEXT -> {
                // Safe cast to TextMessage
                val textMessage = message as? TextMessage
                if (textMessage == null) {
                    logCastFailure(message, "TextMessage")
                    return false
                }
                // Use provided style or fall back to alignment-based default
                val effectiveStyle = styles.textBubbleStyle ?: getDefaultTextBubbleStyle(alignment, messageBubbleStyle)
                CometChatTextBubble(
                    message = textMessage,
                    alignment = alignment,
                    style = effectiveStyle,
                    textFormatters = textFormatters,
                    onLongClick = onLongClick,
                    onMentionClick = onMentionClick,
                    onMentionAllClick = onMentionAllClick,
                    mentionTextStyle = mentionTextStyle
                )
            }
            CometChatConstants.MESSAGE_TYPE_IMAGE -> {
                // Safe cast to MediaMessage
                val mediaMessage = message as? MediaMessage
                if (mediaMessage == null) {
                    logCastFailure(message, "MediaMessage")
                    return false
                }
                val context = LocalContext.current
                if (LocalEnableMultipleAttachments.current) {
                    // Grid preview: a tapped tile opens the viewer at that image, the "+N"
                    // overflow tile opens it at the first — either way the user can swipe
                    // through every attachment of the message. Kind-mismatched attachments stay
                    // in the carousel and render as "No preview available" pages, so tile
                    // indices map 1:1 onto viewer pages.
                    val allAttachments = resolveAttachments(mediaMessage)
                    // With no explicit images style, a single image style (nested or list-level)
                    // carries its customised values into the grid.
                    val defaultStyle = getDefaultImagesBubbleStyle(alignment, messageBubbleStyle)
                    val effectiveStyle = styles.imagesBubbleStyle
                        ?: styles.imageBubbleStyle?.let {
                            deriveImagesBubbleStyle(it, defaultStyle, imageBubbleAlignmentDefault(alignment))
                        }
                        ?: defaultStyle
                    CometChatImagesBubble(
                        message = mediaMessage,
                        alignment = alignment,
                        style = effectiveStyle,
                        textFormatters = textFormatters,
                        onMediaClick = { index, _ -> openImageViewer(context, allAttachments, index) },
                        onMoreClick = { list -> openImageViewer(context, list, 0) },
                        onLongClick = onLongClick
                    )
                } else {
                    val effectiveStyle = styles.imageBubbleStyle ?: getDefaultImageBubbleStyle(alignment, messageBubbleStyle)
                    CometChatImageBubble(
                        message = mediaMessage,
                        alignment = alignment,
                        style = effectiveStyle,
                        textFormatters = textFormatters,
                        onImageClick = { _, attachment -> openImageViewer(context, attachment) },
                        onLongClick = onLongClick
                    )
                }
            }
            CometChatConstants.MESSAGE_TYPE_VIDEO -> {
                // Safe cast to MediaMessage
                val mediaMessage = message as? MediaMessage
                if (mediaMessage == null) {
                    logCastFailure(message, "MediaMessage")
                    return false
                }
                val context = LocalContext.current
                if (LocalEnableMultipleAttachments.current) {
                    // Grid preview: a tapped tile opens the player at that video, the "+N" overflow
                    // tile opens it at the first — either way the user can swipe through every
                    // attachment. Kind-mismatched attachments stay in the carousel and render as
                    // "No preview available" pages, so tile indices map 1:1 onto viewer pages.
                    val allAttachments = resolveAttachments(mediaMessage)
                    // With no explicit videos style, a single video style (nested or list-level)
                    // carries its customised values (play icon, badge, captions…) into the grid.
                    val defaultStyle = getDefaultVideosBubbleStyle(alignment, messageBubbleStyle)
                    val effectiveStyle = styles.videosBubbleStyle
                        ?: styles.videoBubbleStyle?.let {
                            deriveVideosBubbleStyle(it, defaultStyle, videoBubbleAlignmentDefault(alignment))
                        }
                        ?: defaultStyle
                    CometChatVideosBubble(
                        message = mediaMessage,
                        alignment = alignment,
                        style = effectiveStyle,
                        textFormatters = textFormatters,
                        onMediaClick = { index, _ -> openVideoViewer(context, allAttachments, index) },
                        onMoreClick = { list -> openVideoViewer(context, list, 0) },
                        onLongClick = onLongClick
                    )
                } else {
                    val effectiveStyle = styles.videoBubbleStyle ?: getDefaultVideoBubbleStyle(alignment, messageBubbleStyle)
                    CometChatVideoBubble(
                        message = mediaMessage,
                        alignment = alignment,
                        style = effectiveStyle,
                        textFormatters = textFormatters,
                        onVideoClick = { _, attachment -> openVideoViewer(context, attachment) },
                        onPlayClick = { attachment -> openVideoViewer(context, attachment) },
                        onLongClick = onLongClick
                    )
                }
            }
            CometChatConstants.MESSAGE_TYPE_AUDIO -> {
                // Safe cast to MediaMessage
                val mediaMessage = message as? MediaMessage
                if (mediaMessage == null) {
                    logCastFailure(message, "MediaMessage")
                    return false
                }
                if (LocalEnableMultipleAttachments.current) {
                    // Recorded voice notes get the dedicated bubble; picker audio gets the player cards.
                    if (mediaMessage.isVoiceNote()) {
                        // Forward the effective style rather than letting the bubble fall back to
                        // its alignment default. The pinned panel renders OWN messages LEFT-aligned
                        // with the outgoing style passed via styles.audioBubbleStyle — dropping it
                        // painted incoming-coloured waveform bars on the outgoing purple bubble,
                        // i.e. an invisible waveform (ENG-38060).
                        CometChatVoiceNoteBubble(
                            message = mediaMessage,
                            alignment = alignment,
                            style = styles.audioBubbleStyle ?: getDefaultAudioBubbleStyle(alignment, messageBubbleStyle),
                            onLongClick = onLongClick
                        )
                    } else {
                        val context = LocalContext.current
                        val kitDirection = androidx.compose.ui.platform.LocalLayoutDirection.current
                        val shouldShowDownload = remember(mediaMessage.id) { shouldShowDownloadIcon(mediaMessage) }
                        // ENG-58568: with no explicit audios style, the audio style (nested or
                        // list-level) colours the audio-file cards too.
                        val audioStyle = styles.audioBubbleStyle.takeIf { styles.audiosBubbleStyle == null }
                        val defaultStyle = getDefaultAudiosBubbleStyle(alignment, messageBubbleStyle)
                        val effectiveStyle = styles.audiosBubbleStyle
                            ?: audioStyle?.let {
                                deriveAudiosBubbleStyle(it, defaultStyle, audioBubbleAlignmentDefault(alignment))
                            }
                            ?: defaultStyle
                        CompositionLocalProvider(
                            LocalAudiosPauseIconTint provides (audioStyle?.pauseIconTint ?: Color.Unspecified)
                        ) {
                            CometChatAudiosBubble(
                                message = mediaMessage,
                                alignment = alignment,
                                style = effectiveStyle,
                                textFormatters = textFormatters,
                                showDownloadIcon = shouldShowDownload,
                                onDownloadClick = { index -> downloadFileAttachment(context, mediaMessage, index, kitDirection) },
                                onLongClick = onLongClick
                            )
                        }
                    }
                } else {
                    val effectiveStyle = styles.audioBubbleStyle ?: getDefaultAudioBubbleStyle(alignment, messageBubbleStyle)
                    CometChatAudioBubble(
                        message = mediaMessage,
                        alignment = alignment,
                        style = effectiveStyle,
                        onLongClick = onLongClick
                    )
                }
            }
            CometChatConstants.MESSAGE_TYPE_FILE -> {
                // Safe cast to MediaMessage
                val mediaMessage = message as? MediaMessage
                if (mediaMessage == null) {
                    logCastFailure(message, "MediaMessage")
                    return false
                }
                val context = LocalContext.current
                val kitDirection = androidx.compose.ui.platform.LocalLayoutDirection.current
                val shouldShowDownload = remember(mediaMessage.id) {
                    shouldShowDownloadIcon(mediaMessage)
                }
                // Always pass the merged style: the bare per-type style leaves wrapper props
                // (e.g. cornerRadius) UNSET_DP until merged with the base message-bubble style.
                if (LocalEnableMultipleAttachments.current) {
                    // With no explicit files style, a single file style (nested or list-level)
                    // carries its customised values into the file cards.
                    val defaultStyle = getDefaultFilesBubbleStyle(alignment, messageBubbleStyle)
                    val effectiveStyle = styles.filesBubbleStyle
                        ?: styles.fileBubbleStyle?.let {
                            deriveFilesBubbleStyle(it, defaultStyle, fileBubbleAlignmentDefault(alignment))
                        }
                        ?: defaultStyle
                    CometChatFilesBubble(
                        message = mediaMessage,
                        alignment = alignment,
                        style = effectiveStyle,
                        textFormatters = textFormatters,
                        showDownloadIcon = shouldShowDownload,
                        onFileClick = { _ -> openFileAttachment(context, mediaMessage) },
                        onDownloadClick = { index -> downloadFileAttachment(context, mediaMessage, index, kitDirection) },
                        onLongClick = onLongClick
                    )
                } else {
                    val effectiveStyle = styles.fileBubbleStyle ?: getDefaultFileBubbleStyle(alignment, messageBubbleStyle)
                    CometChatFileBubble(
                        message = mediaMessage,
                        alignment = alignment,
                        style = effectiveStyle,
                        showDownloadIcon = shouldShowDownload,
                        onFileClick = { _ -> openFileAttachment(context, mediaMessage) },
                        onDownloadClick = { index -> downloadFileAttachment(context, mediaMessage, index, kitDirection) },
                        onDownloadAllClick = { downloadAllFileAttachments(context, mediaMessage, kitDirection) },
                        onLongClick = onLongClick
                    )
                }
            }
            else -> return false
        }
        return true
    }

    // ========================================================================
    // Default style helpers - used when no style is passed
    // ========================================================================

    /**
     * Gets the default text bubble style based on alignment.
     *
     * @param alignment The bubble alignment
     * @return The appropriate style variant (incoming, outgoing, or default)
     */
    @Composable
    private fun getDefaultTextBubbleStyle(
        alignment: UIKitConstants.MessageBubbleAlignment,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ): CometChatTextBubbleStyle {
        val alignmentDefault = when (alignment) {
            UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatTextBubbleStyle.incoming()
            UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatTextBubbleStyle.outgoing()
            UIKitConstants.MessageBubbleAlignment.CENTER -> CometChatTextBubbleStyle.default()
        }
        return if (messageBubbleStyle != null) {
            mergeWithBase(alignmentDefault, messageBubbleStyle)
        } else {
            alignmentDefault
        }
    }

    /**
     * Gets the default image bubble style based on alignment.
     *
     * @param alignment The bubble alignment
     * @return The appropriate style variant (incoming, outgoing, or default)
     */
    @Composable
    private fun getDefaultImageBubbleStyle(
        alignment: UIKitConstants.MessageBubbleAlignment,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ): CometChatImageBubbleStyle {
        val alignmentDefault = when (alignment) {
            UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatImageBubbleStyle.incoming()
            UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatImageBubbleStyle.outgoing()
            UIKitConstants.MessageBubbleAlignment.CENTER -> CometChatImageBubbleStyle.default()
        }
        return if (messageBubbleStyle != null) {
            mergeWithBase(alignmentDefault, messageBubbleStyle)
        } else {
            alignmentDefault
        }
    }

    /**
     * Gets the default video bubble style based on alignment.
     *
     * @param alignment The bubble alignment
     * @return The appropriate style variant (incoming, outgoing, or default)
     */
    @Composable
    private fun getDefaultVideoBubbleStyle(
        alignment: UIKitConstants.MessageBubbleAlignment,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ): CometChatVideoBubbleStyle {
        val alignmentDefault = when (alignment) {
            UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatVideoBubbleStyle.incoming()
            UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatVideoBubbleStyle.outgoing()
            UIKitConstants.MessageBubbleAlignment.CENTER -> CometChatVideoBubbleStyle.default()
        }
        return if (messageBubbleStyle != null) {
            mergeWithBase(alignmentDefault, messageBubbleStyle)
        } else {
            alignmentDefault
        }
    }

    /**
     * Gets the default audio bubble style based on alignment.
     *
     * @param alignment The bubble alignment
     * @return The appropriate style variant (incoming, outgoing, or default)
     */
    @Composable
    private fun getDefaultAudioBubbleStyle(
        alignment: UIKitConstants.MessageBubbleAlignment,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ): CometChatAudioBubbleStyle {
        val alignmentDefault = when (alignment) {
            UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatAudioBubbleStyle.incoming()
            UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatAudioBubbleStyle.outgoing()
            UIKitConstants.MessageBubbleAlignment.CENTER -> CometChatAudioBubbleStyle.default()
        }
        return if (messageBubbleStyle != null) {
            mergeWithBase(alignmentDefault, messageBubbleStyle)
        } else {
            alignmentDefault
        }
    }

    /**
     * Gets the default file bubble style based on alignment.
     *
     * @param alignment The bubble alignment
     * @return The appropriate style variant (incoming, outgoing, or default)
     */
    @Composable
    private fun getDefaultFileBubbleStyle(
        alignment: UIKitConstants.MessageBubbleAlignment,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ): CometChatFileBubbleStyle {
        val alignmentDefault = when (alignment) {
            UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatFileBubbleStyle.incoming()
            UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatFileBubbleStyle.outgoing()
            UIKitConstants.MessageBubbleAlignment.CENTER -> CometChatFileBubbleStyle.default()
        }
        // Always merge (ENG-39093): the bare per-type style leaves wrapper props such as
        // cornerRadius as UNSET_DP, and CometChatFileBubble feeds cornerRadius straight into
        // RoundedCornerShape, which throws on an unspecified Dp at draw time. With no caller
        // base style, fall back to the message-bubble defaults instead of skipping the merge.
        return mergeWithBase(alignmentDefault, messageBubbleStyle ?: CometChatMessageBubbleStyle.default())
    }

    /**
     * Gets the default multi-attachment images bubble style based on alignment.
     *
     * @param alignment The bubble alignment
     * @return The appropriate style variant (incoming, outgoing, or default)
     */
    @Composable
    private fun getDefaultImagesBubbleStyle(
        alignment: UIKitConstants.MessageBubbleAlignment,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ): CometChatImagesBubbleStyle {
        val alignmentDefault = when (alignment) {
            UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatImagesBubbleStyle.incoming()
            UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatImagesBubbleStyle.outgoing()
            UIKitConstants.MessageBubbleAlignment.CENTER -> CometChatImagesBubbleStyle.default()
        }
        return if (messageBubbleStyle != null) {
            mergeWithBase(alignmentDefault, messageBubbleStyle)
        } else {
            alignmentDefault
        }
    }

    /**
     * Gets the default multi-attachment videos bubble style based on alignment.
     *
     * @param alignment The bubble alignment
     * @return The appropriate style variant (incoming, outgoing, or default)
     */
    @Composable
    private fun getDefaultVideosBubbleStyle(
        alignment: UIKitConstants.MessageBubbleAlignment,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ): CometChatVideosBubbleStyle {
        val alignmentDefault = when (alignment) {
            UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatVideosBubbleStyle.incoming()
            UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatVideosBubbleStyle.outgoing()
            UIKitConstants.MessageBubbleAlignment.CENTER -> CometChatVideosBubbleStyle.default()
        }
        return if (messageBubbleStyle != null) {
            mergeWithBase(alignmentDefault, messageBubbleStyle)
        } else {
            alignmentDefault
        }
    }

    /**
     * Audio-file card colours taken from an audio bubble style (ENG-58568): play glyph, button and
     * seek fill/track. The pause glyph tint goes through [LocalAudiosPauseIconTint].
     */
    internal fun deriveAudiosBubbleStyle(
        audioStyle: CometChatAudioBubbleStyle,
        base: CometChatAudiosBubbleStyle,
        audioDefaults: CometChatAudioBubbleStyle
    ): CometChatAudiosBubbleStyle {
        val (played, unplayed) = resolveAudioWaveColors(audioStyle, audioDefaults)
        return base.copy(
            playButtonBackgroundColor = audioStyle.buttonBackgroundColor,
            playIconTint = audioStyle.playIconTint,
            seekFillColor = played,
            seekTrackColor = unplayed,
            durationTextColor = audioStyle.customisedColor(CometChatAudioBubbleStyle::durationTextColor, base.durationTextColor),
            durationTextStyle = customised(audioStyle.durationTextStyle, audioDefaults.durationTextStyle, base.durationTextStyle)
        )
    }

    /**
     * [value] when the developer changed it from the single-bubble [default], else the grid's
     * own [fallback] — so an untouched single style never repaints the grid with its defaults.
     */
    private fun <T> customised(value: T, default: T, fallback: T): T =
        if (value != default) value else fallback

    /** [customised] for a colour: [color] when the app set it, else the grid's own [fallback]. */
    private fun <S : CometChatMessageBubbleStyle> S.customisedColor(color: KProperty1<S, Color>, fallback: Color): Color =
        if (isDefault(color)) fallback else color.get(this)

    @Composable
    internal fun imageBubbleAlignmentDefault(alignment: UIKitConstants.MessageBubbleAlignment): CometChatImageBubbleStyle =
        if (alignment == UIKitConstants.MessageBubbleAlignment.RIGHT) CometChatImageBubbleStyle.outgoing()
        else CometChatImageBubbleStyle.incoming()

    @Composable
    internal fun videoBubbleAlignmentDefault(alignment: UIKitConstants.MessageBubbleAlignment): CometChatVideoBubbleStyle =
        if (alignment == UIKitConstants.MessageBubbleAlignment.RIGHT) CometChatVideoBubbleStyle.outgoing()
        else CometChatVideoBubbleStyle.incoming()

    @Composable
    internal fun fileBubbleAlignmentDefault(alignment: UIKitConstants.MessageBubbleAlignment): CometChatFileBubbleStyle =
        if (alignment == UIKitConstants.MessageBubbleAlignment.RIGHT) CometChatFileBubbleStyle.outgoing()
        else CometChatFileBubbleStyle.incoming()

    /** Image grid style carrying the values customised on a single [imageStyle]. */
    internal fun deriveImagesBubbleStyle(
        imageStyle: CometChatImageBubbleStyle,
        base: CometChatImagesBubbleStyle,
        imageDefaults: CometChatImageBubbleStyle
    ): CometChatImagesBubbleStyle = base.copy(
        tileCornerRadius = customised(imageStyle.imageCornerRadius, imageDefaults.imageCornerRadius, base.tileCornerRadius),
        gridSpacing = customised(imageStyle.gridSpacing, imageDefaults.gridSpacing, base.gridSpacing),
        moreOverlayBackgroundColor = customised(imageStyle.moreOverlayBackgroundColor, imageDefaults.moreOverlayBackgroundColor, base.moreOverlayBackgroundColor),
        moreOverlayTextColor = customised(imageStyle.moreOverlayTextColor, imageDefaults.moreOverlayTextColor, base.moreOverlayTextColor),
        moreOverlayTextStyle = customised(imageStyle.moreOverlayTextStyle, imageDefaults.moreOverlayTextStyle, base.moreOverlayTextStyle),
        captionTextColor = imageStyle.customisedColor(CometChatImageBubbleStyle::captionTextColor, base.captionTextColor),
        captionTextStyle = customised(imageStyle.captionTextStyle, imageDefaults.captionTextStyle, base.captionTextStyle)
    )

    /** Video grid style carrying the values customised on a single [videoStyle]. */
    internal fun deriveVideosBubbleStyle(
        videoStyle: CometChatVideoBubbleStyle,
        base: CometChatVideosBubbleStyle,
        videoDefaults: CometChatVideoBubbleStyle
    ): CometChatVideosBubbleStyle = base.copy(
        tileCornerRadius = customised(videoStyle.videoCornerRadius, videoDefaults.videoCornerRadius, base.tileCornerRadius),
        gridSpacing = customised(videoStyle.gridSpacing, videoDefaults.gridSpacing, base.gridSpacing),
        moreOverlayBackgroundColor = customised(videoStyle.moreOverlayBackgroundColor, videoDefaults.moreOverlayBackgroundColor, base.moreOverlayBackgroundColor),
        moreOverlayTextColor = customised(videoStyle.moreOverlayTextColor, videoDefaults.moreOverlayTextColor, base.moreOverlayTextColor),
        moreOverlayTextStyle = customised(videoStyle.moreOverlayTextStyle, videoDefaults.moreOverlayTextStyle, base.moreOverlayTextStyle),
        playIconTint = customised(videoStyle.playIconTint, videoDefaults.playIconTint, base.playIconTint),
        playBadgeBackgroundColor = videoStyle.customisedColor(CometChatVideoBubbleStyle::playIconBackgroundColor, base.playBadgeBackgroundColor),
        captionTextColor = videoStyle.customisedColor(CometChatVideoBubbleStyle::captionTextColor, base.captionTextColor),
        captionTextStyle = customised(videoStyle.captionTextStyle, videoDefaults.captionTextStyle, base.captionTextStyle)
    )

    /** File-card style carrying the values customised on a single [fileStyle]. */
    internal fun deriveFilesBubbleStyle(
        fileStyle: CometChatFileBubbleStyle,
        base: CometChatFilesBubbleStyle,
        fileDefaults: CometChatFileBubbleStyle
    ): CometChatFilesBubbleStyle = base.copy(
        itemSpacing = customised(fileStyle.itemSpacing, fileDefaults.itemSpacing, base.itemSpacing),
        fileIconBackgroundColor = customised(fileStyle.fileIconBackgroundColor, fileDefaults.fileIconBackgroundColor, base.fileIconBackgroundColor),
        fileIconCornerRadius = customised(fileStyle.fileIconCornerRadius, fileDefaults.fileIconCornerRadius, base.fileIconCornerRadius),
        fileIconSize = customised(fileStyle.fileIconSize, fileDefaults.fileIconSize, base.fileIconSize),
        titleTextColor = fileStyle.customisedColor(CometChatFileBubbleStyle::titleTextColor, base.titleTextColor),
        titleTextStyle = customised(fileStyle.titleTextStyle, fileDefaults.titleTextStyle, base.titleTextStyle),
        subtitleTextColor = fileStyle.customisedColor(CometChatFileBubbleStyle::subtitleTextColor, base.subtitleTextColor),
        subtitleTextStyle = customised(fileStyle.subtitleTextStyle, fileDefaults.subtitleTextStyle, base.subtitleTextStyle),
        downloadIconTint = fileStyle.customisedColor(CometChatFileBubbleStyle::downloadIconTint, base.downloadIconTint)
    )

    /**
     * Gets the default multi-attachment audios bubble style based on alignment.
     *
     * @param alignment The bubble alignment
     * @return The appropriate style variant (incoming, outgoing, or default)
     */
    @Composable
    private fun getDefaultAudiosBubbleStyle(
        alignment: UIKitConstants.MessageBubbleAlignment,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ): CometChatAudiosBubbleStyle {
        val alignmentDefault = when (alignment) {
            UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatAudiosBubbleStyle.incoming()
            UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatAudiosBubbleStyle.outgoing()
            UIKitConstants.MessageBubbleAlignment.CENTER -> CometChatAudiosBubbleStyle.default()
        }
        return if (messageBubbleStyle != null) {
            mergeWithBase(alignmentDefault, messageBubbleStyle)
        } else {
            alignmentDefault
        }
    }

    /**
     * Gets the default multi-attachment files bubble style based on alignment.
     *
     * @param alignment The bubble alignment
     * @return The appropriate style variant (incoming, outgoing, or default)
     */
    @Composable
    private fun getDefaultFilesBubbleStyle(
        alignment: UIKitConstants.MessageBubbleAlignment,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ): CometChatFilesBubbleStyle {
        val alignmentDefault = when (alignment) {
            UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatFilesBubbleStyle.incoming()
            UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatFilesBubbleStyle.outgoing()
            UIKitConstants.MessageBubbleAlignment.CENTER -> CometChatFilesBubbleStyle.default()
        }
        return if (messageBubbleStyle != null) {
            mergeWithBase(alignmentDefault, messageBubbleStyle)
        } else {
            alignmentDefault
        }
    }

    /**
     * Gets the default delete bubble style based on alignment.
     *
     * @param alignment The bubble alignment
     * @return The appropriate style variant (incoming, outgoing, or default)
     */
    @Composable
    private fun getDefaultDeleteBubbleStyle(
        alignment: UIKitConstants.MessageBubbleAlignment,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ): CometChatDeleteBubbleStyle {
        val alignmentDefault = when (alignment) {
            UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatDeleteBubbleStyle.incoming()
            UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatDeleteBubbleStyle.outgoing()
            UIKitConstants.MessageBubbleAlignment.CENTER -> CometChatDeleteBubbleStyle.default()
        }
        return if (messageBubbleStyle != null) {
            mergeWithBase(alignmentDefault, messageBubbleStyle)
        } else {
            alignmentDefault
        }
    }

    /**
     * Gets the default action bubble style based on alignment.
     *
     * @param alignment The bubble alignment
     * @return The appropriate style variant (incoming, outgoing, or default)
     */
    @Composable
    private fun getDefaultActionBubbleStyle(
        alignment: UIKitConstants.MessageBubbleAlignment,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ): CometChatActionBubbleStyle {
        val alignmentDefault = when (alignment) {
            UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatActionBubbleStyle.incoming()
            UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatActionBubbleStyle.outgoing()
            UIKitConstants.MessageBubbleAlignment.CENTER -> CometChatActionBubbleStyle.default()
        }
        return if (messageBubbleStyle != null) {
            mergeWithBase(alignmentDefault, messageBubbleStyle)
        } else {
            alignmentDefault
        }
    }

    /**
     * Gets the default call action bubble style based on alignment.
     *
     * @param alignment The bubble alignment
     * @return The appropriate style variant (incoming, outgoing, or default)
     */
    @Composable
    private fun getDefaultCallActionBubbleStyle(
        alignment: UIKitConstants.MessageBubbleAlignment,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ): CometChatCallActionBubbleStyle {
        val alignmentDefault = when (alignment) {
            UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatCallActionBubbleStyle.incoming()
            UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatCallActionBubbleStyle.outgoing()
            UIKitConstants.MessageBubbleAlignment.CENTER -> CometChatCallActionBubbleStyle.default()
        }
        return if (messageBubbleStyle != null) {
            mergeWithBase(alignmentDefault, messageBubbleStyle)
        } else {
            alignmentDefault
        }
    }

    /**
     * Gets the default meet call bubble style based on alignment.
     *
     * @param alignment The bubble alignment
     * @return The appropriate style variant (incoming, outgoing, or default)
     */
    @Composable
    private fun getDefaultMeetCallBubbleStyle(
        alignment: UIKitConstants.MessageBubbleAlignment,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ): CometChatMeetCallBubbleStyle {
        val alignmentDefault = when (alignment) {
            UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatMeetCallBubbleStyle.incoming()
            UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatMeetCallBubbleStyle.outgoing()
            UIKitConstants.MessageBubbleAlignment.CENTER -> CometChatMeetCallBubbleStyle.default()
        }
        return if (messageBubbleStyle != null) {
            mergeWithBase(alignmentDefault, messageBubbleStyle)
        } else {
            alignmentDefault
        }
    }

    // ========================================================================
    // Placeholder implementations for other message types
    // These will be fully implemented in subsequent tasks (1.4, 1.5, 1.6)
    // ========================================================================

    /**
     * Renders deleted message bubble.
     *
     * This method is called when a message has deletedAt > 0, indicating
     * the message was deleted. It renders a CometChatDeleteBubble with
     * appropriate styling based on alignment.
     *
     * @param message The deleted message to render
     * @param alignment The bubble alignment (LEFT, RIGHT, CENTER)
     * @param styles Container holding all bubble style overrides
     */
    // ENG-38656: pre-existing ComposableNaming convention across the render* family
    // (out of scope for this i18n ticket); suppressed to keep the lint gate green.
    @Suppress("ComposableNaming")
    @Composable
    private fun renderDeleteBubble(
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        styles: BubbleStyles,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ) {
        // Use provided style or fall back to alignment-based default
        val effectiveStyle = styles.deleteBubbleStyle ?: getDefaultDeleteBubbleStyle(alignment, messageBubbleStyle)
        CometChatDeleteBubble(
            message = message,
            alignment = alignment,
            style = effectiveStyle
        )
    }

    /**
     * Renders action message bubble (group member events).
     *
     * This method handles messages with category "action" and type "groupMember".
     * Action messages are system messages that indicate group membership changes
     * like "User joined the group" or "User was removed from the group".
     *
     * @param message The action message to render (must be category "action")
     * @param alignment The bubble alignment (LEFT, RIGHT, CENTER)
     * @param styles Container holding all bubble style overrides
     * @return true if content was rendered, false if type is unknown or cast fails
     */
    @Composable
    private fun renderActionMessage(
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        styles: BubbleStyles,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ): Boolean {
        // Only handle groupMember type for action category
        if (message.type != CometChatConstants.ActionKeys.ACTION_TYPE_GROUP_MEMBER) {
            return false
        }

        // Safe cast to Action
        val actionMessage = message as? Action
        if (actionMessage == null) {
            logCastFailure(message, "Action")
            return false
        }

        // Use provided style or fall back to alignment-based default
        val effectiveStyle = styles.actionBubbleStyle ?: getDefaultActionBubbleStyle(alignment, messageBubbleStyle)

        CometChatActionBubble(
            message = actionMessage,
            style = effectiveStyle
        )
        return true
    }

    /**
     * Renders call message bubble (audio/video calls).
     *
     * This method handles messages with category "call" and types "audio" or "video".
     * Call messages display call-related information like incoming, outgoing, or missed calls.
     *
     * @param message The call message to render (must be category "call")
     * @param alignment The bubble alignment (LEFT, RIGHT, CENTER)
     * @param styles Container holding all bubble style overrides
     * @return true if content was rendered, false if type is unknown or cast fails
     */
    @Composable
    private fun renderCallMessage(
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        styles: BubbleStyles,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ): Boolean {
        // Only handle audio and video types for call category
        if (message.type != CometChatConstants.CALL_TYPE_AUDIO &&
            message.type != CometChatConstants.CALL_TYPE_VIDEO
        ) {
            return false
        }

        // Safe cast to Call
        val callMessage = message as? Call
        if (callMessage == null) {
            logCastFailure(message, "Call")
            return false
        }

        // Use provided style or fall back to alignment-based default
        val effectiveStyle = styles.callActionBubbleStyle ?: getDefaultCallActionBubbleStyle(alignment, messageBubbleStyle)

        CometChatCallActionBubble(
            message = callMessage,
            style = effectiveStyle
        )
        return true
    }

    /**
     * Renders meeting message bubble.
     *
     * This method handles messages with category "meeting" and type "meeting".
     * Meeting messages display meeting/call invitation information with a "Join" button.
     *
     * @param message The meeting message to render (must be category "meeting")
     * @param alignment The bubble alignment (LEFT, RIGHT, CENTER)
     * @param styles Container holding all bubble style overrides
     * @param onLongClick Callback when the bubble is long-pressed
     * @return true if content was rendered, false if type is unknown or cast fails
     */
    @Composable
    private fun renderMeetingMessage(
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        styles: BubbleStyles,
        messageBubbleStyle: CometChatMessageBubbleStyle?,
        onLongClick: (() -> Unit)? = null
    ): Boolean {
        // Only handle meeting type
        if (message.type != UIKitConstants.MessageType.MEETING) {
            return false
        }

        // Safe cast to CustomMessage
        val customMessage = message as? CustomMessage
        if (customMessage == null) {
            logCastFailure(message, "CustomMessage")
            return false
        }

        // Use provided style or fall back to alignment-based default
        val effectiveStyle = styles.meetCallBubbleStyle ?: getDefaultMeetCallBubbleStyle(alignment, messageBubbleStyle)

        val context = LocalContext.current

        CometChatMeetCallBubble(
            message = customMessage,
            alignment = alignment,
            style = effectiveStyle,
            onJoinClick = { _ ->
                CometChatCallActivity.launchConferenceCallScreen(
                    context = context,
                    baseMessage = customMessage
                )
            },
            onLongClick = onLongClick
        )
        return true
    }

    /**
     * Renders custom extension message bubbles (polls, stickers, document, whiteboard).
     *
     * This method handles messages with category "custom" and the following types:
     * - polls: Renders CometChatPollBubble for interactive poll messages
     * - extension_sticker: Renders CometChatStickerBubble for sticker messages
     * - document: Renders CometChatCollaborativeBubble for collaborative document messages
     * - whiteboard: Renders CometChatCollaborativeBubble for collaborative whiteboard messages
     *
     * @param message The custom message to render (must be category "custom")
     * @param alignment The bubble alignment (LEFT, RIGHT, CENTER)
     * @param styles Container holding all bubble style overrides
     * @param onLongClick Callback when the bubble is long-pressed
     * @return true if content was rendered, false if type is unknown or cast fails
     */
    @Composable
    private fun renderCustomMessage(
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        styles: BubbleStyles,
        messageBubbleStyle: CometChatMessageBubbleStyle?,
        onLongClick: (() -> Unit)? = null
    ): Boolean {
        when (message.type) {
            EXTENSION_POLLS -> {
                // Safe cast to CustomMessage
                val customMessage = message as? CustomMessage
                if (customMessage == null) {
                    logCastFailure(message, "CustomMessage")
                    return false
                }
                // Use provided style or fall back to alignment-based default
                val effectiveStyle = styles.pollBubbleStyle ?: getDefaultPollBubbleStyle(alignment, messageBubbleStyle)
                CometChatPollBubble(
                    message = customMessage,
                    alignment = alignment,
                    style = effectiveStyle,
                    onLongClick = onLongClick
                )
            }
            EXTENSION_STICKER -> {
                // Safe cast to CustomMessage
                val customMessage = message as? CustomMessage
                if (customMessage == null) {
                    logCastFailure(message, "CustomMessage")
                    return false
                }
                // Use provided style or fall back to alignment-based default
                val effectiveStyle = styles.stickerBubbleStyle ?: getDefaultStickerBubbleStyle(alignment, messageBubbleStyle)
                CometChatStickerBubble(
                    message = customMessage,
                    alignment = alignment,
                    style = effectiveStyle,
                    onLongClick = onLongClick
                )
            }
            EXTENSION_DOCUMENT, EXTENSION_WHITEBOARD -> {
                // Safe cast to CustomMessage
                val customMessage = message as? CustomMessage
                if (customMessage == null) {
                    logCastFailure(message, "CustomMessage")
                    return false
                }
                // Use provided style or fall back to alignment-based default
                val effectiveStyle = styles.collaborativeBubbleStyle ?: getDefaultCollaborativeBubbleStyle(alignment, messageBubbleStyle)
                CometChatCollaborativeBubble(
                    message = customMessage,
                    alignment = alignment,
                    style = effectiveStyle,
                    onLongClick = onLongClick
                )
            }
            else -> return false
        }
        return true
    }

    // ========================================================================
    // Card message rendering
    // ========================================================================

    /**
     * Renders a developer card message bubble (category "card").
     *
     * Delegates to [CometChatCardBubble] composable which handles the card payload,
     * fallback text, and action forwarding.
     *
     * @param message The CardMessage to render
     * @param alignment The bubble alignment
     * @param styles Container holding all bubble style overrides
     * @param messageBubbleStyle Optional message bubble style override
     * @return true if content was rendered, false if the message type is unrecognized
     */
    @Composable
    private fun renderCardMessage(
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        styles: BubbleStyles,
        messageBubbleStyle: CometChatMessageBubbleStyle?,
        onLongClick: (() -> Unit)? = null
    ): Boolean {
        val cardMessage = message as? com.cometchat.chat.models.CardMessage ?: return false

        com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatCardBubble(
            message = cardMessage,
            alignment = alignment,
            onLongClick = onLongClick
        )
        return true
    }

    // ========================================================================
    // AI Assistant message rendering
    // ========================================================================

    /**
     * Renders an AI assistant message bubble for agentic and stream categories.
     *
     * This function handles both:
     * - `AIAssistantMessage` (category "agentic") — completed AI responses
     * - `StreamMessage` (category "stream_message") — in-progress streaming responses
     *
     * Both message types are rendered using [CometChatAIAssistantBubble].
     * The style is resolved from [BubbleStyles.aiAssistantBubbleStyle], falling back
     * to [CometChatAIAssistantBubbleStyle.incoming] when no override is provided.
     *
     * Note: `StreamMessage` extends `AIAssistantMessage`, so the `is StreamMessage`
     * check must come first to avoid the `is AIAssistantMessage` branch matching both.
     *
     * @param message The message to render (expected to be AIAssistantMessage or StreamMessage)
     * @param alignment The bubble alignment (LEFT, RIGHT, CENTER)
     * @param styles Container holding all bubble style overrides
     * @return true if content was rendered, false if the message type is unrecognized
     */
    @Composable
    private fun renderAIAssistantMessage(
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        styles: BubbleStyles
    ): Boolean {
        val style = styles.aiAssistantBubbleStyle ?: CometChatAIAssistantBubbleStyle.incoming()
        when (message) {
            is StreamMessage -> CometChatAIAssistantBubble(streamMessage = message, style = style)
            is AIAssistantMessage -> CometChatAIAssistantBubble(aiAssistantMessage = message, style = style)
            else -> return false
        }
        return true
    }

    // ========================================================================
    // Default style helpers for custom extension messages
    // ========================================================================

    /**
     * Gets the default poll bubble style based on alignment.
     *
     * @param alignment The bubble alignment
     * @return The appropriate style variant (incoming, outgoing, or default)
     */
    @Composable
    private fun getDefaultPollBubbleStyle(
        alignment: UIKitConstants.MessageBubbleAlignment,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ): CometChatPollBubbleStyle {
        val alignmentDefault = when (alignment) {
            UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatPollBubbleStyle.incoming()
            UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatPollBubbleStyle.outgoing()
            UIKitConstants.MessageBubbleAlignment.CENTER -> CometChatPollBubbleStyle.default()
        }
        return if (messageBubbleStyle != null) {
            mergeWithBase(alignmentDefault, messageBubbleStyle)
        } else {
            alignmentDefault
        }
    }

    /**
     * Gets the default sticker bubble style based on alignment.
     *
     * @param alignment The bubble alignment
     * @return The appropriate style variant (incoming, outgoing, or default)
     */
    @Composable
    private fun getDefaultStickerBubbleStyle(
        alignment: UIKitConstants.MessageBubbleAlignment,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ): CometChatStickerBubbleStyle {
        val alignmentDefault = when (alignment) {
            UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatStickerBubbleStyle.incoming()
            UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatStickerBubbleStyle.outgoing()
            UIKitConstants.MessageBubbleAlignment.CENTER -> CometChatStickerBubbleStyle.default()
        }
        return if (messageBubbleStyle != null) {
            mergeWithBase(alignmentDefault, messageBubbleStyle)
        } else {
            alignmentDefault
        }
    }

    /**
     * Gets the default collaborative bubble style based on alignment.
     *
     * @param alignment The bubble alignment
     * @return The appropriate style variant (incoming, outgoing, or default)
     */
    @Composable
    private fun getDefaultCollaborativeBubbleStyle(
        alignment: UIKitConstants.MessageBubbleAlignment,
        messageBubbleStyle: CometChatMessageBubbleStyle?
    ): CometChatCollaborativeBubbleStyle {
        val alignmentDefault = when (alignment) {
            UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatCollaborativeBubbleStyle.incoming()
            UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatCollaborativeBubbleStyle.outgoing()
            UIKitConstants.MessageBubbleAlignment.CENTER -> CometChatCollaborativeBubbleStyle.default()
        }
        return if (messageBubbleStyle != null) {
            mergeWithBase(alignmentDefault, messageBubbleStyle)
        } else {
            alignmentDefault
        }
    }

    // ========================================================================
    // Default Slot View Composables
    // ========================================================================

    /**
     * Default leading view that renders the sender's avatar.
     *
     * Displays a 32×32dp circular [CometChatAvatar] with the sender's image and name.
     * Applies 8dp end margin for LEFT alignment, 8dp start margin for RIGHT.
     * Uses cornerRadius of 16dp (50% of 32dp) to ensure circular shape.
     *
     * @param message The message whose sender avatar to display
     * @param alignment The bubble alignment
     * @param style The bubble style (unused here but kept for API consistency)
     */
    @Composable
    fun DefaultLeadingView(
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        style: CometChatMessageBubbleStyle,
        // avatarStyle set on the incoming/outgoing bubble style (per-type styles cannot carry it)
        avatarStyle: CometChatAvatarStyle? = null
    ) {
        val sender = message.sender
        // Apply padding first (as margin), then size - this ensures the avatar is not cut off
        val avatarModifier = when (alignment) {
            UIKitConstants.MessageBubbleAlignment.LEFT -> Modifier
                .padding(end = 8.dp)
                .size(32.dp)
            UIKitConstants.MessageBubbleAlignment.RIGHT -> Modifier
                .padding(start = 8.dp)
                .size(32.dp)
            else -> Modifier.size(32.dp)
        }

        // Use sender name if available, otherwise use a placeholder
        // This handles cases where sender might be null (e.g., some custom messages)
        val displayName = sender?.name?.takeIf { it.isNotEmpty() } ?: "?"
        
        // Use cornerRadius of 16dp (50% of 32dp size) to ensure circular avatar
        CometChatAvatar(
            modifier = avatarModifier,
            name = displayName,
            avatarUrl = sender?.avatar,
            style = avatarStyle ?: style.avatarStyle ?: CometChatAvatarStyle.default(cornerRadius = 16.dp)
        )
    }

    /**
     * Default header view that renders the sender name and message time.
     *
     * Shows a single-line sender name (max 240dp, ellipsis) followed by a
     * [CometChatDate] with [Pattern.TIME] and 5dp start margin.
     * The entire row has 4dp bottom padding.
     *
     * Note: Sender name is never shown for outgoing (RIGHT alignment) messages.
     *
     * @param message The message to display header for
     * @param alignment The bubble alignment
     * @param style The bubble style providing sender name color/typography
     * @param showName Whether to show the sender name (ignored for RIGHT alignment)
     * @param showTime Whether to show the time
     * @param timeFormat Optional custom time format pattern (e.g. "HH:mm") for the timestamp
     * @param dateTimeFormatter Optional callback for advanced timestamp formatting; takes sentAt (seconds) and returns formatted string
     */
    @Composable
    fun DefaultHeaderView(
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        style: CometChatMessageBubbleStyle,
        showName: Boolean = true,
        showTime: Boolean = true,
        timeFormat: String? = null,
        dateTimeFormatter: ((Long) -> String)? = null,
        // dateStyle set on the incoming/outgoing bubble style; null keeps the default time look
        dateStyle: DateStyle? = null
    ) {
        // Sender name is only shown for group conversations with non-RIGHT alignment
        val shouldShowName = showName
            && alignment != UIKitConstants.MessageBubbleAlignment.RIGHT
            && message.receiverType == CometChatConstants.RECEIVER_TYPE_GROUP
        
        // Don't render anything if both name and time are hidden
        if (!shouldShowName && !showTime) return
        
        Row(
            modifier = Modifier.padding(bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (shouldShowName) {
                Text(
                    text = message.sender?.name ?: "",
                    color = style.senderNameTextColor,
                    style = style.senderNameTextStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 240.dp)
                )
            }
            if (showTime) {
                // When dateTimeFormatter is provided, use it to format the timestamp
                // When timeFormat is provided, use it as the time pattern
                // Otherwise, use the default CometChatDate pattern
                val customDateString = if (dateTimeFormatter != null && message.sentAt > 0) {
                    dateTimeFormatter(message.sentAt)
                } else {
                    null
                }

                val headerDateStyle = dateStyle ?: style.dateStyle
                if (headerDateStyle != null) {
                    CometChatDate(
                        timestamp = message.sentAt,
                        pattern = Pattern.TIME,
                        timePattern = timeFormat ?: defaultTimePattern(),
                        customDateString = customDateString,
                        style = headerDateStyle,
                        modifier = if (shouldShowName) Modifier.padding(start = 5.dp) else Modifier
                    )
                } else {
                    CometChatDate(
                        timestamp = message.sentAt,
                        pattern = Pattern.TIME,
                        timePattern = timeFormat ?: defaultTimePattern(),
                        customDateString = customDateString,
                        modifier = if (shouldShowName) Modifier.padding(start = 5.dp) else Modifier
                    )
                }
            }
        }
    }

    /**
     * Default status info view that renders the message time and delivery receipt.
     *
     * Shows a [CometChatDate] (time) and [CometChatReceipts] in a horizontal row.
     * The status info is aligned to the end (right side) of the bubble, matching
     * the XML layout's `android:layout_gravity="bottom|end"`.
     * 
     * Background styling:
     * - For sticker messages (category "custom", type "extension_sticker"): Shows a
     *   semi-transparent background (60% opacity) with rounded corners
     * - For all other message types: No background, just the time and receipt
     *
     * @param message The message to display status for
     * @param alignment The bubble alignment
     * @param style The bubble style containing timestamp color and style
     * @param showReceipt Whether to show the receipt indicator
     * @param showTime Whether to show the time
     * @param hideReceipts When true, hides the receipt indicator regardless of message state
     * @param timeFormat Optional custom time format pattern (e.g. "HH:mm") for the timestamp
     * @param dateTimeFormatter Optional callback for advanced timestamp formatting; takes sentAt (seconds) and returns formatted string
     * @param receiptStyle Optional receipt style that takes precedence over [style]'s
     *   `messageReceiptStyle`. Per-bubble-type styles cannot carry `messageReceiptStyle`, so the
     *   caller passes the base bubble style's value when a content style has been merged in.
     */
    @Composable
    fun DefaultStatusInfoView(
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        style: CometChatMessageBubbleStyle,
        showReceipt: Boolean = true,
        showTime: Boolean = true,
        hideReceipts: Boolean = false,
        timeFormat: String? = null,
        dateTimeFormatter: ((Long) -> String)? = null,
        receiptStyle: CometChatReceiptsStyle? = null,
        // dateStyle set on the incoming/outgoing bubble style; the timestamp colour still applies
        // when it leaves textColor / textStyle unset.
        dateStyle: DateStyle? = null
    ) {
        val shouldHideReceipt = hideReceipts || MessageReceiptUtils.shouldHideReceipt(message)
        val receipt = MessageReceiptUtils.getMessageReceipt(message)
        
        // Only show background for sticker messages (custom category with sticker type)
        val isSticker = message.category == "custom" && message.type == "extension_sticker"

        // The per-type multi-attachment bubbles end with 0 bottom padding ("the timestamp row
        // below provides the gap"), so this row's extra top inset would double the gap under
        // their grid/caption — collapse it for them (the Views module collapses the status
        // row's 4dp top margin the same way).
        val onPerTypeMediaBubble = LocalEnableMultipleAttachments.current &&
            message.category == CometChatConstants.CATEGORY_MESSAGE &&
            (message.type == CometChatConstants.MESSAGE_TYPE_IMAGE ||
                message.type == CometChatConstants.MESSAGE_TYPE_VIDEO ||
                message.type == CometChatConstants.MESSAGE_TYPE_AUDIO ||
                message.type == CometChatConstants.MESSAGE_TYPE_FILE)

        // Status info view - renders the timestamp and receipt.
        // Alignment to the end of the bubble is handled by the parent (CometChatMessageBubble)
        // which wraps this in a Box with Alignment.End.
        Row(
            modifier = Modifier
                .padding(start = 4.dp, top = if (onPerTypeMediaBubble) 0.dp else 4.dp, end = 4.dp, bottom = 4.dp)
                .then(
                    if (isSticker) {
                        Modifier
                            .background(
                                color = CometChatTheme.colorScheme.backgroundColor2.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    } else {
                        Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    }
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Pinned / saved indicators lead the footer: [pin][saved] • [time][receipt]. Each shows
            // when its attribute is present; the separator dot shows when either is. Tint follows the
            // timestamp colour (white on outgoing, neutral on incoming). Deleted messages never show
            // them — the tombstone bubble should not advertise a pin/save state.
            val indicatorTint = style.timestampTextColor
            val showPinSaveIndicators = message.deletedAt == 0L
            if (showPinSaveIndicators && message.isPinned) {
                Icon(
                    painter = painterResource(id = com.cometchat.uikit.core.R.drawable.cometchat_ic_pin_filled),
                    contentDescription = stringResource(id = R.string.cometchat_pinned),
                    tint = indicatorTint,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(16.dp)
                )
            }
            if (showPinSaveIndicators && message.isSaved) {
                Icon(
                    painter = painterResource(id = com.cometchat.uikit.core.R.drawable.cometchat_ic_saved_filled),
                    contentDescription = stringResource(id = R.string.cometchat_saved),
                    tint = indicatorTint,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(16.dp)
                )
            }
            if (showPinSaveIndicators && (message.isPinned || message.isSaved)) {
                Box(
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(4.dp)
                        .background(color = indicatorTint, shape = CircleShape)
                )
            }
            if (showTime) {
                // When dateTimeFormatter is provided, use it to format the timestamp
                // When timeFormat is provided, use it as the time pattern
                // Otherwise, use the default CometChatDate pattern
                val customDateString = if (dateTimeFormatter != null && message.sentAt > 0) {
                    dateTimeFormatter(message.sentAt)
                } else {
                    null
                }

                CometChatDate(
                    timestamp = message.sentAt,
                    pattern = Pattern.TIME,
                    timePattern = timeFormat ?: defaultTimePattern(),
                    customDateString = customDateString,
                    style = timestampDateStyle(dateStyle ?: style.dateStyle, style)
                )
            }
            if (showReceipt && !shouldHideReceipt) {
                val baseReceiptStyle = receiptStyle
                    ?: style.messageReceiptStyle
                    ?: CometChatReceiptsStyle.default()
                // A sticker's outer bubble is transparent, so its timestamp uses the neutral
                // colour even on an outgoing message. The sent/delivered ticks must follow it —
                // the white outgoing tint is invisible against the light chip. Read keeps its own
                // highlight colour, which carries meaning and stays legible.
                val effectiveReceiptStyle = if (isSticker) {
                    baseReceiptStyle.copy(
                        waitIconTint = indicatorTint,
                        sentIconTint = indicatorTint,
                        deliveredIconTint = indicatorTint
                    )
                } else {
                    baseReceiptStyle
                }
                CometChatReceipts(
                    receipt = receipt,
                    modifier = Modifier.padding(start = 4.dp),
                    style = effectiveReceiptStyle
                )
            }
        }
    }

    /**
     * Default thread view that renders a thread icon and reply count.
     *
     * Shows a 16×16dp thread icon followed by "1 Reply" or "{count} Replies".
     * Renders nothing when `replyCount == 0` or the message is deleted.
     * The row has 4dp horizontal padding and 8dp top padding, and is clickable.
     *
     * @param message The message to display thread info for
     * @param alignment The bubble alignment
     * @param style The bubble style providing thread indicator color/typography
     * @param onThreadClick Callback when the thread indicator is clicked
     */
    @Composable
    fun DefaultThreadView(
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        style: CometChatMessageBubbleStyle,
        onThreadClick: ((BaseMessage) -> Unit)? = null
    ) {
        if (message.replyCount <= 0 || message.deletedAt != 0L) return

        val context = LocalContext.current
        val replyText = "${message.replyCount.toLocalizedString()} " + context.getString(
            if (message.replyCount == 1) R.string.cometchat_reply else R.string.cometchat_replies
        )

        Row(
            modifier = Modifier
                .clickable { onThreadClick?.invoke(message) }
                .padding(horizontal = 4.dp)
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.cometchat_ic_thread),
                contentDescription = stringResource(R.string.cometchat_a11y_thread_replies),
                tint = style.threadIndicatorIconTint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = replyText,
                color = style.threadIndicatorTextColor,
                style = style.threadIndicatorTextStyle,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }

    /**
     * Default reply view that renders a preview of the quoted message using
     * [CometChatMessagePreview].
     *
     * Renders the message preview only when the message has a non-null
     * `quotedMessage` and `deletedAt == 0`. The close icon is always hidden
     * in bubble context. The preview style is selected based on whether the
     * message sender matches the logged-in user (outgoing vs incoming).
     *
     * @param message The message containing the quoted message
     * @param alignment The bubble alignment
     * @param style The bubble style
     * @param textFormatters Text formatters for quoted text message content
     * @param incomingMessagePreviewStyle Optional style override for incoming message previews
     * @param outgoingMessagePreviewStyle Optional style override for outgoing message previews
     * @param onMessagePreviewClick Callback when the quoted message preview is tapped
     */
    @Composable
    fun DefaultReplyView(
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        style: CometChatMessageBubbleStyle,
        textFormatters: List<CometChatTextFormatter> = emptyList(),
        incomingMessagePreviewStyle: CometChatMessagePreviewStyle? = null,
        outgoingMessagePreviewStyle: CometChatMessagePreviewStyle? = null,
        onMessagePreviewClick: ((BaseMessage) -> Unit)? = null
    ) {
        val quotedMessage = message.quotedMessage ?: return
        if (message.deletedAt != 0L) return

        // Determine if outgoing based on logged-in user
        val isOutgoing = try {
            CometChatUIKit.getLoggedInUser()?.uid == message.sender?.uid
        } catch (e: Exception) {
            false
        }

        val previewStyle = if (isOutgoing) {
            outgoingMessagePreviewStyle ?: CometChatMessagePreviewStyle.outgoing()
        } else {
            incomingMessagePreviewStyle ?: CometChatMessagePreviewStyle.incoming()
        }

        CometChatMessagePreview(
            message = quotedMessage,
            style = previewStyle,
            showCloseIcon = false, // Always hidden in bubble context
            textFormatters = textFormatters,
            alignment = alignment,
            onClick = onMessagePreviewClick?.let { callback ->
                { callback(quotedMessage) }
            },
            modifier = Modifier.padding(4.dp) // Match kotlin-uikit's cometchat_margin_1
        )
    }

    /**
     * Default bottom view that renders a moderation indicator for disapproved messages.
     *
     * Shows a moderation notice only when the message is a [TextMessage] or
     * [MediaMessage] with moderation status "disapproved".
     *
     * **How wide the banner is allowed to make the bubble (ENG-39283).** The banner is a child of
     * the bubble's `Modifier.width(IntrinsicSize.Max)` content column
     * (`CometChatMessageBubble.kt:681`), so whatever it reports as its intrinsic width can widen the
     * bubble. For text that report is **capped** at [MODERATION_BANNER_MAX_WIDTH_FRACTION] of the
     * display width via [capIntrinsicWidth]: past the cap the bubble stops growing and the sentence
     * wraps instead. Media keeps [ignoreIntrinsicWidth] — a media bubble's width must keep coming
     * from the media.
     *
     * Only the *intrinsic* report is capped; measurement is passed through. So when the **message**
     * **text** is what makes the column wide — a long moderated message — the bubble still grows to
     * the ordinary maximum and the banner fills it. The cap bounds the banner's contribution, never
     * the message's.
     *
     * Both extremes were built and measured before this landed. Uncapped (ENG-39226) the banner's
     * single-line intrinsic width dragged a moderated `damn` to 76 % of the screen on one line.
     * Zeroed — `ignoreIntrinsicWidth` for text, rejected at `332f8f872` — the bubble collapsed to
     * its content and the sentence shattered into a narrow many-line column. Capped, it sits at
     * Kotlin's proportion with the sentence wrapped to about two lines.
     *
     * There is deliberately no `maxLines`. Kotlin's `android:maxLines="2"` is **not** inherited: a
     * line cap clips on a narrow bubble, which is the original ENG-39226 bug in miniature.
     *
     * A note on the reference layout, because the earlier version of this KDoc got it wrong. In
     * `cometchat_bottom_view.xml` the moderation `TextView` is `layout_width="0dp"` +
     * `layout_weight="1"`. That is **not** the XML equivalent of contributing zero width:
     * `LinearLayout` skips measuring a `0dp`-plus-weight child only when its own width mode is
     * `EXACTLY`; under `AT_MOST` — a wrap-content bubble — it measures that child `WRAP_CONTENT`,
     * so the banner widens Kotlin's bubble too. That is precisely why Kotlin's `damn` bubble reaches
     * 63 %. Kotlin's cap is emergent from its own measurement pass; ours is explicit.
     * (`cometchat_moderation_message.xml` is a dead layout — nothing in the repo inflates it.)
     *
     * @param message The message to check moderation status for
     * @param alignment The bubble alignment
     * @param style The bubble style
     * @param hideModerationView When true, the moderation indicator is not rendered
     *   regardless of the message's moderation status. Default is false.
     */
    @Composable
    fun DefaultBottomView(
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        style: CometChatMessageBubbleStyle,
        hideModerationView: Boolean = false,
        // moderationViewStyle set on the incoming/outgoing bubble style; null keeps the defaults
        moderationViewStyle: com.cometchat.uikit.compose.presentation.shared.moderation.CometChatModerationViewStyle? = null
    ) {
        // Skip moderation rendering if hideModerationView is true
        if (hideModerationView) return

        val isDisapproved = when (message) {
            is TextMessage -> message.moderationStatus?.name == "DISAPPROVED"
            is MediaMessage -> message.moderationStatus?.name == "DISAPPROVED"
            else -> false
        }

        if (!isDisapproved) return

        // Media keeps ignoreIntrinsicWidth (ENG-39283 §3.2): a media bubble's width must keep
        // coming from the media. Text caps the banner's contribution instead of zeroing it.
        val isMediaBubble = message is MediaMessage
        val bannerMaxIntrinsicWidthPx = with(LocalDensity.current) {
            (LocalConfiguration.current.screenWidthDp.dp.toPx() *
                MODERATION_BANNER_MAX_WIDTH_FRACTION).roundToInt()
        }
        // Both modifiers allocate an anonymous LayoutModifier with no equals(), so a fresh instance
        // every recomposition would force the bubble subtree to remeasure while the list scrolls.
        val bannerWidthModifier = remember(isMediaBubble, bannerMaxIntrinsicWidthPx) {
            if (isMediaBubble) Modifier.ignoreIntrinsicWidth()
            else Modifier.capIntrinsicWidth(bannerMaxIntrinsicWidthPx)
        }

        Box(
            modifier = Modifier
                .then(bannerWidthModifier)
                .fillMaxWidth()
                .background(
                    color = (moderationViewStyle ?: style.moderationViewStyle)?.backgroundColor
                        ?: androidx.compose.ui.res.colorResource(id = R.color.cometchat_color_error_100)
                )
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            val banner = moderationViewStyle ?: style.moderationViewStyle
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.cometchat_ic_warning),
                    contentDescription = stringResource(R.string.cometchat_a11y_moderation_warning),
                    tint = banner?.iconTint ?: CometChatTheme.colorScheme.errorColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(id = R.string.cometchat_moderation_block_message),
                    color = banner?.textColor ?: CometChatTheme.colorScheme.errorColor,
                    style = banner?.textStyle ?: CometChatTheme.typography.caption1Regular
                )
            }
        }
    }

    /** Border for a reaction chip: the active stroke when it is mine, else the plain one (if any). */
    private fun Modifier.reactionChipBorder(
        active: Boolean,
        activeWidth: androidx.compose.ui.unit.Dp,
        activeColor: Color,
        width: androidx.compose.ui.unit.Dp,
        color: Color,
        shape: androidx.compose.ui.graphics.Shape
    ): Modifier = when {
        active -> border(width = activeWidth, color = activeColor, shape = shape)
        width > 0.dp && color != Color.Transparent -> border(width = width, color = color, shape = shape)
        else -> this
    }

    /**
     * Style for the bubble's timestamp: a [dateStyle] set on the incoming/outgoing style, with the
     * bubble's timestamp colour and text style filling whatever it leaves unset.
     */
    @Composable
    internal fun timestampDateStyle(dateStyle: DateStyle?, style: CometChatMessageBubbleStyle): DateStyle =
        if (dateStyle == null) {
            DateStyle.default(textColor = style.timestampTextColor, textStyle = style.timestampTextStyle)
        } else {
            dateStyle.copy(
                textColor = dateStyle.textColor ?: style.timestampTextColor,
                textStyle = dateStyle.textStyle ?: style.timestampTextStyle
            )
        }

    /**
     * Caps how much the moderation banner may contribute to the bubble's enclosing
     * `Modifier.width(IntrinsicSize.Max)` column (`CometChatMessageBubble.kt:681`), as a fraction of
     * the display width.
     *
     * Seeded at the ENG-39283 §2 estimate: Kotlin's moderated `damn` bubble sits at 681/1080 px
     * (63.1 %) with the banner wrapped to two lines, and Compose's uncapped banner dragged the same
     * message out to 1022/1344 px (76 %). 0.63 reproduces Kotlin's proportion — on the 1344 px rig
     * that is a 847 px cap.
     *
     * 🔴 This is a **chosen constant**, not a derived one: Kotlin's 63 % is emergent from its own
     * `LinearLayout` measurement pass and there is no constant there to copy, so this can drift if
     * either layout changes. The value is landed by device measurement against Kotlin side by side
     * (ENG-39283 §2, lead's step) — **never** by tuning against the Robolectric harness, which has
     * twice produced figures the device contradicted (§10). Adjusting the rendering is a one-line
     * edit here.
     *
     * Expressed as a fraction of the display width, which is this module's established idiom for a
     * bubble max-width — see [com.cometchat.uikit.compose.presentation.shared.messagebubble.ui]'s
     * card bubble (0.75) and AI assistant bubble (0.65 / 0.70). Display width equals the message
     * row's width in every layout this kit ships; the kit has no multi-pane layout, and if one is
     * ever added, every one of those caps needs revisiting together, not just this one.
     */
    private const val MODERATION_BANNER_MAX_WIDTH_FRACTION = 0.63f

    /**
     * Reports at most [maxWidthPx] as this element's intrinsic width, while measuring and placing it
     * exactly as it would be otherwise.
     *
     * Only the *intrinsic* query is capped, so the banner stops dragging the bubble wider than the
     * cap and its sentence wraps instead. Measurement is passed through untouched, so when some
     * **other** child (a long message's text) makes the column wider than the cap, the banner still
     * fills that full width — which is what keeps ENG-39283 invariant 4 true. Contrast
     * [ignoreIntrinsicWidth], which reports 0 and is kept for media only.
     */
    private fun Modifier.capIntrinsicWidth(maxWidthPx: Int): Modifier = this.then(
        object : androidx.compose.ui.layout.LayoutModifier {
            override fun androidx.compose.ui.layout.MeasureScope.measure(
                measurable: androidx.compose.ui.layout.Measurable,
                constraints: androidx.compose.ui.unit.Constraints
            ): androidx.compose.ui.layout.MeasureResult {
                val placeable = measurable.measure(constraints)
                return layout(placeable.width, placeable.height) { placeable.place(0, 0) }
            }

            override fun androidx.compose.ui.layout.IntrinsicMeasureScope.minIntrinsicWidth(
                measurable: androidx.compose.ui.layout.IntrinsicMeasurable, height: Int
            ): Int = minOf(measurable.minIntrinsicWidth(height), maxWidthPx)

            override fun androidx.compose.ui.layout.IntrinsicMeasureScope.maxIntrinsicWidth(
                measurable: androidx.compose.ui.layout.IntrinsicMeasurable, height: Int
            ): Int = minOf(measurable.maxIntrinsicWidth(height), maxWidthPx)
        }
    )

    /**
     * Fills the resolved width like [Modifier.fillMaxWidth] but reports a 0 intrinsic width, so a
     * child does not inflate a parent measured with `Modifier.width(IntrinsicSize.Max)`. Kept for
     * **media** moderation banners only, so the bubble's width keeps coming from the media; text
     * uses [capIntrinsicWidth] instead (ENG-39283).
     */
    private fun Modifier.ignoreIntrinsicWidth(): Modifier = this.then(
        object : androidx.compose.ui.layout.LayoutModifier {
            override fun androidx.compose.ui.layout.MeasureScope.measure(
                measurable: androidx.compose.ui.layout.Measurable,
                constraints: androidx.compose.ui.unit.Constraints
            ): androidx.compose.ui.layout.MeasureResult {
                val placeable = measurable.measure(constraints)
                return layout(placeable.width, placeable.height) { placeable.place(0, 0) }
            }

            override fun androidx.compose.ui.layout.IntrinsicMeasureScope.minIntrinsicWidth(
                measurable: androidx.compose.ui.layout.IntrinsicMeasurable, height: Int
            ): Int = 0

            override fun androidx.compose.ui.layout.IntrinsicMeasureScope.maxIntrinsicWidth(
                measurable: androidx.compose.ui.layout.IntrinsicMeasurable, height: Int
            ): Int = 0
        }
    )

    /**
     * AI Assistant copy button — rendered OUTSIDE the bubble background so it never
     * inherits the bubble color (notably in group agent chats where the wrapper keeps
     * a filled incoming-bubble background). Mirrors the Kotlin UIKit `ai_copy_view`
     * slot, which is a sibling of the bubble card rather than a child of it.
     *
     * Shown only for a completed [AIAssistantMessage] (not a [StreamMessage]) with
     * non-empty text.
     */
    @Composable
    fun AiCopyButton(message: BaseMessage) {
        if (message !is AIAssistantMessage || message is StreamMessage) return
        val text = message.text
        if (text.isNullOrEmpty()) return

        val context = LocalContext.current
        Box(modifier = Modifier.padding(top = 4.dp)) {
            Icon(
                painter = painterResource(id = R.drawable.cometchat_ic_copy_paste),
                contentDescription = stringResource(R.string.cometchat_a11y_copy),
                tint = CometChatTheme.colorScheme.textColorSecondary,
                modifier = Modifier
                    .size(20.dp)
                    .clickable {
                        val clipboardManager =
                            context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                        val clipData = android.content.ClipData.newPlainText("AI Response", text)
                        clipboardManager?.setPrimaryClip(clipData)
                    }
            )
        }
    }

    /**
     * Minimum width for a bubble whose [DefaultFooterView] shows [reactionCount] reactions, so a
     * short message's bubble widens to line up with its reaction row instead of the row sticking
     * out past it. Ports v5's `MessageAdapter.adjustFooterAndContentView`:
     * - fewer than 2 reactions → no minimum (0.dp);
     * - otherwise one reference chip ("😂 1") per visible reaction, up to [REACTION_LIMIT], plus a
     *   reference "+9" chip when the reactions overflow.
     *
     * Reference chips (not the real ones) keep the width stable as counts change, as in v5. Each
     * chip's width mirrors [DefaultFooterView]: text + 8.dp padding per side + 2.dp margin per side.
     */
    @Composable
    internal fun reactionRowMinWidth(reactionCount: Int): Dp {
        if (reactionCount < 2) return 0.dp
        val textMeasurer = rememberTextMeasurer()
        val textStyle = CometChatTheme.typography.caption1Medium
        val density = LocalDensity.current
        val chipText = "😂 ${1.toLocalizedString()}"
        val plusText = 9.toPlusCount()
        val (chipWidth, plusChipWidth) = remember(textMeasurer, textStyle, density, chipText, plusText) {
            fun chip(text: String): Dp =
                with(density) { textMeasurer.measure(text, textStyle).size.width.toDp() } + 20.dp
            chip(chipText) to chip(plusText)
        }
        val visible = minOf(reactionCount, REACTION_LIMIT)
        return chipWidth * visible + if (reactionCount > REACTION_LIMIT) plusChipWidth else 0.dp
    }

    /**
     * Default footer view that renders reaction chips below the bubble.
     *
     * Shows reaction chips when the message has non-null, non-empty reactions.
     * Aligns reactions to END for RIGHT alignment, START for LEFT alignment.
     *
     * @param message The message containing reactions
     * @param alignment The bubble alignment
     * @param style The bubble style
     * @param onReactionClick Callback when a reaction chip is clicked
     * @param onReactionLongClick Callback when a reaction chip is long-clicked
     * @param onAddMoreReactionsClick Callback when the add reaction button is clicked
     */
    @OptIn(ExperimentalFoundationApi::class)
    @Composable
    fun DefaultFooterView(
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        style: CometChatMessageBubbleStyle,
        onReactionClick: ((BaseMessage, String) -> Unit)? = null,
        onReactionLongClick: ((BaseMessage, String) -> Unit)? = null,
        onAddMoreReactionsClick: ((BaseMessage) -> Unit)? = null,
        // reactionStyle set on the incoming/outgoing bubble style; null keeps the theme chips
        reactionStyle: com.cometchat.uikit.compose.presentation.shared.reaction.CometChatReactionStyle? = null
    ) {
        val reactions = message.reactions
        if (reactions.isNullOrEmpty()) return
        val chipStyle = reactionStyle ?: style.reactionStyle
        val chipShape = RoundedCornerShape(chipStyle?.cornerRadius ?: 12.dp)
        val chipBackground = chipStyle?.backgroundColor ?: CometChatTheme.colorScheme.backgroundColor3
        val chipActiveBackground = chipStyle?.activeBackgroundColor ?: CometChatTheme.colorScheme.extendedPrimaryColor100
        val chipActiveStroke = chipStyle?.activeStrokeColor ?: CometChatTheme.colorScheme.primary
        val chipActiveStrokeWidth = chipStyle?.activeStrokeWidth ?: 1.dp
        val chipStrokeWidth = chipStyle?.strokeWidth ?: 0.dp
        val chipStroke = chipStyle?.strokeColor ?: Color.Transparent
        val chipTextStyle = chipStyle?.countTextStyle ?: CometChatTheme.typography.caption1Medium
        val chipTextColor = chipStyle?.countTextColor ?: CometChatTheme.colorScheme.textColorPrimary

        val horizontalArrangement = when (alignment) {
            UIKitConstants.MessageBubbleAlignment.RIGHT -> Arrangement.End
            else -> Arrangement.Start
        }

        Row(
            modifier = Modifier
                .padding(top = 4.dp),
            horizontalArrangement = horizontalArrangement
        ) {
            // Show at most REACTION_LIMIT individual chips; the rest collapse into a single "+N"
            // chip. Without this cap every distinct reaction rendered in one non-wrapping Row and
            // overflowed the bubble instead of aggregating (ENG-39506).
            reactions.take(REACTION_LIMIT).forEach { reactionCount ->
                val emoji = reactionCount.reaction ?: return@forEach
                val count = reactionCount.count

                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .background(
                            color = if (reactionCount.reactedByMe) chipActiveBackground else chipBackground,
                            shape = chipShape
                        )
                        .reactionChipBorder(reactionCount.reactedByMe, chipActiveStrokeWidth, chipActiveStroke, chipStrokeWidth, chipStroke, chipShape)
                        .combinedClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onReactionClick?.invoke(message, emoji) },
                            onLongClick = { onReactionLongClick?.invoke(message, emoji) }
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$emoji ${count.toLocalizedString()}",
                        style = chipTextStyle,
                        color = chipTextColor
                    )
                }
            }

            // "+N" overflow chip for the reactions beyond the limit. Highlighted when any hidden
            // reaction is one I made, and tapping it opens the full reaction list.
            if (reactions.size > REACTION_LIMIT) {
                val onOverflowClick = LocalOnReactionOverflowClick.current ?: onAddMoreReactionsClick
                val overflowCount = reactions.size - REACTION_LIMIT
                val overflowReactedByMe = reactions.drop(REACTION_LIMIT).any { it.reactedByMe }
                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .background(
                            color = if (overflowReactedByMe) chipActiveBackground else chipBackground,
                            shape = chipShape
                        )
                        .reactionChipBorder(overflowReactedByMe, chipActiveStrokeWidth, chipActiveStroke, chipStrokeWidth, chipStroke, chipShape)
                        .clickable { onOverflowClick?.invoke(message) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = overflowCount.toPlusCount(),
                        style = chipTextStyle,
                        color = chipTextColor
                    )
                }
            }

            // Add more reactions button — only when a handler is wired. Read-only surfaces (the
            // pinned/saved lists) pass no callback, so their reactions render view-only with no
            // add affordance; the message list always wires one.
            if (onAddMoreReactionsClick != null) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .background(color = chipBackground, shape = chipShape)
                        .reactionChipBorder(false, chipActiveStrokeWidth, chipActiveStroke, chipStrokeWidth, chipStroke, chipShape)
                        .clickable { onAddMoreReactionsClick.invoke(message) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.cometchat_add_reaction),
                        contentDescription = stringResource(R.string.cometchat_a11y_add_reaction),
                        tint = CometChatTheme.colorScheme.iconTintSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
