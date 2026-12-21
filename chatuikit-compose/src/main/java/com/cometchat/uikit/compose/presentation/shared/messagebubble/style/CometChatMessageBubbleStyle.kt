package com.cometchat.uikit.compose.presentation.shared.messagebubble.style

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cometchat.uikit.compose.presentation.shared.baseelements.avatar.CometChatAvatarStyle
import com.cometchat.uikit.compose.presentation.shared.baseelements.date.DateStyle
import com.cometchat.uikit.compose.presentation.shared.formatters.style.CometChatMentionStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.aiassistantbubble.CometChatAIAssistantBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagepreview.CometChatMessagePreviewStyle
import com.cometchat.uikit.compose.presentation.shared.moderation.CometChatModerationViewStyle
import com.cometchat.uikit.compose.presentation.shared.reaction.CometChatReactionStyle
import com.cometchat.uikit.compose.presentation.shared.receipts.CometChatReceiptsStyle
import com.cometchat.uikit.compose.theme.CometChatTheme

/**
 * Base style configuration for [CometChatMessageBubble] composable.
 *
 * This open class defines the shared visual appearance properties common to all
 * message bubble types: background color, corner radius, border styling, padding,
 * sender name styling, thread indicator styling, and timestamp styling.
 *
 * Per-bubble-type style classes (e.g., [CometChatTextBubbleStyle],
 * [CometChatAudioBubbleStyle]) extend this class and add content-specific
 * properties while inheriting the common wrapper properties.
 *
 * Use the companion object's factory functions to create instances:
 * - [default] for a neutral style
 * - [incoming] for incoming (left-aligned) messages
 * - [outgoing] for outgoing (right-aligned) messages
 *
 * Example usage:
 * ```kotlin
 * CometChatMessageBubble(
 *     message = message,
 *     alignment = MessageBubbleAlignment.LEFT,
 *     style = CometChatMessageBubbleStyle.incoming()
 * )
 * ```
 *
 * @property backgroundColor The background color of the bubble
 * @property cornerRadius The corner radius of the bubble
 * @property strokeWidth The width of the border stroke (0.dp for no border)
 * @property strokeColor The color of the border stroke
 * @property padding The internal padding of the bubble content
 * @property senderNameTextColor The color of sender name text
 * @property senderNameTextStyle The text style for sender name
 * @property threadIndicatorTextColor The color of thread indicator text
 * @property threadIndicatorTextStyle The text style for thread indicator
 * @property threadIndicatorIconTint The tint color of thread indicator icon
 * @property timestampTextColor The color of timestamp text in status info view
 * @property timestampTextStyle The text style for timestamp
 * @property dateStyle Optional style for the date component within the bubble
 * @property messageReceiptStyle Optional style for the message receipt indicator
 * @property avatarStyle Optional style for the avatar component
 * @property reactionStyle Optional style for the reaction component
 * @property mentionStyle Optional style for mention text rendering
 * @property messagePreviewStyle Optional style for the quoted message preview within the bubble
 * @property moderationViewStyle Optional style for the moderation view
 * @property aiAssistantBubbleStyle Optional style for AI assistant bubble content
 * @property textBubbleStyle Optional style override for text bubble content
 * @property imageBubbleStyle Optional style override for image bubble content
 * @property videoBubbleStyle Optional style override for video bubble content
 * @property fileBubbleStyle Optional style override for file bubble content
 * @property audioBubbleStyle Optional style override for audio bubble content
 * @property deleteBubbleStyle Optional style override for deleted message bubble content
 * @property stickerBubbleStyle Optional style override for sticker bubble content
 * @property pollBubbleStyle Optional style override for poll bubble content
 * @property collaborativeBubbleStyle Optional style override for collaborative bubble content
 * @property meetCallBubbleStyle Optional style override for meet/call bubble content
 * @property topStartCornerRadius Radius of the top-start corner. The default, [Dp.Unspecified], uses the bubble's
 *   resolved corner radius. In right-to-left layouts the start corner is on the right.
 * @property topEndCornerRadius Radius of the top-end corner. The default, [Dp.Unspecified], uses the bubble's
 *   resolved corner radius. In right-to-left layouts the end corner is on the left.
 * @property bottomStartCornerRadius Radius of the bottom-start corner. The default, [Dp.Unspecified], uses the
 *   bubble's resolved corner radius. In right-to-left layouts the start corner is on the right.
 * @property bottomEndCornerRadius Radius of the bottom-end corner. The default, [Dp.Unspecified], uses the bubble's
 *   resolved corner radius. In right-to-left layouts the end corner is on the left.
 *
 * A corner set on a per-type style such as [CometChatTextBubbleStyle] overrides the matching corner of the incoming
 * or outgoing style for that message type; a corner the per-type style leaves unset falls back to it.
 */
