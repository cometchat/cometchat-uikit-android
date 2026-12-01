package com.cometchat.uikit.kotlin.shared.resources.localise

import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.shared.baseelements.date.CometChatDate
import com.cometchat.uikit.kotlin.presentation.shared.baseelements.date.DatePattern
import com.cometchat.uikit.kotlin.shared.layoutdirection.resetKitAndViewsLocaleCaches
import com.cometchat.uikit.kotlin.shared.resources.utils.DateUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale

/**
 * ENG-57443: in the Kotlin Views kit, dates and times stay English after the app switches to
 * Arabic with `AppCompatDelegate.setApplicationLocales` (master-app-kotlin `AppLanguage.apply`).
 *
 * The Views `CometChatLocalize.getDefault()` caches the first locale it sees and pushes it back
 * into `Locale.setDefault` on every call. `CometChatDate` calls it on inflation, so once the app
 * has drawn one date in English, every later `CometChatDate` formats in English and the JVM
 * default is reset to English for the other call sites that read `Locale.getDefault()`
 * (conversation list `DateUtils`, message info, pinned/saved rows).
 *
 * The per-app language switch is simulated the way the platform applies it on Android 13+:
 * the process survives, the configuration and `Locale.getDefault()` change to Arabic.
 * Compose formats with `Locale.getDefault()` and never calls `CometChatLocalize.getDefault()`,
 * which is why it shows Arabic month names.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class ENG57443RegressionTest {

    private lateinit var savedDefault: Locale

    // 12 Nov 2025 12:00 UTC: far enough back to fall to the plain-date branch, not Today/Yesterday/weekday.
    private val timestampSeconds = 1_762_948_800L
    private val arabicNovember = "نوفمبر"

    @Before
    fun setUp() {
        savedDefault = Locale.getDefault()
        resetKitAndViewsLocaleCaches()
    }

    @After
    fun tearDown() {
        resetKitAndViewsLocaleCaches()
        Locale.setDefault(savedDefault)
        RuntimeEnvironment.setQualifiers("en")
    }

    /** App starts in English and draws one kit date, then the user picks Arabic in the app. */
    private fun startInEnglishThenSwitchToArabic() {
        RuntimeEnvironment.setQualifiers("en")
        Locale.setDefault(Locale.ENGLISH)
        withActivity { CometChatDate(it).setDate(timestampSeconds, DatePattern.DAY_DATE) }

        RuntimeEnvironment.setQualifiers("ar")
        Locale.setDefault(Locale("ar"))
    }

    private fun <T> withActivity(block: (ComponentActivity) -> T): T {
        var result: T? = null
        ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.setTheme(R.style.CometChatTheme_DayNight)
                result = block(activity)
            }
        }
        @Suppress("UNCHECKED_CAST")
        return result as T
    }

    @Test
    fun dateDivider_afterSwitchToArabic_showsArabicMonth() {
        startInEnglishThenSwitchToArabic()

        val text = withActivity { activity ->
            CometChatDate(activity).apply { setDate(timestampSeconds, DatePattern.DAY_DATE) }
                .findViewById<android.widget.TextView>(R.id.tv_date).text.toString()
        }

        assertTrue(
            "ENG-57443: chat date divider (CometChatDate DAY_DATE) shows \"$text\" after the app " +
                "switched to Arabic; expected the Arabic month name \"$arabicNovember\"",
            text.contains(arabicNovember)
        )
    }

    @Test
    fun inflatingKitDate_afterSwitchToArabic_keepsJvmDefaultLocaleArabic() {
        startInEnglishThenSwitchToArabic()

        withActivity { CometChatDate(it) }

        assertEquals(
            "ENG-57443: inflating a CometChatDate after the switch to Arabic reset " +
                "Locale.getDefault() to the cached English locale (CometChatLocalize.getDefault push-back)",
            "ar", Locale.getDefault().language
        )
    }

    @Test
    fun conversationListDate_afterSwitchToArabic_showsArabicMonth() {
        startInEnglishThenSwitchToArabic()

        val text = withActivity { activity ->
            CometChatDate(activity)
            DateUtils.getLastMessageDate(activity, timestampSeconds * 1000L)
        }

        assertTrue(
            "ENG-57443: conversation list date (DateUtils.getLastMessageDate) shows \"$text\" after " +
                "the app switched to Arabic; expected the Arabic month name \"$arabicNovember\"",
            text.contains(arabicNovember)
        )
    }

    /** Control: a cold start already in Arabic formats in Arabic, so the cache is the cause. */
    @Test
    fun control_coldStartInArabic_showsArabicMonth() {
        RuntimeEnvironment.setQualifiers("ar")
        Locale.setDefault(Locale("ar"))

        val text = withActivity { activity ->
            CometChatDate(activity).apply { setDate(timestampSeconds, DatePattern.DAY_DATE) }
                .findViewById<android.widget.TextView>(R.id.tv_date).text.toString()
        }

        assertTrue("control: cold start in Arabic shows \"$text\"", text.contains(arabicNovember))
    }
}
