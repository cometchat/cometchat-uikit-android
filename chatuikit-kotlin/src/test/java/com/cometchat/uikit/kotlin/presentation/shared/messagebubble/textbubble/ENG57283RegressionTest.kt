package com.cometchat.uikit.kotlin.presentation.shared.messagebubble.textbubble

import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.testutils.MockFactory
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.CometChatMessageBubble
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-57283 — Views: a long text bubble collapses to one word per line.
 *
 * Since 48ddfa45e the markdown container and its paragraph rows are MATCH_PARENT inside the
 * text bubble's WRAP_CONTENT column. A wrap-content vertical LinearLayout sizes itself only from
 * its non-MATCH_PARENT children when it has any; on an edited message the only such child is
 * the small "Edited" label (`text_edited`), so the whole bubble shrinks to that label's width and
 * the paragraph wraps one word (or half a word) per line. Same in LTR and RTL.
 *
 * Expected (ticket): a long text bubble uses the normal maximum bubble width, as on dev-v6.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xxhdpi")
class ENG57283RegressionTest {

    private val longText = List(8) { "some long message" }.joinToString(" ")

    /** Binds [longText] in an incoming bubble in a 1080 px list row and returns (bubble card, paragraph) widths. */
    private fun render(direction: Int, edited: Boolean): Pair<Int, Int> {
        var result = 0 to 0
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val host = FrameLayout(activity).apply { layoutDirection = direction }
            activity.setContentView(host)
            val bubble = CometChatMessageBubble(activity).apply {
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
            host.addView(bubble)
            val message = MockFactory.createTextMessage(text = longText).apply {
                if (edited) editedAt = sentAt + 60
            }
            bubble.setMessage(message, UIKitConstants.MessageBubbleAlignment.LEFT)
            bubble.setLeadingView(View(activity).apply { layoutParams = ViewGroup.LayoutParams(120, 120) })
            ShadowLooper.idleMainLooper()
            host.measure(
                View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            host.layout(0, 0, 1080, host.measuredHeight)
            val card = bubble.findViewById<View>(R.id.message_bubble)
            val container = bubble.findViewById<ViewGroup>(R.id.markdown_content_container)
            val paragraph = container.getChildAt(0) as TextView
            result = card.width to paragraph.width
        }
        scenario.close()
        return result
    }

    private fun assertFullWidth(direction: Int, label: String) {
        val (plainCard, plainParagraph) = render(direction, edited = false)
        val (editedCard, editedParagraph) = render(direction, edited = true)
        assertTrue(
            "ENG-57283 [$label]: an edited long text bubble collapses to one word per line — " +
                "bubble ${editedCard}px / paragraph ${editedParagraph}px wide, " +
                "the same message unedited is ${plainCard}px / ${plainParagraph}px",
            editedCard >= plainCard && editedParagraph >= plainParagraph
        )
    }

    @Test
    fun editedLongTextBubble_rtl_usesTheNormalBubbleWidth() = assertFullWidth(View.LAYOUT_DIRECTION_RTL, "RTL")

    @Test
    fun editedLongTextBubble_ltr_usesTheNormalBubbleWidth() = assertFullWidth(View.LAYOUT_DIRECTION_LTR, "LTR")
}
