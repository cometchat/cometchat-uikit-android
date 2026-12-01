package com.cometchat.uikit.kotlin.shared.resources.localise

import android.content.Context
import android.content.res.Configuration
import java.util.IllformedLocaleException
import java.util.Locale

/**
 * CometChatLocalize provides utility methods for managing localization
 * in an Android application.
 *
 * It allows setting the locale and retrieving the locale country code.
 */
public object CometChatLocalize {
    private var locale: Locale? = null

    /**
     * Sets the locale for the specified context.
     *
     * Changes the language only; the layout direction stays as it was. Kit-started activities
     * (media viewers, call screens) don't see this locale; to show the whole app in a language,
     * use `AppCompatDelegate.setApplicationLocales`.
     *
     * @param context The context to set the locale
     * @param language The language code representing the desired locale (e.g., "en" for English, "fr" for French)
     */
    public fun setLocale(context: Context, language: String) {
        locale = Locale(language)
        Locale.setDefault(locale!!)
        val resources = context.resources
        val config = resources.configuration
        // The locale changes the language only. Direction comes from the app, or from the kit's
        // own setting (UIKitSettings.setLayoutDirection / CometChatUIKit.setLayoutDirection).
        // Configuration.setLocale also writes the locale's direction, so keep the incoming one.
        val direction = config.screenLayout and Configuration.SCREENLAYOUT_LAYOUTDIR_MASK
        config.setLocale(locale)
        config.screenLayout =
            (config.screenLayout and Configuration.SCREENLAYOUT_LAYOUTDIR_MASK.inv()) or direction
        @Suppress("DEPRECATION")
        resources.updateConfiguration(config, resources.displayMetrics)
    }

    /**
     * Gets the locale the kit formats with.
     * Returns the locale passed to [setLocale], or else the current `Locale.getDefault()`, so a
     * language switch through `AppCompatDelegate.setApplicationLocales` is picked up (ENG-57443).
     * Doesn't change `Locale.getDefault()`. Numbers come out in the language's own digits
     * (Hritika, 19 Nov): Arabic ٠–٩ and Hindi ०–९ even where the device or region asks for Latin
     * (plain `ar` formats with Latin digits on recent Android), other languages 0–9.
     *
     * @return The current default locale
     */
    public fun getDefault(): Locale = withLanguageDigits(locale ?: Locale.getDefault())

    /**
     * Retrieves the locale country code for the specified context.
     *
     * @param context The context to retrieve the locale country code
     * @return The country code of the current locale
     */
    public fun getLocale(context: Context): String {
        val config: Configuration = context.resources.configuration
        @Suppress("DEPRECATION")
        return config.locale.country
    }

    /** Each language's own digits for 0–9: Arabic ٠–٩, Hindi ०–९, every other language 0–9. */
    private val LANGUAGE_DIGITS = mapOf("ar" to "arab", "hi" to "deva")

    /**
     * [locale] with its language's digits forced through the Unicode `nu` keyword. A legacy
     * locale that isn't BCP 47 (such as `no_NO_NY`) keeps its language only; one that can't be
     * rebuilt at all comes back unchanged instead of throwing.
     */
    private fun withLanguageDigits(locale: Locale): Locale {
        val digits = LANGUAGE_DIGITS[locale.language] ?: "latn"
        return try {
            Locale.Builder().setLocale(locale).setUnicodeLocaleKeyword("nu", digits).build()
        } catch (e: IllformedLocaleException) {
            try {
                Locale.Builder().setLanguage(locale.language).setUnicodeLocaleKeyword("nu", digits).build()
            } catch (e: IllformedLocaleException) {
                locale
            }
        }
    }
}
