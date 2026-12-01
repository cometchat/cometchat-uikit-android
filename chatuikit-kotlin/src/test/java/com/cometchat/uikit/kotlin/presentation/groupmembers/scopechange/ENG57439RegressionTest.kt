package com.cometchat.uikit.kotlin.presentation.groupmembers.scopechange

import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.GroupMember
import com.cometchat.uikit.kotlin.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-57439 — Views: in RTL the Change Role (scope change) sheet keeps its radio buttons on the
 * left edge, with the Arabic labels on the right, far from them.
 *
 * `cometchat_list_scope_change_item_radio.xml` lays a row out label first (weight 1), radio
 * last, so the radio sits at the row's end: right in LTR, left in RTL.
 *
 * Expected (ticket; storybook Base Components / Dialog / Info Selection Dialogs / Change Scope):
 * the radio sits at the row's start with its label after it, so in RTL the radio is on the
 * right and the label to its left.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xxhdpi")
class ENG57439RegressionTest {

    private data class Row(val labelLeft: Int, val labelRight: Int, val radioLeft: Int, val radioRight: Int)

    /** Renders the scope change sheet content in a 1080 px host with [direction]; returns each role row's bounds. */
    private fun render(direction: Int): List<Row> {
        val rows = mutableListOf<Row>()
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val host = FrameLayout(activity).apply { layoutDirection = direction }
            activity.setContentView(host)
            val sheet = CometChatScopeChange(activity).apply {
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
            host.addView(sheet)
            val group = mock<Group>().also { whenever(it.scope).thenReturn(CometChatConstants.SCOPE_ADMIN) }
            val member = mock<GroupMember>().also { whenever(it.scope).thenReturn(CometChatConstants.SCOPE_PARTICIPANT) }
            sheet.setRoleData(group, member)
            repeat(2) {
                ShadowLooper.idleMainLooper()
                host.measure(
                    View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                )
                host.layout(0, 0, 1080, host.measuredHeight)
            }
            val list = sheet.findViewById<RecyclerView>(R.id.recyclerView)
            for (i in 0 until list.childCount) {
                val item = list.getChildAt(i)
                val label = item.findViewById<View>(R.id.textViewRole)
                val radio = item.findViewById<View>(R.id.radioButton)
                rows += Row(label.left, label.right, radio.left, radio.right)
            }
        }
        scenario.close()
        return rows
    }

    @Test
    fun `RTL - radio sits on the right of the row with its label to its left`() {
        val rows = render(View.LAYOUT_DIRECTION_RTL)
        assertEquals("ENG-57439: the sheet should list 3 roles", 3, rows.size)
        rows.forEachIndexed { i, r ->
            assertTrue(
                "ENG-57439 [RTL row $i]: the radio button is on the left of the Change Role sheet, " +
                    "not on the right next to its label — radio x=${r.radioLeft}..${r.radioRight}, " +
                    "label x=${r.labelLeft}..${r.labelRight}",
                r.radioLeft >= r.labelRight
            )
        }
    }

    @Test
    fun `LTR - radio sits on the left of the row with its label to its right`() {
        val rows = render(View.LAYOUT_DIRECTION_LTR)
        assertEquals("ENG-57439: the sheet should list 3 roles", 3, rows.size)
        rows.forEachIndexed { i, r ->
            assertTrue(
                "ENG-57439 [LTR row $i]: the radio button is at the row's end, not at its start " +
                    "before the label as the storybook shows — radio x=${r.radioLeft}..${r.radioRight}, " +
                    "label x=${r.labelLeft}..${r.labelRight}",
                r.radioRight <= r.labelLeft
            )
        }
    }
}
