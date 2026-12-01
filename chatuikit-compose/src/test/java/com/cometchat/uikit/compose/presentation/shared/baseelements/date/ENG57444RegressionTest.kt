package com.cometchat.uikit.compose.presentation.shared.baseelements.date

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.compose.presentation.shared.baseelements.badgecount.CometChatBadgeCount
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.resources.localise.CometChatLocalize
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.Locale

/**
 * ENG-57444: after the app switches to Arabic (AppCompatDelegate.setApplicationLocales), the
 * Compose kit's words and counts are Arabic, but its times and dates keep English digits.
 *
 * The composition's Context is Arabic (what the recreated activity gets) while the process
 * default locale is still English (what the app started with). This is the same setup as
 * LocalizedNumbersTest's `countsUseArabicIndicDigitsInArabic_evenWhenTheDefaultIsEnglish`.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class ENG57444RegressionTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var saved: Locale

    @Before
    fun save() { saved = Locale.getDefault() }

    @After
    fun restore() = Locale.setDefault(saved)

    private fun arabic(): Context =
        CometChatLocalize.createLocalizedContext(ApplicationProvider.getApplicationContext(), "ar")

    /** An Arabic locale whose region uses Latin digits, like the reporter's device (`4:42 م`). */
    private fun arabicWithLatinRegion(): Context {
        val app: Context = ApplicationProvider.getApplicationContext()
        val config = android.content.res.Configuration(app.resources.configuration)
        config.setLocale(Locale.forLanguageTag("ar-AE"))
        return app.createConfigurationContext(config)
    }

    private fun textOf(tag: String): String =
        rule.onNodeWithTag(tag, useUnmergedTree = true).onChildren().fetchSemanticsNodes()
            .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }
            .joinToString("") { it.text }

    private fun hasArabicIndicDigit(s: String) = s.any { it in '٠'..'٩' }
    private fun hasLatinDigit(s: String) = s.any { it in '0'..'9' }

    @Test
    fun messageTimeUsesArabicDigits_likeTheUnreadBadge_afterSwitchingToArabic() {
        Locale.setDefault(Locale.US)
        val ar = arabic()
        val elevenFifty = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 11); set(Calendar.MINUTE, 50); set(Calendar.SECOND, 0)
        }.timeInMillis / 1000

        rule.setContent {
            CompositionLocalProvider(
                LocalContext provides ar,
                LocalConfiguration provides ar.resources.configuration
            ) {
                CometChatTheme {
                    CometChatBadgeCount(count = 3, modifier = Modifier.testTag("badge"))
                    CometChatDate(
                        modifier = Modifier.testTag("time"),
                        timestamp = elevenFifty,
                        pattern = Pattern.DAY_DATE_TIME
                    )
                }
            }
        }
        rule.waitForIdle()

        val badge = textOf("badge")
        val time = textOf("time")
        assertTrue("Precondition: unread badge should be Arabic in this composition, was \"$badge\"",
            hasArabicIndicDigit(badge))
        assertTrue(
            "Conversation time shows English digits in Arabic: time=\"$time\" (unread badge on the same row=\"$badge\")",
            hasArabicIndicDigit(time) && !hasLatinDigit(time)
        )
    }

    /**
     * The reported case: the whole app is in an Arabic locale whose region uses Latin digits
     * (`ar-AE`). Rule since 19 Nov (Hritika): Arabic always shows its own digits, whatever the
     * region asks for.
     */
    @Test
    fun badgeAndTimeUseArabicDigits_whenTheArabicRegionUsesLatinDigits() {
        Locale.setDefault(Locale.forLanguageTag("ar-AE"))
        val arAE = arabicWithLatinRegion()
        val elevenFifty = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 11); set(Calendar.MINUTE, 50); set(Calendar.SECOND, 0)
        }.timeInMillis / 1000

        rule.setContent {
            CompositionLocalProvider(
                LocalContext provides arAE,
                LocalConfiguration provides arAE.resources.configuration
            ) {
                CometChatTheme {
                    CometChatBadgeCount(count = 3, modifier = Modifier.testTag("badge"))
                    CometChatDate(
                        modifier = Modifier.testTag("time"),
                        timestamp = elevenFifty,
                        pattern = Pattern.DAY_DATE_TIME
                    )
                }
            }
        }
        rule.waitForIdle()

        val badge = textOf("badge")
        val time = textOf("time")
        assertTrue(
            "Unread badge shows Latin digits in Arabic (ar-AE): badge=\"$badge\", time=\"$time\"",
            hasArabicIndicDigit(badge) && !hasLatinDigit(badge)
        )
        assertTrue(
            "Conversation time shows Latin digits in Arabic (ar-AE): time=\"$time\" (badge=\"$badge\")",
            hasArabicIndicDigit(time) && !hasLatinDigit(time)
        )
    }

    /** ENG-57572: the other way round, an English screen over an Arabic process default keeps 0–9. */
    @Test
    fun timeKeepsLatinDigits_inAnEnglishComposition_overAnArabicDefault() {
        Locale.setDefault(Locale.forLanguageTag("ar"))
        val en = CometChatLocalize.createLocalizedContext(ApplicationProvider.getApplicationContext(), "en")
        val elevenFifty = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 11); set(Calendar.MINUTE, 50); set(Calendar.SECOND, 0)
        }.timeInMillis / 1000

        rule.setContent {
            CompositionLocalProvider(
                LocalContext provides en,
                LocalConfiguration provides en.resources.configuration
            ) {
                CometChatTheme {
                    CometChatDate(
                        modifier = Modifier.testTag("time"),
                        timestamp = elevenFifty,
                        pattern = Pattern.DAY_DATE_TIME
                    )
                }
            }
        }
        rule.waitForIdle()

        val time = textOf("time")
        assertTrue(
            "Conversation time shows Arabic digits in English: time=\"$time\"",
            hasLatinDigit(time) && !hasArabicIndicDigit(time)
        )
    }
}
