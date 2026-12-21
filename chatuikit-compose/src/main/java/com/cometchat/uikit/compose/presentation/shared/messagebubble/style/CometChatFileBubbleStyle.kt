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
 * Style configuration for [CometChatFileBubble] composable.
 *
 * This immutable data class extends [CometChatMessageBubbleStyle] and defines the visual
 * appearance of file message bubbles, including file icon styling, text styling,
 * download button styling, and multi-file layout styling.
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
 * CometChatFileBubble(
 *     message = mediaMessage,
 *     alignment = MessageBubbleAlignment.LEFT,
 *     style = CometChatFileBubbleStyle.incoming()
 * )
 * ```
 *
 * @property innerCornerRadius The corner radius for inner items in multi-file layout
 * @property itemSpacing The spacing between file items in multi-file layout
 * @property titleTextColor The color of the file name text
 * @property titleTextStyle The text style for the file name
 * @property subtitleTextColor The color of the file size/extension text
 * @property subtitleTextStyle The text style for the file size/extension
 * @property fileIconBackgroundColor The background color of the file type icon
 * @property fileIconCornerRadius The corner radius of the file type icon background
 * @property fileIconSize The size of the file type icon
 * @property downloadIconTint The tint color of the download icon
 * @property downloadAllButtonBackgroundColor The background color of the "Download All" button
 * @property downloadAllButtonTextColor The text color of the "Download All" button
 * @property downloadAllButtonTextStyle The text style for the "Download All" button
 * @property downloadAllButtonCornerRadius The corner radius of the "Download All" button
 * @property downloadAllButtonHeight The height of the "Download All" button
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
public data class CometChatFileBubbleStyle(
    // Content-specific properties ONLY
    val innerCornerRadius: Dp,
    val itemSpacing: Dp,
    val titleTextColor: Color,
    val titleTextStyle: TextStyle,
    val subtitleTextColor: Color,
    val subtitleTextStyle: TextStyle,
    val fileIconBackgroundColor: Color,
    val fileIconCornerRadius: Dp,
    val fileIconSize: Dp,
    val downloadIconTint: Color,
    val downloadAllButtonBackgroundColor: Color,
    val downloadAllButtonTextColor: Color,
    val downloadAllButtonTextStyle: TextStyle,
    val downloadAllButtonCornerRadius: Dp,
    val downloadAllButtonHeight: Dp,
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
        innerCornerRadius: Dp,
        itemSpacing: Dp,
        titleTextColor: Color,
        titleTextStyle: TextStyle,
        subtitleTextColor: Color,
        subtitleTextStyle: TextStyle,
        fileIconBackgroundColor: Color,
        fileIconCornerRadius: Dp,
        fileIconSize: Dp,
        downloadIconTint: Color,
        downloadAllButtonBackgroundColor: Color,
        downloadAllButtonTextColor: Color,
        downloadAllButtonTextStyle: TextStyle,
        downloadAllButtonCornerRadius: Dp,
        downloadAllButtonHeight: Dp,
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
        innerCornerRadius = innerCornerRadius,
        itemSpacing = itemSpacing,
        titleTextColor = titleTextColor,
        titleTextStyle = titleTextStyle,
        subtitleTextColor = subtitleTextColor,
        subtitleTextStyle = subtitleTextStyle,
        fileIconBackgroundColor = fileIconBackgroundColor,
        fileIconCornerRadius = fileIconCornerRadius,
        fileIconSize = fileIconSize,
        downloadIconTint = downloadIconTint,
        downloadAllButtonBackgroundColor = downloadAllButtonBackgroundColor,
        downloadAllButtonTextColor = downloadAllButtonTextColor,
        downloadAllButtonTextStyle = downloadAllButtonTextStyle,
        downloadAllButtonCornerRadius = downloadAllButtonCornerRadius,
        downloadAllButtonHeight = downloadAllButtonHeight,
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
        innerCornerRadius: Dp = this.innerCornerRadius,
        itemSpacing: Dp = this.itemSpacing,
        titleTextColor: Color = this.titleTextColor,
        titleTextStyle: TextStyle = this.titleTextStyle,
        subtitleTextColor: Color = this.subtitleTextColor,
        subtitleTextStyle: TextStyle = this.subtitleTextStyle,
        fileIconBackgroundColor: Color = this.fileIconBackgroundColor,
        fileIconCornerRadius: Dp = this.fileIconCornerRadius,
        fileIconSize: Dp = this.fileIconSize,
        downloadIconTint: Color = this.downloadIconTint,
        downloadAllButtonBackgroundColor: Color = this.downloadAllButtonBackgroundColor,
        downloadAllButtonTextColor: Color = this.downloadAllButtonTextColor,
        downloadAllButtonTextStyle: TextStyle = this.downloadAllButtonTextStyle,
        downloadAllButtonCornerRadius: Dp = this.downloadAllButtonCornerRadius,
        downloadAllButtonHeight: Dp = this.downloadAllButtonHeight,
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
    ): CometChatFileBubbleStyle = CometChatFileBubbleStyle(
        innerCornerRadius = innerCornerRadius,
        itemSpacing = itemSpacing,
        titleTextColor = titleTextColor,
        titleTextStyle = titleTextStyle,
        subtitleTextColor = subtitleTextColor,
        subtitleTextStyle = subtitleTextStyle,
        fileIconBackgroundColor = fileIconBackgroundColor,
        fileIconCornerRadius = fileIconCornerRadius,
        fileIconSize = fileIconSize,
        downloadIconTint = downloadIconTint,
        downloadAllButtonBackgroundColor = downloadAllButtonBackgroundColor,
        downloadAllButtonTextColor = downloadAllButtonTextColor,
        downloadAllButtonTextStyle = downloadAllButtonTextStyle,
        downloadAllButtonCornerRadius = downloadAllButtonCornerRadius,
        downloadAllButtonHeight = downloadAllButtonHeight,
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
         * Creates a default file bubble style using CometChat theme tokens.
         *
         * Colors left at [Color.Unspecified] use the theme's default.
         *
         * @param innerCornerRadius The corner radius for inner items in multi-file layout
         * @param itemSpacing The spacing between file items in multi-file layout
         * @param titleTextColor The color of the file name text
         * @param titleTextStyle The text style for the file name
         * @param subtitleTextColor The color of the file size/extension text
         * @param subtitleTextStyle The text style for the file size/extension
         * @param fileIconBackgroundColor The background color of the file type icon
         * @param fileIconCornerRadius The corner radius of the file type icon background
         * @param fileIconSize The size of the file type icon
         * @param downloadIconTint The tint color of the download icon
         * @param downloadAllButtonBackgroundColor The background color of the "Download All" button
         * @param downloadAllButtonTextColor The text color of the "Download All" button
         * @param downloadAllButtonTextStyle The text style for the "Download All" button
         * @param downloadAllButtonCornerRadius The corner radius of the "Download All" button
         * @param downloadAllButtonHeight The height of the "Download All" button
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
         * @return A new [CometChatFileBubbleStyle] instance with default values
         */
        @Composable
        public fun default(
            // Content-specific defaults (keep theme-based values)
            innerCornerRadius: Dp = 2.dp,
            itemSpacing: Dp = 1.dp,
            titleTextColor: Color = Color.Unspecified,
            titleTextStyle: TextStyle = CometChatTheme.typography.bodyMedium,
            subtitleTextColor: Color = Color.Unspecified,
            subtitleTextStyle: TextStyle = CometChatTheme.typography.caption2Regular,
            fileIconBackgroundColor: Color = Color.White,
            // DS spec: 40dp white rounded (r12) plate with a ~26dp file-type glyph.
            fileIconCornerRadius: Dp = 12.dp,
            fileIconSize: Dp = 40.dp,
            downloadIconTint: Color = Color.Unspecified,
            downloadAllButtonBackgroundColor: Color = CometChatTheme.colorScheme.primary,
            downloadAllButtonTextColor: Color = CometChatTheme.colorScheme.textColorPrimary,
            downloadAllButtonTextStyle: TextStyle = CometChatTheme.typography.bodyMedium,
            downloadAllButtonCornerRadius: Dp = 8.dp,
            downloadAllButtonHeight: Dp = 40.dp,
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
        ): CometChatFileBubbleStyle = CometChatFileBubbleStyle(
            innerCornerRadius = innerCornerRadius,
            itemSpacing = itemSpacing,
            titleTextColor = titleTextColor.takeOrElse { CometChatTheme.colorScheme.textColorPrimary },
            titleTextStyle = titleTextStyle,
            subtitleTextColor = subtitleTextColor.takeOrElse { CometChatTheme.colorScheme.textColorSecondary },
            subtitleTextStyle = subtitleTextStyle,
            fileIconBackgroundColor = fileIconBackgroundColor,
            fileIconCornerRadius = fileIconCornerRadius,
            fileIconSize = fileIconSize,
            downloadIconTint = downloadIconTint.takeOrElse { CometChatTheme.colorScheme.iconTintSecondary },
            downloadAllButtonBackgroundColor = downloadAllButtonBackgroundColor,
            downloadAllButtonTextColor = downloadAllButtonTextColor,
            downloadAllButtonTextStyle = downloadAllButtonTextStyle,
            downloadAllButtonCornerRadius = downloadAllButtonCornerRadius,
            downloadAllButtonHeight = downloadAllButtonHeight,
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
                CometChatFileBubbleStyle::titleTextColor to titleTextColor,
                CometChatFileBubbleStyle::subtitleTextColor to subtitleTextColor,
                CometChatFileBubbleStyle::downloadIconTint to downloadIconTint
            ))
        }

        /** `default` without the per-corner radius parameters. Kept for binary compatibility. */
        @Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
        @Composable
        public fun default(
            innerCornerRadius: Dp = 2.dp,
            itemSpacing: Dp = 1.dp,
            titleTextColor: Color = Color.Unspecified,
            titleTextStyle: TextStyle = CometChatTheme.typography.bodyMedium,
            subtitleTextColor: Color = Color.Unspecified,
            subtitleTextStyle: TextStyle = CometChatTheme.typography.caption2Regular,
            fileIconBackgroundColor: Color = Color.White,
            fileIconCornerRadius: Dp = 12.dp,
            fileIconSize: Dp = 40.dp,
            downloadIconTint: Color = Color.Unspecified,
            downloadAllButtonBackgroundColor: Color = CometChatTheme.colorScheme.primary,
            downloadAllButtonTextColor: Color = CometChatTheme.colorScheme.textColorPrimary,
            downloadAllButtonTextStyle: TextStyle = CometChatTheme.typography.bodyMedium,
            downloadAllButtonCornerRadius: Dp = 8.dp,
            downloadAllButtonHeight: Dp = 40.dp,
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
        ): CometChatFileBubbleStyle = default(
            innerCornerRadius = innerCornerRadius,
            itemSpacing = itemSpacing,
            titleTextColor = titleTextColor,
            titleTextStyle = titleTextStyle,
            subtitleTextColor = subtitleTextColor,
            subtitleTextStyle = subtitleTextStyle,
            fileIconBackgroundColor = fileIconBackgroundColor,
            fileIconCornerRadius = fileIconCornerRadius,
            fileIconSize = fileIconSize,
            downloadIconTint = downloadIconTint,
            downloadAllButtonBackgroundColor = downloadAllButtonBackgroundColor,
            downloadAllButtonTextColor = downloadAllButtonTextColor,
            downloadAllButtonTextStyle = downloadAllButtonTextStyle,
            downloadAllButtonCornerRadius = downloadAllButtonCornerRadius,
            downloadAllButtonHeight = downloadAllButtonHeight,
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
         * Creates a style for incoming (left-aligned) file messages.
         *
         * CommonProperties use sentinel values (filled from messageBubbleStyle during merge).
         * Content-specific properties use theme defaults for incoming messages.
         *
         * @return A new [CometChatFileBubbleStyle] configured for incoming messages
         */
        @Composable
        public fun incoming(): CometChatFileBubbleStyle = default()

        /**
         * Creates a style for outgoing (right-aligned) file messages.
         *
         * CommonProperties use sentinel values (filled from messageBubbleStyle during merge).
         * Content-specific properties use white colors for text and icons
         * to contrast with the typically darker outgoing message bubble background.
         *
         * @return A new [CometChatFileBubbleStyle] configured for outgoing messages
         */
        @Composable
        public fun outgoing(): CometChatFileBubbleStyle = default(
            titleTextColor = Color.White,
            subtitleTextColor = Color.White.copy(alpha = 0.8f),
            downloadIconTint = Color.White
        ).let { style ->
            style.copy(defaultColors = style.defaultsWith(
                CometChatFileBubbleStyle::titleTextColor,
                CometChatFileBubbleStyle::subtitleTextColor,
                CometChatFileBubbleStyle::downloadIconTint
            ))
        }
    }
}
