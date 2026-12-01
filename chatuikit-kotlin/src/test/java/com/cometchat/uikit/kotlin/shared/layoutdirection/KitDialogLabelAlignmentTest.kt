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
 * ENG-57197 (option A, part 3): labels the kit draws in dialogs and screens (flag dialog,
 * Create Poll, schedule view, thread header, AI chat history header) sit at the component's
 * start, so an English label in an RTL screen sits on the right and keeps its own reading
 * order. Centred empty/error states and dialog buttons are not touched.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class KitDialogLabelAlignmentTest {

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
    fun flagMessageDialog_description_alignsToTheDialogStart() =
        assertViewStart(R.layout.cometchat_flag_message_dialog, R.id.tv_description)

    @Test
    fun legacyFlagMessageLayout_description_alignsToTheDialogStart() =
        assertViewStart(R.layout.comet_chat_flag_message, R.id.tv_description)

    @Test
    fun createPoll_titleQuestionAndOptionsLabels_alignToTheScreenStart() =
        assertViewStart(R.layout.cometchat_create_poll, R.id.tvTitle, R.id.tvQuestion, R.id.tvOptions)

    @Test
    fun scheduleView_labels_alignToTheStart() =
        assertViewStart(R.layout.cometchat_schedule_view, R.id.duration, R.id.schedule_time, R.id.time_zone_text)

    @Test
    fun threadHeader_replyCount_alignsToTheStart() =
        assertViewStart(R.layout.cometchat_thread_header, R.id.tv_replies)

    @Test
    fun aiChatHistory_header_alignsToTheStart() =
        assertViewStart(R.layout.cometchat_ai_assistant_chat_history, R.id.tv_chat_history)

    @Test
    fun centredStates_stayCentred() = inflateAttached(R.layout.cometchat_ai_assistant_chat_history) { root ->
        listOf(R.id.tv_empty_title, R.id.tv_empty_subtitle, R.id.tv_error_title, R.id.tv_error_subtitle).forEach { id ->
            assertEquals(
                root.resources.getResourceEntryName(id),
                View.TEXT_ALIGNMENT_CENTER,
                root.findViewById<TextView>(id).textAlignment,
            )
        }
    }

    /** Where a short [text] is drawn in [id] of [layout], as (lineLeft, lineRight, contentWidth). */
    private fun lineBounds(layout: Int, id: Int, text: String, direction: Int): Triple<Float, Float, Int> {
        var result: Triple<Float, Float, Int>? = null
        inflateAttached(layout, direction) { root ->
            val label = root.findViewById<TextView>(id)
            label.text = text
            val w = View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY)
            val h = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            root.measure(w, h)
            root.layout(0, 0, root.measuredWidth, root.measuredHeight)
            val textLayout = label.layout
            val contentWidth = label.width - label.totalPaddingLeft - label.totalPaddingRight
            result = Triple(textLayout.getLineLeft(0), textLayout.getLineRight(0), contentWidth)
        }
        return result!!
    }

    /** The behaviour, not just the attribute: English is drawn at the right edge in RTL, the left edge in LTR. */
    private fun assertDrawnAtStart(layout: Int, id: Int, english: String) {
        val (rtlLeft, rtlRight, rtlWidth) = lineBounds(layout, id, english, View.LAYOUT_DIRECTION_RTL)
        assertTrue("box must be wider than the text", rtlWidth > rtlRight - rtlLeft + 100)
        assertEquals("RTL: '$english' ends at the box's right edge", rtlWidth.toFloat(), rtlRight, 1f)

        val (ltrLeft, _, _) = lineBounds(layout, id, english, View.LAYOUT_DIRECTION_LTR)
        assertEquals("LTR: '$english' starts at the box's left edge", 0f, ltrLeft, 1f)
    }

    @Test
    fun englishFlagDescription_isDrawnAtTheDialogStart_inBothDirections() =
        assertDrawnAtStart(R.layout.cometchat_flag_message_dialog, R.id.tv_description, "Why report?")

    @Test
    fun englishCreatePollQuestionLabel_isDrawnAtTheStart_inBothDirections() =
        assertDrawnAtStart(R.layout.cometchat_create_poll, R.id.tvQuestion, "Question")

    @Test
    fun englishReplyCount_isDrawnAtTheStart_inBothDirections() =
        assertDrawnAtStart(R.layout.cometchat_thread_header, R.id.tv_replies, "3 replies")

    @Test
    fun englishChatHistoryHeader_isDrawnAtTheStart_inBothDirections() =
        assertDrawnAtStart(R.layout.cometchat_ai_assistant_chat_history, R.id.tv_chat_history, "Chat History")

    @Test
    fun arabicFlagDescription_staysAtTheDialogStart_inRtl() {
        val (_, right, width) = lineBounds(
            R.layout.cometchat_flag_message_dialog, R.id.tv_description, "لماذا الإبلاغ؟", View.LAYOUT_DIRECTION_RTL,
        )
        assertEquals("RTL: Arabic ends at the box's right edge", width.toFloat(), right, 1f)
    }
}
