package com.cometchat.uikit.compose.presentation.shared.messagebubble

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.models.BaseMessage
import com.cometchat.chat.models.ReactionCount
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatMessageBubble
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.compose.theme.lightColorScheme
import com.cometchat.uikit.core.constants.UIKitConstants
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * v5 parity: a short message's bubble widens to line up with its reaction row once it has 2+
 * reactions (v5 `MessageAdapter.adjustFooterAndContentView`), instead of the row sticking out past
 * the bubble.
 *
 * A fixed "TIME" status-info slot is the probe: it is pinned to the bubble's end, so its right edge
 * tracks the bubble's width.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class ReactionBubbleWidthTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val emojis = listOf("👍", "❤️", "😂", "😮", "😢")

    private fun shortText(id: Long, reactionCount: Int): TextMessage =
        TextMessage("bob", "Hi", CometChatConstants.RECEIVER_TYPE_USER).apply {
            this.id = id
            sender = User("bob", "Bob")
            sentAt = 1_729_011_360L
            reactions = emojis.take(reactionCount).map { e ->
                ReactionCount().apply {
                    reaction = e
                    count = 1
                    reactedByMe = false
                }
            }
        }

    private fun setBubbles(vararg messages: BaseMessage) {
        composeRule.setContent {
            CometChatTheme(colorScheme = lightColorScheme()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    messages.forEach { message ->
                        CometChatMessageBubble(
                            message = message,
                            alignment = UIKitConstants.MessageBubbleAlignment.LEFT,
                            statusInfoView = { Text("TIME") }
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
    }

    private fun timeRights(): List<Dp> =
        composeRule.onAllNodesWithText("TIME").fetchSemanticsNodes().indices.map { i ->
            composeRule.onAllNodesWithText("TIME")[i].getUnclippedBoundsInRoot().right
        }

    @Test
    fun shortText_withOverflowingReactions_bubbleReachesTheReactionRow() {
        setBubbles(shortText(1L, 5))

        val time = composeRule.onNodeWithText("TIME").getUnclippedBoundsInRoot()
        // "+1" is wrapped in a bidi isolate, so match by substring.
        val plusChip = composeRule.onNodeWithText("+1", substring = true).getUnclippedBoundsInRoot()
        assertTrue(
            "bubble end (${time.right}) should reach the \"+1\" chip (left ${plusChip.left})",
            time.right >= plusChip.left
        )
    }

    @Test
    fun shortText_withOneReaction_keepsItsWidth() {
        setBubbles(shortText(1L, 0), shortText(2L, 1))

        val (noReactions, oneReaction) = timeRights()
        assertEquals(noReactions.value, oneReaction.value, 0.5f)
    }

    @Test
    fun shortText_withTwoReactions_isWiderThanWithOne() {
        setBubbles(shortText(1L, 1), shortText(2L, 2))

        val (oneReaction, twoReactions) = timeRights()
        assertTrue("2 reactions ($twoReactions) should widen past 1 ($oneReaction)", twoReactions > oneReaction)
    }

    @Test
    fun reactionRowMinWidth_followsTheV5Formula() {
        val widths = mutableMapOf<Int, Dp>()
        composeRule.setContent {
            CometChatTheme(colorScheme = lightColorScheme()) {
                listOf(0, 1, 2, 4, 5, 9).forEach { n ->
                    widths[n] = InternalContentRenderer.reactionRowMinWidth(n)
                }
            }
        }
        composeRule.waitForIdle()

        assertEquals(0.dp, widths[0])
        assertEquals(0.dp, widths[1])
        assertEquals("4 chips = 2 x 2 chips", widths.getValue(2).value * 2, widths.getValue(4).value, 0.01f)
        assertTrue("overflow adds the \"+N\" chip", widths.getValue(5) > widths.getValue(4))
        assertEquals("width caps at 4 chips + \"+N\"", widths.getValue(5), widths.getValue(9))
    }
}
