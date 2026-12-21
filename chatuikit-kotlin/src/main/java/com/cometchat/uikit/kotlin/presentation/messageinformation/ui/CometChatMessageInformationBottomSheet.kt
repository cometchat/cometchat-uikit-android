package com.cometchat.uikit.kotlin.presentation.messageinformation.ui

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.cometchat.chat.exceptions.CometChatException
import com.cometchat.chat.models.BaseMessage
import com.cometchat.uikit.kotlin.presentation.messageinformation.style.CometChatMessageInformationStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.BubbleFactory
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.CometChatMessageBubbleStyle
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

/**
 * A BottomSheetDialogFragment that displays the CometChatMessageInformation component.
 *
 * This dialog provides a modal bottom sheet presentation for viewing message receipt
 * information (delivered/read timestamps for user chats, receipt list for group chats).
 *
 * The message bubble is rendered internally using the provided bubble factories.
 * If no factories are provided, the component uses the default InternalContentRenderer.
 *
 * Usage:
 * ```kotlin
 * val bottomSheet = CometChatMessageInformationBottomSheet.newInstance(message)
 * bottomSheet.setBubbleFactories(bubbleFactories) // Optional: for custom bubble rendering
 * bottomSheet.setOnErrorListener { exception ->
 *     // Handle error
 * }
 * bottomSheet.show(supportFragmentManager, "message_info")
 * ```
 */
public class CometChatMessageInformationBottomSheet : BottomSheetDialogFragment() {

    public companion object {
        private const val TAG = "MessageInfoBottomSheet"

        /**
         * Creates a new instance of the bottom sheet with the specified message.
         *
         * @param message The message to display information for
         * @return A new CometChatMessageInformationBottomSheet instance
         */
        public fun newInstance(message: BaseMessage): CometChatMessageInformationBottomSheet {
            return CometChatMessageInformationBottomSheet().apply {
                this.message = message
            }
        }
    }

    private var messageInformationView: CometChatMessageInformation? = null

    /** The opener's resolved layout direction; applied to the sheet's window (ENG-41326). */
    private var hostLayoutDirection: Int = View.LAYOUT_DIRECTION_INHERIT

    internal fun setHostLayoutDirection(direction: Int) {
        hostLayoutDirection = direction
    }
    private var message: BaseMessage? = null
    private var onError: ((CometChatException) -> Unit)? = null
    private var bubbleFactories: Map<String, BubbleFactory> = emptyMap()
    private var textFormatters: List<com.cometchat.uikit.kotlin.shared.formatters.CometChatTextFormatter> = emptyList()
    private var pendingFallbackBubbleStyle: CometChatMessageBubbleStyle? = null

    /** Sets the bubble style used when the info style has none; applied like [setStyle]. */
    internal fun setFallbackMessageBubbleStyle(style: CometChatMessageBubbleStyle?) {
        pendingFallbackBubbleStyle = style
        messageInformationView?.setFallbackMessageBubbleStyle(style)
    }

    private var pendingStyle: CometChatMessageInformationStyle? = null

    /**
     * Sets the style for the message information view. Held until the view exists, then
     * applied in [onViewCreated] before the message is set.
     */
    internal fun setStyle(style: CometChatMessageInformationStyle) {
        this.pendingStyle = style
        messageInformationView?.setStyle(style)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.window?.decorView?.layoutDirection = hostLayoutDirection
        dialog.setOnShowListener {
            val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let {
                val behavior = BottomSheetBehavior.from(it)
                behavior.isFitToContents = true
                behavior.skipCollapsed = true
                behavior.state = BottomSheetBehavior.STATE_EXPANDED

                // Set the bottom sheet height to half the screen
                val displayMetrics = requireContext().resources.displayMetrics
                val halfScreenHeight = displayMetrics.heightPixels / 2
                it.layoutParams?.height = halfScreenHeight
                it.requestLayout()

                // Apply rounded corners to the bottom sheet container
                val cornerRadius = requireContext().resources.getDimensionPixelSize(
                    com.cometchat.uikit.kotlin.R.dimen.cometchat_radius_5
                ).toFloat()

                val shapeModel = com.google.android.material.shape.ShapeAppearanceModel.builder()
                    .setTopLeftCorner(com.google.android.material.shape.CornerFamily.ROUNDED, cornerRadius)
                    .setTopRightCorner(com.google.android.material.shape.CornerFamily.ROUNDED, cornerRadius)
                    .setBottomLeftCorner(com.google.android.material.shape.CornerFamily.ROUNDED, 0f)
                    .setBottomRightCorner(com.google.android.material.shape.CornerFamily.ROUNDED, 0f)
                    .build()

                val shapeDrawable = com.google.android.material.shape.MaterialShapeDrawable(shapeModel).apply {
                    fillColor = android.content.res.ColorStateList.valueOf(
                        com.cometchat.uikit.kotlin.theme.CometChatTheme.getBackgroundColor1(requireContext())
                    )
                }
                it.background = shapeDrawable
            }
        }
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        messageInformationView = CometChatMessageInformation(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        return messageInformationView!!
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set up the message information view
        messageInformationView?.apply {
            pendingStyle?.let { setStyle(it) }
            setFallbackMessageBubbleStyle(pendingFallbackBubbleStyle)
            // Set bubble factories first so they're available when setMessage is called
            setBubbleFactories(bubbleFactories)
            // Set text formatters for mentions/markdown rendering
            setTextFormatters(textFormatters)
            message?.let { setMessage(it) }
            onError?.let { setOnError(it) }
        }
    }

    /**
     * Sets the error callback listener.
     *
     * @param listener Callback invoked when an error occurs
     */
    public fun setOnErrorListener(listener: (CometChatException) -> Unit) {
        this.onError = listener
        messageInformationView?.setOnError(listener)
    }

    /**
     * Sets the bubble factories for rendering the message bubble internally.
     * 
     * The message bubble is rendered using CometChatMessageBubble with these factories.
     * If no factories are provided, the default InternalContentRenderer handles rendering.
     *
     * @param factories Map of factory key to BubbleFactory
     */
    public fun setBubbleFactories(factories: Map<String, BubbleFactory>) {
        this.bubbleFactories = factories
        messageInformationView?.setBubbleFactories(factories)
    }

    /**
     * Sets the text formatters for rendering mentions and markdown in the message bubble.
     *
     * Text formatters are used to customize how message text is rendered,
     * including mentions, links, markdown, and other text transformations.
     *
     * @param formatters The list of text formatters to use for text rendering
     */
    public fun setTextFormatters(formatters: List<com.cometchat.uikit.kotlin.shared.formatters.CometChatTextFormatter>) {
        this.textFormatters = formatters
        messageInformationView?.setTextFormatters(formatters)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        messageInformationView = null
    }
}
