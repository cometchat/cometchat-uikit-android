package com.cometchat.uikit.kotlin.presentation.shared.messagebubble.callactionbubble

import com.cometchat.uikit.core.CometChatLayoutDirection
import com.cometchat.uikit.kotlin.shared.layoutdirection.CometChatDirectedView
import com.cometchat.uikit.kotlin.shared.layoutdirection.CometChatLayoutDirectionDelegate
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.annotation.Dimension
import androidx.annotation.StyleRes
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.Call
import com.cometchat.chat.models.User
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.core.CometChatUIKit
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.STYLE_NOT_SET
import com.cometchat.uikit.kotlin.presentation.shared.utils.CallsUtils
import com.cometchat.uikit.kotlin.shared.resources.utils.Utils
import com.cometchat.uikit.kotlin.shared.resources.utils.setCornerRadiusCompat
import com.google.android.material.card.MaterialCardView

/**
 * A custom view that displays a call action message bubble.
 *
 * This class extends [MaterialCardView] to provide rich material design support.
 *
 * Features:
 * - Display call-related system messages (incoming, outgoing, missed)
 * - Appropriate icon based on call type and direction
 * - Special styling for missed calls (red text and background)
 * - Pill-shaped appearance
 *
 * Example usage:
 * ```kotlin
 * val callActionBubble = CometChatCallActionBubble(context)
 * callActionBubble.setMessage(callMessage)
 * ```
 */
public class CometChatCallActionBubble @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : MaterialCardView(context, attrs, defStyleAttr), CometChatDirectedView {

    // Layout direction (ENG-41326): own setting + the global captured at creation
    private val cometChatLayoutDirectionDelegate = CometChatLayoutDirectionDelegate(this, attrs, defStyleAttr)

    private lateinit var callIconImageView: ImageView
    private lateinit var statusTextView: TextView

    // Single style object - NO individual style properties
    private var style: CometChatCallActionBubbleStyle = CometChatCallActionBubbleStyle()

