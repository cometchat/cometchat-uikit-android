package com.cometchat.uikit.compose.presentation.shared.messagebubble

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.models.MediaMessage
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatAudioBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatAudiosBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatMessageBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatMessageBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.LocalEnableMultipleAttachments
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.resolveAudioWaveColors
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.testutils.MockFactory
import com.cometchat.uikit.core.utils.AudioBubbleStateManager
import com.cometchat.uikit.core.utils.PlayState
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * ENG-58568: how an audio bubble style reaches voice notes and audio-file cards.
 *
 * - precedence: nested incoming/outgoing `audioBubbleStyle` beats the list-level one;
 * - audio-file cards derive play glyph, button and seek colours from the audio style;
 * - `pauseIconTint` tints the pause glyph while playing (state seeded in
 *   [AudioBubbleStateManager], since nothing plays under Robolectric);
 * - `audioWaveColor` colours the played bars while `playedBarColor` is the factory value.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class AudioBubbleStyleResolutionTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private companion object {
        val MAGENTA = Color(0xFFFF00FF)
        val CYAN = Color(0xFF00FFFF)
        val RED = Color(0xFFFF0000)
        val GREEN = Color(0xFF00FF00)
        val BLUE = Color(0xFF0000FF)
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

    /** Renders [message] through the bubble, with optional nested and list-level audio styles. */
    private fun render(
        message: MediaMessage,
        alignment: UIKitConstants.MessageBubbleAlignment = INCOMING,
        multipleAttachments: Boolean = true,
        nested: (@androidx.compose.runtime.Composable () -> CometChatAudioBubbleStyle)? = null,
        listLevel: (@androidx.compose.runtime.Composable () -> CometChatAudioBubbleStyle)? = null,
    ) {
        composeRule.setContent {
            CometChatTheme {
                val nestedStyle = nested?.invoke()
                CompositionLocalProvider(LocalEnableMultipleAttachments provides multipleAttachments) {
                    CometChatMessageBubble(
                        message = message,
                        alignment = alignment,
                        incomingMessageBubbleStyle = nestedStyle?.let {
                            CometChatMessageBubbleStyle.default(
                                backgroundColor = CometChatTheme.colorScheme.backgroundColor4,
                                audioBubbleStyle = it,
                            )
                        },
                        outgoingMessageBubbleStyle = nestedStyle?.let {
                            CometChatMessageBubbleStyle.default(
                                backgroundColor = CometChatTheme.colorScheme.primary,
                                audioBubbleStyle = it,
                            )
                        },
                        audioBubbleStyle = listLevel?.invoke(),
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    // ── AC3: precedence ────────────────────────────────────────────────────

    @Test
    fun nestedStyleBeatsListLevel_voiceNote() {
        render(
            audioMessage(voiceNote = true),
            nested = { CometChatAudioBubbleStyle.incoming().copy(buttonBackgroundColor = CYAN) },
            listLevel = { CometChatAudioBubbleStyle.incoming().copy(buttonBackgroundColor = MAGENTA) },
        )
        val colours = paintedColours()
        assertTrue("nested CYAN button not painted", CYAN.toArgb() in colours)
        assertFalse("list-level MAGENTA button painted over nested style", MAGENTA.toArgb() in colours)
    }

    @Test
    fun nestedStyleBeatsListLevel_audioFileCard() {
        render(
            audioMessage(voiceNote = false),
            nested = { CometChatAudioBubbleStyle.incoming().copy(buttonBackgroundColor = CYAN) },
            listLevel = { CometChatAudioBubbleStyle.incoming().copy(buttonBackgroundColor = MAGENTA) },
        )
        val colours = paintedColours()
        assertTrue("nested CYAN button not painted on the card", CYAN.toArgb() in colours)
        assertFalse("list-level MAGENTA button painted over nested style", MAGENTA.toArgb() in colours)
    }

    @Test
    fun listLevelStyleAppliesWhenNoNestedStyle_audioFileCard() {
        render(
            audioMessage(voiceNote = false),
            listLevel = { CometChatAudioBubbleStyle.incoming().copy(buttonBackgroundColor = MAGENTA) },
        )
        assertTrue("list-level MAGENTA button not painted on the card", MAGENTA.toArgb() in paintedColours())
    }

    @Test
    fun nestedOutgoingStyle_reachesAudioFileCard() {
        render(
            audioMessage(voiceNote = false),
            alignment = OUTGOING,
            nested = { CometChatAudioBubbleStyle.outgoing().copy(buttonBackgroundColor = CYAN) },
        )
        assertTrue("nested outgoing CYAN button not painted on the card", CYAN.toArgb() in paintedColours())
    }

    // ── AC4: play vs pause glyph tint ──────────────────────────────────────

    /** Nothing plays under Robolectric; seed PLAYING (setter is private) so the pause glyph shows. */
    private fun seedPlaying(stateId: Int, url: String) {
        val state = AudioBubbleStateManager.getOrCreate(stateId, url, null)
        state.javaClass.getDeclaredField("playState").apply { isAccessible = true }.set(state, PlayState.PLAYING)
        assertEquals(PlayState.PLAYING, state.playState)
    }

    @Test
    fun voiceNote_playingShowsPauseGlyphInPauseIconTint() {
        val message = audioMessage(voiceNote = true)
        seedPlaying(message.id.toInt(), message.attachment.fileUrl)
        composeRule.mainClock.autoAdvance = false
        render(
            message,
            nested = { CometChatAudioBubbleStyle.incoming().copy(playIconTint = MAGENTA, pauseIconTint = RED) },
        )
        val colours = paintedColours()
        assertTrue("pause glyph not tinted with pauseIconTint (RED)", RED.toArgb() in colours)
        assertFalse("pause glyph tinted with playIconTint (MAGENTA)", MAGENTA.toArgb() in colours)
    }

    @Test
    fun voiceNote_idleShowsPlayGlyphInPlayIconTint() {
        render(
            audioMessage(voiceNote = true),
            nested = { CometChatAudioBubbleStyle.incoming().copy(playIconTint = MAGENTA, pauseIconTint = RED) },
        )
        val colours = paintedColours()
        assertTrue("play glyph not tinted with playIconTint (MAGENTA)", MAGENTA.toArgb() in colours)
        assertFalse("play glyph tinted with pauseIconTint (RED)", RED.toArgb() in colours)
    }

    @Test
    fun audioFileCard_playingShowsPauseGlyphInPauseIconTint() {
        val message = audioMessage(voiceNote = false)
        val url = message.attachment.fileUrl
        seedPlaying(url.hashCode(), url)
        composeRule.mainClock.autoAdvance = false
        render(
            message,
            nested = { CometChatAudioBubbleStyle.incoming().copy(playIconTint = MAGENTA, pauseIconTint = RED) },
        )
        val colours = paintedColours()
        assertTrue("card pause glyph not tinted with pauseIconTint (RED)", RED.toArgb() in colours)
        assertFalse("card pause glyph tinted with playIconTint (MAGENTA)", MAGENTA.toArgb() in colours)
    }

    // ── AC5 + AC2: colour mapping (pure functions) ─────────────────────────

    private fun <T> inComposition(block: @androidx.compose.runtime.Composable () -> T): T {
        var result: T? = null
        composeRule.setContent { CometChatTheme { result = block() } }
        composeRule.waitForIdle()
        @Suppress("UNCHECKED_CAST")
        return result as T
    }

    @Test
    fun audioWaveColor_coloursPlayedBars_whenPlayedBarColorIsDefault() {
        val (defaults, custom) = inComposition {
            CometChatAudioBubbleStyle.incoming() to CometChatAudioBubbleStyle.incoming().copy(audioWaveColor = GREEN)
        }
        val (played, unplayed) = resolveAudioWaveColors(custom, defaults)
        assertEquals(GREEN, played)
        assertEquals(GREEN.copy(alpha = 0.5f), unplayed)
    }

    @Test
    fun explicitPlayedBarColor_beatsAudioWaveColor() {
        val (defaults, custom) = inComposition {
            CometChatAudioBubbleStyle.incoming() to
                CometChatAudioBubbleStyle.incoming().copy(audioWaveColor = GREEN, playedBarColor = RED, unplayedBarColor = BLUE)
        }
        assertEquals(RED to BLUE, resolveAudioWaveColors(custom, defaults))
    }

    @Test
    fun audioWaveColor_keepsExplicitUnplayedBarColor() {
        val (defaults, custom) = inComposition {
            CometChatAudioBubbleStyle.outgoing() to
                CometChatAudioBubbleStyle.outgoing().copy(audioWaveColor = GREEN, unplayedBarColor = BLUE)
        }
        assertEquals(GREEN to BLUE, resolveAudioWaveColors(custom, defaults))
    }

    @Test
    fun defaultStyle_waveColoursUnchanged() {
        val defaults = inComposition { CometChatAudioBubbleStyle.outgoing() }
        assertEquals(
            defaults.playedBarColor to defaults.unplayedBarColor,
            resolveAudioWaveColors(defaults, defaults)
        )
    }

    @Test
    fun audioFileCard_derivesColoursFromAudioStyle() {
        val (base, audioDefaults, audio) = inComposition {
            Triple(
                CometChatAudiosBubbleStyle.incoming(),
                CometChatAudioBubbleStyle.incoming(),
                CometChatAudioBubbleStyle.incoming().copy(
                    playIconTint = RED,
                    buttonBackgroundColor = MAGENTA,
                    playedBarColor = GREEN,
                    unplayedBarColor = BLUE,
                )
            )
        }
        val card = InternalContentRenderer.deriveAudiosBubbleStyle(audio, base, audioDefaults)
        assertEquals(MAGENTA, card.playButtonBackgroundColor)
        assertEquals(RED, card.playIconTint)
        assertEquals(GREEN, card.seekFillColor)
        assertEquals(BLUE, card.seekTrackColor)
        // Everything else stays on the card's own defaults.
        assertEquals(base.copy(
            playButtonBackgroundColor = MAGENTA, playIconTint = RED, seekFillColor = GREEN, seekTrackColor = BLUE
        ), card)
    }
}
