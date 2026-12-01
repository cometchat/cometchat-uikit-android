package com.cometchat.uikit.compose.screenshots

import androidx.activity.ComponentActivity
import com.cometchat.uikit.compose.presentation.shared.layoutdirection.resetKitLocaleCache
import com.cometchat.uikit.core.CometChatLayoutDirection
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.Attachment
import com.cometchat.chat.models.BaseMessage
import com.cometchat.chat.models.Conversation
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.MediaMessage
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.presentation.search.ui.SearchConversationItem
import com.cometchat.uikit.compose.presentation.search.ui.SearchMessageItem
import com.cometchat.uikit.compose.presentation.shared.layoutdirection.CometChatDirectionRoot
import org.json.JSONArray
import org.json.JSONObject
import org.mockito.Mockito
import androidx.activity.compose.setContent
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.compose.presentation.search.ui.CometChatSearch
import com.cometchat.uikit.compose.presentation.utils.RoborazziConfig
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.compose.theme.darkColorScheme
import com.cometchat.uikit.compose.theme.lightColorScheme
import com.cometchat.uikit.core.constants.SearchFilter
import com.cometchat.uikit.core.factory.CometChatSearchViewModelFactory
import com.cometchat.uikit.core.viewmodel.CometChatSearchViewModel
import com.github.takahirom.roborazzi.RoborazziRule
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * ENG-38678 — CometChatSearch themed golden, Phase 3 Slice 3b (snapshot layer).
 *
 * LAYER: snapshot / Roborazzi. Captures the real CometChatSearch surface (search
 * bar + filter chips + initial state) themed light and dark — the "one themed
 * baseline per major surface" that doubles as the dark-theme check.
 * Goldens: screenshot-gallery/compose/search/.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class CometChatSearchScreenshotTest {

    @get:Rule(order = 0)
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @get:Rule(order = 1)
    val roborazziRule = RoborazziRule(
        options = RoborazziRule.Options(
            outputDirectoryPath = "../screenshot-gallery/compose/search"
        )
    )

    private fun newViewModel(): CometChatSearchViewModel =
        CometChatSearchViewModelFactory().create(CometChatSearchViewModel::class.java)

    private fun capture() {
        composeTestRule.onRoot().captureRoboImage(roborazziOptions = RoborazziConfig.options())
    }

    @Test
    fun search_light() {
        composeTestRule.setContent {
            CometChatTheme(colorScheme = lightColorScheme()) {
                CometChatSearch(
                    viewModel = newViewModel(),
                    searchFilters = listOf(SearchFilter.PHOTOS, SearchFilter.VIDEOS),
                )
            }
        }
        capture()
    }

    @Test
    @Config(qualifiers = "w400dp-h800dp-night-xxhdpi")
    fun search_dark() {
        composeTestRule.setContent {
            CometChatTheme(colorScheme = darkColorScheme()) {
                CometChatSearch(
                    viewModel = newViewModel(),
                    searchFilters = listOf(SearchFilter.PHOTOS, SearchFilter.VIDEOS),
                )
            }
        }
        capture()
    }

    // ── ENG-57299: row texts take the row's direction; long names are cut at their end ──
    // A long English name ending in "!", an Arabic name and a short English name ending in "!".
    // In an RTL list (the kit setting, `layoutDirection = RTL`) the English names read as one RTL
    // paragraph (the "!" sits at the row's end, on the left; the long name is cut at its end,
    // the "…" next to the avatar side). LTR rows are unchanged. Light/dark × English (LTR) /
    // Arabic kit strings (`ar`, RTL).

    /** The `ar` variants below must not leave the kit's cached locale behind (see [resetKitLocaleCache]). */
    @org.junit.Before
    @org.junit.After
    fun resetLocaleCache() = resetKitLocaleCache()

    // CometChatSearch needs a live search to show results, so this fixture draws the two result
    // rows it uses (SearchConversationItem, SearchMessageItem) with one conversation and a text,
    // image, audio (3 files) and link message.

    private val longName = "Alexander Maximilian Montgomery-Wellington the Third!"

    private fun user(uid: String, name: String) = User().apply { this.uid = uid; this.name = name }

    private fun message(id: Long, text: String, sender: User) =
        TextMessage("me", text, CometChatConstants.RECEIVER_TYPE_USER).apply {
            this.id = id; this.sender = sender; receiver = user("me", "Me")
            sentAt = 1735689600L; updatedAt = 1735689600L; category = CometChatConstants.CATEGORY_MESSAGE
        }

    private fun media(id: Long, type: String, mime: String, ext: String, sender: User, count: Int, caption: String?) =
        MediaMessage("me", type, CometChatConstants.RECEIVER_TYPE_USER).apply {
            this.id = id; this.sender = sender; receiver = user("me", "Me")
            sentAt = 1735689600L; updatedAt = 1735689600L; category = CometChatConstants.CATEGORY_MESSAGE
            if (count == 1) {
                attachment = Attachment().apply {
                    fileUrl = "https://cdn.example.com/photo.$ext"; fileName = "photo.$ext"
                    fileExtension = ext; fileMimeType = mime; fileSize = 1000
                }
            } else {
                metadata = JSONObject().put("attachments", JSONArray().apply {
                    (1..count).forEach {
                        put(JSONObject().put("url", "https://cdn.example.com/n$it.$ext").put("fileName", "note $it.$ext")
                            .put("extension", ext).put("mimeType", mime).put("size", 1000))
                    }
                })
            }
            caption?.let { this.caption = it }
        }

    private fun resultConversation(): Conversation = Conversation("c1", CometChatConstants.CONVERSATION_TYPE_GROUP).apply {
        val group = Group().apply { guid = "g1"; name = longName; groupType = CometChatConstants.GROUP_TYPE_PUBLIC }
        conversationWith = group
        lastMessage = message(1L, "Release notes draft is in the shared doc!", user("bang", "George Alan!")).apply {
            receiverType = CometChatConstants.RECEIVER_TYPE_GROUP; receiver = group
        }
    }

    private fun resultMessages(): List<BaseMessage> = listOf(
        message(2L, "See you at six!", user("long", longName)),
        media(3L, CometChatConstants.MESSAGE_TYPE_IMAGE, "image/jpeg", "jpg", user("ar", "جورج آلان"), 1, null),
        media(4L, CometChatConstants.MESSAGE_TYPE_AUDIO, "audio/mpeg", "mp3", user("bang", "George Alan!"), 3, "Voice notes from the trip!"),
        message(5L, "Slides are at https://example.com now!", user("long2", longName)),
    )

    private fun captureLongNames(rtl: Boolean, dark: Boolean) {
        Mockito.mockStatic(CometChat::class.java).use { cometChat ->
            cometChat.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(user("me", "Me"))
            composeTestRule.setContent {
                CometChatTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
                    CometChatDirectionRoot(if (rtl) CometChatLayoutDirection.RTL else null) {
                        Column(Modifier.fillMaxSize().background(CometChatTheme.colorScheme.backgroundColor1)) {
                            SearchConversationItem(conversation = resultConversation(), onClick = {})
                            resultMessages().forEach { SearchMessageItem(message = it, onClick = {}) }
                        }
                    }
                }
            }
            capture()
        }
    }

    @Test fun longNames() = captureLongNames(rtl = false, dark = false)

    @Test
    @Config(qualifiers = "w400dp-h800dp-night-xxhdpi")
    fun longNamesDark() = captureLongNames(rtl = false, dark = true)

    @Test
    @Config(qualifiers = "ar-w400dp-h800dp-xxhdpi")
    fun longNames_rtl() = captureLongNames(rtl = true, dark = false)

    @Test
    @Config(qualifiers = "ar-w400dp-h800dp-night-xxhdpi")
    fun longNamesDark_rtl() = captureLongNames(rtl = true, dark = true)
}
