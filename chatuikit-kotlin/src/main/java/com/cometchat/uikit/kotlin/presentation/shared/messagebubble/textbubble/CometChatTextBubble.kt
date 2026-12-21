package com.cometchat.uikit.kotlin.presentation.shared.messagebubble.textbubble

import com.cometchat.uikit.core.CometChatLayoutDirection
import com.cometchat.uikit.kotlin.shared.layoutdirection.CometChatDirectedView
import com.cometchat.uikit.kotlin.shared.layoutdirection.CometChatLayoutDirectionDelegate
import android.content.Context
import com.cometchat.uikit.kotlin.shared.resources.utils.setCornerRadiusCompat
import android.content.res.ColorStateList
import android.graphics.drawable.Drawable
import android.text.SpannableString
import android.text.Spanned
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.annotation.Dimension
import androidx.annotation.DrawableRes
import androidx.annotation.StyleRes
import androidx.core.graphics.ColorUtils
import androidx.core.widget.TextViewCompat
import com.bumptech.glide.Glide
import com.cometchat.chat.models.TextMessage
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.markdown.MarkdownViewRenderer
import com.cometchat.uikit.kotlin.shared.formatters.CometChatTextFormatter
import com.cometchat.uikit.kotlin.shared.formatters.FormatterUtils
import com.cometchat.uikit.kotlin.shared.resources.utils.Utils
import com.cometchat.uikit.kotlin.shared.spans.MentionMovementMethod
import com.cometchat.uikit.kotlin.shared.spans.TagSpan
import com.google.android.material.card.MaterialCardView

/**
 * A custom view that represents a text bubble used for displaying messages in a
 * chat interface. It provides several customization options such as text color,
 * background color, font, border styling, and more.
 *
 * This class extends [MaterialCardView] to provide rich material design support.
 *
 * Features:
 * - Text message display with formatting support
 * - Link preview with title, description, and image
 * - Message translation display
 * - Edited message indicator
 * - Customizable styling via XML attributes or programmatically
 */
public class CometChatTextBubble @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : MaterialCardView(context, attrs, defStyleAttr), CometChatDirectedView {

    // Layout direction (ENG-41326): own setting + the global captured at creation
    private val cometChatLayoutDirectionDelegate = CometChatLayoutDirectionDelegate(this, attrs, defStyleAttr)

    // View references bound from XML layout
    private lateinit var parentViewLayout: LinearLayout
    private lateinit var markdownContentContainer: LinearLayout
    private lateinit var messageTextView: TextView
    private lateinit var separator: View
    private lateinit var translationContainer: LinearLayout
    private lateinit var translateTextView: TextView
    private lateinit var textTranslatedTextView: TextView
    private lateinit var editedTextView: TextView
    private lateinit var linkPreviewContainer: LinearLayout
    private lateinit var linkMessageContainerCard: MaterialCardView
    private lateinit var bannerPreviewImageView: ImageView
    private lateinit var fabIconImageView: ImageView
    private lateinit var headingTextView: TextView
    private lateinit var descriptionTextView: TextView
    private lateinit var linkTextView: TextView

    // Single style object - nullable during initialization to handle parent constructor calls
    private var style: CometChatTextBubbleStyle? = null
    
    // Current alignment for styling
    private var currentAlignment: UIKitConstants.MessageBubbleAlignment = UIKitConstants.MessageBubbleAlignment.LEFT

    init {
        inflateAndInitializeView(attrs, defStyleAttr)
    }

