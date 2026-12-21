package com.cometchat.uikit.kotlin.presentation.shared.messagebubble

import android.content.Context
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.view.View
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.testutils.MockFactory
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.deletebubble.CometChatDeleteBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.deletebubble.CometChatDeleteBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.filebubble.CometChatFileBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.filebubble.CometChatFileBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.textbubble.CometChatTextBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.textbubble.CometChatTextBubbleStyle
import com.cometchat.chat.models.AIAssistantMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.aiassistantbubble.CometChatAIAssistantBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.aiassistantbubble.CometChatAIAssistantBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.audiobubble.CometChatAudioBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.collaborativebubble.CometChatCollaborativeBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.collaborativebubble.CometChatCollaborativeBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.imagebubble.CometChatImageBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.imagebubble.CometChatImageBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.imagesbubble.CometChatImagesBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.meetcallbubble.CometChatMeetCallBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.meetcallbubble.CometChatMeetCallBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.pollbubble.CometChatPollBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.pollbubble.CometChatPollBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.stickerbubble.CometChatStickerBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.stickerbubble.CometChatStickerBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.videobubble.CometChatVideoBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.videobubble.CometChatVideoBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagepreview.CometChatMessagePreview
import com.cometchat.uikit.kotlin.presentation.shared.messagepreview.CometChatMessagePreviewStyle
import com.cometchat.uikit.kotlin.theme.CometChatTheme
import com.google.android.material.card.MaterialCardView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.mockStatic
import org.robolectric.annotation.Config

