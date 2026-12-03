package com.cometchat.uikit.compose.presentation.shared.messagebubble.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.models.BaseMessage
import com.cometchat.uikit.compose.presentation.shared.formatters.CometChatTextFormatter
import com.cometchat.uikit.compose.presentation.shared.messagebubble.BubbleFactory
import com.cometchat.uikit.compose.presentation.shared.messagebubble.LocalMessageBubbleLongClick
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatMessageBubbleStyle
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.testutils.MockFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * ENG-58566: tap and long-press on `BubbleFactory` bubbles, and [LocalMessageBubbleLongClick]
 * for custom content with its own click handling.
 */
@OptIn(ExperimentalFoundationApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class BubbleFactoryLongClickTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private companion object {
        const val CHILD = "clickable child"
    }

    private class TestFactory(
        private val bubbleView: (@Composable () -> Unit)? = null,
        private val contentView: @Composable () -> Unit = { },
    ) : BubbleFactory {
        override fun getCategory(): String = CometChatConstants.CATEGORY_MESSAGE
        override fun getType(): String = CometChatConstants.MESSAGE_TYPE_TEXT
        override fun getBubbleView(
            message: BaseMessage,
            alignment: UIKitConstants.MessageBubbleAlignment,
        ): (@Composable () -> Unit)? = bubbleView

        override fun getContentView(
            message: BaseMessage,
            alignment: UIKitConstants.MessageBubbleAlignment,
            style: CometChatMessageBubbleStyle,
            textFormatters: List<CometChatTextFormatter>,
        ): @Composable () -> Unit = contentView
    }

    private var bubbleClicks = 0
    private var bubbleLongClicks = 0
    private var childClicks = 0

    /** Renders the bubble the way `MessageListItem` does. */
    private fun render(factory: BubbleFactory, withLongClick: Boolean = true) {
        val onLongClick: (() -> Unit)? = if (withLongClick) ({ bubbleLongClicks++ }) else null
        composeRule.setContent {
            CometChatTheme {
                CometChatMessageBubble(
                    message = MockFactory.createTextMessage(text = "Hello"),
                    alignment = UIKitConstants.MessageBubbleAlignment.LEFT,
                    modifier = Modifier.combinedClickable(
                        onClick = { bubbleClicks++ },
                        onLongClick = onLongClick,
                    ),
                    factory = factory,
                    onLongClick = onLongClick,
                )
            }
        }
        composeRule.waitForIdle()
    }

    /** Custom content whose clickable child forwards its long-press through the Local. */
    @Composable
    private fun ClickableChild() {
        Text(
            text = CHILD,
            modifier = Modifier.combinedClickable(
                onClick = { childClicks++ },
                onLongClick = LocalMessageBubbleLongClick.current,
            ),
        )
    }

    private fun longPress(text: String) {
        composeRule.onNodeWithText(text).performTouchInput { longClick() }
        composeRule.waitForIdle()
    }

    private fun tap(text: String) {
        composeRule.onNodeWithText(text).performClick()
        composeRule.waitForIdle()
    }

    // AC2
    @Test
    fun tapOnGetBubbleViewBubbleCallsTheBubbleOnClick() {
        render(TestFactory(bubbleView = { Text("full bubble") }))
        tap("full bubble")
        assertEquals(1, bubbleClicks)
        assertEquals(0, bubbleLongClicks)
    }

    // AC3
    @Test
    fun localIsProvidedToGetContentView() {
        var seen: (() -> Unit)? = null
        render(TestFactory(contentView = { seen = LocalMessageBubbleLongClick.current; Text("c") }))
        assertNotNull(seen)
        seen!!.invoke()
        assertEquals(1, bubbleLongClicks)
    }

    // AC3
    @Test
    fun localIsProvidedToGetBubbleView() {
        var seen: (() -> Unit)? = null
        render(TestFactory(bubbleView = { seen = LocalMessageBubbleLongClick.current; Text("b") }))
        assertNotNull(seen)
        seen!!.invoke()
        assertEquals(1, bubbleLongClicks)
    }

    // AC3: ticket repro step 3
    @Test
    fun clickableChildInGetContentViewGetsItsTapAndForwardsLongPress() {
        render(TestFactory(contentView = { ClickableChild() }))
        tap(CHILD)
        assertEquals(1, childClicks)
        assertEquals(0, bubbleLongClicks)
        longPress(CHILD)
        assertEquals(1, bubbleLongClicks)
        assertEquals(1, childClicks)
    }

    // AC3
    @Test
    fun clickableChildInGetBubbleViewGetsItsTapAndForwardsLongPress() {
        render(TestFactory(bubbleView = { ClickableChild() }))
        tap(CHILD)
        assertEquals(1, childClicks)
        assertEquals(0, bubbleClicks)
        longPress(CHILD)
        assertEquals(1, bubbleLongClicks)
        assertEquals(1, childClicks)
    }

    // AC4
    @Test
    fun localIsNullAndLongPressIsNoOpWithoutHandler() {
        var contentLocal: (() -> Unit)? = {}
        render(
            TestFactory(bubbleView = { contentLocal = LocalMessageBubbleLongClick.current; Text("no handler") }),
            withLongClick = false,
        )
        assertNull(contentLocal)
        longPress("no handler")
        assertEquals(0, bubbleLongClicks)
    }

    // AC4
    @Test
    fun localIsNullInGetContentViewWithoutHandler() {
        var contentLocal: (() -> Unit)? = {}
        render(
            TestFactory(contentView = { contentLocal = LocalMessageBubbleLongClick.current; Text("c") }),
            withLongClick = false,
        )
        assertNull(contentLocal)
    }
}
