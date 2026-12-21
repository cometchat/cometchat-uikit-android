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
 * Style configuration for [CometChatImageBubble] composable.
 *
 * This immutable data class extends [CometChatMessageBubbleStyle] and defines the visual
 * appearance of image message bubbles, including image styling, caption styling, grid layout
 * styling, and overlay styling.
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
 * CometChatImageBubble(
 *     message = imageMessage,
 *     alignment = MessageBubbleAlignment.LEFT,
 *     style = CometChatImageBubbleStyle.incoming()
 * )
 * ```
 *
 * @property imageCornerRadius The corner radius of images
 * @property imageStrokeWidth The stroke width of image borders
 * @property imageStrokeColor The stroke color of image borders
 * @property captionTextColor The color of caption text
 * @property captionTextStyle The text style for captions
 * @property progressIndicatorColor The color of the loading progress indicator
 * @property gridSpacing The spacing between grid items
 * @property maxGridWidth The maximum width of the grid layout
 * @property moreOverlayBackgroundColor The background color of the "+N" overlay
 * @property moreOverlayTextColor The text color of the "+N" overlay
 * @property moreOverlayTextStyle The text style for the "+N" overlay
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
public data class CometChatImageBubbleStyle(
    // Content-specific properties ONLY
    val imageCornerRadius: Dp,
    val imageStrokeWidth: Dp,
    val imageStrokeColor: Color,
    val captionTextColor: Color,
    val captionTextStyle: TextStyle,
    val progressIndicatorColor: Color,
    val gridSpacing: Dp,
    val maxGridWidth: Dp,
    val moreOverlayBackgroundColor: Color,
    val moreOverlayTextColor: Color,
    val moreOverlayTextStyle: TextStyle,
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
        imageCornerRadius: Dp,
        imageStrokeWidth: Dp,
        imageStrokeColor: Color,
        captionTextColor: Color,
        captionTextStyle: TextStyle,
        progressIndicatorColor: Color,
        gridSpacing: Dp,
        maxGridWidth: Dp,
        moreOverlayBackgroundColor: Color,
        moreOverlayTextColor: Color,
        moreOverlayTextStyle: TextStyle,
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
        imageCornerRadius = imageCornerRadius,
        imageStrokeWidth = imageStrokeWidth,
        imageStrokeColor = imageStrokeColor,
        captionTextColor = captionTextColor,
        captionTextStyle = captionTextStyle,
        progressIndicatorColor = progressIndicatorColor,
        gridSpacing = gridSpacing,
        maxGridWidth = maxGridWidth,
        moreOverlayBackgroundColor = moreOverlayBackgroundColor,
        moreOverlayTextColor = moreOverlayTextColor,
        moreOverlayTextStyle = moreOverlayTextStyle,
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
        imageCornerRadius: Dp = this.imageCornerRadius,
        imageStrokeWidth: Dp = this.imageStrokeWidth,
        imageStrokeColor: Color = this.imageStrokeColor,
        captionTextColor: Color = this.captionTextColor,
        captionTextStyle: TextStyle = this.captionTextStyle,
        progressIndicatorColor: Color = this.progressIndicatorColor,
        gridSpacing: Dp = this.gridSpacing,
        maxGridWidth: Dp = this.maxGridWidth,
        moreOverlayBackgroundColor: Color = this.moreOverlayBackgroundColor,
        moreOverlayTextColor: Color = this.moreOverlayTextColor,
        moreOverlayTextStyle: TextStyle = this.moreOverlayTextStyle,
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
    ): CometChatImageBubbleStyle = CometChatImageBubbleStyle(
        imageCornerRadius = imageCornerRadius,
        imageStrokeWidth = imageStrokeWidth,
        imageStrokeColor = imageStrokeColor,
        captionTextColor = captionTextColor,
        captionTextStyle = captionTextStyle,
        progressIndicatorColor = progressIndicatorColor,
        gridSpacing = gridSpacing,
        maxGridWidth = maxGridWidth,
        moreOverlayBackgroundColor = moreOverlayBackgroundColor,
        moreOverlayTextColor = moreOverlayTextColor,
        moreOverlayTextStyle = moreOverlayTextStyle,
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
         * Creates a default image bubble style using CometChat theme tokens.
         *
         * Colors left at [Color.Unspecified] use the theme's default.
         *
         * @param imageCornerRadius The corner radius of images
         * @param imageStrokeWidth The stroke width of image borders
         * @param imageStrokeColor The stroke color of image borders
         * @param captionTextColor The color of caption text
         * @param captionTextStyle The text style for captions
         * @param progressIndicatorColor The color of the loading progress indicator
         * @param gridSpacing The spacing between grid items
         * @param maxGridWidth The maximum width of the grid layout
         * @param moreOverlayBackgroundColor The background color of the "+N" overlay
         * @param moreOverlayTextColor The text color of the "+N" overlay
         * @param moreOverlayTextStyle The text style for the "+N" overlay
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
         * @return A new [CometChatImageBubbleStyle] instance with default values
         */
        @Composable
        public fun default(
            // Content-specific defaults (keep theme-based values)
            imageCornerRadius: Dp = 8.dp,
            imageStrokeWidth: Dp = 0.dp,
            imageStrokeColor: Color = Color.Transparent,
            captionTextColor: Color = Color.Unspecified,
            captionTextStyle: TextStyle = CometChatTheme.typography.bodyRegular,
            progressIndicatorColor: Color = CometChatTheme.colorScheme.iconTintSecondary,
            gridSpacing: Dp = 2.dp,
            maxGridWidth: Dp = 240.dp,
            moreOverlayBackgroundColor: Color = Color.Black.copy(alpha = 0.6f),
            moreOverlayTextColor: Color = Color.White,
            moreOverlayTextStyle: TextStyle = CometChatTheme.typography.heading3Bold,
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
        ): CometChatImageBubbleStyle = CometChatImageBubbleStyle(
            imageCornerRadius = imageCornerRadius,
            imageStrokeWidth = imageStrokeWidth,
            imageStrokeColor = imageStrokeColor,
            captionTextColor = captionTextColor.takeOrElse { CometChatTheme.colorScheme.textColorPrimary },
            captionTextStyle = captionTextStyle,
            progressIndicatorColor = progressIndicatorColor,
            gridSpacing = gridSpacing,
            maxGridWidth = maxGridWidth,
            moreOverlayBackgroundColor = moreOverlayBackgroundColor,
            moreOverlayTextColor = moreOverlayTextColor,
            moreOverlayTextStyle = moreOverlayTextStyle,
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
            style.copy(defaultColors = style.defaultsLeftBy(CometChatImageBubbleStyle::captionTextColor to captionTextColor))
        }

        /** `default` without the per-corner radius parameters. Kept for binary compatibility. */
        @Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
        @Composable
        public fun default(
            imageCornerRadius: Dp = 8.dp,
            imageStrokeWidth: Dp = 0.dp,
            imageStrokeColor: Color = Color.Transparent,
            captionTextColor: Color = Color.Unspecified,
            captionTextStyle: TextStyle = CometChatTheme.typography.bodyRegular,
            progressIndicatorColor: Color = CometChatTheme.colorScheme.iconTintSecondary,
            gridSpacing: Dp = 2.dp,
            maxGridWidth: Dp = 240.dp,
            moreOverlayBackgroundColor: Color = Color.Black.copy(alpha = 0.6f),
            moreOverlayTextColor: Color = Color.White,
            moreOverlayTextStyle: TextStyle = CometChatTheme.typography.heading3Bold,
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
        ): CometChatImageBubbleStyle = default(
            imageCornerRadius = imageCornerRadius,
            imageStrokeWidth = imageStrokeWidth,
            imageStrokeColor = imageStrokeColor,
            captionTextColor = captionTextColor,
            captionTextStyle = captionTextStyle,
            progressIndicatorColor = progressIndicatorColor,
            gridSpacing = gridSpacing,
            maxGridWidth = maxGridWidth,
            moreOverlayBackgroundColor = moreOverlayBackgroundColor,
            moreOverlayTextColor = moreOverlayTextColor,
            moreOverlayTextStyle = moreOverlayTextStyle,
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
         * Creates a style for incoming (left-aligned) image messages.
         *
         * CommonProperties use sentinel values (filled from messageBubbleStyle during merge).
         * Content-specific properties use theme defaults for incoming messages.
         *
         * @return A new [CometChatImageBubbleStyle] configured for incoming messages
         */
        @Composable
        public fun incoming(): CometChatImageBubbleStyle = default()

        /**
         * Creates a style for outgoing (right-aligned) image messages.
         *
         * CommonProperties use sentinel values (filled from messageBubbleStyle during merge).
         * Content-specific properties use white caption text for contrast on
         * primary-colored backgrounds.
         *
         * @return A new [CometChatImageBubbleStyle] configured for outgoing messages
         */
        @Composable
        public fun outgoing(): CometChatImageBubbleStyle = default(
            captionTextColor = Color.White
        ).let { style ->
            style.copy(defaultColors = style.defaultsWith(CometChatImageBubbleStyle::captionTextColor))
        }
    }
}
