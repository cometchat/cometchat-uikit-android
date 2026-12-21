package com.cometchat.uikit.kotlin.presentation.shared.messagebubble

/**
 * Sentinel value indicating a style property (color, resource ID) has not been set.
 * When a property has this value, it should fall back to the parent style's value.
 */
public const val STYLE_NOT_SET: Int = Int.MIN_VALUE

/**
 * Sentinel value indicating a dimension property has not been set.
 * When a property has this value, it should fall back to the parent style's value.
 */
public const val DIMENSION_NOT_SET: Float = Float.MIN_VALUE

/**
 * Resolves a color property value.
 * If the child value is the sentinel [STYLE_NOT_SET], returns the base value.
 * Otherwise, returns the child value.
 *
 * @param childValue The value from the child style
 * @param baseValue The fallback value from the base style
 * @return The resolved color value
 */
public fun resolveStyleColor(childValue: Int, baseValue: Int): Int {
    return if (childValue == STYLE_NOT_SET) baseValue else childValue
}

/**
 * Resolves a dimension property value.
 * If the child value is the sentinel [DIMENSION_NOT_SET], returns the base value.
 * Otherwise, returns the child value.
 *
 * @param childValue The value from the child style
 * @param baseValue The fallback value from the base style
 * @return The resolved dimension value
 */
public fun resolveStyleDimension(childValue: Float, baseValue: Float): Float {
    return if (childValue == DIMENSION_NOT_SET) baseValue else childValue
}

/**
 * Resolves a style resource ID property value.
 * If the child value is the sentinel [STYLE_NOT_SET], returns the base value.
 * Otherwise, returns the child value.
 *
 * @param childValue The value from the child style
 * @param baseValue The fallback value from the base style
 * @return The resolved resource ID value
 */
public fun resolveStyleRes(childValue: Int, baseValue: Int): Int {
    return if (childValue == STYLE_NOT_SET) baseValue else childValue
}

/**
 * Whether this per-corner radius was set: 0 is a square corner, while a negative value or
 * [DIMENSION_NOT_SET] means the corner is left to the next style in line.
 */
internal fun Float.isCornerRadiusSet(): Boolean = this >= 0f && this != DIMENSION_NOT_SET

/** [childValue] when it is a set per-corner radius, else [baseValue]. */
internal fun resolveCornerRadius(childValue: Float, baseValue: Float): Float =
    if (childValue.isCornerRadiusSet()) childValue else baseValue
