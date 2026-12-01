package com.cometchat.uikit.kotlin.presentation.search

import android.view.View
import android.widget.LinearLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.Attachment
import com.cometchat.chat.models.BaseMessage
import com.cometchat.chat.models.Conversation
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.MediaMessage
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.kotlin.presentation.search.adapter.CometChatSearchConversationsAdapter
import com.cometchat.uikit.kotlin.presentation.search.adapter.CometChatSearchMessageListAdapter
import com.cometchat.uikit.kotlin.shared.layoutdirection.resetKitAndViewsLocaleCaches
import com.cometchat.uikit.kotlin.theme.CometChatTheme
import org.json.JSONArray
import org.json.JSONObject
import org.mockito.Mockito
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.search.ui.CometChatSearch
import com.cometchat.uikit.kotlin.presentation.utils.KitLayoutDirectionRule
import com.cometchat.uikit.kotlin.presentation.utils.RoborazziConfig
import com.github.takahirom.roborazzi.RoborazziRule
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-38678 — View CometChatSearch themed golden, Phase 4 (snapshot layer).
 *
 * The View-toolkit visual counterpart to the compose Search golden: captures the
 * real CometChatSearch View (search bar + filter chips + initial state) themed
 * light and dark. Goldens: screenshot-gallery/kotlin/search/.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class CometChatSearchScreenshotTest {

    @get:Rule
    val roborazziRule = RoborazziRule(
        options = RoborazziRule.Options(
            outputDirectoryPath = "../screenshot-gallery/kotlin/search"
        )
    )

    @get:Rule
    val kitDirection = KitLayoutDirectionRule()

    private fun launchAndCapture(rtl: Boolean = false) {
        // Before the component is built: the kit reads the global setting in the constructor.
        kitDirection.set(rtl)
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val view = CometChatSearch(activity)

            val container = FrameLayout(activity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
            }
            container.addView(
                view,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                ),
            )
            activity.setContentView(container)
            ShadowLooper.idleMainLooper()

            // Idle first, then lay out: the activity runs its own traversal off the
            // looper and sizes the container to the window. Idling after the manual
            // layout is a race, and the captured canvas flips size between runs.
            ShadowLooper.idleMainLooper()
            container.measure(
                View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(2160, View.MeasureSpec.EXACTLY),
            )
            container.layout(0, 0, 1080, 2160)

            view.captureRoboImage(roborazziOptions = RoborazziConfig.options())
        }
        scenario.close()
    }

    @Test
    fun search_light() {
        launchAndCapture()
    }

    @Test
    @Config(qualifiers = "w400dp-h800dp-night-xxhdpi")
    fun search_dark() {
        launchAndCapture()
    }

    // ── right-to-left ───────────────────────────────────────────────────────

    @Test
    fun search_rtl() {
        launchAndCapture(rtl = true)
    }

    // ── ENG-57299: search results — row texts take the row's direction ──────
    // CometChatSearch needs a live search to show results, so this fixture renders the two
    // result lists it uses (conversation and message adapters) with one conversation and a
    // text, image, audio (3 files) and link message. Long English names ending in "!", an
    // Arabic name and a short one. Light/dark × English (LTR) / Arabic kit strings (`ar`, RTL).

    /** The `ar` variants below must not leave the kits' cached locales behind (see [resetKitAndViewsLocaleCaches]). */
    @org.junit.Before
    @org.junit.After
    fun resetLocaleCache() = resetKitAndViewsLocaleCaches()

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

    private fun resultConversations(): List<Conversation> = listOf(
        Conversation("c1", CometChatConstants.CONVERSATION_TYPE_GROUP).apply {
            val group = Group().apply { guid = "g1"; name = longName; groupType = CometChatConstants.GROUP_TYPE_PUBLIC }
            conversationWith = group
            lastMessage = message(1L, "Release notes draft is in the shared doc!", user("bang", "George Alan!")).apply {
                receiverType = CometChatConstants.RECEIVER_TYPE_GROUP; receiver = group
            }
        }
    )

    private fun resultMessages(): List<BaseMessage> = listOf(
        message(2L, "See you at six!", user("long", longName)),
        media(3L, CometChatConstants.MESSAGE_TYPE_IMAGE, "image/jpeg", "jpg", user("ar", "جورج آلان"), 1, null),
        media(4L, CometChatConstants.MESSAGE_TYPE_AUDIO, "audio/mpeg", "mp3", user("bang", "George Alan!"), 3, "Voice notes from the trip!"),
        message(5L, "Slides are at https://example.com now!", user("long2", "$longName ")),
    )

    private fun captureResults(rtl: Boolean) {
        Mockito.mockStatic(CometChat::class.java).use { cometChat ->
            cometChat.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(user("me", "Me"))
            val scenario = ActivityScenario.launch(ComponentActivity::class.java)
            scenario.onActivity { activity ->
                activity.setTheme(R.style.CometChatTheme_DayNight)
                val results = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    setBackgroundColor(CometChatTheme.getBackgroundColor1(activity))
                    addView(RecyclerView(activity).apply {
                        layoutManager = LinearLayoutManager(activity)
                        adapter = CometChatSearchConversationsAdapter().apply { submitList(resultConversations()) }
                    }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
                    addView(RecyclerView(activity).apply {
                        layoutManager = LinearLayoutManager(activity)
                        adapter = CometChatSearchMessageListAdapter().apply { submitList(resultMessages()) }
                    }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
                }
                val container = FrameLayout(activity)
                container.addView(results, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
                activity.setContentView(container)
                // The root has to be attached before the direction is set; the ldrtl
                // qualifier does nothing here. See RtlLayoutDirectionHarnessTest.
                if (rtl) container.layoutDirection = View.LAYOUT_DIRECTION_RTL
                ShadowLooper.idleMainLooper()
                ShadowLooper.idleMainLooper()
                container.measure(
                    View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(2160, View.MeasureSpec.EXACTLY),
                )
                container.layout(0, 0, 1080, 2160)
                results.captureRoboImage(roborazziOptions = RoborazziConfig.options())
            }
            scenario.close()
        }
    }

    @Test fun longNames() = captureResults(rtl = false)

    @Test
    @Config(qualifiers = "w400dp-h800dp-night-xxhdpi")
    fun longNamesDark() = captureResults(rtl = false)

    @Test
    @Config(qualifiers = "ar-w400dp-h800dp-xxhdpi")
    fun longNames_rtl() = captureResults(rtl = true)

    @Test
    @Config(qualifiers = "ar-w400dp-h800dp-night-xxhdpi")
    fun longNamesDark_rtl() = captureResults(rtl = true)
}
