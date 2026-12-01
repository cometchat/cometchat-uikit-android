package com.cometchat.uikit.kotlin.shared.layoutdirection

import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.core.CometChatLayoutDirection.AUTO
import com.cometchat.uikit.core.CometChatLayoutDirection.LTR
import com.cometchat.uikit.core.CometChatLayoutDirection.RTL
import com.cometchat.uikit.core.CometChatUIKit
import com.cometchat.uikit.kotlin.presentation.shared.snackbar.showKitSnackbar
import com.google.android.material.snackbar.Snackbar
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import org.robolectric.shadows.ShadowToast

/**
 * RTL developer-experience doc §1: a message a kit component shows (was a toast) takes that
 * component's direction, not the app's.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class KitSnackbarDirectionTest {

    @After
    fun resetGlobal() = CometChatUIKit.setLayoutDirection(AUTO)

    private class KitComponent(context: android.content.Context) : FrameLayout(context), CometChatDirectedView {
        val delegate = CometChatLayoutDirectionDelegate(this)
        override fun onAttachedToWindow() {
            super.onAttachedToWindow()
            delegate.apply()
        }
    }

    private fun withActivity(block: (ComponentActivity) -> Unit) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity -> block(activity); ShadowLooper.idleMainLooper() }
        scenario.close()
    }

    private fun shownBar(activity: ComponentActivity): View {
        ShadowLooper.idleMainLooper()
        fun find(v: View): View? = when {
            v is Snackbar.SnackbarLayout -> v
            v is ViewGroup -> (0 until v.childCount).firstNotNullOfOrNull { find(v.getChildAt(it)) }
            else -> null
        }
        val bar = find(activity.window.decorView)
        assertNotNull("A snackbar should be on screen", bar)
        return bar!!
    }

    @Test
    fun componentForcedRtl_inAnLtrApp_showsAnRtlBar() = withActivity { activity ->
        CometChatUIKit.setLayoutDirection(RTL)
        val component = KitComponent(activity)
        activity.setContentView(component)
        ShadowLooper.idleMainLooper()

        component.showKitSnackbar("تم الحفظ")

        assertEquals(View.LAYOUT_DIRECTION_RTL, shownBar(activity).layoutDirection)
    }

    @Test
    fun componentSetToLtr_underGlobalRtl_showsAnLtrBar() = withActivity { activity ->
        CometChatUIKit.setLayoutDirection(RTL)
        val component = KitComponent(activity).apply { delegate.set(LTR) }
        activity.setContentView(component)
        ShadowLooper.idleMainLooper()

        component.showKitSnackbar("Saved")

        assertEquals(View.LAYOUT_DIRECTION_LTR, shownBar(activity).layoutDirection)
    }

    @Test
    fun notInAWindowYet_fallsBackToAToast() = withActivity { activity ->
        KitComponent(activity).showKitSnackbar("Saved")

        assertEquals("Saved", ShadowToast.getTextOfLatestToast())
    }
}
