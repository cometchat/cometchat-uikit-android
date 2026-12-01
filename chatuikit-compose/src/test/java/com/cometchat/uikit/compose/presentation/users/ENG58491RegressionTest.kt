package com.cometchat.uikit.compose.presentation.users

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.R
import com.cometchat.uikit.compose.presentation.users.ui.CometChatUsers
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.viewmodel.CometChatUsersViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * ENG-58491: in MULTIPLE selection the Users toolbar draws the ✓ (submit selection) even when no
 * `onSelection` callback is set, so tapping it does nothing (Add Members in the master apps).
 * The ✓ must be drawn only when `onSelection` is set.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class ENG58491RegressionTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    private fun user() = mock<User>().also {
        whenever(it.uid).thenReturn("cometchat-uid-5"); whenever(it.name).thenReturn("John Paul")
    }

    /** Users in MULTIPLE selection with one user selected; returns how many ✓ buttons are drawn. */
    private fun submitTickCount(onSelection: ((List<User>) -> Unit)?): Int {
        val vm: CometChatUsersViewModel = UsersTestVm.build()
        rule.setContent {
            CometChatTheme {
                CometChatUsers(
                    usersViewModel = vm,
                    selectionMode = UIKitConstants.SelectionMode.MULTIPLE,
                    onSelection = onSelection
                )
            }
        }
        rule.runOnIdle { vm.selectUser(user(), UIKitConstants.SelectionMode.MULTIPLE) }
        shadowOf(Looper.getMainLooper()).idle(); rule.waitForIdle()
        val label = rule.activity.getString(R.string.cometchat_a11y_submit_selection_of_users, 1)
        return rule.onAllNodesWithContentDescription(label).fetchSemanticsNodes().size
    }

    @Test
    fun multipleSelection_withoutOnSelection_hidesSubmitTick() {
        assertEquals(
            "ENG-58491: Users toolbar draws the ✓ (submit selection) with no onSelection set — tapping it adds no one",
            0, submitTickCount(onSelection = null)
        )
    }

    @Test
    fun multipleSelection_withOnSelection_showsSubmitTick() {
        assertEquals("ENG-58491: ✓ must stay drawn when onSelection is set", 1, submitTickCount(onSelection = {}))
    }
}
