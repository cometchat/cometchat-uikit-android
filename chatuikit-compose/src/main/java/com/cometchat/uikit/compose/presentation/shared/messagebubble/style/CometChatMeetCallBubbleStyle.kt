package com.cometchat.uikit.compose.presentation.shared.messagebubble.style

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cometchat.uikit.compose.theme.CometChatTheme

/**
 * Style configuration for [CometChatMeetCallBubble] composable.
 *
 * This immutable data class extends [CometChatMessageBubbleStyle] and defines the visual
 * appearance of meeting/call invitation message bubbles, which display video or voice call
 * meeting information with a "Join" button.
 *
 * Common wrapper properties (backgroundColor, cornerRadius, strokeWidth, strokeColor, padding,
 * senderName styling, threadIndicator styling) are inherited from the parent class.
 *
 * Use the companion object's factory functions to create instances:
 * - [default] for a neutral style
 * - [incoming] for incoming (left-aligned) messages
 * - [outgoing] for outgoing (right-aligned) messages
 *
 * Example usage:
 * ```kotlin
 * CometChatMeetCallBubble(
 *     message = customMessage,
 *     alignment = MessageBubbleAlignment.LEFT,
 *     style = CometChatMeetCallBubbleStyle.incoming()
 * )
 * ```
 *
 * @property callIconTint The tint color of the call type icon (voice/video)
 * @property iconBackgroundColor The background color of the call icon container
 * @property titleTextColor The color of the call title text
 * @property titleTextStyle The text style for the call title
 * @property subtitleTextColor The color of the call subtitle text
 * @property subtitleTextStyle The text style for the call subtitle
 * @property separatorColor The color of the separator line above the join button
 * @property joinButtonTextColor The color of the "Join" button text
 * @property joinButtonTextStyle The text style for the "Join" button
 * @property backgroundColor The background color of the bubble (inherited from parent)
 * @property cornerRadius The corner radius of the bubble (inherited from parent)
 * @property strokeWidth The stroke width of the bubble border (inherited from parent)
 * @property strokeColor The stroke color of the bubble border (inherited from parent)
 * @property padding The internal padding of the bubble content (inherited from parent)
 * @property senderNameTextColor The color of sender name text (inherited from parent)
 * @property senderNameTextStyle The text style for sender name (inherited from parent)
 * @property threadIndicatorTextColor The color of thread indicator text (inherited from parent)
 * @property threadIndicatorTextStyle The text style for thread indicator (inherited from parent)
 * @property threadIndicatorIconTint The tint color of thread indicator icon (inherited from parent)
 * @property topStartCornerRadius The radius of the top-start corner. Like the other three corners, it
 *   overrides the incoming/outgoing style's value for this message type, and falls back to it when left at
 *   the default [Dp.Unspecified]. Start and end swap sides in right-to-left layouts
 * @property topEndCornerRadius The radius of the top-end corner
 * @property bottomStartCornerRadius The radius of the bottom-start corner
 * @property bottomEndCornerRadius The radius of the bottom-end corner
 * @param defaultColors Recorded by the UI Kit. Leave it out
 */