    /**
     * Initializes the view by inflating the XML layout and binding child views.
     *
     * @param attrs The attribute set for customization.
     * @param defStyleAttr The default style attribute.
     */
    private fun inflateAndInitializeView(attrs: AttributeSet?, defStyleAttr: Int) {
        Utils.initMaterialCard(this)
        LayoutInflater.from(context).inflate(R.layout.cometchat_text_bubble, this, true)

        // Bind UI elements to their corresponding IDs from XML layout
        parentViewLayout = findViewById(R.id.text_bubble_parent_view)
        markdownContentContainer = findViewById(R.id.markdown_content_container)
        messageTextView = findViewById(R.id.cometchat_text_bubble_text_view)
        separator = findViewById(R.id.separator)
        translationContainer = findViewById(R.id.translation_message_container)
        translateTextView = findViewById(R.id.translate_message)
        textTranslatedTextView = findViewById(R.id.text_translated)
        editedTextView = findViewById(R.id.text_edited)
        linkPreviewContainer = findViewById(R.id.link_Message_container)
        linkMessageContainerCard = findViewById(R.id.link_message_card_container)
        bannerPreviewImageView = findViewById(R.id.preview_banner)
        fabIconImageView = findViewById(R.id.fab_icon_image)
        headingTextView = findViewById(R.id.link_heading)
        descriptionTextView = findViewById(R.id.link_description)
        linkTextView = findViewById(R.id.link)

        // Set long click listener to propagate to parent for message actions
        setOnLongClickListener { v ->
            Utils.performAdapterClick(v)
            true
        }
        // The text view takes the touch itself (autoLink + MentionMovementMethod), so a long-press
        // on the text needs its own forward or it never reaches the message row (v5 parity).
        messageTextView.setOnLongClickListener { v ->
            Utils.performAdapterClick(v)
            true
        }

        // Apply style attributes from XML
        applyStyleAttributes(attrs, defStyleAttr)
    }

    /**
     * Extracts style attributes from XML and applies them.
     */
    private fun applyStyleAttributes(attrs: AttributeSet?, defStyleAttr: Int) {
        var typedArray = context.theme.obtainStyledAttributes(
            attrs, R.styleable.CometChatTextBubble, defStyleAttr, 0
        )
        val styleResId = typedArray.getResourceId(
            R.styleable.CometChatTextBubble_cometchatTextBubbleStyle, 0
        )
        typedArray.recycle()

        typedArray = context.theme.obtainStyledAttributes(
            attrs, R.styleable.CometChatTextBubble, defStyleAttr, styleResId
        )
        // fromTypedArray handles recycling internally
        style = CometChatTextBubbleStyle.fromTypedArray(context, typedArray)
        applyStyle()
    }

