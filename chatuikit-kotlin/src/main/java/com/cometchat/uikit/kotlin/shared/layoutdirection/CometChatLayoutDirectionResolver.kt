package com.cometchat.uikit.kotlin.shared.layoutdirection

import android.content.res.TypedArray
import android.util.AttributeSet
import android.view.View
import android.view.ViewParent
import com.cometchat.uikit.core.CometChatLayoutDirection
import com.cometchat.uikit.core.CometChatUIKit
import com.cometchat.uikit.kotlin.R

/**
 * Marker for a kit component view that carries its own [CometChatLayoutDirection] setting
 * (through a private [CometChatLayoutDirectionDelegate]). Nested kit components look for the
 * nearest ancestor implementing this to inherit from it instead of the global setting.
 */
internal interface CometChatDirectedView

/**
 * The resolution rule of ENG-41326, as a pure function so it can be table-tested:
 * the component's own setting → the nearest enclosing kit component (inherit) →
 * the global setting if LTR/RTL → the app (inherit). Media players are handled by the
 * bubbles themselves (always LTR).
 */
internal object CometChatLayoutDirectionResolver {

    /** The `View.layoutDirection` value to apply to a component's root. */
    public fun resolve(
        own: CometChatLayoutDirection?,
        hasEnclosingKitComponent: Boolean,
        global: CometChatLayoutDirection
    ): Int = when {
        own == CometChatLayoutDirection.LTR -> View.LAYOUT_DIRECTION_LTR
        own == CometChatLayoutDirection.RTL -> View.LAYOUT_DIRECTION_RTL
        hasEnclosingKitComponent -> View.LAYOUT_DIRECTION_INHERIT
        global == CometChatLayoutDirection.LTR -> View.LAYOUT_DIRECTION_LTR
        global == CometChatLayoutDirection.RTL -> View.LAYOUT_DIRECTION_RTL
        else -> View.LAYOUT_DIRECTION_INHERIT
    }

    /** True when any ancestor of [view] is a kit component with its own direction setting. */
    public fun hasEnclosingKitComponent(view: View): Boolean {
        var parent: ViewParent? = view.parent
        while (parent != null) {
            if (parent is CometChatDirectedView) return true
            parent = parent.parent
        }
        return false
    }
}

/**
 * Holds a component's own direction setting and the global value captured when the
 * component was created, and applies the resolved direction to the component's root view.
 *
 * Capturing the global at creation is what makes `CometChatUIKit.setLayoutDirection` apply to
 * components created afterwards without re-laying out live ones.
 */
internal class CometChatLayoutDirectionDelegate(
    private val view: View,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) {

    private val globalAtCreation: CometChatLayoutDirection = CometChatUIKit.getLayoutDirection()

    /** The component's own setting; `null` means inherit. */
    public var own: CometChatLayoutDirection? = null
        private set

    /** True once [apply] has forced LTR/RTL, so a later inherit has to undo it. */
    private var appliedForcedDirection = false

    init {
        // Read app:cometchatLayoutDirection on its own, so a component's styleable parsing
        // does not have to know about it. The component's default style attr is passed too, so
        // the attr also works inside a theme-level component style (e.g. cometchatMessageListStyle).
        if (attrs != null || defStyleAttr != 0) {
            val typedArray = view.context.obtainStyledAttributes(
                attrs, intArrayOf(R.attr.cometchatLayoutDirection), defStyleAttr, 0
            )
            try {
                readFromAttrs(typedArray, 0)
            } finally {
                typedArray.recycle()
            }
        }
    }

    /** Reads `app:cometchatLayoutDirection` (ltr = 0, rtl = 1) when the attribute is present. */
    public fun readFromAttrs(typedArray: TypedArray, index: Int) {
        if (!typedArray.hasValue(index)) return
        own = when (typedArray.getInt(index, -1)) {
            0 -> CometChatLayoutDirection.LTR
            1 -> CometChatLayoutDirection.RTL
            else -> null
        }
    }

    /** Sets the component's own direction; `null` or AUTO means inherit. Applies at once if attached. */
    public fun set(direction: CometChatLayoutDirection?) {
        own = direction?.takeUnless { it == CometChatLayoutDirection.AUTO }
        if (view.isAttachedToWindow) apply()
    }

    /**
     * Applies the resolved direction to the root view. Call from `onAttachedToWindow`.
     *
     * When the result is inherit and the kit never forced a direction here, the view is left
     * alone: inherit is a view's default, so the only other value it can hold is one the app
     * pinned (`android:layoutDirection="ltr"`, `view.layoutDirection = LTR`), which must
     * survive every attach.
     */
    public fun apply() {
        val resolved = CometChatLayoutDirectionResolver.resolve(
            own = own,
            hasEnclosingKitComponent = CometChatLayoutDirectionResolver.hasEnclosingKitComponent(view),
            global = globalAtCreation
        )
        if (resolved == View.LAYOUT_DIRECTION_INHERIT && !appliedForcedDirection) return
        view.layoutDirection = resolved
        appliedForcedDirection = resolved != View.LAYOUT_DIRECTION_INHERIT
    }
}

/**
 * The view's resolved direction. Reliable once the view is attached and resolved; use it in
 * place of `resources.configuration.layoutDirection`, which reports the app and ignores the
 * kit's own setting.
 */
internal val View.isRtl: Boolean
    get() = layoutDirection == View.LAYOUT_DIRECTION_RTL
