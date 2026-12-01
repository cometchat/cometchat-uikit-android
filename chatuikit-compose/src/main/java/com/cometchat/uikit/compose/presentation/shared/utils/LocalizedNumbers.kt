package com.cometchat.uikit.compose.presentation.shared.utils

import android.content.Context
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.IllformedLocaleException
import java.util.Locale

/** Languages the kit has strings for (the `values-xx` folders; English is the default). */
private val KIT_LANGUAGES = setOf(
    "en", "ar", "de", "es", "fr", "hi", "hu", "it", "ja", "ko", "lt", "ms", "nl", "pt", "ru", "sv", "tr", "zh"
)

/**
 * Each language's own digits for 0–9 (Hritika, 19 Nov): Arabic ٠–٩, Hindi ०–९; every other
 * language 0–9. Fixed per language, whatever the device's number setting (Arabic UAE, "Numbers:
 * Latin") asks for.
 */
private val LANGUAGE_DIGITS = mapOf("ar" to "arab", "hi" to "deva")

/**
 * The locale to format a number, date or time with: [locale] when the kit is translated into its
 * language, else English (an English-only app on a Farsi device keeps Latin digits next to its
 * English words), with that language's digits forced through the `nu` keyword.
 */
internal fun digitsLocale(locale: Locale): Locale {
    val base = if (locale.language in KIT_LANGUAGES) locale else Locale.ENGLISH
    val digits = LANGUAGE_DIGITS[base.language] ?: "latn"
    return try {
        Locale.Builder().setLocale(base).setUnicodeLocaleKeyword("nu", digits).build()
    } catch (e: IllformedLocaleException) {
        // A legacy locale that isn't BCP 47 (such as no_NO_NY) keeps its language only.
        Locale.Builder().setLanguage(base.language).setUnicodeLocaleKeyword("nu", digits).build()
    }
}

/** [digitsLocale] for the language this Context's strings come from. */
internal fun Context.digitsLocale(): Locale = digitsLocale(resources.configuration.locales[0])

/**
 * [digitsLocale] for the composition's Context, the one `stringResource` reads its words from, so a
 * date or time is written in the same language as the words around it, even when the app language
 * differs from the process default (ENG-57572).
 */
@Composable
@ReadOnlyComposable
internal fun currentDigitsLocale(): Locale {
    LocalConfiguration.current // recompose when the configuration changes
    return LocalContext.current.digitsLocale()
}

/**
 * A count as the kit's words for [context] write it: Arabic-Indic digits in Arabic (the
 * storybook's digits rule), Latin digits in English. `toString()` and string templates always
 * give Latin digits.
 */
internal fun Int.toLocalizedString(context: Context): String = String.format(context.digitsLocale(), "%d", this)

/**
 * A translated sentence with a number in it ("%d Members", "Show %d more"), with the number in
 * the app language's digits. `getString(id, n)`, `getQuantityString` and `stringResource` fill
 * `%d` with the device's number setting, which gives Latin digits on an Arabic phone set to
 * "Numbers: Latin" (ENG-57701). Use these for every string or plural that has a `%d`;
 * `LocalizedFormatGuardTest` fails the build on a raw call.
 */
internal fun Context.localizedString(@StringRes id: Int, vararg args: Any?): String =
    String.format(digitsLocale(), getString(id), *args)

/** [localizedString] for a plural: picks the form for [quantity], then formats it with [args]. */
internal fun Context.localizedQuantityString(@PluralsRes id: Int, quantity: Int, vararg args: Any?): String =
    String.format(digitsLocale(), resources.getQuantityText(id, quantity).toString(), *args)

/** [localizedString] for the composition's Context, the one `stringResource` reads its words from. */
@Composable
@ReadOnlyComposable
internal fun localizedStringResource(@StringRes id: Int, vararg args: Any?): String {
    LocalConfiguration.current // recompose when the configuration changes
    return LocalContext.current.localizedString(id, *args)
}

/** [toLocalizedString] for the composition's Context, the one `stringResource` reads its words from. */
@Composable
@ReadOnlyComposable
internal fun Int.toLocalizedString(): String {
    LocalConfiguration.current // recompose when the configuration changes
    return toLocalizedString(LocalContext.current)
}

/**
 * A name or number the kit puts into one of its own translated sentences ("X has Initiated Group Call",
 * "X is typing…", "12 Members"), wrapped in Unicode isolates: FSI (U+2068) … PDI (U+2069).
 * The value takes its own direction and the sentence keeps its order around it, so a Latin
 * name doesn't scramble an Arabic sentence, and an Arabic name doesn't scramble an English one.
 *
 * Kit-built templates only: never wrap text that comes from the SDK or server (`action.message`),
 * and never the conversation-row sender prefix, which is a text of its own and reads in its own
 * direction. Null or empty gives an empty string, with no isolate around nothing.
 */
internal fun String?.bidiIsolated(): String =
    if (isNullOrEmpty()) "" else "\u2068$this\u2069"

/**
 * A "+N" overflow count ("+3 more photos"): the plus always comes first, as in the storybook
 * ("+١" in Arabic, "+1" in English). In an RTL paragraph a bare "+١" would show as "١+", so the
 * count is wrapped in a left-to-right isolate (LRI … PDI).
 */
internal fun Int.toPlusCount(context: Context): String = "\u2066+${toLocalizedString(context)}\u2069"

/** [toPlusCount] for the composition's Context. */
@Composable
@ReadOnlyComposable
internal fun Int.toPlusCount(): String {
    LocalConfiguration.current // recompose when the configuration changes
    return toPlusCount(LocalContext.current)
}
