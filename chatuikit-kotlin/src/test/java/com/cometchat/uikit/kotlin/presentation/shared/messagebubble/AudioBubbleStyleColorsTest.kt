package com.cometchat.uikit.kotlin.presentation.shared.messagebubble

import android.content.Context
import android.widget.ImageView
import android.widget.SeekBar
import androidx.activity.ComponentActivity
import androidx.core.graphics.ColorUtils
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
import com.cometchat.uikit.kotlin.theme.CometChatTheme
import com.google.android.material.card.MaterialCardView
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * ENG-58568 (Views): which audio style the renderer picks, and how the audio-file card
 * turns that style into colours.
 *
 * - an explicit [BubbleStyles.audioBubbleStyle] (pinned panel, programmatic) beats the
 *   one nested in the incoming/outgoing bubble style;
 * - the card takes play/pause tint, button background and waveform colours from a custom
 *   style, and keeps its own defaults for theme values (so default rendering is unchanged).
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class AudioBubbleStyleColorsTest {

    private companion object {
        const val MAGENTA = 0xFFFF00FF.toInt()
        const val CYAN = 0xFF00FFFF.toInt()
        const val RED = 0xFFFF0000.toInt()
        const val GREEN = 0xFF00FF00.toInt()
        const val BLUE = 0xFF0000FF.toInt()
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

    private fun hex(color: Int) = Integer.toHexString(color)

    private fun CometChatAudiosBubble.button() = findViewById<MaterialCardView>(R.id.audio_play_button)
    private fun CometChatAudiosBubble.playIcon() = findViewById<ImageView>(R.id.iv_play)
    private fun CometChatAudiosBubble.pauseIcon() = findViewById<ImageView>(R.id.iv_pause)
    private fun CometChatAudiosBubble.seek() = findViewById<SeekBar>(R.id.sb_audio_seek)

    private fun card(
        context: Context,
        alignment: UIKitConstants.MessageBubbleAlignment,
        audioStyle: CometChatAudioBubbleStyle,
    ): CometChatAudiosBubble = CometChatAudiosBubble(context).also {
        InternalContentRenderer.bindContentView(
            it, audioMessage(), alignment, CometChatMessageBubbleStyle(audioBubbleStyle = audioStyle), BubbleStyles()
        )
    }

    // ── AC6: renderer precedence ───────────────────────────────────────────

    @Test
    fun explicitBubbleStylesAudioStyle_beatsNestedStyle() = withContext { context ->
        val view = CometChatAudioBubble(context)
        InternalContentRenderer.bindContentView(
            view, audioMessage(), INCOMING,
            CometChatMessageBubbleStyle(
                audioBubbleStyle = CometChatAudioBubbleStyle.incoming(context).copy(buttonBackgroundColor = MAGENTA)
            ),
            BubbleStyles(
                audioBubbleStyle = CometChatAudioBubbleStyle.incoming(context).copy(buttonBackgroundColor = CYAN)
            )
        )
        val button = view.findViewById<MaterialCardView>(R.id.iv_button)
        assertEquals(hex(CYAN), hex(button.cardBackgroundColor.defaultColor))
    }

    // ── AC7: card colours from a custom style ──────────────────────────────

    @Test
    fun card_usesCustomPlayAndPauseTints() = withContext { context ->
        val view = card(
            context, INCOMING,
            CometChatAudioBubbleStyle.incoming(context).copy(playIconTint = MAGENTA, pauseIconTint = RED)
        )
        assertEquals(hex(MAGENTA), hex(view.playIcon().imageTintList!!.defaultColor))
        assertEquals(hex(RED), hex(view.pauseIcon().imageTintList!!.defaultColor))
    }

    @Test
    fun card_usesExplicitPlayedAndUnplayedWaveColours() = withContext { context ->
        val view = card(
            context, OUTGOING,
            CometChatAudioBubbleStyle.outgoing(context).copy(playedWaveColor = GREEN, unplayedWaveColor = BLUE)
        )
        assertEquals(hex(GREEN), hex(view.seek().progressTintList!!.defaultColor))
        assertEquals(hex(BLUE), hex(view.seek().progressBackgroundTintList!!.defaultColor))
    }

    @Test
    fun card_customAudioWaveColour_coloursSeekWithHalfAlphaTrack() = withContext { context ->
        val view = card(
            context, INCOMING,
            CometChatAudioBubbleStyle.incoming(context).copy(audioWaveColor = GREEN)
        )
        assertEquals(hex(GREEN), hex(view.seek().progressTintList!!.defaultColor))
        assertEquals(
            hex(ColorUtils.setAlphaComponent(GREEN, 128)),
            hex(view.seek().progressBackgroundTintList!!.defaultColor)
        )
    }

    // ── AC8: theme styles keep the card's own defaults ─────────────────────

    @Test
    fun card_incomingThemeStyle_keepsDefaultColours() = withContext { context ->
        val view = card(context, INCOMING, CometChatAudioBubbleStyle.incoming(context))
        val primary = CometChatTheme.getPrimaryColor(context)
        val white = CometChatTheme.getColorWhite(context)
        assertEquals(hex(primary), hex(view.button().cardBackgroundColor.defaultColor))
        assertEquals(hex(white), hex(view.playIcon().imageTintList!!.defaultColor))
        assertEquals(hex(white), hex(view.pauseIcon().imageTintList!!.defaultColor))
        assertEquals(hex(primary), hex(view.seek().progressTintList!!.defaultColor))
        assertEquals(
            hex(CometChatTheme.getNeutralColor400(context)),
            hex(view.seek().progressBackgroundTintList!!.defaultColor)
        )
    }

    @Test
    fun card_outgoingThemeStyle_keepsDefaultColours() = withContext { context ->
        val view = card(context, OUTGOING, CometChatAudioBubbleStyle.outgoing(context))
        val primary = CometChatTheme.getPrimaryColor(context)
        val white = CometChatTheme.getColorWhite(context)
        assertEquals(hex(white), hex(view.button().cardBackgroundColor.defaultColor))
        assertEquals(hex(primary), hex(view.playIcon().imageTintList!!.defaultColor))
        assertEquals(hex(primary), hex(view.pauseIcon().imageTintList!!.defaultColor))
        assertEquals(hex(white), hex(view.seek().progressTintList!!.defaultColor))
        assertEquals(
            hex(ColorUtils.setAlphaComponent(white, 77)),
            hex(view.seek().progressBackgroundTintList!!.defaultColor)
        )
    }

    /** Pinned panel: own messages are LEFT rows with the outgoing theme style in BubbleStyles. */
    @Test
    fun card_pinnedOwnMessage_keepsIncomingCardColours() = withContext { context ->
        val view = CometChatAudiosBubble(context)
        InternalContentRenderer.bindContentView(
            view, audioMessage(), INCOMING, CometChatMessageBubbleStyle(),
            BubbleStyles(audioBubbleStyle = CometChatAudioBubbleStyle.outgoing(context))
        )
        val primary = CometChatTheme.getPrimaryColor(context)
        assertEquals(hex(primary), hex(view.button().cardBackgroundColor.defaultColor))
        assertEquals(hex(primary), hex(view.seek().progressTintList!!.defaultColor))
    }
}
