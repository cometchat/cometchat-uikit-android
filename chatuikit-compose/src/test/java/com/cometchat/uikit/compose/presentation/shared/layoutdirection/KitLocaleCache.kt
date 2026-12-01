package com.cometchat.uikit.compose.presentation.shared.layoutdirection

import com.cometchat.uikit.core.resources.localise.CometChatLocalize

/**
 * [CometChatLocalize] caches the first locale it sees and pushes it back into
 * `Locale.setDefault` on every `getDefault()`, so a test run under the `ar` qualifier
 * leaves later English tests in the same JVM formatting dates in Arabic. Screenshot classes
 * with Arabic variants call this after each test.
 */
internal fun resetKitLocaleCache() {
    CometChatLocalize::class.java.getDeclaredField("locale").apply { isAccessible = true }.set(CometChatLocalize, null)
}
