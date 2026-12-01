package com.cometchat.uikit.kotlin.presentation.shared.messagebubble.videosbubble

import android.content.Context
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.models.Attachment
import com.cometchat.uikit.kotlin.R
import com.google.android.material.card.MaterialCardView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * The duration pill on a video tile sits at the tile's start (bottom-left in LTR, bottom-right in
 * RTL, as the storybook's composer video card and Flutter do) and keeps its gap from that edge in
 * both directions, instead of a fixed left gap that left it flush against the right edge in RTL.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class VideoDurationPillRtlTest {

    private val context: Context =
        ContextThemeWrapper(ApplicationProvider.getApplicationContext(), R.style.CometChatTheme_DayNight)

    private fun pillParams(direction: Int): FrameLayout.LayoutParams {
        val bubble = CometChatVideosBubble(context)
        val card = MaterialCardView(context)
        // decorateTile is the protected hook the grid calls for each tile
        CometChatVideosBubble::class.java
            .getDeclaredMethod("decorateTile", MaterialCardView::class.java, ImageView::class.java, Attachment::class.java)
            .apply { isAccessible = true }
            .invoke(bubble, card, ImageView(context), Attachment())
        val pill = (0 until card.childCount).map { card.getChildAt(it) }.filterIsInstance<TextView>().firstOrNull()
        assertNotNull("The video tile should carry a duration pill", pill)
        return (pill!!.layoutParams as FrameLayout.LayoutParams).apply { resolveLayoutDirection(direction) }
    }

    private fun dp(value: Int) = (value * context.resources.displayMetrics.density).toInt()

    @Test
    fun ltr_pillAtBottomLeft_withItsGap() {
        val params = pillParams(View.LAYOUT_DIRECTION_LTR)
        assertEquals(Gravity.BOTTOM or Gravity.START, params.gravity)
        assertEquals(dp(6), params.leftMargin)
        assertEquals(dp(6), params.bottomMargin)
    }

    @Test
    fun rtl_pillAtBottomRight_keepsItsGapFromTheRightEdge() {
        val params = pillParams(View.LAYOUT_DIRECTION_RTL)
        assertEquals(Gravity.BOTTOM or Gravity.START, params.gravity)
        assertEquals("RTL puts the pill on the right, so the gap must be on the right", dp(6), params.rightMargin)
        assertEquals(0, params.leftMargin)
        assertEquals(dp(6), params.bottomMargin)
    }
}
