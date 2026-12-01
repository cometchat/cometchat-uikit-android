package com.cometchat.uikit.compose.presentation.calllogs

import com.cometchat.uikit.compose.presentation.shared.layoutdirection.InKitDirection
import com.cometchat.uikit.compose.presentation.shared.layoutdirection.resetKitLocaleCache
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.calls.model.CallLog
import com.cometchat.calls.model.CallUser
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.presentation.calllogs.ui.CometChatCallLogsListItem
import com.cometchat.uikit.compose.presentation.utils.RoborazziConfig
import com.cometchat.uikit.compose.presentation.utils.captureWithPopups
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.compose.theme.darkColorScheme
import com.cometchat.uikit.compose.theme.lightColorScheme
import com.cometchat.uikit.core.CometChatLayoutDirection
import com.github.takahirom.roborazzi.RoborazziRule
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Roborazzi screenshot tests for the Compose call-log row, ENG-57198: the row's texts take the
 * row's direction and long names are cut at their end.
 *
 * RTL through the kit setting (`layoutDirection = RTL`) in an English app. A long English name
 * ending in "!", an Arabic name and short English names: the English title and the date read as
 * one RTL paragraph (a trailing "!" sits at the left; a long name is cut at its end), the Arabic one is unchanged. Light/dark ×
 * English/Arabic kit strings (`ar` qualifier), plus the LTR row for comparison.
 *
 * Run:
 *   ./gradlew :chatuikit-compose:recordRoborazziDebug --tests "*.CometChatCallLogsListItemScreenshotTest"
 *   ./gradlew :chatuikit-compose:verifyRoborazziDebug --tests "*.CometChatCallLogsListItemScreenshotTest"
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class CometChatCallLogsListItemScreenshotTest {

    @get:Rule(order = 0)
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @get:Rule(order = 1)
    val roborazziRule = RoborazziRule(
        options = RoborazziRule.Options(
            outputDirectoryPath = "../screenshot-gallery/compose/calllogs"
        )
    )

    private companion object {
        /** Fixed epoch timestamp (Jan 1, 2025 UTC), deterministic across runs. */
        const val FIXED_TIMESTAMP = 1735689600L
    }

    /** The `ar` variants below must not leave the kit's cached locale behind (see [resetKitLocaleCache]). */
    @org.junit.Before
    @org.junit.After
    fun resetLocaleCache() = resetKitLocaleCache()

    private lateinit var cometChat: MockedStatic<CometChat>

    /** The row reads the logged-in user to pick the other party's name. */
    @Before
    fun stubLoggedInUser() {
        cometChat = Mockito.mockStatic(CometChat::class.java)
        cometChat.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(User().apply { uid = "me"; name = "Me" })
    }

    @After
    fun closeMocks() = cometChat.close()

    private fun callLog(name: String, uid: String, type: String, status: String, hoursAgo: Int) = CallLog().apply {
        this.type = type
        this.status = status
        initiatedAt = FIXED_TIMESTAMP - hoursAgo * 3600L
        endedAt = initiatedAt + 120
        totalDurationInMinutes = 2.0
        sessionID = "session-$uid"
        initiator = CallUser(uid, name)
        receiver = CallUser("me", "Me")
    }

    private fun longNameCallLogs(): List<CallLog> = listOf(
        callLog("Alexander Maximilian Montgomery-Wellington the Third!", "long", "audio", "ended", 0),
        callLog("جورج آلان", "ar", "video", "missed", 1),
        callLog("George Alan!", "bang", "audio", "ended", 2),
        callLog("Captain America", "u2", "video", "ended", 3),
        callLog("Spiderman", "u3", "audio", "ended", 4),
    )

    private fun capture(dark: Boolean, direction: CometChatLayoutDirection) {
        val logs = longNameCallLogs()
        composeTestRule.activity.setContent {
            CometChatTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
                Rows(logs, direction)
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.activity.captureWithPopups(roborazziOptions = RoborazziConfig.options())
    }

    @Composable
    private fun Rows(logs: List<CallLog>, direction: CometChatLayoutDirection) {
        Column(Modifier.fillMaxSize().background(CometChatTheme.colorScheme.backgroundColor1)) {
            logs.forEach { InKitDirection(direction) { CometChatCallLogsListItem(callLog = it) } }
        }
    }

    @Test fun longName_ltr() = capture(dark = false, direction = CometChatLayoutDirection.LTR)

    @Test fun longName_rtl() = capture(dark = false, direction = CometChatLayoutDirection.RTL)

    @Test
    @Config(qualifiers = "w400dp-h800dp-night-xxhdpi")
    fun longName_rtl_dark() = capture(dark = true, direction = CometChatLayoutDirection.RTL)

    @Test
    @Config(qualifiers = "ar-w400dp-h800dp-xxhdpi")
    fun longName_rtl_kitArabic() = capture(dark = false, direction = CometChatLayoutDirection.RTL)

    @Test
    @Config(qualifiers = "ar-w400dp-h800dp-night-xxhdpi")
    fun longName_rtl_kitArabic_dark() = capture(dark = true, direction = CometChatLayoutDirection.RTL)
}
