package com.cometchat.uikit.compose.presentation.shared.utils

import android.content.Context
import com.cometchat.uikit.compose.R
import java.text.SimpleDateFormat
import java.util.Date

/** The file-size units, from bytes up; each string places the number ("%1$s KB"). */
private val FILE_SIZE_UNITS = intArrayOf(
    R.string.cometchat_file_size_b,
    R.string.cometchat_file_size_kb,
    R.string.cometchat_file_size_mb,
    R.string.cometchat_file_size_gb,
    R.string.cometchat_file_size_tb,
)

/** Languages whose dates drop the Latin comma in the file subtitle (storybook: "١٦ سبتمبر ٢٠٢٦"). */
private val NO_COMMA_DATE_LANGUAGES = setOf("ar", "fa", "ur")

/**
 * A file size as the kit's words for [context] write it: the number in that language's digits and
 * a translated unit, e.g. "200 KB" in English and "٢٠٠ كيلوبايت" in Arabic (storybook).
 */
internal fun localizedFileSize(context: Context, bytes: Long): String {
    val locale = context.digitsLocale()
    if (bytes <= 0) return context.getString(FILE_SIZE_UNITS[0], String.format(locale, "%d", 0))
    var index = 0
    var value = bytes.toDouble()
    while (value >= 1024 && index < FILE_SIZE_UNITS.lastIndex) {
        value /= 1024
        index++
    }
    val number = if (value == value.toLong().toDouble()) String.format(locale, "%d", value.toLong())
        else String.format(locale, "%.1f", value)
    return context.getString(FILE_SIZE_UNITS[index], number)
}

/**
 * The file bubble's subtitle, as in the storybook: the message date, then the size, e.g.
 * "16 Sep, 2026 • 200 KB" / "١٦ سبتمبر ٢٠٢٦ • ٢٠٠ كيلوبايت". Without a sent time (a local file not
 * sent yet), just the size.
 */
internal fun fileSubtitle(context: Context, sentAtSeconds: Long, bytes: Long): String {
    val size = localizedFileSize(context, bytes)
    if (sentAtSeconds <= 0) return size
    val locale = context.digitsLocale()
    val pattern = if (locale.language in NO_COMMA_DATE_LANGUAGES) "d MMM yyyy" else "d MMM, yyyy"
    val date = SimpleDateFormat(pattern, locale).format(Date(sentAtSeconds * 1000))
    return "$date • $size"
}
