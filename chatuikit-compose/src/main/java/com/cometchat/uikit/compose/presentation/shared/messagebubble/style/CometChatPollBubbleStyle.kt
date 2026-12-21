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
import com.cometchat.uikit.compose.theme.CometChatTheme

/**
 * Style configuration for [CometChatPollBubble] composable.
 *
 * This immutable data class extends [CometChatMessageBubbleStyle] and defines the visual
 * appearance of poll message bubbles, which display interactive polls with voting options
 * and results.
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
 * CometChatPollBubble(
 *     message = customMessage,
 *     alignment = MessageBubbleAlignment.LEFT,
 *     style = CometChatPollBubbleStyle.incoming()
 * )
 * ```
 *
 * @property titleTextColor The color of the poll question text
 * @property titleTextStyle The text style for the poll question
 * @property optionTextColor The color of the poll option text
 * @property optionTextStyle The text style for the poll options
 * @property selectedRadioButtonStrokeColor The stroke color of selected radio button
 * @property selectedRadioButtonStrokeWidth The stroke width of selected radio button
 * @property selectedRadioButtonCornerRadius The corner radius of selected radio button
 * @property selectedIconTint The tint color of selected option icon
 * @property unselectedRadioButtonStrokeColor The stroke color of unselected radio button
 * @property unselectedRadioButtonStrokeWidth The stroke width of unselected radio button
 * @property unselectedRadioButtonCornerRadius The corner radius of unselected radio button
 * @property unselectedIconTint The tint color of unselected option icon
 * @property progressColor The color of the vote progress bar
 * @property progressBackgroundColor The background color of the vote progress bar
 * @property progressIndeterminateTint The tint color for indeterminate progress indicator
 * @property voteCountTextColor The color of vote count text
 * @property voteCountTextStyle The text style for vote count
 * @property optionAvatarStyle The style for voter avatars displayed next to poll options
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
public data class CometChatPollBubbleStyle(
    // Content-specific properties ONLY
    val titleTextColor: Color,
    val titleTextStyle: TextStyle,
    val optionTextColor: Color,
    val optionTextStyle: TextStyle,
    val selectedRadioButtonStrokeColor: Color,
    val selectedRadioButtonStrokeWidth: Dp,
    val selectedRadioButtonCornerRadius: Dp,
    val selectedIconTint: Color,
    val unselectedRadioButtonStrokeColor: Color,
    val unselectedRadioButtonStrokeWidth: Dp,
    val unselectedRadioButtonCornerRadius: Dp,
    val unselectedIconTint: Color,
    val progressColor: Color,
    val progressBackgroundColor: Color,
    val progressIndeterminateTint: Color,
    val voteCountTextColor: Color,
    val voteCountTextStyle: TextStyle,
    val optionAvatarStyle: CometChatAvatarStyle,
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
        titleTextColor: Color,
        titleTextStyle: TextStyle,
        optionTextColor: Color,
        optionTextStyle: TextStyle,
        selectedRadioButtonStrokeColor: Color,
        selectedRadioButtonStrokeWidth: Dp,
        selectedRadioButtonCornerRadius: Dp,
        selectedIconTint: Color,
        unselectedRadioButtonStrokeColor: Color,
        unselectedRadioButtonStrokeWidth: Dp,
        unselectedRadioButtonCornerRadius: Dp,
        unselectedIconTint: Color,
        progressColor: Color,
        progressBackgroundColor: Color,
        progressIndeterminateTint: Color,
        voteCountTextColor: Color,
        voteCountTextStyle: TextStyle,
        optionAvatarStyle: CometChatAvatarStyle,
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
        titleTextColor = titleTextColor,
        titleTextStyle = titleTextStyle,
        optionTextColor = optionTextColor,
        optionTextStyle = optionTextStyle,
        selectedRadioButtonStrokeColor = selectedRadioButtonStrokeColor,
        selectedRadioButtonStrokeWidth = selectedRadioButtonStrokeWidth,
        selectedRadioButtonCornerRadius = selectedRadioButtonCornerRadius,
        selectedIconTint = selectedIconTint,
        unselectedRadioButtonStrokeColor = unselectedRadioButtonStrokeColor,
        unselectedRadioButtonStrokeWidth = unselectedRadioButtonStrokeWidth,
        unselectedRadioButtonCornerRadius = unselectedRadioButtonCornerRadius,
        unselectedIconTint = unselectedIconTint,
        progressColor = progressColor,
        progressBackgroundColor = progressBackgroundColor,
        progressIndeterminateTint = progressIndeterminateTint,
        voteCountTextColor = voteCountTextColor,
        voteCountTextStyle = voteCountTextStyle,
        optionAvatarStyle = optionAvatarStyle,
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
        titleTextColor: Color = this.titleTextColor,
        titleTextStyle: TextStyle = this.titleTextStyle,
        optionTextColor: Color = this.optionTextColor,
        optionTextStyle: TextStyle = this.optionTextStyle,
        selectedRadioButtonStrokeColor: Color = this.selectedRadioButtonStrokeColor,
        selectedRadioButtonStrokeWidth: Dp = this.selectedRadioButtonStrokeWidth,
        selectedRadioButtonCornerRadius: Dp = this.selectedRadioButtonCornerRadius,
        selectedIconTint: Color = this.selectedIconTint,
        unselectedRadioButtonStrokeColor: Color = this.unselectedRadioButtonStrokeColor,
        unselectedRadioButtonStrokeWidth: Dp = this.unselectedRadioButtonStrokeWidth,
        unselectedRadioButtonCornerRadius: Dp = this.unselectedRadioButtonCornerRadius,
        unselectedIconTint: Color = this.unselectedIconTint,
        progressColor: Color = this.progressColor,
        progressBackgroundColor: Color = this.progressBackgroundColor,
        progressIndeterminateTint: Color = this.progressIndeterminateTint,
        voteCountTextColor: Color = this.voteCountTextColor,
        voteCountTextStyle: TextStyle = this.voteCountTextStyle,
        optionAvatarStyle: CometChatAvatarStyle = this.optionAvatarStyle,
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
    ): CometChatPollBubbleStyle = CometChatPollBubbleStyle(
        titleTextColor = titleTextColor,
        titleTextStyle = titleTextStyle,
        optionTextColor = optionTextColor,
        optionTextStyle = optionTextStyle,
        selectedRadioButtonStrokeColor = selectedRadioButtonStrokeColor,
        selectedRadioButtonStrokeWidth = selectedRadioButtonStrokeWidth,
        selectedRadioButtonCornerRadius = selectedRadioButtonCornerRadius,
        selectedIconTint = selectedIconTint,
        unselectedRadioButtonStrokeColor = unselectedRadioButtonStrokeColor,
        unselectedRadioButtonStrokeWidth = unselectedRadioButtonStrokeWidth,
        unselectedRadioButtonCornerRadius = unselectedRadioButtonCornerRadius,
        unselectedIconTint = unselectedIconTint,
        progressColor = progressColor,
        progressBackgroundColor = progressBackgroundColor,
        progressIndeterminateTint = progressIndeterminateTint,
        voteCountTextColor = voteCountTextColor,
        voteCountTextStyle = voteCountTextStyle,
        optionAvatarStyle = optionAvatarStyle,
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
         * Creates a default poll bubble style using CometChat theme tokens.
         *
         * Colors left at [Color.Unspecified] use the theme's default.
         *
         * @param titleTextColor The color of the poll question text
         * @param titleTextStyle The text style for the poll question
         * @param optionTextColor The color of the poll option text
         * @param optionTextStyle The text style for the poll options
         * @param selectedRadioButtonStrokeColor The stroke color of selected radio button
         * @param selectedRadioButtonStrokeWidth The stroke width of selected radio button
         * @param selectedRadioButtonCornerRadius The corner radius of selected radio button
         * @param selectedIconTint The tint color of selected option icon
         * @param unselectedRadioButtonStrokeColor The stroke color of unselected radio button
         * @param unselectedRadioButtonStrokeWidth The stroke width of unselected radio button
         * @param unselectedRadioButtonCornerRadius The corner radius of unselected radio button
         * @param unselectedIconTint The tint color of unselected option icon
         * @param progressColor The color of the vote progress bar
         * @param progressBackgroundColor The background color of the vote progress bar
         * @param progressIndeterminateTint The tint color for indeterminate progress indicator
         * @param voteCountTextColor The color of vote count text
         * @param voteCountTextStyle The text style for vote count
         * @param optionAvatarStyle The style for voter avatars displayed next to poll options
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
         * @return A new [CometChatPollBubbleStyle] instance with default values
         */
        @Composable
        public fun default(
            // Content-specific defaults (keep theme-based values)
            titleTextColor: Color = Color.Unspecified,
            titleTextStyle: TextStyle = CometChatTheme.typography.bodyMedium,
            optionTextColor: Color = Color.Unspecified,
            optionTextStyle: TextStyle = CometChatTheme.typography.bodyRegular,
            selectedRadioButtonStrokeColor: Color = Color.Unspecified,
            selectedRadioButtonStrokeWidth: Dp = 2.dp,
            selectedRadioButtonCornerRadius: Dp = 12.dp,
            selectedIconTint: Color = Color.Unspecified,
            unselectedRadioButtonStrokeColor: Color = Color.Unspecified,
            unselectedRadioButtonStrokeWidth: Dp = 1.dp,
            unselectedRadioButtonCornerRadius: Dp = 12.dp,
            unselectedIconTint: Color = Color.Unspecified,
            progressColor: Color = Color.Unspecified,
            progressBackgroundColor: Color = Color.Unspecified,
            progressIndeterminateTint: Color = CometChatTheme.colorScheme.iconTintSecondary,
            voteCountTextColor: Color = Color.Unspecified,
            voteCountTextStyle: TextStyle = CometChatTheme.typography.caption1Regular,
            optionAvatarStyle: CometChatAvatarStyle = CometChatAvatarStyle.default(
                cornerRadius = 10.dp // Small avatars for poll options
            ),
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
        ): CometChatPollBubbleStyle = CometChatPollBubbleStyle(
            titleTextColor = titleTextColor.takeOrElse { CometChatTheme.colorScheme.textColorPrimary },
            titleTextStyle = titleTextStyle,
            optionTextColor = optionTextColor.takeOrElse { CometChatTheme.colorScheme.textColorPrimary },
            optionTextStyle = optionTextStyle,
            selectedRadioButtonStrokeColor = selectedRadioButtonStrokeColor.takeOrElse { CometChatTheme.colorScheme.primary },
            selectedRadioButtonStrokeWidth = selectedRadioButtonStrokeWidth,
            selectedRadioButtonCornerRadius = selectedRadioButtonCornerRadius,
            selectedIconTint = selectedIconTint.takeOrElse { CometChatTheme.colorScheme.primary },
            unselectedRadioButtonStrokeColor = unselectedRadioButtonStrokeColor.takeOrElse { CometChatTheme.colorScheme.iconTintSecondary },
            unselectedRadioButtonStrokeWidth = unselectedRadioButtonStrokeWidth,
            unselectedRadioButtonCornerRadius = unselectedRadioButtonCornerRadius,
            unselectedIconTint = unselectedIconTint.takeOrElse { CometChatTheme.colorScheme.iconTintSecondary },
            progressColor = progressColor.takeOrElse { CometChatTheme.colorScheme.primary },
            progressBackgroundColor = progressBackgroundColor.takeOrElse { CometChatTheme.colorScheme.extendedPrimaryColor700 },
            progressIndeterminateTint = progressIndeterminateTint,
            voteCountTextColor = voteCountTextColor.takeOrElse { CometChatTheme.colorScheme.textColorSecondary },
            voteCountTextStyle = voteCountTextStyle,
            optionAvatarStyle = optionAvatarStyle,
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
                CometChatPollBubbleStyle::titleTextColor to titleTextColor,
                CometChatPollBubbleStyle::optionTextColor to optionTextColor,
                CometChatPollBubbleStyle::selectedRadioButtonStrokeColor to selectedRadioButtonStrokeColor,
                CometChatPollBubbleStyle::selectedIconTint to selectedIconTint,
                CometChatPollBubbleStyle::unselectedRadioButtonStrokeColor to unselectedRadioButtonStrokeColor,
                CometChatPollBubbleStyle::unselectedIconTint to unselectedIconTint,
                CometChatPollBubbleStyle::progressColor to progressColor,
                CometChatPollBubbleStyle::progressBackgroundColor to progressBackgroundColor,
                CometChatPollBubbleStyle::voteCountTextColor to voteCountTextColor
            ))
        }

        /** `default` without the per-corner radius parameters. Kept for binary compatibility. */
        @Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
        @Composable
        public fun default(
            titleTextColor: Color = Color.Unspecified,
            titleTextStyle: TextStyle = CometChatTheme.typography.bodyMedium,
            optionTextColor: Color = Color.Unspecified,
            optionTextStyle: TextStyle = CometChatTheme.typography.bodyRegular,
            selectedRadioButtonStrokeColor: Color = Color.Unspecified,
            selectedRadioButtonStrokeWidth: Dp = 2.dp,
            selectedRadioButtonCornerRadius: Dp = 12.dp,
            selectedIconTint: Color = Color.Unspecified,
            unselectedRadioButtonStrokeColor: Color = Color.Unspecified,
            unselectedRadioButtonStrokeWidth: Dp = 1.dp,
            unselectedRadioButtonCornerRadius: Dp = 12.dp,
            unselectedIconTint: Color = Color.Unspecified,
            progressColor: Color = Color.Unspecified,
            progressBackgroundColor: Color = Color.Unspecified,
            progressIndeterminateTint: Color = CometChatTheme.colorScheme.iconTintSecondary,
            voteCountTextColor: Color = Color.Unspecified,
            voteCountTextStyle: TextStyle = CometChatTheme.typography.caption1Regular,
            optionAvatarStyle: CometChatAvatarStyle = CometChatAvatarStyle.default(
                cornerRadius = 10.dp
            ),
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
        ): CometChatPollBubbleStyle = default(
            titleTextColor = titleTextColor,
            titleTextStyle = titleTextStyle,
            optionTextColor = optionTextColor,
            optionTextStyle = optionTextStyle,
            selectedRadioButtonStrokeColor = selectedRadioButtonStrokeColor,
            selectedRadioButtonStrokeWidth = selectedRadioButtonStrokeWidth,
            selectedRadioButtonCornerRadius = selectedRadioButtonCornerRadius,
            selectedIconTint = selectedIconTint,
            unselectedRadioButtonStrokeColor = unselectedRadioButtonStrokeColor,
            unselectedRadioButtonStrokeWidth = unselectedRadioButtonStrokeWidth,
            unselectedRadioButtonCornerRadius = unselectedRadioButtonCornerRadius,
            unselectedIconTint = unselectedIconTint,
            progressColor = progressColor,
            progressBackgroundColor = progressBackgroundColor,
            progressIndeterminateTint = progressIndeterminateTint,
            voteCountTextColor = voteCountTextColor,
            voteCountTextStyle = voteCountTextStyle,
            optionAvatarStyle = optionAvatarStyle,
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
         * Creates a style for incoming (left-aligned) poll messages.
         *
         * CommonProperties use sentinel values (filled from messageBubbleStyle during merge).
         * Content-specific properties use theme defaults for incoming messages.
         *
         * @return A new [CometChatPollBubbleStyle] configured for incoming messages
         */
        @Composable
        public fun incoming(): CometChatPollBubbleStyle = default()

        /**
         * Creates a style for outgoing (right-aligned) poll messages.
         *
         * CommonProperties use sentinel values (filled from messageBubbleStyle during merge).
         * Content-specific properties use white colors for text and icons
         * to contrast with the typically darker outgoing message bubble background.
         *
         * @return A new [CometChatPollBubbleStyle] configured for outgoing messages
         */
        @Composable
        public fun outgoing(): CometChatPollBubbleStyle = default(
            titleTextColor = CometChatTheme.colorScheme.colorWhite,
            optionTextColor = CometChatTheme.colorScheme.colorWhite,
            selectedRadioButtonStrokeColor = CometChatTheme.colorScheme.colorWhite,
            selectedIconTint = CometChatTheme.colorScheme.colorWhite,
            unselectedRadioButtonStrokeColor = CometChatTheme.colorScheme.colorWhite,
            unselectedIconTint = CometChatTheme.colorScheme.colorWhite,
            progressColor = CometChatTheme.colorScheme.colorWhite,
            progressBackgroundColor = CometChatTheme.colorScheme.extendedPrimaryColor700,
            voteCountTextColor = CometChatTheme.colorScheme.colorWhite
        ).let { style ->
            style.copy(defaultColors = style.defaultsWith(
                CometChatPollBubbleStyle::titleTextColor,
                CometChatPollBubbleStyle::optionTextColor,
                CometChatPollBubbleStyle::selectedRadioButtonStrokeColor,
                CometChatPollBubbleStyle::selectedIconTint,
                CometChatPollBubbleStyle::unselectedRadioButtonStrokeColor,
                CometChatPollBubbleStyle::unselectedIconTint,
                CometChatPollBubbleStyle::progressColor,
                CometChatPollBubbleStyle::progressBackgroundColor,
                CometChatPollBubbleStyle::voteCountTextColor
            ))
        }
    }
}
