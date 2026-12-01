package com.cometchat.uikit.kotlin.presentation.shared.toolbar

import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.GroupMember
import com.cometchat.chat.models.User
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.groupmembers.adapter.GroupMembersAdapter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-57442: in an RTL kit the Views toolbar title ("Add Members") must sit on the right,
 * next to the back arrow, whatever language the title is in; in an LTR kit it sits on the
 * left next to the arrow. The same holds for the selection count next to the discard icon.
 * The Group Members Admin / Moderator badge must be translated like the Owner badge.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ENG57442RegressionTest {

    private fun <V : View> attached(direction: Int, create: (ComponentActivity) -> V, check: (V) -> Unit) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val container = FrameLayout(activity)
            activity.setContentView(container)
            container.layoutDirection = direction
            val view = create(activity)
            container.addView(view, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            ShadowLooper.idleMainLooper()
            container.measure(
                View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(2160, View.MeasureSpec.AT_MOST)
            )
            container.layout(0, 0, container.measuredWidth, container.measuredHeight)
            ShadowLooper.idleMainLooper()
            check(view)
        }
        scenario.close()
    }

    /** Horizontal gap in px between [icon] and the drawn text of [text], both in the toolbar row. */
    private fun gapToIcon(icon: View, text: TextView): Int {
        val line = text.layout
        val textLeft = text.left + text.totalPaddingLeft + line.getLineLeft(0)
        val textRight = text.left + text.totalPaddingLeft + line.getLineRight(0)
        return if (icon.layoutDirection == View.LAYOUT_DIRECTION_RTL) {
            (icon.left - textRight).toInt()
        } else {
            (textLeft - icon.right).toInt()
        }
    }

    private fun row(toolbar: CometChatToolbar) = toolbar.getChildAt(0) as LinearLayout

    private fun assertTitleNextToBackArrow(direction: Int, title: String) {
        attached(direction, { CometChatToolbar(it).apply { setTitle(title); setBackIconVisibility(View.VISIBLE) } }) { toolbar ->
            val back = row(toolbar).getChildAt(0) as ImageView
            val titleView = row(toolbar).getChildAt(2) as TextView
            val maxGap = (8 * toolbar.resources.displayMetrics.density).toInt() + 1
            val gap = gapToIcon(back, titleView)
            val dir = if (direction == View.LAYOUT_DIRECTION_RTL) "RTL" else "LTR"
            assertTrue(
                "$dir toolbar: title '$title' is drawn ${gap}px away from the back arrow (max ${maxGap}px), " +
                    "so it sits on the far side of the toolbar instead of next to the arrow",
                gap in 0..maxGap
            )
        }
    }

    @Test
    fun rtlToolbar_englishTitle_sitsNextToTheBackArrowOnTheRight() =
        assertTitleNextToBackArrow(View.LAYOUT_DIRECTION_RTL, "Add Members")

    @Test
    fun ltrToolbar_arabicTitle_sitsNextToTheBackArrowOnTheLeft() =
        assertTitleNextToBackArrow(View.LAYOUT_DIRECTION_LTR, "إضافة أعضاء")

    @Test
    fun rtlToolbar_selectionCount_sitsNextToTheDiscardIconOnTheRight() {
        attached(View.LAYOUT_DIRECTION_RTL, { CometChatToolbar(it).apply { setSelectionMode(true); setSelectionCount(3) } }) { toolbar ->
            val discard = row(toolbar).getChildAt(1) as ImageView
            val count = row(toolbar).getChildAt(3) as TextView
            val maxGap = (12 * toolbar.resources.displayMetrics.density).toInt() + 1
            val gap = gapToIcon(discard, count)
            assertTrue(
                "RTL toolbar: selection count '${count.text}' is drawn ${gap}px away from the discard icon (max ${maxGap}px)",
                gap in 0..maxGap
            )
        }
    }

    @Test
    @Config(qualifiers = "ar")
    fun arabicGroupMembers_adminAndModeratorBadges_areTranslated() {
        Mockito.mockStatic(CometChat::class.java).use { cometChat ->
            cometChat.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(User().apply { uid = "me"; name = "Me" })
            val group = Group().apply {
                guid = "g1"; name = "Design Team"; groupType = CometChatConstants.GROUP_TYPE_PUBLIC; owner = "owner"
            }
            val members = listOf(
                GroupMember("admin1", CometChatConstants.SCOPE_ADMIN).apply { name = "George" },
                GroupMember("mod1", CometChatConstants.SCOPE_MODERATOR).apply { name = "Sara" },
            )
            attached(View.LAYOUT_DIRECTION_RTL, { activity ->
                RecyclerView(activity).apply {
                    layoutManager = LinearLayoutManager(activity)
                    adapter = GroupMembersAdapter(activity).apply { setGroup(group); setMemberList(members) }
                }
            }) { list ->
                assertTrue("the list must show both rows", list.childCount >= 2)
                val res = list.resources
                val admin = list.getChildAt(0).findViewById<TextView>(R.id.cometchat_scope_text).text.toString()
                val moderator = list.getChildAt(1).findViewById<TextView>(R.id.cometchat_scope_text).text.toString()
                assertEquals("Arabic Group Members: Admin badge shows '$admin', not the Arabic string",
                    res.getString(R.string.cometchat_admin), admin)
                assertEquals("Arabic Group Members: Moderator badge shows '$moderator', not the Arabic string",
                    res.getString(R.string.cometchat_moderator), moderator)
            }
        }
    }
}
