package com.cometchat.uikit.kotlin.presentation.shared.messagebubble

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.models.MediaMessage
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.testutils.MockFactory
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.audiobubble.CometChatAudioBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.audiobubble.CometChatAudioBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.audiosbubble.CometChatAudiosBubble
import com.google.android.material.card.MaterialCardView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * ENG-58568 (Views): an `audioBubbleStyle` set on the incoming/outgoing
 * [CometChatMessageBubbleStyle] via `setStyle()` never reaches the audio bubble, and
 * the audio-file card ignores the style's colours.
 *
 * [CometChatMessageBubble] passes the resolved incoming/outgoing style to
 * [InternalContentRenderer.bindContentView] as `style`, with a [BubbleStyles] that the
 * message list fills with action/call styles only. That is the call made here.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class ENG58568RegressionTest {

    private companion object {
        const val MAGENTA = 0xFFFF00FF.toInt()
        val INCOMING = UIKitConstants.MessageBubbleAlignment.LEFT
        val OUTGOING = UIKitConstants.MessageBubbleAlignment.RIGHT
    }

    private fun audioMessage(): MediaMessage = MockFactory.createMediaMessage(
        count = 1,
        type = CometChatConstants.MESSAGE_TYPE_AUDIO,
        mimeType = "audio/mpeg",
        extension = "mp3",
    )

    private fun withContext(block: (Context) -> Unit) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            block(activity)
        }
        scenario.close()
    }

    /** The customer's setup: audio style nested in the per-direction message bubble style. */
    private fun nestedStyle(context: Context, alignment: UIKitConstants.MessageBubbleAlignment) =
        CometChatMessageBubbleStyle(
            audioBubbleStyle = when (alignment) {
                OUTGOING -> CometChatAudioBubbleStyle.outgoing(context)
                else -> CometChatAudioBubbleStyle.incoming(context)
            }.copy(buttonBackgroundColor = MAGENTA, playIconTint = MAGENTA)
        )

    // ── AC6: nested style → single audio bubble / voice note ──

    @Test
    fun nestedIncomingStyle_reachesAudioBubble() = withContext { context ->
        val view = CometChatAudioBubble(context)
        val bound = InternalContentRenderer.bindContentView(
            view, audioMessage(), INCOMING, nestedStyle(context, INCOMING), BubbleStyles()
        )
        assertTrue("bindContentView should accept an audio message", bound)
        val button = view.findViewById<MaterialCardView>(R.id.iv_button)
        assertEquals(
            "ENG-58568: incoming audioBubbleStyle.buttonBackgroundColor (MAGENTA) not applied to the audio bubble",
            Integer.toHexString(MAGENTA),
            Integer.toHexString(button.cardBackgroundColor.defaultColor),
        )
    }

    @Test
    fun nestedOutgoingStyle_reachesAudioBubble() = withContext { context ->
        val view = CometChatAudioBubble(context)
        InternalContentRenderer.bindContentView(
            view, audioMessage(), OUTGOING, nestedStyle(context, OUTGOING), BubbleStyles()
        )
        val button = view.findViewById<MaterialCardView>(R.id.iv_button)
        assertEquals(
            "ENG-58568: outgoing audioBubbleStyle.buttonBackgroundColor (MAGENTA) not applied to the audio bubble",
            Integer.toHexString(MAGENTA),
            Integer.toHexString(button.cardBackgroundColor.defaultColor),
        )
    }

    // ── AC6 + AC7: nested style → audio-file card (multi-attachments on) ──

    @Test
    fun nestedIncomingStyle_reachesAudioFileCard() = withContext { context ->
        val view = CometChatAudiosBubble(context)
        InternalContentRenderer.bindContentView(
            view, audioMessage(), INCOMING, nestedStyle(context, INCOMING), BubbleStyles()
        )
        val button = view.findViewById<MaterialCardView>(R.id.audio_play_button)
        assertEquals(
            "ENG-58568: incoming audioBubbleStyle.buttonBackgroundColor (MAGENTA) not applied to the audio-file card",
            Integer.toHexString(MAGENTA),
            Integer.toHexString(button.cardBackgroundColor.defaultColor),
        )
    }

    // ── AC7: audio-file card honours a style that does reach it ──

    @Test
    fun audioFileCard_usesStyleButtonColour() = withContext { context ->
        val view = CometChatAudiosBubble(context)
        val styles = BubbleStyles(
            audioBubbleStyle = CometChatAudioBubbleStyle.incoming(context)
                .copy(buttonBackgroundColor = MAGENTA, playIconTint = MAGENTA)
        )
        InternalContentRenderer.bindContentView(
            view, audioMessage(), INCOMING, CometChatMessageBubbleStyle(), styles
        )
        val button = view.findViewById<MaterialCardView>(R.id.audio_play_button)
        assertEquals(
            "ENG-58568: audio-file card ignores audioBubbleStyle.buttonBackgroundColor (MAGENTA)",
            Integer.toHexString(MAGENTA),
            Integer.toHexString(button.cardBackgroundColor.defaultColor),
        )
    }
}
