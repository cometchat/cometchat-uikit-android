package com.cometchat.uikit.kotlin.shared.layoutdirection

import android.view.View
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.core.CometChatLayoutDirection
import com.cometchat.uikit.core.CometChatLayoutDirection.AUTO
import com.cometchat.uikit.core.CometChatLayoutDirection.LTR
import com.cometchat.uikit.core.CometChatLayoutDirection.RTL
import com.cometchat.uikit.core.CometChatUIKit
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-41326, Views side: the resolution rule as a table, and the delegate applying it to a
 * view when it is attached (QA rows 26–31: global, override, nested, base view, AUTO).
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class CometChatLayoutDirectionResolverTest {

    @After
    fun resetGlobal() = CometChatUIKit.setLayoutDirection(AUTO)

    // ── the rule ────────────────────────────────────────────────────────────

    @Test
    fun ownSettingWinsOverEverything() {
        assertEquals(View.LAYOUT_DIRECTION_RTL, CometChatLayoutDirectionResolver.resolve(RTL, hasEnclosingKitComponent = true, global = LTR))
        assertEquals(View.LAYOUT_DIRECTION_LTR, CometChatLayoutDirectionResolver.resolve(LTR, hasEnclosingKitComponent = true, global = RTL))
    }

    @Test
    fun nestedComponentWithoutSettingInheritsFromTheEnclosingOne_notFromTheGlobal() {
        assertEquals(View.LAYOUT_DIRECTION_INHERIT, CometChatLayoutDirectionResolver.resolve(null, hasEnclosingKitComponent = true, global = RTL))
        assertEquals(View.LAYOUT_DIRECTION_INHERIT, CometChatLayoutDirectionResolver.resolve(AUTO, hasEnclosingKitComponent = true, global = LTR))
    }

    @Test
    fun topLevelComponentWithoutSettingFollowsTheGlobal() {
        assertEquals(View.LAYOUT_DIRECTION_RTL, CometChatLayoutDirectionResolver.resolve(null, hasEnclosingKitComponent = false, global = RTL))
        assertEquals(View.LAYOUT_DIRECTION_LTR, CometChatLayoutDirectionResolver.resolve(null, hasEnclosingKitComponent = false, global = LTR))
    }

    @Test
    fun globalAutoAndNoSettingMeansTheApp() {
        assertEquals(View.LAYOUT_DIRECTION_INHERIT, CometChatLayoutDirectionResolver.resolve(null, hasEnclosingKitComponent = false, global = AUTO))
        assertEquals(View.LAYOUT_DIRECTION_INHERIT, CometChatLayoutDirectionResolver.resolve(AUTO, hasEnclosingKitComponent = false, global = AUTO))
    }

    // ── the delegate on real views ──────────────────────────────────────────

    /** A stand-in kit component: a FrameLayout that carries the delegate like every component does. */
    private class KitComponent(context: android.content.Context) : FrameLayout(context), CometChatDirectedView {
        val cometChatLayoutDirectionDelegate = CometChatLayoutDirectionDelegate(this)
        override fun onAttachedToWindow() {
            super.onAttachedToWindow()
            cometChatLayoutDirectionDelegate.apply()
        }
    }

    private fun withActivity(block: (ComponentActivity) -> Unit) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity -> block(activity); ShadowLooper.idleMainLooper() }
        scenario.close()
    }

    @Test
    fun globalRtl_mirrorsAComponentCreatedAfterwards_inAnLtrApp() = withActivity { activity ->
        CometChatUIKit.setLayoutDirection(RTL)
        val component = KitComponent(activity)
        activity.setContentView(component)
        ShadowLooper.idleMainLooper()

        assertEquals(View.LAYOUT_DIRECTION_RTL, component.layoutDirection)
        assertEquals(View.LAYOUT_DIRECTION_LTR, activity.window.decorView.layoutDirection)
    }

    @Test
    fun globalIsReadOnce_aLaterChangeDoesNotTouchTheLiveComponent() = withActivity { activity ->
        CometChatUIKit.setLayoutDirection(AUTO)
        val component = KitComponent(activity)
        activity.setContentView(component)
        ShadowLooper.idleMainLooper()
        CometChatUIKit.setLayoutDirection(RTL)
        component.cometChatLayoutDirectionDelegate.apply()

        assertEquals(View.LAYOUT_DIRECTION_LTR, component.layoutDirection)
        assertEquals(View.LAYOUT_DIRECTION_RTL, KitComponent(activity).let { activity.setContentView(it); ShadowLooper.idleMainLooper(); it.layoutDirection })
    }

    @Test
    fun ownSettingOverridesTheGlobal_andBaseViewsInsideInherit() = withActivity { activity ->
        CometChatUIKit.setLayoutDirection(RTL)
        val component = KitComponent(activity)
        val baseView = View(activity)
        component.addView(baseView)
        activity.setContentView(component)
        component.setCometChatLayoutDirectionForTest(LTR)
        ShadowLooper.idleMainLooper()

        assertEquals(View.LAYOUT_DIRECTION_LTR, component.layoutDirection)
        assertEquals(View.LAYOUT_DIRECTION_LTR, baseView.layoutDirection)
    }

    @Test
    fun nestedComponentFollowsTheEnclosingComponent_notTheGlobal() = withActivity { activity ->
        CometChatUIKit.setLayoutDirection(LTR)
        val outer = KitComponent(activity)
        val inner = KitComponent(activity)
        outer.addView(inner)
        activity.setContentView(outer)
        outer.setCometChatLayoutDirectionForTest(RTL)
        ShadowLooper.idleMainLooper()

        assertEquals(View.LAYOUT_DIRECTION_RTL, outer.layoutDirection)
        assertEquals(View.LAYOUT_DIRECTION_RTL, inner.layoutDirection)
        assertEquals(true, inner.isRtl)
    }

    private fun KitComponent.setCometChatLayoutDirectionForTest(direction: CometChatLayoutDirection) =
        cometChatLayoutDirectionDelegate.set(direction)

    // ── #984 review: a direction the app pinned ──

    @Test
    fun aDirectionTheAppPinned_survivesEveryAttach_underAuto() = withActivity { activity ->
        val host = FrameLayout(activity).apply { layoutDirection = View.LAYOUT_DIRECTION_RTL }
        val component = KitComponent(activity).apply { layoutDirection = View.LAYOUT_DIRECTION_LTR }
        host.addView(component)
        activity.setContentView(host)
        ShadowLooper.idleMainLooper()
        assertEquals(View.LAYOUT_DIRECTION_LTR, component.layoutDirection)

        host.removeView(component)
        host.addView(component)
        ShadowLooper.idleMainLooper()
        assertEquals(View.LAYOUT_DIRECTION_LTR, component.layoutDirection)
    }

    @Test
    fun goingBackToAuto_undoesTheDirectionTheKitForced() = withActivity { activity ->
        val host = FrameLayout(activity).apply { layoutDirection = View.LAYOUT_DIRECTION_RTL }
        val component = KitComponent(activity)
        host.addView(component)
        activity.setContentView(host)
        component.setCometChatLayoutDirectionForTest(LTR)
        ShadowLooper.idleMainLooper()
        assertEquals(View.LAYOUT_DIRECTION_LTR, component.layoutDirection)

        component.setCometChatLayoutDirectionForTest(AUTO)
        ShadowLooper.idleMainLooper()
        assertEquals(View.LAYOUT_DIRECTION_RTL, component.layoutDirection)
    }

    // ── media players stay LTR (QA row 31) ─────────────────────────────────

    private fun inflateInRtl(activity: ComponentActivity, layout: Int): View {
        activity.setTheme(com.cometchat.uikit.kotlin.R.style.CometChatTheme_DayNight)
        val host = FrameLayout(activity).apply { layoutDirection = View.LAYOUT_DIRECTION_RTL }
        val row = android.view.LayoutInflater.from(activity).inflate(layout, host, false)
        host.addView(row)
        activity.setContentView(host)
        ShadowLooper.idleMainLooper()
        return row
    }

    @Test
    fun audioBubblePlayerRow_staysLtr_insideRtl() = withActivity { activity ->
        val row = inflateInRtl(activity, com.cometchat.uikit.kotlin.R.layout.cometchat_audio_bubble)
        assertEquals(View.LAYOUT_DIRECTION_LTR, row.layoutDirection)
    }

    @Test
    fun audiosBubbleCard_staysLtr_insideRtl() = withActivity { activity ->
        val row = inflateInRtl(activity, com.cometchat.uikit.kotlin.R.layout.cometchat_audios_bubble_item)
        assertEquals(View.LAYOUT_DIRECTION_LTR, row.layoutDirection)
        // the seek bar inside resolves LTR too, so it fills from the left
        assertEquals(View.LAYOUT_DIRECTION_LTR, row.findViewById<View>(com.cometchat.uikit.kotlin.R.id.sb_audio_seek).layoutDirection)
    }

    @Test
    fun recorderPlayerUnit_staysLtr_whileItsActionsFollowRtl() = withActivity { activity ->
        activity.setTheme(com.cometchat.uikit.kotlin.R.style.CometChatTheme_DayNight)
        val host = FrameLayout(activity).apply { layoutDirection = View.LAYOUT_DIRECTION_RTL }
        android.view.LayoutInflater.from(activity).inflate(com.cometchat.uikit.kotlin.R.layout.cometchat_media_recorder, host, true)
        activity.setContentView(host)
        ShadowLooper.idleMainLooper()
        assertEquals(View.LAYOUT_DIRECTION_LTR, host.findViewById<View>(com.cometchat.uikit.kotlin.R.id.recorded_player_group).layoutDirection)
        assertEquals(View.LAYOUT_DIRECTION_LTR, host.findViewById<View>(com.cometchat.uikit.kotlin.R.id.seek_bar).layoutDirection)
        assertEquals(View.LAYOUT_DIRECTION_RTL, host.findViewById<View>(com.cometchat.uikit.kotlin.R.id.recorded_delete_button).layoutDirection)
    }

    // ── overlays and activities take the opener's direction ────────────────

    @Test
    fun aDialogCopiesTheHostViewDirection_notTheAppOne() = withActivity { activity ->
        CometChatUIKit.setLayoutDirection(RTL)
        val component = KitComponent(activity)
        activity.setContentView(component)
        ShadowLooper.idleMainLooper()
        val dialog = android.app.Dialog(activity)
        dialog.copyLayoutDirectionFrom(component)

        assertEquals(View.LAYOUT_DIRECTION_RTL, dialog.window!!.decorView.layoutDirection)
        assertEquals(View.LAYOUT_DIRECTION_LTR, activity.window.decorView.layoutDirection)
    }

    @Test
    fun aPopupCopiesTheAnchorDirection() = withActivity { activity ->
        CometChatUIKit.setLayoutDirection(RTL)
        val component = KitComponent(activity)
        activity.setContentView(component)
        ShadowLooper.idleMainLooper()
        val popup = android.widget.PopupWindow(View(activity), 10, 10)
        popup.copyLayoutDirectionFrom(component)

        assertEquals(View.LAYOUT_DIRECTION_RTL, popup.contentView.layoutDirection)
    }

    @Test
    fun anActivityTakesTheDirectionFromTheIntentExtra() {
        CometChatUIKit.setLayoutDirection(AUTO)
        val intent = android.content.Intent(androidx.test.core.app.ApplicationProvider.getApplicationContext(), ComponentActivity::class.java)
            .putExtra(CometChatActivityDirection.EXTRA_LAYOUT_DIRECTION, View.LAYOUT_DIRECTION_RTL)
        val scenario = ActivityScenario.launch<ComponentActivity>(intent)
        scenario.onActivity { activity ->
            CometChatActivityDirection.apply(activity)
            assertEquals(View.LAYOUT_DIRECTION_RTL, activity.window.decorView.layoutDirection)
        }
        scenario.close()
    }

    @Test
    fun anActivityWithoutExtraFollowsTheGlobal_andLeavesTheAppAloneUnderAuto() {
        CometChatUIKit.setLayoutDirection(RTL)
        withActivity { activity ->
            CometChatActivityDirection.apply(activity)
            assertEquals(View.LAYOUT_DIRECTION_RTL, activity.window.decorView.layoutDirection)
        }
        CometChatUIKit.setLayoutDirection(AUTO)
        withActivity { activity ->
            CometChatActivityDirection.apply(activity)
            assertEquals(View.LAYOUT_DIRECTION_LTR, activity.window.decorView.layoutDirection)
        }
    }
}
