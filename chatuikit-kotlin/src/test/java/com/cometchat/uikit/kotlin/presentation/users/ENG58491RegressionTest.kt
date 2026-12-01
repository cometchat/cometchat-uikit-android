package com.cometchat.uikit.kotlin.presentation.users

import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.models.User
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.shared.toolbar.CometChatToolbar
import com.cometchat.uikit.kotlin.presentation.users.ui.CometChatUsers
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * ENG-58491: in MULTIPLE selection the Users toolbar shows the ✓ (submit selection) even when no
 * `onSelection` callback is set, so tapping it does nothing (Add Members in the master apps).
 * The ✓ must show only when `onSelection` is set.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class ENG58491RegressionTest {

    private fun user() = mock<User>().also {
        whenever(it.uid).thenReturn("cometchat-uid-5"); whenever(it.name).thenReturn("John Paul")
    }

    /** Users in MULTIPLE selection with one user selected; returns the toolbar's ✓ visibility. */
    private fun submitIconVisibility(configure: (CometChatUsers) -> Unit): Int {
        var visibility = -1
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val users = CometChatUsers(activity)
            val container = FrameLayout(activity)
            container.addView(users, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
            activity.setContentView(container)
            shadowOf(Looper.getMainLooper()).idle()
            users.setSelectionMode(UIKitConstants.SelectionMode.MULTIPLE)
            configure(users)
            users.selectUser(user(), UIKitConstants.SelectionMode.MULTIPLE)
            shadowOf(Looper.getMainLooper()).idle()

            val toolbar = findToolbar(users)
            val submit = CometChatToolbar::class.java.getDeclaredField("submitIconView")
                .apply { isAccessible = true }.get(toolbar) as ImageView
            visibility = submit.visibility
        }
        scenario.close()
        return visibility
    }

    private fun findToolbar(view: View): CometChatToolbar? {
        if (view is CometChatToolbar) return view
        if (view is ViewGroup) for (i in 0 until view.childCount) findToolbar(view.getChildAt(i))?.let { return it }
        return null
    }

    @Test
    fun multipleSelection_withoutOnSelection_hidesSubmitTick() {
        val visibility = submitIconVisibility { }
        assertEquals(
            "ENG-58491: Users toolbar shows the ✓ (submit selection) with no onSelection set — tapping it adds no one",
            View.GONE, visibility
        )
    }

    @Test
    fun multipleSelection_withOnSelection_showsSubmitTick() {
        val visibility = submitIconVisibility { it.setOnSelection { } }
        assertEquals("ENG-58491: ✓ must stay visible when onSelection is set", View.VISIBLE, visibility)
    }
}
