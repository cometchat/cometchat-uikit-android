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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-57283 edge cases around the View text bubble's "Edited" label, next to the
 * regression test [ENG57283RegressionTest] (long edited text keeps the normal width):
 *
 * - a short edited message still shows the whole label (the bubble grows to fit it);
 * - the label sits on the bubble's start side, in RTL and in LTR, whatever its text's language;
 * - an edited message that is also translated keeps the normal width.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xxhdpi")
class CometChatTextBubbleEditedLabelTest {

    private val longText = List(8) { "some long message" }.joinToString(" ")

    private class Rendered(
        val cardWidth: Int,
        val paragraphWidth: Int,
        val label: TextView,
        val labelLineLeft: Float,
        val labelLineRight: Float,
        val labelTextWidth: Float,
    )

    private fun render(
        direction: Int,
        text: String,
        edited: Boolean,
        translation: String? = null,
    ): Rendered {
        var result: Rendered? = null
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
            val message = MockFactory.createTextMessage(text = text).apply {
                if (edited) editedAt = sentAt + 60
            }
            bubble.setMessage(message, UIKitConstants.MessageBubbleAlignment.LEFT)
            bubble.setLeadingView(View(activity).apply { layoutParams = ViewGroup.LayoutParams(120, 120) })
            if (translation != null) findTextBubble(bubble)!!.setTranslatedText(translation)
            ShadowLooper.idleMainLooper()
            host.measure(
                View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            host.layout(0, 0, 1080, host.measuredHeight)
            val card = bubble.findViewById<View>(R.id.message_bubble)
            val container = bubble.findViewById<ViewGroup>(R.id.markdown_content_container)
            val paragraph = container.getChildAt(0) as TextView
            val label = bubble.findViewById<TextView>(R.id.text_edited)
            val layout = label.layout
            result = Rendered(
                cardWidth = card.width,
                paragraphWidth = paragraph.width,
                label = label,
                labelLineLeft = layout?.getLineLeft(0) ?: 0f,
                labelLineRight = layout?.getLineRight(0) ?: 0f,
                labelTextWidth = label.paint.measureText(label.text.toString()),
            )
        }
        scenario.close()
        return result!!
    }

    private fun findTextBubble(view: View): CometChatTextBubble? {
        if (view is CometChatTextBubble) return view
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) findTextBubble(view.getChildAt(i))?.let { return it }
        }
        return null
    }

    @Test
    fun shortEditedMessage_showsTheWholeEditedLabel() {
        listOf(View.LAYOUT_DIRECTION_LTR, View.LAYOUT_DIRECTION_RTL).forEach { direction ->
            val r = render(direction, "ok", edited = true)
            assertEquals(View.VISIBLE, r.label.visibility)
            val available = r.label.width - r.label.totalPaddingLeft - r.label.totalPaddingRight
            assertTrue(
                "direction $direction: label has ${available}px for ${r.labelTextWidth}px of text",
                available + 1 >= r.labelTextWidth
            )
            assertEquals("direction $direction: label wraps", 1, r.label.lineCount)
        }
    }

    @Test
    fun editedLabel_rtl_sitsOnTheStartSide() {
        // English label text in an RTL bubble: viewStart must still put it on the right.
        val r = render(View.LAYOUT_DIRECTION_RTL, longText, edited = true)
        val textArea = r.label.width - r.label.totalPaddingLeft - r.label.totalPaddingRight
        assertTrue(
            "RTL: label line spans ${r.labelLineLeft}..${r.labelLineRight} in a ${textArea}px row; expected at the right",
            r.labelLineRight >= textArea - 1 && r.labelLineLeft > textArea / 2f
        )
    }

    @Test
    fun editedLabel_ltr_sitsOnTheStartSide() {
        val r = render(View.LAYOUT_DIRECTION_LTR, longText, edited = true)
        val textArea = r.label.width - r.label.totalPaddingLeft - r.label.totalPaddingRight
        assertTrue(
            "LTR: label line spans ${r.labelLineLeft}..${r.labelLineRight} in a ${textArea}px row; expected at the left",
            r.labelLineLeft <= 1f && r.labelLineRight < textArea / 2f
        )
    }

    @Test
    fun editedAndTranslatedLongMessage_usesTheNormalBubbleWidth() {
        listOf(View.LAYOUT_DIRECTION_LTR, View.LAYOUT_DIRECTION_RTL).forEach { direction ->
            val plain = render(direction, longText, edited = false)
            val editedTranslated = render(direction, longText, edited = true, translation = longText)
            assertTrue(
                "direction $direction: edited+translated bubble ${editedTranslated.cardWidth}px / paragraph " +
                    "${editedTranslated.paragraphWidth}px, plain ${plain.cardWidth}px / ${plain.paragraphWidth}px",
                editedTranslated.cardWidth >= plain.cardWidth &&
                    editedTranslated.paragraphWidth >= plain.paragraphWidth
            )
        }
    }
}
