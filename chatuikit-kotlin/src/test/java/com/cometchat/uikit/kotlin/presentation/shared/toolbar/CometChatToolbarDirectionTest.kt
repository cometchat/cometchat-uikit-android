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
 * ENG-57456: the selection-count view in [CometChatToolbar] follows the kit direction like the
 * title: start-aligned, with its 4dp start gap and 16dp end gap mirrored in RTL.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xxhdpi")
class CometChatToolbarDirectionTest {

    /** Lays out a toolbar in selection mode inside a kit root resolved to [direction]. */
    private fun selectionCountView(direction: Int, check: (TextView, ViewGroup) -> Unit) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val host = FrameLayout(activity).apply { layoutDirection = direction }
            activity.setContentView(host)
            val toolbar = CometChatToolbar(activity).apply {
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                )
                setSelectionMode(true)
                setSelectionCount(3)
            }
            host.addView(toolbar)
            ShadowLooper.idleMainLooper()
            host.measure(
                View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            host.layout(0, 0, 1080, host.measuredHeight)

            val row = toolbar.getChildAt(0) as ViewGroup
            val count = (0 until row.childCount).map { row.getChildAt(it) }
                .filterIsInstance<TextView>().first { it.visibility == View.VISIBLE }
            check(count, row)
        }
        scenario.close()
    }

    @Test
    fun selectionCount_rtlKit_gapsMirror() = selectionCountView(View.LAYOUT_DIRECTION_RTL) { count, _ ->
        assertTrue("count paddingLeft=${count.paddingLeft} should be the 16dp end gap", count.paddingLeft > count.paddingRight)
        assertEquals(View.TEXT_ALIGNMENT_VIEW_START, count.textAlignment)
    }

    @Test
    fun selectionCount_ltrKit_gapsUnchanged() = selectionCountView(View.LAYOUT_DIRECTION_LTR) { count, _ ->
        assertTrue("count paddingRight=${count.paddingRight} should be the 16dp end gap", count.paddingRight > count.paddingLeft)
        assertEquals(View.TEXT_ALIGNMENT_VIEW_START, count.textAlignment)
    }

    @Test
    fun selectionCount_rtlKit_sitsAtTheRightEdge() = selectionCountView(View.LAYOUT_DIRECTION_RTL) { count, row ->
        val textStart = row.left + count.left + count.compoundPaddingLeft
        val textLeft = textStart + count.layout.getLineLeft(0)
        val textRight = textStart + count.layout.getLineRight(0)
        val contentLeft = row.left + row.paddingLeft
        val contentRight = row.right - row.paddingRight
        assertTrue(
            "count \"${count.text}\" drawn at $textLeft..$textRight, content $contentLeft..$contentRight; expected at the right (start) edge",
            contentRight - textRight < textLeft - contentLeft
        )
    }
}
