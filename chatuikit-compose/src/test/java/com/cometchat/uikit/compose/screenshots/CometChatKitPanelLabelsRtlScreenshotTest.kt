package com.cometchat.uikit.compose.screenshots

import com.cometchat.uikit.compose.presentation.shared.layoutdirection.resetKitLocaleCache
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
import com.cometchat.uikit.compose.R
import com.cometchat.uikit.compose.presentation.shared.aiconversationsummary.CometChatAIConversationSummaryView
import com.cometchat.uikit.compose.presentation.shared.aismartreplies.CometChatAISmartRepliesView
import com.cometchat.uikit.compose.presentation.shared.erroralert.CometChatErrorAlert
import com.cometchat.uikit.compose.presentation.utils.RoborazziConfig
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.compose.theme.darkColorScheme
import com.cometchat.uikit.compose.theme.lightColorScheme
import com.cometchat.uikit.core.CometChatLayoutDirection
import com.cometchat.uikit.core.state.ConversationSummaryUIState
import com.cometchat.uikit.core.state.SmartRepliesUIState
import com.github.takahirom.roborazzi.RoborazziRule
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * ENG-57197 (option A, part 3): in RTL the titles of the AI conversation summary and smart
 * replies panels, and the error alert's message, sit at the component's start (right) whatever
 * their language. Light/dark × English/Arabic; the Arabic variants use the kit's own `ar` strings.
 *
 * Run:
 *   ./gradlew :chatuikit-compose:recordRoborazziDebug --tests "*CometChatKitPanelLabelsRtlScreenshotTest"
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class CometChatKitPanelLabelsRtlScreenshotTest {

    // The Arabic variants must not leave the kit's cached locale behind for later tests (ENG-57197).
    @org.junit.Before
    @org.junit.After
    fun resetLocaleCache() = resetKitLocaleCache()

    @get:Rule
    val roborazziRule = RoborazziRule(
        options = RoborazziRule.Options(outputDirectoryPath = "../screenshot-gallery/compose/kitpanellabels")
    )

    private fun capture(dark: Boolean) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setContent {
                CometChatTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (dark) Color(0xFF121212) else Color(0xFFF5F5F5))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) { Panels() }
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

    @Composable
    private fun Panels() {
        val rtl = CometChatLayoutDirection.RTL
        CometChatAIConversationSummaryView(
            layoutDirection = rtl,
            // The summary itself is AI-written content and keeps its own side; only the title is a kit label.
            uiState = ConversationSummaryUIState.Loaded("Alex and Sam agreed to meet on Friday."),
        )
        CometChatAISmartRepliesView(
            layoutDirection = rtl,
            uiState = SmartRepliesUIState.Loaded(listOf("OK", "👍")),
        )
        com.cometchat.uikit.compose.presentation.shared.layoutdirection.CometChatDirectionRoot(rtl) {
            CometChatErrorAlert(
                message = stringResource(R.string.cometchat_something_went_wrong),
                onDismiss = {},
                displayDurationMillis = 60_000L,
            )
        }
    }

    @Test
    fun panels_rtl() = capture(dark = false)

    @Config(qualifiers = "w400dp-h800dp-night-xxhdpi")
    @Test
    fun panels_rtl_dark() = capture(dark = true)

    @Config(qualifiers = "ar-w400dp-h800dp-xxhdpi")
    @Test
    fun panels_rtl_arabic() = capture(dark = false)

    @Config(qualifiers = "ar-w400dp-h800dp-night-xxhdpi")
    @Test
    fun panels_rtl_arabic_dark() = capture(dark = true)
}
