package com.cometchat.uikit.kotlin.presentation.messagelist

import com.cometchat.uikit.kotlin.shared.layoutdirection.copyLayoutDirectionFrom
import com.cometchat.uikit.kotlin.shared.layoutdirection.isRtl
import android.app.Activity
import com.cometchat.uikit.kotlin.shared.resources.utils.setCornerRadiusCompat
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Shader
import android.os.Build
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.annotation.Dimension
import androidx.annotation.DrawableRes
import androidx.annotation.StyleRes
import androidx.annotation.VisibleForTesting
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cometchat.chat.models.BaseMessage
import com.cometchat.uikit.core.CometChatUIKit
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.utils.MessageOptionsPaginator
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.BubbleStyles
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.CometChatMessageBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.CometChatMessageBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.popupmenu.CometChatPopupMenu
import com.cometchat.uikit.kotlin.presentation.shared.popupmenu.CometChatPopupMenuStyle
import com.cometchat.uikit.kotlin.shared.formatters.CometChatTextFormatter
import com.cometchat.uikit.kotlin.shared.resources.utils.Utils
import com.cometchat.uikit.kotlin.theme.CometChatTheme
import com.google.android.material.card.MaterialCardView
import kotlin.math.ceil

/**
 * Type alias reusing the existing MenuItem from CometChatPopupMenu.
 */
public typealias MenuItem = CometChatPopupMenu.MenuItem

/**
 * Callback interface for menu item clicks.
 */
public fun interface OnMenuItemClickListener {
    public fun onMenuItemClick(id: String, item: String)
}

/**
 * Callback interface for reaction clicks.
 */
public fun interface ReactionClickListener {
    public fun onReactionClick(baseMessage: BaseMessage, reaction: String)
}

/**
 * Callback interface for emoji picker clicks.
 */
public fun interface EmojiPickerClickListener {
    public fun onEmojiPickerClick()
}

/**
 * CometChatMessagePopupMenu manages a PopupWindow and a blur overlay ImageView
 * added to the WindowManager. It displays a full-screen popup with a blurred
 * background, a read-only message preview, quick reactions bar, and scrollable
 * option list when a user long-presses a message bubble.
 *
 * This is NOT a View subclass — it is a plain Kotlin class.
 */
