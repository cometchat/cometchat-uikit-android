package com.cometchat.uikit.kotlin.presentation.shared.messagebubble

import com.cometchat.uikit.kotlin.shared.resources.utils.toLocalizedString
import android.content.Context
import com.cometchat.uikit.kotlin.shared.resources.utils.setCornerRadiusCompat
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.annotation.Dimension
import androidx.annotation.StyleRes
import androidx.recyclerview.widget.RecyclerView
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.models.Action
import com.cometchat.chat.models.AIAssistantMessage
import com.cometchat.chat.models.Attachment
import com.cometchat.chat.models.BaseMessage
import com.cometchat.chat.core.Call
import com.cometchat.chat.models.CustomMessage
import com.cometchat.chat.models.MediaMessage
import com.cometchat.chat.models.TextMessage
import com.cometchat.uikit.core.CometChatUIKit
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.utils.CometChatLogger
import com.cometchat.uikit.core.utils.MediaViewerSource
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.shared.baseelements.avatar.CometChatAvatar
import com.cometchat.uikit.kotlin.presentation.shared.baseelements.date.CometChatDate
import com.cometchat.uikit.kotlin.presentation.shared.baseelements.date.CometChatDateStyle
import com.cometchat.uikit.kotlin.presentation.shared.baseelements.date.DatePattern
import com.cometchat.uikit.kotlin.presentation.shared.receipts.CometChatReceipt
import com.cometchat.uikit.kotlin.presentation.shared.receipts.CometChatReceiptStyle
import com.cometchat.uikit.kotlin.shared.resources.utils.Utils
import com.cometchat.uikit.kotlin.theme.CometChatTheme
import com.google.android.material.card.MaterialCardView
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.actionbubble.CometChatActionBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.actionbubble.CometChatActionBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.aiassistantbubble.CometChatAIAssistantBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.aiassistantbubble.CometChatAIAssistantBubbleStyle
import com.cometchat.uikit.core.CometChatAIStreamService
import com.cometchat.uikit.core.domain.model.StreamMessage
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.audiobubble.CometChatAudioBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.audiobubble.CometChatAudioBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.audiosbubble.CometChatAudiosBubble
import com.cometchat.uikit.kotlin.calls.CometChatCallActivity
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.callactionbubble.CometChatCallActionBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.callactionbubble.CometChatCallActionBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.collaborativebubble.CometChatCollaborativeBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.collaborativebubble.CometChatCollaborativeBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.deletebubble.CometChatDeleteBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.deletebubble.CometChatDeleteBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.filebubble.CometChatFileBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.filebubble.CometChatFileBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.imagebubble.CometChatImageBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.imagebubble.CometChatImageBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.imagesbubble.CometChatImagesBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.multiattachment.MultiAttachmentUtils
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.videosbubble.CometChatVideosBubble
import com.cometchat.uikit.kotlin.presentation.shared.mediaviewer.CometChatImageViewerActivity
import com.cometchat.uikit.kotlin.shared.resources.utils.MediaUtils
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.filesbubble.CometChatFilesBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.meetcallbubble.CometChatMeetCallBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.meetcallbubble.CometChatMeetCallBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.pollbubble.CometChatPollBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.pollbubble.CometChatPollBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.stickerbubble.CometChatStickerBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.stickerbubble.CometChatStickerBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.textbubble.CometChatTextBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.textbubble.CometChatTextBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.videobubble.CometChatVideoBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.videobubble.CometChatVideoBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagepreview.CometChatMessagePreview
import com.cometchat.uikit.kotlin.presentation.shared.messagepreview.CometChatMessagePreviewStyle
import com.cometchat.uikit.kotlin.shared.formatters.CometChatTextFormatter
import com.cometchat.uikit.kotlin.shared.interfaces.DateTimeFormatterCallback
import java.text.SimpleDateFormat

/**
 * Consolidated default rendering for all standard message types and default slot views.
 *
 * This object replaces the individual factory classes (TextBubbleFactory, ImageBubbleFactory, etc.)
 * and MessageBubbleUtils by providing a single entry point for content view creation, content view
 * binding, and default slot view creation/binding.
 *
 * When no external [BubbleFactory] is registered for a message type, [CometChatMessageBubble]
 * delegates to this renderer for all rendering logic.
 */
internal object InternalContentRenderer {

    private const val TAG = "InternalContentRenderer"

    // Extension type constants
    internal const val EXTENSION_POLLS = "extension_poll"
    internal const val EXTENSION_STICKER = "extension_sticker"
    internal const val EXTENSION_DOCUMENT = "extension_document"
    internal const val EXTENSION_WHITEBOARD = "extension_whiteboard"

    // ================================================================
    // Content View Creation
    // ================================================================

    /**
     * Creates the content view for the given factory key.
     * Returns null if the factory key is not recognized (triggers fallback).
     *
     * @param context The Android context
     * @param factoryKey The factory key (e.g., "message_text", "deleted")
     * @return The content view, or null for unknown types
     */
    fun createContentView(context: Context, factoryKey: String, enableMultipleAttachments: Boolean = false): View? {
        return when (factoryKey) {
            // Standard messages
            BubbleFactory.getKey(CometChatConstants.CATEGORY_MESSAGE, CometChatConstants.MESSAGE_TYPE_TEXT) ->
                CometChatTextBubble(context)
            // ENG-36737: multi-attachment on → new per-type bubbles; off → deprecated single bubbles.
            BubbleFactory.getKey(CometChatConstants.CATEGORY_MESSAGE, CometChatConstants.MESSAGE_TYPE_IMAGE) ->
                if (enableMultipleAttachments) CometChatImagesBubble(context) else CometChatImageBubble(context)
            BubbleFactory.getKey(CometChatConstants.CATEGORY_MESSAGE, CometChatConstants.MESSAGE_TYPE_VIDEO) ->
                if (enableMultipleAttachments) CometChatVideosBubble(context) else CometChatVideoBubble(context)
            // Audio splits per-message (voice note vs picker audio) inside CometChatAudiosBubble,
            // since only the factory key — not the message — is known here.
            BubbleFactory.getKey(CometChatConstants.CATEGORY_MESSAGE, CometChatConstants.MESSAGE_TYPE_AUDIO) ->
                if (enableMultipleAttachments) CometChatAudiosBubble(context) else CometChatAudioBubble(context)
            BubbleFactory.getKey(CometChatConstants.CATEGORY_MESSAGE, CometChatConstants.MESSAGE_TYPE_FILE) ->
                if (enableMultipleAttachments) CometChatFilesBubble(context) else CometChatFileBubble(context)
            // Deleted
            BubbleFactory.DELETED_KEY ->
                CometChatDeleteBubble(context)
            // Action
            BubbleFactory.getKey(CometChatConstants.CATEGORY_ACTION, CometChatConstants.ActionKeys.ACTION_TYPE_GROUP_MEMBER) ->
                CometChatActionBubble(context)
            // Call
            BubbleFactory.getKey(CometChatConstants.CATEGORY_CALL, CometChatConstants.CALL_TYPE_AUDIO) ->
                CometChatCallActionBubble(context)
            BubbleFactory.getKey(CometChatConstants.CATEGORY_CALL, CometChatConstants.CALL_TYPE_VIDEO) ->
                CometChatCallActionBubble(context)
            // Meeting
            BubbleFactory.getKey(CometChatConstants.CATEGORY_CUSTOM, UIKitConstants.MessageType.MEETING) ->
                CometChatMeetCallBubble(context)
            // Extensions
            BubbleFactory.getKey(CometChatConstants.CATEGORY_CUSTOM, EXTENSION_POLLS) ->
                CometChatPollBubble(context)
            BubbleFactory.getKey(CometChatConstants.CATEGORY_CUSTOM, EXTENSION_STICKER) ->
                CometChatStickerBubble(context)
            BubbleFactory.getKey(CometChatConstants.CATEGORY_CUSTOM, EXTENSION_DOCUMENT) ->
                CometChatCollaborativeBubble(context)
            BubbleFactory.getKey(CometChatConstants.CATEGORY_CUSTOM, EXTENSION_WHITEBOARD) ->
                CometChatCollaborativeBubble(context)
            // AI Assistant message (final message after streaming completes)
            BubbleFactory.getKey(UIKitConstants.MessageCategory.AGENTIC, "assistant") ->
                CometChatAIAssistantBubble(context)
            // Stream message (AI assistant streaming response)
            BubbleFactory.getKey(UIKitConstants.MessageCategory.STREAM, UIKitConstants.MessageType.STREAM) ->
                CometChatAIAssistantBubble(context)
            // Card message (developer card — category "card", type is arbitrary)
            BubbleFactory.CARD_KEY ->
                com.cometchat.uikit.kotlin.presentation.shared.messagebubble.cardbubble.CometChatCardBubble(context)
            // Unknown
            else -> {
                CometChatLogger.w("AgentChatDebug", "InternalContentRenderer: unsupported factoryKey='$factoryKey'")
                null
            }
        }
    }

    // ================================================================
    // Minimal Slots
    // ================================================================

