package com.cometchat.uikit.compose.presentation.shared.layoutdirection

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.DpRect
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.core.MessagesRequest
import com.cometchat.chat.models.BaseMessage
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.presentation.aiassistantchathistory.ui.CometChatAIAssistantChatHistory
import com.cometchat.uikit.compose.presentation.savedmessages.ui.CometChatSavedMessages
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.compose.theme.lightColorScheme
import com.cometchat.uikit.core.CometChatLayoutDirection
import com.cometchat.uikit.core.testutils.MockFactory
import com.cometchat.uikit.core.viewmodel.CometChatAIAssistantChatHistoryViewModel
import com.cometchat.uikit.core.viewmodel.CometChatSavedMessagesViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedConstruction
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * ENG-57186 (option A, part 1), Compose side: text the kit draws in list rows sits at the
 * row's start whatever its language, so an English label in an RTL row sits on the right.
 *
 * The rows' texts are wrap-width and placed at `Alignment.Start` of their Column/Box, which
 * follows the layout direction; that is why no production change was needed here. The proof
 * is geometric and independent of padding values: each label's RTL position mirrors its LTR
 * position (distance from the right edge in RTL == distance from the left edge in LTR), and
 * the label is narrower than the row so the check is not trivially satisfied by a full-width box.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class KitLabelStartAlignmentTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var cometChat: MockedStatic<CometChat>
    private var builders: MockedConstruction<MessagesRequest.MessagesRequestBuilder>? = null
    private var requests: MockedConstruction<MessagesRequest>? = null

    private val me = User().apply { uid = "me"; name = "Me" }

    @Before
    fun stubLoggedInUser() {
        cometChat = Mockito.mockStatic(CometChat::class.java)
        cometChat.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(me)
    }

    @After
    fun closeMocks() {
        builders?.close()
        requests?.close()
        cometChat.close()
    }

    private fun rootWidth() = composeRule.onRoot().getUnclippedBoundsInRoot().right

    /** The label's bounds in the LTR copy (top half) and the RTL copy (bottom half). */
    private fun bounds(text: String): Pair<DpRect, DpRect> {
        val nodes = composeRule.onAllNodesWithText(text, useUnmergedTree = true)
        val all = (0 until 2).map { nodes[it].getUnclippedBoundsInRoot() }.sortedBy { it.top }
        return all[0] to all[1]
    }

    /** Asserts [rtl] mirrors [ltr] inside a root of [width], and that the label is not full width. */
    private fun assertMirrored(label: String, ltr: DpRect, rtl: DpRect, width: androidx.compose.ui.unit.Dp) {
        assertTrue("$label should be narrower than the row", (ltr.right - ltr.left) < width / 2)
        assertEquals("$label: RTL distance from the right edge == LTR distance from the left edge",
            ltr.left.value, (width - rtl.right).value, 1f)
        assertTrue("$label should sit in the right half in RTL", rtl.left > width / 2)
    }

    // ── saved messages ──────────────────────────────────────────────────────

    private fun savedPage(): List<BaseMessage> {
        val alice = User().apply { uid = "alice"; name = "Alice Smith" }
        return listOf(
            TextMessage(me.uid, "See you soon.", CometChatConstants.RECEIVER_TYPE_USER).apply {
                id = 1L; sentAt = 1735689600L; sender = alice; receiver = me; savedAt = 1735689600L
            }
        )
    }

    private fun savedViewModel(): CometChatSavedMessagesViewModel {
        val pages = ArrayDeque((1..6).flatMap { listOf(savedPage(), emptyList()) })
        val request = mock<MessagesRequest>()
        doAnswer { inv ->
            inv.getArgument<CometChat.MessageFetchListener>(0)
                .onServerMessages(pages.removeFirstOrNull() ?: emptyList())
            null
        }.whenever(request).fetchNext(any<CometChat.MessageFetchListener>())
        builders?.close()
        builders = Mockito.mockConstruction(MessagesRequest.MessagesRequestBuilder::class.java) { b, _ ->
            whenever(b.setPinned(any())).thenReturn(b)
            whenever(b.setSaved(any())).thenReturn(b)
            whenever(b.setLimit(any())).thenReturn(b)
            whenever(b.setTypes(any())).thenReturn(b)
            whenever(b.setCategories(any())).thenReturn(b)
            whenever(b.build()).thenReturn(request)
        }
        return CometChatSavedMessagesViewModel(enableListeners = false).also { it.reload() }
    }

    @Test
    fun savedMessageTitleAndPreview_sitAtTheRowStart_inRtlAndLtr() {
        val vm = savedViewModel()
        composeRule.setContent {
            CometChatTheme(colorScheme = lightColorScheme()) {
                Column {
                    listOf(CometChatLayoutDirection.LTR, CometChatLayoutDirection.RTL).forEach { direction ->
                        androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().height(390.dp)) {
                            CometChatSavedMessages(viewModel = vm, layoutDirection = direction)
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
        val width = rootWidth()
        val (ltrTitle, rtlTitle) = bounds("Alice Smith")
        val (ltrPreview, rtlPreview) = bounds("See you soon.")
        assertMirrored("saved title", ltrTitle, rtlTitle, width)
        assertMirrored("saved preview", ltrPreview, rtlPreview, width)
    }

    // ── AI assistant chat history ───────────────────────────────────────────

    private fun historyViewModel(): CometChatAIAssistantChatHistoryViewModel {
        var served = false
        requests = Mockito.mockConstruction(MessagesRequest::class.java) { request, _ ->
            Mockito.doAnswer { inv ->
                val listener = inv.arguments[0] as CometChat.MessageFetchListener
                listener.onServerMessages(
                    if (served) emptyList()
                    else listOf(MockFactory.createTextMessage(id = 1L, text = "Plan my trip?", sentAt = 1_700_000_000L))
                )
                served = true
                Unit
            }.`when`(request).fetchPrevious(Mockito.any<CometChat.MessageFetchListener>())
        }
        return CometChatAIAssistantChatHistoryViewModel(enableListeners = false).also {
            it.setUser(MockFactory.createUser(uid = "assistant", name = "Assistant"))
        }
    }

    @Test
    fun aiChatHistoryRow_sitsAtTheRowStart_inRtlAndLtr() {
        val vm = historyViewModel()
        composeRule.setContent {
            CometChatTheme(colorScheme = lightColorScheme()) {
                Column {
                    listOf(CometChatLayoutDirection.LTR, CometChatLayoutDirection.RTL).forEach { direction ->
                        androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().height(390.dp)) {
                            CometChatAIAssistantChatHistory(
                                viewModel = vm,
                                layoutDirection = direction,
                                onCloseClick = {},
                                onNewChatClick = {},
                            )
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
        val width = rootWidth()
        val (ltr, rtl) = bounds("Plan my trip?")
        assertMirrored("chat history row", ltr, rtl, width)
    }
}
