package com.cometchat.uikit.compose.presentation.groupmembers

import com.cometchat.uikit.compose.presentation.shared.layoutdirection.resetKitLocaleCache
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.GroupMember
import com.cometchat.uikit.compose.presentation.groupmembers.ui.CometChatGroupMembers
import com.cometchat.uikit.compose.presentation.utils.KitLayoutDirectionRule
import com.cometchat.uikit.compose.presentation.utils.RoborazziConfig
import com.cometchat.uikit.compose.presentation.utils.captureWithPopups
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.compose.theme.darkColorScheme
import com.cometchat.uikit.compose.theme.lightColorScheme
import com.github.takahirom.roborazzi.RoborazziRule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * ENG-57439: the Change Role (scope change) sheet puts each role's radio button at the row's
 * start with its label after it, so in RTL the radio is on the right and the label to its left.
 * Light/dark × English (LTR, RTL) / Arabic kit strings (`ar`, RTL).
 *
 * Run:
 *   ./gradlew :chatuikit-compose:recordRoborazziDebug --tests "*.CometChatScopeChangeSheetScreenshotTest"
 *   ./gradlew :chatuikit-compose:verifyRoborazziDebug --tests "*.CometChatScopeChangeSheetScreenshotTest"
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class CometChatScopeChangeSheetScreenshotTest {

    @get:Rule(order = 0)
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @get:Rule(order = 1)
    val roborazziRule = RoborazziRule(
        options = RoborazziRule.Options(outputDirectoryPath = "../screenshot-gallery/compose/groupmembers")
    )

    @get:Rule(order = 2)
    val kitDirection = KitLayoutDirectionRule()

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    // The Arabic variants must not leave the kit's cached locale behind for later tests (ENG-57197).
    @Before
    @After
    fun resetLocaleCache() = resetKitLocaleCache()

    private fun capture(rtl: Boolean, dark: Boolean) {
        kitDirection.set(rtl)
        val vm = GroupMembersTestVm.build()
        val group = mock<Group>().also {
            whenever(it.guid).thenReturn("scope-sheet-guid")
            whenever(it.scope).thenReturn(CometChatConstants.SCOPE_ADMIN)
        }
        val member = mock<GroupMember>().also {
            whenever(it.uid).thenReturn("scope-sheet-uid")
            whenever(it.name).thenReturn("Member")
            whenever(it.scope).thenReturn(CometChatConstants.SCOPE_PARTICIPANT)
        }
        composeTestRule.setContent {
            CometChatTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
                CometChatGroupMembers(group = group, viewModel = vm)
            }
        }
        composeTestRule.runOnIdle { vm.showScopeSelection(member) }
        shadowOf(Looper.getMainLooper()).idle()
        composeTestRule.waitForIdle()
        composeTestRule.activity.captureWithPopups(roborazziOptions = RoborazziConfig.options())
    }

    @Test fun scopeChangeSheet() = capture(rtl = false, dark = false)

    @Test
    @Config(qualifiers = "w400dp-h800dp-night-xxhdpi")
    fun scopeChangeSheet_dark() = capture(rtl = false, dark = true)

    @Test fun scopeChangeSheet_rtl() = capture(rtl = true, dark = false)

    @Test
    @Config(qualifiers = "w400dp-h800dp-night-xxhdpi")
    fun scopeChangeSheet_rtl_dark() = capture(rtl = true, dark = true)

    @Test
    @Config(qualifiers = "ar-w400dp-h800dp-xxhdpi")
    fun scopeChangeSheet_rtl_arabic() = capture(rtl = true, dark = false)

    @Test
    @Config(qualifiers = "ar-w400dp-h800dp-night-xxhdpi")
    fun scopeChangeSheet_rtl_arabic_dark() = capture(rtl = true, dark = true)
}
