package com.cometchat.uikit.kotlin.presentation.shared.messagebubble.videosbubble

import com.cometchat.uikit.kotlin.shared.resources.utils.digitsLocale
import com.cometchat.uikit.core.CometChatLayoutDirection
import com.cometchat.uikit.kotlin.shared.layoutdirection.CometChatDirectedView
import com.cometchat.uikit.kotlin.shared.layoutdirection.CometChatLayoutDirectionDelegate
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.media.MediaMetadataRetriever
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.cometchat.chat.models.Attachment
import com.cometchat.uikit.core.utils.MediaSource
import com.cometchat.uikit.core.utils.MediaSourceResolver
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.imagesbubble.CometChatImagesBubble
import com.google.android.material.card.MaterialCardView

/**
 * ENG-36737 — per-type multi-attachment bubble that renders every video attachment of a message as a
 * grid (same layout as [CometChatImagesBubble]) with a play badge + duration pill on each tile.
 * Duration is read on-the-fly from the video URL (iOS-compatible; no metadata) on a background
 * thread. Replaces the single CometChatVideoBubble when `enableMultipleAttachments` is on.
 */
public class CometChatVideosBubble @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : CometChatImagesBubble(context, attrs, defStyleAttr), CometChatDirectedView {

    // Layout direction (ENG-41326): own setting + the global captured at creation
    private val cometChatLayoutDirectionDelegate = CometChatLayoutDirectionDelegate(this, attrs, defStyleAttr)

    init {
        setRenderAsVideo(true)
    }

    // Play badge colours from a video bubble style (0 = keep the defaults). Set by the renderer
    // before setMessage, so a nested or list-level videoBubbleStyle reaches the grid tiles.
    internal var playIconTint: Int = 0
    internal var playIconBackgroundColor: Int = 0

    override fun decorateTile(card: MaterialCardView, imageView: ImageView, attachment: Attachment) {
        // Centered play badge (dark circle + white glyph).
        val circle = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(if (playIconBackgroundColor != 0) playIconBackgroundColor else 0x73000000)
        }
        val playBadge = FrameLayout(context).apply {
            layoutParams = FrameLayout.LayoutParams(dp(40), dp(40)).apply { gravity = Gravity.CENTER }
            background = circle
        }
        val playIcon = ImageView(context).apply {
            setImageResource(R.drawable.cometchat_play_icon)
            setColorFilter(if (playIconTint != 0) playIconTint else 0xFFFFFFFF.toInt())
            layoutParams = FrameLayout.LayoutParams(dp(24), dp(24)).apply { gravity = Gravity.CENTER }
        }
        playBadge.addView(playIcon)
        card.addView(playBadge)

        // Duration pill (bottom-start), populated asynchronously.
        val durationView = TextView(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM or Gravity.START
                // Start-side gap, so the pill keeps its inset when RTL moves it to the right
                marginStart = dp(6)
                bottomMargin = dp(6)
            }
            setBackgroundColor(0x8C000000.toInt())
            setPadding(dp(6), dp(2), dp(6), dp(2))
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 11f
            visibility = View.GONE
        }
        card.addView(durationView)
        // Offline (G9): a local file gives the duration without the network. Null offline off.
        val localPath = (MediaSourceResolver.resolve(attachment) as? MediaSource.Local)?.path
        loadDurationAsync(localPath ?: attachment.fileUrl, durationView)
    }

    private fun loadDurationAsync(url: String?, target: TextView) {
        if (url.isNullOrEmpty()) return
        Thread {
            val ms = try {
                val retriever = MediaMetadataRetriever()
                // Release in finally so a throwing setDataSource() (common for slow/expired remote
                // URLs) doesn't leak the native retriever.
                try {
                    // A local file (offline, G9) is read by path; a URL keeps today's call.
                    if (url.startsWith("/")) retriever.setDataSource(url)
                    else retriever.setDataSource(url, HashMap<String, String>())
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                } finally {
                    retriever.release()
                }
            } catch (e: Exception) {
                null
            }
            if (ms != null && ms > 0) {
                post {
                    target.text = formatDuration(ms)
                    target.visibility = View.VISIBLE
                }
            }
        }.start()
    }

    private fun formatDuration(ms: Long): String {
        val totalSeconds = ms / 1000
        return String.format(context.digitsLocale(), "%02d:%02d", totalSeconds / 60, totalSeconds % 60)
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
