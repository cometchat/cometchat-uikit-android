package com.cometchat.uikit.compose.presentation.shared.snackbar

import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.compose.theme.CometChatTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * RTL developer-experience doc §1: a message a kit composable shows (was a toast) takes the
 * composable's resolved direction, not the app's, without the app declaring `supportsRtl`.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class KitSnackbarDirectionTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun barDirection(composition: LayoutDirection): LayoutDirection? {
        var seen: LayoutDirection? = null
        lateinit var snackbar: KitSnackbar
        composeRule.setContent {
            CometChatTheme {
                CompositionLocalProvider(LocalLayoutDirection provides composition) {
                    snackbar = kitSnackbarHost { text ->
                        seen = LocalLayoutDirection.current
                        Text(text)
                    }
                }
            }
        }
        composeRule.runOnIdle { snackbar.show("Saved") }
        composeRule.onNodeWithText("Saved").assertExists()
        return seen
    }

    @Test
    fun rtlComposition_inAnLtrApp_showsAnRtlBar() =
        assertEquals(LayoutDirection.Rtl, barDirection(LayoutDirection.Rtl))

    @Test
    fun ltrComposition_showsAnLtrBar() =
        assertEquals(LayoutDirection.Ltr, barDirection(LayoutDirection.Ltr))

    @Test
    fun message_isAPoliteLiveRegion_soTalkBackReadsIt() {
        lateinit var snackbar: KitSnackbar
        composeRule.setContent { CometChatTheme { snackbar = kitSnackbarHost() } }
        composeRule.runOnIdle { snackbar.show("Copied") }
        composeRule.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite) and
                hasAnyDescendant(hasText("Copied"))
        ).assertExists()
    }

    @Test
    fun blankMessage_showsNothing() {
        lateinit var snackbar: KitSnackbar
        composeRule.setContent { CometChatTheme { snackbar = kitSnackbarHost() } }
        composeRule.runOnIdle { snackbar.show(" ") }
        composeRule.runOnIdle { assertEquals(null, snackbar.message) }
    }
}
