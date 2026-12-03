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
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.models.BaseMessage
import com.cometchat.uikit.compose.presentation.shared.formatters.CometChatTextFormatter
import com.cometchat.uikit.compose.presentation.shared.messagebubble.BubbleFactory
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatMessageBubbleStyle
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.testutils.MockFactory
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * ENG-58566: a long-press on a custom `BubbleFactory` bubble must open the message
 * options popup.
 *
 * The message list opens the popup through the `combinedClickable(onLongClick)` it puts
 * on the bubble's `modifier` (`MessageListItem.kt`). These tests pass that same modifier
 * to [CometChatMessageBubble] and count the long-clicks that reach it.
 */
@OptIn(ExperimentalFoundationApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class ENG58566RegressionTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private companion object {
        const val CUSTOM_BUBBLE = "custom full bubble"
        const val CUSTOM_CONTENT = "custom content"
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

    /** Renders the bubble the way `MessageListItem` does and returns the long-click count. */
    private fun renderAndLongPress(factory: BubbleFactory, target: String): Int {
        var longClicks = 0
        val onLongClick = { longClicks++ ; Unit }
        composeRule.setContent {
            CometChatTheme {
                CometChatMessageBubble(
                    message = MockFactory.createTextMessage(text = "Hello"),
                    alignment = UIKitConstants.MessageBubbleAlignment.LEFT,
                    modifier = Modifier.combinedClickable(onClick = {}, onLongClick = onLongClick),
                    factory = factory,
                    onLongClick = onLongClick,
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText(target).performTouchInput { longClick() }
        composeRule.waitForIdle()
        return longClicks
    }

    @Test
    fun longPressOnGetBubbleViewBubbleOpensTheOptionsPopup() {
        val longClicks = renderAndLongPress(
            factory = TestFactory(bubbleView = { Text(CUSTOM_BUBBLE) }),
            target = CUSTOM_BUBBLE,
        )
        assertEquals(
            "ENG-58566: long-press on a BubbleFactory.getBubbleView bubble did not reach the " +
                "message list's onLongClick, so the message options popup never opens",
            1,
            longClicks,
        )
    }

    /** Control: plain getContentView content already works (ticket repro step 2). */
    @Test
    fun longPressOnPlainGetContentViewTextOpensTheOptionsPopup() {
        val longClicks = renderAndLongPress(
            factory = TestFactory(contentView = { Text(CUSTOM_CONTENT) }),
            target = CUSTOM_CONTENT,
        )
        assertEquals(
            "long-press on plain BubbleFactory.getContentView text must reach onLongClick",
            1,
            longClicks,
        )
    }
}
