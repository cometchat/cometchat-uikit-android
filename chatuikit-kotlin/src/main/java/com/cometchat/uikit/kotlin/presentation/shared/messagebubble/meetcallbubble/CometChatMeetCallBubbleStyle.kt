package com.cometchat.uikit.kotlin.presentation.shared.messagebubble.meetcallbubble

import android.content.Context
import android.content.res.TypedArray
import android.graphics.drawable.Drawable
import androidx.annotation.ColorInt
import androidx.annotation.Dimension
import androidx.annotation.StyleRes
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.CometChatMessageBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.DIMENSION_NOT_SET
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.STYLE_NOT_SET
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.mergeWithBase
import com.cometchat.uikit.kotlin.theme.CometChatTheme

/**
 * Style configuration for CometChatMeetCallBubble component.
 *
 * This data class holds all styling properties for the meet/call invitation message bubble view.
 * Common bubble properties use sentinel values and can be resolved against
 * a [CometChatMessageBubbleStyle] via [resolve].
 */
public data class CometChatMeetCallBubbleStyle(
    // Content-specific properties - Call icons
    val incomingVoiceCallIcon: Drawable? = null,
    val incomingVideoCallIcon: Drawable? = null,
    val outgoingVoiceCallIcon: Drawable? = null,
    val outgoingVideoCallIcon: Drawable? = null,
    @ColorInt val callIconTint: Int = 0,
    @ColorInt val iconBackgroundColor: Int = 0,

    // Content-specific properties - Title and subtitle
    @StyleRes val titleTextAppearance: Int = 0,
    @ColorInt val titleTextColor: Int = 0,
    @StyleRes val subtitleTextAppearance: Int = 0,
    @ColorInt val subtitleTextColor: Int = 0,

    // Content-specific properties - Separator and button
    @ColorInt val separatorColor: Int = 0,
    @StyleRes val joinButtonTextAppearance: Int = 0,
    @ColorInt val joinButtonTextColor: Int = 0,

    // Common bubble properties — use sentinel defaults
    @ColorInt val backgroundColor: Int = STYLE_NOT_SET,
    val backgroundDrawable: Drawable? = null,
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

    /**
     * Radius of the top-start corner for this message type, in pixels. Like the other three corners, it
     * overrides the incoming/outgoing style's value, and falls back to it when left at the default
     * [DIMENSION_NOT_SET]. Start and end swap sides in right-to-left layouts.
     */
    @Dimension val topStartCornerRadius: Float = DIMENSION_NOT_SET,
    /** Radius of the top-end corner for this message type, in pixels. */
    @Dimension val topEndCornerRadius: Float = DIMENSION_NOT_SET,
    /** Radius of the bottom-start corner for this message type, in pixels. */
    @Dimension val bottomStartCornerRadius: Float = DIMENSION_NOT_SET,
    /** Radius of the bottom-end corner for this message type, in pixels. */
    @Dimension val bottomEndCornerRadius: Float = DIMENSION_NOT_SET
    // Note: MeetCallBubble has NO sub-component style XML attributes
) {
    /** Constructor without the per-corner radius parameters. For Java callers. */
    @SinceKotlin("999.9") // Hidden from Kotlin, where it would be ambiguous
    public constructor(
        incomingVoiceCallIcon: Drawable? = null,
        incomingVideoCallIcon: Drawable? = null,
        outgoingVoiceCallIcon: Drawable? = null,
        outgoingVideoCallIcon: Drawable? = null,
        @ColorInt callIconTint: Int = 0,
        @ColorInt iconBackgroundColor: Int = 0,
        @StyleRes titleTextAppearance: Int = 0,
        @ColorInt titleTextColor: Int = 0,
        @StyleRes subtitleTextAppearance: Int = 0,
        @ColorInt subtitleTextColor: Int = 0,
        @ColorInt separatorColor: Int = 0,
        @StyleRes joinButtonTextAppearance: Int = 0,
        @ColorInt joinButtonTextColor: Int = 0,
        @ColorInt backgroundColor: Int = STYLE_NOT_SET,
        backgroundDrawable: Drawable? = null,
        @Dimension cornerRadius: Float = DIMENSION_NOT_SET,
        @Dimension strokeWidth: Float = DIMENSION_NOT_SET,
        @ColorInt strokeColor: Int = STYLE_NOT_SET,
        @StyleRes senderNameTextAppearance: Int = STYLE_NOT_SET,
        @ColorInt senderNameTextColor: Int = STYLE_NOT_SET,
        @StyleRes threadIndicatorTextAppearance: Int = STYLE_NOT_SET,
        @ColorInt threadIndicatorTextColor: Int = STYLE_NOT_SET,
        @ColorInt threadIndicatorIconTint: Int = STYLE_NOT_SET,
        @StyleRes timestampTextAppearance: Int = STYLE_NOT_SET,
        @ColorInt timestampTextColor: Int = STYLE_NOT_SET
    ) : this(
        incomingVoiceCallIcon = incomingVoiceCallIcon,
        incomingVideoCallIcon = incomingVideoCallIcon,
        outgoingVoiceCallIcon = outgoingVoiceCallIcon,
        outgoingVideoCallIcon = outgoingVideoCallIcon,
        callIconTint = callIconTint,
        iconBackgroundColor = iconBackgroundColor,
        titleTextAppearance = titleTextAppearance,
        titleTextColor = titleTextColor,
        subtitleTextAppearance = subtitleTextAppearance,
        subtitleTextColor = subtitleTextColor,
        separatorColor = separatorColor,
        joinButtonTextAppearance = joinButtonTextAppearance,
        joinButtonTextColor = joinButtonTextColor,
        backgroundColor = backgroundColor,
        backgroundDrawable = backgroundDrawable,
        cornerRadius = cornerRadius,
        strokeWidth = strokeWidth,
        strokeColor = strokeColor,
        senderNameTextAppearance = senderNameTextAppearance,
        senderNameTextColor = senderNameTextColor,
        threadIndicatorTextAppearance = threadIndicatorTextAppearance,
        threadIndicatorTextColor = threadIndicatorTextColor,
        threadIndicatorIconTint = threadIndicatorIconTint,
        timestampTextAppearance = timestampTextAppearance,
        timestampTextColor = timestampTextColor,
        topStartCornerRadius = DIMENSION_NOT_SET,
        topEndCornerRadius = DIMENSION_NOT_SET,
        bottomStartCornerRadius = DIMENSION_NOT_SET,
        bottomEndCornerRadius = DIMENSION_NOT_SET
    )

    /** `copy` without the per-corner radius parameters. For Java callers. */
    @SinceKotlin("999.9") // Hidden from Kotlin, where it would be ambiguous
    public fun copy(
        incomingVoiceCallIcon: Drawable? = this.incomingVoiceCallIcon,
        incomingVideoCallIcon: Drawable? = this.incomingVideoCallIcon,
        outgoingVoiceCallIcon: Drawable? = this.outgoingVoiceCallIcon,
        outgoingVideoCallIcon: Drawable? = this.outgoingVideoCallIcon,
        callIconTint: Int = this.callIconTint,
        iconBackgroundColor: Int = this.iconBackgroundColor,
        titleTextAppearance: Int = this.titleTextAppearance,
        titleTextColor: Int = this.titleTextColor,
        subtitleTextAppearance: Int = this.subtitleTextAppearance,
        subtitleTextColor: Int = this.subtitleTextColor,
        separatorColor: Int = this.separatorColor,
        joinButtonTextAppearance: Int = this.joinButtonTextAppearance,
        joinButtonTextColor: Int = this.joinButtonTextColor,
        backgroundColor: Int = this.backgroundColor,
        backgroundDrawable: Drawable? = this.backgroundDrawable,
        cornerRadius: Float = this.cornerRadius,
        strokeWidth: Float = this.strokeWidth,
        strokeColor: Int = this.strokeColor,
        senderNameTextAppearance: Int = this.senderNameTextAppearance,
        senderNameTextColor: Int = this.senderNameTextColor,
        threadIndicatorTextAppearance: Int = this.threadIndicatorTextAppearance,
        threadIndicatorTextColor: Int = this.threadIndicatorTextColor,
        threadIndicatorIconTint: Int = this.threadIndicatorIconTint,
        timestampTextAppearance: Int = this.timestampTextAppearance,
        timestampTextColor: Int = this.timestampTextColor
    ): CometChatMeetCallBubbleStyle = CometChatMeetCallBubbleStyle(
        incomingVoiceCallIcon = incomingVoiceCallIcon,
        incomingVideoCallIcon = incomingVideoCallIcon,
        outgoingVoiceCallIcon = outgoingVoiceCallIcon,
        outgoingVideoCallIcon = outgoingVideoCallIcon,
        callIconTint = callIconTint,
        iconBackgroundColor = iconBackgroundColor,
        titleTextAppearance = titleTextAppearance,
        titleTextColor = titleTextColor,
        subtitleTextAppearance = subtitleTextAppearance,
        subtitleTextColor = subtitleTextColor,
        separatorColor = separatorColor,
        joinButtonTextAppearance = joinButtonTextAppearance,
        joinButtonTextColor = joinButtonTextColor,
        backgroundColor = backgroundColor,
        backgroundDrawable = backgroundDrawable,
        cornerRadius = cornerRadius,
        strokeWidth = strokeWidth,
        strokeColor = strokeColor,
        senderNameTextAppearance = senderNameTextAppearance,
        senderNameTextColor = senderNameTextColor,
        threadIndicatorTextAppearance = threadIndicatorTextAppearance,
        threadIndicatorTextColor = threadIndicatorTextColor,
        threadIndicatorIconTint = threadIndicatorIconTint,
        timestampTextAppearance = timestampTextAppearance,
        timestampTextColor = timestampTextColor,
        topStartCornerRadius = this.topStartCornerRadius,
        topEndCornerRadius = this.topEndCornerRadius,
        bottomStartCornerRadius = this.bottomStartCornerRadius,
        bottomEndCornerRadius = this.bottomEndCornerRadius
    )

    /**
     * Resolves this style against a [CometChatMessageBubbleStyle], using the bubble style's
     * values as fallbacks for any properties set to sentinel values.
     */
    public fun resolve(messageBubbleStyle: CometChatMessageBubbleStyle): CometChatMeetCallBubbleStyle =
        mergeWithBase(this, messageBubbleStyle)

    public companion object {
        /**
         * Creates a default style (delegates to outgoing).
         *
         * Common bubble properties (backgroundColor, cornerRadius, etc.) are set
         * to sentinel values and should be resolved via [resolve] against a
         * [CometChatMessageBubbleStyle] at runtime.
         *
         * @param context The context to access theme resources
         * @return A CometChatMeetCallBubbleStyle with default values
         */
        public fun default(context: Context): CometChatMeetCallBubbleStyle {
            return outgoing(context)
        }

        /**
         * Creates a style for outgoing messages by extracting content-specific
         * values from the theme's outgoing message bubble style.
         *
         * Common bubble properties (backgroundColor, cornerRadius, etc.) are set
         * to sentinel values and should be resolved via [resolve] against a
         * [CometChatMessageBubbleStyle] at runtime.
         *
         * @param context The context to access theme resources
         * @return A CometChatMeetCallBubbleStyle configured for outgoing messages
         */
        public fun outgoing(context: Context): CometChatMeetCallBubbleStyle {
            return extractFromMessageBubbleStyle(
                context,
                R.attr.cometchatOutgoingMessageBubbleStyle
            )
        }

        /**
         * Creates a style for incoming messages by extracting content-specific
         * values from the theme's incoming message bubble style.
         *
         * Common bubble properties (backgroundColor, cornerRadius, etc.) are set
         * to sentinel values and should be resolved via [resolve] against a
         * [CometChatMessageBubbleStyle] at runtime.
         *
         * @param context The context to access theme resources
         * @return A CometChatMeetCallBubbleStyle configured for incoming messages
         */
        public fun incoming(context: Context): CometChatMeetCallBubbleStyle {
            return extractFromMessageBubbleStyle(
                context,
                R.attr.cometchatIncomingMessageBubbleStyle
            )
        }

        private fun extractFromMessageBubbleStyle(
            context: Context,
            messageBubbleStyleAttr: Int
        ): CometChatMeetCallBubbleStyle {
            val themeTypedArray = context.obtainStyledAttributes(intArrayOf(messageBubbleStyleAttr))
            val messageBubbleStyleResId = themeTypedArray.getResourceId(0, 0)
            themeTypedArray.recycle()

            if (messageBubbleStyleResId == 0) {
                return extractFromStyleResource(context, 0)
            }

            val messageBubbleTypedArray = context.obtainStyledAttributes(
                messageBubbleStyleResId,
                R.styleable.CometChatMessageBubble
            )
            val meetCallBubbleStyleResId = messageBubbleTypedArray.getResourceId(
                R.styleable.CometChatMessageBubble_cometchatMeetCallBubbleStyle,
                0
            )
            messageBubbleTypedArray.recycle()

            return extractFromStyleResource(context, meetCallBubbleStyleResId)
        }

        private fun extractFromStyleResource(
            context: Context,
            styleResId: Int
        ): CometChatMeetCallBubbleStyle {
            if (styleResId == 0) {
                return extractFromTypedArray(context, null)
            }
            val typedArray = context.obtainStyledAttributes(styleResId, R.styleable.CometChatMeetCallBubble)
            return try {
                extractFromTypedArray(context, typedArray)
            } finally {
                typedArray.recycle()
            }
        }

        /**
         * Creates a [CometChatMeetCallBubbleStyle] from a [TypedArray].
         *
         * This method extracts all properties from the TypedArray, using sentinel
         * values for common properties when XML attributes are not specified.
         *
         * @param context The context to access theme resources
         * @param typedArray The TypedArray containing style attributes
         * @return A CometChatMeetCallBubbleStyle with values from the TypedArray
         */
        public fun fromTypedArray(context: Context, typedArray: TypedArray): CometChatMeetCallBubbleStyle {
            return try {
                extractFromTypedArray(context, typedArray)
            } finally {
                typedArray.recycle()
            }
        }

        private fun extractFromTypedArray(
            context: Context,
            typedArray: TypedArray?
        ): CometChatMeetCallBubbleStyle {
            return CometChatMeetCallBubbleStyle(
                // Content-specific properties - Call icons
                incomingVoiceCallIcon = typedArray?.getDrawable(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleIncomingVoiceCallIcon
                ),
                incomingVideoCallIcon = typedArray?.getDrawable(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleIncomingVideoCallIcon
                ),
                outgoingVoiceCallIcon = typedArray?.getDrawable(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleOutgoingVoiceCallIcon
                ),
                outgoingVideoCallIcon = typedArray?.getDrawable(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleOutgoingVideoCallIcon
                ),
                callIconTint = typedArray?.getColor(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleCallIconTint,
                    CometChatTheme.getPrimaryColor(context)
                ) ?: CometChatTheme.getPrimaryColor(context),
                iconBackgroundColor = typedArray?.getColor(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleIconBackgroundColor,
                    CometChatTheme.getColorWhite(context)
                ) ?: CometChatTheme.getColorWhite(context),

                // Content-specific properties - Title and subtitle styling
                titleTextAppearance = typedArray?.getResourceId(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleTitleTextAppearance,
                    CometChatTheme.getTextAppearanceBodyMedium(context)
                ) ?: CometChatTheme.getTextAppearanceBodyMedium(context),
                titleTextColor = typedArray?.getColor(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleTitleTextColor,
                    CometChatTheme.getTextColorPrimary(context)
                ) ?: CometChatTheme.getTextColorPrimary(context),
                subtitleTextAppearance = typedArray?.getResourceId(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleSubtitleTextAppearance,
                    CometChatTheme.getTextAppearanceCaption1Regular(context)
                ) ?: CometChatTheme.getTextAppearanceCaption1Regular(context),
                subtitleTextColor = typedArray?.getColor(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleSubtitleTextColor,
                    CometChatTheme.getTextColorSecondary(context)
                ) ?: CometChatTheme.getTextColorSecondary(context),

                // Content-specific properties - Separator and button styling
                separatorColor = typedArray?.getColor(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleSeparatorColor,
                    CometChatTheme.getExtendedPrimaryColor800(context)
                ) ?: CometChatTheme.getExtendedPrimaryColor800(context),
                joinButtonTextAppearance = typedArray?.getResourceId(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleJoinButtonTextAppearance,
                    CometChatTheme.getTextAppearanceButtonMedium(context)
                ) ?: CometChatTheme.getTextAppearanceButtonMedium(context),
                joinButtonTextColor = typedArray?.getColor(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleJoinButtonTextColor,
                    CometChatTheme.getPrimaryColor(context)
                ) ?: CometChatTheme.getPrimaryColor(context),

                // Common properties — READ from TypedArray with sentinel defaults
                // This allows XML-defined styles to override while falling back via resolve()
                backgroundColor = typedArray?.getColor(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleBackgroundColor,
                    STYLE_NOT_SET
                ) ?: STYLE_NOT_SET,
                backgroundDrawable = typedArray?.getDrawable(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleBackgroundDrawable
                ),
                cornerRadius = typedArray?.getDimension(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleCornerRadius,
                    DIMENSION_NOT_SET
                ) ?: DIMENSION_NOT_SET,
                topStartCornerRadius = typedArray?.getDimension(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleTopStartCornerRadius,
                    DIMENSION_NOT_SET
                ) ?: DIMENSION_NOT_SET,
                topEndCornerRadius = typedArray?.getDimension(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleTopEndCornerRadius,
                    DIMENSION_NOT_SET
                ) ?: DIMENSION_NOT_SET,
                bottomStartCornerRadius = typedArray?.getDimension(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleBottomStartCornerRadius,
                    DIMENSION_NOT_SET
                ) ?: DIMENSION_NOT_SET,
                bottomEndCornerRadius = typedArray?.getDimension(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleBottomEndCornerRadius,
                    DIMENSION_NOT_SET
                ) ?: DIMENSION_NOT_SET,
                strokeWidth = typedArray?.getDimension(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleStrokeWidth,
                    DIMENSION_NOT_SET
                ) ?: DIMENSION_NOT_SET,
                strokeColor = typedArray?.getColor(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleStrokeColor,
                    STYLE_NOT_SET
                ) ?: STYLE_NOT_SET,
                senderNameTextAppearance = typedArray?.getResourceId(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleSenderNameTextAppearance,
                    STYLE_NOT_SET
                ) ?: STYLE_NOT_SET,
                senderNameTextColor = typedArray?.getColor(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleSenderNameTextColor,
                    STYLE_NOT_SET
                ) ?: STYLE_NOT_SET,
                threadIndicatorTextAppearance = typedArray?.getResourceId(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleThreadIndicatorTextAppearance,
                    STYLE_NOT_SET
                ) ?: STYLE_NOT_SET,
                threadIndicatorTextColor = typedArray?.getColor(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleThreadIndicatorTextColor,
                    STYLE_NOT_SET
                ) ?: STYLE_NOT_SET,
                threadIndicatorIconTint = typedArray?.getColor(
                    R.styleable.CometChatMeetCallBubble_cometchatMeetCallBubbleThreadIndicatorIconTint,
                    STYLE_NOT_SET
                ) ?: STYLE_NOT_SET,
                // Timestamp properties don't have XML attributes, keep as sentinel values
                timestampTextAppearance = STYLE_NOT_SET,
                timestampTextColor = STYLE_NOT_SET
                // Note: MeetCallBubble has NO sub-component style XML attributes
            )
        }
    }
}
