package com.cometchat.uikit.compose.presentation.shared.messagebubble.style

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import kotlin.reflect.KProperty1

/**
 * The colours of a bubble style that the UI Kit chose because the app passed none.
 *
 * The UI Kit replaces these with the ones of the side the bubble is on, and draws every other colour as given.
 * Styles record them, and `copy()` keeps the record. Leave it out when calling a constructor.
 */
@Immutable
public class DefaultColors internal constructor(private val colors: Map<String, Color>) {

    internal operator fun get(name: String): Color? = colors[name]

    internal operator fun plus(other: Map<String, Color>): DefaultColors = DefaultColors(colors + other)

    override fun equals(other: Any?): Boolean = other is DefaultColors && colors == other.colors

    override fun hashCode(): Int = colors.hashCode()

    override fun toString(): String = "DefaultColors(${colors.keys.joinToString()})"

    internal companion object {
        val None: DefaultColors = DefaultColors(emptyMap())
    }
}

/** Whether [color] still has the value the UI Kit chose for it. */
internal fun <S : CometChatMessageBubbleStyle> S.isDefault(color: KProperty1<S, Color>): Boolean =
    defaultColors[color.name] == color.get(this)

/** The record of a style built from [passed], which pairs each colour with what the app passed for it. */
internal fun <S : CometChatMessageBubbleStyle> S.defaultsLeftBy(vararg passed: Pair<KProperty1<S, Color>, Color>): DefaultColors =
    DefaultColors(passed.filterNot { it.second.isSpecified }.associate { (color, _) -> color.name to color.get(this) })

/** This style's record with [colors] added, at the values they have now. */
internal fun <S : CometChatMessageBubbleStyle> S.defaultsWith(vararg colors: KProperty1<S, Color>): DefaultColors =
    defaultColors + colors.associate { it.name to it.get(this) }
