package com.cometchat.uikit.compose.presentation.shared.messagebubble

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.compose.presentation.messagelist.style.CometChatMessageListStyle
import com.cometchat.uikit.compose.presentation.messagelist.ui.messageInformationBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatMessageBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatAudioBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatCollaborativeBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatDeleteBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatFileBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatImageBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatMeetCallBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatPollBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatStickerBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatTextBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatVideoBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.mergeWithBase
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.bubbleCornerShape
import com.cometchat.uikit.core.constants.UIKitConstants.MessageBubbleAlignment
import com.cometchat.chat.models.BaseMessage
import androidx.compose.material3.Text
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatMessageBubble
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.testutils.MockFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Per-corner radius on the incoming/outgoing bubble style. Pixel tests find the painted extent of
 * the bubble's colour in a full-resolution capture and sample one pixel inside each corner of it.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class BubbleCornerRadiusTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private companion object {
        val YELLOW = Color(0xFFFFD600)
        val BLUE = Color(0xFF00B0FF)
        val RED = Color(0xFFD50000)
        val INCOMING = UIKitConstants.MessageBubbleAlignment.LEFT
        val OUTGOING = UIKitConstants.MessageBubbleAlignment.RIGHT
    }

    private class Corners(val left: Int, val top: Int, val right: Int, val bottom: Int, val bitmap: Bitmap) {
        fun topLeft() = bitmap.getPixel(left + 1, top + 1)
        fun topRight() = bitmap.getPixel(right - 1, top + 1)
        fun bottomLeft() = bitmap.getPixel(left + 1, bottom - 1)
        fun bottomRight() = bitmap.getPixel(right - 1, bottom - 1)
    }

    private fun capture(): Bitmap {
        val view = composeRule.activity.window.decorView
        val bitmap = Bitmap.createBitmap(
            view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888,
        )
        view.draw(Canvas(bitmap))
        return bitmap
    }

    /** Bounds of every pixel painted exactly [colour]; the bubble container's extent. */
    private fun cornersOf(bitmap: Bitmap, colour: Color): Corners {
        val argb = colour.toArgb()
        var l = Int.MAX_VALUE; var t = Int.MAX_VALUE; var r = -1; var b = -1
        for (y in 0 until bitmap.height) for (x in 0 until bitmap.width) {
            if (bitmap.getPixel(x, y) == argb) {
                if (x < l) l = x; if (x > r) r = x; if (y < t) t = y; if (y > b) b = y
            }
        }
        assertTrue("colour ${Integer.toHexString(argb)} not painted at all", r >= 0)
        return Corners(l, t, r, b, bitmap)
    }

    private fun renderBubbles(
        direction: LayoutDirection = LayoutDirection.Ltr,
        incoming: (@Composable () -> CometChatMessageBubbleStyle)? = null,
        outgoing: (@Composable () -> CometChatMessageBubbleStyle)? = null,
    ) {
        composeRule.setContent {
            CometChatTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Column {
                        if (incoming != null) {
                            CometChatMessageBubble(
                                message = MockFactory.createTextMessage(text = "MMMMMMMMMMMM"),
                                alignment = INCOMING,
                                incomingMessageBubbleStyle = incoming(),
                            )
                        }
                        if (outgoing != null) {
                            CometChatMessageBubble(
                                message = MockFactory.createTextMessage(text = "MMMMMMMMMMMM"),
                                alignment = OUTGOING,
                                outgoingMessageBubbleStyle = outgoing(),
                            )
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun flatTopEnd_ltr() {
        renderBubbles(outgoing = {
            CometChatMessageBubbleStyle.default(
                backgroundColor = YELLOW, cornerRadius = 16.dp, topEndCornerRadius = 0.dp,
            )
        })
        val c = cornersOf(capture(), YELLOW)
        assertEquals("top-end (right) is flat", YELLOW.toArgb(), c.topRight())
        assertTrue("top-start (left) stays rounded", c.topLeft() != YELLOW.toArgb())
    }

    @Test
    fun flatTopEnd_rtl() {
        renderBubbles(
            direction = LayoutDirection.Rtl,
            outgoing = {
                CometChatMessageBubbleStyle.default(
                    backgroundColor = YELLOW, cornerRadius = 16.dp, topEndCornerRadius = 0.dp,
                )
            },
        )
        val c = cornersOf(capture(), YELLOW)
        assertEquals("top-end is the left corner in RTL", YELLOW.toArgb(), c.topLeft())
        assertTrue("top-right stays rounded in RTL", c.topRight() != YELLOW.toArgb())
    }

    @Test
    fun incomingAndOutgoing_independent() {
        renderBubbles(
            incoming = {
                CometChatMessageBubbleStyle.default(
                    backgroundColor = BLUE, cornerRadius = 16.dp, bottomStartCornerRadius = 0.dp,
                )
            },
            outgoing = {
                CometChatMessageBubbleStyle.default(backgroundColor = YELLOW, cornerRadius = 16.dp)
            },
        )
        val bitmap = capture()
        assertEquals("incoming bottom-start flat", BLUE.toArgb(), cornersOf(bitmap, BLUE).bottomLeft())
        assertTrue(
            "outgoing bottom-start stays rounded",
            cornersOf(bitmap, YELLOW).bottomLeft() != YELLOW.toArgb(),
        )
    }

    @Test
    fun border_followsShape() {
        renderBubbles(outgoing = {
            CometChatMessageBubbleStyle.default(
                backgroundColor = YELLOW, cornerRadius = 16.dp,
                strokeWidth = 2.dp, strokeColor = RED, topEndCornerRadius = 0.dp,
            )
        })
        val bitmap = capture()
        val c = cornersOf(bitmap, RED)
        assertEquals("stroke runs square into the flat corner", RED.toArgb(), c.topRight())
        assertTrue("rounded corner stays rounded under the stroke", c.topLeft() != RED.toArgb())
        assertFalse("fill does not leak into the flat stroked corner", c.topRight() == YELLOW.toArgb())
    }

    @Test
    fun unset_equalsUniform() {
        val side = CometChatMessageBubbleStyle(
            backgroundColor = Color.Red, cornerRadius = 4.dp, strokeWidth = 0.dp,
            strokeColor = Color.Transparent, padding = androidx.compose.foundation.layout.PaddingValues(0.dp),
            senderNameTextColor = Color.Black, senderNameTextStyle = androidx.compose.ui.text.TextStyle.Default,
            threadIndicatorTextColor = Color.Black, threadIndicatorTextStyle = androidx.compose.ui.text.TextStyle.Default,
            threadIndicatorIconTint = Color.Black, timestampTextColor = Color.Black,
            timestampTextStyle = androidx.compose.ui.text.TextStyle.Default,
        )
        assertEquals(RoundedCornerShape(12.dp), bubbleCornerShape(12.dp, side))
        assertEquals(RoundedCornerShape(12.dp), bubbleCornerShape(12.dp, null))
    }

    @Test
    fun perTypeRadius_fillsUnsetCorners() {
        composeRule.setContent {
            CometChatTheme {
                val side = CometChatMessageBubbleStyle.default(topEndCornerRadius = 0.dp)
                val perType = CometChatTextBubbleStyle.default().copy(cornerRadius = 24.dp)
                assertEquals(
                    RoundedCornerShape(topStart = 24.dp, topEnd = 0.dp, bottomEnd = 24.dp, bottomStart = 24.dp),
                    bubbleCornerShape(perType.cornerRadius, side),
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun infoHelper_carriesCorners() {
        composeRule.setContent {
            CometChatTheme {
                val result = CometChatMessageListStyle.default().copy(
                    outgoingMessageBubbleStyle = CometChatMessageBubbleStyle.default(
                        topEndCornerRadius = 0.dp, bottomStartCornerRadius = 2.dp,
                    ),
                ).messageInformationBubbleStyle()
                assertEquals(0.dp, result!!.topEndCornerRadius)
                assertEquals(2.dp, result.bottomStartCornerRadius)
                assertTrue(result.topStartCornerRadius.value.isNaN())
            }
        }
        composeRule.waitForIdle()
    }

    /** A text-message factory whose [getBubbleStyle] returns [style]; its content is a plain label. */
    private fun factoryWith(style: CometChatMessageBubbleStyle) = object : BubbleFactory {
        override fun getCategory() = "message"
        override fun getType() = "text"
        override fun getContentView(
            message: BaseMessage,
            alignment: MessageBubbleAlignment,
            style: CometChatMessageBubbleStyle,
            textFormatters: List<com.cometchat.uikit.compose.presentation.shared.formatters.CometChatTextFormatter>,
        ): @Composable () -> Unit = { Text("MMMMMMMMMMMM") }
        override fun getBubbleStyle(message: BaseMessage, alignment: MessageBubbleAlignment) = style
    }

    private fun renderWithFactory(
        factoryStyle: @Composable () -> CometChatMessageBubbleStyle,
        outgoing: (@Composable () -> CometChatMessageBubbleStyle)? = null,
    ) {
        composeRule.setContent {
            CometChatTheme {
                CometChatMessageBubble(
                    message = MockFactory.createTextMessage(text = "MMMMMMMMMMMM"),
                    alignment = OUTGOING,
                    outgoingMessageBubbleStyle = outgoing?.invoke(),
                    factory = factoryWith(factoryStyle()),
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun factoryStyle_cornersWin_overTheSideStyle() {
        renderWithFactory(
            factoryStyle = {
                CometChatMessageBubbleStyle.default(
                    backgroundColor = YELLOW, cornerRadius = 16.dp, bottomStartCornerRadius = 0.dp,
                )
            },
            outgoing = {
                CometChatMessageBubbleStyle.default(
                    backgroundColor = BLUE, cornerRadius = 16.dp, topEndCornerRadius = 0.dp,
                )
            },
        )
        val c = cornersOf(capture(), YELLOW)
        assertEquals("the factory style's bottom-start corner is flat", YELLOW.toArgb(), c.bottomLeft())
        assertTrue("the side style's flat top-end does not apply under a factory style", c.topRight() != YELLOW.toArgb())
    }

    @Test
    fun negativeCorner_isTreatedAsUnset() {
        composeRule.setContent {
            CometChatTheme {
                val side = CometChatMessageBubbleStyle.default(topEndCornerRadius = (-4).dp, bottomStartCornerRadius = 2.dp)
                assertEquals(
                    RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomEnd = 12.dp, bottomStart = 2.dp),
                    bubbleCornerShape(12.dp, side),
                )
            }
        }
        composeRule.waitForIdle()
    }

    // --- Per-type corners -------------------------------------------------------------------

    @Test
    fun perTypeCorner_winsOverTheSide_andUnsetOnesFallBackToIt() {
        renderBubbles(outgoing = {
            CometChatMessageBubbleStyle.default(
                backgroundColor = YELLOW, cornerRadius = 16.dp,
                topEndCornerRadius = 0.dp, bottomEndCornerRadius = 0.dp,
                textBubbleStyle = CometChatTextBubbleStyle.default(bottomEndCornerRadius = 16.dp, bottomStartCornerRadius = 0.dp),
            )
        })
        val c = cornersOf(capture(), YELLOW)
        assertTrue("the text style rounds the side's flat bottom-end", c.bottomRight() != YELLOW.toArgb())
        assertEquals("the text style's own flat bottom-start applies", YELLOW.toArgb(), c.bottomLeft())
        assertEquals("top-end is unset on the text style, so the side's flat one applies", YELLOW.toArgb(), c.topRight())
        assertTrue("top-start is unset on both, so the uniform radius applies", c.topLeft() != YELLOW.toArgb())
    }

    @Test
    fun perTypeCorner_appliesOnlyToItsOwnType() {
        renderBubbles(outgoing = {
            CometChatMessageBubbleStyle.default(
                backgroundColor = YELLOW, cornerRadius = 16.dp,
                imageBubbleStyle = CometChatImageBubbleStyle.default(topEndCornerRadius = 0.dp),
            )
        })
        assertTrue(
            "an image corner must not flatten a text bubble",
            cornersOf(capture(), YELLOW).topRight() != YELLOW.toArgb(),
        )
    }

    @Test
    fun listLevelPerTypeCorner_winsOverTheSide() {
        composeRule.setContent {
            CometChatTheme {
                CometChatMessageBubble(
                    message = MockFactory.createTextMessage(text = "MMMMMMMMMMMM"),
                    alignment = OUTGOING,
                    textBubbleStyle = CometChatTextBubbleStyle.default().copy(topStartCornerRadius = 0.dp),
                    outgoingMessageBubbleStyle = CometChatMessageBubbleStyle.default(
                        backgroundColor = YELLOW, cornerRadius = 16.dp, topStartCornerRadius = 16.dp,
                    ),
                )
            }
        }
        composeRule.waitForIdle()
        assertEquals(YELLOW.toArgb(), cornersOf(capture(), YELLOW).topLeft())
    }

    /** One of each per-type style with every corner set, next to a copy that leaves the corners alone. */
    @Composable
    private fun perTypeStyles(): List<CometChatMessageBubbleStyle> = listOf(
        CometChatTextBubbleStyle.default(topStartCornerRadius = 1.dp, topEndCornerRadius = 2.dp, bottomStartCornerRadius = 3.dp).copy(cornerRadius = 9.dp),
        CometChatImageBubbleStyle.default(topStartCornerRadius = 1.dp, topEndCornerRadius = 2.dp, bottomStartCornerRadius = 3.dp).copy(cornerRadius = 9.dp),
        CometChatVideoBubbleStyle.default(topStartCornerRadius = 1.dp, topEndCornerRadius = 2.dp, bottomStartCornerRadius = 3.dp).copy(cornerRadius = 9.dp),
        CometChatFileBubbleStyle.default(topStartCornerRadius = 1.dp, topEndCornerRadius = 2.dp, bottomStartCornerRadius = 3.dp).copy(cornerRadius = 9.dp),
        CometChatAudioBubbleStyle.default(topStartCornerRadius = 1.dp, topEndCornerRadius = 2.dp, bottomStartCornerRadius = 3.dp).copy(cornerRadius = 9.dp),
        CometChatDeleteBubbleStyle.default(topStartCornerRadius = 1.dp, topEndCornerRadius = 2.dp, bottomStartCornerRadius = 3.dp).copy(cornerRadius = 9.dp),
        CometChatStickerBubbleStyle.default(topStartCornerRadius = 1.dp, topEndCornerRadius = 2.dp, bottomStartCornerRadius = 3.dp).copy(cornerRadius = 9.dp),
        CometChatPollBubbleStyle.default(topStartCornerRadius = 1.dp, topEndCornerRadius = 2.dp, bottomStartCornerRadius = 3.dp).copy(cornerRadius = 9.dp),
        CometChatCollaborativeBubbleStyle.default(topStartCornerRadius = 1.dp, topEndCornerRadius = 2.dp, bottomStartCornerRadius = 3.dp).copy(cornerRadius = 9.dp),
        CometChatMeetCallBubbleStyle.default(topStartCornerRadius = 1.dp, topEndCornerRadius = 2.dp, bottomStartCornerRadius = 3.dp).copy(cornerRadius = 9.dp),
    )

    @Test
    fun everyPerTypeStyle_keepsItsCorners_andMergesUnsetOnesFromTheBase() {
        composeRule.setContent {
            CometChatTheme {
                val base = CometChatMessageBubbleStyle.default(topStartCornerRadius = 7.dp, bottomEndCornerRadius = 8.dp)
                perTypeStyles().forEach { style ->
                    val merged = mergeWithBase(style, base)
                    val name = style::class.simpleName
                    assertEquals(name, 1.dp, merged.topStartCornerRadius)
                    assertEquals(name, 2.dp, merged.topEndCornerRadius)
                    assertEquals(name, 3.dp, merged.bottomStartCornerRadius)
                    assertEquals("$name bottom-end comes from the base", 8.dp, merged.bottomEndCornerRadius)
                }
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun perTypeCorner_precedence_zeroIsSquare_negativeIsUnset() {
        composeRule.setContent {
            CometChatTheme {
                val side = CometChatMessageBubbleStyle.default(topStartCornerRadius = 6.dp, topEndCornerRadius = 6.dp)
                val perType = CometChatTextBubbleStyle.default(
                    topStartCornerRadius = 0.dp, topEndCornerRadius = (-1).dp, bottomStartCornerRadius = 2.dp,
                )
                assertEquals(
                    RoundedCornerShape(topStart = 0.dp, topEnd = 6.dp, bottomEnd = 12.dp, bottomStart = 2.dp),
                    bubbleCornerShape(12.dp, side, perType),
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun incomingAndOutgoingFactories_takeCorners() {
        composeRule.setContent {
            CometChatTheme {
                val incoming = CometChatMessageBubbleStyle.incoming(bottomStartCornerRadius = 0.dp)
                val outgoing = CometChatMessageBubbleStyle.outgoing(bottomEndCornerRadius = 0.dp)
                assertEquals(0.dp, incoming.bottomStartCornerRadius)
                assertTrue(incoming.bottomEndCornerRadius.value.isNaN())
                assertEquals(CometChatTheme.colorScheme.backgroundColor4, incoming.backgroundColor)
                assertEquals(0.dp, outgoing.bottomEndCornerRadius)
                assertTrue(outgoing.bottomStartCornerRadius.value.isNaN())
                assertEquals(CometChatTheme.colorScheme.primary, outgoing.backgroundColor)
            }
        }
        composeRule.waitForIdle()
    }
}
