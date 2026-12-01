package com.cometchat.uikit.kotlin.presentation.groups.ui

import android.content.res.Configuration
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.models.Group
import com.cometchat.uikit.kotlin.R
import org.junit.Assert.assertEquals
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

    @Test
    fun arabic_countUsesArabicDigits() = assertEquals("١٣ أعضاء", subtitle(13, "ar"))

    @Test
    fun arabicWithLatinNumbersSetting_stillUsesArabicDigits() =
        assertEquals("١٣ أعضاء", subtitle(13, "ar-u-nu-latn"))

    @Test
    fun english_countUsesLatinDigits() = assertEquals("13 Members", subtitle(13, "en"))

    private fun subtitle(count: Int, languageTag: String): String {
        var text = ""
        ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val config = Configuration(activity.resources.configuration)
                config.setLocale(Locale.forLanguageTag(languageTag))
                val context = activity.createConfigurationContext(config)
                    .apply { setTheme(R.style.CometChatTheme_DayNight) }
                val item = CometChatGroupsItem(context).apply {
                    setGroup(Group().apply { guid = "g1"; name = "Design"; membersCount = count })
                }
                text = item.findViewById<TextView>(R.id.tv_groups_subtitle).text.toString()
            }
        }
        return text
    }
}
