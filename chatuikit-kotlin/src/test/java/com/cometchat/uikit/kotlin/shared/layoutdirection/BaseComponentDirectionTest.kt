package com.cometchat.uikit.kotlin.shared.layoutdirection

import android.view.View
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.core.CometChatLayoutDirection.AUTO
import com.cometchat.uikit.core.CometChatLayoutDirection.LTR
import com.cometchat.uikit.core.CometChatLayoutDirection.RTL
import com.cometchat.uikit.core.CometChatUIKit
import com.cometchat.uikit.kotlin.presentation.shared.baseelements.avatar.CometChatAvatar
import com.cometchat.uikit.kotlin.presentation.shared.dialog.CometChatConfirmDialog
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/**
 * RTL developer-experience doc (D-RTL-2): base components have no direction setting of their
 * own. Inside a kit component they follow it; on their own they follow the global setting, and
 * under AUTO the app. A kit dialog shown on its own, or from an app view, does the same.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class BaseComponentDirectionTest {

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

    @Test
    fun avatarOnItsOwn_followsGlobalRtl_inAnLtrApp() = withActivity { activity ->
        CometChatUIKit.setLayoutDirection(RTL)
        val avatar = CometChatAvatar(activity)
        activity.setContentView(FrameLayout(activity).apply { addView(avatar) })
        ShadowLooper.idleMainLooper()

        assertEquals(View.LAYOUT_DIRECTION_RTL, avatar.layoutDirection)
        assertEquals("The app's own screen stays LTR", View.LAYOUT_DIRECTION_LTR, activity.window.decorView.layoutDirection)
    }

    @Test
    fun avatarOnItsOwn_underAuto_followsTheApp() = withActivity { activity ->
        val avatar = CometChatAvatar(activity)
        activity.setContentView(FrameLayout(activity).apply { addView(avatar) })
        ShadowLooper.idleMainLooper()

        assertEquals(View.LAYOUT_DIRECTION_LTR, avatar.layoutDirection)
    }

    @Test
    fun avatarInsideAComponentSetToLtr_followsTheComponent_notGlobalRtl() = withActivity { activity ->
        CometChatUIKit.setLayoutDirection(RTL)
        val component = KitComponent(activity)
        val avatar = CometChatAvatar(activity)
        component.addView(avatar)
        component.delegate.set(LTR)
        activity.setContentView(component)
        ShadowLooper.idleMainLooper()

        assertEquals(View.LAYOUT_DIRECTION_LTR, component.layoutDirection)
        assertEquals(View.LAYOUT_DIRECTION_LTR, avatar.layoutDirection)
    }

    @Test
    fun confirmDialogOnItsOwn_followsGlobalRtl() = withActivity { activity ->
        CometChatUIKit.setLayoutDirection(RTL)
        val dialog = CometChatConfirmDialog(activity)

        assertEquals(View.LAYOUT_DIRECTION_RTL, dialog.window!!.decorView.layoutDirection)
    }

    @Test
    fun dialogOpenedFromAnAppView_followsGlobalRtl() = withActivity { activity ->
        CometChatUIKit.setLayoutDirection(RTL)
        val appView = View(activity)
        activity.setContentView(appView)
        ShadowLooper.idleMainLooper()
        val dialog = CometChatConfirmDialog(activity).apply { copyLayoutDirectionFrom(appView) }

        assertEquals(View.LAYOUT_DIRECTION_RTL, dialog.window!!.decorView.layoutDirection)
    }

    @Test
    fun dialogOpenedFromAComponentSetToLtr_followsTheComponent() = withActivity { activity ->
        CometChatUIKit.setLayoutDirection(RTL)
        val component = KitComponent(activity)
        component.delegate.set(LTR)
        activity.setContentView(component)
        ShadowLooper.idleMainLooper()
        val dialog = CometChatConfirmDialog(activity).apply { copyLayoutDirectionFrom(component) }

        assertEquals(View.LAYOUT_DIRECTION_LTR, dialog.window!!.decorView.layoutDirection)
    }
}
