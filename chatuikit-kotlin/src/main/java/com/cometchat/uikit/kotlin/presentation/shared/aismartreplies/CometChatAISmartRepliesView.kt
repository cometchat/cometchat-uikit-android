package com.cometchat.uikit.kotlin.presentation.shared.aismartreplies

import com.cometchat.uikit.core.CometChatLayoutDirection
import com.cometchat.uikit.kotlin.shared.layoutdirection.CometChatDirectedView
import com.cometchat.uikit.kotlin.shared.layoutdirection.CometChatLayoutDirectionDelegate
import android.content.Context
import com.cometchat.uikit.kotlin.shared.resources.utils.setCornerRadiusCompat
import android.content.res.TypedArray
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.annotation.ColorInt
import androidx.annotation.Dimension
import androidx.annotation.LayoutRes
import androidx.annotation.StyleRes
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.cometchat.uikit.core.state.SmartRepliesUIState
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.theme.cometchatThemedContext
import com.cometchat.uikit.kotlin.databinding.CometchatAiSmartRepliesBinding
import com.cometchat.uikit.kotlin.presentation.shared.shimmer.CometChatShimmerAdapter
import com.cometchat.uikit.kotlin.presentation.shared.shimmer.CometChatShimmerUtils
import com.cometchat.uikit.kotlin.shared.resources.utils.Utils
import com.cometchat.uikit.kotlin.shared.resources.utils.recycler_touch.ClickListener
import com.cometchat.uikit.kotlin.shared.resources.utils.recycler_touch.RecyclerTouchListener
import com.cometchat.uikit.kotlin.theme.CometChatTheme
import com.google.android.material.card.MaterialCardView

/**
 * CometChatAISmartRepliesView is a customizable UI component designed to display
 * AI-generated smart reply suggestions in a horizontal RecyclerView, with built-in
 * loading shimmer, error state, and close icon for dismissal.
 *
 * This view allows developers to customize various attributes like colors, dimensions,
 * text appearances, corner radius, stroke width, and other visual elements. It also supports
 * setting custom layouts for error and loading states.
 *
 * This view is typically used in messaging applications to help users quickly respond
 * to messages with AI-suggested replies.
 *
 * Usage example:
 * ```kotlin
 * val view = CometChatAISmartRepliesView(context)
 * view.setSmartReplies(listOf("Sure!", "Thanks!", "Let me check."))
 * view.setOnClick { view, id, reply, position ->
 *     // Handle the click event
 * }
 * view.setOnCloseIconClick { view ->
 *     // Handle close icon click
 * }
 * ```
 *
 * @see AISmartRepliesAdapter
 */