/**
 * Views: a per-type style nested in an incoming/outgoing bubble style set directly on the
 * bubble (object or style resource, not the app theme) must reach the content bubble.
 * An explicit [BubbleStyles] entry still wins.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class NestedBubbleStyleResolutionTest {

    private companion object {
        const val MAGENTA = 0xFFFF00FF.toInt()
        const val CYAN = 0xFF00FFFF.toInt()
        val INCOMING = UIKitConstants.MessageBubbleAlignment.LEFT
    }

    private fun withContext(block: (Context) -> Unit) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            block(activity)
        }
        scenario.close()
    }

    /** The style object the renderer handed to a content bubble. */
    private fun appliedStyle(view: View): Any? =
        view.javaClass.getDeclaredField("style").apply { isAccessible = true }.get(view)

    @Test
    fun text_nestedStyleApplies() = withContext { context ->
        val bubble = CometChatTextBubble(context)
        val nested = CometChatTextBubbleStyle.incoming(context).copy(textColor = MAGENTA)
        InternalContentRenderer.bindContentView(
            bubble, MockFactory.createTextMessage(), INCOMING,
            CometChatMessageBubbleStyle(textBubbleStyle = nested), BubbleStyles()
        )
        assertEquals(MAGENTA, bubble.getTextColor())
    }

    @Test
    fun text_explicitStyleBeatsNested() = withContext { context ->
        val bubble = CometChatTextBubble(context)
        InternalContentRenderer.bindContentView(
            bubble, MockFactory.createTextMessage(), INCOMING,
            CometChatMessageBubbleStyle(
                textBubbleStyle = CometChatTextBubbleStyle.incoming(context).copy(textColor = MAGENTA)
            ),
            BubbleStyles(textBubbleStyle = CometChatTextBubbleStyle.incoming(context).copy(textColor = CYAN))
        )
        assertEquals(CYAN, bubble.getTextColor())
    }

    @Test
    fun text_noNestedStyle_keepsThemeDefault() = withContext { context ->
        val bubble = CometChatTextBubble(context)
        InternalContentRenderer.bindContentView(
            bubble, MockFactory.createTextMessage(), INCOMING, CometChatMessageBubbleStyle(), BubbleStyles()
        )
        assertEquals(CometChatTextBubbleStyle.incoming(context).textColor, bubble.getTextColor())
        assertNotEquals(MAGENTA, bubble.getTextColor())
    }

    @Test
    fun delete_nestedStyleApplies() = withContext { context ->
        val bubble = CometChatDeleteBubble(context)
        val nested = CometChatDeleteBubbleStyle.incoming(context)
        InternalContentRenderer.bindContentView(
            bubble, MockFactory.createTextMessage().apply { deletedAt = 1_700_000_000L }, INCOMING,
            CometChatMessageBubbleStyle(deleteBubbleStyle = nested), BubbleStyles()
        )
        assertSame(nested, appliedStyle(bubble))
    }

    @Test
    fun file_nestedStyleApplies() = withContext { context ->
        val bubble = CometChatFileBubble(context)
        val nested = CometChatFileBubbleStyle.incoming(context)
        InternalContentRenderer.bindContentView(
            bubble,
            MockFactory.createMediaMessage(
                count = 1, type = CometChatConstants.MESSAGE_TYPE_FILE,
                mimeType = "application/pdf", extension = "pdf",
            ),
            INCOMING,
            CometChatMessageBubbleStyle(fileBubbleStyle = nested), BubbleStyles()
        )
        assertSame(nested, appliedStyle(bubble))
    }

    // ── The remaining types ───────────────────────────────────────────────

    private fun bind(view: View, message: com.cometchat.chat.models.BaseMessage, base: CometChatMessageBubbleStyle) =
        InternalContentRenderer.bindContentView(view, message, INCOMING, base, BubbleStyles())

    private fun media(type: String, mime: String, ext: String) =
        MockFactory.createMediaMessage(count = 1, type = type, mimeType = mime, extension = ext)

    @Test
    fun image_nestedStyleApplies_single() = withContext { context ->
        val bubble = CometChatImageBubble(context)
        val nested = CometChatImageBubbleStyle.incoming(context)
        bind(bubble, media(CometChatConstants.MESSAGE_TYPE_IMAGE, "image/jpeg", "jpg"), CometChatMessageBubbleStyle(imageBubbleStyle = nested))
        assertSame(nested, appliedStyle(bubble))
    }

    @Test
    fun image_nestedStyleApplies_grid() = withContext { context ->
        val bubble = CometChatImagesBubble(context)
        val nested = CometChatImageBubbleStyle.incoming(context)
        bind(bubble, media(CometChatConstants.MESSAGE_TYPE_IMAGE, "image/jpeg", "jpg"), CometChatMessageBubbleStyle(imageBubbleStyle = nested))
        assertSame(nested, appliedStyle(bubble))
    }

    @Test
    fun video_nestedStyleApplies() = withContext { context ->
        val bubble = CometChatVideoBubble(context)
        val nested = CometChatVideoBubbleStyle.incoming(context)
        bind(bubble, media(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4"), CometChatMessageBubbleStyle(videoBubbleStyle = nested))
        assertSame(nested, appliedStyle(bubble))
    }

    @Test
    fun sticker_nestedStyleApplies() = withContext { context ->
        val bubble = CometChatStickerBubble(context)
        val nested = CometChatStickerBubbleStyle.incoming(context)
        bind(bubble, MockFactory.createStickerMessage(), CometChatMessageBubbleStyle(stickerBubbleStyle = nested))
        assertSame(nested, appliedStyle(bubble))
    }

    @Test
    fun poll_nestedStyleApplies() = withContext { context ->
        val bubble = CometChatPollBubble(context)
        val nested = CometChatPollBubbleStyle.incoming(context)
        bind(bubble, MockFactory.createPollMessage(), CometChatMessageBubbleStyle(pollBubbleStyle = nested))
        assertSame(nested, appliedStyle(bubble))
    }

    @Test
    fun collaborative_nestedStyleApplies() = withContext { context ->
        val bubble = CometChatCollaborativeBubble(context)
        val nested = CometChatCollaborativeBubbleStyle.incoming(context)
        bind(bubble, MockFactory.createCollaborativeMessage(), CometChatMessageBubbleStyle(collaborativeBubbleStyle = nested))
        assertSame(nested, appliedStyle(bubble))
    }

    @Test
    fun meetCall_nestedStyleApplies() = withContext { context ->
        val bubble = CometChatMeetCallBubble(context)
        val nested = CometChatMeetCallBubbleStyle.incoming(context).copy(callIconTint = MAGENTA)
        bind(bubble, MockFactory.createMeetCallMessage(), CometChatMessageBubbleStyle(meetCallBubbleStyle = nested))
        assertEquals(MAGENTA, bubble.getCallIconTint())
    }

    @Test
    fun aiAssistant_nestedStyleApplies() = withContext { context ->
        val bubble = CometChatAIAssistantBubble(context)
        val nested = CometChatAIAssistantBubbleStyle.incoming(context).copy(backgroundColor = MAGENTA)
        bind(
            bubble,
            AIAssistantMessage("receiver-1", "text", "Hello").apply {
                category = UIKitConstants.MessageCategory.AGENTIC
            },
            CometChatMessageBubbleStyle(aiAssistantBubbleStyle = nested)
        )
        assertEquals(MAGENTA, (bubble as MaterialCardView).cardBackgroundColor.defaultColor)
    }

    @Test
    fun video_nestedPlayBadgeReachesGrid() = withContext { context ->
        val bubble = com.cometchat.uikit.kotlin.presentation.shared.messagebubble.videosbubble.CometChatVideosBubble(context)
        val nested = CometChatVideoBubbleStyle.incoming(context).copy(playIconTint = MAGENTA, playIconBackgroundColor = CYAN)
        bind(bubble, media(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4"), CometChatMessageBubbleStyle(videoBubbleStyle = nested))
        assertEquals(MAGENTA, bubble.playIconTint)
        assertEquals(CYAN, bubble.playIconBackgroundColor)
    }

    @Test
    fun video_noVideoStyle_gridKeepsDefaultBadge() = withContext { context ->
        val bubble = com.cometchat.uikit.kotlin.presentation.shared.messagebubble.videosbubble.CometChatVideosBubble(context)
        bind(bubble, media(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4"), CometChatMessageBubbleStyle())
        assertEquals(0, bubble.playIconTint)
        assertEquals(0, bubble.playIconBackgroundColor)
    }

    @Test
    fun audio_nestedStyleReachesAudioCards() = withContext { context ->
        val bubble = com.cometchat.uikit.kotlin.presentation.shared.messagebubble.audiosbubble.CometChatAudiosBubble(context)
        val nested = com.cometchat.uikit.kotlin.presentation.shared.messagebubble.audiobubble.CometChatAudioBubbleStyle.incoming(context)
        bind(bubble, media(CometChatConstants.MESSAGE_TYPE_AUDIO, "audio/mpeg", "mp3"), CometChatMessageBubbleStyle(audioBubbleStyle = nested))
        assertSame(nested, appliedStyle(bubble))
    }

    @Test
    fun file_nestedStyleReachesFileCards() = withContext { context ->
        val bubble = com.cometchat.uikit.kotlin.presentation.shared.messagebubble.filesbubble.CometChatFilesBubble(context)
        val nested = CometChatFileBubbleStyle.incoming(context)
        bind(bubble, media(CometChatConstants.MESSAGE_TYPE_FILE, "application/pdf", "pdf"), CometChatMessageBubbleStyle(fileBubbleStyle = nested))
        assertSame(nested, appliedStyle(bubble))
    }

    // ── Quote preview, "Edited" label and side defaults on the bubble itself ──

    private val BLACK = 0xFF000000.toInt()
    private val GREY = 0xFFE3E3E3.toInt()

    private fun withBubble(block: (Context, CometChatMessageBubble) -> Unit) = withContext { context ->
        block(context, CometChatMessageBubble(context))
    }

    private fun realText(text: String, block: com.cometchat.chat.models.TextMessage.() -> Unit = {}) =
        com.cometchat.chat.models.TextMessage("user-2", text, CometChatConstants.RECEIVER_TYPE_USER).apply {
            id = text.hashCode().toLong()
            sender = com.cometchat.chat.models.User("user-1", "Sender")
            sentAt = MockFactory.FIXED_SENT_AT
            block()
        }

    private fun View.anyCardWithBackground(color: Int): Boolean {
        if (this is MaterialCardView && cardBackgroundColor.defaultColor == color) return true
        if (this is android.view.ViewGroup) for (i in 0 until childCount) if (getChildAt(i).anyCardWithBackground(color)) return true
        return false
    }

    @Test
    fun quotePreviewStyle_onSideStyle_applies() = withBubble { context, bubble ->
        val preview = com.cometchat.uikit.kotlin.presentation.shared.messagepreview.CometChatMessagePreviewStyle
            .incoming(context).copy(backgroundColor = MAGENTA)
        bubble.setIncomingMessageBubbleStyleObject(CometChatMessageBubbleStyle.incoming(context).copy(messagePreviewStyle = preview))
        bubble.setMessage(realText("Reply") { quotedMessage = realText("Original") }, INCOMING)
        val previewView = bubble.findViewById<View>(com.cometchat.uikit.kotlin.R.id.reply_message_preview)
        org.junit.Assert.assertTrue("quote preview should take the side style's preview background", previewView.anyCardWithBackground(MAGENTA))
    }

    @Test
    fun editedLabel_followsCustomTextColour() = withBubble { context, bubble ->
        val nested = CometChatTextBubbleStyle.outgoing(context).copy(textColor = BLACK)
        bubble.setOutgoingMessageBubbleStyleObject(CometChatMessageBubbleStyle.outgoing(context).copy(textBubbleStyle = nested))
        bubble.setMessage(realText("Edited") { editedAt = MockFactory.FIXED_SENT_AT + 5; editedBy = "user-1" }, UIKitConstants.MessageBubbleAlignment.RIGHT)
        val edited = bubble.findViewById<android.widget.TextView>(com.cometchat.uikit.kotlin.R.id.text_edited)
        assertEquals(androidx.core.graphics.ColorUtils.setAlphaComponent(BLACK, 178), edited.currentTextColor)
    }

    @Test
    fun editedLabel_rules() = withContext { context ->
        val out = CometChatTextBubbleStyle.outgoing(context)
        // untouched: unchanged
        assertEquals(
            out.translatedTextColor,
            com.cometchat.uikit.kotlin.presentation.shared.messagebubble.textbubble.resolveEditedLabelColor(out, out)
        )
        // explicit translatedTextColor wins
        assertEquals(
            CYAN,
            com.cometchat.uikit.kotlin.presentation.shared.messagebubble.textbubble.resolveEditedLabelColor(
                out.copy(textColor = BLACK, translatedTextColor = CYAN), out
            )
        )
    }

    @Test
    fun sideStyleBuiltFromScratch_keepsSideDefaultBubble() = withBubble { context, bubble ->
        bubble.setOutgoingMessageBubbleStyleObject(
            CometChatMessageBubbleStyle(textBubbleStyle = CometChatTextBubbleStyle.outgoing(context).copy(textColor = BLACK))
        )
        bubble.setMessage(media(CometChatConstants.MESSAGE_TYPE_FILE, "application/pdf", "pdf"), UIKitConstants.MessageBubbleAlignment.RIGHT)
        val card = bubble.findViewById<MaterialCardView>(com.cometchat.uikit.kotlin.R.id.message_bubble)
        val side = CometChatMessageBubbleStyle.outgoing(context)
        assertEquals(side.backgroundColor, card.cardBackgroundColor.defaultColor)
        assertEquals(side.cornerRadius, card.radius)
    }

    @Test
    fun sideStyleWithOwnBackground_isKept() = withBubble { context, bubble ->
        bubble.setOutgoingMessageBubbleStyleObject(CometChatMessageBubbleStyle(backgroundColor = GREY))
        bubble.setMessage(media(CometChatConstants.MESSAGE_TYPE_FILE, "application/pdf", "pdf"), UIKitConstants.MessageBubbleAlignment.RIGHT)
        val card = bubble.findViewById<MaterialCardView>(com.cometchat.uikit.kotlin.R.id.message_bubble)
        assertEquals(GREY, card.cardBackgroundColor.defaultColor)
    }

    /** A kit style always carries a background, so 0 on one is the app asking for no background. */
    @Test
    fun sideStyleMadeTransparent_staysTransparent() = withBubble { context, bubble ->
        val transparent = android.graphics.Color.TRANSPARENT
        bubble.setOutgoingMessageBubbleStyleObject(CometChatMessageBubbleStyle.outgoing(context).copy(backgroundColor = transparent))
        bubble.setIncomingMessageBubbleStyleObject(CometChatMessageBubbleStyle.incoming(context).copy(backgroundColor = transparent))
        bubble.setMessage(realText("Plain"), UIKitConstants.MessageBubbleAlignment.RIGHT)
        assertEquals("sent", transparent, bubble.cardColor())
        bubble.setMessage(realText("Plain"), INCOMING)
        assertEquals("received", transparent, bubble.cardColor())
    }

    /** The same for a style built from scratch: set to transparent is not the same as not set. */
    @Test
    fun sideStyleFromScratchMadeTransparent_staysTransparent() = withBubble { _, bubble ->
        val transparent = android.graphics.Color.TRANSPARENT
        val clear = CometChatMessageBubbleStyle(backgroundColor = transparent)
        bubble.setOutgoingMessageBubbleStyleObject(clear)
        bubble.setIncomingMessageBubbleStyleObject(clear)
        bubble.setMessage(realText("Plain"), UIKitConstants.MessageBubbleAlignment.RIGHT)
        assertEquals("sent", transparent, bubble.cardColor())
        bubble.setMessage(realText("Plain"), INCOMING)
        assertEquals("received", transparent, bubble.cardColor())
    }

    /** Values set next to the background don't change what "not set" means. */
    @Test
    fun sideStyleFromScratchWithoutBackground_usesTheSideDefault() = withBubble { context, bubble ->
        val partial = CometChatMessageBubbleStyle(
            cornerRadius = 20f, timestampTextAppearance = CometChatTheme.getTextAppearanceCaption2Regular(context)
        )
        bubble.setOutgoingMessageBubbleStyleObject(partial)
        bubble.setIncomingMessageBubbleStyleObject(partial)
        bubble.setMessage(realText("Plain"), UIKitConstants.MessageBubbleAlignment.RIGHT)
        assertEquals("sent", CometChatMessageBubbleStyle.outgoing(context).backgroundColor, bubble.cardColor())
        bubble.setMessage(realText("Plain"), INCOMING)
        assertEquals("received", CometChatMessageBubbleStyle.incoming(context).backgroundColor, bubble.cardColor())
    }

    /** A drawable is a background too, and the card under it must not get the "not set" value as a colour. */
    @Test
    fun sideStyleFromScratchWithADrawable_drawsOnlyTheDrawable() = withBubble { _, bubble ->
        val image = ColorDrawable(CYAN)
        bubble.setOutgoingMessageBubbleStyleObject(CometChatMessageBubbleStyle(backgroundDrawable = image))
        bubble.setMessage(realText("Plain"), UIKitConstants.MessageBubbleAlignment.RIGHT)
        val card = bubble.findViewById<MaterialCardView>(com.cometchat.uikit.kotlin.R.id.message_bubble)
        assertSame(image, card.background)
        assertEquals(android.graphics.Color.TRANSPARENT, bubble.cardColor())
    }

    // ── A per-type style's background is painted by the wrapper bubble ──

    private fun CometChatMessageBubble.cardColor(): Int =
        findViewById<MaterialCardView>(com.cometchat.uikit.kotlin.R.id.message_bubble).cardBackgroundColor.defaultColor

    @Test
    fun perTypeBackground_text_paintsTheBubble() = withBubble { context, bubble ->
        val nested = CometChatTextBubbleStyle.outgoing(context).copy(backgroundColor = GREY)
        bubble.setOutgoingMessageBubbleStyleObject(CometChatMessageBubbleStyle.outgoing(context).copy(textBubbleStyle = nested))
        bubble.setMessage(realText("Plain"), UIKitConstants.MessageBubbleAlignment.RIGHT)
        assertEquals(GREY, bubble.cardColor())
    }

    @Test
    fun perTypeBackground_file_paintsTheBubble() = withBubble { context, bubble ->
        val nested = CometChatFileBubbleStyle.incoming(context).copy(backgroundColor = MAGENTA)
        bubble.setIncomingMessageBubbleStyleObject(CometChatMessageBubbleStyle.incoming(context).copy(fileBubbleStyle = nested))
        bubble.setMessage(media(CometChatConstants.MESSAGE_TYPE_FILE, "application/pdf", "pdf"), INCOMING)
        assertEquals(MAGENTA, bubble.cardColor())
    }

    /** A recycled bubble must not keep the previous message's per-type background. */
    @Test
    fun perTypeBackground_isResetForTheNextMessage() = withBubble { context, bubble ->
        val nested = CometChatTextBubbleStyle.outgoing(context).copy(backgroundColor = GREY)
        bubble.setOutgoingMessageBubbleStyleObject(CometChatMessageBubbleStyle.outgoing(context).copy(textBubbleStyle = nested))
        bubble.setMessage(realText("Plain"), UIKitConstants.MessageBubbleAlignment.RIGHT)
        bubble.setMessage(media(CometChatConstants.MESSAGE_TYPE_FILE, "application/pdf", "pdf"), UIKitConstants.MessageBubbleAlignment.RIGHT)
        assertEquals(CometChatMessageBubbleStyle.outgoing(context).backgroundColor, bubble.cardColor())
    }

    /** With no per-type background the bubble keeps the side's background. */
    @Test
    fun noPerTypeBackground_keepsSideBackground() = withBubble { context, bubble ->
        bubble.setMessage(realText("Plain"), UIKitConstants.MessageBubbleAlignment.RIGHT)
        assertEquals(CometChatMessageBubbleStyle.outgoing(context).backgroundColor, bubble.cardColor())
        bubble.setMessage(realText("Plain"), INCOMING)
        assertEquals(CometChatMessageBubbleStyle.incoming(context).backgroundColor, bubble.cardColor())
    }

    private val sent = UIKitConstants.MessageBubbleAlignment.RIGHT

    private fun CometChatMessageBubble.card(): MaterialCardView =
        findViewById(com.cometchat.uikit.kotlin.R.id.message_bubble)

    /** One message of each type that has its own bubble style. */
    private fun everyType() = mapOf(
        "text" to realText("Plain"),
        "image" to media(CometChatConstants.MESSAGE_TYPE_IMAGE, "image/jpeg", "jpg"),
        "video" to media(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4"),
        "audio" to media(CometChatConstants.MESSAGE_TYPE_AUDIO, "audio/mpeg", "mp3"),
        "file" to media(CometChatConstants.MESSAGE_TYPE_FILE, "application/pdf", "pdf"),
        "deleted" to MockFactory.createDeletedMessage(),
        "poll" to MockFactory.createPollMessage(),
        "collaborative" to MockFactory.createCollaborativeMessage(),
        "meeting" to MockFactory.createMeetCallMessage()
    )

    /** Transparent is a value like any other: the side's background must not come back. */
    @Test
    fun perTypeTransparentBackground_isUsed_forEveryType() = withBubble { context, bubble ->
        val clear = android.graphics.Color.TRANSPARENT
        val side = CometChatMessageBubbleStyle.outgoing(context).copy(
            textBubbleStyle = CometChatTextBubbleStyle.outgoing(context).copy(backgroundColor = clear),
            imageBubbleStyle = CometChatImageBubbleStyle.outgoing(context).copy(backgroundColor = clear),
            videoBubbleStyle = CometChatVideoBubbleStyle.outgoing(context).copy(backgroundColor = clear),
            audioBubbleStyle = CometChatAudioBubbleStyle.outgoing(context).copy(backgroundColor = clear),
            fileBubbleStyle = CometChatFileBubbleStyle.outgoing(context).copy(backgroundColor = clear),
            deleteBubbleStyle = CometChatDeleteBubbleStyle.outgoing(context).copy(backgroundColor = clear),
            pollBubbleStyle = CometChatPollBubbleStyle.outgoing(context).copy(backgroundColor = clear),
            collaborativeBubbleStyle = CometChatCollaborativeBubbleStyle.outgoing(context).copy(backgroundColor = clear),
            meetCallBubbleStyle = CometChatMeetCallBubbleStyle.outgoing(context).copy(backgroundColor = clear)
        )
        val messages = everyType()
        bubble.setOutgoingMessageBubbleStyleObject(side)
        val wrong = messages.filter { (_, message) ->
            bubble.setMessage(message, sent)
            bubble.cardColor() != clear
        }.keys
        assertEquals("types that kept the side's background", emptySet<String>(), wrong)
    }

    @Test
    fun perTypeTransparentStroke_isUsed() = withBubble { context, bubble ->
        val nested = CometChatTextBubbleStyle.outgoing(context).copy(strokeColor = android.graphics.Color.TRANSPARENT)
        bubble.setOutgoingMessageBubbleStyleObject(
            CometChatMessageBubbleStyle.outgoing(context).copy(strokeWidth = 4f, strokeColor = MAGENTA, textBubbleStyle = nested)
        )
        bubble.setMessage(realText("Plain"), sent)
        assertEquals(android.graphics.Color.TRANSPARENT, bubble.card().strokeColor)
        assertEquals(4, bubble.card().strokeWidth)
    }

    /** A type's own background replaces the side's, whether that one is a colour or a drawable. */
    @Test
    fun perTypeBackground_replacesTheSideDrawable() = withBubble { context, bubble ->
        val image = ColorDrawable(CYAN)
        bubble.setOutgoingMessageBubbleStyleObject(
            CometChatMessageBubbleStyle.outgoing(context).copy(
                backgroundDrawable = image,
                textBubbleStyle = CometChatTextBubbleStyle.outgoing(context).copy(backgroundColor = GREY)
            )
        )
        val file = media(CometChatConstants.MESSAGE_TYPE_FILE, "application/pdf", "pdf")
        bubble.setMessage(file, sent)
        assertSame("a type with no background of its own", image, bubble.card().background)
        bubble.setMessage(realText("Plain"), sent)
        assertNotSame("a type with its own background", image, bubble.card().background)
        assertEquals(GREY, bubble.cardColor())
        bubble.setMessage(file, sent)
        assertSame("the side's drawable again", image, bubble.card().background)
    }

    @Test
    fun perTypeBackground_replacesTheSideDrawable_forEveryType() = withBubble { context, bubble ->
        val image = ColorDrawable(CYAN)
        bubble.setOutgoingMessageBubbleStyleObject(
            CometChatMessageBubbleStyle.outgoing(context).copy(
                backgroundDrawable = image,
                textBubbleStyle = CometChatTextBubbleStyle.outgoing(context).copy(backgroundColor = GREY),
                imageBubbleStyle = CometChatImageBubbleStyle.outgoing(context).copy(backgroundColor = GREY),
                videoBubbleStyle = CometChatVideoBubbleStyle.outgoing(context).copy(backgroundColor = GREY),
                audioBubbleStyle = CometChatAudioBubbleStyle.outgoing(context).copy(backgroundColor = GREY),
                fileBubbleStyle = CometChatFileBubbleStyle.outgoing(context).copy(backgroundColor = GREY),
                deleteBubbleStyle = CometChatDeleteBubbleStyle.outgoing(context).copy(backgroundColor = GREY),
                pollBubbleStyle = CometChatPollBubbleStyle.outgoing(context).copy(backgroundColor = GREY),
                collaborativeBubbleStyle = CometChatCollaborativeBubbleStyle.outgoing(context).copy(backgroundColor = GREY),
                meetCallBubbleStyle = CometChatMeetCallBubbleStyle.outgoing(context).copy(backgroundColor = GREY)
            )
        )
        val wrong = everyType().filter { (_, message) ->
            bubble.setMessage(message, sent)
            bubble.card().background === image || bubble.cardColor() != GREY
        }.keys
        assertEquals("types drawn on the side's drawable", emptySet<String>(), wrong)
    }

    /** A recycled bubble must not keep the previous message's background drawable, nor its padding. */
    @Test
    fun perTypeDrawable_isResetForTheNextMessage() = withBubble { context, bubble ->
        val image = object : ColorDrawable(CYAN) {
            override fun getPadding(padding: Rect): Boolean = true.also { padding.set(7, 7, 7, 7) }
        }
        val file = media(CometChatConstants.MESSAGE_TYPE_FILE, "application/pdf", "pdf")
        bubble.setOutgoingMessageBubbleStyleObject(
            CometChatMessageBubbleStyle.outgoing(context).copy(
                textBubbleStyle = CometChatTextBubbleStyle.outgoing(context).copy(backgroundDrawable = image)
            )
        )
        bubble.setMessage(file, sent)
        val background = bubble.card().background
        val padding = bubble.card().paddingLeft
        bubble.setMessage(realText("Plain"), sent)
        assertSame("the text style's drawable", image, bubble.card().background)
        bubble.setMessage(file, sent)
        assertSame("the bubble's own background", background, bubble.card().background)
        assertEquals("padding", padding, bubble.card().paddingLeft)
    }

    /** A drawable set on the bubble view itself stays when the styles bring none. */
    @Test
    fun viewDrawable_staysAfterAStyleDrawable() = withBubble { context, bubble ->
        val own = ColorDrawable(MAGENTA)
        bubble.setOutgoingMessageBubbleStyleObject(
            CometChatMessageBubbleStyle.outgoing(context).copy(
                textBubbleStyle = CometChatTextBubbleStyle.outgoing(context).copy(backgroundDrawable = ColorDrawable(CYAN))
            )
        )
        val file = media(CometChatConstants.MESSAGE_TYPE_FILE, "application/pdf", "pdf")
        bubble.setMessage(realText("Plain"), sent)
        bubble.setBackgroundDrawable(own)
        bubble.setMessage(file, sent)
        assertSame("set between two messages", own, bubble.card().background)
        bubble.setMessage(realText("Plain"), sent)
        bubble.setMessage(file, sent)
        assertSame("after another style drawable", own, bubble.card().background)
    }

    /** Stickers keep their transparent wrapper by default. */
    @Test
    fun stickerDefault_staysTransparent() = withBubble { _, bubble ->
        bubble.setMessage(MockFactory.createStickerMessage(), INCOMING)
        assertEquals(android.graphics.Color.TRANSPARENT, bubble.cardColor())
    }

    // ── v5 parity: a per-type style's container, time, name and receipt values ──

    @Test
    fun perTypeCornerAndStroke_applyToTheBubble() = withBubble { context, bubble ->
        val nested = CometChatTextBubbleStyle.outgoing(context).copy(cornerRadius = 3f, strokeWidth = 5f, strokeColor = MAGENTA)
        bubble.setOutgoingMessageBubbleStyleObject(CometChatMessageBubbleStyle.outgoing(context).copy(textBubbleStyle = nested))
        bubble.setMessage(realText("Plain"), UIKitConstants.MessageBubbleAlignment.RIGHT)
        val card = bubble.findViewById<MaterialCardView>(com.cometchat.uikit.kotlin.R.id.message_bubble)
        assertEquals(3f, card.radius)
        assertEquals(5, card.strokeWidth)
        assertEquals(MAGENTA, card.strokeColor)
    }

    @Test
    fun perTypeDateStyle_appliesToTheTime() = withBubble { context, bubble ->
        val date = com.cometchat.uikit.kotlin.presentation.shared.baseelements.date.CometChatDateStyle.default(context).copy(textColor = MAGENTA)
        val nested = CometChatTextBubbleStyle.outgoing(context).copy(dateStyle = date)
        bubble.setOutgoingMessageBubbleStyleObject(CometChatMessageBubbleStyle.outgoing(context).copy(textBubbleStyle = nested))
        bubble.setMessage(realText("Plain"), UIKitConstants.MessageBubbleAlignment.RIGHT)
        val dateView = bubble.findViewById<View>(com.cometchat.uikit.kotlin.R.id.date_time)
        val applied = dateView.javaClass.getDeclaredField("style").apply { isAccessible = true }.get(dateView)
            as com.cometchat.uikit.kotlin.presentation.shared.baseelements.date.CometChatDateStyle
        assertEquals(MAGENTA, applied.textColor)
    }

    @Test
    fun perTypeSenderNameColour_appliesToTheHeader() = withBubble { context, bubble ->
        val nested = CometChatTextBubbleStyle.incoming(context).copy(senderNameTextColor = MAGENTA)
        bubble.setIncomingMessageBubbleStyleObject(CometChatMessageBubbleStyle.incoming(context).copy(textBubbleStyle = nested))
        bubble.setMessage(realText("Hi group") { receiverType = CometChatConstants.RECEIVER_TYPE_GROUP; receiverUid = "g1" }, INCOMING)
        val name = bubble.findViewById<android.widget.TextView>(com.cometchat.uikit.kotlin.R.id.cometchat_bubble_header_name_tv)
        assertEquals(MAGENTA, name.currentTextColor)
    }

    @Test
    fun contentOverrides_leaveUnsetValuesAlone() = withContext { context ->
        val base = CometChatMessageBubbleStyle.outgoing(context)
        val merged = ContentStyleOverrides.of(CometChatTextBubbleStyle()).applyTo(base)
        assertEquals(base, merged)
    }

    @Test
    fun newMessageIndicator_takesListAttributes() = withContext { context ->
        val adapter = com.cometchat.uikit.kotlin.presentation.messagelist.adapter.MessageAdapter()
        adapter.newMessageIndicatorSeparatorColor = MAGENTA
        adapter.newMessageIndicatorTextColor = CYAN
        val holder = adapter.onCreateNewMessageViewHolder(android.widget.FrameLayout(context))
        adapter.onBindNewMessageViewHolder(holder, 0, 1L)
        val left = holder.itemView.findViewById<View>(com.cometchat.uikit.kotlin.R.id.cometchat_unread_messages_header_divider_left)
        assertEquals(MAGENTA, (left.background as android.graphics.drawable.ColorDrawable).color)
        val text = holder.itemView.findViewById<android.widget.TextView>(com.cometchat.uikit.kotlin.R.id.cometchat_unread_messages_header_text)
        assertEquals(CYAN, text.currentTextColor)
    }

    /** XML route: the theme's own text bubble style carries the dark text colour. */
    @Test
    fun editedLabel_followsTextColour_whenTheThemeSetsIt() = withBubble { context, bubble ->
        val themed = CometChatTextBubbleStyle.outgoing(context).copy(textColor = BLACK)
        bubble.setOutgoingMessageBubbleStyleObject(CometChatMessageBubbleStyle.outgoing(context).copy(textBubbleStyle = themed))
        bubble.setMessage(realText("Edited") { editedAt = MockFactory.FIXED_SENT_AT + 5; editedBy = "user-1" }, UIKitConstants.MessageBubbleAlignment.RIGHT)
        val edited = bubble.findViewById<android.widget.TextView>(com.cometchat.uikit.kotlin.R.id.text_edited)
        assertNotEquals(android.graphics.Color.WHITE, edited.currentTextColor)
    }

    // ── Unstyled bubbles keep their side defaults (theme-default side styles) ──

    private val OUTGOING = UIKitConstants.MessageBubbleAlignment.RIGHT

    /** The list reads its side styles from the theme like this, then passes them to every bubble. */
    private fun listSideStyle(context: Context, outgoing: Boolean): CometChatMessageBubbleStyle {
        val attr = if (outgoing) R.attr.cometchatOutgoingMessageBubbleStyle else R.attr.cometchatIncomingMessageBubbleStyle
        val theme = context.obtainStyledAttributes(intArrayOf(attr))
        val res = theme.getResourceId(0, 0)
        theme.recycle()
        val ta = context.obtainStyledAttributes(res, R.styleable.CometChatMessageBubble)
        return if (outgoing) CometChatMessageBubbleStyle.fromTypedArrayOutgoing(context, ta)
        else CometChatMessageBubbleStyle.fromTypedArrayIncoming(context, ta)
    }

    @Test
    fun themeSideStyles_nestedTextAndCollaborative_useOutgoingDefaults() = withContext { context ->
        val text = CometChatTextBubbleStyle.outgoing(context)
        val collaborative = CometChatCollaborativeBubbleStyle.outgoing(context)
        for (side in listOf(CometChatMessageBubbleStyle.outgoing(context), listSideStyle(context, outgoing = true))) {
            assertEquals(text.linkPreviewBackgroundColor, side.textBubbleStyle!!.linkPreviewBackgroundColor)
            assertEquals(collaborative.separatorColor, side.collaborativeBubbleStyle!!.separatorColor)
        }
        // The two sides' defaults differ, so this would catch incoming defaults on the outgoing side.
        assertNotEquals(CometChatTextBubbleStyle.incoming(context).linkPreviewBackgroundColor, text.linkPreviewBackgroundColor)
        assertNotEquals(CometChatCollaborativeBubbleStyle.incoming(context).separatorColor, collaborative.separatorColor)
    }

    @Test
    fun themeSideStyles_nestedTextAndCollaborative_useIncomingDefaults() = withContext { context ->
        for (side in listOf(CometChatMessageBubbleStyle.incoming(context), listSideStyle(context, outgoing = false))) {
            assertEquals(
                CometChatTextBubbleStyle.incoming(context).linkPreviewBackgroundColor,
                side.textBubbleStyle!!.linkPreviewBackgroundColor
            )
            assertEquals(
                CometChatCollaborativeBubbleStyle.incoming(context).separatorColor,
                side.collaborativeBubbleStyle!!.separatorColor
            )
        }
    }

    @Test
    fun unstyledOutgoingText_linkPreviewKeepsOutgoingBackground() = withContext { context ->
        val bubble = CometChatTextBubble(context)
        InternalContentRenderer.bindContentView(
            bubble, MockFactory.createTextMessage(), OUTGOING, listSideStyle(context, outgoing = true), BubbleStyles()
        )
        assertEquals(
            CometChatTextBubbleStyle.outgoing(context).linkPreviewBackgroundColor,
            (appliedStyle(bubble) as CometChatTextBubbleStyle).linkPreviewBackgroundColor
        )
    }

    private fun quoteTitleColor(bubble: CometChatMessageBubble): Int =
        bubble.findViewById<CometChatMessagePreview>(R.id.reply_message_preview).getTitleView().currentTextColor

    /** The kit theme's outgoing preview style sets no colours, so they come from the side's defaults. */
    @Test
    fun themeSideStyles_quotePreview_usesOutgoingDefaults() = withContext { context ->
        for (side in listOf(CometChatMessageBubbleStyle.outgoing(context), listSideStyle(context, outgoing = true))) {
            assertEquals(CometChatMessagePreviewStyle.outgoing(context), side.messagePreviewStyle)
        }
    }

    @Test
    fun unstyledOutgoingReply_quoteKeepsOutgoingColours() = withBubble { context, bubble ->
        bubble.setOutgoingMessageBubbleStyleObject(listSideStyle(context, outgoing = true))
        val reply = realText("Reply") { quotedMessage = realText("Original") }
        // The quote takes the outgoing style only when the sender is the logged-in user.
        mockStatic(CometChat::class.java).use { cometChat ->
            cometChat.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(reply.sender)
            bubble.setMessage(reply, OUTGOING)
        }
        val expected = CometChatMessagePreviewStyle.outgoing(context)
        val quote = bubble.findViewById<View>(R.id.reply_message_preview)
        assertTrue("quote should keep the outgoing background", quote.anyCardWithBackground(expected.backgroundColor))
        assertEquals(expected.titleTextColor, quoteTitleColor(bubble))
    }

    /** Style resource route, with a preview style that sets no colours on the incoming side. */
    @Test
    fun incomingReply_quoteWithoutColours_usesIncomingDefaults() = withBubble { context, bubble ->
        bubble.setIncomingMessageBubbleStyle(R.style.CometChatOutgoingMessageBubbleStyle)
        bubble.setMessage(realText("Reply") { quotedMessage = realText("Original") }, INCOMING)
        val expected = CometChatMessagePreviewStyle.incoming(context)
        val quote = bubble.findViewById<View>(R.id.reply_message_preview)
        assertTrue("quote should take the incoming background", quote.anyCardWithBackground(expected.backgroundColor))
        assertEquals(expected.titleTextColor, quoteTitleColor(bubble))
    }

    @Test
    fun unstyledVideoGrid_keepsItsOwnTranslucentBadge() = withContext { context ->
        for ((alignment, outgoing) in listOf(OUTGOING to true, INCOMING to false)) {
            val bubble = com.cometchat.uikit.kotlin.presentation.shared.messagebubble.videosbubble.CometChatVideosBubble(context)
            InternalContentRenderer.bindContentView(
                bubble, media(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4"), alignment,
                listSideStyle(context, outgoing), BubbleStyles()
            )
            assertEquals(0, bubble.playIconTint)
            assertEquals(0, bubble.playIconBackgroundColor)
        }
    }

    @Test
    fun videoGrid_nestedStyle_appliesOnlyTheChangedBadgeValue() = withContext { context ->
        val bubble = com.cometchat.uikit.kotlin.presentation.shared.messagebubble.videosbubble.CometChatVideosBubble(context)
        val nested = CometChatVideoBubbleStyle.outgoing(context).copy(playIconTint = MAGENTA)
        InternalContentRenderer.bindContentView(
            bubble, media(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4"), OUTGOING,
            listSideStyle(context, outgoing = true).copy(videoBubbleStyle = nested), BubbleStyles()
        )
        assertEquals(MAGENTA, bubble.playIconTint)
        assertEquals(0, bubble.playIconBackgroundColor)
    }

    // ── Values a per-type style leaves unset must not change the bubble ──

    private fun allViews(view: View): List<View> =
        listOf(view) + if (view is android.view.ViewGroup) (0 until view.childCount).flatMap { allViews(view.getChildAt(it)) } else emptyList()

    private fun files(count: Int) = MockFactory.createMediaMessage(
        count = count, type = CometChatConstants.MESSAGE_TYPE_FILE, mimeType = "application/pdf", extension = "pdf"
    )

    /** Tints of the visible icons plus the colour of the "Show more" text, on a files bubble. */
    private fun fileAccents(bubble: CometChatMessageBubble): Set<Int> {
        val views = allViews(bubble).filter { it.visibility == View.VISIBLE }
        val icons = views.filterIsInstance<android.widget.ImageView>().mapNotNull { it.imageTintList?.defaultColor }
        val toggle = views.filterIsInstance<android.widget.TextView>().filter { it.text.startsWith("Show") }.map { it.currentTextColor }
        assertTrue("no download icon found", icons.isNotEmpty())
        assertTrue("no Show more text found", toggle.isNotEmpty())
        return (icons + toggle).toSet()
    }

    @Test
    fun incomingFiles_unstyled_keepThePrimaryAccent() = withBubble { context, bubble ->
        bubble.setEnableMultipleAttachments(true)
        bubble.setMessage(files(6), INCOMING)
        assertEquals(setOf(CometChatTheme.getPrimaryColor(context)), fileAccents(bubble))
    }

    @Test
    fun outgoingFiles_unstyled_keepTheWhiteAccent() = withBubble { context, bubble ->
        bubble.setEnableMultipleAttachments(true)
        bubble.setMessage(files(6), OUTGOING)
        assertEquals(setOf(CometChatTheme.getColorWhite(context)), fileAccents(bubble))
    }

    @Test
    fun incomingFiles_downloadTintSetByTheApp_isUsed() = withBubble { context, bubble ->
        bubble.setEnableMultipleAttachments(true)
        val nested = CometChatFileBubbleStyle.incoming(context).copy(fileDownloadIconTint = MAGENTA)
        bubble.setIncomingMessageBubbleStyleObject(CometChatMessageBubbleStyle.incoming(context).copy(fileBubbleStyle = nested))
        bubble.setMessage(files(6), INCOMING)
        assertEquals(setOf(MAGENTA), fileAccents(bubble))
    }

    @Test
    fun sideBorder_isDrawnOnVideoBubbles() {
        for (multipleAttachments in listOf(true, false)) for (alignment in listOf(INCOMING, OUTGOING)) withBubble { context, bubble ->
            bubble.setEnableMultipleAttachments(multipleAttachments)
            bubble.setIncomingMessageBubbleStyleObject(CometChatMessageBubbleStyle.incoming(context).copy(strokeWidth = 12f, strokeColor = MAGENTA))
            bubble.setOutgoingMessageBubbleStyleObject(CometChatMessageBubbleStyle.outgoing(context).copy(strokeWidth = 12f, strokeColor = MAGENTA))
            bubble.setMessage(media(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4"), alignment)
            val card = bubble.findViewById<MaterialCardView>(R.id.message_bubble)
            assertEquals("border width, $alignment multiple=$multipleAttachments", 12, card.strokeWidth)
            assertEquals(MAGENTA, card.strokeColorStateList?.defaultColor)
        }
    }

    /** The theme's per-type styles set no border or corner radius, so the side's values must survive every type. */
    @Test
    fun themePerTypeStyles_keepTheSideBorderAndRadius() = withContext { context ->
        val base = CometChatMessageBubbleStyle.incoming(context).copy(strokeWidth = 12f, strokeColor = MAGENTA, cornerRadius = 30f)
        val overrides = mapOf(
            "text" to listOf(CometChatTextBubbleStyle.incoming(context), CometChatTextBubbleStyle.outgoing(context)).map { ContentStyleOverrides.of(it) },
            "image" to listOf(CometChatImageBubbleStyle.incoming(context), CometChatImageBubbleStyle.outgoing(context)).map { ContentStyleOverrides.of(it) },
            "video" to listOf(CometChatVideoBubbleStyle.incoming(context), CometChatVideoBubbleStyle.outgoing(context)).map { ContentStyleOverrides.of(it) },
            "audio" to listOf(CometChatAudioBubbleStyle.incoming(context), CometChatAudioBubbleStyle.outgoing(context)).map { ContentStyleOverrides.of(it) },
            "file" to listOf(CometChatFileBubbleStyle.incoming(context), CometChatFileBubbleStyle.outgoing(context)).map { ContentStyleOverrides.of(it) },
            "delete" to listOf(CometChatDeleteBubbleStyle.incoming(context), CometChatDeleteBubbleStyle.outgoing(context)).map { ContentStyleOverrides.of(it) },
            "poll" to listOf(CometChatPollBubbleStyle.incoming(context), CometChatPollBubbleStyle.outgoing(context)).map { ContentStyleOverrides.of(it) },
            "sticker" to listOf(CometChatStickerBubbleStyle.incoming(context), CometChatStickerBubbleStyle.outgoing(context)).map { ContentStyleOverrides.of(it) },
            "collaborative" to listOf(CometChatCollaborativeBubbleStyle.incoming(context), CometChatCollaborativeBubbleStyle.outgoing(context)).map { ContentStyleOverrides.of(it) },
            "meetCall" to listOf(CometChatMeetCallBubbleStyle.incoming(context), CometChatMeetCallBubbleStyle.outgoing(context)).map { ContentStyleOverrides.of(it) },
        )
        for ((type, sides) in overrides) for (applied in sides.map { it.applyTo(base) }) {
            assertEquals("$type border width", 12f, applied.strokeWidth)
            assertEquals("$type border colour", MAGENTA, applied.strokeColor)
            assertEquals("$type corner radius", 30f, applied.cornerRadius)
        }
    }

    @Test
    fun videoBorderWidth_fromXml_isReadAndZeroIsKept() = withContext { context ->
        fun read(value: String?): Float {
            val attrs = org.robolectric.Robolectric.buildAttributeSet()
            if (value != null) attrs.addAttribute(R.attr.cometchatVideoBubbleStrokeWidth, value)
            return CometChatVideoBubbleStyle.fromTypedArray(
                context, context.obtainStyledAttributes(attrs.build(), R.styleable.CometChatVideoBubble)
            ).strokeWidth
        }
        assertEquals(DIMENSION_NOT_SET, read(null))
        assertEquals(0f, read("0"))
        assertEquals(3f, read("3"))
    }
}
