package com.cometchat.uikit.compose.presentation.shared.messagebubble

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.models.BaseMessage
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatAudioBubbleStyle
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp
import com.cometchat.chat.models.AIAssistantMessage
import com.cometchat.uikit.compose.presentation.shared.messagebubble.aiassistantbubble.CometChatAIAssistantBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatCollaborativeBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatImageBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatMeetCallBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatPollBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatStickerBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatVideoBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.LocalEnableMultipleAttachments
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatDeleteBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatFileBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatMessageBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatTextBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatMessageBubble
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.testutils.MockFactory
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * A per-type style nested in the incoming/outgoing bubble style must reach the bubble — the
 * shape the public "Message Bubble Styling" docs use. Also covers nested-beats-list-level
 * precedence.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class NestedBubbleStyleResolutionTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private companion object {
        val DOCS_INCOMING = Color(0xFFFEEDE1)
        val DOCS_OUTGOING = Color(0xFFF76808)
        val INCOMING = UIKitConstants.MessageBubbleAlignment.LEFT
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

    private fun render(
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        incoming: (@Composable () -> CometChatMessageBubbleStyle)? = null,
        outgoing: (@Composable () -> CometChatMessageBubbleStyle)? = null,
        listText: (@Composable () -> CometChatTextBubbleStyle)? = null,
        multipleAttachments: Boolean = false,
    ) {
        composeRule.setContent {
            CometChatTheme {
              CompositionLocalProvider(LocalEnableMultipleAttachments provides multipleAttachments) {
                CometChatMessageBubble(
                    message = message,
                    alignment = alignment,
                    incomingMessageBubbleStyle = incoming?.invoke(),
                    outgoingMessageBubbleStyle = outgoing?.invoke(),
                    textBubbleStyle = listText?.invoke(),
                )
              }
            }
        }
        composeRule.waitForIdle()
    }

    private fun assertPainted(colour: Color, what: String) =
        assertTrue("$what: nested style colour was not painted", colour.toArgb() in painted())

    // ── Docs "Text Bubble" → Jetpack Compose tab ──────────────────────────

    @Test
    fun docs_text_nestedIncoming() {
        render(
            MockFactory.createTextMessage(), INCOMING,
            incoming = {
                CometChatMessageBubbleStyle.default(
                    textBubbleStyle = CometChatTextBubbleStyle.default().copy(backgroundColor = DOCS_INCOMING)
                )
            },
        )
        assertPainted(DOCS_INCOMING, "text nested incoming")
    }

    @Test
    fun docs_text_nestedOutgoing() {
        render(
            MockFactory.createTextMessage(), OUTGOING,
            outgoing = {
                CometChatMessageBubbleStyle.default(
                    textBubbleStyle = CometChatTextBubbleStyle.default().copy(backgroundColor = DOCS_OUTGOING)
                )
            },
        )
        assertPainted(DOCS_OUTGOING, "text nested outgoing")
    }

    /** Nested text colour, not only the background. */
    @Test
    fun customer_text_nestedTextColor() {
        val red = Color(0xFFFF0000)
        render(
            MockFactory.createTextMessage(text = "MMMMMMMMMM"), OUTGOING,
            outgoing = {
                CometChatMessageBubbleStyle.default(
                    textBubbleStyle = CometChatTextBubbleStyle.default().copy(
                        backgroundColor = DOCS_INCOMING,
                        textColor = red,
                    )
                )
            },
        )
        val seen = painted()
        assertTrue("customer nested bg NOT painted", DOCS_INCOMING.toArgb() in seen)
        assertTrue("customer nested text colour NOT painted", red.toArgb() in seen)
    }

    @Test
    fun text_nestedBeatsListLevel() {
        render(
            MockFactory.createTextMessage(), INCOMING,
            incoming = {
                CometChatMessageBubbleStyle.default(
                    textBubbleStyle = CometChatTextBubbleStyle.default().copy(backgroundColor = DOCS_INCOMING)
                )
            },
            listText = { CometChatTextBubbleStyle.default().copy(backgroundColor = DOCS_OUTGOING) },
        )
        val seen = painted()
        assertTrue("nested text style should win", DOCS_INCOMING.toArgb() in seen)
        assertTrue("list-level text style should lose", DOCS_OUTGOING.toArgb() !in seen)
    }

    /** Control: the same style at list level. */
    @Test
    fun control_text_listLevel() {
        render(
            MockFactory.createTextMessage(), INCOMING,
            listText = { CometChatTextBubbleStyle.default().copy(backgroundColor = DOCS_INCOMING) },
        )
        assertPainted(DOCS_INCOMING, "text list-level")
    }

    /** Docs "Global Setup": hub background on the incoming/outgoing style itself. */
    @Test
    fun docs_global_hubBackground() {
        render(
            MockFactory.createTextMessage(), INCOMING,
            incoming = { CometChatMessageBubbleStyle.default(backgroundColor = DOCS_INCOMING) },
        )
        assertPainted(DOCS_INCOMING, "hub background")
    }

    // ── Docs "File Bubble" ────────────────────────────────────────────────

    @Test
    fun docs_file_nestedIncoming() {
        render(
            MockFactory.createMediaMessage(
                count = 1, type = CometChatConstants.MESSAGE_TYPE_FILE,
                mimeType = "application/pdf", extension = "pdf",
            ),
            INCOMING,
            incoming = {
                CometChatMessageBubbleStyle.default(
                    fileBubbleStyle = CometChatFileBubbleStyle.default().copy(
                        backgroundColor = DOCS_INCOMING, downloadIconTint = DOCS_OUTGOING,
                    )
                )
            },
        )
        assertPainted(DOCS_INCOMING, "file nested incoming")
    }

    // ── Docs "Delete Bubble" ──────────────────────────────────────────────

    @Test
    fun docs_delete_nestedOutgoing() {
        render(
            MockFactory.createTextMessage(deletedAt = 1_700_000_000L), OUTGOING,
            outgoing = {
                CometChatMessageBubbleStyle.default(
                    deleteBubbleStyle = CometChatDeleteBubbleStyle.default().copy(backgroundColor = DOCS_OUTGOING)
                )
            },
        )
        assertPainted(DOCS_OUTGOING, "delete nested outgoing")
    }

    // ── Docs "Audio Bubble" ──────────────────────────

    @Test
    fun docs_audio_nestedIncoming() {
        render(
            MockFactory.createMediaMessage(
                count = 1, type = CometChatConstants.MESSAGE_TYPE_AUDIO,
                mimeType = "audio/mpeg", extension = "mp3",
            ),
            INCOMING,
            incoming = {
                CometChatMessageBubbleStyle.default(
                    audioBubbleStyle = CometChatAudioBubbleStyle.default().copy(
                        playIconTint = DOCS_OUTGOING, backgroundColor = DOCS_INCOMING,
                    )
                )
            },
        )
        assertPainted(DOCS_INCOMING, "audio nested incoming")
    }

    // ── Every remaining type, in both attachment modes (the list default is ON) ──

    private fun media(type: String, mime: String, ext: String) =
        MockFactory.createMediaMessage(count = 1, type = type, mimeType = mime, extension = ext)

    private fun nestedBackground(
        what: String,
        message: BaseMessage,
        multipleAttachments: Boolean = false,
        nested: @Composable () -> CometChatMessageBubbleStyle,
    ) {
        render(message, INCOMING, incoming = nested, multipleAttachments = multipleAttachments)
        assertPainted(DOCS_INCOMING, what)
    }

    @Test fun image_nested_singleMode() = nestedBackground(
        "image single", media(CometChatConstants.MESSAGE_TYPE_IMAGE, "image/jpeg", "jpg"),
    ) { CometChatMessageBubbleStyle.default(imageBubbleStyle = CometChatImageBubbleStyle.default().copy(backgroundColor = DOCS_INCOMING)) }

    @Test fun image_nested_multiMode() = nestedBackground(
        "image multi", media(CometChatConstants.MESSAGE_TYPE_IMAGE, "image/jpeg", "jpg"), multipleAttachments = true,
    ) { CometChatMessageBubbleStyle.default(imageBubbleStyle = CometChatImageBubbleStyle.default().copy(backgroundColor = DOCS_INCOMING)) }

    @Test fun video_nested_singleMode() = nestedBackground(
        "video single", media(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4"),
    ) { CometChatMessageBubbleStyle.default(videoBubbleStyle = CometChatVideoBubbleStyle.default().copy(backgroundColor = DOCS_INCOMING)) }

    @Test fun video_nested_multiMode() = nestedBackground(
        "video multi", media(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4"), multipleAttachments = true,
    ) { CometChatMessageBubbleStyle.default(videoBubbleStyle = CometChatVideoBubbleStyle.default().copy(backgroundColor = DOCS_INCOMING)) }

    @Test fun file_nested_multiMode() = nestedBackground(
        "file multi", media(CometChatConstants.MESSAGE_TYPE_FILE, "application/pdf", "pdf"), multipleAttachments = true,
    ) { CometChatMessageBubbleStyle.default(fileBubbleStyle = CometChatFileBubbleStyle.default().copy(backgroundColor = DOCS_INCOMING)) }

    @Test fun audio_nested_multiMode() = nestedBackground(
        "audio multi", media(CometChatConstants.MESSAGE_TYPE_AUDIO, "audio/mpeg", "mp3"), multipleAttachments = true,
    ) { CometChatMessageBubbleStyle.default(audioBubbleStyle = CometChatAudioBubbleStyle.default().copy(backgroundColor = DOCS_INCOMING)) }

    @Test fun sticker_nested() = nestedBackground("sticker", MockFactory.createStickerMessage()) {
        CometChatMessageBubbleStyle.default(stickerBubbleStyle = CometChatStickerBubbleStyle.default().copy(backgroundColor = DOCS_INCOMING))
    }

    @Test fun poll_nested() = nestedBackground("poll", MockFactory.createPollMessage()) {
        CometChatMessageBubbleStyle.default(pollBubbleStyle = CometChatPollBubbleStyle.default().copy(backgroundColor = DOCS_INCOMING))
    }

    @Test fun collaborative_nested() = nestedBackground("collaborative", MockFactory.createCollaborativeMessage()) {
        CometChatMessageBubbleStyle.default(collaborativeBubbleStyle = CometChatCollaborativeBubbleStyle.default().copy(backgroundColor = DOCS_INCOMING))
    }

    @Test fun meetCall_nested() = nestedBackground("meet call", MockFactory.createMeetCallMessage()) {
        CometChatMessageBubbleStyle.default(meetCallBubbleStyle = CometChatMeetCallBubbleStyle.default().copy(backgroundColor = DOCS_INCOMING))
    }

    @Test fun aiAssistant_nested() = nestedBackground(
        "AI assistant",
        AIAssistantMessage("receiver-1", "text", "Hello from the agent").apply {
            id = 1L
            sentAt = 1_729_011_360L
            category = UIKitConstants.MessageCategory.AGENTIC
            receiverType = CometChatConstants.RECEIVER_TYPE_USER
        },
    ) {
        CometChatMessageBubbleStyle.default(
            aiAssistantBubbleStyle = CometChatAIAssistantBubbleStyle.default().copy(backgroundColor = DOCS_INCOMING)
        )
    }

    // Inner colours the docs snippets set, beyond the background.

    @Test fun video_nestedPlayIconTint_singleMode() {
        render(
            media(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4"), INCOMING,
            incoming = { CometChatMessageBubbleStyle.default(videoBubbleStyle = CometChatVideoBubbleStyle.default().copy(playIconTint = DOCS_OUTGOING)) },
        )
        assertPainted(DOCS_OUTGOING, "video play icon tint, single")
    }

    @Test fun collaborative_nestedSeparator() {
        val separator = Color(0xFFFBAA75)
        render(
            MockFactory.createCollaborativeMessage(), INCOMING,
            incoming = { CometChatMessageBubbleStyle.default(collaborativeBubbleStyle = CometChatCollaborativeBubbleStyle.default().copy(separatorColor = separator)) },
        )
        assertPainted(separator, "collaborative separator")
    }

    @Test fun meetCall_nestedCallIconTint() {
        render(
            MockFactory.createMeetCallMessage(), INCOMING,
            incoming = { CometChatMessageBubbleStyle.default(meetCallBubbleStyle = CometChatMeetCallBubbleStyle.default().copy(callIconTint = DOCS_OUTGOING)) },
        )
        assertPainted(DOCS_OUTGOING, "meet call icon tint")
    }

    // ── Multi-attachment grids take the customised values of the single style ──

    @Test fun video_nestedPlayIconTint_multiMode() {
        render(
            media(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4"), INCOMING,
            incoming = { CometChatMessageBubbleStyle.default(videoBubbleStyle = CometChatVideoBubbleStyle.incoming().copy(playIconTint = DOCS_OUTGOING)) },
            multipleAttachments = true,
        )
        assertPainted(DOCS_OUTGOING, "video grid play icon tint")
    }

    @Test fun video_nestedPlayBadge_multiMode() {
        val badge = Color(0xFF00C853)
        render(
            media(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4"), OUTGOING,
            outgoing = { CometChatMessageBubbleStyle.default(videoBubbleStyle = CometChatVideoBubbleStyle.outgoing().copy(playIconBackgroundColor = badge)) },
            multipleAttachments = true,
        )
        assertPainted(badge, "video grid play badge background")
    }

    @Test fun image_nestedCaptionColour_multiMode() {
        val red = Color(0xFFFF0000)
        render(
            MockFactory.createMediaMessage(
                count = 1, type = CometChatConstants.MESSAGE_TYPE_IMAGE,
                mimeType = "image/jpeg", extension = "jpg", caption = "MMMMMMMMMMMM",
            ),
            INCOMING,
            incoming = { CometChatMessageBubbleStyle.default(imageBubbleStyle = CometChatImageBubbleStyle.incoming().copy(captionTextColor = red)) },
            multipleAttachments = true,
        )
        assertPainted(red, "image grid caption colour")
    }

    @Test fun file_nestedDownloadTint_multiMode() {
        render(
            media(CometChatConstants.MESSAGE_TYPE_FILE, "application/pdf", "pdf"), INCOMING,
            incoming = { CometChatMessageBubbleStyle.default(fileBubbleStyle = CometChatFileBubbleStyle.incoming().copy(downloadIconTint = DOCS_OUTGOING)) },
            multipleAttachments = true,
        )
        assertPainted(DOCS_OUTGOING, "file card download icon tint")
    }

    @Test fun file_nestedTitleColour_multiMode() {
        val red = Color(0xFFFF0000)
        render(
            media(CometChatConstants.MESSAGE_TYPE_FILE, "application/pdf", "pdf"), INCOMING,
            incoming = { CometChatMessageBubbleStyle.default(fileBubbleStyle = CometChatFileBubbleStyle.incoming().copy(titleTextColor = red)) },
            multipleAttachments = true,
        )
        assertPainted(red, "file card title colour")
    }

    @Test fun audio_nestedPlayButton_multiMode() {
        render(
            media(CometChatConstants.MESSAGE_TYPE_AUDIO, "audio/mpeg", "mp3"), INCOMING,
            incoming = { CometChatMessageBubbleStyle.default(audioBubbleStyle = CometChatAudioBubbleStyle.incoming().copy(buttonBackgroundColor = DOCS_OUTGOING)) },
            multipleAttachments = true,
        )
        assertPainted(DOCS_OUTGOING, "audio card play button")
    }

    /** An untouched single style must not repaint the grids with single-bubble defaults. */
    @Test fun untouchedSingleStyles_keepGridDefaults() {
        var ok = emptyList<Boolean>()
        composeRule.setContent {
            CometChatTheme {
                val v = com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatVideosBubbleStyle.outgoing()
                val i = com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatImagesBubbleStyle.incoming()
                val f = com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatFilesBubbleStyle.outgoing()
                ok = listOf(
                    InternalContentRenderer.deriveVideosBubbleStyle(CometChatVideoBubbleStyle.outgoing(), v, CometChatVideoBubbleStyle.outgoing()) == v,
                    InternalContentRenderer.deriveImagesBubbleStyle(CometChatImageBubbleStyle.incoming(), i, CometChatImageBubbleStyle.incoming()) == i,
                    InternalContentRenderer.deriveFilesBubbleStyle(CometChatFileBubbleStyle.outgoing(), f, CometChatFileBubbleStyle.outgoing()) == f,
                )
            }
        }
        composeRule.waitForIdle()
        assertTrue("videos/images/files grid changed: $ok", ok.isNotEmpty() && ok.all { it })
    }

    // ── Individual (list-level) styles feed the grids the same way ──

    private fun renderListLevel(message: BaseMessage, alignment: UIKitConstants.MessageBubbleAlignment, multipleAttachments: Boolean = true,
                                video: (@Composable () -> CometChatVideoBubbleStyle)? = null,
                                file: (@Composable () -> CometChatFileBubbleStyle)? = null,
                                image: (@Composable () -> CometChatImageBubbleStyle)? = null,
                                audio: (@Composable () -> CometChatAudioBubbleStyle)? = null) {
        composeRule.setContent {
            CometChatTheme {
                CompositionLocalProvider(LocalEnableMultipleAttachments provides multipleAttachments) {
                    CometChatMessageBubble(
                        message = message, alignment = alignment,
                        videoBubbleStyle = video?.invoke(), fileBubbleStyle = file?.invoke(),
                        imageBubbleStyle = image?.invoke(), audioBubbleStyle = audio?.invoke(),
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    @Test fun listLevel_videoPlayIconTint_multiMode() {
        renderListLevel(media(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4"), INCOMING,
            video = { CometChatVideoBubbleStyle.incoming().copy(playIconTint = DOCS_OUTGOING) })
        assertPainted(DOCS_OUTGOING, "list-level video grid play icon")
    }

    @Test fun listLevel_videoPlayIconTint_singleMode() {
        renderListLevel(media(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4"), INCOMING, multipleAttachments = false,
            video = { CometChatVideoBubbleStyle.incoming().copy(playIconTint = DOCS_OUTGOING) })
        assertPainted(DOCS_OUTGOING, "list-level single video play icon")
    }

    @Test fun listLevel_fileDownloadTint_multiMode() {
        renderListLevel(media(CometChatConstants.MESSAGE_TYPE_FILE, "application/pdf", "pdf"), INCOMING,
            file = { CometChatFileBubbleStyle.incoming().copy(downloadIconTint = DOCS_OUTGOING) })
        assertPainted(DOCS_OUTGOING, "list-level file card download icon")
    }

    @Test fun listLevel_imageCaption_multiMode() {
        val red = Color(0xFFFF0000)
        renderListLevel(
            MockFactory.createMediaMessage(count = 1, type = CometChatConstants.MESSAGE_TYPE_IMAGE,
                mimeType = "image/jpeg", extension = "jpg", caption = "MMMMMMMMMMMM"),
            INCOMING, image = { CometChatImageBubbleStyle.incoming().copy(captionTextColor = red) })
        assertPainted(red, "list-level image grid caption")
    }

    @Test fun listLevel_audioPlayButton_multiMode() {
        renderListLevel(media(CometChatConstants.MESSAGE_TYPE_AUDIO, "audio/mpeg", "mp3"), INCOMING,
            audio = { CometChatAudioBubbleStyle.incoming().copy(buttonBackgroundColor = DOCS_OUTGOING) })
        assertPainted(DOCS_OUTGOING, "list-level audio card play button")
    }

    // ── Quote preview, "Edited" label and side defaults with per-side styles ──

    private val GREY = Color(0xFFE3E3E3)

    private fun quotedReply() = com.cometchat.chat.models.TextMessage("user-2", "Reply", CometChatConstants.RECEIVER_TYPE_USER).apply {
        id = 2L
        sender = com.cometchat.chat.models.User("user-1", "Sender")
        sentAt = MockFactory.FIXED_SENT_AT
        quotedMessage = com.cometchat.chat.models.TextMessage("user-2", "Original", CometChatConstants.RECEIVER_TYPE_USER).apply {
            id = 1L
            sender = com.cometchat.chat.models.User("user-1", "Sender")
            sentAt = MockFactory.FIXED_SENT_AT
        }
    }

    /** A quote-preview style on the side survives a per-type style nested on the same side. */
    @Test fun quotePreviewStyle_survivesNestedTextStyle() {
        val preview = Color(0xFFFF00FF)
        render(
            quotedReply(), OUTGOING,
            outgoing = {
                CometChatMessageBubbleStyle.default(
                    messagePreviewStyle = com.cometchat.uikit.compose.presentation.shared.messagepreview.CometChatMessagePreviewStyle
                        .outgoing().copy(backgroundColor = preview),
                    textBubbleStyle = CometChatTextBubbleStyle.outgoing().copy(backgroundColor = GREY, textColor = Color.Black),
                )
            },
        )
        assertPainted(preview, "quote preview with nested text style")
    }

    @Test fun editedLabel_followsCustomTextColour_unlessSetExplicitly() {
        var results = emptyList<Boolean>()
        composeRule.setContent {
            CometChatTheme {
                val out = CometChatTextBubbleStyle.outgoing()
                val blue = Color(0xFF0000FF)
                results = listOf(
                    // untouched style: unchanged
                    com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.resolveEditedLabelColor(out, out) == out.translatedTextColor,
                    // custom text colour only: label follows it
                    com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.resolveEditedLabelColor(out.copy(textColor = Color.Black), out) == Color.Black.copy(alpha = 0.7f),
                    // explicit translatedTextColor wins
                    com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.resolveEditedLabelColor(out.copy(textColor = Color.Black, translatedTextColor = blue), out) == blue,
                )
            }
        }
        composeRule.waitForIdle()
        assertTrue("edited label colour rules: $results", results.size == 3 && results.all { it })
    }

    private fun renderCapturing(
        message: BaseMessage,
        alignment: UIKitConstants.MessageBubbleAlignment,
        side: @Composable () -> CometChatMessageBubbleStyle,
    ): Triple<Int, Int, Set<Int>> {
        var primary = 0
        var incomingBg = 0
        composeRule.setContent {
            CometChatTheme {
                primary = CometChatTheme.colorScheme.primary.toArgb()
                incomingBg = CometChatTheme.colorScheme.backgroundColor4.toArgb()
                val st = side()
                CometChatMessageBubble(message = message, alignment = alignment, incomingMessageBubbleStyle = st, outgoingMessageBubbleStyle = st)
            }
        }
        composeRule.waitForIdle()
        return Triple(primary, incomingBg, painted())
    }

    /** Only the text style is set on the outgoing side: other types keep the outgoing default bubble. */
    @Test fun unstyledType_keepsOutgoingDefaultBubble() {
        val (primary, _, seen) = renderCapturing(media(CometChatConstants.MESSAGE_TYPE_FILE, "application/pdf", "pdf"), OUTGOING) {
            CometChatMessageBubbleStyle.default(textBubbleStyle = CometChatTextBubbleStyle.outgoing().copy(backgroundColor = GREY, textColor = Color.Black))
        }
        assertTrue("outgoing file bubble should keep the outgoing default background", primary in seen)
    }

    @Test fun unstyledType_keepsIncomingDefaultBubble() {
        val (_, incomingBg, seen) = renderCapturing(media(CometChatConstants.MESSAGE_TYPE_FILE, "application/pdf", "pdf"), INCOMING) {
            CometChatMessageBubbleStyle.default(textBubbleStyle = CometChatTextBubbleStyle.incoming().copy(backgroundColor = DOCS_INCOMING))
        }
        assertTrue("incoming file bubble should keep the incoming default background", incomingBg in seen)
    }

    /** The styled type itself is untouched by the layering. */
    @Test fun styledType_keepsItsOwnBackground() {
        val (primary, _, seen) = renderCapturing(MockFactory.createTextMessage(), OUTGOING) {
            CometChatMessageBubbleStyle.default(textBubbleStyle = CometChatTextBubbleStyle.outgoing().copy(backgroundColor = GREY, textColor = Color.Black))
        }
        assertTrue("text bubble keeps its own background", GREY.toArgb() in seen)
        assertTrue("text bubble must not take the outgoing default background", primary !in seen)
    }

    /** A background set on the side style itself always wins. */
    @Test fun explicitSideBackground_isKept() {
        val (primary, _, seen) = renderCapturing(media(CometChatConstants.MESSAGE_TYPE_FILE, "application/pdf", "pdf"), OUTGOING) {
            CometChatMessageBubbleStyle.default(backgroundColor = DOCS_OUTGOING)
        }
        assertTrue("explicit side background kept", DOCS_OUTGOING.toArgb() in seen)
        assertTrue("outgoing default must not replace an explicit background", primary !in seen)
    }

    // ── v5 parity: sub-styles on the incoming/outgoing style, and per-type extras ──

    private fun renderSide(message: BaseMessage, alignment: UIKitConstants.MessageBubbleAlignment, side: @Composable () -> CometChatMessageBubbleStyle) {
        composeRule.setContent {
            CometChatTheme {
                val st = side()
                CometChatMessageBubble(
                    message = message, alignment = alignment,
                    incomingMessageBubbleStyle = st, outgoingMessageBubbleStyle = st,
                    onAddMoreReactionsClick = {},
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun withReactions() = quotedReply().apply {
        quotedMessage = null
        reactions = listOf(com.cometchat.chat.models.ReactionCount().apply { reaction = "👍"; count = 2; reactedByMe = false })
    }

    @Test fun sideReactionStyle_coloursTheChips() {
        val chip = Color(0xFFFF00FF)
        renderSide(withReactions(), INCOMING) {
            CometChatMessageBubbleStyle.default(
                reactionStyle = com.cometchat.uikit.compose.presentation.shared.reaction.CometChatReactionStyle.default().copy(backgroundColor = chip)
            )
        }
        assertPainted(chip, "reaction chip background from the side's reactionStyle")
    }

    @Test fun sideAvatarStyle_appliesToTheBubbleAvatar() {
        val avatar = Color(0xFF00FF00)
        renderSide(
            quotedReply().apply { quotedMessage = null; receiverType = CometChatConstants.RECEIVER_TYPE_GROUP },
            INCOMING,
        ) {
            CometChatMessageBubbleStyle.default(
                avatarStyle = com.cometchat.uikit.compose.presentation.shared.baseelements.avatar.CometChatAvatarStyle.default(backgroundColor = avatar)
            )
        }
        assertPainted(avatar, "bubble avatar background from the side's avatarStyle")
    }

    @Test fun sideDateStyle_coloursTheTime() {
        val time = Color(0xFFFF0000)
        renderSide(MockFactory.createTextMessage(), INCOMING) {
            CometChatMessageBubbleStyle.default(
                dateStyle = com.cometchat.uikit.compose.presentation.shared.baseelements.date.DateStyle.default(
                    textColor = time,
                    textStyle = CometChatTheme.typography.heading1Bold,
                )
            )
        }
        assertPainted(time, "time colour from the side's dateStyle")
    }

    @Test fun imageStroke_isDrawn() {
        val stroke = Color(0xFF00FFFF)
        render(
            media(CometChatConstants.MESSAGE_TYPE_IMAGE, "image/jpeg", "jpg"), INCOMING,
            incoming = {
                CometChatMessageBubbleStyle.default(
                    imageBubbleStyle = CometChatImageBubbleStyle.incoming().copy(imageStrokeWidth = 6.dp, imageStrokeColor = stroke)
                )
            },
        )
        assertPainted(stroke, "image border")
    }
}