    // State
    private var isMissedCall: Boolean = false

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
        LayoutInflater.from(context).inflate(R.layout.cometchat_call_action_bubble, this, true)
        callIconImageView = findViewById(R.id.cometchat_call_action_bubble_icon)
        statusTextView = findViewById(R.id.cometchat_call_action_bubble_text)
        applyStyleAttributes(attrs, defStyleAttr)
    }

    private fun applyStyleAttributes(attrs: AttributeSet?, defStyleAttr: Int) {
        if (attrs == null) {
            style = CometChatCallActionBubbleStyle.default(context)
            applyStyle()
            return
        }

        var typedArray = context.theme.obtainStyledAttributes(
            attrs, R.styleable.CometChatCallActionBubble, defStyleAttr, 0
        )
        val styleResId = typedArray.getResourceId(
            R.styleable.CometChatCallActionBubble_cometchatCallActionBubbleStyle, 0
        )
        typedArray.recycle()

        typedArray = context.theme.obtainStyledAttributes(
            attrs, R.styleable.CometChatCallActionBubble, defStyleAttr, styleResId
        )
        // fromTypedArray handles recycling internally
        style = CometChatCallActionBubbleStyle.fromTypedArray(context, typedArray)
        applyStyle()
    }

    /**
     * Applies all style properties to views.
     */
    private fun applyStyle() {
        // Apply based on missed call state
        val textColor = if (isMissedCall) style.missedCallTextColor else style.textColor
        val textAppearance = if (isMissedCall) style.missedCallTextAppearance else style.textAppearance
        val iconTint = if (isMissedCall) style.missedCallIconTint else style.iconTint
        val strokeWidthValue = if (isMissedCall) 0f else style.strokeWidth

        // Bubble container styling
        // The outer CometChatMessageBubble is transparent for call messages. A missed call gets its
        // own light red pill without the outline, as in the storybook and the Compose kit; the
        // others keep the app's background (transparent if none) with the outline. Reset on every
        // apply: bubbles are recycled.
        setCardBackgroundColor(
            when {
                isMissedCall -> style.missedCallBackgroundColor
                style.backgroundColor != STYLE_NOT_SET -> style.backgroundColor
                else -> Color.TRANSPARENT
            }
        )
        if (style.cornerRadius != 0f) setCornerRadiusCompat(style.cornerRadius)
        strokeWidth = strokeWidthValue.toInt()
        if (style.strokeColor != 0) strokeColor = style.strokeColor

        // Text styling: the appearance first, so a color it carries doesn't replace the (missed) text color
        if (textAppearance != 0) statusTextView.setTextAppearance(textAppearance)
        if (textColor != 0) statusTextView.setTextColor(textColor)

        // Icon styling
        if (iconTint != 0) callIconImageView.setColorFilter(iconTint)
    }

    // ========================================
    // Public API - Message Setting
    // ========================================

    /**
     * Sets the message to display in the call action bubble.
     * Extracts call type, direction, and status from the Call message.
     *
     * @param message The Call message
     */
    public fun setMessage(message: Call?) {
        if (message == null) return

        val isVideo = message.type == CometChatConstants.CALL_TYPE_VIDEO
        val loggedInUserId = CometChatUIKit.getLoggedInUser()?.uid
        val initiatorUid = (message.callInitiator as? User)?.uid
        val isInitiator = initiatorUid == loggedInUserId
        val callStatus = message.callStatus

        // Missed call: the same rule as the "Missed Call" label and the Compose kit (a 1:1 call the
        // other person started that ended unanswered, cancelled or busy), plus an unanswered
        // group call the logged-in user didn't start
        isMissedCall = CallsUtils.isMissedCall(message) ||
            (callStatus == CometChatConstants.CALL_STATUS_UNANSWERED && !isInitiator)

        // Set icon based on call type, status, and initiator
        val iconRes = getCallIcon(isVideo, isInitiator, callStatus, isMissedCall)
        callIconImageView.setImageResource(iconRes)

        // Status text: one label per call status, as in v5 (e.g. "Call Ended", "Call Rejected").
        // getCallStatus is empty for non-user receivers; keep the type label there.
        val statusText = CallsUtils.getCallStatus(context, message)
            .ifBlank { getCallStatusText(isVideo, isInitiator, callStatus) }
        statusTextView.text = statusText

        // Apply styles based on missed status
        applyStyle()
    }

    /**
     * Sets the call type manually.
     *
     * @param type The call type ("audio" or "video")
     * @param isMissed Whether the call was missed
     * @param isInitiator Whether the logged-in user initiated the call
     */
    public fun setCallType(type: String, isMissed: Boolean, isInitiator: Boolean = false) {
        val isVideo = type.equals("video", ignoreCase = true)
        isMissedCall = isMissed

        val callStatus = if (isMissed) CometChatConstants.CALL_STATUS_UNANSWERED else null
        val iconRes = getCallIcon(isVideo, isInitiator, callStatus, isMissed)
        callIconImageView.setImageResource(iconRes)

        val statusText = getCallStatusText(isVideo, isInitiator, callStatus)
        statusTextView.text = statusText

        applyStyle()
    }

    private fun getCallIcon(isVideo: Boolean, isInitiator: Boolean, callStatus: String?, isMissed: Boolean): Int {
        return when {
            isMissed ->
                if (isVideo) R.drawable.cometchat_ic_missed_video_call else R.drawable.cometchat_ic_missed_voice_call
            isVideo -> when (callStatus) {
                CometChatConstants.CALL_STATUS_INITIATED -> {
                    if (isInitiator) R.drawable.cometchat_ic_outgoing_video_call
                    else R.drawable.cometchat_ic_incoming_video_call
                }
                CometChatConstants.CALL_STATUS_UNANSWERED -> {
                    if (isInitiator) R.drawable.cometchat_ic_video_call
                    else R.drawable.cometchat_ic_missed_video_call
                }
                else -> R.drawable.cometchat_ic_video_call
            }
            else -> when (callStatus) { // Audio call
                CometChatConstants.CALL_STATUS_INITIATED -> {
                    if (isInitiator) R.drawable.cometchat_ic_outgoing_voice_call
                    else R.drawable.cometchat_ic_incoming_voice_call
                }
                CometChatConstants.CALL_STATUS_UNANSWERED -> {
                    if (isInitiator) R.drawable.cometchat_ic_default_voice_call
                    else R.drawable.cometchat_ic_missed_voice_call
                }
                else -> R.drawable.cometchat_ic_default_voice_call
            }
        }
    }

    private fun getCallStatusText(isVideo: Boolean, isInitiator: Boolean, callStatus: String?): String {
        return when {
            callStatus == CometChatConstants.CALL_STATUS_UNANSWERED && !isInitiator -> {
                if (isVideo) context.getString(R.string.cometchat_missed_video_call)
                else context.getString(R.string.cometchat_missed_voice_call)
            }
            callStatus == CometChatConstants.CALL_STATUS_INITIATED -> {
                if (isInitiator) {
                    if (isVideo) context.getString(R.string.cometchat_outgoing_video_call)
                    else context.getString(R.string.cometchat_outgoing_voice_call)
                } else {
                    if (isVideo) context.getString(R.string.cometchat_incoming_video_call)
                    else context.getString(R.string.cometchat_incoming_voice_call)
                }
            }
            else -> {
                if (isVideo) context.getString(R.string.cometchat_video_call)
                else context.getString(R.string.cometchat_voice_call)
            }
        }
    }

    // ========================================
    // Public Style Methods
    // ========================================

    /**
     * Sets the style from a style object.
     */
    public fun setStyle(style: CometChatCallActionBubbleStyle) {
        this.style = style
        applyStyle()
    }

    /**
     * Sets the style from a style resource.
     */
    public fun setStyle(@StyleRes styleRes: Int) {
        if (styleRes != 0) {
            val typedArray = context.theme.obtainStyledAttributes(
                styleRes, R.styleable.CometChatCallActionBubble
            )
            // fromTypedArray handles recycling internally
            setStyle(CometChatCallActionBubbleStyle.fromTypedArray(context, typedArray))
        }
    }

    // ========================================
    // Getters (read from style object)
    // ========================================

    public fun getBubbleBackgroundColor(): Int = style.backgroundColor
    public fun getBubbleCornerRadius(): Float = style.cornerRadius
    public fun getBubbleStrokeWidth(): Float = style.strokeWidth
    public fun getBubbleStrokeColor(): Int = style.strokeColor
    public fun getTextColor(): Int = style.textColor
    public fun getIconTint(): Int = style.iconTint
    public fun getMissedCallTextColor(): Int = style.missedCallTextColor
    public fun getMissedCallBackgroundColor(): Int = style.missedCallBackgroundColor
    public fun getMissedCallIconTint(): Int = style.missedCallIconTint

    // ========================================
    // Setters (update style object + apply)
    // ========================================

    override fun setBackgroundColor(@ColorInt color: Int) {
        style = style.copy(backgroundColor = color)
        if (!isMissedCall) {
            setCardBackgroundColor(color)
        }
    }

    public fun setCornerRadius(@Dimension radius: Int) {
        style = style.copy(cornerRadius = radius.toFloat())
        setCornerRadiusCompat(radius.toFloat())
    }

    public fun setBubbleStrokeWidth(@Dimension width: Int) {
        style = style.copy(strokeWidth = width.toFloat())
        if (!isMissedCall) {
            strokeWidth = width
        }
    }

    public fun setBubbleStrokeColor(@ColorInt color: Int) {
        style = style.copy(strokeColor = color)
        strokeColor = color
    }

    public fun setTextColor(@ColorInt color: Int) {
        style = style.copy(textColor = color)
        if (!isMissedCall) {
            statusTextView.setTextColor(color)
        }
    }

    public fun setIconTint(@ColorInt color: Int) {
        style = style.copy(iconTint = color)
        if (!isMissedCall) {
            callIconImageView.setColorFilter(color)
        }
    }

    public fun setMissedCallTextColor(@ColorInt color: Int) {
        style = style.copy(missedCallTextColor = color)
        if (isMissedCall) {
            statusTextView.setTextColor(color)
        }
    }

    public fun setMissedCallBackgroundColor(@ColorInt color: Int) {
        style = style.copy(missedCallBackgroundColor = color)
        if (isMissedCall) {
            setCardBackgroundColor(color)
        }
    }

    public fun setMissedCallIconTint(@ColorInt color: Int) {
        style = style.copy(missedCallIconTint = color)
        if (isMissedCall) {
            callIconImageView.setColorFilter(color)
        }
    }

    public companion object {
        private val TAG = CometChatCallActionBubble::class.java.simpleName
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
