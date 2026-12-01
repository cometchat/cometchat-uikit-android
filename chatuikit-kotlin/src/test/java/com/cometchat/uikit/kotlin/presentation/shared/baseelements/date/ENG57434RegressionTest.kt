package com.cometchat.uikit.kotlin.presentation.shared.baseelements.date

import android.content.Context
import android.content.res.Configuration
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.shared.resources.localise.CometChatLocalize
import com.cometchat.uikit.kotlin.shared.resources.utils.toLocalizedString
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.util.Locale

/**
 * ENG-57434: after the user switches the app to Arabic (AppCompatDelegate.setApplicationLocales,
 * as the master apps do), kit times still show Latin digits ("11:50") instead of Arabic-Indic
 * digits ("١١:٥٠"), while the kit's own counts on the same screen use Arabic-Indic digits.
 *
 * Flow: the Chats list is shown in English first (a CometChatDate formats a time), then the
 * language changes to Arabic and the screen is recreated.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class ENG57434RegressionTest {

    private lateinit var savedDefault: Locale

    @Before
    fun setUp() {
        savedDefault = Locale.getDefault()
        resetCometChatLocalize()
        Locale.setDefault(Locale.US)
    }

    @After
    fun tearDown() {
        resetCometChatLocalize()
        Locale.setDefault(savedDefault)
    }

    @Test
    fun timeUsesArabicIndicDigits_afterTheAppSwitchesToArabic() {
        val timestamp = 1_763_445_000L // seconds; any time of day has digits
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)

            // 1. Chats list in English.
            CometChatDate(activity).setDate(timestamp, DatePattern.TIME)

            // 2. Language -> Arabic: the platform updates the default locale and the
            //    recreated activity's configuration.
            Locale.setDefault(Locale("ar"))
            val arabic = arabicContext(activity)

            val date = CometChatDate(arabic)
            date.setDate(timestamp, DatePattern.TIME)
            val shown = date.findViewById<TextView>(R.id.tv_date).text.toString()
            val badge = 3.toLocalizedString(arabic)

            assertTrue(
                "Message time shows English digits in Arabic: time=\"$shown\" " +
                    "(unread badge on the same screen=\"$badge\")",
                shown.any { it in '٠'..'٩' } && shown.none { it in '0'..'9' }
            )
        }
        scenario.close()
    }

    private fun arabicContext(base: Context): Context {
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale("ar"))
        return base.createConfigurationContext(config).apply { setTheme(R.style.CometChatTheme_DayNight) }
    }

    private fun resetCometChatLocalize() {
        CometChatLocalize::class.java.getDeclaredField("locale").apply {
            isAccessible = true
            set(CometChatLocalize, null)
        }
    }
}
