package com.cometchat.uikit.compose.screenshots

import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.R
import com.cometchat.uikit.compose.presentation.emojikeyboard.model.Emoji
import com.cometchat.uikit.compose.presentation.emojikeyboard.model.EmojiCategory
import com.cometchat.uikit.compose.presentation.emojikeyboard.style.CometChatEmojiKeyboardStyle
import com.cometchat.uikit.compose.presentation.emojikeyboard.ui.EmojiCategorySection
import com.cometchat.uikit.compose.presentation.search.ui.SearchMessageItem
import com.cometchat.uikit.compose.presentation.shared.layoutdirection.CometChatDirectionRoot
import com.cometchat.uikit.compose.presentation.shared.layoutdirection.resetKitLocaleCache
import com.cometchat.uikit.compose.presentation.shared.messagepreview.CometChatMessagePreview
import com.cometchat.uikit.compose.presentation.utils.RoborazziConfig
import com.cometchat.uikit.compose.shared.views.popupmenu.CometChatPopupMenuStyle
import com.cometchat.uikit.compose.shared.views.popupmenu.MenuItem
import com.cometchat.uikit.compose.shared.views.popupmenu.PopupMenuItem
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.compose.theme.darkColorScheme
import com.cometchat.uikit.compose.theme.lightColorScheme
import com.cometchat.uikit.core.CometChatLayoutDirection
import com.github.takahirom.roborazzi.RoborazziRule
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * ENG-57196 (option A, part 2): in RTL the popup menu labels, the message preview strip, a
 * search result's wrapped subtitle and the emoji keyboard's category title sit at the
 * component's start (right), next to their icons, whatever their language. Light/dark ×
 * English/Arabic; the Arabic variants use the kit's own `ar` strings for the menu.
 *
 * Run:
 *   ./gradlew :chatuikit-compose:recordRoborazziDebug --tests "*CometChatKitMenuPreviewLabelsRtlScreenshotTest"
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class CometChatKitMenuPreviewLabelsRtlScreenshotTest {

    // The Arabic variants must not leave the kit's cached locale behind for later tests.
    @org.junit.Before
    @org.junit.After
    fun resetLocaleCache() = resetKitLocaleCache()

    @get:Rule
    val roborazziRule = RoborazziRule(
        options = RoborazziRule.Options(outputDirectoryPath = "../screenshot-gallery/compose/kitmenupreviewlabels")
    )

    private fun capture(dark: Boolean) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setContent {
                CometChatTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
                    CometChatDirectionRoot(CometChatLayoutDirection.RTL) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (dark) Color(0xFF121212) else Color(0xFFF5F5F5))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) { Labels() }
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

    private fun message(text: String) = TextMessage("user-2", text, CometChatConstants.RECEIVER_TYPE_USER).apply {
        id = 42
        sender = User().apply {
            uid = "user-1"
            name = "John Doe"
        }
        sentAt = 1_700_000_000L
    }

    @Composable
    private fun Labels() {
        val menuStyle = CometChatPopupMenuStyle.default()
        Column {
            listOf(R.string.cometchat_reply, R.string.cometchat_copy, R.string.cometchat_edit).forEach { id ->
                val name = stringResource(id)
                PopupMenuItem(item = MenuItem(id = name, name = name), style = menuStyle, onClick = {})
            }
        }
        CometChatMessagePreview(
            message = message("Hey, did you see the latest update?"),
            layoutDirection = CometChatLayoutDirection.RTL,
        )
        SearchMessageItem(
            message = message("Can we move the design review to Thursday afternoon so the whole team can join?"),
            onClick = {},
            uid = "user-1",
        )
        EmojiCategorySection(
            category = EmojiCategory(id = "people", name = "Smileys & People", emojis = listOf(Emoji("😀"), Emoji("😂"))),
            style = CometChatEmojiKeyboardStyle.default(),
            onClick = null,
            onLongClick = null,
        )
    }

    @Test
    fun labels_rtl() = capture(dark = false)

    @Config(qualifiers = "w400dp-h800dp-night-xxhdpi")
    @Test
    fun labels_rtl_dark() = capture(dark = true)

    @Config(qualifiers = "ar-w400dp-h800dp-xxhdpi")
    @Test
    fun labels_rtl_arabic() = capture(dark = false)

    @Config(qualifiers = "ar-w400dp-h800dp-night-xxhdpi")
    @Test
    fun labels_rtl_arabic_dark() = capture(dark = true)
}
