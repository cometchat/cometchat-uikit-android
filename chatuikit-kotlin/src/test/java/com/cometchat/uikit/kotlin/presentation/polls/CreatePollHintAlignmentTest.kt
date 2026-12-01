package com.cometchat.uikit.kotlin.presentation.polls

import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.polls.ui.CometChatCreatePoll
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-57465: in an RTL Create Poll screen the "Ask question" and "Add" hints sit at the field's
 * start (the right), next to where the cursor is; typed text goes back to following its language.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class CreatePollHintAlignmentTest {

    private fun inRtl(check: (CometChatCreatePoll) -> Unit) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val host = FrameLayout(activity).apply { layoutDirection = View.LAYOUT_DIRECTION_RTL }
            val poll = CometChatCreatePoll(activity)
            host.addView(poll)
            activity.setContentView(host)
            ShadowLooper.idleMainLooper()
            check(poll)
        }
        scenario.close()
    }

    @Test
    fun emptyQuestion_hintAtTheFieldStart_thenTextFollowsItsLanguage() = inRtl { poll ->
        val question = poll.findViewById<EditText>(R.id.etQuestion)
        assertEquals(View.TEXT_ALIGNMENT_VIEW_START, question.textAlignment)
        question.setText("Lunch?")
        assertEquals(View.TEXT_ALIGNMENT_GRAVITY, question.textAlignment)
        question.setText("")
        assertEquals(View.TEXT_ALIGNMENT_VIEW_START, question.textAlignment)
    }

    @Test
    fun emptyOptions_hintAtTheFieldStart() = inRtl { poll ->
        val options = mutableListOf<EditText>()
        fun walk(v: View) {
            if (v is EditText && v.id == R.id.et_option) options += v
            if (v is android.view.ViewGroup) (0 until v.childCount).forEach { walk(v.getChildAt(it)) }
        }
        poll.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(2160, View.MeasureSpec.EXACTLY)
        )
        poll.layout(0, 0, 1080, 2160)
        ShadowLooper.idleMainLooper()
        walk(poll)
        assert(options.isNotEmpty()) { "Create Poll should show option fields" }
        options.forEach { assertEquals(View.TEXT_ALIGNMENT_VIEW_START, it.textAlignment) }
    }
}
