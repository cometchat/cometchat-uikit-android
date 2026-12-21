package com.cometchat.uikit.compose.presentation.messagelist

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.models.BaseMessage
import com.cometchat.uikit.compose.presentation.messagelist.style.CometChatMessageListStyle
import com.cometchat.uikit.compose.presentation.messagelist.style.CometChatMessagePopupMenuStyle
import com.cometchat.uikit.compose.presentation.messagelist.ui.PopupPreviewBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatCollaborativeBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatFileBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatImageBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatMessageBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatPollBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatTextBubbleStyle
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.testutils.MockFactory
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The bubble shown above the long-press options must be styled exactly like its row in the
 * list, and the options card must be styleable from [CometChatMessageListStyle].
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class PopupPreviewBubbleTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private companion object {
        val OUTGOING = UIKitConstants.MessageBubbleAlignment.RIGHT
    }

    private fun painted(): Set<Int> {
        val view = composeRule.activity.window.decorView
        val bitmap = Bitmap.createBitmap(
            view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888,
        )
        view.draw(Canvas(bitmap))
        val seen = HashSet<Int>()
        for (y in 0 until bitmap.height step 2) {
            for (x in 0 until bitmap.width step 2) seen += bitmap.getPixel(x, y)
        }
        return seen
    }

    private fun assertPainted(colour: Color, what: String) =
        assertTrue("$what: style colour was not painted", colour.toArgb() in painted())

    private fun render(
        message: BaseMessage,
        enableMultipleAttachments: Boolean = false,
        style: @Composable () -> CometChatMessageListStyle,
    ) {
        composeRule.setContent {
            CometChatTheme {
                PopupPreviewBubble(
                    message = message,
                    alignment = OUTGOING,
                    style = style(),
                    factory = null,
                    timeStampAlignment = UIKitConstants.TimeStampAlignment.BOTTOM,
                    textFormatters = emptyList(),
                    timeFormat = null,
                    dateTimeFormatter = null,
                    enableMultipleAttachments = enableMultipleAttachments,
                    hideReceipts = false,
                    hideReactions = false,
                    hideModerationView = false,
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun preview_listLevelPollStyle_isPainted() {
        val green = Color(0xFF00C853)
        render(MockFactory.createPollMessage()) {
            CometChatMessageListStyle.default(
                pollBubbleStyle = CometChatPollBubbleStyle.default().copy(backgroundColor = green)
            )
        }
        assertPainted(green, "preview poll")
    }

    @Test
    fun preview_listLevelCollaborativeStyle_isPainted() {
        val purple = Color(0xFF6200EA)
        render(MockFactory.createCollaborativeMessage()) {
            CometChatMessageListStyle.default(
                collaborativeBubbleStyle = CometChatCollaborativeBubbleStyle.default().copy(backgroundColor = purple)
            )
        }
        assertPainted(purple, "preview collaborative")
    }

    @Test
    fun preview_nestedOutgoingText_isPainted() {
        val yellow = Color(0xFFFFD600)
        render(MockFactory.createTextMessage()) {
            CometChatMessageListStyle.default(
                outgoingMessageBubbleStyle = CometChatMessageBubbleStyle.default(
                    textBubbleStyle = CometChatTextBubbleStyle.default().copy(backgroundColor = yellow)
                )
            )
        }
        assertPainted(yellow, "preview nested outgoing text")
    }

    /** Pixel count of [colour] in a full-resolution capture of the window. */
    private fun paintedPixels(colour: Color): Int {
        val view = composeRule.activity.window.decorView
        val bitmap = Bitmap.createBitmap(
            view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888,
        )
        view.draw(Canvas(bitmap))
        val argb = colour.toArgb()
        var count = 0
        for (y in 0 until bitmap.height) for (x in 0 until bitmap.width) if (bitmap.getPixel(x, y) == argb) count++
        return count
    }

    /**
     * The preview must follow the flag it is given, not the composition local's default (true):
     * the same two-image message paints a different area as a grid than as a single bubble.
     * Dropping the `LocalEnableMultipleAttachments` provider makes both renders the grid, so the
     * areas become equal and this fails.
     */
    @Test
    fun preview_multiAttachment_followsTheFlag() {
        val blue = Color(0xFF2962FF)
        val message = MockFactory.createMediaMessage(
            count = 2, type = CometChatConstants.MESSAGE_TYPE_FILE,
            mimeType = "application/pdf", extension = "pdf",
        )
        var grid by mutableStateOf(true)
        composeRule.setContent {
            CometChatTheme {
                PopupPreviewBubble(
                    message = message,
                    alignment = OUTGOING,
                    style = CometChatMessageListStyle.default(
                        fileBubbleStyle = CometChatFileBubbleStyle.default().copy(backgroundColor = blue)
                    ),
                    factory = null,
                    timeStampAlignment = UIKitConstants.TimeStampAlignment.BOTTOM,
                    textFormatters = emptyList(),
                    timeFormat = null,
                    dateTimeFormatter = null,
                    enableMultipleAttachments = grid,
                    hideReceipts = false,
                    hideReactions = false,
                    hideModerationView = false,
                )
            }
        }
        composeRule.waitForIdle()
        val gridArea = paintedPixels(blue)
        grid = false
        composeRule.waitForIdle()
        val singleArea = paintedPixels(blue)

        assertTrue("grid preview paints the style colour", gridArea > 0)
        assertTrue("single-attachment preview paints the style colour", singleArea > 0)
        assertNotEquals("grid and single bubble must render differently", gridArea, singleArea)
    }

    @Test
    fun listStyle_optionSheetStyle_defaultsToNull_andCopies() {
        composeRule.setContent {
            CometChatTheme {
                val base = CometChatMessageListStyle.default()
                assertNull(base.messageOptionSheetStyle)
                val sheet = CometChatMessagePopupMenuStyle.default()
                assertSame(sheet, base.copy(messageOptionSheetStyle = sheet).messageOptionSheetStyle)
            }
        }
        composeRule.waitForIdle()
    }
}
