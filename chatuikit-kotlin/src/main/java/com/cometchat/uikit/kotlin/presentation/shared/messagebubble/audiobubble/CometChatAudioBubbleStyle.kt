package com.cometchat.uikit.kotlin.presentation.shared.messagebubble.audiobubble

import android.content.Context
import android.content.res.TypedArray
import android.graphics.drawable.Drawable
import androidx.annotation.ColorInt
import androidx.annotation.Dimension
import androidx.annotation.StyleRes
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.shared.baseelements.date.CometChatDateStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.CometChatMessageBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.DIMENSION_NOT_SET
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.STYLE_NOT_SET
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.mergeWithBase
import com.cometchat.uikit.kotlin.presentation.shared.receipts.CometChatReceiptStyle
import com.cometchat.uikit.kotlin.theme.CometChatTheme

/**
 * Style configuration for CometChatAudioBubble component.
 *
 * This data class holds all styling properties for the audio bubble view.
 * Common bubble properties (background, corner radius, stroke, sender name,
 * thread indicator, timestamp) use sentinel values ([STYLE_NOT_SET] or
 * [DIMENSION_NOT_SET]) to indicate "not set". When not set, they fall back to
 * values from [CometChatMessageBubbleStyle] via [resolve].
 */
public data class CometChatAudioBubbleStyle(
    // Content-specific properties
    @ColorInt val playIconTint: Int = 0,
    @ColorInt val pauseIconTint: Int = 0,
    @ColorInt val buttonBackgroundColor: Int = 0,
    @ColorInt val audioWaveColor: Int = 0,
    @ColorInt val playedWaveColor: Int = 0,
    @ColorInt val unplayedWaveColor: Int = 0,
    @ColorInt val subtitleTextColor: Int = 0,
    @StyleRes val subtitleTextAppearance: Int = 0,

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

    // Sub-component styles — only dateStyle and messageReceiptStyle have XML attributes
    val dateStyle: CometChatDateStyle? = null,
    val messageReceiptStyle: CometChatReceiptStyle? = null,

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
) {
    /** Constructor without the per-corner radius parameters. For Java callers. */
    @SinceKotlin("999.9") // Hidden from Kotlin, where it would be ambiguous
    public constructor(
        @ColorInt playIconTint: Int = 0,
        @ColorInt pauseIconTint: Int = 0,
        @ColorInt buttonBackgroundColor: Int = 0,
        @ColorInt audioWaveColor: Int = 0,
        @ColorInt playedWaveColor: Int = 0,
        @ColorInt unplayedWaveColor: Int = 0,
        @ColorInt subtitleTextColor: Int = 0,
        @StyleRes subtitleTextAppearance: Int = 0,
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
        @ColorInt timestampTextColor: Int = STYLE_NOT_SET,
        dateStyle: CometChatDateStyle? = null,
        messageReceiptStyle: CometChatReceiptStyle? = null
    ) : this(
        playIconTint = playIconTint,
        pauseIconTint = pauseIconTint,
        buttonBackgroundColor = buttonBackgroundColor,
        audioWaveColor = audioWaveColor,
        playedWaveColor = playedWaveColor,
        unplayedWaveColor = unplayedWaveColor,
        subtitleTextColor = subtitleTextColor,
        subtitleTextAppearance = subtitleTextAppearance,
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
        dateStyle = dateStyle,
        messageReceiptStyle = messageReceiptStyle,
        topStartCornerRadius = DIMENSION_NOT_SET,
        topEndCornerRadius = DIMENSION_NOT_SET,
        bottomStartCornerRadius = DIMENSION_NOT_SET,
        bottomEndCornerRadius = DIMENSION_NOT_SET
    )

    /** `copy` without the per-corner radius parameters. For Java callers. */
    @SinceKotlin("999.9") // Hidden from Kotlin, where it would be ambiguous
    public fun copy(
        playIconTint: Int = this.playIconTint,
        pauseIconTint: Int = this.pauseIconTint,
        buttonBackgroundColor: Int = this.buttonBackgroundColor,
        audioWaveColor: Int = this.audioWaveColor,
        playedWaveColor: Int = this.playedWaveColor,
        unplayedWaveColor: Int = this.unplayedWaveColor,
        subtitleTextColor: Int = this.subtitleTextColor,
        subtitleTextAppearance: Int = this.subtitleTextAppearance,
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
        timestampTextColor: Int = this.timestampTextColor,
        dateStyle: CometChatDateStyle? = this.dateStyle,
        messageReceiptStyle: CometChatReceiptStyle? = this.messageReceiptStyle
    ): CometChatAudioBubbleStyle = CometChatAudioBubbleStyle(
        playIconTint = playIconTint,
        pauseIconTint = pauseIconTint,
        buttonBackgroundColor = buttonBackgroundColor,
        audioWaveColor = audioWaveColor,
        playedWaveColor = playedWaveColor,
        unplayedWaveColor = unplayedWaveColor,
        subtitleTextColor = subtitleTextColor,
        subtitleTextAppearance = subtitleTextAppearance,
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
        dateStyle = dateStyle,
        messageReceiptStyle = messageReceiptStyle,
        topStartCornerRadius = this.topStartCornerRadius,
        topEndCornerRadius = this.topEndCornerRadius,
        bottomStartCornerRadius = this.bottomStartCornerRadius,
        bottomEndCornerRadius = this.bottomEndCornerRadius
    )

    /**
     * Resolves this style against a [CometChatMessageBubbleStyle], using the bubble style's
     * values as fallbacks for any properties set to sentinel values.
     *
     * @param messageBubbleStyle The message bubble style to use as fallback
     * @return A new [CometChatAudioBubbleStyle] with all sentinel values resolved
     */
    public fun resolve(messageBubbleStyle: CometChatMessageBubbleStyle): CometChatAudioBubbleStyle =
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
         * @return A CometChatAudioBubbleStyle with default values
         */
        public fun default(context: Context): CometChatAudioBubbleStyle {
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
         * @return A CometChatAudioBubbleStyle configured for outgoing messages
         */
        public fun outgoing(context: Context): CometChatAudioBubbleStyle {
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
         * @return A CometChatAudioBubbleStyle configured for incoming messages
         */
        public fun incoming(context: Context): CometChatAudioBubbleStyle {
            return extractFromMessageBubbleStyle(
                context,
                R.attr.cometchatIncomingMessageBubbleStyle
            )
        }

        private fun extractFromMessageBubbleStyle(
            context: Context,
            messageBubbleStyleAttr: Int
        ): CometChatAudioBubbleStyle {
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
            val audioBubbleStyleResId = messageBubbleTypedArray.getResourceId(
                R.styleable.CometChatMessageBubble_cometchatAudioBubbleStyle,
                0
            )
            messageBubbleTypedArray.recycle()

            return extractFromStyleResource(context, audioBubbleStyleResId)
        }

        private fun extractFromStyleResource(
            context: Context,
            styleResId: Int
        ): CometChatAudioBubbleStyle {
            if (styleResId == 0) {
                return extractFromTypedArray(context, null)
            }
            val typedArray = context.obtainStyledAttributes(styleResId, R.styleable.CometChatAudioBubble)
            return try {
                extractFromTypedArray(context, typedArray)
            } finally {
                typedArray.recycle()
            }
        }

        /**
         * Creates a [CometChatAudioBubbleStyle] from a [TypedArray].
         *
         * This method extracts all properties from the TypedArray, using sentinel
         * values for common properties when XML attributes are not specified.
         *
         * @param context The context to access theme resources
         * @param typedArray The TypedArray containing style attributes
         * @return A CometChatAudioBubbleStyle with values from the TypedArray
         */
        public fun fromTypedArray(context: Context, typedArray: TypedArray): CometChatAudioBubbleStyle {
            return try {
                extractFromTypedArray(context, typedArray)
            } finally {
                typedArray.recycle()
            }
        }

        private fun extractFromTypedArray(
            context: Context,
            typedArray: TypedArray?
        ): CometChatAudioBubbleStyle {
            return CometChatAudioBubbleStyle(
                // Content-specific properties - extracted from XML with theme defaults
                playIconTint = typedArray?.getColor(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubblePlayIconTint,
                    CometChatTheme.getIconTintPrimary(context)
                ) ?: CometChatTheme.getIconTintPrimary(context),
                pauseIconTint = typedArray?.getColor(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubblePauseIconTint,
                    CometChatTheme.getIconTintPrimary(context)
                ) ?: CometChatTheme.getIconTintPrimary(context),
                buttonBackgroundColor = typedArray?.getColor(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleButtonBackgroundColor,
                    CometChatTheme.getBackgroundColor3(context)
                ) ?: CometChatTheme.getBackgroundColor3(context),
                audioWaveColor = typedArray?.getColor(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleAudioWaveColor,
                    CometChatTheme.getIconTintSecondary(context)
                ) ?: CometChatTheme.getIconTintSecondary(context),
                playedWaveColor = typedArray?.getColor(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubblePlayedWaveColor,
                    0
                ) ?: 0,
                unplayedWaveColor = typedArray?.getColor(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleUnplayedWaveColor,
                    0
                ) ?: 0,
                subtitleTextColor = typedArray?.getColor(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleSubtitleTextColor,
                    CometChatTheme.getTextColorSecondary(context)
                ) ?: CometChatTheme.getTextColorSecondary(context),
                subtitleTextAppearance = typedArray?.getResourceId(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleSubtitleTextAppearance,
                    CometChatTheme.getTextAppearanceCaption1Regular(context)
                ) ?: CometChatTheme.getTextAppearanceCaption1Regular(context),

                // Common properties — READ from TypedArray with sentinel defaults
                // This allows XML-defined styles to override while falling back via resolve()
                backgroundColor = typedArray?.getColor(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleBackgroundColor,
                    STYLE_NOT_SET
                ) ?: STYLE_NOT_SET,
                backgroundDrawable = typedArray?.getDrawable(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleBackgroundDrawable
                ),
                cornerRadius = typedArray?.getDimension(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleCornerRadius,
                    DIMENSION_NOT_SET
                ) ?: DIMENSION_NOT_SET,
                topStartCornerRadius = typedArray?.getDimension(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleTopStartCornerRadius,
                    DIMENSION_NOT_SET
                ) ?: DIMENSION_NOT_SET,
                topEndCornerRadius = typedArray?.getDimension(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleTopEndCornerRadius,
                    DIMENSION_NOT_SET
                ) ?: DIMENSION_NOT_SET,
                bottomStartCornerRadius = typedArray?.getDimension(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleBottomStartCornerRadius,
                    DIMENSION_NOT_SET
                ) ?: DIMENSION_NOT_SET,
                bottomEndCornerRadius = typedArray?.getDimension(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleBottomEndCornerRadius,
                    DIMENSION_NOT_SET
                ) ?: DIMENSION_NOT_SET,
                strokeWidth = typedArray?.getDimension(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleStrokeWidth,
                    DIMENSION_NOT_SET
                ) ?: DIMENSION_NOT_SET,
                strokeColor = typedArray?.getColor(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleStrokeColor,
                    STYLE_NOT_SET
                ) ?: STYLE_NOT_SET,
                senderNameTextAppearance = typedArray?.getResourceId(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleSenderNameTextAppearance,
                    STYLE_NOT_SET
                ) ?: STYLE_NOT_SET,
                senderNameTextColor = typedArray?.getColor(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleSenderNameTextColor,
                    STYLE_NOT_SET
                ) ?: STYLE_NOT_SET,
                threadIndicatorTextAppearance = typedArray?.getResourceId(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleThreadIndicatorTextAppearance,
                    STYLE_NOT_SET
                ) ?: STYLE_NOT_SET,
                threadIndicatorTextColor = typedArray?.getColor(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleThreadIndicatorTextColor,
                    STYLE_NOT_SET
                ) ?: STYLE_NOT_SET,
                threadIndicatorIconTint = typedArray?.getColor(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleThreadIndicatorIconTint,
                    STYLE_NOT_SET
                ) ?: STYLE_NOT_SET,
                // Timestamp properties don't have XML attributes, keep as sentinel values
                timestampTextAppearance = STYLE_NOT_SET,
                timestampTextColor = STYLE_NOT_SET,

                // Sub-component styles — read from TypedArray if specified, otherwise null (inherited via resolve())
                dateStyle = typedArray?.getResourceId(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleDateStyle,
                    0
                )?.takeIf { it != 0 }?.let { CometChatDateStyle.fromStyleResource(context, it) },
                messageReceiptStyle = typedArray?.getResourceId(
                    R.styleable.CometChatAudioBubble_cometchatAudioBubbleMessageReceiptStyle,
                    0
                )?.takeIf { it != 0 }?.let { CometChatReceiptStyle.fromStyleResource(context, it) }
            )
        }
    }
}
