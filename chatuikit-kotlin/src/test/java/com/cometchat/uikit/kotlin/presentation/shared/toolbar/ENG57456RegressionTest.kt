package com.cometchat.uikit.kotlin.presentation.shared.toolbar

import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.kotlin.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-57456 — Views: the kit toolbar title does not follow the kit direction.
 *
 * `CometChatConversations` / `CometChatCallLogs` draw their title row with [CometChatToolbar], and
 * the kit direction is applied by setting `layoutDirection` on the component root
 * (`CometChatLayoutDirectionResolver.apply`). The title is a full-width `TextView`
 * (width 0, weight 1) with no `textAlignment`, so its text is placed by its own paragraph
 * direction: an English "Chats" stays on the left in an RTL kit and an Arabic title stays on the
 * right in an LTR kit. Its 16dp end gap is set with absolute `setPadding(0, 0, 16dp, 0)`, so it
 * does not mirror either.
 *
 * Expected (ticket ENG-57456 comment of 18 Nov + Compose toolbar, which mirrors): a kit component
 * follows the kit direction, so the title sits at the start edge of the toolbar — the right in
 * RTL, the left in LTR — whatever the language of the title.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xxhdpi")
class ENG57456RegressionTest {

    private companion object {
        const val WIDTH = 1080
    }

    private class Title(
        /** Left / right edge of the drawn title text, in toolbar coordinates. */
        val textLeft: Float,
        val textRight: Float,
        /** Left / right edge of the toolbar's content area (inside its 16dp padding). */
        val contentLeft: Int,
        val contentRight: Int,
        val paddingLeft: Int,
        val paddingRight: Int
    )

    /** Lays out a toolbar showing [title] inside a kit root resolved to [direction]. */
    private fun render(direction: Int, title: String): Title {
        var result: Title? = null
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            // Stands in for the component root the kit direction is applied to.
            val host = FrameLayout(activity).apply { layoutDirection = direction }
            activity.setContentView(host)
            val toolbar = CometChatToolbar(activity).apply {
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                )
                setTitle(title)
            }
            host.addView(toolbar)
            ShadowLooper.idleMainLooper()
            host.measure(
                View.MeasureSpec.makeMeasureSpec(WIDTH, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            host.layout(0, 0, WIDTH, host.measuredHeight)

            val row = toolbar.getChildAt(0) as ViewGroup
            val titleView = (0 until row.childCount).map { row.getChildAt(it) }
                .filterIsInstance<TextView>().first { it.text.toString() == title }
            val layout = titleView.layout
            val textStart = row.left + titleView.left + titleView.compoundPaddingLeft
            result = Title(
                textLeft = textStart + layout.getLineLeft(0),
                textRight = textStart + layout.getLineRight(0),
                contentLeft = row.left + row.paddingLeft,
                contentRight = row.right - row.paddingRight,
                paddingLeft = titleView.paddingLeft,
                paddingRight = titleView.paddingRight
            )
        }
        scenario.close()
        return result!!
    }

    @Test
    fun englishTitle_rtlKit_sitsAtTheRightEdge() {
        val t = render(View.LAYOUT_DIRECTION_RTL, "Chats")
        assertTrue(
            "ENG-57456 [RTL kit, English title]: \"Chats\" stays on the LEFT of the toolbar — " +
                "text drawn at ${t.textLeft}..${t.textRight}px, toolbar content ${t.contentLeft}..${t.contentRight}px; " +
                "expected it at the right (start) edge",
            t.contentRight - t.textRight < t.textLeft - t.contentLeft
        )
    }

    @Test
    fun arabicTitle_ltrKit_sitsAtTheLeftEdge() {
        val t = render(View.LAYOUT_DIRECTION_LTR, "الدردشات")
        assertTrue(
            "ENG-57456 [LTR kit, Arabic title]: \"الدردشات\" stays on the RIGHT of the toolbar — " +
                "text drawn at ${t.textLeft}..${t.textRight}px, toolbar content ${t.contentLeft}..${t.contentRight}px; " +
                "expected it at the left (start) edge",
            t.textLeft - t.contentLeft < t.contentRight - t.textRight
        )
    }

    @Test
    fun titleEndGap_rtlKit_isOnTheLeft() {
        val t = render(View.LAYOUT_DIRECTION_RTL, "Chats")
        assertEquals(
            "ENG-57456 [RTL kit]: the title's 16dp end gap does not mirror — " +
                "paddingLeft=${t.paddingLeft}px paddingRight=${t.paddingRight}px; expected the gap on the left (end) side",
            0, t.paddingRight
        )
    }
}
