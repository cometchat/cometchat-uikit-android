package com.cometchat.uikit.kotlin.presentation.shared.messagebubble.markdown

import android.text.Layout
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.kotlin.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-58494 (QA RTL_029): a message with no letters ("123 + 456 = 579 !") reads left to right in an
 * RTL chat instead of taking the RTL layout and showing backwards. Text with a letter still follows
 * its first letter.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class LetterlessTextLtrTest {

    /** Renders [markdown] into an RTL container, lays it out at 1080 px, hands the views over. */
    private fun renderRtl(markdown: String, check: (LinearLayout) -> Unit) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val container = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            }
            activity.setContentView(container)
            container.layoutDirection = View.LAYOUT_DIRECTION_RTL
            MarkdownViewRenderer.render(container, markdown)
            ShadowLooper.idleMainLooper()
            container.measure(
                View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            container.layout(0, 0, 1080, container.measuredHeight)
            check(container)
        }
        scenario.close()
    }

    private fun LinearLayout.paragraph(): TextView = getChildAt(0) as TextView

    @Test
    fun digitsAndSymbolsOnly_inAnRtlChat_readLeftToRight() = renderRtl("123 + 456 = 579 !") { container ->
        val text = container.paragraph()
        assertEquals("123 + 456 = 579 !", text.text.toString())
        assertEquals(View.TEXT_DIRECTION_FIRST_STRONG_LTR, text.textDirection)
        assertEquals(Layout.DIR_LEFT_TO_RIGHT, text.layout.getParagraphDirection(0))
    }

    @Test
    fun arabicMessage_inAnRtlChat_staysRightToLeft() = renderRtl("مرحبا 123") { container ->
        assertEquals(Layout.DIR_RIGHT_TO_LEFT, container.paragraph().layout.getParagraphDirection(0))
    }

    @Test
    fun englishMessage_inAnRtlChat_staysLeftToRight() = renderRtl("Hello 123") { container ->
        assertEquals(Layout.DIR_LEFT_TO_RIGHT, container.paragraph().layout.getParagraphDirection(0))
    }

    @Test
    fun digitsOnlyListItem_inAnRtlChat_readsLeftToRight() = renderRtl("- 10 + 20 = 30") { container ->
        val row = container.getChildAt(0) as LinearLayout
        val item = row.getChildAt(1) as TextView
        assertEquals(Layout.DIR_LEFT_TO_RIGHT, item.layout.getParagraphDirection(0))
    }

    @Test
    fun textBubbleFallbackTextView_inAnRtlChat_readsDigitsLeftToRight() {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val container = LinearLayout(activity).apply { layoutDirection = View.LAYOUT_DIRECTION_RTL }
            activity.setContentView(container)
            val root = LayoutInflater.from(activity).inflate(R.layout.cometchat_text_bubble, container, false)
            container.addView(root)
            val fallback = root.findViewById<TextView>(R.id.cometchat_text_bubble_text_view)
            fallback.visibility = View.VISIBLE
            fallback.text = "123 + 456 = 579 !"
            ShadowLooper.idleMainLooper()
            container.measure(
                View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            container.layout(0, 0, 1080, container.measuredHeight)
            assertEquals(View.TEXT_DIRECTION_FIRST_STRONG_LTR, fallback.textDirection)
            assertEquals(Layout.DIR_LEFT_TO_RIGHT, fallback.layout.getParagraphDirection(0))
        }
        scenario.close()
    }
}
