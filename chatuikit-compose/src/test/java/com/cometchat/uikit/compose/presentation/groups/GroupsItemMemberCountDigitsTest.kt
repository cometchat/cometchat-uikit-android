package com.cometchat.uikit.compose.presentation.groups

import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.models.Group
import com.cometchat.uikit.compose.presentation.groups.style.CometChatGroupsItemStyle
import com.cometchat.uikit.compose.presentation.groups.ui.DefaultGroupSubtitleView
import com.cometchat.uikit.compose.theme.CometChatTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.util.Locale

/**
 * ENG-57701: the member count under a group name in the Groups list is written in the app
 * language's digits (Arabic ١٣, not 13), like the message header count.
 *
 * The QA phones carry a "Numbers: Latin" regional preference, which reaches the app as
 * `ar-u-nu-latn`; `%d` then gives 13. The kit's rule is Arabic digits whatever that setting says.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class GroupsItemMemberCountDigitsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun arabic_countUsesArabicDigits() = assertSubtitle(13, "ar", "١٣ أعضاء")

    @Test
    fun arabicWithLatinNumbersSetting_stillUsesArabicDigits() = assertSubtitle(13, "ar-u-nu-latn", "١٣ أعضاء")

    @Test
    fun arabic_oneMember_usesTheSingular() = assertSubtitle(1, "ar-u-nu-latn", "١ عضو")

    @Test
    fun english_countUsesLatinDigits() = assertSubtitle(13, "en", "13 members")

    private fun assertSubtitle(count: Int, languageTag: String, expected: String) {
        val group = Group().apply { guid = "g1"; name = "Design"; membersCount = count }
        val config = Configuration(rule.activity.resources.configuration)
        config.setLocale(Locale.forLanguageTag(languageTag))
        val context = rule.activity.createConfigurationContext(config)
        rule.setContent {
            CompositionLocalProvider(LocalContext provides context) {
                CometChatTheme { DefaultGroupSubtitleView(group = group, style = CometChatGroupsItemStyle.default()) }
            }
        }
        rule.onNodeWithText(expected).assertExists()
    }
}
