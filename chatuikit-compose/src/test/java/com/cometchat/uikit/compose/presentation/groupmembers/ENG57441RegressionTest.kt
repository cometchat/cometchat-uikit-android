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
 * ENG-57441 — Compose Change Role sheet shows role names in English under Arabic.
 *
 * With the app locale set to Arabic, the sheet title and subtitle come from
 * `values-ar`, but the three role rows must too (cometchat_admin /
 * cometchat_moderator / cometchat_participant), as the Kotlin ScopeAdapter does.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "ar")
class ENG57441RegressionTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private fun group() = mock<Group>().also {
        whenever(it.guid).thenReturn("eng57441-guid")
        whenever(it.scope).thenReturn("admin")
        whenever(it.owner).thenReturn("owner-uid")
    }

    private fun member() = mock<GroupMember>().also {
        whenever(it.uid).thenReturn("eng57441-uid")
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
    fun changeRoleSheet_showsRoleNamesInArabic() {
        val vm = GroupMembersTestVm.build()
        rule.setContent { CometChatTheme { CometChatGroupMembers(group = group(), viewModel = vm) } }
        showScopeSheet(vm, member())

        val res = rule.activity.resources
        val title = res.getString(R.string.cometchat_scope_change)
        // Sanity: the sheet is up and resources resolve to Arabic.
        assertEquals("تغيير الصلاحيات", title)
        assertTrue(
            "Change Role sheet not shown (title '$title' missing)",
            rule.onAllNodesWithText(title, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        )

        val expected = listOf(
            "Admin" to res.getString(R.string.cometchat_admin),
            "Moderator" to res.getString(R.string.cometchat_moderator),
            "Participant" to res.getString(R.string.cometchat_participant),
        )
        val missing = expected.filter { (_, arabic) ->
            rule.onAllNodesWithText(arabic, useUnmergedTree = true).fetchSemanticsNodes().isEmpty()
        }
        val english = expected.map { it.first }.filter {
            rule.onAllNodesWithText(it, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(
            "ENG-57441: Change Role sheet role names not in Arabic — missing ${missing.map { it.second }}, " +
                "shown in English: $english",
            missing.isEmpty() && english.isEmpty()
        )
    }
}
