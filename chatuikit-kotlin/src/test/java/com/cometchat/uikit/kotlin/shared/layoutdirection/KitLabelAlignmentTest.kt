package com.cometchat.uikit.kotlin.shared.layoutdirection

import android.view.LayoutInflater
import android.view.View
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
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-57186 (option A, part 1): text the kit draws in list rows sits at the row's start,
 * so an English label in an RTL screen sits on the right, next to the avatar or icon, and
 * keeps its own reading order. Message content is not touched here.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class KitLabelAlignmentTest {

    /** Inflates [layout] into an attached container in [direction], then hands the root to [check]. */
    private fun inflateAttached(
        layout: Int,
        direction: Int = View.LAYOUT_DIRECTION_LTR,
        check: (View) -> Unit,
    ) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        var root: View? = null
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val container = FrameLayout(activity)
            activity.setContentView(container)
            container.layoutDirection = direction
            LayoutInflater.from(activity).inflate(layout, container, true)
            root = container
        }
        ShadowLooper.idleMainLooper()
        scenario.onActivity { check(root!!) }
        scenario.close()
    }

    private fun assertViewStart(layout: Int, vararg ids: Int) = inflateAttached(layout) { root ->
        ids.forEach { id ->
            assertEquals(
                "${root.resources.getResourceEntryName(id)} in ${root.resources.getResourceEntryName(layout)}",
                View.TEXT_ALIGNMENT_VIEW_START,
                root.findViewById<TextView>(id).textAlignment,
            )
        }
    }

    @Test
    fun savedMessageRow_titleAndPreview_alignToTheRowStart() =
        assertViewStart(R.layout.cometchat_saved_message_item, R.id.saved_item_title, R.id.saved_item_preview)

    @Test
    fun aiChatHistoryRow_alignsToTheRowStart() =
        assertViewStart(R.layout.cometchat_ai_assistant_chat_history_item, R.id.tv_message_text)

    @Test
    fun groupMemberScopeText_alignsToItsStart() =
        assertViewStart(R.layout.cometchat_group_member_list_item, R.id.cometchat_scope_text)

    @Test
    fun aiOptionTitle_alignsToTheRowStart() =
        assertViewStart(R.layout.cometchat_ai_option_item, R.id.tvOptionTitle)

    @Test
    fun actionListText_alignsToTheRowStart() =
        assertViewStart(R.layout.cometchat_action_list_item, R.id.text)

    /**
     * The behaviour, not just the attribute: a short English title in an RTL row is drawn at
     * the right edge of its full-width box, and in an LTR row at the left edge.
     */
    @Test
    fun englishSavedTitle_isDrawnAtTheRowStart_inBothDirections() {
        fun lineBounds(direction: Int): Triple<Float, Float, Int> {
            var result: Triple<Float, Float, Int>? = null
            inflateAttached(R.layout.cometchat_saved_message_item, direction) { root ->
                val title = root.findViewById<TextView>(R.id.saved_item_title)
                title.text = "George Alan"
                val w = View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY)
                val h = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                root.measure(w, h)
                root.layout(0, 0, root.measuredWidth, root.measuredHeight)
                val layout = title.layout
                val contentWidth = title.width - title.totalPaddingLeft - title.totalPaddingRight
                result = Triple(layout.getLineLeft(0), layout.getLineRight(0), contentWidth)
            }
            return result!!
        }

        val (rtlLeft, rtlRight, rtlWidth) = lineBounds(View.LAYOUT_DIRECTION_RTL)
        assertTrue("box must be wider than the text", rtlWidth > rtlRight - rtlLeft + 100)
        assertEquals("RTL: English title ends at the box's right edge", rtlWidth.toFloat(), rtlRight, 1f)

        val (ltrLeft, _, _) = lineBounds(View.LAYOUT_DIRECTION_LTR)
        assertEquals("LTR: English title starts at the box's left edge", 0f, ltrLeft, 1f)
    }
}
