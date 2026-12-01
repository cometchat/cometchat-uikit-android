package com.cometchat.uikit.kotlin.presentation.groupmembers.scopechange

import com.cometchat.uikit.kotlin.shared.layoutdirection.resetKitLocaleCache
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.GroupMember
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.utils.RoborazziConfig
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestName
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-57439: the Change Role (scope change) sheet puts each role's radio button at the row's
 * start with its label after it, so in RTL the radio is on the right and the label to its left.
 * Light/dark × English (LTR, RTL) / Arabic kit strings (`ar`, RTL).
 *
 * Run:
 *   ./gradlew :chatuikit-kotlin:recordRoborazziDebug --tests "*.CometChatScopeChangeScreenshotTest"
 *   ./gradlew :chatuikit-kotlin:verifyRoborazziDebug --tests "*.CometChatScopeChangeScreenshotTest"
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class CometChatScopeChangeScreenshotTest {

    // The Arabic variants must not leave the kit's cached locale behind for later tests (ENG-57197).
    @org.junit.Before
    @org.junit.After
    fun resetLocaleCache() = resetKitLocaleCache()

    @get:Rule
    val testName = TestName()

    private fun capture(rtl: Boolean) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val host = FrameLayout(activity)
            activity.setContentView(host)
            // The root has to be attached before the direction is set; the ldrtl
            // qualifier does nothing here. See RtlLayoutDirectionHarnessTest.
            if (rtl) host.layoutDirection = View.LAYOUT_DIRECTION_RTL
            val sheet = CometChatScopeChange(activity).apply {
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
            host.addView(sheet)
            val group = mock<Group>().also { whenever(it.scope).thenReturn(CometChatConstants.SCOPE_ADMIN) }
            val member = mock<GroupMember>().also { whenever(it.scope).thenReturn(CometChatConstants.SCOPE_PARTICIPANT) }
            sheet.setRoleData(group, member)
            repeat(2) {
                ShadowLooper.idleMainLooper()
                host.measure(
                    View.MeasureSpec.makeMeasureSpec(1200, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                )
                host.layout(0, 0, 1200, host.measuredHeight)
            }
            // A screenshot of an empty sheet would still pass, so require the three role rows.
            assertEquals(
                "the sheet should list 3 roles",
                3,
                sheet.findViewById<RecyclerView>(R.id.recyclerView).childCount
            )

            val bitmap = Bitmap.createBitmap(host.width, host.height, Bitmap.Config.ARGB_8888)
            host.draw(Canvas(bitmap))
            bitmap.captureRoboImage(
                filePath = "../screenshot-gallery/kotlin/groupmembers/" +
                    "${javaClass.name}.${testName.methodName}.png",
                roborazziOptions = RoborazziConfig.options(),
            )
        }
        scenario.close()
    }

    @Test fun scopeChange() = capture(rtl = false)

    @Config(qualifiers = "w400dp-h800dp-night-xxhdpi")
    @Test fun scopeChange_dark() = capture(rtl = false)

    @Test fun scopeChange_rtl() = capture(rtl = true)

    @Config(qualifiers = "w400dp-h800dp-night-xxhdpi")
    @Test fun scopeChange_rtl_dark() = capture(rtl = true)

    @Config(qualifiers = "ar-w400dp-h800dp-xxhdpi")
    @Test fun scopeChange_rtl_arabic() = capture(rtl = true)

    @Config(qualifiers = "ar-w400dp-h800dp-night-xxhdpi")
    @Test fun scopeChange_rtl_arabic_dark() = capture(rtl = true)
}
