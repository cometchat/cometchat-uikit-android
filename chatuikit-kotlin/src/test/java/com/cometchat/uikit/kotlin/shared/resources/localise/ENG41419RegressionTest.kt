package com.cometchat.uikit.kotlin.shared.resources.localise

import android.content.Context
import android.view.View
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale
import com.cometchat.uikit.core.resources.localise.CometChatLocalize as CoreLocalize

/**
 * ENG-41419: `CometChatLocalize.setLocale` (Views copy) must change the language only and
 * never the layout direction. Direction comes from the app or from the kit's own setting
 * (UIKitSettings.setLayoutDirection / CometChatUIKit.setLayoutDirection), per D-RTL-2 and the
 * 10 Nov decision on ENG-41326. The same rule applies to core's copy (setLocale and
 * createLocalizedContext), which is what the Compose kit uses.
 *
 * Note: android.content.res.Configuration.setLocale itself calls setLayoutDirection(locale)
 * (Configuration.setLocales), so removing the explicit setLayoutDirection call is not enough.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], manifest = Config.NONE)
class ENG41419RegressionTest {

    private lateinit var savedDefault: Locale

    @Before
    fun setUp() {
        savedDefault = Locale.getDefault()
    }

    @After
    fun tearDown() {
        Locale.setDefault(savedDefault)
    }

    private fun context(): Context = RuntimeEnvironment.getApplication()

    @Test
    fun setLocaleArabic_onLtrConfiguration_leavesLayoutDirectionLtr() {
        RuntimeEnvironment.setQualifiers("en-ldltr")
        val ctx = context()
        assertEquals(
            "precondition: configuration starts LTR",
            View.LAYOUT_DIRECTION_LTR, ctx.resources.configuration.layoutDirection
        )

        CometChatLocalize.setLocale(ctx, "ar")

        assertEquals(
            "ENG-41419: setLocale(context, \"ar\") flipped Configuration.layoutDirection to RTL; " +
                "it must change the language only",
            View.LAYOUT_DIRECTION_LTR, ctx.resources.configuration.layoutDirection
        )
    }

    @Test
    fun setLocaleEnglish_onRtlConfiguration_leavesLayoutDirectionRtl() {
        RuntimeEnvironment.setQualifiers("ar-ldrtl")
        val ctx = context()
        assertEquals(
            "precondition: configuration starts RTL",
            View.LAYOUT_DIRECTION_RTL, ctx.resources.configuration.layoutDirection
        )

        CometChatLocalize.setLocale(ctx, "en")

        assertEquals(
            "ENG-41419: setLocale(context, \"en\") flipped Configuration.layoutDirection to LTR; " +
                "it must change the language only",
            View.LAYOUT_DIRECTION_RTL, ctx.resources.configuration.layoutDirection
        )
    }

    @Test
    fun setLocaleArabic_stillChangesLanguage() {
        RuntimeEnvironment.setQualifiers("en-ldltr")
        val ctx = context()

        CometChatLocalize.setLocale(ctx, "ar")

        assertEquals(
            "setLocale(context, \"ar\") must still set the configuration language",
            "ar", ctx.resources.configuration.locales[0].language
        )
    }

    @Test
    fun coreSetLocaleArabic_onLtrConfiguration_leavesLayoutDirectionLtr() {
        RuntimeEnvironment.setQualifiers("en-ldltr")
        val ctx = context()

        CoreLocalize.setLocale(ctx, "ar")

        assertEquals(
            "ENG-41419: core CometChatLocalize.setLocale(context, \"ar\") flipped " +
                "Configuration.layoutDirection to RTL; it must change the language only",
            View.LAYOUT_DIRECTION_LTR, ctx.resources.configuration.layoutDirection
        )
    }

    @Test
    fun coreCreateLocalizedContextArabic_onLtrConfiguration_leavesLayoutDirectionLtr() {
        RuntimeEnvironment.setQualifiers("en-ldltr")

        val localized = CoreLocalize.createLocalizedContext(context(), "ar")

        assertEquals(
            "ENG-41419: core CometChatLocalize.createLocalizedContext(context, \"ar\") returned an " +
                "RTL configuration; it must change the language only",
            View.LAYOUT_DIRECTION_LTR, localized.resources.configuration.layoutDirection
        )
    }
}
