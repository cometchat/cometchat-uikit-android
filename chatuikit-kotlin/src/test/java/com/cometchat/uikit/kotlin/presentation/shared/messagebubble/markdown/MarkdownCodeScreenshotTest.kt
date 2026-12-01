package com.cometchat.uikit.kotlin.presentation.shared.messagebubble.markdown

import android.content.res.Configuration
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.utils.RoborazziConfig
import com.github.takahirom.roborazzi.RoborazziRule
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-57187: code in a bubble always reads left to right. Light/dark × English/Arabic, for a
 * fenced code block (one line starts in Arabic, one has no strong letter) and for inline code
 * inside a sentence. Rendered by [MarkdownViewRenderer], which the text bubble and captions share.
 *
 * Run:
 *   ./gradlew :chatuikit-kotlin:recordRoborazziDebug --tests "*.MarkdownCodeScreenshotTest"
 *   ./gradlew :chatuikit-kotlin:verifyRoborazziDebug --tests "*.MarkdownCodeScreenshotTest"
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class MarkdownCodeScreenshotTest {

    @get:Rule
    val roborazziRule = RoborazziRule(
        options = RoborazziRule.Options(
            outputDirectoryPath = "../screenshot-gallery/kotlin/markdown"
        )
    )

    private companion object {
        const val CANVAS_LIGHT = 0xFFEEEEEE.toInt()
        const val CANVAS_DARK = 0xFF121212.toInt()
        const val CODE_BLOCK_EN = "Run this:\n```kotlin\nval greeting = \"مرحبا\"\n\"مرحبا\".length\n}\n```\nthen reload."
        const val CODE_BLOCK_AR = "شغّل هذا:\n```kotlin\nval greeting = \"مرحبا\"\n\"مرحبا\".length\n}\n```\nثم أعد التحميل."
        const val INLINE_CODE_EN = "Run `npm run build` before you push."
        const val INLINE_CODE_AR = "شغّل `npm run build` قبل الدفع."
    }

    private fun capture(markdown: String, rtl: Boolean = false) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val isNight = (activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
            val content = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
            val container = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                setBackgroundColor(if (isNight) CANVAS_DARK else CANVAS_LIGHT)
                setPadding(48, 48, 48, 48)
                addView(content, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
            }
            activity.setContentView(container)
            // The root has to be attached before the direction is set.
            if (rtl) container.layoutDirection = View.LAYOUT_DIRECTION_RTL
            MarkdownViewRenderer.render(content, markdown)
            ShadowLooper.idleMainLooper()
            val widthSpec = View.MeasureSpec.makeMeasureSpec(1200, View.MeasureSpec.EXACTLY)
            val heightSpec = View.MeasureSpec.makeMeasureSpec(600, View.MeasureSpec.EXACTLY)
            container.measure(widthSpec, heightSpec)
            container.layout(0, 0, 1200, 600)
            container.captureRoboImage(roborazziOptions = RoborazziConfig.options())
        }
        scenario.close()
    }

    @Test fun codeBlock_light() = capture(CODE_BLOCK_EN)

    @Config(qualifiers = "w400dp-h800dp-night-xxhdpi")
    @Test fun codeBlock_dark() = capture(CODE_BLOCK_EN)

    @Test fun codeBlock_rtl_light() = capture(CODE_BLOCK_AR, rtl = true)

    @Config(qualifiers = "w400dp-h800dp-night-xxhdpi")
    @Test fun codeBlock_rtl_dark() = capture(CODE_BLOCK_AR, rtl = true)

    @Test fun inlineCode_light() = capture(INLINE_CODE_EN)

    @Config(qualifiers = "w400dp-h800dp-night-xxhdpi")
    @Test fun inlineCode_dark() = capture(INLINE_CODE_EN)

    @Test fun inlineCode_rtl_light() = capture(INLINE_CODE_AR, rtl = true)

    @Config(qualifiers = "w400dp-h800dp-night-xxhdpi")
    @Test fun inlineCode_rtl_dark() = capture(INLINE_CODE_AR, rtl = true)
}
