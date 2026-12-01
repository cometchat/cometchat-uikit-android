package com.cometchat.uikit.compose.presentation.shared.utils

import java.util.Locale

/** Languages that write the comma as "،": Arabic, Persian and Urdu. */
private val ARABIC_COMMA_LANGUAGES = setOf("ar", "fa", "ur")

/**
 * The kit's own date [pattern] with its comma written the way [locale] writes it: "،" in Arabic,
 * Persian and Urdu, "," otherwise. For patterns such as "d MMM, yyyy" that put a Latin comma
 * between fields; app-supplied formats are left as they are.
 */
internal fun localizedDatePattern(pattern: String, locale: Locale): String =
    if (locale.language in ARABIC_COMMA_LANGUAGES) pattern.replace(",", "،") else pattern
