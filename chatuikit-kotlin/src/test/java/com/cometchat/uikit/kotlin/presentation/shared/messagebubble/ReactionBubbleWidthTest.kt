package com.cometchat.uikit.kotlin.presentation.shared.messagebubble

import android.widget.LinearLayout
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.models.ReactionCount
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.testutils.MockFactory
import com.cometchat.uikit.kotlin.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * v5 parity (`MessageAdapter.adjustFooterAndContentView`): with the kit's reaction row and 2+
 * reactions, the bubble's content container gets a minimum width of one reference chip per visible
 * reaction (max 4) plus a "+N" chip on overflow, so a short bubble lines up with its reactions.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class ReactionBubbleWidthTest {

    private val emojis = listOf("👍", "❤️", "😂", "😮", "😢", "🙏")

    /** Binds a short text with [reactionCount] reactions and returns the container's minimum width. */
    private fun CometChatMessageBubble.minWidthFor(reactionCount: Int): Int {
        val message = MockFactory.createTextMessage(text = "Hi").apply {
            reactions = emojis.take(reactionCount).map { e ->
                ReactionCount().apply {
                    reaction = e
                    count = 1
                    reactedByMe = false
                }
            }
        }
        setMessage(message, UIKitConstants.MessageBubbleAlignment.LEFT)
        return findViewById<LinearLayout>(R.id.message_container).minimumWidth
    }

    private fun withBubble(block: (CometChatMessageBubble) -> Unit) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            block(CometChatMessageBubble(activity))
        }
        scenario.close()
    }

    @Test
    fun fewerThanTwoReactions_noMinimumWidth() = withBubble { bubble ->
        assertEquals(0, bubble.minWidthFor(0))
        assertEquals(0, bubble.minWidthFor(1))
    }

    @Test
    fun twoOrMoreReactions_followTheV5Formula() = withBubble { bubble ->
        val two = bubble.minWidthFor(2)
        val four = bubble.minWidthFor(4)
        val five = bubble.minWidthFor(5)
        val six = bubble.minWidthFor(6)
        assertTrue("2 reactions should set a minimum width", two > 0)
        assertEquals("4 chips = 2 x 2 chips", two * 2, four)
        assertTrue("overflow adds the \"+N\" chip", five > four)
        assertEquals("width caps at 4 chips + \"+N\"", five, six)
    }

    @Test
    fun reboundWithoutReactions_clearsTheMinimum() = withBubble { bubble ->
        assertTrue(bubble.minWidthFor(5) > 0)
        assertEquals("a recycled bubble must not keep a stale minimum", 0, bubble.minWidthFor(0))
    }
}
