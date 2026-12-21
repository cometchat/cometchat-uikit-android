package com.cometchat.uikit.compose.presentation.messageinformation

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.presentation.messageinformation.style.CometChatMessageInformationStyle
import com.cometchat.uikit.compose.presentation.messageinformation.ui.CometChatMessageInformation
import com.cometchat.uikit.compose.presentation.messagelist.style.CometChatMessageListStyle
import com.cometchat.uikit.compose.presentation.messagelist.ui.messageInformationBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatMessageBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatPollBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatTextBubbleStyle
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.testutils.MockFactory
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The message information sheet renders its bubble with the style handed to it (outgoing look),
 * and the list builds that style from its own outgoing / per-type styles.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class MessageInformationBubbleStyleTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private companion object {
        val YELLOW = Color(0xFFFFD600)
        val GREEN = Color(0xFF00C853)
    }

    private lateinit var cometChat: MockedStatic<CometChat>

    @Before
    fun stubLoggedInUser() {
        val me = MockFactory.createUser(uid = "me", name = "Me")
        cometChat = Mockito.mockStatic(CometChat::class.java)
        cometChat.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(me)
    }

    @After
    fun closeStatic() = cometChat.close()

    /** Every pixel colour across all windows: the sheet lives in its own dialog window. */
    private fun painted(): Set<Int> {
        val global = Class.forName("android.view.WindowManagerGlobal")
        val instance = global.getMethod("getInstance").invoke(null)
        val field = global.getDeclaredField("mViews").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        val roots = (field.get(instance) as List<View>).toList()
        val seen = HashSet<Int>()
        for (view in roots) {
            if (view.width <= 0 || view.height <= 0) continue
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            for (y in 0 until bitmap.height step 2) {
                for (x in 0 until bitmap.width step 2) seen += bitmap.getPixel(x, y)
            }
        }
        return seen
    }

    private fun renderInfo(style: @Composable () -> CometChatMessageInformationStyle) {
        composeRule.setContent {
            CometChatTheme {
                CometChatMessageInformation(
                    message = MockFactory.createTextMessage(text = "hello"),
                    style = style(),
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun info_messageBubbleStyle_isPainted() {
        renderInfo {
            CometChatMessageInformationStyle.default(
                messageBubbleStyle = CometChatMessageBubbleStyle.default(
                    textBubbleStyle = CometChatTextBubbleStyle.default().copy(backgroundColor = YELLOW)
                )
            )
        }
        assertTrue("styled bubble colour was not painted", YELLOW.toArgb() in painted())
    }

    @Test
    fun info_noBubbleStyle_unchanged() {
        var outgoingBackground = Color.Unspecified
        composeRule.setContent {
            CometChatTheme {
                outgoingBackground = CometChatMessageBubbleStyle.outgoing().backgroundColor
                CometChatMessageInformation(
                    message = MockFactory.createTextMessage(text = "hello"),
                    style = CometChatMessageInformationStyle.default(),
                )
            }
        }
        composeRule.waitForIdle()
        assertTrue("default outgoing background missing", outgoingBackground.toArgb() in painted())
        assertTrue("styled colour must not appear", YELLOW.toArgb() !in painted())
    }

    @Test
    fun helper_nestedBeatsListLevel() {
        var result: CometChatMessageBubbleStyle? = null
        composeRule.setContent {
            CometChatTheme {
                result = CometChatMessageListStyle.default().copy(
                    outgoingMessageBubbleStyle = CometChatMessageBubbleStyle.default(
                        textBubbleStyle = CometChatTextBubbleStyle.default().copy(backgroundColor = YELLOW)
                    ),
                    textBubbleStyle = CometChatTextBubbleStyle.default().copy(backgroundColor = GREEN),
                ).messageInformationBubbleStyle()
            }
        }
        composeRule.waitForIdle()
        assertEquals(YELLOW, result!!.textBubbleStyle!!.backgroundColor)
    }

    @Test
    fun helper_listLevelOnly() {
        var poll: CometChatPollBubbleStyle? = null
        var result: CometChatMessageBubbleStyle? = null
        var outgoingBackground = Color.Unspecified
        composeRule.setContent {
            CometChatTheme {
                outgoingBackground = CometChatMessageBubbleStyle.outgoing().backgroundColor
                poll = CometChatPollBubbleStyle.default()
                result = CometChatMessageListStyle.default().copy(pollBubbleStyle = poll)
                    .messageInformationBubbleStyle()
            }
        }
        composeRule.waitForIdle()
        assertNotNull(result)
        assertSame(poll, result!!.pollBubbleStyle)
        assertEquals(outgoingBackground, result!!.backgroundColor)
    }

    @Test
    fun helper_nothingSet_returnsNull() {
        var result: CometChatMessageBubbleStyle? = null
        var ran = false
        composeRule.setContent {
            CometChatTheme {
                result = CometChatMessageListStyle.default().messageInformationBubbleStyle()
                ran = true
            }
        }
        composeRule.waitForIdle()
        assertTrue(ran)
        assertNull(result)
    }
}
