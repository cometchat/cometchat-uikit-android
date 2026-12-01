package com.cometchat.uikit.core

/**
 * Layout direction of the UI Kit's components.
 *
 * The kit never changes the app's direction. [AUTO] follows whatever the host passes down
 * (the app's resources configuration, or the enclosing kit component); [LTR] and [RTL] force
 * a direction. Language, digits and dates are untouched: they always follow the locale.
 *
 * Set it globally with [UIKitSettings.UIKitSettingsBuilder.setLayoutDirection] or at runtime
 * with [CometChatUIKit.setLayoutDirection], and per component with the `layoutDirection`
 * parameter (Compose) or `setCometChatLayoutDirection` / `app:cometchatLayoutDirection`
 * (Views). On a component, `null` or [AUTO] means inherit.
 *
 * Resolution order, first match wins: media players (always LTR) → the component's own
 * setting → the nearest enclosing kit component → the global setting if [LTR] or [RTL] →
 * the app.
 */
public enum class CometChatLayoutDirection {
    /** Follow the app (or the enclosing kit component). The default. */
    AUTO,

    /** Force left-to-right. */
    LTR,

    /** Force right-to-left. */
    RTL
}
