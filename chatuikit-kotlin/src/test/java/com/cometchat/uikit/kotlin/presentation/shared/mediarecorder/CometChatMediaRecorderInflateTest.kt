package com.cometchat.uikit.kotlin.presentation.shared.mediarecorder

import android.view.View
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.kotlin.R
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-57338: the recorder's layout has a `<merge>` root, so its binding's root is the recorder
 * itself. Adding it again made the recorder its own child, and resolving the layout direction
 * then recursed until a StackOverflowError.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class CometChatMediaRecorderInflateTest {

    private fun attach(direction: Int) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val container = FrameLayout(activity)
            activity.setContentView(container)
            container.layoutDirection = direction
            val recorder = CometChatMediaRecorder(activity)
            container.addView(recorder)
            assertTrue("the recorder has its layout's children", recorder.childCount > 0)
            for (i in 0 until recorder.childCount) assertNotSame(recorder, recorder.getChildAt(i))
        }
        ShadowLooper.idleMainLooper()
        scenario.close()
    }

    @Test fun attachesInRtl_withoutBecomingItsOwnChild() = attach(View.LAYOUT_DIRECTION_RTL)

    @Test fun attachesInLtr_withoutBecomingItsOwnChild() = attach(View.LAYOUT_DIRECTION_LTR)
}
