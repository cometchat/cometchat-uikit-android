package com.cometchat.uikit.core.utils

/**
 * Wraps this text in Unicode First Strong Isolate (U+2068) … Pop Directional Isolate (U+2069), so
 * a name keeps its own direction inside a sentence of the other direction (a Latin name in an
 * Arabic sentence, or the reverse) and does not pull the punctuation around it.
 *
 * Null or empty gives "" with no isolate pair around it.
 *
 * Core copy of the kits' `bidiIsolated()` (`LocalizedNumbers.kt`, PR #999), with the same
 * behaviour. The kit copies stay where they are.
 */
internal fun String?.bidiIsolated(): String =
    if (isNullOrEmpty()) "" else "\u2068$this\u2069"