@Immutable
open public class CometChatMessageBubbleStyle(
    open public val backgroundColor: Color,
    open public val cornerRadius: Dp,
    open public val strokeWidth: Dp,
    open public val strokeColor: Color,
    open public val padding: PaddingValues,
    open public val senderNameTextColor: Color,
    open public val senderNameTextStyle: TextStyle,
    open public val threadIndicatorTextColor: Color,
    open public val threadIndicatorTextStyle: TextStyle,
    open public val threadIndicatorIconTint: Color,
    open public val timestampTextColor: Color,
    open public val timestampTextStyle: TextStyle,
    // Sub-component style references
    open public val dateStyle: DateStyle? = null,
    open public val messageReceiptStyle: CometChatReceiptsStyle? = null,
    open public val avatarStyle: CometChatAvatarStyle? = null,
    open public val reactionStyle: CometChatReactionStyle? = null,
    open public val mentionStyle: CometChatMentionStyle? = null,
    open public val moderationViewStyle: CometChatModerationViewStyle? = null,
    open public val aiAssistantBubbleStyle: CometChatAIAssistantBubbleStyle? = null,
    open public val messagePreviewStyle: CometChatMessagePreviewStyle? = null,
    // Per-bubble-type style references
    open public val textBubbleStyle: CometChatTextBubbleStyle? = null,
    open public val imageBubbleStyle: CometChatImageBubbleStyle? = null,
    open public val videoBubbleStyle: CometChatVideoBubbleStyle? = null,
    open public val fileBubbleStyle: CometChatFileBubbleStyle? = null,
    open public val audioBubbleStyle: CometChatAudioBubbleStyle? = null,
    open public val deleteBubbleStyle: CometChatDeleteBubbleStyle? = null,
    open public val stickerBubbleStyle: CometChatStickerBubbleStyle? = null,
    open public val pollBubbleStyle: CometChatPollBubbleStyle? = null,
    open public val collaborativeBubbleStyle: CometChatCollaborativeBubbleStyle? = null,
    open public val meetCallBubbleStyle: CometChatMeetCallBubbleStyle? = null,
    /**
     * Radius of the top-start corner. [Dp.Unspecified] falls back to the bubble's resolved corner radius. Start mirrors
     * to the right edge in right-to-left layouts.
     */
    open public val topStartCornerRadius: Dp = Dp.Unspecified,
    /**
     * Radius of the top-end corner. [Dp.Unspecified] falls back to the bubble's resolved corner radius. End mirrors
     * to the left edge in right-to-left layouts.
     */
    open public val topEndCornerRadius: Dp = Dp.Unspecified,
    /**
     * Radius of the bottom-start corner. [Dp.Unspecified] falls back to the bubble's resolved corner radius. Start
     * mirrors to the right edge in right-to-left layouts.
     */
    open public val bottomStartCornerRadius: Dp = Dp.Unspecified,
    /**
     * Radius of the bottom-end corner. [Dp.Unspecified] falls back to the bubble's resolved corner radius. End mirrors
     * to the left edge in right-to-left layouts.
     */
    open public val bottomEndCornerRadius: Dp = Dp.Unspecified
) {

    /** Whether [backgroundColor] is the one [default] filled in, not one the app passed. */
    internal var hasDefaultBackground: Boolean = false

    /** Whether [timestampTextColor] is the one [default] filled in, not one the app passed. */
    internal var hasDefaultTimestampColor: Boolean = false

    /** The incoming/outgoing style this one was built from, when it also holds the list's own type styles. */
    internal var sideStyle: CometChatMessageBubbleStyle? = null

    /** The colours the UI Kit chose for a message type's style. This class has the two flags above instead. */
    internal open val defaultColors: DefaultColors get() = DefaultColors.None

    /** Overload without the per-corner radius parameters, which stay unset. Kept for binary compatibility. */
    @Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
    public constructor(
    backgroundColor: Color,
    cornerRadius: Dp,
    strokeWidth: Dp,
    strokeColor: Color,
    padding: PaddingValues,
    senderNameTextColor: Color,
    senderNameTextStyle: TextStyle,
    threadIndicatorTextColor: Color,
    threadIndicatorTextStyle: TextStyle,
    threadIndicatorIconTint: Color,
    timestampTextColor: Color,
    timestampTextStyle: TextStyle,
    // Sub-component style references
    dateStyle: DateStyle? = null,
    messageReceiptStyle: CometChatReceiptsStyle? = null,
    avatarStyle: CometChatAvatarStyle? = null,
    reactionStyle: CometChatReactionStyle? = null,
    mentionStyle: CometChatMentionStyle? = null,
    moderationViewStyle: CometChatModerationViewStyle? = null,
    aiAssistantBubbleStyle: CometChatAIAssistantBubbleStyle? = null,
    messagePreviewStyle: CometChatMessagePreviewStyle? = null,
    // Per-bubble-type style references
    textBubbleStyle: CometChatTextBubbleStyle? = null,
    imageBubbleStyle: CometChatImageBubbleStyle? = null,
    videoBubbleStyle: CometChatVideoBubbleStyle? = null,
    fileBubbleStyle: CometChatFileBubbleStyle? = null,
    audioBubbleStyle: CometChatAudioBubbleStyle? = null,
    deleteBubbleStyle: CometChatDeleteBubbleStyle? = null,
    stickerBubbleStyle: CometChatStickerBubbleStyle? = null,
    pollBubbleStyle: CometChatPollBubbleStyle? = null,
    collaborativeBubbleStyle: CometChatCollaborativeBubbleStyle? = null,
    meetCallBubbleStyle: CometChatMeetCallBubbleStyle? = null
    ) : this(
        backgroundColor = backgroundColor,
        cornerRadius = cornerRadius,
        strokeWidth = strokeWidth,
        strokeColor = strokeColor,
        padding = padding,
        senderNameTextColor = senderNameTextColor,
        senderNameTextStyle = senderNameTextStyle,
        threadIndicatorTextColor = threadIndicatorTextColor,
        threadIndicatorTextStyle = threadIndicatorTextStyle,
        threadIndicatorIconTint = threadIndicatorIconTint,
        timestampTextColor = timestampTextColor,
        timestampTextStyle = timestampTextStyle,
        dateStyle = dateStyle,
        messageReceiptStyle = messageReceiptStyle,
        avatarStyle = avatarStyle,
        reactionStyle = reactionStyle,
        mentionStyle = mentionStyle,
        moderationViewStyle = moderationViewStyle,
        aiAssistantBubbleStyle = aiAssistantBubbleStyle,
        messagePreviewStyle = messagePreviewStyle,
        textBubbleStyle = textBubbleStyle,
        imageBubbleStyle = imageBubbleStyle,
        videoBubbleStyle = videoBubbleStyle,
        fileBubbleStyle = fileBubbleStyle,
        audioBubbleStyle = audioBubbleStyle,
        deleteBubbleStyle = deleteBubbleStyle,
        stickerBubbleStyle = stickerBubbleStyle,
        pollBubbleStyle = pollBubbleStyle,
        collaborativeBubbleStyle = collaborativeBubbleStyle,
        meetCallBubbleStyle = meetCallBubbleStyle,
        topStartCornerRadius = Dp.Unspecified,
        topEndCornerRadius = Dp.Unspecified,
        bottomStartCornerRadius = Dp.Unspecified,
        bottomEndCornerRadius = Dp.Unspecified
    )

    public companion object {
        /**
         * Creates a default message bubble style using CometChat theme tokens.
         *
         * Colors left at [Color.Unspecified] use the theme's default.
         *
         * @param backgroundColor The background color. [Color.Unspecified], the default, uses backgroundColor2; an
         *   incoming or outgoing style that leaves it unset is drawn on that side's default background
         * @param cornerRadius The corner radius, defaults to 12.dp
         * @param strokeWidth The border width, defaults to 0.dp (no border)
         * @param strokeColor The border color, defaults to transparent
         * @param padding The internal padding, defaults to 0.dp
         * @param senderNameTextColor The color of sender name text
         * @param senderNameTextStyle The text style for sender name
         * @param threadIndicatorTextColor The color of thread indicator text
         * @param threadIndicatorTextStyle The text style for thread indicator
         * @param threadIndicatorIconTint The tint color of thread indicator icon
         * @param timestampTextColor The color of timestamp text in status info view
         * @param timestampTextStyle The text style for timestamp
         * @param dateStyle Optional style for the date component
         * @param messageReceiptStyle Optional style for the receipt indicator
         * @param avatarStyle Optional style for the avatar component
         * @param reactionStyle Optional style for the reaction component
         * @param mentionStyle Optional style for mention text
         * @param moderationViewStyle Optional style for the moderation view
         * @param aiAssistantBubbleStyle Optional style for AI assistant bubble
         * @param messagePreviewStyle Optional style for the quoted message preview
         * @param textBubbleStyle Optional style for text bubble content
         * @param imageBubbleStyle Optional style for image bubble content
         * @param videoBubbleStyle Optional style for video bubble content
         * @param fileBubbleStyle Optional style for file bubble content
         * @param audioBubbleStyle Optional style for audio bubble content
         * @param deleteBubbleStyle Optional style for deleted message bubble content
         * @param stickerBubbleStyle Optional style for sticker bubble content
         * @param pollBubbleStyle Optional style for poll bubble content
         * @param collaborativeBubbleStyle Optional style for collaborative bubble content
         * @param meetCallBubbleStyle Optional style for meet/call bubble content
         * @param topStartCornerRadius Radius of the top-start corner, or [Dp.Unspecified] to use the bubble's
         *   resolved corner radius. In right-to-left layouts the start corner is on the right
         * @param topEndCornerRadius Radius of the top-end corner, or [Dp.Unspecified] to use the bubble's resolved
         *   corner radius. In right-to-left layouts the end corner is on the left
         * @param bottomStartCornerRadius Radius of the bottom-start corner, or [Dp.Unspecified] to use the bubble's
         *   resolved corner radius. In right-to-left layouts the start corner is on the right
         * @param bottomEndCornerRadius Radius of the bottom-end corner, or [Dp.Unspecified] to use the bubble's
         *   resolved corner radius. In right-to-left layouts the end corner is on the left
         * @return A new [CometChatMessageBubbleStyle] instance
         */
        @Composable
        public fun default(
            backgroundColor: Color = Color.Unspecified,
            cornerRadius: Dp = 12.dp,
            strokeWidth: Dp = 0.dp,
            strokeColor: Color = Color.Transparent,
            padding: PaddingValues = PaddingValues(0.dp),
            senderNameTextColor: Color = CometChatTheme.colorScheme.textColorHighlight,
            senderNameTextStyle: TextStyle = CometChatTheme.typography.caption1Medium,
            threadIndicatorTextColor: Color = CometChatTheme.colorScheme.textColorSecondary,
            threadIndicatorTextStyle: TextStyle = CometChatTheme.typography.caption1Regular,
            threadIndicatorIconTint: Color = CometChatTheme.colorScheme.iconTintSecondary,
            timestampTextColor: Color = Color.Unspecified,
            timestampTextStyle: TextStyle = CometChatTheme.typography.caption1Regular,
            dateStyle: DateStyle? = null,
            messageReceiptStyle: CometChatReceiptsStyle? = null,
            avatarStyle: CometChatAvatarStyle? = null,
            reactionStyle: CometChatReactionStyle? = null,
            mentionStyle: CometChatMentionStyle? = null,
            moderationViewStyle: CometChatModerationViewStyle? = null,
            aiAssistantBubbleStyle: CometChatAIAssistantBubbleStyle? = null,
            messagePreviewStyle: CometChatMessagePreviewStyle? = null,
            textBubbleStyle: CometChatTextBubbleStyle? = null,
            imageBubbleStyle: CometChatImageBubbleStyle? = null,
            videoBubbleStyle: CometChatVideoBubbleStyle? = null,
            fileBubbleStyle: CometChatFileBubbleStyle? = null,
            audioBubbleStyle: CometChatAudioBubbleStyle? = null,
            deleteBubbleStyle: CometChatDeleteBubbleStyle? = null,
            stickerBubbleStyle: CometChatStickerBubbleStyle? = null,
            pollBubbleStyle: CometChatPollBubbleStyle? = null,
            collaborativeBubbleStyle: CometChatCollaborativeBubbleStyle? = null,
            meetCallBubbleStyle: CometChatMeetCallBubbleStyle? = null,
            topStartCornerRadius: Dp = Dp.Unspecified,
            topEndCornerRadius: Dp = Dp.Unspecified,
            bottomStartCornerRadius: Dp = Dp.Unspecified,
            bottomEndCornerRadius: Dp = Dp.Unspecified
        ): CometChatMessageBubbleStyle = CometChatMessageBubbleStyle(
            backgroundColor = backgroundColor.takeOrElse { CometChatTheme.colorScheme.backgroundColor2 },
            cornerRadius = cornerRadius,
            strokeWidth = strokeWidth,
            strokeColor = strokeColor,
            padding = padding,
            senderNameTextColor = senderNameTextColor,
            senderNameTextStyle = senderNameTextStyle,
            threadIndicatorTextColor = threadIndicatorTextColor,
            threadIndicatorTextStyle = threadIndicatorTextStyle,
            threadIndicatorIconTint = threadIndicatorIconTint,
            timestampTextColor = timestampTextColor.takeOrElse { CometChatTheme.colorScheme.textColorSecondary },
            timestampTextStyle = timestampTextStyle,
            dateStyle = dateStyle,
            messageReceiptStyle = messageReceiptStyle,
            avatarStyle = avatarStyle,
            reactionStyle = reactionStyle,
            mentionStyle = mentionStyle,
            moderationViewStyle = moderationViewStyle,
            aiAssistantBubbleStyle = aiAssistantBubbleStyle,
            messagePreviewStyle = messagePreviewStyle,
            textBubbleStyle = textBubbleStyle,
            imageBubbleStyle = imageBubbleStyle,
            videoBubbleStyle = videoBubbleStyle,
            fileBubbleStyle = fileBubbleStyle,
            audioBubbleStyle = audioBubbleStyle,
            deleteBubbleStyle = deleteBubbleStyle,
            stickerBubbleStyle = stickerBubbleStyle,
            pollBubbleStyle = pollBubbleStyle,
            collaborativeBubbleStyle = collaborativeBubbleStyle,
            meetCallBubbleStyle = meetCallBubbleStyle,
            topStartCornerRadius = topStartCornerRadius,
            topEndCornerRadius = topEndCornerRadius,
            bottomStartCornerRadius = bottomStartCornerRadius,
            bottomEndCornerRadius = bottomEndCornerRadius
        ).also {
            it.hasDefaultBackground = backgroundColor == Color.Unspecified
            it.hasDefaultTimestampColor = timestampTextColor == Color.Unspecified
        }

        /** Overload without the per-corner radius parameters, which stay unset. Kept for binary compatibility. */
        @Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
        @Composable
        public fun default(
            backgroundColor: Color = Color.Unspecified,
            cornerRadius: Dp = 12.dp,
            strokeWidth: Dp = 0.dp,
            strokeColor: Color = Color.Transparent,
            padding: PaddingValues = PaddingValues(0.dp),
            senderNameTextColor: Color = CometChatTheme.colorScheme.textColorHighlight,
            senderNameTextStyle: TextStyle = CometChatTheme.typography.caption1Medium,
            threadIndicatorTextColor: Color = CometChatTheme.colorScheme.textColorSecondary,
            threadIndicatorTextStyle: TextStyle = CometChatTheme.typography.caption1Regular,
            threadIndicatorIconTint: Color = CometChatTheme.colorScheme.iconTintSecondary,
            timestampTextColor: Color = Color.Unspecified,
            timestampTextStyle: TextStyle = CometChatTheme.typography.caption1Regular,
            dateStyle: DateStyle? = null,
            messageReceiptStyle: CometChatReceiptsStyle? = null,
            avatarStyle: CometChatAvatarStyle? = null,
            reactionStyle: CometChatReactionStyle? = null,
            mentionStyle: CometChatMentionStyle? = null,
            moderationViewStyle: CometChatModerationViewStyle? = null,
            aiAssistantBubbleStyle: CometChatAIAssistantBubbleStyle? = null,
            messagePreviewStyle: CometChatMessagePreviewStyle? = null,
            textBubbleStyle: CometChatTextBubbleStyle? = null,
            imageBubbleStyle: CometChatImageBubbleStyle? = null,
            videoBubbleStyle: CometChatVideoBubbleStyle? = null,
            fileBubbleStyle: CometChatFileBubbleStyle? = null,
            audioBubbleStyle: CometChatAudioBubbleStyle? = null,
            deleteBubbleStyle: CometChatDeleteBubbleStyle? = null,
            stickerBubbleStyle: CometChatStickerBubbleStyle? = null,
            pollBubbleStyle: CometChatPollBubbleStyle? = null,
            collaborativeBubbleStyle: CometChatCollaborativeBubbleStyle? = null,
            meetCallBubbleStyle: CometChatMeetCallBubbleStyle? = null
        ): CometChatMessageBubbleStyle = default(
            backgroundColor = backgroundColor,
            cornerRadius = cornerRadius,
            strokeWidth = strokeWidth,
            strokeColor = strokeColor,
            padding = padding,
            senderNameTextColor = senderNameTextColor,
            senderNameTextStyle = senderNameTextStyle,
            threadIndicatorTextColor = threadIndicatorTextColor,
            threadIndicatorTextStyle = threadIndicatorTextStyle,
            threadIndicatorIconTint = threadIndicatorIconTint,
            timestampTextColor = timestampTextColor,
            timestampTextStyle = timestampTextStyle,
            dateStyle = dateStyle,
            messageReceiptStyle = messageReceiptStyle,
            avatarStyle = avatarStyle,
            reactionStyle = reactionStyle,
            mentionStyle = mentionStyle,
            moderationViewStyle = moderationViewStyle,
            aiAssistantBubbleStyle = aiAssistantBubbleStyle,
            messagePreviewStyle = messagePreviewStyle,
            textBubbleStyle = textBubbleStyle,
            imageBubbleStyle = imageBubbleStyle,
            videoBubbleStyle = videoBubbleStyle,
            fileBubbleStyle = fileBubbleStyle,
            audioBubbleStyle = audioBubbleStyle,
            deleteBubbleStyle = deleteBubbleStyle,
            stickerBubbleStyle = stickerBubbleStyle,
            pollBubbleStyle = pollBubbleStyle,
            collaborativeBubbleStyle = collaborativeBubbleStyle,
            meetCallBubbleStyle = meetCallBubbleStyle,
            topStartCornerRadius = Dp.Unspecified,
            topEndCornerRadius = Dp.Unspecified,
            bottomStartCornerRadius = Dp.Unspecified,
            bottomEndCornerRadius = Dp.Unspecified
        )

        /**
         * Creates a style for incoming (left-aligned) messages.
         *
         * Uses backgroundColor4 (neutralColor300) for visible contrast against the message list background (backgroundColor3).
         *
         * @param messagePreviewStyle Optional style for the quoted message preview
         * @param topStartCornerRadius Radius of the top-start corner, or [Dp.Unspecified] to use the bubble's
         *   resolved corner radius. In right-to-left layouts the start corner is on the right
         * @param topEndCornerRadius Radius of the top-end corner, or [Dp.Unspecified] to use the bubble's resolved
         *   corner radius. In right-to-left layouts the end corner is on the left
         * @param bottomStartCornerRadius Radius of the bottom-start corner, or [Dp.Unspecified] to use the bubble's
         *   resolved corner radius. In right-to-left layouts the start corner is on the right
         * @param bottomEndCornerRadius Radius of the bottom-end corner, or [Dp.Unspecified] to use the bubble's
         *   resolved corner radius. In right-to-left layouts the end corner is on the left
         * @return A new [CometChatMessageBubbleStyle] configured for incoming messages
         */
        @Composable
        public fun incoming(
            messagePreviewStyle: CometChatMessagePreviewStyle? = null,
            topStartCornerRadius: Dp = Dp.Unspecified,
            topEndCornerRadius: Dp = Dp.Unspecified,
            bottomStartCornerRadius: Dp = Dp.Unspecified,
            bottomEndCornerRadius: Dp = Dp.Unspecified
        ): CometChatMessageBubbleStyle = default(
            backgroundColor = CometChatTheme.colorScheme.backgroundColor4,
            messagePreviewStyle = messagePreviewStyle,
            topStartCornerRadius = topStartCornerRadius,
            topEndCornerRadius = topEndCornerRadius,
            bottomStartCornerRadius = bottomStartCornerRadius,
            bottomEndCornerRadius = bottomEndCornerRadius
        )

        /** `incoming` without the per-corner radius parameters. Kept for binary compatibility. */
        @Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
        @Composable
        public fun incoming(
            messagePreviewStyle: CometChatMessagePreviewStyle? = null
        ): CometChatMessageBubbleStyle = incoming(
            messagePreviewStyle = messagePreviewStyle,
            topStartCornerRadius = Dp.Unspecified,
            topEndCornerRadius = Dp.Unspecified,
            bottomStartCornerRadius = Dp.Unspecified,
            bottomEndCornerRadius = Dp.Unspecified
        )

        /**
         * Creates a style for outgoing (right-aligned) messages.
         *
         * Uses a tinted primary color for visual distinction with white timestamp
         * for proper contrast.
         *
         * @param messagePreviewStyle Optional style for the quoted message preview
         * @param topStartCornerRadius Radius of the top-start corner, or [Dp.Unspecified] to use the bubble's
         *   resolved corner radius. In right-to-left layouts the start corner is on the right
         * @param topEndCornerRadius Radius of the top-end corner, or [Dp.Unspecified] to use the bubble's resolved
         *   corner radius. In right-to-left layouts the end corner is on the left
         * @param bottomStartCornerRadius Radius of the bottom-start corner, or [Dp.Unspecified] to use the bubble's
         *   resolved corner radius. In right-to-left layouts the start corner is on the right
         * @param bottomEndCornerRadius Radius of the bottom-end corner, or [Dp.Unspecified] to use the bubble's
         *   resolved corner radius. In right-to-left layouts the end corner is on the left
         * @return A new [CometChatMessageBubbleStyle] configured for outgoing messages
         */
        @Composable
        public fun outgoing(
            messagePreviewStyle: CometChatMessagePreviewStyle? = null,
            topStartCornerRadius: Dp = Dp.Unspecified,
            topEndCornerRadius: Dp = Dp.Unspecified,
            bottomStartCornerRadius: Dp = Dp.Unspecified,
            bottomEndCornerRadius: Dp = Dp.Unspecified
        ): CometChatMessageBubbleStyle {
            val timestampColor = Color.White.copy(alpha = 0.8f)
            return default(
                backgroundColor = CometChatTheme.colorScheme.primary,
                timestampTextColor = timestampColor,
                // The neutral receipt ticks follow the timestamp so the footer reads as one unit;
                // left at the default they inherit the neutral icon tint and sit grey on the
                // primary-coloured bubble. Read/error keep their own colours, which carry meaning.
                messageReceiptStyle = CometChatReceiptsStyle.default(
                    waitIconTint = timestampColor,
                    sentIconTint = timestampColor,
                    deliveredIconTint = timestampColor
                ),
                messagePreviewStyle = messagePreviewStyle,
                topStartCornerRadius = topStartCornerRadius,
                topEndCornerRadius = topEndCornerRadius,
                bottomStartCornerRadius = bottomStartCornerRadius,
                bottomEndCornerRadius = bottomEndCornerRadius
            )
        }

        /** `outgoing` without the per-corner radius parameters. Kept for binary compatibility. */
        @Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
        @Composable
        public fun outgoing(
            messagePreviewStyle: CometChatMessagePreviewStyle? = null
        ): CometChatMessageBubbleStyle = outgoing(
            messagePreviewStyle = messagePreviewStyle,
            topStartCornerRadius = Dp.Unspecified,
            topEndCornerRadius = Dp.Unspecified,
            bottomStartCornerRadius = Dp.Unspecified,
            bottomEndCornerRadius = Dp.Unspecified
        )
    }
}