    /**
     * Determines if the message type should use minimal slot views.
     * Action and call messages are system messages that don't need full bubble chrome.
     * 
     * Note: Meeting messages (group calls) are NOT minimal - they show avatar in leading view
     * for LEFT-aligned messages (incoming). They are aligned based on sender like regular messages.
     *
     * @param message The message to check
     * @return true if the message should use minimal slots (hide header, reply, statusInfo, thread, footer)
     */
    fun shouldUseMinimalSlots(message: BaseMessage): Boolean {
        return when (message.category) {
            CometChatConstants.CATEGORY_ACTION -> true
            CometChatConstants.CATEGORY_CALL -> true
            // Meeting messages are NOT minimal - they show avatar and other slots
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
     * - AI assistant messages (they have their own footer with copy button)
     *
     * @param message The message to check
     * @param useMinimalSlots Whether the message uses minimal slots
     * @return true if status info should be hidden, false otherwise
     */
    fun shouldHideStatusInfo(message: BaseMessage, useMinimalSlots: Boolean): Boolean {
        return useMinimalSlots || isMeetingMessage(message) || message is AIAssistantMessage
    }

    // ================================================================
    // Content View Binding
    // ================================================================

    /**
     * Binds message data to a content view created by [createContentView].
     *
     * Deleted messages are handled first (regardless of category). Otherwise,
     * dispatches to the appropriate bind helper based on message category.
     *
     * @param view The content view to bind data into
     * @param message The message to bind
     * @param alignment The bubble alignment
     * @param style The resolved [CometChatMessageBubbleStyle] for the outer container
     * @param bubbleStyles Per-bubble-type style overrides; null entries fall back to defaults
     * @param holder The ViewHolder, may be null
     * @param position Position in the list, defaults to -1
     * @return true if binding succeeded, false if the message type is unrecognized
     */
    fun bindContentView(
        view: View,
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        style: CometChatMessageBubbleStyle,
        bubbleStyles: BubbleStyles = BubbleStyles(),
        textFormatters: List<CometChatTextFormatter> = emptyList(),
        holder: RecyclerView.ViewHolder? = null,
        position: Int = -1,
        // Reports the resolved per-type style's container values (background, corners, stroke,
        // sender name, thread row, time and receipt styles). Content bubbles are transparent and
        // own none of that chrome, so the wrapper applies them over the incoming/outgoing style,
        // as v5's adapter did per message type.
        onContentStyle: ((ContentStyleOverrides) -> Unit)? = null
    ): Boolean {
        // Deleted messages take precedence regardless of category
        if (message.deletedAt > 0) {
            val deleteBubble = view as? CometChatDeleteBubble
                ?: run {
                    CometChatLogger.w(TAG, "bindContentView: expected CometChatDeleteBubble but got ${view.javaClass.simpleName}")
                    return false
                }
            // A style nested in the incoming/outgoing bubble style applies when no explicit
            // per-type style was passed.
            val deleteStyle = bubbleStyles.deleteBubbleStyle
                ?: style.deleteBubbleStyle
                ?: when (alignment) {
                    UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatDeleteBubbleStyle.incoming(view.context)
                    UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatDeleteBubbleStyle.outgoing(view.context)
                    else -> CometChatDeleteBubbleStyle.default(view.context)
                }
            onContentStyle?.invoke(ContentStyleOverrides.of(deleteStyle))
            deleteBubble.setStyle(if (onContentStyle != null) deleteStyle.withoutChrome() else deleteStyle)
            deleteBubble.setMessage(message)
            return true
        }

        CometChatLogger.d(TAG, "bindContentView: category='${message.category}' type='${message.type}'")
        return when (message.category) {
            CometChatConstants.CATEGORY_MESSAGE -> bindStandardMessage(view, message, alignment, style, bubbleStyles, textFormatters, onContentStyle)
            CometChatConstants.CATEGORY_ACTION -> bindActionMessage(view, message, bubbleStyles)
            CometChatConstants.CATEGORY_CALL -> bindCallMessage(view, message, style, bubbleStyles)
            CometChatConstants.CATEGORY_CUSTOM -> {
                // Meeting messages are custom messages with type "meeting"
                if (message.type == UIKitConstants.MessageType.MEETING) {
                    bindMeetingMessage(view, message, alignment, style, bubbleStyles, onContentStyle)
                } else {
                    bindCustomMessage(view, message, alignment, style, bubbleStyles, onContentStyle)
                }
            }
            UIKitConstants.MessageCategory.AGENTIC -> bindAIAssistantMessage(view, message, style, bubbleStyles)
            UIKitConstants.MessageCategory.STREAM -> bindAIAssistantMessage(view, message, style, bubbleStyles)
            UIKitConstants.MessageCategory.CARD -> bindCardMessage(view, message, alignment)
            else -> {
                CometChatLogger.w(TAG, "bindContentView: unrecognized category '${message.category}' type='${message.type}'")
                false
            }
        }
    }

    /** [value] when it differs from [default], else 0 (unset: the view keeps its own default). */
    private fun customisedOrUnset(value: Int, default: Int): Int = if (value != default) value else 0

    /**
     * Binds standard message types (text, image, video, audio, file).
     */
    private fun bindStandardMessage(
        view: View,
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        baseStyle: CometChatMessageBubbleStyle,
        bubbleStyles: BubbleStyles,
        textFormatters: List<CometChatTextFormatter> = emptyList(),
        onContentStyle: ((ContentStyleOverrides) -> Unit)? = null
    ): Boolean {
        when (message.type) {
            CometChatConstants.MESSAGE_TYPE_TEXT -> {
                val textBubble = view as? CometChatTextBubble
                    ?: run {
                        CometChatLogger.w(TAG, "bindStandardMessage: expected CometChatTextBubble but got ${view.javaClass.simpleName}")
                        return false
                    }
                val textStyle = bubbleStyles.textBubbleStyle
                    ?: baseStyle.textBubbleStyle
                    ?: when (alignment) {
                        UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatTextBubbleStyle.incoming(view.context)
                        UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatTextBubbleStyle.outgoing(view.context)
                        else -> CometChatTextBubbleStyle.default(view.context)
                    }
                onContentStyle?.invoke(ContentStyleOverrides.of(textStyle))
                textBubble.setStyle(if (onContentStyle != null) textStyle.withoutChrome() else textStyle)
                textBubble.setMessage(message as? TextMessage, textFormatters, alignment)
            }
            CometChatConstants.MESSAGE_TYPE_IMAGE -> {
                val mediaMessage = message as? MediaMessage ?: return false
                val imageStyle = bubbleStyles.imageBubbleStyle
                    ?: baseStyle.imageBubbleStyle
                    ?: when (alignment) {
                        UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatImageBubbleStyle.incoming(view.context)
                        UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatImageBubbleStyle.outgoing(view.context)
                        else -> CometChatImageBubbleStyle.default(view.context)
                    }
                onContentStyle?.invoke(ContentStyleOverrides.of(imageStyle))
                when (view) {
                    is CometChatImagesBubble -> {
                        view.setStyle(if (onContentStyle != null) imageStyle.withoutChrome() else imageStyle)
                        view.setTextFormatters(textFormatters, alignment)
                        view.setMessage(mediaMessage)
                        // Grid preview: a tapped tile opens the viewer at that image, the "+N"
                        // overflow tile opens it at the first — either way the user can swipe
                        // through every attachment of the message. Kind-mismatched attachments
                        // stay in the carousel and render as "No preview available" pages, so
                        // tile indices map 1:1 onto viewer pages.
                        val allAttachments = MultiAttachmentUtils.resolveAttachments(mediaMessage)
                        view.setOnMediaClickListener { index, _ ->
                            openImagesPreview(view.context, allAttachments, index)
                        }
                        view.setOnMoreClickListener {
                            openImagesPreview(view.context, allAttachments, 0)
                        }
                    }
                    is CometChatImageBubble -> {
                        view.setStyle(if (onContentStyle != null) imageStyle.withoutChrome() else imageStyle)
                        view.setTextFormatters(textFormatters, alignment)
                        view.setMessage(mediaMessage)
                    }
                    else -> return false
                }
            }
            CometChatConstants.MESSAGE_TYPE_VIDEO -> {
                val mediaMessage = message as? MediaMessage ?: return false
                when (view) {
                    is CometChatVideosBubble -> {
                        // VideosBubble reuses the image grid style tokens.
                        val imageStyle = bubbleStyles.imageBubbleStyle ?: baseStyle.imageBubbleStyle ?: when (alignment) {
                            UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatImageBubbleStyle.incoming(view.context)
                            UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatImageBubbleStyle.outgoing(view.context)
                            else -> CometChatImageBubbleStyle.default(view.context)
                        }
                        view.setStyle(if (onContentStyle != null) imageStyle.withoutChrome() else imageStyle)
                        // An explicit video style colours the play badge. A nested one (which the
                        // theme always supplies) only where it changes the single-video default:
                        // the grid's translucent badge is its own default, as in Compose.
                        val explicitVideoStyle = bubbleStyles.videoBubbleStyle
                        val videoStyle = explicitVideoStyle ?: baseStyle.videoBubbleStyle
                        if (videoStyle != null) {
                            onContentStyle?.invoke(ContentStyleOverrides.of(videoStyle))
                        } else {
                            onContentStyle?.invoke(ContentStyleOverrides.of(imageStyle))
                        }
                        if (explicitVideoStyle != null || videoStyle == null) {
                            view.playIconTint = videoStyle?.playIconTint ?: 0
                            view.playIconBackgroundColor = videoStyle?.playIconBackgroundColor ?: 0
                        } else {
                            val videoDefaults = when (alignment) {
                                UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatVideoBubbleStyle.incoming(view.context)
                                else -> CometChatVideoBubbleStyle.outgoing(view.context)
                            }
                            view.playIconTint = customisedOrUnset(videoStyle.playIconTint, videoDefaults.playIconTint)
                            view.playIconBackgroundColor = customisedOrUnset(
                                videoStyle.playIconBackgroundColor, videoDefaults.playIconBackgroundColor
                            )
                        }
                        view.setTextFormatters(textFormatters, alignment)
                        view.setMessage(mediaMessage)
                        // A tapped video tile plays that video externally; the "+N" overflow tile
                        // plays the first one (external players can't page through the batch). A
                        // tapped BROKEN tile (kind-mismatched attachment of a server-sent mixed
                        // payload) opens the viewer's "No preview available" page instead.
                        val gridVideos = MultiAttachmentUtils.resolveAttachments(mediaMessage)
                            .filter { MultiAttachmentUtils.kindOf(it) == MultiAttachmentUtils.KIND_VIDEO }
                        view.setOnMediaClickListener { _, attachment ->
                            if (MultiAttachmentUtils.kindOf(attachment) == MultiAttachmentUtils.KIND_VIDEO) {
                                openVideoInPlayer(view.context, attachment)
                            } else {
                                openImagesPreview(view.context, listOf(attachment), 0)
                            }
                        }
                        view.setOnMoreClickListener {
                            gridVideos.firstOrNull()?.let { openVideoInPlayer(view.context, it) }
                        }
                    }
                    is CometChatVideoBubble -> {
                        val videoStyle = bubbleStyles.videoBubbleStyle ?: baseStyle.videoBubbleStyle ?: when (alignment) {
                            UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatVideoBubbleStyle.incoming(view.context)
                            UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatVideoBubbleStyle.outgoing(view.context)
                            else -> CometChatVideoBubbleStyle.default(view.context)
                        }
                        onContentStyle?.invoke(ContentStyleOverrides.of(videoStyle))
                        view.setStyle(if (onContentStyle != null) videoStyle.withoutChrome() else videoStyle)
                        view.setTextFormatters(textFormatters, alignment)
                        view.setMessage(mediaMessage)
                    }
                    else -> return false
                }
            }
            CometChatConstants.MESSAGE_TYPE_AUDIO -> {
                val mediaMessage = message as? MediaMessage ?: return false
                // ENG-58568: an audio style set on the incoming/outgoing bubble style (setStyle or
                // XML) applies when no explicit per-type style was passed.
                val audioStyle = bubbleStyles.audioBubbleStyle
                    ?: baseStyle.audioBubbleStyle
                    ?: when (alignment) {
                        UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatAudioBubbleStyle.incoming(view.context)
                        UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatAudioBubbleStyle.outgoing(view.context)
                        else -> CometChatAudioBubbleStyle.default(view.context)
                    }
                onContentStyle?.invoke(ContentStyleOverrides.of(audioStyle))
                when (view) {
                    is CometChatAudiosBubble -> {
                        view.setStyle(if (onContentStyle != null) audioStyle.withoutChrome() else audioStyle)
                        view.setOutgoing(alignment == UIKitConstants.MessageBubbleAlignment.RIGHT)
                        view.setTextFormatters(textFormatters, alignment)
                        view.setMessage(mediaMessage)
                    }
                    is CometChatAudioBubble -> {
                        view.setStyle(if (onContentStyle != null) audioStyle.withoutChrome() else audioStyle)
                        view.setTextFormatters(textFormatters, alignment)
                        view.setMessage(mediaMessage)
                    }
                    else -> {
                        CometChatLogger.w(TAG, "bindStandardMessage: expected an audio bubble but got ${view.javaClass.simpleName}")
                        return false
                    }
                }
            }
            CometChatConstants.MESSAGE_TYPE_FILE -> {
                val fileStyle = bubbleStyles.fileBubbleStyle
                    ?: baseStyle.fileBubbleStyle
                    ?: when (alignment) {
                        UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatFileBubbleStyle.incoming(view.context)
                        UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatFileBubbleStyle.outgoing(view.context)
                        else -> CometChatFileBubbleStyle.default(view.context)
                    }
                onContentStyle?.invoke(ContentStyleOverrides.of(fileStyle))
                when (view) {
                    is CometChatFilesBubble -> {
                        view.setStyle(if (onContentStyle != null) fileStyle.withoutChrome() else fileStyle)
                        view.setOutgoing(alignment == UIKitConstants.MessageBubbleAlignment.RIGHT)
                        view.setTextFormatters(textFormatters, alignment)
                        (message as? MediaMessage)?.let { view.setMessage(it) }
                    }
                    is CometChatFileBubble -> {
                        view.setStyle(if (onContentStyle != null) fileStyle.withoutChrome() else fileStyle)
                        view.setMessage(message as? MediaMessage)
                    }
                    else -> return false
                }
            }
            else -> {
                CometChatLogger.w(TAG, "bindStandardMessage: unrecognized type '${message.type}'")
                return false
            }
        }
        return true
    }

    /**
     * Binds a card message (developer card, category "card") to a [CometChatCardBubble].
     */
    private fun bindCardMessage(
        view: View,
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment
    ): Boolean {
        val cardBubble = view as? com.cometchat.uikit.kotlin.presentation.shared.messagebubble.cardbubble.CometChatCardBubble
            ?: return false
        val cardMessage = message as? com.cometchat.chat.models.CardMessage ?: return false
        cardBubble.setMessage(cardMessage, alignment)
        return true
    }

    /**
     * Binds an AI assistant message in either streaming ([StreamMessage]) or
     * static ([AIAssistantMessage]) — using [CometChatAIAssistantBubble].
     *
     * Routes to streaming or static mode based on the message type.
     * Both modes share the same [CometChatAIAssistantBubbleStyle].
     */
    private fun bindAIAssistantMessage(
        view: View,
        message: BaseMessage,
        baseStyle: CometChatMessageBubbleStyle,
        bubbleStyles: BubbleStyles
    ): Boolean {
        val bubble = view as? CometChatAIAssistantBubble ?: return false

        // Apply style — aiAssistantBubbleStyle controls both modes
        val style = bubbleStyles.aiAssistantBubbleStyle
            ?: baseStyle.aiAssistantBubbleStyle
            ?: CometChatAIAssistantBubbleStyle.incoming(view.context)
        bubble.setStyle(style)

        // Route based on message type
        when (message) {
            is StreamMessage -> {
                // Streaming mode: set service and stream message
                bubble.setAIStreamService(CometChatAIStreamService.getInstance())
                bubble.setStreamMessage(message)
            }
            is AIAssistantMessage -> {
                // Static mode: render final markdown content
                bubble.setMessage(message)
            }
            else -> return false
        }

        return true
    }

    /**
     * Binds action messages (group member actions).
     */
    private fun bindActionMessage(
        view: View,
        message: BaseMessage,
        bubbleStyles: BubbleStyles
    ): Boolean {
        val actionBubble = view as? CometChatActionBubble
            ?: run {
                CometChatLogger.w(TAG, "bindActionMessage: expected CometChatActionBubble but got ${view.javaClass.simpleName}")
                return false
            }
        val actionStyle = bubbleStyles.actionBubbleStyle
            ?: CometChatActionBubbleStyle.default(view.context)
        actionBubble.setStyle(actionStyle)
        actionBubble.setMessage(message as? Action)
        return true
    }

    /**
     * Binds call messages (audio/video call actions).
     */
    private fun bindCallMessage(
        view: View,
        message: BaseMessage,
        baseStyle: CometChatMessageBubbleStyle,
        bubbleStyles: BubbleStyles
    ): Boolean {
        val callBubble = view as? CometChatCallActionBubble
            ?: run {
                CometChatLogger.w(TAG, "bindCallMessage: expected CometChatCallActionBubble but got ${view.javaClass.simpleName}")
                return false
            }
        val callStyle = bubbleStyles.callActionBubbleStyle
            ?: CometChatCallActionBubbleStyle.default(view.context)
        callBubble.setStyle(callStyle)
        callBubble.setMessage(message as? Call)
        return true
    }

    /**
     * Binds custom message types (polls, stickers, document, whiteboard).
     */
    private fun bindCustomMessage(
        view: View,
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        baseStyle: CometChatMessageBubbleStyle,
        bubbleStyles: BubbleStyles,
        onContentStyle: ((ContentStyleOverrides) -> Unit)? = null
    ): Boolean {
        when (message.type) {
            EXTENSION_POLLS -> {
                val pollBubble = view as? CometChatPollBubble
                    ?: run {
                        CometChatLogger.w(TAG, "bindCustomMessage: expected CometChatPollBubble but got ${view.javaClass.simpleName}")
                        return false
                    }
                val pollStyle = bubbleStyles.pollBubbleStyle
                    ?: baseStyle.pollBubbleStyle
                    ?: when (alignment) {
                        UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatPollBubbleStyle.incoming(view.context)
                        UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatPollBubbleStyle.outgoing(view.context)
                        else -> CometChatPollBubbleStyle.default(view.context)
                    }
                onContentStyle?.invoke(ContentStyleOverrides.of(pollStyle))
                pollBubble.setStyle(if (onContentStyle != null) pollStyle.withoutChrome() else pollStyle)
                pollBubble.setMessage(message as? CustomMessage)
            }
            EXTENSION_STICKER -> {
                val stickerBubble = view as? CometChatStickerBubble ?: return false
                val stickerStyle = bubbleStyles.stickerBubbleStyle
                    ?: baseStyle.stickerBubbleStyle
                    ?: when (alignment) {
                        UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatStickerBubbleStyle.incoming(view.context)
                        UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatStickerBubbleStyle.outgoing(view.context)
                        else -> CometChatStickerBubbleStyle.default(view.context)
                    }
                onContentStyle?.invoke(ContentStyleOverrides.of(stickerStyle))
                stickerBubble.setStyle(if (onContentStyle != null) stickerStyle.withoutChrome() else stickerStyle)
                stickerBubble.setMessage(message as? CustomMessage)
            }
            EXTENSION_DOCUMENT, EXTENSION_WHITEBOARD -> {
                val collaborativeBubble = view as? CometChatCollaborativeBubble
                    ?: run {
                        CometChatLogger.w(TAG, "bindCustomMessage: expected CometChatCollaborativeBubble but got ${view.javaClass.simpleName}")
                        return false
                    }
                val collaborativeStyle = bubbleStyles.collaborativeBubbleStyle
                    ?: baseStyle.collaborativeBubbleStyle
                    ?: when (alignment) {
                        UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatCollaborativeBubbleStyle.incoming(view.context)
                        UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatCollaborativeBubbleStyle.outgoing(view.context)
                        else -> CometChatCollaborativeBubbleStyle.default(view.context)
                    }
                onContentStyle?.invoke(ContentStyleOverrides.of(collaborativeStyle))
                collaborativeBubble.setStyle(if (onContentStyle != null) collaborativeStyle.withoutChrome() else collaborativeStyle)
                collaborativeBubble.setMessage(message as? CustomMessage ?: return false)
            }
            else -> {
                CometChatLogger.w(TAG, "bindCustomMessage: unrecognized custom type '${message.type}'")
                return false
            }
        }
        return true
    }

    /**
     * Binds meeting messages (group calls via custom message).
     */
    private fun bindMeetingMessage(
        view: View,
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        baseStyle: CometChatMessageBubbleStyle,
        bubbleStyles: BubbleStyles,
        onContentStyle: ((ContentStyleOverrides) -> Unit)? = null
    ): Boolean {
        val meetBubble = view as? CometChatMeetCallBubble
            ?: run {
                CometChatLogger.w(TAG, "bindMeetingMessage: expected CometChatMeetCallBubble but got ${view.javaClass.simpleName}")
                return false
            }
        val ownStyle = bubbleStyles.meetCallBubbleStyle
            ?: baseStyle.meetCallBubbleStyle
            ?: when (alignment) {
                UIKitConstants.MessageBubbleAlignment.LEFT -> CometChatMeetCallBubbleStyle.incoming(view.context)
                UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatMeetCallBubbleStyle.outgoing(view.context)
                else -> CometChatMeetCallBubbleStyle.default(view.context)
            }
        // The wrapper gets only what this style sets: values resolved from the side would count as its own.
        onContentStyle?.invoke(ContentStyleOverrides.of(ownStyle))
        val meetStyle = ownStyle.resolve(baseStyle)
        meetBubble.setStyle(if (onContentStyle != null) meetStyle.withoutChrome() else meetStyle)
        meetBubble.setMessage(message as? CustomMessage)
        meetBubble.setOnJoinClick {
            CometChatCallActivity.launchConferenceCallScreen(
                view.context,
                message,
                null
            )
        }
        return true
    }

    // ================================================================
    // Default Slot View Creation (moved from MessageBubbleUtils)
    // ================================================================

    /**
     * Creates the leading view containing a [CometChatAvatar] at 32dp × 32dp.
     *
     * Inflates `cometchat_avatar_leading_view.xml` and sets margin based on alignment:
     * - LEFT alignment: 8dp end margin
     * - RIGHT alignment: 8dp start margin
     *
     * @param context The Android context
     * @param alignment The bubble alignment
     * @return The inflated leading view
     */
    fun createLeadingView(
        context: Context,
        alignment: UIKitConstants.MessageBubbleAlignment
    ): View {
        val view = View.inflate(context, R.layout.cometchat_avatar_leading_view, null)
        val avatar = view.findViewById<CometChatAvatar>(R.id.avatar)
        val layoutParams = avatar.layoutParams as LinearLayout.LayoutParams
        val margin8dp = context.resources.getDimensionPixelSize(R.dimen.cometchat_padding_2)
        when (alignment) {
            UIKitConstants.MessageBubbleAlignment.RIGHT -> {
                layoutParams.marginStart = margin8dp
                layoutParams.marginEnd = 0
            }
            UIKitConstants.MessageBubbleAlignment.LEFT -> {
                layoutParams.marginStart = 0
                layoutParams.marginEnd = margin8dp
            }
            else -> { /* CENTER — no margin adjustment */ }
        }
        avatar.layoutParams = layoutParams
        return view
    }

    /**
     * Creates the header view containing a sender name [TextView] and a [CometChatDate].
     *
     * Inflates `cometchat_top_view.xml`.
     *
     * @param context The Android context
     * @return The inflated header view
     */
    fun createHeaderView(context: Context): View {
        return View.inflate(context, R.layout.cometchat_top_view, null)
    }

    /**
     * Creates the status info view containing a [CometChatDate] and [CometChatReceipt].
     *
     * Inflates `cometchat_status_info_view.xml`.
     *
     * @param context The Android context
     * @return The inflated status info view
     */
    fun createStatusInfoView(context: Context): View {
        return View.inflate(context, R.layout.cometchat_status_info_view, null)
    }

    /**
     * Creates the reply view containing a message preview component.
     *
     * Inflates `cometchat_message_preview_container.xml`.
     *
     * @param context The Android context
     * @return The inflated reply view
     */
    fun createReplyView(context: Context): View {
        return LayoutInflater.from(context).inflate(R.layout.cometchat_message_preview_container, null)
    }

    /**
     * Creates the bottom view containing a moderation indicator and an AI copy button.
     *
     * Inflates `cometchat_bottom_view.xml` which includes both the moderation
     * indicator and the AI assistant copy button. Visibility of each section
     * is controlled in [bindBottomView].
     *
     * @param context The Android context
     * @return The inflated bottom view
     */
    fun createBottomView(context: Context): View {
        return View.inflate(context, R.layout.cometchat_bottom_view, null)
    }

    /**
     * Creates the AI assistant copy button view.
     *
     * This view is hosted in the `ai_copy_view` slot OUTSIDE the bubble card so it does
     * not inherit the bubble background (in group agent chats the bubble keeps a filled
     * background). Visibility/behaviour is controlled in [bindAiCopyView].
     *
     * @param context The Android context
     * @return The inflated AI copy button view
     */
    fun createAiCopyView(context: Context): View {
        return View.inflate(context, R.layout.cometchat_ai_copy_button, null)
    }

    /**
     * Binds the AI assistant copy button: shows it for an [AIAssistantMessage] with
     * non-empty text and wires the copy-to-clipboard click. Hides it otherwise.
     *
     * @param view The view created by [createAiCopyView]
     * @param message The message being bound
     */
    fun bindAiCopyView(view: View, message: BaseMessage) {
        val container = view.findViewById<LinearLayout>(R.id.ai_copy_container) ?: (view as? LinearLayout)
        val copyButton = view.findViewById<ImageView>(R.id.ai_copy_button)
        val text = (message as? AIAssistantMessage)?.text
        if (message is AIAssistantMessage && message !is StreamMessage && !text.isNullOrEmpty()) {
            container?.visibility = View.VISIBLE
            view.visibility = View.VISIBLE
            copyButton?.setOnClickListener {
                val clipboardManager = view.context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                val clipData = android.content.ClipData.newPlainText("AI Response", text)
                clipboardManager?.setPrimaryClip(clipData)
            }
        } else {
            container?.visibility = View.GONE
            view.visibility = View.GONE
        }
    }

    /**
     * Creates the thread view containing a thread icon and reply count [TextView].
     *
     * Inflates `cometchat_thread_view.xml`.
     *
     * @param context The Android context
     * @return The inflated thread view
     */
    fun createThreadView(context: Context): View {
        return View.inflate(context, R.layout.cometchat_thread_view, null)
    }

    /**
     * Creates the footer view containing a reaction container.
     *
     * Inflates `cometchat_reaction_layout_container.xml` and sets gravity based on alignment:
     * - RIGHT alignment: END gravity
     * - Other alignments: START gravity
     *
     * @param context The Android context
     * @param alignment The bubble alignment
     * @return The inflated footer/reactions view
     */
    fun createFooterView(
        context: Context,
        alignment: UIKitConstants.MessageBubbleAlignment
    ): View {
        val view = View.inflate(context, R.layout.cometchat_reaction_layout_container, null)
        val reactionLayout = view.findViewById<LinearLayout>(R.id.cometchat_reaction_layout_parent_container)
        val gravity = if (alignment == UIKitConstants.MessageBubbleAlignment.RIGHT) {
            Gravity.END
        } else {
            Gravity.START
        }
        val layoutParams = LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT)
        layoutParams.gravity = gravity
        reactionLayout?.layoutParams = layoutParams
        return view
    }

    // ================================================================
    // Default Slot View Binding (moved from MessageBubbleUtils)
    // ================================================================

    /**
     * Binds the sender's avatar image and name to the leading view.
     *
     * @param view The leading view created by [createLeadingView]
     * @param message The message whose sender avatar to display
     * @param alignment The bubble alignment
     */
    fun bindLeadingView(
        view: View,
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment
    ) {
        val avatar = view.findViewById<CometChatAvatar>(R.id.avatar)
        val sender = message.sender
        // Use sender name if available, otherwise use a placeholder
        // This handles cases where sender might be null (e.g., some custom messages)
        val name = sender?.name?.takeIf { it.isNotEmpty() } ?: "?"
        val url = sender?.avatar
        avatar.setAvatar(name, url)
    }

    /**
     * Binds the sender name and optionally the sent time to the header view.
     *
     * For RIGHT-aligned (outgoing) messages:
     * - Sender name is hidden (outgoing messages don't show sender name)
     * - Time is hidden (time is shown in status info view instead)
     *
     * For LEFT-aligned (incoming) messages:
     * - Sender name is shown with styling from [style]
     * - Time visibility depends on [timeStampAlignment]:
     *   - TOP: Time is shown in header view
     *   - BOTTOM: Time is hidden (shown in status info view instead)
     *
     * @param view The header view created by [createHeaderView]
     * @param message The message to display header for
     * @param alignment The bubble alignment
     * @param style The bubble style containing sender name text color and appearance
     * @param timeStampAlignment Controls where timestamp is displayed (TOP = header, BOTTOM = status info)
     */
    fun bindHeaderView(
        view: View,
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        style: CometChatMessageBubbleStyle? = null,
        timeStampAlignment: UIKitConstants.TimeStampAlignment = UIKitConstants.TimeStampAlignment.BOTTOM
    ) {
        val nameText = view.findViewById<TextView>(R.id.cometchat_bubble_header_name_tv)
        val cometchatDate = view.findViewById<CometChatDate>(R.id.cometchat_bubble_header_time)

        // For RIGHT-aligned (outgoing) messages, hide both sender name and time
        // Time is shown in status info view for outgoing messages
        if (alignment == UIKitConstants.MessageBubbleAlignment.RIGHT) {
            nameText.visibility = View.GONE
            cometchatDate.visibility = View.GONE
            return
        }

        // Set sender name (only for LEFT-aligned messages)
        val sender = message.sender
        nameText.text = sender?.name ?: ""
        nameText.maxLines = 1
        nameText.ellipsize = android.text.TextUtils.TruncateAt.END
        nameText.visibility = View.VISIBLE

        // Apply sender name styling from bubble style
        // Note: Apply text appearance FIRST, then text color, because setTextAppearance can override color
        if (style != null) {
            if (style.senderNameTextAppearance != 0) {
                nameText.setTextAppearance(style.senderNameTextAppearance)
            }
            if (style.senderNameTextColor != 0) {
                nameText.setTextColor(style.senderNameTextColor)
            }
        } else {
            // Apply default styling when no style is provided
            nameText.setTextAppearance(CometChatTheme.getTextAppearanceCaption1Medium(view.context))
            nameText.setTextColor(CometChatTheme.getTextColorHighlight(view.context))
        }

        // Show time in header only when timeStampAlignment is TOP
        if (timeStampAlignment == UIKitConstants.TimeStampAlignment.TOP && message.sentAt > 0) {
            style?.dateStyle?.let { cometchatDate.setStyle(it) }
            cometchatDate.setDate(message.sentAt, DatePattern.TIME)
            cometchatDate.visibility = View.VISIBLE
        } else {
            // Hide time in header - time is shown in status info view (bottom) by default
            cometchatDate.visibility = View.GONE
        }
    }

    /**
     * Binds the time, receipt status, and applies 60% opacity background to the status info view.
     *
     * When [timeStampAlignment] is TOP, the time is hidden in the status info view
     * (it's shown in the header view instead).
     *
     * @param view The status info view created by [createStatusInfoView]
     * @param message The message to display status for
     * @param alignment The bubble alignment
     * @param style The bubble style containing dateStyle and messageReceiptStyle
     * @param timeFormat Optional custom time format for message timestamps
     * @param dateTimeFormatter Optional custom date/time formatter callback
     * @param timeStampAlignment Controls where timestamp is displayed (TOP = header, BOTTOM = status info)
     * @param receiptsVisibility Controls visibility of the receipt indicator (View.VISIBLE, View.GONE, View.INVISIBLE)
     */
    fun bindStatusInfoView(
        view: View,
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        style: CometChatMessageBubbleStyle,
        timeFormat: SimpleDateFormat? = null,
        dateTimeFormatter: DateTimeFormatterCallback? = null,
        timeStampAlignment: UIKitConstants.TimeStampAlignment = UIKitConstants.TimeStampAlignment.BOTTOM,
        receiptsVisibility: Int = View.VISIBLE
    ) {
        val receipt = view.findViewById<CometChatReceipt>(R.id.receipt)
        val dateTimeContainer = view.findViewById<MaterialCardView>(R.id.date_time_container)
        val cometchatDate = view.findViewById<CometChatDate>(R.id.date_time)

        // Pin/Save indicators in the bubble footer: [pin][saved] • [time] [receipt]. Each shows when
        // its attribute is present (presence is the boolean); the separator dot shows when either is
        // present. Covers every bubble type since the status-info view is shared. Tint follows the
        // timestamp color: white on outgoing bubbles, N600 on incoming. Deleted messages never show
        // them — the tombstone bubble should not advertise a pin/save state.
        val showPin = message.isPinned && message.deletedAt == 0L
        val showSaved = message.isSaved && message.deletedAt == 0L
        val pinIndicator = view.findViewById<android.widget.ImageView>(R.id.status_pin_indicator)
        val savedIndicator = view.findViewById<android.widget.ImageView>(R.id.status_saved_indicator)
        val pinDot = view.findViewById<android.widget.ImageView>(R.id.status_pin_dot)
        pinIndicator?.visibility = if (showPin) View.VISIBLE else View.GONE
        savedIndicator?.visibility = if (showSaved) View.VISIBLE else View.GONE
        pinDot?.visibility = if (showPin || showSaved) View.VISIBLE else View.GONE

        Utils.initMaterialCard(dateTimeContainer)

        // Apply dateStyle from bubble style
        val dateStyle = style.dateStyle ?: CometChatDateStyle.default(view.context)
        cometchatDate.setStyle(dateStyle)

        // A sticker's outer bubble is transparent, so its footer sits on the chat background and
        // the timestamp falls back to the neutral (dark) date colour even on an outgoing message.
        // Everything else in that footer must follow the timestamp rather than the alignment,
        // otherwise the white outgoing tint leaves the pin/save glyph and the sent/delivered ticks
        // invisible against the light chip.
        val isSticker = message.category == CometChatConstants.CATEGORY_CUSTOM &&
            message.type == EXTENSION_STICKER
        val timestampTint = dateStyle.textColor.takeIf { it != 0 }
            ?: CometChatTheme.getTextColorSecondary(view.context)

        if (showPin || showSaved) {
            val indicatorTint = when {
                isSticker -> timestampTint
                alignment == UIKitConstants.MessageBubbleAlignment.RIGHT -> android.graphics.Color.WHITE
                else -> androidx.core.content.ContextCompat.getColor(view.context, R.color.cometchat_color_neutral_600)
            }
            pinIndicator?.setColorFilter(indicatorTint)
            savedIndicator?.setColorFilter(indicatorTint)
            pinDot?.setColorFilter(indicatorTint)
        }

        // Apply receiptStyle from bubble style
        val baseReceiptStyle = style.messageReceiptStyle ?: CometChatReceiptStyle.default(view.context)
        // Read stays its own highlight colour (it carries meaning); the neutral states follow the
        // timestamp so they stay legible on the sticker's transparent bubble.
        val receiptStyle = if (isSticker) {
            baseReceiptStyle.copy(
                waitIconTint = timestampTint,
                sentIconTint = timestampTint,
                deliveredIconTint = timestampTint
            )
        } else {
            baseReceiptStyle
        }
        receipt.setStyle(receiptStyle)

        // Set receipt status
        receipt.setReceipt(message)

        // Apply custom time format if provided
        timeFormat?.let { cometchatDate.setTimeFormat(it) }
        
        // Apply custom date/time formatter callback if provided
        dateTimeFormatter?.let { cometchatDate.setDateTimeFormatterCallback(it) }

        // Set time - only show in status info when timeStampAlignment is BOTTOM
        // When TOP, time is shown in header view instead
        val shouldShowTimeInStatusInfo = timeStampAlignment == UIKitConstants.TimeStampAlignment.BOTTOM
        if (shouldShowTimeInStatusInfo && message.sentAt > 0) {
            cometchatDate.setDate(message.sentAt, DatePattern.TIME)
            cometchatDate.visibility = View.VISIBLE
        } else {
            cometchatDate.visibility = View.GONE
        }

        // Determine if receipt should be hidden
        // First check the receiptsVisibility setting, then the message-based logic
        val shouldHideReceipt = receiptsVisibility == View.GONE || 
            (receiptsVisibility == View.VISIBLE && shouldHideReceipt(message))
        receipt.visibility = when {
            receiptsVisibility == View.INVISIBLE -> View.INVISIBLE
            shouldHideReceipt -> View.GONE
            else -> View.VISIBLE
        }

        // Apply 60% opacity background (alpha 153) — mirrors Java reference
        val strokeWidth = cometchatDate.getDateStrokeWidth()
        val strokeColor = cometchatDate.getStrokeColor()
        val cornerRadius = cometchatDate.getDateCornerRadius()
        val backgroundColor = cometchatDate.getDateBackgroundColor()

        // Make the date itself transparent (styling moves to the container)
        cometchatDate.setDateBackgroundColor(Color.TRANSPARENT)
        cometchatDate.setStrokeColor(Color.TRANSPARENT)
        cometchatDate.setDateStrokeWidth(0)

        dateTimeContainer.strokeColor = 0
        if (backgroundColor != 0) {
            dateTimeContainer.setCardBackgroundColor(applyColorWithAlpha(backgroundColor, 153))
        }
        dateTimeContainer.setCornerRadiusCompat(cornerRadius.toFloat())
        dateTimeContainer.strokeWidth = strokeWidth
        dateTimeContainer.strokeColor = strokeColor
    }

    /**
     * Binds the quoted message preview to the reply view.
     *
     * Shows the preview when `message.quotedMessage != null` AND `message.deletedAt == 0`.
     * Hides the close icon (not applicable in bubble context).
     * Applies incoming/outgoing styles based on whether the sender is the logged-in user.
     *
     * @param view The reply view created by [createReplyView]
     * @param message The message containing the quoted message
     * @param alignment The bubble alignment
     * @param textFormatters Optional list of text formatters for text messages
     * @param incomingStyle Optional style for incoming message previews
     * @param outgoingStyle Optional style for outgoing message previews
     * @param onMessagePreviewClick Optional click listener for the message preview
     */
    fun bindReplyView(
        view: View,
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        textFormatters: List<CometChatTextFormatter> = emptyList(),
        incomingStyle: CometChatMessagePreviewStyle? = null,
        outgoingStyle: CometChatMessagePreviewStyle? = null,
        onMessagePreviewClick: ((BaseMessage) -> Unit)? = null
    ) {
        val messagePreview = view.findViewById<CometChatMessagePreview>(R.id.reply_message_preview)

        if (messagePreview != null && message.deletedAt == 0L) {
            val quotedMessage = message.quotedMessage
            if (quotedMessage != null) {
                // Determine if this is an outgoing message (sent by logged-in user)
                val isOutgoing = try {
                    val loggedInUser = CometChatUIKit.getLoggedInUser()
                    loggedInUser?.uid == message.sender?.uid
                } catch (e: Exception) {
                    false
                }

                // Apply appropriate style based on message direction
                val style = if (isOutgoing) {
                    outgoingStyle ?: CometChatMessagePreviewStyle.outgoing(view.context)
                } else {
                    incomingStyle ?: CometChatMessagePreviewStyle.incoming(view.context)
                }
                messagePreview.setStyle(style)

                // Hide close icon (not applicable in bubble context)
                messagePreview.setCloseIconVisibility(View.GONE)
                messagePreview.visibility = View.VISIBLE

                // Set click listener for the message preview
                if (onMessagePreviewClick != null) {
                    messagePreview.setOnMessagePreviewClickListener {
                        onMessagePreviewClick(quotedMessage)
                    }
                } else {
                    messagePreview.setOnMessagePreviewClickListener(null)
                }

                // Bind message content using the setMessage method
                messagePreview.setMessage(
                    context = view.context,
                    message = quotedMessage,
                    textFormatters = textFormatters,
                    formattingType = UIKitConstants.FormattingType.MESSAGE_BUBBLE,
                    alignment = alignment
                )
            } else {
                messagePreview.visibility = View.GONE
            }
        } else {
            messagePreview?.visibility = View.GONE
        }
    }

    /**
     * Binds the moderation indicator and AI copy button to the bottom view.
     *
     * Shows the moderation indicator only for disapproved [TextMessage] or [MediaMessage].
     * Shows the copy button only for [AIAssistantMessage] with non-empty text.
     *
     * @param view The bottom view created by [createBottomView]
     * @param message The message to check moderation status for
     * @param alignment The bubble alignment
     */
    fun bindBottomView(
        view: View,
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment
    ) {
        val parent = view.parent as? View
        val params = parent?.layoutParams as? LinearLayout.LayoutParams

        val moderationContainer = view.findViewById<LinearLayout>(R.id.moderation_container)

        when (message) {
            is AIAssistantMessage -> {
                // The AI copy button is rendered in the `ai_copy_view` slot OUTSIDE the
                // bubble card (see [bindAiCopyView]); the in-bubble bottom view stays hidden.
                moderationContainer?.visibility = View.GONE
                if (params != null) {
                    params.width = WRAP_CONTENT
                }
                view.visibility = View.GONE
            }
            is TextMessage -> {
                if (UIKitConstants.ModerationConstants.DISAPPROVED == message.moderationStatus?.name?.lowercase()) {
                    // Set a fixed width on the message_container so children can fill it
                    // view → bottomViewContainer → message_container → MaterialCardView
                    val messageContainer = parent?.parent as? View
                    val fixedWidth = Utils.convertDpToPx(view.context, 260)
                    val mcParams = messageContainer?.layoutParams
                    if (mcParams != null) {
                        mcParams.width = fixedWidth
                        messageContainer.layoutParams = mcParams
                    }
                    if (params != null) {
                        params.width = MATCH_PARENT
                    }
                    moderationContainer?.visibility = View.VISIBLE
                    // Style the moderation text in error/red color
                    val messageTextView = view.findViewById<android.widget.TextView>(R.id.message)
                    messageTextView?.setTextColor(CometChatTheme.getErrorColor(view.context))
                    val iconView = view.findViewById<android.widget.ImageView>(R.id.icon)
                    iconView?.setColorFilter(CometChatTheme.getErrorColor(view.context))
                    view.visibility = View.VISIBLE
                } else {
                    if (params != null) {
                        params.width = WRAP_CONTENT
                    }
                    val messageContainer = parent?.parent as? View
                    val mcParams = messageContainer?.layoutParams
                    if (mcParams != null) {
                        mcParams.width = WRAP_CONTENT
                        messageContainer.layoutParams = mcParams
                    }
                    moderationContainer?.visibility = View.GONE
                    view.visibility = View.GONE
                }
            }
            is MediaMessage -> {
                if (UIKitConstants.ModerationConstants.DISAPPROVED == message.moderationStatus?.name?.lowercase()) {
                    val messageContainer = parent?.parent as? View
                    val fixedWidth = view.resources.getDimensionPixelSize(R.dimen.cometchat_240dp)
                    val mcParams = messageContainer?.layoutParams
                    if (mcParams != null) {
                        mcParams.width = fixedWidth
                        messageContainer.layoutParams = mcParams
                    }
                    if (params != null) {
                        params.width = MATCH_PARENT
                    }
                    moderationContainer?.visibility = View.VISIBLE
                    // Style the moderation text in error/red color
                    val messageTextView = view.findViewById<android.widget.TextView>(R.id.message)
                    messageTextView?.setTextColor(CometChatTheme.getErrorColor(view.context))
                    val iconView = view.findViewById<android.widget.ImageView>(R.id.icon)
                    iconView?.setColorFilter(CometChatTheme.getErrorColor(view.context))
                    view.visibility = View.VISIBLE
                } else {
                    if (params != null) {
                        params.width = WRAP_CONTENT
                    }
                    val messageContainer = parent?.parent as? View
                    val mcParams = messageContainer?.layoutParams
                    if (mcParams != null) {
                        mcParams.width = WRAP_CONTENT
                        messageContainer.layoutParams = mcParams
                    }
                    moderationContainer?.visibility = View.GONE
                    view.visibility = View.GONE
                }
            }
            else -> {
                if (params != null) {
                    params.width = WRAP_CONTENT
                }
                moderationContainer?.visibility = View.GONE
                view.visibility = View.GONE
            }
        }
        parent?.layoutParams = params
    }

    /**
     * Binds the thread reply count to the thread view.
     *
     * Shows "1 Reply" or "{count} Replies" when `message.replyCount > 0` AND `message.deletedAt == 0`.
     *
     * @param view The thread view created by [createThreadView]
     * @param message The message to display thread info for
     * @param alignment The bubble alignment
     */
    fun bindThreadView(
        view: View,
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        style: CometChatMessageBubbleStyle? = null
    ) {
        val textView = view.findViewById<TextView>(R.id.cometchat_thread_reply_count)
        val imageView = view.findViewById<ImageView>(R.id.cometchat_thread_left_image)

        if (message.deletedAt == 0L && message.replyCount > 0) {
            imageView?.visibility = View.VISIBLE
            textView?.visibility = View.VISIBLE

            // The thread indicator carries no styling in its layout, so the theme has to be
            // applied here — otherwise the count renders in the platform default color and
            // ignores both the Kit theme and any builder override.
            val resolved = style ?: CometChatMessageBubbleStyle.default(view.context)
            resolved.threadIndicatorTextAppearance
                .takeIf { it != 0 }
                ?.let { textView?.setTextAppearance(it) }
            resolved.threadIndicatorTextColor
                .takeIf { it != 0 }
                ?.let { textView?.setTextColor(it) }
            resolved.threadIndicatorIconTint
                .takeIf { it != 0 }
                ?.let { imageView?.imageTintList = ColorStateList.valueOf(it) }

            val replyText = if (message.replyCount == 1) {
                "${message.replyCount.toLocalizedString(view.context)} ${view.context.getString(R.string.cometchat_reply)}"
            } else {
                "${message.replyCount.toLocalizedString(view.context)} ${view.context.getString(R.string.cometchat_replies)}"
            }
            textView?.text = replyText
        } else {
            imageView?.visibility = View.GONE
            textView?.visibility = View.GONE
        }
    }

    /**
     * Binds reaction data from the message to the footer view.
     *
     * Finds the [CometChatMessageReaction] widget and populates it with reaction chips.
     * Shows the view when reactions exist, hides when they don't.
     *
     * @param view The footer view created by [createFooterView]
     * @param message The message containing reactions
     * @param alignment The bubble alignment
     */
    fun bindFooterView(
        view: View,
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment
    ) {
        val reactions = message.reactions
        if (reactions != null && reactions.isNotEmpty()) {
            view.visibility = View.VISIBLE
            val messageReaction = view.findViewById<com.cometchat.uikit.kotlin.presentation.shared.reaction.CometChatMessageReaction>(R.id.cometchat_reaction_view)
            messageReaction?.bindReactionsToMessage(message, REACTION_LIMIT)
        } else {
            view.visibility = View.GONE
        }
    }

    /**
     * Binds reaction callbacks to the footer view's [CometChatMessageReaction] widget.
     *
     * Should be called by the adapter after [bindFooterView] to wire up click handlers.
     */
    fun bindReactionCallbacks(
        view: View,
        @StyleRes reactionStyle: Int,
        onReactionClick: com.cometchat.uikit.kotlin.presentation.shared.reaction.OnReactionClick?,
        onReactionLongClick: com.cometchat.uikit.kotlin.presentation.shared.reaction.OnReactionLongClick?,
        onAddMoreReactionsClick: com.cometchat.uikit.kotlin.presentation.shared.reaction.OnAddMoreReactionsClick?
    ) {
        val messageReaction = view.findViewById<com.cometchat.uikit.kotlin.presentation.shared.reaction.CometChatMessageReaction>(R.id.cometchat_reaction_view)
        if (messageReaction != null) {
            if (reactionStyle != 0) messageReaction.setStyle(reactionStyle)
            messageReaction.setOnReactionClick(onReactionClick)
            messageReaction.setOnReactionLongClick(onReactionLongClick)
            messageReaction.setOnAddMoreReactionsClick(onAddMoreReactionsClick)
        }
    }

    private const val REACTION_LIMIT = 4

    // ================================================================
    // Private Helpers (moved from MessageBubbleUtils)
    // ================================================================

    /**
     * Determines whether the receipt indicator should be hidden for a message.
     *
     * Receipts are hidden when:
     * - The message is deleted
     * - No logged-in user exists
     * - The message was not sent by the logged-in user
     * - The message category is not "message" or "interactive"
     */
    private fun shouldHideReceipt(message: BaseMessage): Boolean {
        if (message.deletedAt != 0L) return true

        val loggedInUser = try {
            CometChatUIKit.getLoggedInUser()
        } catch (e: Exception) {
            null
        } ?: return true

        val sender = message.sender ?: return true
        val category = message.category

        val isMessageOrInteractive = category == "message" || category == "interactive"
        if (isMessageOrInteractive) {
            return sender.uid != loggedInUser.uid
        }

        // Check for incrementUnreadCount in metadata
        val metadata = message.metadata
        if (metadata != null && metadata.has("incrementUnreadCount")) {
            return sender.uid != loggedInUser.uid
        }

        return true
    }

    /**
     * Applies an alpha value to a color.
     */
    private fun applyColorWithAlpha(color: Int, alpha: Int): Int {
        val red = Color.red(color)
        val green = Color.green(color)
        val blue = Color.blue(color)
        return Color.argb(alpha, red, green, blue)
    }

    /**
     * Opens the fullscreen image viewer over [attachments], starting at [startIndex] with swipe
     * navigation through the rest (multi-attachment grid preview).
     */
    @androidx.annotation.VisibleForTesting
    internal fun openImagesPreview(context: Context, attachments: List<Attachment>, startIndex: Int) {
        if (attachments.isEmpty()) return
        context.startActivity(
            CometChatImageViewerActivity.createIntent(
                context,
                // Offline on (D-324, BEH-MEDIA-18): the local copy first, then the URL; today's URL otherwise.
                attachments.map { MediaViewerSource.of(it) },
                attachments.map { it.fileMimeType.orEmpty() },
                attachments.map { it.fileName.orEmpty() },
                startIndex.coerceIn(0, attachments.lastIndex)
            )
        )
    }

    /**
     * Plays a grid video tile. Offline on with a local copy (D-324): the in-app player reads that
     * copy in-process — the SDK keeps media in `noBackupFilesDir`, which no FileProvider path
     * exposes, so it is never handed to another app. Otherwise today's external player on the URL
     * (offline on, an http(s) URL only: BEH-MEDIA-21).
     */
    @androidx.annotation.VisibleForTesting
    internal fun openVideoInPlayer(context: Context, attachment: Attachment) {
        val source = MediaViewerSource.of(attachment)
        if (MediaViewerSource.localFile(context, source) != null) {
            context.startActivity(
                com.cometchat.uikit.kotlin.presentation.shared.mediaviewer.CometChatVideoViewerActivity.createIntent(
                    context,
                    listOf(source),
                    listOf(attachment.fileName.orEmpty()),
                    listOf(attachment.fileMimeType?.takeIf { it.isNotEmpty() } ?: "video/*")
                )
            )
            return
        }
        MediaUtils.openMediaInPlayer(context, MediaViewerSource.openableUrl(attachment), attachment.fileMimeType)
    }
}

/**
 * Container values a per-type bubble style (text, image, file…) can set for the whole bubble:
 * background, corners, stroke, sender name, thread row, time and receipt styles. Unset values are
 * [STYLE_NOT_SET] / [DIMENSION_NOT_SET] / null and leave the incoming/outgoing style in place.
 */
internal data class ContentStyleOverrides(
    @ColorInt val backgroundColor: Int = STYLE_NOT_SET,
    val backgroundDrawable: android.graphics.drawable.Drawable? = null,
    @Dimension val cornerRadius: Float = DIMENSION_NOT_SET,
    @Dimension val strokeWidth: Float = DIMENSION_NOT_SET,
    @ColorInt val strokeColor: Int = STYLE_NOT_SET,
    @StyleRes val senderNameTextAppearance: Int = STYLE_NOT_SET,
    @ColorInt val senderNameTextColor: Int = STYLE_NOT_SET,
    @StyleRes val threadIndicatorTextAppearance: Int = STYLE_NOT_SET,
    @ColorInt val threadIndicatorTextColor: Int = STYLE_NOT_SET,
    @ColorInt val threadIndicatorIconTint: Int = STYLE_NOT_SET,
    @StyleRes val timestampTextAppearance: Int = STYLE_NOT_SET,
    @ColorInt val timestampTextColor: Int = STYLE_NOT_SET,
    val dateStyle: CometChatDateStyle? = null,
    val messageReceiptStyle: CometChatReceiptStyle? = null,
    @Dimension val topStartCornerRadius: Float = DIMENSION_NOT_SET,
    @Dimension val topEndCornerRadius: Float = DIMENSION_NOT_SET,
    @Dimension val bottomStartCornerRadius: Float = DIMENSION_NOT_SET,
    @Dimension val bottomEndCornerRadius: Float = DIMENSION_NOT_SET
) {
    /**
     * [base] with every value set here laid over it. A background set here, colour or drawable,
     * replaces the base's whole background.
     */
    fun applyTo(base: CometChatMessageBubbleStyle): CometChatMessageBubbleStyle {
        fun c(v: Int, b: Int) = if (v == STYLE_NOT_SET || v == 0) b else v
        fun d(v: Float, b: Float) = if (v == DIMENSION_NOT_SET) b else v
        return base.copy(
            backgroundColor = resolveStyleColor(backgroundColor, base.backgroundColor),
            backgroundDrawable = backgroundDrawable ?: base.backgroundDrawable.takeIf { backgroundColor == STYLE_NOT_SET },
            cornerRadius = d(cornerRadius, base.cornerRadius),
            strokeWidth = d(strokeWidth, base.strokeWidth),
            strokeColor = resolveStyleColor(strokeColor, base.strokeColor),
            senderNameTextAppearance = c(senderNameTextAppearance, base.senderNameTextAppearance),
            senderNameTextColor = c(senderNameTextColor, base.senderNameTextColor),
            threadIndicatorTextAppearance = c(threadIndicatorTextAppearance, base.threadIndicatorTextAppearance),
            threadIndicatorTextColor = c(threadIndicatorTextColor, base.threadIndicatorTextColor),
            threadIndicatorIconTint = c(threadIndicatorIconTint, base.threadIndicatorIconTint),
            timestampTextAppearance = c(timestampTextAppearance, base.timestampTextAppearance),
            timestampTextColor = c(timestampTextColor, base.timestampTextColor),
            dateStyle = dateStyle ?: base.dateStyle,
            messageReceiptStyle = messageReceiptStyle ?: base.messageReceiptStyle,
            topStartCornerRadius = resolveCornerRadius(topStartCornerRadius, base.topStartCornerRadius),
            topEndCornerRadius = resolveCornerRadius(topEndCornerRadius, base.topEndCornerRadius),
            bottomStartCornerRadius = resolveCornerRadius(bottomStartCornerRadius, base.bottomStartCornerRadius),
            bottomEndCornerRadius = resolveCornerRadius(bottomEndCornerRadius, base.bottomEndCornerRadius)
        )
    }

    companion object {
        fun of(s: CometChatTextBubbleStyle) = ContentStyleOverrides(
            s.backgroundColor, s.backgroundDrawable, s.cornerRadius, s.strokeWidth, s.strokeColor,
            s.senderNameTextAppearance, s.senderNameTextColor,
            s.threadIndicatorTextAppearance, s.threadIndicatorTextColor, s.threadIndicatorIconTint,
            s.timestampTextAppearance, s.timestampTextColor,
            s.dateStyle, s.messageReceiptStyle,
            s.topStartCornerRadius, s.topEndCornerRadius, s.bottomStartCornerRadius, s.bottomEndCornerRadius
        )
        fun of(s: CometChatImageBubbleStyle) = ContentStyleOverrides(
            s.backgroundColor, s.backgroundDrawable, s.cornerRadius, s.strokeWidth, s.strokeColor,
            s.senderNameTextAppearance, s.senderNameTextColor,
            s.threadIndicatorTextAppearance, s.threadIndicatorTextColor, s.threadIndicatorIconTint,
            s.timestampTextAppearance, s.timestampTextColor,
            s.dateStyle, s.messageReceiptStyle,
            s.topStartCornerRadius, s.topEndCornerRadius, s.bottomStartCornerRadius, s.bottomEndCornerRadius
        )
        fun of(s: CometChatVideoBubbleStyle) = ContentStyleOverrides(
            s.backgroundColor, s.backgroundDrawable, s.cornerRadius, s.strokeWidth, s.strokeColor,
            s.senderNameTextAppearance, s.senderNameTextColor,
            s.threadIndicatorTextAppearance, s.threadIndicatorTextColor, s.threadIndicatorIconTint,
            s.timestampTextAppearance, s.timestampTextColor,
            s.dateStyle, s.messageReceiptStyle,
            s.topStartCornerRadius, s.topEndCornerRadius, s.bottomStartCornerRadius, s.bottomEndCornerRadius
        )
        fun of(s: CometChatAudioBubbleStyle) = ContentStyleOverrides(
            s.backgroundColor, s.backgroundDrawable, s.cornerRadius, s.strokeWidth, s.strokeColor,
            s.senderNameTextAppearance, s.senderNameTextColor,
            s.threadIndicatorTextAppearance, s.threadIndicatorTextColor, s.threadIndicatorIconTint,
            s.timestampTextAppearance, s.timestampTextColor,
            s.dateStyle, s.messageReceiptStyle,
            s.topStartCornerRadius, s.topEndCornerRadius, s.bottomStartCornerRadius, s.bottomEndCornerRadius
        )
        fun of(s: CometChatFileBubbleStyle) = ContentStyleOverrides(
            s.backgroundColor, s.backgroundDrawable, s.cornerRadius, s.strokeWidth, s.strokeColor,
            s.senderNameTextAppearance, s.senderNameTextColor,
            s.threadIndicatorTextAppearance, s.threadIndicatorTextColor, s.threadIndicatorIconTint,
            s.timestampTextAppearance, s.timestampTextColor,
            s.dateStyle, s.messageReceiptStyle,
            s.topStartCornerRadius, s.topEndCornerRadius, s.bottomStartCornerRadius, s.bottomEndCornerRadius
        )
        fun of(s: CometChatDeleteBubbleStyle) = ContentStyleOverrides(
            s.backgroundColor, s.backgroundDrawable, s.cornerRadius, s.strokeWidth, s.strokeColor,
            s.senderNameTextAppearance, s.senderNameTextColor,
            s.threadIndicatorTextAppearance, s.threadIndicatorTextColor, s.threadIndicatorIconTint,
            s.timestampTextAppearance, s.timestampTextColor,
            s.dateStyle, null,
            s.topStartCornerRadius, s.topEndCornerRadius, s.bottomStartCornerRadius, s.bottomEndCornerRadius
        )
        fun of(s: CometChatPollBubbleStyle) = ContentStyleOverrides(
            s.backgroundColor, s.backgroundDrawable, s.cornerRadius, s.strokeWidth, s.strokeColor,
            s.senderNameTextAppearance, s.senderNameTextColor,
            s.threadIndicatorTextAppearance, s.threadIndicatorTextColor, s.threadIndicatorIconTint,
            s.timestampTextAppearance, s.timestampTextColor,
            s.dateStyle, s.messageReceiptStyle,
            s.topStartCornerRadius, s.topEndCornerRadius, s.bottomStartCornerRadius, s.bottomEndCornerRadius
        )
        fun of(s: CometChatStickerBubbleStyle) = ContentStyleOverrides(
            s.backgroundColor, s.backgroundDrawable, s.cornerRadius, s.strokeWidth, s.strokeColor,
            s.senderNameTextAppearance, s.senderNameTextColor,
            s.threadIndicatorTextAppearance, s.threadIndicatorTextColor, s.threadIndicatorIconTint,
            s.timestampTextAppearance, s.timestampTextColor,
            s.dateStyle, s.messageReceiptStyle,
            s.topStartCornerRadius, s.topEndCornerRadius, s.bottomStartCornerRadius, s.bottomEndCornerRadius
        )
        fun of(s: CometChatCollaborativeBubbleStyle) = ContentStyleOverrides(
            s.backgroundColor, s.backgroundDrawable, s.cornerRadius, s.strokeWidth, s.strokeColor,
            s.senderNameTextAppearance, s.senderNameTextColor,
            s.threadIndicatorTextAppearance, s.threadIndicatorTextColor, s.threadIndicatorIconTint,
            s.timestampTextAppearance, s.timestampTextColor,
            s.dateStyle, s.messageReceiptStyle,
            s.topStartCornerRadius, s.topEndCornerRadius, s.bottomStartCornerRadius, s.bottomEndCornerRadius
        )
        fun of(s: CometChatMeetCallBubbleStyle) = ContentStyleOverrides(
            s.backgroundColor, s.backgroundDrawable, s.cornerRadius, s.strokeWidth, s.strokeColor,
            s.senderNameTextAppearance, s.senderNameTextColor,
            s.threadIndicatorTextAppearance, s.threadIndicatorTextColor, s.threadIndicatorIconTint,
            s.timestampTextAppearance, s.timestampTextColor,
            null, null,
            s.topStartCornerRadius, s.topEndCornerRadius, s.bottomStartCornerRadius, s.bottomEndCornerRadius
        )
    }
}

// Inside CometChatMessageBubble the wrapper card draws the per-type border and background
// drawable for the whole bubble (ContentStyleOverrides), so the transparent content view must
// not draw them again around its own area — that left a second border across the bubble.
internal fun CometChatAudioBubbleStyle.withoutChrome(): CometChatAudioBubbleStyle = copy(strokeWidth = 0f, strokeColor = 0, backgroundDrawable = null)
internal fun CometChatCollaborativeBubbleStyle.withoutChrome(): CometChatCollaborativeBubbleStyle = copy(strokeWidth = 0f, strokeColor = 0, backgroundDrawable = null)
internal fun CometChatDeleteBubbleStyle.withoutChrome(): CometChatDeleteBubbleStyle = copy(strokeWidth = 0f, strokeColor = 0, backgroundDrawable = null)
internal fun CometChatFileBubbleStyle.withoutChrome(): CometChatFileBubbleStyle = copy(strokeWidth = 0f, strokeColor = 0, backgroundDrawable = null)
internal fun CometChatImageBubbleStyle.withoutChrome(): CometChatImageBubbleStyle = copy(strokeWidth = 0f, strokeColor = 0, backgroundDrawable = null)
internal fun CometChatMeetCallBubbleStyle.withoutChrome(): CometChatMeetCallBubbleStyle = copy(strokeWidth = 0f, strokeColor = 0, backgroundDrawable = null)
internal fun CometChatPollBubbleStyle.withoutChrome(): CometChatPollBubbleStyle = copy(strokeWidth = 0f, strokeColor = 0, backgroundDrawable = null)
internal fun CometChatStickerBubbleStyle.withoutChrome(): CometChatStickerBubbleStyle = copy(strokeWidth = 0f, strokeColor = 0, backgroundDrawable = null)
internal fun CometChatTextBubbleStyle.withoutChrome(): CometChatTextBubbleStyle = copy(strokeWidth = 0f, strokeColor = 0, backgroundDrawable = null)
internal fun CometChatVideoBubbleStyle.withoutChrome(): CometChatVideoBubbleStyle = copy(strokeWidth = 0f, strokeColor = 0, backgroundDrawable = null)
