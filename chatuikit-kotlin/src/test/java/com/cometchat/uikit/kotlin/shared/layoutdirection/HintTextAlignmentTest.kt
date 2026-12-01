package com.cometchat.uikit.kotlin.shared.layoutdirection

import android.view.View
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.shared.searchbox.CometChatSearchBox
import com.cometchat.uikit.kotlin.shared.views.cometchatedittext.CometChatEditText
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-57323 audit, Hritika 17 Nov: an empty field's hint aligns to the field's start, so an
 * English hint in an RTL screen sits on the right, as in Compose and the storybook, and keeps
 * its own reading order. Typed text goes back to gravity alignment, so English typing still
 * starts at the left.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class HintTextAlignmentTest {

    /** Adds [create]'s view to an attached container in [direction], then hands it to [check]. */
    private fun <V : View> attached(direction: Int, create: (ComponentActivity) -> V, check: (V) -> Unit) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        var view: V? = null
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val container = FrameLayout(activity)
            activity.setContentView(container)
            container.layoutDirection = direction
            view = create(activity).also { container.addView(it) }
        }
        ShadowLooper.idleMainLooper()
        scenario.onActivity { check(view!!) }
        scenario.close()
    }

    private fun composerInput(activity: ComponentActivity) =
        CometChatEditText(activity).apply { hint = "Type a message..." }

    @Test
    fun composerInput_empty_alignsHintToTheStart() =
        attached(View.LAYOUT_DIRECTION_RTL, ::composerInput) { input ->
            assertEquals(View.TEXT_ALIGNMENT_VIEW_START, input.textAlignment)
        }

    @Test
    fun composerInput_withText_followsItsOwnLanguage_andHintAlignmentComesBackWhenCleared() =
        attached(View.LAYOUT_DIRECTION_RTL, ::composerInput) { input ->
            input.setText("Hello")
            assertEquals(View.TEXT_ALIGNMENT_GRAVITY, input.textAlignment)
            input.setText("")
            assertEquals(View.TEXT_ALIGNMENT_VIEW_START, input.textAlignment)
        }

    @Test
    fun searchBox_empty_alignsHintToTheStart_andTypedTextFollowsItsOwnLanguage() =
        attached(View.LAYOUT_DIRECTION_RTL, { CometChatSearchBox(it) }) { box ->
            assertEquals(View.TEXT_ALIGNMENT_VIEW_START, box.binding.etSearch.textAlignment)
            box.setSearchInputText("George")
            assertEquals(View.TEXT_ALIGNMENT_GRAVITY, box.binding.etSearch.textAlignment)
        }
}
