package com.cometchat.uikit.compose.presentation.shared.messagebubble.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.presentation.messagelist.ui.CometChatMessageList
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatTextBubbleStyle
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.domain.repository.MessageListRepository
import com.cometchat.uikit.core.testutils.MockFactory
import com.cometchat.uikit.core.viewmodel.CometChatMessageListViewModel
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.robolectric.annotation.Config

/** The bubble's "translated" label, read from the kit's string so a wording change can't break the test. */
private val translatedLabel: String
    get() = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        .getString(com.cometchat.uikit.compose.R.string.cometchat_text_translated)

/**
 * ENG-57925: after Translate, the "Translated message" section does not appear in the
 * Compose text bubble until the row is scrolled off screen and back.
 *
 * `CometChatMessageListViewModel.translateMessage` writes `translated_message` into the
 * SAME `message.metadata` JSONObject and calls `updateMessage(message)` with the SAME
 * `TextMessage` instance. These tests reproduce exactly that, without network or SDK
 * session (CometChat statics are mocked), and assert the translation is shown without
 * disposing the row.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class ENG57925RegressionTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun textMessage(id: Long, text: String) =
        TextMessage("peer", text, CometChatConstants.RECEIVER_TYPE_USER).apply {
            this.id = id
            metadata = JSONObject()
        }

    /** Same mutation as `CometChatMessageListViewModel.translateMessage` on a success. */
    private fun translateInPlace(message: TextMessage, translated: String) {
        val metadata = message.metadata ?: JSONObject()
        metadata.put("translated_message", translated)
        message.metadata = metadata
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

    private fun incoming(id: Long, text: String, sender: User) =
        TextMessage("me", text, CometChatConstants.RECEIVER_TYPE_USER).apply {
            this.id = id
            this.sender = sender
            sentAt = MockFactory.FIXED_SENT_AT
            metadata = JSONObject()
        }

    // One empty page each way, so the list settles instead of paginating forever.
    private fun inertRepository(): MessageListRepository = mock {
        onBlocking { fetchPreviousMessages() } doReturn Result.success(emptyList())
        onBlocking { fetchNextMessages(any()) } doReturn Result.success(emptyList())
    }

    private fun countText(text: String): Int =
        composeRule.onAllNodesWithText(text).fetchSemanticsNodes().size

    /**
     * Bubble layer: the bubble is recomposed (a parameter changes) after the in-place
     * metadata change, but it must not keep the cached "no translation" result.
     */
    @Test
    fun translatedSection_appears_whenBubbleRecomposesAfterInPlaceMetadataChange() {
        val message = textMessage(id = 1L, text = "Guten Morgen")
        val revision = mutableIntStateOf(0)

        composeRule.setContent {
            CometChatTheme {
                CometChatTextBubble(
                    message = message,
                    alignment = UIKitConstants.MessageBubbleAlignment.LEFT,
                    modifier = Modifier.testTag("bubble-rev-${revision.intValue}"),
                    style = CometChatTextBubbleStyle.incoming(),
                )
            }
        }
        composeRule.waitForIdle()
        assertEquals("precondition: untranslated bubble has no translation section", 0, countText(translatedLabel))

        translateInPlace(message, "Good morning")
        revision.intValue++ // forces CometChatTextBubble to recompose with the same message instance
        composeRule.waitForIdle()

        assertEquals(
            "ENG-57925: bubble recomposed after Translate but still shows no \"Translated message\" section " +
                "(stale remember(message.id, message.metadata) cache)",
            1, countText(translatedLabel),
        )
        assertEquals("ENG-57925: translated text not shown in the bubble", 1, countText("Good morning"))
    }

    /**
     * List path (AC1, AC4), through the real Compose [CometChatMessageList] and the real
     * [CometChatMessageListViewModel]: Translate is triggered with the ViewModel's own option
     * handler, `CometChat.callExtension` answers with a translation, and the ViewModel mutates
     * the message in place, calls `updateMessage(sameInstance)` and emits `messageTranslated`.
     * The translation must appear without scrolling the row out and back.
     */
    @Test
    fun translatedSection_appears_withoutScroll_inCometChatMessageList() {
        val alice = MockFactory.createUser(uid = "u1", name = "Alice")
        val translated = incoming(id = 1L, text = "Guten Morgen", sender = alice)
        val other = incoming(id = 2L, text = "Wie geht's?", sender = alice)
        val viewModel = CometChatMessageListViewModel(inertRepository(), enableListeners = false).apply {
            setUser(alice)
            addMessage(translated)
            addMessage(other)
        }
        cometChat.`when`<Unit> {
            CometChat.callExtension(eq("message-translation"), eq("POST"), eq("/v2/translate"), any(), any())
        }.thenAnswer { inv ->
            inv.getArgument<CometChat.CallbackListener<JSONObject>>(4).onSuccess(
                JSONObject().put(
                    "data",
                    JSONObject().put(
                        "translations",
                        JSONArray().put(JSONObject().put("message_translated", "Good morning").put("language_translated", "en")),
                    ),
                )
            )
            null
        }

        composeRule.setContent {
            CometChatTheme {
                CometChatMessageList(
                    viewModel = viewModel,
                    user = alice,
                    autoFetch = false,
                    hideLoadingState = true,
                    disableReceipt = true,
                )
            }
        }
        composeRule.waitForIdle()
        assertEquals("precondition: message is on screen", 1, countText("Guten Morgen"))
        assertEquals("precondition: no translation section before Translate", 0, countText(translatedLabel))

        composeRule.runOnUiThread {
            viewModel.handleMessageOptionClick(
                ApplicationProvider.getApplicationContext(),
                UIKitConstants.MessageOption.TRANSLATE,
                translated,
            )
        }
        composeRule.waitForIdle()
        assertEquals(
            "precondition: the ViewModel stored the translation on the message",
            "Good morning", translated.metadata?.optString("translated_message"),
        )

        assertEquals(
            "ENG-57925: after Translate the bubble shows no \"Translated message\" section until scrolled off screen and back",
            1, countText(translatedLabel),
        )
        assertEquals("ENG-57925: translated text not shown without scrolling", 1, countText("Good morning"))
        assertEquals("other bubble must be unchanged", 1, countText("Wie geht's?"))
    }
}
