package com.cometchat.uikit.compose.presentation.groupmembers

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.GroupMember
import com.cometchat.uikit.compose.R
import com.cometchat.uikit.compose.presentation.groupmembers.ui.CometChatGroupMembers
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.state.DialogState
import com.cometchat.uikit.core.viewmodel.CometChatGroupMembersViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import androidx.test.ext.junit.runners.AndroidJUnit4

/**
 * The Change Role sheet labels its rows from string resources, so the default
 * (English) locale still shows Admin / Moderator / Participant.
 * Arabic is covered by [ENG57441RegressionTest].
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "en")
class ScopeChangeSheetRoleNamesTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private fun group() = mock<Group>().also {
        whenever(it.guid).thenReturn("scopesheet-guid")
        whenever(it.scope).thenReturn("admin")
        whenever(it.owner).thenReturn("owner-uid")
    }

    private fun member() = mock<GroupMember>().also {
        whenever(it.uid).thenReturn("scopesheet-uid")
        whenever(it.name).thenReturn("Member")
        whenever(it.scope).thenReturn("participant")
    }

    private fun showScopeSheet(vm: CometChatGroupMembersViewModel, member: GroupMember) {
        val f = vm.javaClass.getDeclaredField("_dialogState").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        (f.get(vm) as MutableStateFlow<DialogState>).value = DialogState.SelectScope(member, "participant")
        shadowOf(Looper.getMainLooper()).idle(); rule.waitForIdle()
    }

    @Test
    fun changeRoleSheet_showsRoleNamesInEnglish() {
        val vm = GroupMembersTestVm.build()
        rule.setContent { CometChatTheme { CometChatGroupMembers(group = group(), viewModel = vm) } }
        showScopeSheet(vm, member())

        val title = rule.activity.resources.getString(R.string.cometchat_scope_change)
        assertTrue(
            "Change Role sheet not shown",
            rule.onAllNodesWithText(title, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        )
        listOf("Admin", "Moderator", "Participant").forEach { name ->
            assertEquals(
                "role row '$name'",
                1,
                rule.onAllNodesWithText(name, useUnmergedTree = true).fetchSemanticsNodes().size
            )
        }
    }
}
