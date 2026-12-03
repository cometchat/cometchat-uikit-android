package com.cometchat.uikit.compose.presentation.shared.messagebubble

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.models.MediaMessage
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatAudioBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatMessageBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatMessageBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.LocalEnableMultipleAttachments
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.testutils.MockFactory
import com.cometchat.uikit.core.utils.AudioBubbleStateManager
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * ENG-58568: `CometChatAudioBubbleStyle` colours set as `audioBubbleStyle` inside
 * `incomingMessageBubbleStyle` / `outgoingMessageBubbleStyle` never reach the audio
 * bubble, and audio-file cards ignore the list-level `audioBubbleStyle`.
 *
 * Rendered through [CometChatMessageBubble] (the path the message list takes) with a
 * MAGENTA `buttonBackgroundColor`; the assertion is that MAGENTA is actually painted.
 * Pixels are read from a software canvas, as in `CometChatAudioBubbleComposePropMatrixTest`.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class ENG58568RegressionTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private companion object {
        val MAGENTA = Color(0xFFFF00FF)
        const val MAGENTA_ARGB: Int = 0xFFFF00FF.toInt()
        val INCOMING = UIKitConstants.MessageBubbleAlignment.LEFT
        val OUTGOING = UIKitConstants.MessageBubbleAlignment.RIGHT
    }

    @Before fun clearStates() = AudioBubbleStateManager.clearAll()

    @After fun clearStatesAfter() = AudioBubbleStateManager.clearAll()

    private fun audioMessage(voiceNote: Boolean): MediaMessage =
        MockFactory.createMediaMessage(
            count = 1,
            type = CometChatConstants.MESSAGE_TYPE_AUDIO,
            mimeType = "audio/mpeg",
            extension = "mp3",
        ).apply {
            if (voiceNote) {
                metadata = JSONObject().put(
                    UIKitConstants.JSONKeys.AUDIO_TYPE,
                    UIKitConstants.JSONKeys.AUDIO_TYPE_VOICE_NOTE
                )
            }
        }

    private fun paintedColours(): Set<Int> {
        val view = composeRule.activity.window.decorView
        val bitmap = Bitmap.createBitmap(
            view.width.coerceAtLeast(1),
            view.height.coerceAtLeast(1),
            Bitmap.Config.ARGB_8888,
        )
        view.draw(Canvas(bitmap))
        val seen = HashSet<Int>()
        for (y in 0 until bitmap.height step 2) {
            for (x in 0 until bitmap.width step 2) seen += bitmap.getPixel(x, y)
        }
        return seen
    }

    /** Audio style nested inside the incoming/outgoing message bubble style (the customer's setup). */
    private fun renderWithNestedStyle(
        alignment: UIKitConstants.MessageBubbleAlignment,
        voiceNote: Boolean,
        multipleAttachments: Boolean,
    ) {
        val message = audioMessage(voiceNote)
        composeRule.setContent {
            CometChatTheme {
                val audio = when (alignment) {
                    OUTGOING -> CometChatAudioBubbleStyle.outgoing()
                    else -> CometChatAudioBubbleStyle.incoming()
                }.copy(buttonBackgroundColor = MAGENTA)
                CompositionLocalProvider(LocalEnableMultipleAttachments provides multipleAttachments) {
                    CometChatMessageBubble(
                        message = message,
                        alignment = alignment,
                        incomingMessageBubbleStyle = CometChatMessageBubbleStyle.default(
                            backgroundColor = CometChatTheme.colorScheme.backgroundColor4,
                            audioBubbleStyle = audio,
                        ),
                        outgoingMessageBubbleStyle = CometChatMessageBubbleStyle.default(
                            backgroundColor = CometChatTheme.colorScheme.primary,
                            audioBubbleStyle = audio,
                        ),
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    /** Audio style passed as the list-level per-type parameter. */
    private fun renderWithListLevelStyle(voiceNote: Boolean, multipleAttachments: Boolean) {
        val message = audioMessage(voiceNote)
        composeRule.setContent {
            CometChatTheme {
                val audio = CometChatAudioBubbleStyle.incoming().copy(buttonBackgroundColor = MAGENTA)
                CompositionLocalProvider(LocalEnableMultipleAttachments provides multipleAttachments) {
                    CometChatMessageBubble(
                        message = message,
                        alignment = INCOMING,
                        audioBubbleStyle = audio,
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    private fun assertMagentaPainted(route: String) {
        assertTrue(
            "ENG-58568: audioBubbleStyle.buttonBackgroundColor (MAGENTA) not applied to $route",
            MAGENTA_ARGB in paintedColours(),
        )
    }

    // ── Control: the list-level route that works today proves the harness sees the colour ──

    @Test
    fun control_listLevelStyle_reachesSingleAudioBubble() {
        renderWithListLevelStyle(voiceNote = false, multipleAttachments = false)
        assertMagentaPainted("single audio bubble via list-level audioBubbleStyle")
    }

    // ── AC1: nested incoming/outgoing style → voice notes ──

    @Test
    fun nestedIncomingStyle_reachesVoiceNote() {
        renderWithNestedStyle(INCOMING, voiceNote = true, multipleAttachments = true)
        assertMagentaPainted("incoming voice note via incomingMessageBubbleStyle.audioBubbleStyle")
    }

    @Test
    fun nestedOutgoingStyle_reachesVoiceNote() {
        renderWithNestedStyle(OUTGOING, voiceNote = true, multipleAttachments = true)
        assertMagentaPainted("outgoing voice note via outgoingMessageBubbleStyle.audioBubbleStyle")
    }

    // ── AC2: nested style → audio files ──

    @Test
    fun nestedIncomingStyle_reachesSingleAudioBubble_multipleAttachmentsOff() {
        renderWithNestedStyle(INCOMING, voiceNote = false, multipleAttachments = false)
        assertMagentaPainted("incoming audio file (multi-attachments off) via incomingMessageBubbleStyle.audioBubbleStyle")
    }

    @Test
    fun nestedIncomingStyle_reachesAudioFileCard_multipleAttachmentsOn() {
        renderWithNestedStyle(INCOMING, voiceNote = false, multipleAttachments = true)
        assertMagentaPainted("incoming audio-file card via incomingMessageBubbleStyle.audioBubbleStyle")
    }

    // ── AC3: list-level style → audio-file card ──

    @Test
    fun listLevelStyle_reachesAudioFileCard_multipleAttachmentsOn() {
        renderWithListLevelStyle(voiceNote = false, multipleAttachments = true)
        assertMagentaPainted("audio-file card via list-level audioBubbleStyle")
    }
}
