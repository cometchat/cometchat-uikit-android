package com.cometchat.uikit.kotlin.shared.layoutdirection

import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.markdown.MarkdownViewRenderer
import com.cometchat.uikit.kotlin.shared.resources.utils.toLocalizedString
import com.cometchat.uikit.kotlin.shared.resources.utils.toPlusCount
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.util.Locale

/**
 * Views-kit gaps from the storybook RTL cross-check (12 Nov 2026): bubble text reads in its
 * own language, row texts line up with the row, and counts use the language's digits.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class StorybookCrossCheckRtlTest {

    private lateinit var savedLocale: Locale

    @Before
    fun saveLocale() { savedLocale = Locale.getDefault() }

    @After
    fun restoreLocale() = Locale.setDefault(savedLocale)

    private fun withActivity(block: (ComponentActivity) -> Unit) {
        ActivityScenario.launch(ComponentActivity::class.java).onActivity {
            it.setTheme(R.style.CometChatTheme_DayNight)
            block(it)
        }
    }

    @Test
    fun textLayoutDirection_followsTheFirstStrongCharacter() {
        assertEquals(View.LAYOUT_DIRECTION_LTR, MarkdownViewRenderer.textLayoutDirection("Hello"))
        assertEquals(View.LAYOUT_DIRECTION_RTL, MarkdownViewRenderer.textLayoutDirection("مرحبا"))
        assertEquals(View.LAYOUT_DIRECTION_LTR, MarkdownViewRenderer.textLayoutDirection("12 items مرحبا"))
        assertEquals(View.LAYOUT_DIRECTION_INHERIT, MarkdownViewRenderer.textLayoutDirection("123 😀"))
    }

    @Test
    fun bubbleParagraphs_fillTheBubble_soShortEnglishTextStartsOnItsOwnSide() = withActivity { activity ->
        val views = MarkdownViewRenderer.buildViews(activity, "user")
        val params = views.single().layoutParams as LinearLayout.LayoutParams
        assertEquals(LinearLayout.LayoutParams.MATCH_PARENT, params.width)
    }

    @Test
    fun listRowsAndQuotes_takeTheirOwnTextDirection() = withActivity { activity ->
        val english = MarkdownViewRenderer.buildViews(activity, "- first item\n\n> quoted line")
        english.forEach { assertEquals(View.LAYOUT_DIRECTION_LTR, it.layoutDirection) }
        val arabic = MarkdownViewRenderer.buildViews(activity, "- العنصر الأول\n\n> اقتباس")
        arabic.forEach { assertEquals(View.LAYOUT_DIRECTION_RTL, it.layoutDirection) }
    }

    /** Inflates [layout] into the activity, lets it attach, then hands the root to [check]. */
    private fun inflateAttached(layout: Int, check: (View) -> Unit) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        var root: View? = null
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val container = FrameLayout(activity)
            activity.setContentView(container)
            LayoutInflater.from(activity).inflate(layout, container, true)
            root = container
        }
        ShadowLooper.idleMainLooper()
        scenario.onActivity { check(root!!) }
    }

    @Test
    fun usersStickyLetter_alignsToTheListStart() = inflateAttached(R.layout.cometchat_user_list_sticky_header) { header ->
        assertEquals(View.TEXT_ALIGNMENT_VIEW_START, header.findViewById<TextView>(R.id.tv_title).textAlignment)
    }

    @Test
    fun messageHeaderTexts_alignToTheHeaderStart() = inflateAttached(R.layout.cometchat_message_header) { header ->
        listOf(R.id.tvMessageHeaderName, R.id.tvMessageHeaderSubtitle, R.id.tvMessageHeaderTypingIndicator).forEach {
            assertEquals(View.TEXT_ALIGNMENT_VIEW_START, header.findViewById<TextView>(it).textAlignment)
        }
    }

    @Test
    fun countsUseTheDigitsOfTheContextsLanguage_notTheDevicesDefault() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val inLanguage = { language: String -> com.cometchat.uikit.core.resources.localise.CometChatLocalize.createLocalizedContext(app, language) }
        Locale.setDefault(Locale.US)
        assertEquals("١٢", 12.toLocalizedString(inLanguage("ar")))
        Locale.setDefault(Locale("ar"))
        assertEquals("12", 12.toLocalizedString(inLanguage("en")))
    }

    @Test
    fun plusCount_keepsThePlusFirst_inArabicAndEnglish() {
        // ENG-57501: "+١" in Arabic (an LTR isolate stops RTL from showing "١+"), "+1" in English
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val inLanguage = { language: String -> com.cometchat.uikit.core.resources.localise.CometChatLocalize.createLocalizedContext(app, language) }
        assertEquals("\u2066+١٢\u2069", 12.toPlusCount(inLanguage("ar")))
        assertEquals("\u2066+12\u2069", 12.toPlusCount(inLanguage("en")))
    }

    @Test
    fun eachLanguageGetsItsOwnDigits_whateverTheRegionAsksFor() {
        // Hritika, 19 Nov: Arabic ٠–٩ even for Arabic (UAE), Hindi ०–९, others 0–9
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val inTag = { tag: String ->
            app.createConfigurationContext(android.content.res.Configuration(app.resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) })
        }
        assertEquals("١٢", 12.toLocalizedString(inTag("ar-AE")))
        assertEquals("१२", 12.toLocalizedString(inTag("hi")))
        assertEquals("12", 12.toLocalizedString(inTag("fr")))
    }

    @Test
    fun aLanguageTheKitIsNotTranslatedInto_keepsLatinDigits() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        // Farsi and Bengali have their own digits, but the kit's words fall back to English there
        for (language in listOf("fa", "bn")) {
            val context = com.cometchat.uikit.core.resources.localise.CometChatLocalize.createLocalizedContext(app, language)
            assertEquals("12", 12.toLocalizedString(context))
        }
    }
}
