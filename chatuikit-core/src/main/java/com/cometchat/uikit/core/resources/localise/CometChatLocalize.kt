package com.cometchat.uikit.core.resources.localise

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.view.View
import java.util.IllformedLocaleException
import java.util.Locale

/**
 * The CometChatLocalize class provides utility methods for managing
 * localization in an Android application.
 *
 * It allows setting the locale and retrieving the locale country code for an
 * activity or context.
 */
public object CometChatLocalize {
    private const val TAG = "CometChatLocalize"
    private var locale: Locale? = null

    /**
     * Sets the locale for the specified context.
     *
     * Changes the language only; the layout direction stays as it was. Kit-started activities
     * (media viewers, call screens) don't see this locale; to show the whole app in a language,
     * use `AppCompatDelegate.setApplicationLocales`.
     *
     * @param context The context to set the locale for.
     * @param language The language code representing the desired locale (e.g., "en" for
     *                 English, "fr" for French). Use [Language.Code] constants.
     */
    @JvmStatic
    public fun setLocale(context: Context, @Language.Code language: String) {
        locale = Locale(language)
        Locale.setDefault(locale!!)
        
        val resources: Resources = context.resources
        val config: Configuration = resources.configuration
        // The locale changes the language only. Direction comes from the app, or from the kit's
        // own setting (UIKitSettings.setLayoutDirection / CometChatUIKit.setLayoutDirection).
        setLocaleKeepingDirection(config, locale!!)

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
     * @return The current default locale.
     */
    @JvmStatic
    public fun getDefault(): Locale = withLanguageDigits(locale ?: Locale.getDefault())

    /**
     * Retrieves the locale country code for the specified context.
     *
     * @param context The context to retrieve the locale country code from.
     * @return The country code of the current locale in the specified context.
     */
    @JvmStatic
    public fun getLocale(context: Context): String {
        val config: Configuration = context.resources.configuration
        return config.locales[0].country
    }

    /**
     * Retrieves the locale language code for the specified context.
     *
     * @param context The context to retrieve the locale language code from.
     * @return The language code of the current locale in the specified context.
     */
    @JvmStatic
    public fun getLanguage(context: Context): String {
        val config: Configuration = context.resources.configuration
        return config.locales[0].language
    }

    /**
     * Checks if the app's configuration is right-to-left.
     *
     * This reports the **app's** direction, not the kit's: a component may be forced the other
     * way through [com.cometchat.uikit.core.CometChatLayoutDirection]. Read the resolved
     * direction of the view or composition instead (`View.layoutDirection`,
     * `LocalLayoutDirection`).
     *
     * @param context The context to check.
     * @return True if the app's configuration is RTL, false otherwise.
     */
    @Deprecated(
        "Reports the app's direction, not the kit's resolved one; read the view's or composition's " +
            "layout direction instead. Removed in the next major version."
    )
    @JvmStatic
    public fun isRtl(context: Context): Boolean {
        val config: Configuration = context.resources.configuration
        return config.layoutDirection == View.LAYOUT_DIRECTION_RTL
    }

    /**
     * Resets the locale to the system default.
     */
    @JvmStatic
    public fun resetToDefault() {
        locale = null
    }

    /**
     * Creates a localized context with the specified language.
     * Useful for creating contexts with different locales without affecting the app globally.
     * The returned context keeps [context]'s layout direction.
     *
     * @param context The base context.
     * @param language The language code for the new locale.
     * @return A new context with the specified locale.
     */
    @JvmStatic
    public fun createLocalizedContext(context: Context, @Language.Code language: String): Context {
        val newLocale = Locale(language)
        val config = Configuration(context.resources.configuration)
        setLocaleKeepingDirection(config, newLocale)
        return context.createConfigurationContext(config)
    }

    /**
     * [Configuration.setLocale] also writes the locale's layout direction; put the incoming
     * direction back so the locale changes the language only (ENG-41419).
     */
    private fun setLocaleKeepingDirection(config: Configuration, locale: Locale) {
        val direction = config.screenLayout and Configuration.SCREENLAYOUT_LAYOUTDIR_MASK
        config.setLocale(locale)
        config.screenLayout =
            (config.screenLayout and Configuration.SCREENLAYOUT_LAYOUTDIR_MASK.inv()) or direction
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
