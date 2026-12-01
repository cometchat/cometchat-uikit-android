package com.cometchat.sampleapp.kotlin.push.shared

import android.content.Context
import java.util.Locale

/**
 * Numbers in the app language's own digits: Arabic ٠–٩, Hindi ०–९, others 0–9,
 * whatever the device's number setting. The kit applies the same rule to its own numbers.
 */
object AppDigits {

    private val LANGUAGE_DIGITS = mapOf("ar" to "arab", "hi" to "deva")

    /** [number] written with [context]'s language digits, e.g. "٤٣" in Arabic. */
    fun format(context: Context, number: Int): String {
        val language = context.resources.configuration.locales[0]
        val locale = Locale.Builder().setLocale(language)
            .setUnicodeLocaleKeyword("nu", LANGUAGE_DIGITS[language.language] ?: "latn")
            .build()
        return String.format(locale, "%d", number)
    }
}