public class CometChatAISmartRepliesView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = R.attr.cometchatAISmartRepliesStyle
) : MaterialCardView(cometchatThemedContext(context), attrs, defStyleAttr), CometChatDirectedView {

    // Layout direction (ENG-41326): own setting + the global captured at creation
    private val cometChatLayoutDirectionDelegate = CometChatLayoutDirectionDelegate(this, attrs, defStyleAttr)

    public companion object {
        private val TAG = CometChatAISmartRepliesView::class.java.simpleName
    }

    // View Binding
    private val binding: CometchatAiSmartRepliesBinding

    // Adapter
    private val smartRepliesAdapter: AISmartRepliesAdapter

    // User ID or group ID associated with the component
    private var uid: String = ""

    // Maximum height for the view in pixels
    @Dimension private var maxHeight: Int = 0

    // Click listener for reply items
    private var onClick: OnClick? = null

    // Click listener for close icon
    private var onCloseIconClick: OnCloseIconClick? = null

    // Style attributes for the component's main background
    @ColorInt private var viewBackgroundColor: Int = 0
    private var backgroundDrawable: Drawable? = null
    @Dimension private var viewCornerRadius: Int = 0
    @Dimension private var viewStrokeWidth: Int = 0
    @ColorInt private var viewStrokeColor: Int = 0

    // Title style attributes
    @ColorInt private var titleTextColor: Int = 0
    @StyleRes private var titleTextAppearance: Int = 0

    // Close icon attributes
    private var closeIcon: Drawable? = null
    @ColorInt private var closeIconTint: Int = 0

    // Style attributes for individual items in the list
    @ColorInt private var itemBackgroundColor: Int = 0
    private var itemBackgroundDrawable: Drawable? = null
    @Dimension private var itemCornerRadius: Int = 0
    @Dimension private var itemStrokeWidth: Int = 0
    @ColorInt private var itemStrokeColor: Int = 0
    @ColorInt private var itemTextColor: Int = 0
    @StyleRes private var itemTextAppearance: Int = 0

    // Style attributes for error state text
    @ColorInt private var errorStateTextColor: Int = 0
    @StyleRes private var errorStateTextAppearance: Int = 0

    // Resource ID for custom error view layout
    @LayoutRes private var errorViewLayout: Int = 0

    // Resource ID for custom loading view layout
    @LayoutRes private var loadingViewLayout: Int = 0

    // The style resource ID for the view
    @StyleRes private var viewStyle: Int = 0

    init {
        binding = CometchatAiSmartRepliesBinding.inflate(
            LayoutInflater.from(getContext()), this, true
        )
        Utils.initMaterialCard(this)

        smartRepliesAdapter = AISmartRepliesAdapter()
        binding.recyclerView.adapter = smartRepliesAdapter
        binding.recyclerView.layoutManager = LinearLayoutManager(
            context, 
            LinearLayoutManager.HORIZONTAL, 
            false
        )

        setupRecyclerViewListeners()
        setupCloseIconListener()
        applyStyleAttributes(attrs, defStyleAttr)
    }

    /**
     * Sets up RecyclerView listeners for item clicks.
     */
    private fun setupRecyclerViewListeners() {
        binding.recyclerView.addOnItemTouchListener(
            RecyclerTouchListener(context, binding.recyclerView, object : ClickListener {
                override fun onClick(view: View, position: Int) {
                    val reply = view.getTag(R.string.cometchat_reply_lowercase) as? String
                    reply?.let { onClick?.onClick(view, uid, it, position) }
                }

                override fun onLongClick(view: View, position: Int) {
                    // Long click not used for smart replies
                }
            })
        )
    }

    /**
     * Sets up the close icon click listener.
     */
    private fun setupCloseIconListener() {
        binding.ivClose.setOnClickListener { view ->
            onCloseIconClick?.onClick(view)
        }
    }

    /**
     * Applies style attributes from XML.
     */
    private fun applyStyleAttributes(attrs: AttributeSet?, defStyleAttr: Int) {
        val directAttributes = context.theme.obtainStyledAttributes(
            attrs, R.styleable.CometChatAISmartReplies, defStyleAttr, 0
        )

        @StyleRes val styleResId = directAttributes.getResourceId(
            R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesStyle, 0
        )
        directAttributes.recycle()

        val typedArray = context.theme.obtainStyledAttributes(
            attrs, R.styleable.CometChatAISmartReplies, defStyleAttr, styleResId
        )

        extractAttributesAndApplyDefaults(typedArray)
    }

    /**
     * Extracts style attributes and applies defaults.
     */
    private fun extractAttributesAndApplyDefaults(typedArray: TypedArray) {
        try {
            // Title styles
            setTitleTextAppearance(
                typedArray.getResourceId(
                    R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesTitleTextAppearance,
                    0
                )
            )
            setTitleTextColor(
                typedArray.getColor(
                    R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesTitleTextColor,
                    CometChatTheme.getTextColorPrimary(context)
                )
            )

            // Close icon styles
            setCloseIcon(
                typedArray.getDrawable(
                    R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesCloseIconDrawable
                )
            )
            setCloseIconTint(
                typedArray.getColor(
                    R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesCloseIconTint,
                    CometChatTheme.getIconTintPrimary(context)
                )
            )

            // Container styles
            setBackgroundColor(
                typedArray.getColor(
                    R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesBackgroundColor,
                    CometChatTheme.getBackgroundColor1(context)
                )
            )
            setBackgroundDrawable(
                typedArray.getDrawable(
                    R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesBackgroundDrawable
                )
            )
            setCornerRadius(
                typedArray.getDimensionPixelSize(
                    R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesCornerRadius,
                    0
                )
            )
            setStrokeWidth(
                typedArray.getDimensionPixelSize(
                    R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesStrokeWidth,
                    0
                )
            )
            setStrokeColor(
                typedArray.getColor(
                    R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesStrokeColor,
                    0
                )
            )

            // Item styles
            setItemBackgroundColor(
                typedArray.getColor(
                    R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesItemBackgroundColor,
                    CometChatTheme.getBackgroundColor1(context)
                )
            )
            setItemBackgroundDrawable(
                typedArray.getDrawable(
                    R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesItemBackgroundDrawable
                )
            )
            setItemCornerRadius(
                typedArray.getDimensionPixelSize(
                    R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesItemCornerRadius,
                    0
                )
            )
            setItemStrokeWidth(
                typedArray.getDimensionPixelSize(
                    R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesItemStrokeWidth,
                    0
                )
            )
            setItemStrokeColor(
                typedArray.getColor(
                    R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesItemStrokeColor,
                    CometChatTheme.getStrokeColorLight(context)
                )
            )
            setItemTextAppearance(
                typedArray.getResourceId(
                    R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesItemTextAppearance,
                    0
                )
            )
            setItemTextColor(
                typedArray.getColor(
                    R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesItemTextColor,
                    CometChatTheme.getTextColorPrimary(context)
                )
            )

            // Error state styles
            setErrorStateTextAppearance(
                typedArray.getResourceId(
                    R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesErrorStateTextAppearance,
                    0
                )
            )
            setErrorStateTextColor(
                typedArray.getColor(
                    R.styleable.CometChatAISmartReplies_cometchatAISmartRepliesErrorStateTextColor,
                    CometChatTheme.getTextColorSecondary(context)
                )
            )
        } finally {
            typedArray.recycle()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (maxHeight == 0) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        } else {
            val measuredHeight = MeasureSpec.getSize(heightMeasureSpec)
            if (measuredHeight > maxHeight) {
                val measureMode = MeasureSpec.getMode(heightMeasureSpec)
                val newHeightSpec = MeasureSpec.makeMeasureSpec(maxHeight, measureMode)
                super.onMeasure(widthMeasureSpec, newHeightSpec)
            } else {
                super.onMeasure(widthMeasureSpec, heightMeasureSpec)
            }
        }
    }

    // ==================== Public API ====================

    /**
     * Sets the UI state for the smart replies view.
     *
     * This method handles all state transitions:
     * - [SmartRepliesUIState.Idle]: Hides the view
     * - [SmartRepliesUIState.Loading]: Shows loading shimmer
     * - [SmartRepliesUIState.Loaded]: Shows the smart replies list
     * - [SmartRepliesUIState.Error]: Shows error state
     *
     * @param state The UI state to set.
     */
    public fun setUIState(state: SmartRepliesUIState) {
        when (state) {
            is SmartRepliesUIState.Idle -> {
                isVisible = false
            }
            is SmartRepliesUIState.Loading -> {
                isVisible = true
                showLoadingView()
            }
            is SmartRepliesUIState.Loaded -> {
                isVisible = true
                setSmartReplies(state.replies)
            }
            is SmartRepliesUIState.Error -> {
                isVisible = true
                showErrorView()
            }
        }
    }

    /**
     * Populates the view with a list of smart replies and updates visibility of loading and error views.
     *
     * @param replies List of smart reply options.
     */
    public fun setSmartReplies(replies: List<String>) {
        if (replies.isNotEmpty()) {
            binding.recyclerView.isVisible = true
            smartRepliesAdapter.setList(replies)
            stopShimmer()
            binding.loadingViewLayout.isVisible = false
            binding.errorViewLayout.isVisible = false
        }
    }

    /**
     * Displays the error view and hides other content views.
     */
    public fun showErrorView() {
        binding.errorViewLayout.isVisible = true
        binding.loadingViewLayout.isVisible = false
        binding.recyclerView.isVisible = false
        stopShimmer()
    }

    /**
     * Displays the loading view with a shimmer effect.
     */
    public fun showLoadingView() {
        binding.errorViewLayout.isVisible = false
        binding.loadingViewLayout.isVisible = true
        setShimmerVisibility(View.VISIBLE)
        binding.recyclerView.isVisible = false
    }

    /**
     * Replaces the current view in the loadedViewParentLayout with the provided custom view.
     *
     * @param view The custom view to display in place of the default loaded view.
     */
    public fun setCustomView(view: View?) {
        if (view != null) {
            binding.loadedViewParentLayout.removeAllViews()
            binding.loadingViewLayout.isVisible = false
            binding.loadedViewParentLayout.addView(view)
        }
    }

    /**
     * Sets the error message text to display in the error view.
     *
     * @param errorText Text to display for error.
     */
    public fun setErrorStateText(errorText: String?) {
        if (!errorText.isNullOrEmpty()) {
            binding.tvError.text = errorText
        }
    }

    /**
     * Sets the title text for the smart replies view.
     *
     * @param title The title text to display.
     */
    public fun setTitle(title: String?) {
        if (!title.isNullOrEmpty()) {
            binding.title.text = title
        }
    }

    // ==================== Style Setters ====================

    /**
     * Sets the background color for the view.
     */
    override fun setBackgroundColor(@ColorInt backgroundColor: Int) {
        this.viewBackgroundColor = backgroundColor
        super.setCardBackgroundColor(backgroundColor)
    }

    /**
     * Sets a drawable as the background for the view.
     */
    @Suppress("DEPRECATION")
    override fun setBackgroundDrawable(backgroundDrawable: Drawable?) {
        if (backgroundDrawable != null) {
            this.backgroundDrawable = backgroundDrawable
            super.setBackgroundDrawable(backgroundDrawable)
        }
    }

    /**
     * Sets the corner radius for the view's card.
     */
    public fun setCornerRadius(@Dimension cornerRadius: Int) {
        this.viewCornerRadius = cornerRadius
        setCornerRadiusCompat(cornerRadius.toFloat())
    }

    /**
     * Sets the stroke width for the view's border.
     */
    override fun setStrokeWidth(@Dimension strokeWidth: Int) {
        this.viewStrokeWidth = strokeWidth
        super.setStrokeWidth(strokeWidth)
    }

    /**
     * Sets the color of the view's border.
     */
    override fun setStrokeColor(@ColorInt strokeColor: Int) {
        this.viewStrokeColor = strokeColor
        super.setStrokeColor(strokeColor)
    }

    /**
     * Sets the text color for the title.
     */
    public fun setTitleTextColor(@ColorInt titleTextColor: Int) {
        this.titleTextColor = titleTextColor
        binding.title.setTextColor(titleTextColor)
    }

    /**
     * Sets the text appearance for the title.
     */
    public fun setTitleTextAppearance(@StyleRes titleTextAppearance: Int) {
        this.titleTextAppearance = titleTextAppearance
        if (titleTextAppearance != 0) {
            binding.title.setTextAppearance(titleTextAppearance)
        }
    }

    /**
     * Sets the close icon drawable.
     */
    public fun setCloseIcon(closeIcon: Drawable?) {
        this.closeIcon = closeIcon
        closeIcon?.let { binding.ivClose.setImageDrawable(it) }
    }

    /**
     * Sets the tint color for the close icon.
     */
    public fun setCloseIconTint(@ColorInt closeIconTint: Int) {
        this.closeIconTint = closeIconTint
        binding.ivClose.setColorFilter(closeIconTint)
    }

    /**
     * Sets the background color for each item in the list.
     */
    public fun setItemBackgroundColor(@ColorInt itemBackgroundColor: Int) {
        this.itemBackgroundColor = itemBackgroundColor
        smartRepliesAdapter.setItemBackgroundColor(itemBackgroundColor)
    }

    /**
     * Sets a custom drawable as the background for each item in the list.
     */
    public fun setItemBackgroundDrawable(itemBackgroundDrawable: Drawable?) {
        this.itemBackgroundDrawable = itemBackgroundDrawable
        smartRepliesAdapter.setItemBackgroundDrawable(itemBackgroundDrawable)
    }

    /**
     * Sets the corner radius for each item in the list.
     */
    public fun setItemCornerRadius(@Dimension itemCornerRadius: Int) {
        this.itemCornerRadius = itemCornerRadius
        smartRepliesAdapter.setItemCornerRadius(itemCornerRadius)
    }

    /**
     * Sets the width of the stroke for each item in the list.
     */
    public fun setItemStrokeWidth(@Dimension itemStrokeWidth: Int) {
        this.itemStrokeWidth = itemStrokeWidth
        smartRepliesAdapter.setItemStrokeWidth(itemStrokeWidth)
    }

    /**
     * Sets the color of the stroke for each item in the list.
     */
    public fun setItemStrokeColor(@ColorInt itemStrokeColor: Int) {
        this.itemStrokeColor = itemStrokeColor
        smartRepliesAdapter.setItemStrokeColor(itemStrokeColor)
    }

    /**
     * Sets the text color for each item in the list.
     */
    public fun setItemTextColor(@ColorInt itemTextColor: Int) {
        this.itemTextColor = itemTextColor
        smartRepliesAdapter.setItemTextColor(itemTextColor)
    }

    /**
     * Sets the text appearance for each item in the list.
     */
    public fun setItemTextAppearance(@StyleRes itemTextAppearance: Int) {
        this.itemTextAppearance = itemTextAppearance
        smartRepliesAdapter.setItemTextAppearance(itemTextAppearance)
    }

    /**
     * Sets the text color of the error state.
     */
    public fun setErrorStateTextColor(@ColorInt color: Int) {
        this.errorStateTextColor = color
        binding.tvError.setTextColor(color)
    }

    /**
     * Sets the appearance of the error state text.
     */
    public fun setErrorStateTextAppearance(@StyleRes errorStateTextAppearance: Int) {
        this.errorStateTextAppearance = errorStateTextAppearance
        if (errorStateTextAppearance != 0) {
            binding.tvError.setTextAppearance(errorStateTextAppearance)
        }
    }

    /**
     * Sets the layout resource to use for the error view.
     */
    public fun setErrorViewLayout(@LayoutRes errorViewLayout: Int) {
        if (errorViewLayout != 0) {
            this.errorViewLayout = errorViewLayout
            binding.errorViewLayout.removeAllViews()
            val view = View.inflate(getContext(), errorViewLayout, null)
            binding.errorViewLayout.addView(view)
        }
    }

    /**
     * Sets the layout resource to use for the loading view.
     */
    public fun setLoadingViewLayout(@LayoutRes loadingViewLayout: Int) {
        if (loadingViewLayout != 0) {
            this.loadingViewLayout = loadingViewLayout
            binding.loadingViewLayout.removeAllViews()
            val view = View.inflate(getContext(), loadingViewLayout, null)
            binding.loadingViewLayout.addView(view)
        }
    }

    /**
     * Sets the style of the AI smart replies from a specific style resource.
     */
    public fun setStyle(@StyleRes style: Int) {
        if (style != 0) {
            this.viewStyle = style
            val typedArray = context.theme.obtainStyledAttributes(
                style, R.styleable.CometChatAISmartReplies
            )
            extractAttributesAndApplyDefaults(typedArray)
        }
    }

    /**
     * Applies a typed style object to the AI smart replies view.
     *
     * This method allows programmatic styling without XML resources by accepting
     * a [CometChatAISmartRepliesStyle] object containing all style properties.
     *
     * @param style The [CometChatAISmartRepliesStyle] to apply
     */
    public fun setStyle(style: CometChatAISmartRepliesStyle) {
        // Title styling
        setTitleTextColor(style.titleTextColor)
        if (style.titleTextAppearance != 0) {
            setTitleTextAppearance(style.titleTextAppearance)
        }

        // Close icon styling
        setCloseIconTint(style.closeIconTint)
        style.closeIconDrawable?.let { setCloseIcon(it) }

        // Container styling
        setBackgroundColor(style.backgroundColor)
        style.backgroundDrawable?.let { setBackgroundDrawable(it) }
        setCornerRadius(style.cornerRadius)
        setStrokeWidth(style.strokeWidth)
        setStrokeColor(style.strokeColor)

        // Item styling
        setItemBackgroundColor(style.itemBackgroundColor)
        style.itemBackgroundDrawable?.let { setItemBackgroundDrawable(it) }
        setItemCornerRadius(style.itemCornerRadius)
        setItemStrokeWidth(style.itemStrokeWidth)
        setItemStrokeColor(style.itemStrokeColor)
        setItemTextColor(style.itemTextColor)
        if (style.itemTextAppearance != 0) {
            setItemTextAppearance(style.itemTextAppearance)
        }

        // Error state styling
        setErrorStateTextColor(style.errorStateTextColor)
        if (style.errorStateTextAppearance != 0) {
            setErrorStateTextAppearance(style.errorStateTextAppearance)
        }
    }

    /**
     * Limits the view's height to maxHeight if specified.
     *
     * @param maxHeightInDp Maximum height in dp for the view.
     */
    public fun setMaxHeight(maxHeightInDp: Int) {
        if (maxHeightInDp > 0) {
            this.maxHeight = Utils.convertDpToPx(context, maxHeightInDp)
            requestLayout()
        }
    }

    /**
     * Sets the user ID or group ID associated with the component.
     */
    public fun setUid(uid: String) {
        this.uid = uid
    }

    /**
     * Sets the click listener to handle item selection events in the RecyclerView.
     */
    public fun setOnClick(onClick: OnClick?) {
        this.onClick = onClick
    }

    /**
     * Sets the click listener for the close icon.
     */
    public fun setOnCloseIconClick(onCloseIconClick: OnCloseIconClick?) {
        this.onCloseIconClick = onCloseIconClick
    }

    // ==================== Getters ====================

    /**
     * Gets the background color applied to the component.
     */
    @ColorInt
    public fun getBackgroundColor(): Int = viewBackgroundColor

    /**
     * Retrieves the background drawable for the component.
     */
    public fun getBackgroundDrawable(): Drawable? = backgroundDrawable

    /**
     * Gets the corner radius for the component.
     */
    @Dimension
    public fun getCornerRadius(): Int = viewCornerRadius

    /**
     * Retrieves the stroke width for the component's border.
     */
    @Dimension
    override fun getStrokeWidth(): Int = viewStrokeWidth

    /**
     * Gets the color of the stroke around the component.
     */
    @ColorInt
    override fun getStrokeColor(): Int = viewStrokeColor

    /**
     * Gets the title text color.
     */
    @ColorInt
    public fun getTitleTextColor(): Int = titleTextColor

    /**
     * Gets the title text appearance.
     */
    @StyleRes
    public fun getTitleTextAppearance(): Int = titleTextAppearance

    /**
     * Gets the close icon drawable.
     */
    public fun getCloseIcon(): Drawable? = closeIcon

    /**
     * Gets the close icon tint color.
     */
    @ColorInt
    public fun getCloseIconTint(): Int = closeIconTint

    /**
     * Retrieves the background color for each item in the list.
     */
    @ColorInt
    public fun getItemBackgroundColor(): Int = itemBackgroundColor

    /**
     * Gets the background drawable for each item in the list.
     */
    public fun getItemBackgroundDrawable(): Drawable? = itemBackgroundDrawable

    /**
     * Retrieves the corner radius for each item in the list.
     */
    @Dimension
    public fun getItemCornerRadius(): Int = itemCornerRadius

    /**
     * Gets the stroke width for each item in the list.
     */
    @Dimension
    public fun getItemStrokeWidth(): Int = itemStrokeWidth

    /**
     * Retrieves the color of the stroke for each item in the list.
     */
    @ColorInt
    public fun getItemStrokeColor(): Int = itemStrokeColor

    /**
     * Gets the text color for each item in the list.
     */
    @ColorInt
    public fun getItemTextColor(): Int = itemTextColor

    /**
     * Retrieves the text appearance style resource for each item.
     */
    @StyleRes
    public fun getItemTextAppearance(): Int = itemTextAppearance

    /**
     * Gets the text color for error state messages.
     */
    @ColorInt
    public fun getErrorStateTextColor(): Int = errorStateTextColor

    /**
     * Retrieves the text appearance style for error state messages.
     */
    @StyleRes
    public fun getErrorStateTextAppearance(): Int = errorStateTextAppearance

    /**
     * Gets the layout resource for the error view.
     */
    @LayoutRes
    public fun getErrorViewLayout(): Int = errorViewLayout

    /**
     * Retrieves the layout resource for the loading view.
     */
    @LayoutRes
    public fun getLoadingViewLayout(): Int = loadingViewLayout

    /**
     * Gets the style resource associated with the component.
     */
    @StyleRes
    public fun getStyle(): Int = viewStyle

    /**
     * Retrieves the maximum height for the component.
     */
    @Dimension
    public fun getMaxHeight(): Int = maxHeight

    /**
     * Returns the user ID or group ID associated with the component.
     */
    public fun getUid(): String = uid

    /**
     * Retrieves the OnClick listener for click events on the component.
     */
    public fun getOnClick(): OnClick? = onClick

    /**
     * Retrieves the OnCloseIconClick listener for close icon click events.
     */
    public fun getOnCloseIconClick(): OnCloseIconClick? = onCloseIconClick

    /**
     * Provides access to the binding instance associated with this component.
     */
    public fun getBinding(): CometchatAiSmartRepliesBinding = binding

    /**
     * Provides the adapter for managing smart reply items.
     */
    internal fun getSmartRepliesAdapter(): AISmartRepliesAdapter = smartRepliesAdapter

    // ==================== Private Helper Methods ====================

    /**
     * Stops the shimmer loading effect.
     */
    private fun stopShimmer() {
        if (loadingViewLayout == 0) {
            binding.shimmerEffectFrame.stopShimmer()
        }
    }

    /**
     * Sets the visibility of the shimmer effect.
     */
    private fun setShimmerVisibility(visibility: Int) {
        if (loadingViewLayout == 0) {
            if (visibility == View.GONE) {
                binding.shimmerEffectFrame.stopShimmer()
            } else {
                val adapter = CometChatShimmerAdapter(
                    1, R.layout.cometchat_ai_smart_replies_shimmer
                )
                binding.shimmerRecyclerview.adapter = adapter
                binding.shimmerEffectFrame.setShimmer(
                    CometChatShimmerUtils.getCometChatShimmerConfig(context)
                )
                binding.shimmerEffectFrame.startShimmer()
            }
            binding.shimmerParentLayout.isVisible = visibility == View.VISIBLE
        }
    }

    /**
     * Interface for handling click events on reply items.
     */
    public fun interface OnClick {
        /**
         * Called when a reply item is clicked.
         *
         * @param view The clicked view.
         * @param id The user ID or group ID.
         * @param reply The selected reply text.
         * @param position Position of the clicked item.
         */
        public fun onClick(view: View, id: String, reply: String, position: Int)
    }

    /**
     * Interface for handling click events on the close icon.
     */
    public fun interface OnCloseIconClick {
        /**
         * Called when the close icon is clicked.
         *
         * @param view The clicked close icon view.
         */
        public fun onClick(view: View)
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