@Immutable
public data class CometChatMeetCallBubbleStyle(
    // Content-specific properties ONLY
    val callIconTint: Color,
    val iconBackgroundColor: Color,
    val titleTextColor: Color,
    val titleTextStyle: TextStyle,
    val subtitleTextColor: Color,
    val subtitleTextStyle: TextStyle,
    val separatorColor: Color,
    val joinButtonTextColor: Color,
    val joinButtonTextStyle: TextStyle,
    // Common properties passed to parent via override
    override val backgroundColor: Color,
    override val cornerRadius: Dp,
    override val strokeWidth: Dp,
    override val strokeColor: Color,
    override val padding: PaddingValues,
    override val senderNameTextColor: Color,
    override val senderNameTextStyle: TextStyle,
    override val threadIndicatorTextColor: Color,
    override val threadIndicatorTextStyle: TextStyle,
    override val threadIndicatorIconTint: Color,
    override val timestampTextColor: Color,
    override val timestampTextStyle: TextStyle,
    // Corners set here win over the incoming/outgoing style's; unset ones fall back to it
    override val topStartCornerRadius: Dp = UNSET_DP,
    override val topEndCornerRadius: Dp = UNSET_DP,
    override val bottomStartCornerRadius: Dp = UNSET_DP,
    override val bottomEndCornerRadius: Dp = UNSET_DP,
    internal override val defaultColors: DefaultColors = DefaultColors.None
) : CometChatMessageBubbleStyle(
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
    topStartCornerRadius = topStartCornerRadius,
    topEndCornerRadius = topEndCornerRadius,
    bottomStartCornerRadius = bottomStartCornerRadius,
    bottomEndCornerRadius = bottomEndCornerRadius
) {
    /** Constructor without the per-corner radius parameters. Kept for binary compatibility. */
    @Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
    public constructor(
        callIconTint: Color,
        iconBackgroundColor: Color,
        titleTextColor: Color,
        titleTextStyle: TextStyle,
        subtitleTextColor: Color,
        subtitleTextStyle: TextStyle,
        separatorColor: Color,
        joinButtonTextColor: Color,
        joinButtonTextStyle: TextStyle,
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
        timestampTextStyle: TextStyle
    ) : this(
        callIconTint = callIconTint,
        iconBackgroundColor = iconBackgroundColor,
        titleTextColor = titleTextColor,
        titleTextStyle = titleTextStyle,
        subtitleTextColor = subtitleTextColor,
        subtitleTextStyle = subtitleTextStyle,
        separatorColor = separatorColor,
        joinButtonTextColor = joinButtonTextColor,
        joinButtonTextStyle = joinButtonTextStyle,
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
        topStartCornerRadius = UNSET_DP,
        topEndCornerRadius = UNSET_DP,
        bottomStartCornerRadius = UNSET_DP,
        bottomEndCornerRadius = UNSET_DP
    )

    /** `copy` without the per-corner radius parameters. Kept for binary compatibility. */
    @Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
    public fun copy(
        callIconTint: Color = this.callIconTint,
        iconBackgroundColor: Color = this.iconBackgroundColor,
        titleTextColor: Color = this.titleTextColor,
        titleTextStyle: TextStyle = this.titleTextStyle,
        subtitleTextColor: Color = this.subtitleTextColor,
        subtitleTextStyle: TextStyle = this.subtitleTextStyle,
        separatorColor: Color = this.separatorColor,
        joinButtonTextColor: Color = this.joinButtonTextColor,
        joinButtonTextStyle: TextStyle = this.joinButtonTextStyle,
        backgroundColor: Color = this.backgroundColor,
        cornerRadius: Dp = this.cornerRadius,
        strokeWidth: Dp = this.strokeWidth,
        strokeColor: Color = this.strokeColor,
        padding: PaddingValues = this.padding,
        senderNameTextColor: Color = this.senderNameTextColor,
        senderNameTextStyle: TextStyle = this.senderNameTextStyle,
        threadIndicatorTextColor: Color = this.threadIndicatorTextColor,
        threadIndicatorTextStyle: TextStyle = this.threadIndicatorTextStyle,
        threadIndicatorIconTint: Color = this.threadIndicatorIconTint,
        timestampTextColor: Color = this.timestampTextColor,
        timestampTextStyle: TextStyle = this.timestampTextStyle
    ): CometChatMeetCallBubbleStyle = CometChatMeetCallBubbleStyle(
        callIconTint = callIconTint,
        iconBackgroundColor = iconBackgroundColor,
        titleTextColor = titleTextColor,
        titleTextStyle = titleTextStyle,
        subtitleTextColor = subtitleTextColor,
        subtitleTextStyle = subtitleTextStyle,
        separatorColor = separatorColor,
        joinButtonTextColor = joinButtonTextColor,
        joinButtonTextStyle = joinButtonTextStyle,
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
        topStartCornerRadius = this.topStartCornerRadius,
        topEndCornerRadius = this.topEndCornerRadius,
        bottomStartCornerRadius = this.bottomStartCornerRadius,
        bottomEndCornerRadius = this.bottomEndCornerRadius,
        defaultColors = this.defaultColors
    )

    public companion object {
        /**
         * Creates a default meet call bubble style using CometChat theme tokens.
         *
         * Colors left at [Color.Unspecified] use the theme's default.
         *
         * @param callIconTint The tint color of the call type icon
         * @param iconBackgroundColor The background color of the call icon container
         * @param titleTextColor The color of the call title text
         * @param titleTextStyle The text style for the call title
         * @param subtitleTextColor The color of the call subtitle text
         * @param subtitleTextStyle The text style for the call subtitle
         * @param separatorColor The color of the separator line above the join button
         * @param joinButtonTextColor The color of the "Join" button text
         * @param joinButtonTextStyle The text style for the "Join" button
         * @param backgroundColor The background color of the bubble
         * @param cornerRadius The corner radius of the bubble
         * @param strokeWidth The stroke width of the bubble border
         * @param strokeColor The stroke color of the bubble border
         * @param padding The internal padding of the bubble content
         * @param senderNameTextColor The color of sender name text
         * @param senderNameTextStyle The text style for sender name
         * @param threadIndicatorTextColor The color of thread indicator text
         * @param threadIndicatorTextStyle The text style for thread indicator
         * @param threadIndicatorIconTint The tint color of thread indicator icon
         * @param topStartCornerRadius The radius of the top-start corner, or [Dp.Unspecified] to use the
         *   incoming/outgoing style's
         * @param topEndCornerRadius The radius of the top-end corner, or [Dp.Unspecified] likewise
         * @param bottomStartCornerRadius The radius of the bottom-start corner, or [Dp.Unspecified] likewise
         * @param bottomEndCornerRadius The radius of the bottom-end corner, or [Dp.Unspecified] likewise
         * @return A new [CometChatMeetCallBubbleStyle] instance with default values
         */
        @Composable
        public fun default(
            // Content-specific defaults (keep theme-based values)
            callIconTint: Color = CometChatTheme.colorScheme.primary,
            iconBackgroundColor: Color = CometChatTheme.colorScheme.colorWhite,
            titleTextColor: Color = Color.Unspecified,
            titleTextStyle: TextStyle = CometChatTheme.typography.bodyMedium,
            subtitleTextColor: Color = Color.Unspecified,
            subtitleTextStyle: TextStyle = CometChatTheme.typography.caption1Regular,
            separatorColor: Color = CometChatTheme.colorScheme.extendedPrimaryColor800,
            joinButtonTextColor: Color = Color.Unspecified,
            joinButtonTextStyle: TextStyle = CometChatTheme.typography.buttonMedium,
            // CommonProperties default to sentinels (filled from messageBubbleStyle during merge)
            backgroundColor: Color = UNSET_COLOR,
            cornerRadius: Dp = UNSET_DP,
            strokeWidth: Dp = UNSET_DP,
            strokeColor: Color = UNSET_COLOR,
            padding: PaddingValues = UNSET_PADDING,
            senderNameTextColor: Color = UNSET_COLOR,
            senderNameTextStyle: TextStyle = UNSET_TEXT_STYLE,
            threadIndicatorTextColor: Color = UNSET_COLOR,
            threadIndicatorTextStyle: TextStyle = UNSET_TEXT_STYLE,
            threadIndicatorIconTint: Color = UNSET_COLOR,
            timestampTextColor: Color = UNSET_COLOR,
            timestampTextStyle: TextStyle = UNSET_TEXT_STYLE,
            topStartCornerRadius: Dp = UNSET_DP,
            topEndCornerRadius: Dp = UNSET_DP,
            bottomStartCornerRadius: Dp = UNSET_DP,
            bottomEndCornerRadius: Dp = UNSET_DP
        ): CometChatMeetCallBubbleStyle = CometChatMeetCallBubbleStyle(
            callIconTint = callIconTint,
            iconBackgroundColor = iconBackgroundColor,
            titleTextColor = titleTextColor.takeOrElse { CometChatTheme.colorScheme.textColorPrimary },
            titleTextStyle = titleTextStyle,
            subtitleTextColor = subtitleTextColor.takeOrElse { CometChatTheme.colorScheme.textColorSecondary },
            subtitleTextStyle = subtitleTextStyle,
            separatorColor = separatorColor,
            joinButtonTextColor = joinButtonTextColor.takeOrElse { CometChatTheme.colorScheme.primary },
            joinButtonTextStyle = joinButtonTextStyle,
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
            topStartCornerRadius = topStartCornerRadius,
            topEndCornerRadius = topEndCornerRadius,
            bottomStartCornerRadius = bottomStartCornerRadius,
            bottomEndCornerRadius = bottomEndCornerRadius
        ).let { style ->
            style.copy(defaultColors = style.defaultsLeftBy(
                CometChatMeetCallBubbleStyle::titleTextColor to titleTextColor,
                CometChatMeetCallBubbleStyle::subtitleTextColor to subtitleTextColor,
                CometChatMeetCallBubbleStyle::joinButtonTextColor to joinButtonTextColor
            ))
        }

        /** `default` without the per-corner radius parameters. Kept for binary compatibility. */
        @Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
        @Composable
        public fun default(
            callIconTint: Color = CometChatTheme.colorScheme.primary,
            iconBackgroundColor: Color = CometChatTheme.colorScheme.colorWhite,
            titleTextColor: Color = Color.Unspecified,
            titleTextStyle: TextStyle = CometChatTheme.typography.bodyMedium,
            subtitleTextColor: Color = Color.Unspecified,
            subtitleTextStyle: TextStyle = CometChatTheme.typography.caption1Regular,
            separatorColor: Color = CometChatTheme.colorScheme.extendedPrimaryColor800,
            joinButtonTextColor: Color = Color.Unspecified,
            joinButtonTextStyle: TextStyle = CometChatTheme.typography.buttonMedium,
            backgroundColor: Color = UNSET_COLOR,
            cornerRadius: Dp = UNSET_DP,
            strokeWidth: Dp = UNSET_DP,
            strokeColor: Color = UNSET_COLOR,
            padding: PaddingValues = UNSET_PADDING,
            senderNameTextColor: Color = UNSET_COLOR,
            senderNameTextStyle: TextStyle = UNSET_TEXT_STYLE,
            threadIndicatorTextColor: Color = UNSET_COLOR,
            threadIndicatorTextStyle: TextStyle = UNSET_TEXT_STYLE,
            threadIndicatorIconTint: Color = UNSET_COLOR,
            timestampTextColor: Color = UNSET_COLOR,
            timestampTextStyle: TextStyle = UNSET_TEXT_STYLE
        ): CometChatMeetCallBubbleStyle = default(
            callIconTint = callIconTint,
            iconBackgroundColor = iconBackgroundColor,
            titleTextColor = titleTextColor,
            titleTextStyle = titleTextStyle,
            subtitleTextColor = subtitleTextColor,
            subtitleTextStyle = subtitleTextStyle,
            separatorColor = separatorColor,
            joinButtonTextColor = joinButtonTextColor,
            joinButtonTextStyle = joinButtonTextStyle,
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
            topStartCornerRadius = UNSET_DP,
            topEndCornerRadius = UNSET_DP,
            bottomStartCornerRadius = UNSET_DP,
            bottomEndCornerRadius = UNSET_DP
        )

        /**
         * Creates a style for incoming (left-aligned) meet call messages.
         *
         * CommonProperties use sentinel values (filled from messageBubbleStyle during merge).
         * Content-specific properties use theme defaults with strokeColorDark separator.
         *
         * @return A new [CometChatMeetCallBubbleStyle] configured for incoming messages
         */
        @Composable
        public fun incoming(): CometChatMeetCallBubbleStyle = default(
            separatorColor = CometChatTheme.colorScheme.strokeColorDark
        )

        /**
         * Creates a style for outgoing (right-aligned) meet call messages.
         *
         * CommonProperties use sentinel values (filled from messageBubbleStyle during merge).
         * Content-specific properties use white text for contrast.
         * Note: separatorColor uses default (extendedPrimaryColor800) as per Kotlin reference.
         *
         * @return A new [CometChatMeetCallBubbleStyle] configured for outgoing messages
         */
        @Composable
        public fun outgoing(): CometChatMeetCallBubbleStyle = default(
            titleTextColor = CometChatTheme.colorScheme.colorWhite,
            subtitleTextColor = CometChatTheme.colorScheme.colorWhite,
            joinButtonTextColor = CometChatTheme.colorScheme.colorWhite
        ).let { style ->
            style.copy(defaultColors = style.defaultsWith(
                CometChatMeetCallBubbleStyle::titleTextColor,
                CometChatMeetCallBubbleStyle::subtitleTextColor,
                CometChatMeetCallBubbleStyle::joinButtonTextColor
            ))
        }
    }
}
