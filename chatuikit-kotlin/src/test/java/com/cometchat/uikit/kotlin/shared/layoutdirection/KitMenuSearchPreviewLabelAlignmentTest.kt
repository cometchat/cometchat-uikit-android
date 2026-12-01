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
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-57196 (option A, part 2): text the kit draws in menus, search, the emoji keyboard, the
 * scope picker and the composer's reply/edit preview strip sits at the component's start, so
 * an English label in an RTL screen sits on the right, next to its icon, and keeps its own
 * reading order. Centred empty and error states are not touched.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class KitMenuSearchPreviewLabelAlignmentTest {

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
    fun popupMenuRow_label_alignsToTheMenuStart() =
        assertViewStart(R.layout.cometchat_popup_menu_row, R.id.menu_item)

    @Test
    fun search_sectionHeaders_alignToTheStart() =
        assertViewStart(R.layout.cometchat_search, R.id.tv_conversations_header, R.id.tv_messages_header)

    @Test
    fun emojiKeyboard_categoryName_alignsToTheStart() =
        assertViewStart(R.layout.cometchat_emoji_container, R.id.category_name)

    @Test
    fun scopeChange_roleLabel_alignsToTheStart() =
        assertViewStart(R.layout.cometchat_list_scope_change_item_radio, R.id.textViewRole)

    @Test
    fun composer_replyAndEditPreviewStrip_alignsToTheStart() = assertViewStart(
        R.layout.cometchat_message_composer,
        R.id.tvMessagePreviewTitle,
        R.id.tvMessagePreviewSubtitle,
        R.id.tvEditPreviewTitle,
        R.id.tvEditPreviewMessage,
    )

    @Test
    fun messagePreview_titleAndSubtitle_alignToTheStart() =
        assertViewStart(R.layout.cometchat_message_preview, R.id.tv_message_layout_title, R.id.tv_message_layout_subtitle)

    @Test
    fun search_centredStates_stayCentred() = inflateAttached(R.layout.cometchat_search) { root ->
        listOf(
            R.id.tv_initial_state_title, R.id.tv_initial_state_subtitle,
            R.id.tv_empty_state_title, R.id.tv_empty_state_subtitle,
            R.id.tv_error_state_title, R.id.tv_error_state_subtitle,
        ).forEach { id ->
            val view = root.findViewById<TextView>(id)
            val name = root.resources.getResourceEntryName(id)
            assertEquals("$name keeps gravity alignment", View.TEXT_ALIGNMENT_GRAVITY, view.textAlignment)
            assertEquals("$name stays centred", android.view.Gravity.CENTER_HORIZONTAL, view.gravity and android.view.Gravity.HORIZONTAL_GRAVITY_MASK)
        }
    }

    /** Where [text] is drawn in [id] of [layout], as (lineLeft per line, lineRight per line, contentWidth). */
    private fun lineBounds(
        layout: Int,
        id: Int,
        text: String,
        direction: Int,
    ): Triple<List<Float>, List<Float>, Int> {
        var result: Triple<List<Float>, List<Float>, Int>? = null
        inflateAttached(layout, direction) { root ->
            val label = root.findViewById<TextView>(id)
            label.visibility = View.VISIBLE
            generateSequence(label.parent as? View) { it.parent as? View }.forEach { it.visibility = View.VISIBLE }
            label.text = text
            val w = View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY)
            val h = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            root.measure(w, h)
            root.layout(0, 0, root.measuredWidth, root.measuredHeight)
            val textLayout = label.layout
            val contentWidth = label.width - label.totalPaddingLeft - label.totalPaddingRight
            result = Triple(
                (0 until textLayout.lineCount).map { textLayout.getLineLeft(it) },
                (0 until textLayout.lineCount).map { textLayout.getLineRight(it) },
                contentWidth,
            )
        }
        return result!!
    }

    /** The behaviour, not just the attribute: English is drawn at the right edge in RTL, the left edge in LTR. */
    private fun assertDrawnAtStart(layout: Int, id: Int, english: String) {
        val (rtlLefts, rtlRights, rtlWidth) = lineBounds(layout, id, english, View.LAYOUT_DIRECTION_RTL)
        assertTrue("box ($rtlWidth) must be wider than the text", rtlWidth > rtlRights[0] - rtlLefts[0] + 100)
        rtlRights.forEachIndexed { line, right ->
            assertEquals("RTL: '$english' line $line ends at the box's right edge", rtlWidth.toFloat(), right, 1f)
        }

        val (ltrLefts, _, _) = lineBounds(layout, id, english, View.LAYOUT_DIRECTION_LTR)
        ltrLefts.forEachIndexed { line, left ->
            assertEquals("LTR: '$english' line $line starts at the box's left edge", 0f, left, 1f)
        }
    }

    @Test
    fun englishMenuItem_isDrawnAtTheMenuStart_inBothDirections() =
        assertDrawnAtStart(R.layout.cometchat_popup_menu_row, R.id.menu_item, "Reply")

    @Test
    fun englishSearchHeader_isDrawnAtTheStart_inBothDirections() =
        assertDrawnAtStart(R.layout.cometchat_search, R.id.tv_messages_header, "Messages")

    @Test
    fun englishEmojiCategory_isDrawnAtTheStart_inBothDirections() =
        assertDrawnAtStart(R.layout.cometchat_emoji_container, R.id.category_name, "Smileys")

    @Test
    fun englishScopeRole_isDrawnAtTheStart_inBothDirections() =
        assertDrawnAtStart(R.layout.cometchat_list_scope_change_item_radio, R.id.textViewRole, "Moderator")

    @Test
    fun englishReplyPreviewTitle_isDrawnAtTheStart_inBothDirections() =
        assertDrawnAtStart(R.layout.cometchat_message_composer, R.id.tvMessagePreviewTitle, "John Doe")

    @Test
    fun englishReplyPreviewSubtitle_isDrawnAtTheStart_inBothDirections() =
        assertDrawnAtStart(R.layout.cometchat_message_composer, R.id.tvMessagePreviewSubtitle, "Hey there")

    @Test
    fun englishEditPreviewTitle_isDrawnAtTheStart_inBothDirections() =
        assertDrawnAtStart(R.layout.cometchat_message_composer, R.id.tvEditPreviewTitle, "Edit Message")

    @Test
    fun englishEditPreviewMessage_isDrawnAtTheStart_inBothDirections() =
        assertDrawnAtStart(R.layout.cometchat_message_composer, R.id.tvEditPreviewMessage, "Hey there")

    @Test
    fun englishMessagePreviewSubtitle_isDrawnAtTheStart_inBothDirections() =
        assertDrawnAtStart(R.layout.cometchat_message_preview, R.id.tv_message_layout_subtitle, "Hey there")

    // Native graphics so the long name really wraps (the legacy shadow never breaks lines).
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Test
    fun wrappedEnglishMessagePreviewTitle_everyLineSitsAtTheStart_inRtl() {
        val name = "Alexander Maximilian Montgomery-Fitzgerald ".repeat(4).trim()
        val (lefts, rights, width) = lineBounds(
            R.layout.cometchat_message_preview, R.id.tv_message_layout_title, name, View.LAYOUT_DIRECTION_RTL,
        )
        assertTrue("title should wrap, has ${rights.size} line(s)", rights.size >= 2)
        rights.forEachIndexed { line, right ->
            assertEquals("RTL: line $line ends at the title's right edge (lefts=$lefts)", width.toFloat(), right, 1f)
        }
    }

    @Test
    fun arabicMenuItem_staysAtTheMenuStart_inRtl() {
        val (_, rights, width) = lineBounds(
            R.layout.cometchat_popup_menu_row, R.id.menu_item, "رد", View.LAYOUT_DIRECTION_RTL,
        )
        assertEquals("RTL: Arabic ends at the box's right edge", width.toFloat(), rights[0], 1f)
    }
}
