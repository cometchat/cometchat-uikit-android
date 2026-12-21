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
 * Style configuration for [CometChatAudioBubble] composable.
 *
 * This immutable data class extends [CometChatMessageBubbleStyle] and defines the visual
 * appearance of audio message bubbles, including play/pause button styling, audio wave
 * animation styling, and subtitle styling.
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
 * CometChatAudioBubble(
 *     message = audioMessage,
 *     alignment = MessageBubbleAlignment.LEFT,
 *     style = CometChatAudioBubbleStyle.incoming()
 * )
 * ```
 *
 * @property playIconTint The tint color of the play icon
 * @property pauseIconTint The tint color of the pause icon
 * @property buttonBackgroundColor The background color of the play/pause button
 * @property audioWaveColor The color of the audio wave animation
 * @property subtitleTextColor The color of subtitle text (duration/file size)
 * @property subtitleTextStyle The text style for subtitle text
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
public data class CometChatAudioBubbleStyle(
    // Content-specific properties ONLY
    val playIconTint: Color,
    val pauseIconTint: Color,
    val buttonBackgroundColor: Color,
    val audioWaveColor: Color,
    val subtitleTextColor: Color,
    val subtitleTextStyle: TextStyle,
    // New waveform progress properties
    val playedBarColor: Color,
    val unplayedBarColor: Color,
    val durationTextColor: Color,
    val durationTextStyle: TextStyle,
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
        playIconTint: Color,
        pauseIconTint: Color,
        buttonBackgroundColor: Color,
        audioWaveColor: Color,
        subtitleTextColor: Color,
        subtitleTextStyle: TextStyle,
        playedBarColor: Color,
        unplayedBarColor: Color,
        durationTextColor: Color,
        durationTextStyle: TextStyle,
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
        playIconTint = playIconTint,
        pauseIconTint = pauseIconTint,
        buttonBackgroundColor = buttonBackgroundColor,
        audioWaveColor = audioWaveColor,
        subtitleTextColor = subtitleTextColor,
        subtitleTextStyle = subtitleTextStyle,
        playedBarColor = playedBarColor,
        unplayedBarColor = unplayedBarColor,
        durationTextColor = durationTextColor,
        durationTextStyle = durationTextStyle,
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
        playIconTint: Color = this.playIconTint,
        pauseIconTint: Color = this.pauseIconTint,
        buttonBackgroundColor: Color = this.buttonBackgroundColor,
        audioWaveColor: Color = this.audioWaveColor,
        subtitleTextColor: Color = this.subtitleTextColor,
        subtitleTextStyle: TextStyle = this.subtitleTextStyle,
        playedBarColor: Color = this.playedBarColor,
        unplayedBarColor: Color = this.unplayedBarColor,
        durationTextColor: Color = this.durationTextColor,
        durationTextStyle: TextStyle = this.durationTextStyle,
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
    ): CometChatAudioBubbleStyle = CometChatAudioBubbleStyle(
        playIconTint = playIconTint,
        pauseIconTint = pauseIconTint,
        buttonBackgroundColor = buttonBackgroundColor,
        audioWaveColor = audioWaveColor,
        subtitleTextColor = subtitleTextColor,
        subtitleTextStyle = subtitleTextStyle,
        playedBarColor = playedBarColor,
        unplayedBarColor = unplayedBarColor,
        durationTextColor = durationTextColor,
        durationTextStyle = durationTextStyle,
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
         * Creates a default audio bubble style using CometChat theme tokens.
         *
         * Colors left at [Color.Unspecified] use the theme's default.
         *
         * @param playIconTint The tint color of the play icon
         * @param pauseIconTint The tint color of the pause icon
         * @param buttonBackgroundColor The background color of the play/pause button
         * @param audioWaveColor The color of the audio wave animation
         * @param subtitleTextColor The color of subtitle text (duration/file size)
         * @param subtitleTextStyle The text style for subtitle text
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
         * @return A new [CometChatAudioBubbleStyle] instance with default values
         */
        @Composable
        public fun default(
            playIconTint: Color = CometChatTheme.colorScheme.primary,
            pauseIconTint: Color = CometChatTheme.colorScheme.primary,
            buttonBackgroundColor: Color = Color.White,
            audioWaveColor: Color = Color.Unspecified,
            subtitleTextColor: Color = Color.Unspecified,
            subtitleTextStyle: TextStyle = CometChatTheme.typography.caption1Regular,
            playedBarColor: Color = Color.Unspecified,
            unplayedBarColor: Color = Color.Unspecified,
            durationTextColor: Color = Color.Unspecified,
            durationTextStyle: TextStyle = CometChatTheme.typography.caption1Regular,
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
        ): CometChatAudioBubbleStyle = CometChatAudioBubbleStyle(
            playIconTint = playIconTint,
            pauseIconTint = pauseIconTint,
            buttonBackgroundColor = buttonBackgroundColor,
            audioWaveColor = audioWaveColor.takeOrElse { CometChatTheme.colorScheme.iconTintSecondary },
            subtitleTextColor = subtitleTextColor.takeOrElse { CometChatTheme.colorScheme.textColorSecondary },
            subtitleTextStyle = subtitleTextStyle,
            playedBarColor = playedBarColor.takeOrElse { CometChatTheme.colorScheme.primary },
            unplayedBarColor = unplayedBarColor.takeOrElse { CometChatTheme.colorScheme.primary.copy(alpha = 0.5f) },
            durationTextColor = durationTextColor.takeOrElse { CometChatTheme.colorScheme.textColorSecondary },
            durationTextStyle = durationTextStyle,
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
                CometChatAudioBubbleStyle::audioWaveColor to audioWaveColor,
                CometChatAudioBubbleStyle::subtitleTextColor to subtitleTextColor,
                CometChatAudioBubbleStyle::playedBarColor to playedBarColor,
                CometChatAudioBubbleStyle::unplayedBarColor to unplayedBarColor,
                CometChatAudioBubbleStyle::durationTextColor to durationTextColor
            ))
        }

        /** `default` without the per-corner radius parameters. Kept for binary compatibility. */
        @Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
        @Composable
        public fun default(
            playIconTint: Color = CometChatTheme.colorScheme.primary,
            pauseIconTint: Color = CometChatTheme.colorScheme.primary,
            buttonBackgroundColor: Color = Color.White,
            audioWaveColor: Color = Color.Unspecified,
            subtitleTextColor: Color = Color.Unspecified,
            subtitleTextStyle: TextStyle = CometChatTheme.typography.caption1Regular,
            playedBarColor: Color = Color.Unspecified,
            unplayedBarColor: Color = Color.Unspecified,
            durationTextColor: Color = Color.Unspecified,
            durationTextStyle: TextStyle = CometChatTheme.typography.caption1Regular,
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
        ): CometChatAudioBubbleStyle = default(
            playIconTint = playIconTint,
            pauseIconTint = pauseIconTint,
            buttonBackgroundColor = buttonBackgroundColor,
            audioWaveColor = audioWaveColor,
            subtitleTextColor = subtitleTextColor,
            subtitleTextStyle = subtitleTextStyle,
            playedBarColor = playedBarColor,
            unplayedBarColor = unplayedBarColor,
            durationTextColor = durationTextColor,
            durationTextStyle = durationTextStyle,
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
         * Creates a style for incoming (left-aligned) audio messages.
         *
         * CommonProperties use sentinel values (filled from messageBubbleStyle during merge).
         * Content-specific properties use theme defaults for incoming messages.
         *
         * @return A new [CometChatAudioBubbleStyle] configured for incoming messages
         */
        @Composable
        public fun incoming(): CometChatAudioBubbleStyle = default()

        /**
         * Creates a style for outgoing (right-aligned) audio messages.
         *
         * CommonProperties use sentinel values (filled from messageBubbleStyle during merge).
         * Content-specific properties use white colors for audio wave and subtitle
         * text to contrast with the typically darker outgoing message bubble background.
         *
         * @return A new [CometChatAudioBubbleStyle] configured for outgoing messages
         */
        @Composable
        public fun outgoing(): CometChatAudioBubbleStyle = default(
            playedBarColor = Color.White,
            unplayedBarColor = Color.White.copy(alpha = 0.5f),
            durationTextColor = Color.White,
            audioWaveColor = Color.White,
            subtitleTextColor = Color.White
        ).let { style ->
            style.copy(defaultColors = style.defaultsWith(
                CometChatAudioBubbleStyle::audioWaveColor,
                CometChatAudioBubbleStyle::subtitleTextColor,
                CometChatAudioBubbleStyle::playedBarColor,
                CometChatAudioBubbleStyle::unplayedBarColor,
                CometChatAudioBubbleStyle::durationTextColor
            ))
        }
    }
}