    /**
     * Applies all style properties to views.
     */
    private fun applyStyle() {
        val currentStyle = style ?: return

        // Text styling
        if (currentStyle.textColor != 0) applyTextColor(currentStyle.textColor)
        if (currentStyle.textAppearance != 0) applyTextAppearance(currentStyle.textAppearance)
        if (currentStyle.textLinkColor != 0) applyTextLinkColor(currentStyle.textLinkColor)

        // Bubble container styling
        // Background handled by wrapper CometChatMessageBubble - content views are transparent by default
        // if (currentStyle.backgroundColor != 0) applyBackgroundColor(currentStyle.backgroundColor)
        if (currentStyle.cornerRadius != 0f) applyCornerRadius(currentStyle.cornerRadius)
        if (currentStyle.strokeWidth != 0f) applyStrokeWidth(currentStyle.strokeWidth)
        if (currentStyle.strokeColor != 0) applyStrokeColor(currentStyle.strokeColor)
        currentStyle.backgroundDrawable?.let { applyBackgroundDrawable(it) }

        // Translation styling
        if (currentStyle.translatedTextColor != 0) applyTranslatedTextColor(currentStyle.translatedTextColor)
        if (currentStyle.translatedTextAppearance != 0) applyTranslatedTextAppearance(currentStyle.translatedTextAppearance)
        if (currentStyle.separatorColor != 0) applySeparatorColor(currentStyle.separatorColor)

        // Link preview styling
        if (currentStyle.linkPreviewTitleColor != 0) applyLinkPreviewTitleColor(currentStyle.linkPreviewTitleColor)
        if (currentStyle.linkPreviewTitleAppearance != 0) applyLinkPreviewTitleAppearance(currentStyle.linkPreviewTitleAppearance)
        if (currentStyle.linkPreviewDescriptionColor != 0) applyLinkPreviewDescriptionColor(currentStyle.linkPreviewDescriptionColor)
        if (currentStyle.linkPreviewDescriptionAppearance != 0) applyLinkPreviewDescriptionAppearance(currentStyle.linkPreviewDescriptionAppearance)
        if (currentStyle.linkPreviewLinkColor != 0) applyLinkPreviewLinkColor(currentStyle.linkPreviewLinkColor)
        if (currentStyle.linkPreviewLinkAppearance != 0) applyLinkPreviewLinkAppearance(currentStyle.linkPreviewLinkAppearance)
        if (currentStyle.linkPreviewBackgroundColor != 0) applyLinkPreviewBackgroundColor(currentStyle.linkPreviewBackgroundColor)
        currentStyle.linkPreviewBackgroundDrawable?.let { applyLinkPreviewBackgroundDrawable(it) }
        if (currentStyle.linkPreviewStrokeColor != 0) applyLinkPreviewStrokeColor(currentStyle.linkPreviewStrokeColor)
        if (currentStyle.linkPreviewStrokeWidth != 0f) applyLinkPreviewStrokeWidth(currentStyle.linkPreviewStrokeWidth)
        if (currentStyle.linkPreviewCornerRadius != 0f) applyLinkPreviewCornerRadius(currentStyle.linkPreviewCornerRadius)
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * context.resources.displayMetrics.density).toInt()
    }

    // ========================================
    // Public Style Methods
    // ========================================

    /**
     * Sets the style from a style object.
     */
    public fun setStyle(style: CometChatTextBubbleStyle) {
        this.style = style
        applyStyle()
    }

    /**
     * Sets the style from a style resource.
     */
    public fun setStyle(@StyleRes styleRes: Int) {
        if (styleRes != 0) {
            val typedArray = context.theme.obtainStyledAttributes(
                styleRes, R.styleable.CometChatTextBubble
            )
            // fromTypedArray handles recycling internally
            setStyle(CometChatTextBubbleStyle.fromTypedArray(context, typedArray))
        }
    }

    // ========================================
    // Message Methods
    // ========================================

    /**
     * Sets the message to display in the text bubble.
     * Parses markdown and renders formatted text with support for:
     * - Bold, italic, underline, strikethrough
     * - Inline code
     * - Code blocks
     * - Bullet lists
     * - Ordered lists
     * - Blockquotes
     */
    public fun setMessage(
        message: TextMessage?,
        textFormatters: List<CometChatTextFormatter>?,
        alignment: UIKitConstants.MessageBubbleAlignment
    ) {
        if (message != null) {
            currentAlignment = alignment
            
            // Apply text formatters first to transform mention patterns
            val formattedText = FormatterUtils.getFormattedText(
                context,
                message,
                UIKitConstants.FormattingType.MESSAGE_BUBBLE,
                alignment,
                message.text,
                textFormatters ?: emptyList()
            )
            
            // Formatters run first, markdown is parsed from their output — the mention spans they
            // produced are re-overlaid per segment by the renderer.
            renderMarkdown(formattedText.toString(), formattedText as? Spanned)

            linkPreviewContainer.visibility = GONE
            editedTextView.visibility = if (message.editedAt == 0L) View.GONE else View.VISIBLE
            if (message.editedAt != 0L) applyEditedLabelColor(alignment)
            // Pin & Save indicators live in the shared bubble footer (status info view), not here.

            val linkPreview = extractLinkPreview(message)
            if (linkPreview != null) {
                linkPreviewContainer.visibility = View.VISIBLE
                setLinkPreview(
                    linkPreview.title,
                    linkPreview.description,
                    linkPreview.url,
                    linkPreview.imageUrl,
                    linkPreview.favIconUrl
                )
                return
            }

            val translatedText = extractTranslatedText(message)
            if (translatedText != null) {
                setTranslatedText(translatedText)
                translationContainer.visibility = View.VISIBLE
                separator.visibility = View.VISIBLE
            } else {
                translationContainer.visibility = View.GONE
                separator.visibility = View.GONE
            }
        }
        resetWidth()
    }
    
    /**
     * Renders [markdown] as block-level views (paragraph / code block / list / blockquote) into the
     * content container, delegating to the shared [MarkdownViewRenderer] that media-message captions
     * use as well. [formatterSpans] is the text-formatter output the markdown was parsed from, so
     * its mention spans can be re-overlaid on the marker-stripped text.
     */
    private fun renderMarkdown(markdown: String, formatterSpans: Spanned? = null) {
        markdownContentContainer.removeAllViews()
        markdownContentContainer.visibility = View.VISIBLE
        messageTextView.visibility = View.GONE

        val currentStyle = style ?: return
        // Code spans/blocks/blockquotes pick a light-on-dark ("outgoing") vs dark-on-light
        // ("incoming") palette. Derive it from the resolved TEXT color rather than the alignment:
        // the pinned-messages screen renders the user's own messages with the outgoing (white-text)
        // style but LEFT alignment, so keying off alignment would put white text on a light code
        // background (invisible). Light text ⇒ dark bubble ⇒ outgoing palette.
        val outgoingLook = currentAlignment == UIKitConstants.MessageBubbleAlignment.RIGHT ||
            isLightColor(currentStyle.textColor)
        MarkdownViewRenderer.render(
            markdownContentContainer,
            markdown,
            formatterSpans,
            MarkdownViewRenderer.Style(
                textColor = currentStyle.textColor,
                linkColor = currentStyle.textLinkColor,
                textAppearance = currentStyle.textAppearance,
                isOutgoing = outgoingLook
            )
        )
    }

    /**
     * Whether [color] is visually light (so code/quote backgrounds should use the light-on-dark
     * "outgoing" palette to stay readable). Returns false for the unset sentinel (0).
     */
    private fun isLightColor(@ColorInt color: Int): Boolean =
        color != 0 && ColorUtils.calculateLuminance(color) > 0.5

    private data class LinkPreviewData(
        val title: String,
        val description: String,
        val url: String,
        val imageUrl: String?,
        val favIconUrl: String?
    )

    private fun extractLinkPreview(message: TextMessage): LinkPreviewData? {
        return try {
            val metadata = message.metadata ?: return null
            if (metadata.has("@injected")) {
                val injected = metadata.getJSONObject("@injected")
                if (injected.has("extensions")) {
                    val extensions = injected.getJSONObject("extensions")
                    if (extensions.has("link-preview")) {
                        val linkPreviewJson = extensions.getJSONObject("link-preview")
                        if (linkPreviewJson.has("links")) {
                            val linksArray = linkPreviewJson.getJSONArray("links")
                            if (linksArray.length() > 0) {
                                val firstLink = linksArray.getJSONObject(0)
                                return LinkPreviewData(
                                    title = firstLink.optString("title", ""),
                                    description = firstLink.optString("description", ""),
                                    url = firstLink.optString("url", ""),
                                    imageUrl = firstLink.optString("image", null),
                                    favIconUrl = firstLink.optString("favicon", null)
                                )
                            }
                        }
                    }
                }
            }
            null
        } catch (e: Exception) {
            null
        }
    }

    private fun extractTranslatedText(message: TextMessage): String? {
        return try {
            message.metadata?.let { metadata ->
                if (metadata.has("translated_message")) {
                    val translated = metadata.getString("translated_message")
                    if (translated.isNotEmpty()) translated else null
                } else null
            }
        } catch (e: Exception) {
            null
        }
    }

    public fun setText(text: SpannableString) {
        // For direct SpannableString, use the fallback TextView
        markdownContentContainer.visibility = View.GONE
        messageTextView.visibility = View.VISIBLE
        messageTextView.setText(text, TextView.BufferType.SPANNABLE)
        // Set MentionMovementMethod for handling TagSpan clicks
        messageTextView.movementMethod = MentionMovementMethod.getInstance()
    }

    public fun setText(text: String) {
        // Plain string input carries no formatter spans — markdown only.
        renderMarkdown(text)
    }

    public fun setLinkPreview(
        title: String,
        description: String,
        url: String,
        bannerImage: String?,
        fabIcon: String?
    ) {
        headingTextView.text = title
        descriptionTextView.text = description
        linkTextView.text = url

        if (bannerImage.isNullOrEmpty()) {
            bannerPreviewImageView.visibility = View.GONE
            if (!fabIcon.isNullOrEmpty()) {
                fabIconImageView.visibility = View.VISIBLE
                Glide.with(context).load(fabIcon).into(fabIconImageView)
            } else {
                fabIconImageView.visibility = View.GONE
            }
        } else {
            fabIconImageView.visibility = View.GONE
            bannerPreviewImageView.visibility = View.VISIBLE
            Glide.with(context).load(bannerImage).into(bannerPreviewImageView)
        }
        adjustWidthForLinkPreview()
    }

    public fun setTranslatedText(text: String) {
        textTranslatedTextView.text = text
    }

    private fun resetWidth() {
        val layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        parentViewLayout.layoutParams = layoutParams
    }

    private fun adjustWidthForLinkPreview() {
        val layoutParams = LinearLayout.LayoutParams(dpToPx(240), ViewGroup.LayoutParams.WRAP_CONTENT)
        parentViewLayout.layoutParams = layoutParams
    }

    public fun getTextView(): TextView = messageTextView

    public fun setCompoundDrawable(
        @DrawableRes start: Int,
        @DrawableRes top: Int,
        @DrawableRes end: Int,
        @DrawableRes bottom: Int
    ) {
        TextViewCompat.setCompoundDrawablesRelativeWithIntrinsicBounds(
            messageTextView, start, top, end, bottom
        )
    }

    public fun setCompoundDrawableIconTint(@ColorInt color: Int) {
        TextViewCompat.setCompoundDrawableTintList(messageTextView, ColorStateList.valueOf(color))
    }

    /**
     * Sets the margins of the message text view, in dp.
     *
     * The horizontal values are direction-aware: `startMargin` is the left edge in
     * an LTR layout and the right edge in an RTL layout, `endMargin` the opposite.
     * Negative values are treated as 0.
     *
     * @param startMargin Start margin in dp
     * @param topMargin Top margin in dp
     * @param endMargin End margin in dp
     * @param bottomMargin Bottom margin in dp
     */
    public fun setTextViewMargin(startMargin: Int, topMargin: Int, endMargin: Int, bottomMargin: Int) {
        val layoutParams = messageTextView.layoutParams
        if (layoutParams is ViewGroup.MarginLayoutParams) {
            layoutParams.marginStart = if (startMargin > -1) dpToPx(startMargin) else 0
            layoutParams.topMargin = if (topMargin > -1) dpToPx(topMargin) else 0
            layoutParams.marginEnd = if (endMargin > -1) dpToPx(endMargin) else 0
            layoutParams.bottomMargin = if (bottomMargin > -1) dpToPx(bottomMargin) else 0
            messageTextView.layoutParams = layoutParams
        }
    }

    // ========================================
    // Getters (read from style object)
    // ========================================

    public fun getTextColor(): Int = style?.textColor ?: 0
    public fun getTextAppearance(): Int = style?.textAppearance ?: 0
    public fun getTextLinkColor(): Int = style?.textLinkColor ?: 0
    public fun getBubbleBackgroundColor(): Int = style?.backgroundColor ?: 0
    public fun getBubbleCornerRadius(): Float = style?.cornerRadius ?: 0f
    public fun getBubbleStrokeWidth(): Float = style?.strokeWidth ?: 0f
    public fun getBubbleStrokeColor(): Int = style?.strokeColor ?: 0
    public fun getBubbleBackgroundDrawable(): Drawable? = style?.backgroundDrawable
    public fun getTranslatedTextColor(): Int = style?.translatedTextColor ?: 0
    public fun getTranslatedTextAppearance(): Int = style?.translatedTextAppearance ?: 0
    public fun getSeparatorColor(): Int = style?.separatorColor ?: 0
    public fun getLinkPreviewTitleColor(): Int = style?.linkPreviewTitleColor ?: 0
    public fun getLinkPreviewTitleAppearance(): Int = style?.linkPreviewTitleAppearance ?: 0
    public fun getLinkPreviewDescriptionColor(): Int = style?.linkPreviewDescriptionColor ?: 0
    public fun getLinkPreviewDescriptionAppearance(): Int = style?.linkPreviewDescriptionAppearance ?: 0
    public fun getLinkPreviewLinkColor(): Int = style?.linkPreviewLinkColor ?: 0
    public fun getLinkPreviewLinkAppearance(): Int = style?.linkPreviewLinkAppearance ?: 0
    public fun getLinkPreviewBackgroundColor(): Int = style?.linkPreviewBackgroundColor ?: 0
    public fun getLinkPreviewBackgroundDrawable(): Drawable? = style?.linkPreviewBackgroundDrawable
    public fun getLinkPreviewStrokeColor(): Int = style?.linkPreviewStrokeColor ?: 0
    public fun getLinkPreviewStrokeWidth(): Float = style?.linkPreviewStrokeWidth ?: 0f
    public fun getLinkPreviewCornerRadius(): Float = style?.linkPreviewCornerRadius ?: 0f

    // ========================================
    // Setters (update style object + apply)
    // ========================================

    public fun setTextColor(@ColorInt color: Int) {
        style = style?.copy(textColor = color) ?: CometChatTextBubbleStyle(textColor = color)
        applyTextColor(color)
    }

    public fun setTextAppearance(@StyleRes appearance: Int) {
        style = style?.copy(textAppearance = appearance) ?: CometChatTextBubbleStyle(textAppearance = appearance)
        applyTextAppearance(appearance)
    }

    public fun setTextLinkColor(@ColorInt color: Int) {
        style = style?.copy(textLinkColor = color) ?: CometChatTextBubbleStyle(textLinkColor = color)
        applyTextLinkColor(color)
    }

    override fun setBackgroundColor(@ColorInt color: Int) {
        style = style?.copy(backgroundColor = color) ?: CometChatTextBubbleStyle(backgroundColor = color)
        applyBackgroundColor(color)
    }

    public fun setCornerRadius(@Dimension radius: Float) {
        style = style?.copy(cornerRadius = radius) ?: CometChatTextBubbleStyle(cornerRadius = radius)
        applyCornerRadius(radius)
    }

    public fun setBubbleStrokeWidth(@Dimension width: Float) {
        style = style?.copy(strokeWidth = width) ?: CometChatTextBubbleStyle(strokeWidth = width)
        applyStrokeWidth(width)
    }

    public fun setBubbleStrokeColor(@ColorInt color: Int) {
        style = style?.copy(strokeColor = color) ?: CometChatTextBubbleStyle(strokeColor = color)
        applyStrokeColor(color)
    }

    override fun setBackgroundDrawable(drawable: Drawable?) {
        // Guard against calls during parent constructor initialization when style is null
        if (style == null) {
            super.setBackgroundDrawable(drawable)
            return
        }
        style = style?.copy(backgroundDrawable = drawable)
        drawable?.let { applyBackgroundDrawable(it) }
    }

    public fun setTranslatedTextColor(@ColorInt color: Int) {
        style = style?.copy(translatedTextColor = color) ?: CometChatTextBubbleStyle(translatedTextColor = color)
        applyTranslatedTextColor(color)
    }

    public fun setTranslatedTextAppearance(@StyleRes appearance: Int) {
        style = style?.copy(translatedTextAppearance = appearance) ?: CometChatTextBubbleStyle(translatedTextAppearance = appearance)
        applyTranslatedTextAppearance(appearance)
    }

    public fun setSeparatorColor(@ColorInt color: Int) {
        style = style?.copy(separatorColor = color) ?: CometChatTextBubbleStyle(separatorColor = color)
        applySeparatorColor(color)
    }

    public fun setLinkPreviewTitleColor(@ColorInt color: Int) {
        style = style?.copy(linkPreviewTitleColor = color) ?: CometChatTextBubbleStyle(linkPreviewTitleColor = color)
        applyLinkPreviewTitleColor(color)
    }

    public fun setLinkPreviewTitleAppearance(@StyleRes appearance: Int) {
        style = style?.copy(linkPreviewTitleAppearance = appearance) ?: CometChatTextBubbleStyle(linkPreviewTitleAppearance = appearance)
        applyLinkPreviewTitleAppearance(appearance)
    }

    public fun setLinkPreviewDescriptionColor(@ColorInt color: Int) {
        style = style?.copy(linkPreviewDescriptionColor = color) ?: CometChatTextBubbleStyle(linkPreviewDescriptionColor = color)
        applyLinkPreviewDescriptionColor(color)
    }

    public fun setLinkPreviewDescriptionAppearance(@StyleRes appearance: Int) {
        style = style?.copy(linkPreviewDescriptionAppearance = appearance) ?: CometChatTextBubbleStyle(linkPreviewDescriptionAppearance = appearance)
        applyLinkPreviewDescriptionAppearance(appearance)
    }

    public fun setLinkPreviewLinkColor(@ColorInt color: Int) {
        style = style?.copy(linkPreviewLinkColor = color) ?: CometChatTextBubbleStyle(linkPreviewLinkColor = color)
        applyLinkPreviewLinkColor(color)
    }

    public fun setLinkPreviewLinkAppearance(@StyleRes appearance: Int) {
        style = style?.copy(linkPreviewLinkAppearance = appearance) ?: CometChatTextBubbleStyle(linkPreviewLinkAppearance = appearance)
        applyLinkPreviewLinkAppearance(appearance)
    }

    public fun setLinkPreviewBackgroundColor(@ColorInt color: Int) {
        style = style?.copy(linkPreviewBackgroundColor = color) ?: CometChatTextBubbleStyle(linkPreviewBackgroundColor = color)
        applyLinkPreviewBackgroundColor(color)
    }

    public fun setLinkPreviewBackgroundDrawable(drawable: Drawable?) {
        style = style?.copy(linkPreviewBackgroundDrawable = drawable) ?: CometChatTextBubbleStyle(linkPreviewBackgroundDrawable = drawable)
        drawable?.let { applyLinkPreviewBackgroundDrawable(it) }
    }

    public fun setLinkPreviewStrokeColor(@ColorInt color: Int) {
        style = style?.copy(linkPreviewStrokeColor = color) ?: CometChatTextBubbleStyle(linkPreviewStrokeColor = color)
        applyLinkPreviewStrokeColor(color)
    }

    public fun setLinkPreviewStrokeWidth(@Dimension width: Float) {
        style = style?.copy(linkPreviewStrokeWidth = width) ?: CometChatTextBubbleStyle(linkPreviewStrokeWidth = width)
        applyLinkPreviewStrokeWidth(width)
    }

    public fun setLinkPreviewCornerRadius(@Dimension radius: Float) {
        style = style?.copy(linkPreviewCornerRadius = radius) ?: CometChatTextBubbleStyle(linkPreviewCornerRadius = radius)
        applyLinkPreviewCornerRadius(radius)
    }

    // ========================================
    // Private Apply Methods
    // ========================================

    private fun applyTextColor(@ColorInt color: Int) {
        messageTextView.setTextColor(color)
    }

    private fun applyTextAppearance(@StyleRes appearance: Int) {
        if (appearance != 0) {
            messageTextView.setTextAppearance(appearance)
        }
    }

    private fun applyTextLinkColor(@ColorInt color: Int) {
        messageTextView.setLinkTextColor(color)
    }

    private fun applyBackgroundColor(@ColorInt color: Int) {
        setCardBackgroundColor(color)
    }

    private fun applyCornerRadius(@Dimension radius: Float) {
        setCornerRadiusCompat(radius)
    }

    private fun applyStrokeWidth(@Dimension width: Float) {
        strokeWidth = width.toInt()
    }

    private fun applyStrokeColor(@ColorInt color: Int) {
        strokeColor = color
    }

    private fun applyBackgroundDrawable(drawable: Drawable) {
        super.setBackgroundDrawable(drawable)
    }

    /**
     * The "Edited" label is coloured with `translatedTextColor`, whose outgoing default is white —
     * invisible once a developer gives the bubble a light background and a dark `textColor`. When
     * `translatedTextColor` is still the side's default but `textColor` was changed, the label
     * follows the text colour (dimmed). An explicitly set `translatedTextColor` always wins.
     */
    private fun applyEditedLabelColor(alignment: UIKitConstants.MessageBubbleAlignment) {
        val current = style ?: return
        if (current.textColor == 0) return
        // The kit's own side defaults, not the theme-resolved ones: an app theme that customises
        // the text bubble (the XML route) would otherwise count as "the default".
        val defaultsRes = if (alignment == UIKitConstants.MessageBubbleAlignment.RIGHT) {
            R.style.CometChatOutgoingTextBubbleStyle
        } else {
            R.style.CometChatIncomingTextMessageBubbleStyle
        }
        val defaults = CometChatTextBubbleStyle.fromTypedArray(
            context, context.obtainStyledAttributes(defaultsRes, R.styleable.CometChatTextBubble)
        )
        editedTextView.setTextColor(resolveEditedLabelColor(current, defaults))
    }

    private fun applyTranslatedTextColor(@ColorInt color: Int) {
        translateTextView.setTextColor(color)
        textTranslatedTextView.setTextColor(color)
        editedTextView.setTextColor(color)
    }

    private fun applyTranslatedTextAppearance(@StyleRes appearance: Int) {
        if (appearance != 0) {
            translateTextView.setTextAppearance(appearance)
        }
    }

    private fun applySeparatorColor(@ColorInt color: Int) {
        separator.setBackgroundColor(color)
    }

    private fun applyLinkPreviewTitleColor(@ColorInt color: Int) {
        headingTextView.setTextColor(color)
    }

    private fun applyLinkPreviewTitleAppearance(@StyleRes appearance: Int) {
        if (appearance != 0) {
            headingTextView.setTextAppearance(appearance)
        }
    }

    private fun applyLinkPreviewDescriptionColor(@ColorInt color: Int) {
        descriptionTextView.setTextColor(color)
    }

    private fun applyLinkPreviewDescriptionAppearance(@StyleRes appearance: Int) {
        if (appearance != 0) {
            descriptionTextView.setTextAppearance(appearance)
        }
    }

    private fun applyLinkPreviewLinkColor(@ColorInt color: Int) {
        linkTextView.setTextColor(color)
    }

    private fun applyLinkPreviewLinkAppearance(@StyleRes appearance: Int) {
        if (appearance != 0) {
            linkTextView.setTextAppearance(appearance)
        }
    }

    private fun applyLinkPreviewBackgroundColor(@ColorInt color: Int) {
        linkMessageContainerCard.setCardBackgroundColor(color)
    }

    private fun applyLinkPreviewBackgroundDrawable(drawable: Drawable) {
        linkMessageContainerCard.background = drawable
    }

    private fun applyLinkPreviewStrokeColor(@ColorInt color: Int) {
        linkMessageContainerCard.strokeColor = color
    }

    private fun applyLinkPreviewStrokeWidth(@Dimension width: Float) {
        linkMessageContainerCard.strokeWidth = width.toInt()
    }

    private fun applyLinkPreviewCornerRadius(@Dimension radius: Float) {
        linkMessageContainerCard.setCornerRadiusCompat(radius)
    }

    public companion object {
        private val TAG = CometChatTextBubble::class.java.simpleName
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        // Parents exist now, so the nearest enclosing kit component can be found.
        cometChatLayoutDirectionDelegate.apply()
    }

    /**
     * Sets this component's layout direction.
     *
     * `null` or [CometChatLayoutDirection.AUTO] means inherit: the nearest enclosing kit
     * component, else the global [com.cometchat.uikit.core.UIKitSettings] direction, else the
     * app. [CometChatLayoutDirection.LTR] / [CometChatLayoutDirection.RTL] force this component
     * and everything inside it. Also available as `app:cometchatLayoutDirection="ltr|rtl"`.
     */
    public fun setCometChatLayoutDirection(direction: CometChatLayoutDirection?) {
        cometChatLayoutDirectionDelegate.set(direction)
    }

    /** This component's own layout direction setting, or `null` when it inherits. */
    public fun getCometChatLayoutDirection(): CometChatLayoutDirection? = cometChatLayoutDirectionDelegate.own
}

/** See [CometChatTextBubble]'s "Edited" label: follows a customised text colour unless set explicitly. */
@ColorInt
internal fun resolveEditedLabelColor(style: CometChatTextBubbleStyle, defaults: CometChatTextBubbleStyle): Int =
    if (style.translatedTextColor == defaults.translatedTextColor && style.textColor != defaults.textColor) {
        androidx.core.graphics.ColorUtils.setAlphaComponent(style.textColor, 178)
    } else if (style.translatedTextColor != 0) {
        style.translatedTextColor
    } else {
        defaults.translatedTextColor
    }
