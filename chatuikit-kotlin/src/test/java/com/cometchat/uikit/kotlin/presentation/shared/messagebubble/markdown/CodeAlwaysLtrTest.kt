package com.cometchat.uikit.kotlin.presentation.shared.messagebubble.markdown

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.text.Layout
import android.text.Spanned
import android.text.style.BackgroundColorSpan
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.aiassistantbubble.CustomInlineCodeSpan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-57187: code always reads left to right. Code blocks are LTR and start at the left edge in
 * an RTL chat, and inline code sits in a left-to-right isolate so it doesn't reorder the Arabic
 * sentence around it.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class CodeAlwaysLtrTest {

    private val lri = MarkdownViewRenderer.LEFT_TO_RIGHT_ISOLATE
    private val pdi = MarkdownViewRenderer.POP_DIRECTIONAL_ISOLATE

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

    @Test
    fun codeBlock_inAnRtlChat_isLaidOutLeftToRight() = renderRtl("```kotlin\n\"مرحبا\"\n}\n```") { container ->
        val block = container.getChildAt(0) as LinearLayout
        assertEquals(View.LAYOUT_DIRECTION_LTR, block.layoutDirection)
        val label = block.getChildAt(0) as TextView
        val code = block.getChildAt(1) as TextView
        assertEquals("kotlin", label.text.toString())
        // Both sit at the block's left edge, not its right.
        assertTrue("label ${label.left}..${label.right} in ${block.width}", label.left < block.width / 2)
        assertTrue("code left=${code.left}", code.left < block.width / 2)
        // A line that starts with Arabic, and a line with no strong letter, still read LTR.
        assertEquals(View.TEXT_DIRECTION_LTR, code.textDirection)
        assertEquals(Layout.DIR_LEFT_TO_RIGHT, code.layout.getParagraphDirection(0))
        assertEquals(Layout.DIR_LEFT_TO_RIGHT, code.layout.getParagraphDirection(1))
        assertEquals(0f, code.layout.getLineLeft(1), 0.5f)
    }

    @Test
    fun inlineCode_inAnArabicSentence_isWrappedInALeftToRightIsolate() =
        renderRtl("شغّل `npm run build` الآن") { container ->
            val text = (container.getChildAt(0) as TextView).text
            assertEquals("شغّل ${lri}npm run build$pdi الآن", text.toString())
            // The code background covers the code only, not the isolate marks.
            val spanned = text as Spanned
            val bg = spanned.getSpans(0, text.length, BackgroundColorSpan::class.java).single()
            assertEquals("npm run build", text.subSequence(spanned.getSpanStart(bg), spanned.getSpanEnd(bg)).toString())
            // The Arabic sentence still reads right to left.
            assertEquals(Layout.DIR_RIGHT_TO_LEFT, (container.getChildAt(0) as TextView).layout.getParagraphDirection(0))
        }

    @Test
    fun inlineCode_inListRowsAndQuotes_isIsolatedToo() =
        renderRtl("- العنصر `a.b()` هنا\n\n> اقتباس `x = 1` هنا") { container ->
            val row = container.getChildAt(0) as LinearLayout
            assertEquals("العنصر ${lri}a.b()$pdi هنا", (row.getChildAt(1) as TextView).text.toString())
            val quote = container.getChildAt(1) as LinearLayout
            assertEquals("اقتباس ${lri}x = 1$pdi هنا", (quote.getChildAt(1) as TextView).text.toString())
        }

    @Test
    fun textWithoutCode_isUnchanged() = renderRtl("مرحبا **بالعالم**") { container ->
        assertEquals("مرحبا بالعالم", (container.getChildAt(0) as TextView).text.toString())
    }

    @Test
    fun aiAssistantInlineCode_drawsAsALeftToRightParagraph() {
        val drawn = mutableListOf<String>()
        val canvas = object : Canvas(Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888)) {
            override fun drawText(text: CharSequence, start: Int, end: Int, x: Float, y: Float, paint: Paint) {
                drawn += text.subSequence(start, end).toString()
            }

            override fun drawText(text: String, start: Int, end: Int, x: Float, y: Float, paint: Paint) {
                drawn += text.substring(start, end)
            }
        }
        val text = "قبل مرحبا() بعد"
        CustomInlineCodeSpan(14, 0, 0, 4f).draw(canvas, text, 4, 11, 0f, 0, 10, 12, Paint())
        // A leading LRM (zero width) makes the code an LTR paragraph even when it starts in Arabic.
        assertEquals(listOf("‎مرحبا()"), drawn)
    }
}
