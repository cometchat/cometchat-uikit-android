package com.cometchat.uikit.compose.presentation.shared.messagebubble.style

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified

/**
 * Builds the bubble's outline from its uniform radius and the per-corner radii of the developer's styles.
 *
 * Each corner uses the matching radius on [perType], else the one on [side], else [cornerRadius] (the resolved
 * radius, which can come from a per-type style). Corners are start/end based, so the shape mirrors in
 * right-to-left layouts without extra work.
 *
 * @param cornerRadius Radius for every corner neither style sets.
 * @param side The incoming/outgoing (or list-level) bubble style carrying the per-corner radii, if any.
 * @param perType The style of the message's own type (text, image…), if any.
 */
internal fun bubbleCornerShape(
    cornerRadius: Dp,
    side: CometChatMessageBubbleStyle?,
    perType: CometChatMessageBubbleStyle? = null,
): RoundedCornerShape = RoundedCornerShape(
    topStart = perType?.topStartCornerRadius.orElse(side?.topStartCornerRadius.orElse(cornerRadius)),
    topEnd = perType?.topEndCornerRadius.orElse(side?.topEndCornerRadius.orElse(cornerRadius)),
    bottomEnd = perType?.bottomEndCornerRadius.orElse(side?.bottomEndCornerRadius.orElse(cornerRadius)),
    bottomStart = perType?.bottomStartCornerRadius.orElse(side?.bottomStartCornerRadius.orElse(cornerRadius)),
)

/** A corner counts as set only when it is specified and not negative; a negative radius is invalid for a shape. */
internal fun Dp?.orElse(fallback: Dp): Dp = if (this != null && isSpecified && this >= 0.dp) this else fallback
