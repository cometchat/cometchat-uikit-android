package com.cometchat.uikit.compose.presentation.groupmembers

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.GroupMember
import com.cometchat.uikit.compose.presentation.groupmembers.ui.CometChatGroupMembers
import com.cometchat.uikit.compose.theme.CometChatTheme
import kotlinx.coroutines.Dispatchers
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

/**
 * ENG-57439 — Compose: in RTL the Change Role (scope change) sheet keeps its radio buttons on
 * the left edge.
 *
 * `ScopeChangeBottomSheet` in `CometChatGroupMembers.kt` lays each row out label first
 * (weight 1f), RadioButton last, so the radio sits at the row's end: right in LTR, left in RTL.
 *
 * Expected (ticket; storybook Base Components / Dialog / Info Selection Dialogs / Change Scope):
 * the radio sits at the row's start with its label after it, so in RTL the radio is on the
 * right and the label to its left.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xxhdpi")
class ENG57439RegressionTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private val labels = listOf("Admin", "Moderator", "Participant")

    /** Opens the scope change sheet under [direction]; returns (label, radio) bounds per role row. */
    private fun render(direction: LayoutDirection): List<Pair<Rect, Rect>> {
        val vm = GroupMembersTestVm.build()
        val group = mock<Group>().also {
            whenever(it.guid).thenReturn("eng57439-guid")
            whenever(it.scope).thenReturn(CometChatConstants.SCOPE_ADMIN)
        }
        val member = mock<GroupMember>().also {
            whenever(it.uid).thenReturn("eng57439-uid")
            whenever(it.name).thenReturn("Member")
            whenever(it.scope).thenReturn(CometChatConstants.SCOPE_PARTICIPANT)
        }
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                CometChatTheme { CometChatGroupMembers(group = group, viewModel = vm) }
            }
        }
        rule.runOnIdle { vm.showScopeSelection(member) }
        shadowOf(Looper.getMainLooper()).idle()
        rule.waitForIdle()

        val radios = rule.onAllNodes(
            SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton), useUnmergedTree = true
        ).fetchSemanticsNodes().map { it.boundsInRoot }
        assertEquals("ENG-57439: the sheet should show 3 radio buttons", 3, radios.size)
        return labels.mapIndexed { i, text ->
            rule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot to radios[i]
        }
    }

    @Test
    fun `RTL - radio sits on the right of the row with its label to its left`() {
        render(LayoutDirection.Rtl).forEachIndexed { i, (label, radio) ->
            assertTrue(
                "ENG-57439 [RTL row ${labels[i]}]: the radio button is on the left of the Change Role sheet, " +
                    "not on the right next to its label — radio x=${radio.left}..${radio.right}, " +
                    "label x=${label.left}..${label.right}",
                radio.left >= label.right
            )
        }
    }

    @Test
    fun `LTR - radio sits on the left of the row with its label to its right`() {
        render(LayoutDirection.Ltr).forEachIndexed { i, (label, radio) ->
            assertTrue(
                "ENG-57439 [LTR row ${labels[i]}]: the radio button is at the row's end, not at its start " +
                    "before the label as the storybook shows — radio x=${radio.left}..${radio.right}, " +
                    "label x=${label.left}..${label.right}",
                radio.right <= label.left
            )
        }
    }
}
