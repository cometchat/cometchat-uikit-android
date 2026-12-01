package com.cometchat.uikit.compose.screenshots

import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.models.Action
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatActionBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatMessageBubble
import com.cometchat.uikit.compose.presentation.utils.KitLayoutDirectionRule
import com.cometchat.uikit.compose.presentation.utils.RoborazziConfig
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.compose.theme.darkColorScheme
import com.cometchat.uikit.compose.theme.lightColorScheme
import com.cometchat.uikit.core.CometChatLayoutDirection
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.testutils.MockFactory
import com.github.takahirom.roborazzi.RoborazziRule
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.TimeZone

/**
 * Snapshot layer for the compose action bubble -- the centred system line. No
 * incoming/outgoing variant, so it is captured directly.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class CometChatActionBubbleScreenshotTest {

    /** The container renders a timestamp; pin the zone or the baseline encodes the host's. */
    private lateinit var originalZone: TimeZone

    @Before
    fun pinTimeZone() {
        originalZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("GMT"))
    }

    @After
    fun restore() {
        TimeZone.setDefault(originalZone)
    }

    @get:Rule
    val roborazziRule = RoborazziRule(
        options = RoborazziRule.Options(
            outputDirectoryPath = "../screenshot-gallery/compose/actionbubble"
        )
    )

    @get:Rule
    val kitDirection = KitLayoutDirectionRule()

    private companion object {
        val canvasLight = Color(0xFFF4F4F4)
        val canvasDark = Color(0xFF121212)
        val INCOMING = UIKitConstants.MessageBubbleAlignment.LEFT
        val OUTGOING = UIKitConstants.MessageBubbleAlignment.RIGHT
    }

    private fun capture(dark: Boolean = false, rtl: Boolean = false, content: @Composable () -> Unit) {
        kitDirection.set(rtl)
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setContent {
                CometChatTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(if (dark) canvasDark else canvasLight)
                            .padding(16.dp)
                    ) {
                        content()
                    }
                }
            }
        }
        scenario.onActivity { activity ->
            activity.window.decorView
                .findViewById<ViewGroup>(android.R.id.content)
                .getChildAt(0)
                .captureRoboImage(roborazziOptions = RoborazziConfig.options())
        }
        scenario.close()
    }

    private fun bubble(text: String): @Composable () -> Unit = {
        CometChatActionBubble(text = text)
    }

    @Test fun shortLine() = capture(content = bubble("Sender added Receiver to the group"))

    @Test fun shortLine_dark() = capture(dark = true, content = bubble("Sender added Receiver to the group"))

    @Test fun wrappingLine() = capture(
        content = bubble("Sender added Receiver, and a great many other people besides, to the group"),
    )

    // ── right-to-left ──

    /** Same as [shortLine], but through the kit's global direction setting (ENG-41259). */
    @Test fun shortLine_rtl() = capture(rtl = true, content = bubble("Sender added Receiver to the group"))

    // ── ENG-57301: a group action rendered from the Action itself ───────────
    // The text is core's GroupActionText sentence, Latin names isolated. The Arabic variants set
    // RTL through the kit setting.

    private fun groupAction(rtl: Boolean): @Composable () -> Unit = {
        CometChatActionBubble(
            message = Action().apply {
                id = 1
                type = CometChatConstants.ActionKeys.ACTION_TYPE_GROUP_MEMBER
                action = CometChatConstants.ActionKeys.ACTION_MEMBER_ADDED
                actionBy = User().apply { uid = "john"; name = "John Smith" }
                actionOn = User().apply { uid = "maria"; name = "Maria Lopez" }
                message = "SERVER TEXT"
            },
            layoutDirection = if (rtl) CometChatLayoutDirection.RTL else null,
        )
    }

    @Test fun groupAction() = capture(content = groupAction(rtl = false))

    @Config(qualifiers = "w400dp-h800dp-night-xxhdpi")
    @Test fun groupAction_dark() = capture(dark = true, content = groupAction(rtl = false))

    @Config(qualifiers = "ar-w400dp-h800dp-xxhdpi")
    @Test fun groupAction_rtl_kitArabic() = capture(content = groupAction(rtl = true))

    @Config(qualifiers = "ar-w400dp-h800dp-night-xxhdpi")
    @Test fun groupAction_rtl_kitArabic_dark() = capture(dark = true, content = groupAction(rtl = true))
}