public class CometChatMessagePopupMenu(
    private val context: android.content.Context,
    @StyleRes private val style: Int = 0
) {
    public companion object {
        private val TAG = CometChatMessagePopupMenu::class.java.simpleName
        public val DEFAULT_REACTIONS: List<String> = listOf("😍", "👍🏻", "🔥", "😊", "❤️")
    }

    // PopupWindow and blur overlay
    private var popupWindow: PopupWindow? = null
    private var blurIv: ImageView? = null
    private var currentMessage: BaseMessage? = null

    // Style attributes
    @Dimension private var elevation: Int = 0
    @Dimension private var cornerRadius: Int = 0
    @ColorInt private var backgroundColor: Int = 0
    @ColorInt private var textColor: Int = 0
    @StyleRes private var textAppearance: Int = 0
    @ColorInt private var strokeColor: Int = 0
    @Dimension private var strokeWidth: Int = 0
    @ColorInt private var startIconTint: Int = 0
    @ColorInt private var endIconTint: Int = 0

    // Configuration
    @DrawableRes private var addReactionIcon: Int = 0
    private var onMenuItemClickListener: OnMenuItemClickListener? = null
    private var messageAlignment: UIKitConstants.MessageListAlignment = UIKitConstants.MessageListAlignment.STANDARD
    private var menuItems: List<MenuItem> = emptyList()
    private var textFormatters: List<CometChatTextFormatter> = emptyList()
    private var quickReactions: List<String> = DEFAULT_REACTIONS
    private var reactionClickListener: ReactionClickListener? = null
    private var emojiPickerClickListener: EmojiPickerClickListener? = null
    private var quickReactionsVisibility: Int = View.VISIBLE
    private var receiptsVisibility: Int = View.VISIBLE

    // Bubble styling of the message list, re-applied to every preview bubble
    private var incomingBubbleStyle: CometChatMessageBubbleStyle? = null
    private var outgoingBubbleStyle: CometChatMessageBubbleStyle? = null
    private var bubbleStyles: BubbleStyles = BubbleStyles()

    // Row settings the preview bubble must share; null leaves the bubble's own default untouched
    private var previewEnableMultipleAttachments: Boolean? = null
    private var previewReactionVisibility: Int? = null

    init {
        applyBaseStyle()
    }

    /** Resets the options card to the style the menu was created with, or to the theme's when there is none. */
    private fun applyBaseStyle() {
        applyDefaultStyle()
        if (style != 0) {
            setStyle(style)
        } else {
            // Resolve style from theme attribute
            val themeArray = context.theme.obtainStyledAttributes(intArrayOf(R.attr.cometchatPopupMenuStyle))
            val themeStyle = themeArray.getResourceId(0, 0)
            themeArray.recycle()
            if (themeStyle != 0) {
                setStyle(themeStyle)
            }
        }
    }

    private fun applyDefaultStyle() {
        elevation = 0
        strokeWidth = 0
        textAppearance = 0
        backgroundColor = CometChatTheme.getBackgroundColor1(context)
        textColor = CometChatTheme.getTextColorPrimary(context)
        startIconTint = CometChatTheme.getIconTintSecondary(context)
        endIconTint = CometChatTheme.getIconTintSecondary(context)
        strokeColor = CometChatTheme.getStrokeColorLight(context)
        // Default corner radius = 16dp (cometchat_radius_4)
        cornerRadius = Utils.convertDpToPx(context, 16)
    }

    /**
     * Applies style attributes from a style resource.
     */
    public fun setStyle(@StyleRes style: Int) {
        if (style == 0) return
        val typedArray = context.theme.obtainStyledAttributes(style, R.styleable.CometChatPopupMenu)
        try {
            elevation = typedArray.getDimensionPixelSize(
                R.styleable.CometChatPopupMenu_cometchatPopupMenuElevation, elevation
            )
            cornerRadius = typedArray.getDimensionPixelSize(
                R.styleable.CometChatPopupMenu_cometchatPopupMenuCornerRadius, cornerRadius
            )
            backgroundColor = typedArray.getColor(
                R.styleable.CometChatPopupMenu_cometchatPopupMenuBackgroundColor, backgroundColor
            )
            textColor = typedArray.getColor(
                R.styleable.CometChatPopupMenu_cometchatPopupMenuItemTextColor, textColor
            )
            textAppearance = typedArray.getResourceId(
                R.styleable.CometChatPopupMenu_cometchatPopupMenuItemTextAppearance, textAppearance
            )
            strokeColor = typedArray.getColor(
                R.styleable.CometChatPopupMenu_cometchatPopupMenuStrokeColor, strokeColor
            )
            strokeWidth = typedArray.getDimensionPixelSize(
                R.styleable.CometChatPopupMenu_cometchatPopupMenuStrokeWidth, strokeWidth
            )
            startIconTint = typedArray.getColor(
                R.styleable.CometChatPopupMenu_cometchatPopupMenuItemStartIconTint, startIconTint
            )
            endIconTint = typedArray.getColor(
                R.styleable.CometChatPopupMenu_cometchatPopupMenuItemEndIconTint, endIconTint
            )
        } finally {
            typedArray.recycle()
        }
    }

    /**
     * Replaces the options card's style with [style]. Fields left at zero use the base style's values, and
     * null uses the base style for all of them; nothing is kept from a style set earlier.
     */
    internal fun setStyle(style: CometChatPopupMenuStyle?) {
        applyBaseStyle()
        if (style == null) return
        if (style.elevation != 0) elevation = style.elevation
        if (style.cornerRadius != 0) cornerRadius = style.cornerRadius
        if (style.backgroundColor != 0) backgroundColor = style.backgroundColor
        if (style.itemTextColor != 0) textColor = style.itemTextColor
        if (style.itemTextAppearance != 0) textAppearance = style.itemTextAppearance
        if (style.strokeColor != 0) strokeColor = style.strokeColor
        if (style.strokeWidth != 0) strokeWidth = style.strokeWidth
        if (style.itemStartIconTint != 0) startIconTint = style.itemStartIconTint
        if (style.itemEndIconTint != 0) endIconTint = style.itemEndIconTint
    }

    /** The options card style currently in effect. */
    @VisibleForTesting
    internal fun menuStyleSnapshot(): CometChatPopupMenuStyle = CometChatPopupMenuStyle(
        elevation = elevation,
        cornerRadius = cornerRadius,
        backgroundColor = backgroundColor,
        itemTextColor = textColor,
        itemTextAppearance = textAppearance,
        strokeColor = strokeColor,
        strokeWidth = strokeWidth,
        itemStartIconTint = startIconTint,
        itemEndIconTint = endIconTint
    )

    /**
     * Stores the message list's bubble styling. [configureMessagePreview] applies it to every
     * preview bubble before the message is bound, so the preview renders like its list row.
     */
    internal fun setBubbleStyling(
        incoming: CometChatMessageBubbleStyle?,
        outgoing: CometChatMessageBubbleStyle?,
        bubbleStyles: BubbleStyles
    ) {
        this.incomingBubbleStyle = incoming
        this.outgoingBubbleStyle = outgoing
        this.bubbleStyles = bubbleStyles
    }

    /**
     * Stores the message list's row settings, which [configureMessagePreview] applies to every
     * preview bubble before the message is bound: the multi-attachment flag (grid vs single media
     * bubble) and the reaction visibility.
     */
    internal fun setPreviewRowSettings(enableMultipleAttachments: Boolean, reactionVisibility: Int) {
        this.previewEnableMultipleAttachments = enableMultipleAttachments
        this.previewReactionVisibility = reactionVisibility
    }

    public fun setAddReactionIcon(@DrawableRes icon: Int) {
        this.addReactionIcon = icon
    }

    public fun setOnMenuItemClickListener(listener: OnMenuItemClickListener?) {
        this.onMenuItemClickListener = listener
    }

    public fun setMessageAlignment(alignment: UIKitConstants.MessageListAlignment) {
        this.messageAlignment = alignment
    }

    public fun setMenuItems(items: List<MenuItem>) {
        this.menuItems = items
    }

    /**
     * Stores message templates for future use. The message bubble in the popup
     * preview gets its templates from the adapter during normal rendering.
     */
    public fun setMessageTemplates(templates: List<Any>) {
        // Templates are stored for potential future use but not directly
        // applied to the bubble preview since CometChatMessageBubble
        // doesn't expose a setMessageTemplates method.
    }

    public fun setTextFormatters(formatters: List<CometChatTextFormatter>) {
        this.textFormatters = formatters
    }

    public fun setQuickReactions(reactions: List<String>) {
        this.quickReactions = reactions.ifEmpty { DEFAULT_REACTIONS }
    }

    public fun setReactionClickListener(listener: ReactionClickListener?) {
        this.reactionClickListener = listener
    }

    public fun setEmojiPickerClickListener(listener: EmojiPickerClickListener?) {
        this.emojiPickerClickListener = listener
    }

    public fun setQuickReactionsVisibility(visibility: Int) {
        this.quickReactionsVisibility = visibility
    }

    public fun setReceiptsVisibility(visibility: Int) {
        this.receiptsVisibility = visibility
    }

    public fun getReceiptsVisibility(): Int = receiptsVisibility

    /**
     * Shows the popup menu anchored to the given view.
     *
     * @param anchorView The message bubble content view used as positional reference
     * @param parentView The parent view (typically CometChatMessageList)
     * @param baseMessage The message to show options for
     */
    public fun show(anchorView: View, parentView: View, baseMessage: BaseMessage) {
        val activity = Utils.getActivity(context) ?: return
        if (!isActivityUsable(activity)) return

        currentMessage = baseMessage

        // 1. Inflate layout
        val popupView = LayoutInflater.from(context)
            .inflate(R.layout.cometchat_message_list_popup, null)

        val reactionCard = popupView.findViewById<MaterialCardView>(R.id.reaction_card)
        val viewReactions = popupView.findViewById<LinearLayout>(R.id.view_reactions)
        val messagePreview = popupView.findViewById<CometChatMessageBubble>(R.id.message_preview)
        val menuParent = popupView.findViewById<MaterialCardView>(R.id.menu_parent)
        val recyclerView = popupView.findViewById<RecyclerView>(R.id.recycler_view)

        // 2. Determine alignment
        val isLeft = determineIsLeftAligned(baseMessage)

        // Apply alignment to reaction_card and menu_parent
        applyAlignment(reactionCard, isLeft)
        applyAlignment(menuParent, isLeft)

        // 3. Configure message preview (read-only mode)
        configureMessagePreview(messagePreview, baseMessage)

        // 4. Configure quick reactions
        if (quickReactionsVisibility == View.VISIBLE) {
            configureQuickReactions(reactionCard, viewReactions, baseMessage, isLeft)
        } else {
            // 5. Hide reaction card when visibility is GONE
            reactionCard.visibility = View.GONE
        }

        // 6. Style menu card
        menuParent.cardElevation = elevation.toFloat()
        menuParent.setCornerRadiusCompat(cornerRadius.toFloat())
        menuParent.setCardBackgroundColor(backgroundColor)
        menuParent.strokeColor = strokeColor
        menuParent.strokeWidth = strokeWidth

        // 7. Set up RecyclerView with a paginated adapter.
        // When options exceed the visible cap, page one shows the first MAX_VISIBLE_OPTIONS plus a
        // "More" row; tapping it swipes to the remaining options plus a "Back" row. "More"/"Back"
        // are navigation rows only — they never invoke a menu-item click or dismiss.
        recyclerView.layoutManager = LinearLayoutManager(context)
        setupPaginatedOptions(recyclerView)

        // 8. Create PopupWindow
        popupWindow = PopupWindow(
            popupView,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        ).apply {
            isOutsideTouchable = true
            this.elevation = this@CometChatMessagePopupMenu.elevation.toFloat()
            animationStyle = R.style.CometChatPopupMenuAnimation
        }

        // 9. Position popup
        val location = IntArray(2)
        anchorView.getLocationOnScreen(location)

        val yOffset = if ((location[1] - 1000) > 550) {
            location[1] - 1000
        } else {
            maxOf(maxOf(-(location[1] - 500), location[1] - 500), 300)
        }

        // 10. Blur background
        dimBackground(activity)

        popupWindow?.copyLayoutDirectionFrom(anchorView)
        popupWindow?.showAtLocation(
            anchorView,
            Gravity.TOP or Gravity.CENTER,
            0,
            yOffset
        )

        // 11. Dismiss handler
        popupWindow?.setOnDismissListener {
            removeDimBackground(activity)
        }

        // 12. Touch outside to dismiss
        popupView.setOnTouchListener { _, _ ->
            dismiss()
            true
        }
    }

    /**
     * Binds the resolved [menuItems] into [recyclerView], paginating them when they exceed
     * [MessageOptionsPaginator.MAX_VISIBLE_OPTIONS]: page one shows the first five options plus
     * a "More" row, and tapping it swipes to the remaining options plus a "Back" row. The
     * synthetic "More"/"Back" rows only drive page navigation — they never invoke the menu-item
     * click callback and never dismiss the popup.
     */
    private fun setupPaginatedOptions(recyclerView: RecyclerView) {
        val pages = MessageOptionsPaginator.paginate(menuItems.size)

        val moreDrawable = ResourcesCompat.getDrawable(
            context.resources, R.drawable.cometchat_ic_arrow_forward, context.theme
        )
        val backDrawable = ResourcesCompat.getDrawable(
            context.resources, R.drawable.cometchat_ic_back, context.theme
        )
        val moreLabel = context.getString(R.string.cometchat_message_option_more)
        val backLabel = context.getString(R.string.cometchat_message_option_back)

        val moreItem = MenuItem(
            id = MessageOptionsPaginator.MORE_ID,
            name = moreLabel,
            startIcon = moreDrawable,
            startIconTint = startIconTint
        )
        val backItem = MenuItem(
            id = MessageOptionsPaginator.BACK_ID,
            name = backLabel,
            startIcon = backDrawable,
            startIconTint = startIconTint
        )

        fun buildPageItems(pageIndex: Int): List<MenuItem> =
            pages[pageIndex].map { slot ->
                when (slot) {
                    is MessageOptionsPaginator.Slot.Item -> menuItems[slot.index]
                    MessageOptionsPaginator.Slot.More -> moreItem
                    MessageOptionsPaginator.Slot.Back -> backItem
                }
            }

        // Pin the RecyclerView to the widest row across the full option set so the popup width
        // stays constant between pages instead of shrinking to each page's own content.
        val allItems = if (pages.size > 1) menuItems + moreItem + backItem else menuItems
        recyclerView.layoutParams = recyclerView.layoutParams.apply {
            width = measureWidestRowWidth(allItems)
        }

        // Draw a divider above the "More" row to separate it from the real options.
        addMoreDividerDecoration(recyclerView)

        fun bindPage(pageIndex: Int, forward: Boolean, animate: Boolean) {
            val pageItems = buildPageItems(pageIndex)
            val adapter = MessagePopupMenuAdapter(context, pageItems) { id, name ->
                when (id) {
                    MessageOptionsPaginator.MORE_ID ->
                        bindPage(pageIndex + 1, forward = true, animate = true)

                    MessageOptionsPaginator.BACK_ID ->
                        bindPage(pageIndex - 1, forward = false, animate = true)

                    else -> {
                        pageItems.find { it.id == id }?.onClick?.invoke()
                        onMenuItemClickListener?.onMenuItemClick(id, name)
                    }
                }
            }
            adapter.setTextColor(textColor)
            adapter.setTextAppearance(textAppearance)
            adapter.setStartIconTint(startIconTint)
            adapter.setEndIconTint(endIconTint)
            recyclerView.adapter = adapter

            // Swipe the new page into view (skipped on the initial bind).
            if (animate) {
                recyclerView.post {
                    val width = recyclerView.width.toFloat()
                    if (width <= 0f) return@post
                    recyclerView.translationX = pageEntryOffset(forward, recyclerView.isRtl, width)
                    recyclerView.animate()
                        .translationX(0f)
                        .setDuration(200L)
                        .start()
                }
            }
        }

        bindPage(0, forward = true, animate = false)
    }

    /**
     * Adds a [RecyclerView.ItemDecoration] that reserves space and draws a divider line directly
     * above the "More" row, separating it from the real options. The decoration re-evaluates the
     * current adapter each frame, so it correctly hides itself on pages without a "More" row.
     */
    private fun addMoreDividerDecoration(recyclerView: RecyclerView) {
        val dividerHeight = maxOf(strokeWidth, Utils.convertDpToPx(context, 1))
        val dividerPaint = android.graphics.Paint().apply {
            color = strokeColor
            style = android.graphics.Paint.Style.FILL
        }

        recyclerView.addItemDecoration(object : RecyclerView.ItemDecoration() {
            override fun getItemOffsets(
                outRect: android.graphics.Rect,
                view: View,
                parent: RecyclerView,
                state: RecyclerView.State
            ) {
                val adapter = parent.adapter as? MessagePopupMenuAdapter ?: return
                val position = parent.getChildAdapterPosition(view)
                if (position != RecyclerView.NO_POSITION
                    && adapter.itemIdAt(position) == MessageOptionsPaginator.MORE_ID
                ) {
                    outRect.top = dividerHeight
                }
            }

            override fun onDraw(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
                val adapter = parent.adapter as? MessagePopupMenuAdapter ?: return
                for (i in 0 until parent.childCount) {
                    val child = parent.getChildAt(i)
                    val position = parent.getChildAdapterPosition(child)
                    if (position != RecyclerView.NO_POSITION
                        && adapter.itemIdAt(position) == MessageOptionsPaginator.MORE_ID
                    ) {
                        val bottom = child.top.toFloat()
                        val top = bottom - dividerHeight
                        c.drawRect(
                            child.left.toFloat(), top, child.right.toFloat(), bottom, dividerPaint
                        )
                    }
                }
            }
        })
    }

    /**
     * Measures the widest option row (icon + label + padding) across [items] so every page can be
     * pinned to a single width. Uses the styled title paint to match the rendered rows; never
     * returns less than the row's minimum width.
     */
    private fun measureWidestRowWidth(items: List<MenuItem>): Int {
        val res = context.resources
        val minWidth = res.getDimensionPixelSize(R.dimen.cometchat_128dp)
        if (items.isEmpty()) return minWidth

        val rowView = LayoutInflater.from(context)
            .inflate(R.layout.cometchat_popup_menu_row, null)
        val title = rowView.findViewById<TextView>(R.id.menu_item)
        if (textAppearance != 0) title.setTextAppearance(textAppearance)

        val iconSize = res.getDimensionPixelSize(R.dimen.cometchat_24dp)
        val iconMargin = res.getDimensionPixelSize(R.dimen.cometchat_margin_2)
        val horizontalPadding = res.getDimensionPixelSize(R.dimen.cometchat_padding_4) * 2

        var maxWidth = minWidth
        for (item in items) {
            var rowWidth = horizontalPadding + ceil(title.paint.measureText(item.name)).toInt()
            if (item.startIcon != null) rowWidth += iconSize + iconMargin
            if (item.endIcon != null) rowWidth += iconSize + iconMargin
            if (rowWidth > maxWidth) maxWidth = rowWidth
        }
        return maxWidth
    }

    /**
     * Determines whether the popup content should be left-aligned.
     * Extracted as a companion-accessible function for testability.
     */
    internal fun determineIsLeftAligned(baseMessage: BaseMessage): Boolean {
        val loggedInUser = CometChatUIKit.getLoggedInUser()
        return baseMessage.sender?.uid != loggedInUser?.uid
            || messageAlignment == UIKitConstants.MessageListAlignment.LEFT_ALIGNED
    }

    private fun applyAlignment(view: View, isLeft: Boolean) {
        val params = view.layoutParams
        if (params is RelativeLayout.LayoutParams) {
            if (isLeft) {
                params.removeRule(RelativeLayout.ALIGN_PARENT_END)
                params.addRule(RelativeLayout.ALIGN_PARENT_START)
            } else {
                params.removeRule(RelativeLayout.ALIGN_PARENT_START)
                params.addRule(RelativeLayout.ALIGN_PARENT_END)
            }
            view.layoutParams = params
        }
    }

    @VisibleForTesting
    internal fun configureMessagePreview(
        messagePreview: CometChatMessageBubble,
        baseMessage: BaseMessage
    ) {
        messagePreview.setTextFormatters(textFormatters)
        messagePreview.setAvatarVisibility(View.GONE)

        // Same styles the list row gets; must be set before setMessage binds the content
        messagePreview.setBubbleStyles(bubbleStyles)
        messagePreview.setIncomingMessageBubbleStyleObject(incomingBubbleStyle)
        messagePreview.setOutgoingMessageBubbleStyleObject(outgoingBubbleStyle)
        previewEnableMultipleAttachments?.let { messagePreview.setEnableMultipleAttachments(it) }
        previewReactionVisibility?.let { messagePreview.setReactionVisibility(it) }

        // Determine alignment for the bubble
        val loggedInUser = CometChatUIKit.getLoggedInUser()
        val bubbleAlignment = if (baseMessage.sender?.uid == loggedInUser?.uid) {
            UIKitConstants.MessageBubbleAlignment.RIGHT
        } else {
            UIKitConstants.MessageBubbleAlignment.LEFT
        }
        messagePreview.setMessage(baseMessage, bubbleAlignment)

        // Set margins to 0
        messagePreview.setMessagePadding(0, 0, 0, 0)

        // Transparent background
        messagePreview.setCardBackgroundColor(Color.TRANSPARENT)

        // Hide reply count bar
        messagePreview.setThreadViewVisibility(View.GONE)

        // Max height 350dp — constrain via layout params
        val maxHeightPx = Utils.convertDpToPx(context, 350)
        messagePreview.post {
            if (messagePreview.height > maxHeightPx) {
                val lp = messagePreview.layoutParams
                lp.height = maxHeightPx
                messagePreview.layoutParams = lp
            }
        }

        // Receipts visibility
        messagePreview.setReceiptsVisibility(receiptsVisibility)
    }

    private fun configureQuickReactions(
        reactionCard: MaterialCardView,
        viewReactions: LinearLayout,
        baseMessage: BaseMessage,
        isLeft: Boolean
    ) {
        val effectiveReactions = quickReactions.ifEmpty { DEFAULT_REACTIONS }
        val radiusMax = context.resources.getDimension(R.dimen.cometchat_radius_max)
        val margin = context.resources.getDimensionPixelSize(R.dimen.cometchat_margin)
        val emojiTextColor = CometChatTheme.getTextColorPrimary(context)

        // Add emoji chips with initial hidden state for staggered animation
        effectiveReactions.forEachIndexed { index, emoji ->
            val chipView = LayoutInflater.from(context)
                .inflate(R.layout.cometchat_quick_reaction_view, viewReactions, false)
            val chipCard = chipView.findViewById<MaterialCardView>(R.id.card_reaction_chip)
            val tvReaction = chipView.findViewById<TextView>(R.id.tv_reaction)

            // Reset card to remove default elevation/shadow
            Utils.initMaterialCard(chipCard)
            chipCard.setCornerRadiusCompat(radiusMax)
            chipCard.setCardBackgroundColor(CometChatTheme.getBackgroundColor1(context))

            tvReaction.text = emoji
            tvReaction.setTextColor(emojiTextColor)

            val layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            layoutParams.marginEnd = margin
            layoutParams.marginStart = if (index == 0) 0 else margin
            chipView.layoutParams = layoutParams

            // Initial state: hidden for staggered animation
            chipView.alpha = 0f
            chipView.scaleX = 0.6f
            chipView.scaleY = 0.6f
            chipView.translationY = 20f

            chipView.setOnClickListener {
                reactionClickListener?.onReactionClick(baseMessage, emoji)
            }

            viewReactions.addView(chipView)

            // Staggered per-chip animation
            chipView.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .setDuration(200)
                .setStartDelay(index * 40L)
                .start()
        }

        // Add "add reaction" icon chip
        val addReactionView = LayoutInflater.from(context)
            .inflate(R.layout.cometchat_quick_reaction_view, viewReactions, false)
        val addReactionCard = addReactionView.findViewById<MaterialCardView>(R.id.card_reaction_chip)
        val tvAddReaction = addReactionView.findViewById<TextView>(R.id.tv_reaction)

        // Reset card to remove default elevation/shadow
        Utils.initMaterialCard(addReactionCard)
        addReactionCard.setCornerRadiusCompat(radiusMax)
        addReactionCard.setCardBackgroundColor(CometChatTheme.getBackgroundColor1(context))

        val iconRes = if (addReactionIcon != 0) addReactionIcon else R.drawable.cometchat_add_reaction
        tvAddReaction.background = ResourcesCompat.getDrawable(context.resources, iconRes, context.theme)
        tvAddReaction.text = ""

        val addLayoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        addLayoutParams.marginStart = margin
        addLayoutParams.marginEnd = 0
        addReactionView.layoutParams = addLayoutParams

        // Initial state for add reaction chip
        addReactionView.alpha = 0f
        addReactionView.scaleX = 0.6f
        addReactionView.scaleY = 0.6f
        addReactionView.translationY = 20f

        addReactionView.setOnClickListener {
            emojiPickerClickListener?.onEmojiPickerClick()
        }

        viewReactions.addView(addReactionView)

        // Animate add reaction chip last in the stagger sequence
        addReactionView.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .translationY(0f)
            .setDuration(200)
            .setStartDelay(effectiveReactions.size * 40L)
            .start()
    }

    // ========================================
    // Blur Overlay (Task 3.3)
    // ========================================

    private fun dimBackground(activity: Activity) {
        if (blurIv != null) return
        if (!isActivityUsable(activity)) return

        try {
            blurIv = ImageView(activity)
            val bitmap = captureScreen(activity)

            if (bitmap != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    // API 31+: Use RenderEffect
                    blurIv?.setImageBitmap(bitmap)
                    blurIv?.setRenderEffect(
                        android.graphics.RenderEffect.createBlurEffect(
                            70f, 70f, Shader.TileMode.CLAMP
                        )
                    )
                } else {
                    // Pre-API 31: Use RenderScript blur fallback
                    val blurredBitmap = applyRenderScriptBlur(activity, bitmap)
                    blurIv?.setImageBitmap(blurredBitmap ?: bitmap)
                    blurIv?.alpha = 1f
                }
            } else {
                // Fallback: semi-transparent overlay
                blurIv?.setBackgroundColor(Color.argb(180, 0, 0, 0))
            }

            blurIv?.scaleType = ImageView.ScaleType.FIT_XY

            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_PANEL,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
            )
            params.gravity = Gravity.CENTER

            activity.windowManager.addView(blurIv, params)
        } catch (e: Exception) {
            // If anything goes wrong, clean up
            blurIv = null
        }
    }

    private fun removeDimBackground(activity: Activity?) {
        if (blurIv == null || activity == null) return
        if (!isActivityUsable(activity)) {
            blurIv = null
            return
        }
        try {
            activity.windowManager.removeView(blurIv)
        } catch (_: Exception) {
            // View may already be removed
        }
        blurIv = null
    }

    /**
     * Captures the current screen content as a Bitmap.
     */
    private fun captureScreen(activity: Activity): Bitmap? {
        return try {
            val decorView = activity.window.decorView
            val width = decorView.width
            val height = decorView.height
            if (width <= 0 || height <= 0) return null

            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            decorView.draw(canvas)
            bitmap
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Applies a blur effect to a bitmap using RenderScript (for API < 31).
     */
    @Suppress("DEPRECATION")
    private fun applyRenderScriptBlur(context: android.content.Context, bitmap: Bitmap): Bitmap? {
        return try {
            val rs = android.renderscript.RenderScript.create(context)
            val input = android.renderscript.Allocation.createFromBitmap(rs, bitmap)
            val output = android.renderscript.Allocation.createTyped(rs, input.type)
            val script = android.renderscript.ScriptIntrinsicBlur.create(
                rs, android.renderscript.Element.U8_4(rs)
            )
            // RenderScript max blur radius is 25f
            script.setRadius(25f)
            script.setInput(input)
            script.forEach(output)
            output.copyTo(bitmap)
            rs.destroy()
            bitmap
        } catch (e: Exception) {
            null
        }
    }

    // ========================================
    // Dismiss (Task 3.4)
    // ========================================

    /**
     * Dismisses the popup and removes the blur overlay.
     */
    public fun dismiss() {
        try {
            popupWindow?.let {
                if (it.isShowing) {
                    it.dismiss()
                }
            }
        } catch (_: Exception) {
            // Guard against window already dismissed
        }

        val activity = Utils.getActivity(context)
        removeDimBackground(activity)
        popupWindow = null
        currentMessage = null
    }

    /**
     * Returns the message currently displayed in the popup, if any.
     */
    public fun getCurrentMessage(): BaseMessage? = currentMessage

    /**
     * Checks if an activity is usable (not null, not finishing, not destroyed).
     */
    private fun isActivityUsable(activity: Activity?): Boolean {
        if (activity == null) return false
        if (activity.isFinishing) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && activity.isDestroyed) return false
        return true
    }
}

/**
 * Where a new options page starts its slide, as a translationX: "More" ([forward]) brings it in
 * from the end edge, "Back" from the start edge. That is the right and left in LTR, mirrored in
 * RTL, where the arrows mirror too.
 */
internal fun pageEntryOffset(forward: Boolean, rtl: Boolean, width: Float): Float {
    val fromEnd = if (forward) width else -width
    return if (rtl) -fromEnd else fromEnd
}
