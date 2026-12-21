package com.cometchat.uikit.kotlin.presentation.shared.messagepreview

import android.content.Context
import android.content.res.TypedArray
import android.graphics.drawable.Drawable
import androidx.annotation.ColorInt
import androidx.annotation.Dimension
import androidx.annotation.StyleRes
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.theme.CometChatTheme

/**
 * Style configuration for CometChatMessagePreview component.
 *
 * This data class holds all styling properties for the message preview view,
 * matching the XML attributes defined in attr_cometchat_message_preview.xml.
 */
public data class CometChatMessagePreviewStyle(
    @ColorInt val backgroundColor: Int = 0,
    @Dimension val strokeWidth: Float = 0f,
    @Dimension val cornerRadius: Float = 0f,
    @ColorInt val strokeColor: Int = 0,
    @ColorInt val separatorColor: Int = 0,
    @ColorInt val titleTextColor: Int = 0,
    @StyleRes val titleTextAppearance: Int = 0,
    @ColorInt val subtitleTextColor: Int = 0,
    @StyleRes val subtitleTextAppearance: Int = 0,
    val closeIcon: Drawable? = null,
    val messageIcon: Drawable? = null,
    @ColorInt val closeIconTint: Int = 0,
    @ColorInt val messageIconTint: Int = 0
) {
    public companion object {
        /**
         * Creates a default style with CometChatTheme defaults.
         */
        public fun default(context: Context): CometChatMessagePreviewStyle {
            return CometChatMessagePreviewStyle(
                backgroundColor = CometChatTheme.getBackgroundColor2(context),
                strokeWidth = 0f,
                cornerRadius = 0f,
                strokeColor = CometChatTheme.getBorderColorDefault(context),
                separatorColor = CometChatTheme.getBorderColorDefault(context),
                titleTextColor = CometChatTheme.getTextColorPrimary(context),
                titleTextAppearance = CometChatTheme.getTextAppearanceCaption1Medium(context),
                subtitleTextColor = CometChatTheme.getTextColorSecondary(context),
                subtitleTextAppearance = CometChatTheme.getTextAppearanceCaption1Regular(context),
                closeIcon = null,
                messageIcon = null,
                closeIconTint = CometChatTheme.getIconTintSecondary(context),
                messageIconTint = CometChatTheme.getIconTintSecondary(context)
            )
        }

        /**
         * Creates a style for incoming (left-aligned) message previews.
         * Uses a darker neutral background (NeutralColor400) to differentiate from
         * the incoming message bubble background (NeutralColor300).
         */
        public fun incoming(context: Context): CometChatMessagePreviewStyle {
            return CometChatMessagePreviewStyle(
                backgroundColor = CometChatTheme.getNeutralColor400(context),
                strokeWidth = 0f,
                cornerRadius = context.resources.getDimension(R.dimen.cometchat_radius_2),
                strokeColor = 0,
                separatorColor = CometChatTheme.getPrimaryColor(context),
                titleTextColor = CometChatTheme.getTextColorHighlight(context),
                titleTextAppearance = CometChatTheme.getTextAppearanceCaption1Medium(context),
                subtitleTextColor = CometChatTheme.getTextColorSecondary(context),
                subtitleTextAppearance = CometChatTheme.getTextAppearanceCaption1Regular(context),
                closeIcon = null,
                messageIcon = null,
                closeIconTint = CometChatTheme.getIconTintSecondary(context),
                messageIconTint = CometChatTheme.getIconTintSecondary(context)
            )
        }

        /**
         * Creates a style for outgoing (right-aligned) message previews.
         * Uses primary color tones suitable for outgoing messages.
         */
        public fun outgoing(context: Context): CometChatMessagePreviewStyle {
            return CometChatMessagePreviewStyle(
                backgroundColor = CometChatTheme.getExtendedPrimaryColor800(context),
                strokeWidth = 0f,
                cornerRadius = context.resources.getDimension(R.dimen.cometchat_radius_2),
                strokeColor = 0,
                separatorColor = CometChatTheme.getColorWhite(context),
                titleTextColor = CometChatTheme.getColorWhite(context),
                titleTextAppearance = CometChatTheme.getTextAppearanceCaption1Medium(context),
                subtitleTextColor = CometChatTheme.getColorWhite(context),
                subtitleTextAppearance = CometChatTheme.getTextAppearanceCaption1Regular(context),
                closeIcon = null,
                messageIcon = null,
                closeIconTint = CometChatTheme.getColorWhite(context),
                messageIconTint = CometChatTheme.getColorWhite(context)
            )
        }

        /**
         * Creates a style by extracting values from XML TypedArray.
         */
        public fun fromTypedArray(context: Context, typedArray: TypedArray): CometChatMessagePreviewStyle {
            return try {
                extractFromTypedArray(typedArray, default(context))
            } finally {
                typedArray.recycle()
            }
        }

        /**
         * Reads a style nested in an incoming/outgoing message bubble style, filling unset values
         * with that side's defaults. Recycles [typedArray].
         */
        internal fun fromTypedArray(
            context: Context,
            typedArray: TypedArray,
            isOutgoing: Boolean
        ): CometChatMessagePreviewStyle {
            return try {
                extractFromTypedArray(typedArray, if (isOutgoing) outgoing(context) else incoming(context))
            } finally {
                typedArray.recycle()
            }
        }

        /** Reads [typedArray], taking every value it doesn't set from [defaults]. */
        private fun extractFromTypedArray(
            typedArray: TypedArray,
            defaults: CometChatMessagePreviewStyle
        ): CometChatMessagePreviewStyle {
            return CometChatMessagePreviewStyle(
                backgroundColor = typedArray.getColor(
                    R.styleable.CometChatMessagePreview_cometChatMessagePreviewBackgroundColor,
                    defaults.backgroundColor
                ),
                strokeWidth = typedArray.getDimension(
                    R.styleable.CometChatMessagePreview_cometChatMessagePreviewStrokeWidth,
                    defaults.strokeWidth
                ),
                cornerRadius = typedArray.getDimension(
                    R.styleable.CometChatMessagePreview_cometChatMessagePreviewCornerRadius,
                    defaults.cornerRadius
                ),
                strokeColor = typedArray.getColor(
                    R.styleable.CometChatMessagePreview_cometChatMessagePreviewStrokeColor,
                    defaults.strokeColor
                ),
                separatorColor = typedArray.getColor(
                    R.styleable.CometChatMessagePreview_cometChatMessagePreviewSeparatorColor,
                    defaults.separatorColor
                ),
                titleTextColor = typedArray.getColor(
                    R.styleable.CometChatMessagePreview_cometChatMessagePreviewTitleTextColor,
                    defaults.titleTextColor
                ),
                titleTextAppearance = typedArray.getResourceId(
                    R.styleable.CometChatMessagePreview_cometChatMessagePreviewTitleTextAppearance,
                    defaults.titleTextAppearance
                ),
                subtitleTextColor = typedArray.getColor(
                    R.styleable.CometChatMessagePreview_cometChatMessagePreviewSubtitleTextColor,
                    defaults.subtitleTextColor
                ),
                subtitleTextAppearance = typedArray.getResourceId(
                    R.styleable.CometChatMessagePreview_cometChatMessagePreviewSubtitleTextAppearance,
                    defaults.subtitleTextAppearance
                ),
                closeIcon = typedArray.getDrawable(
                    R.styleable.CometChatMessagePreview_cometChatMessagePreviewCloseIcon
                ),
                messageIcon = typedArray.getDrawable(
                    R.styleable.CometChatMessagePreview_cometChatMessagePreviewMessageIcon
                ),
                closeIconTint = typedArray.getColor(
                    R.styleable.CometChatMessagePreview_cometChatMessagePreviewCloseIconTint,
                    defaults.closeIconTint
                ),
                messageIconTint = typedArray.getColor(
                    R.styleable.CometChatMessagePreview_cometChatMessagePreviewMessageIconTint,
                    defaults.messageIconTint
                )
            )
        }
    }
}
