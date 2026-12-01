package com.cometchat.uikit.compose.presentation.shared.layoutdirection

import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.models.FlagReason
import com.cometchat.uikit.compose.presentation.report.CometChatFlagMessageDialog
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.compose.theme.lightColorScheme
import com.cometchat.uikit.core.CometChatLayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-57197 (option A, part 3), Compose flag message dialog: every line of the description sits
 * at the dialog's start whatever its language, also when it wraps. Before the fix the description
 * box sat at the start but its lines followed the text's own direction, so a wrapped English
 * description in RTL had its shorter last line on the left.
 *
 * The Compose test rule never sees the dialog window go idle under Robolectric, so this drives the
 * dialog like `CometChatFlagMessageDialogScreenshotTest` does and reads the text layout from the
 * dialog's own semantics tree.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class KitFlagDialogDescriptionAlignmentTest {

    @Before
    fun resetDialogs() = ShadowDialog.reset()

    private val longEnglish =
        "Why are you reporting this message? Pick a reason so our moderators can review it quickly."
    private val longArabic =
        "لماذا تبلغ عن هذه الرسالة؟ اختر سببًا حتى يتمكن المشرفون من مراجعتها بسرعة وبشكل دقيق."

    private fun reason(): FlagReason = mock<FlagReason>().also {
        whenever(it.id).thenReturn("spam")
        whenever(it.name).thenReturn("Spam")
    }

    private fun findRoot(view: View): RootForTest? {
        if (view is RootForTest) return view
        if (view is ViewGroup) for (i in 0 until view.childCount) findRoot(view.getChildAt(i))?.let { return it }
        return null
    }

    private fun SemanticsNode.find(text: String): SemanticsNode? {
        val texts = config.getOrNull(SemanticsProperties.Text)
        if (texts != null && texts.any { it.text == text }) return this
        return children.firstNotNullOfOrNull { it.find(text) }
    }

    /** Opens the dialog in [direction] and returns the description's text layout. */
    private fun descriptionLayout(direction: CometChatLayoutDirection, description: String): TextLayoutResult {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        var result: TextLayoutResult? = null
        scenario.onActivity { activity ->
            activity.setContent {
                CometChatTheme(colorScheme = lightColorScheme()) {
                    CometChatFlagMessageDialog(
                        flagReasons = listOf(reason()),
                        description = description,
                        layoutDirection = direction,
                        onReportClick = {},
                        onCancelClick = {},
                    )
                }
            }
        }
        ShadowLooper.idleMainLooper()
        scenario.onActivity {
            val dialog = ShadowDialog.getLatestDialog()
            assertNotNull("flag dialog shown", dialog)
            val root = findRoot(dialog.window!!.decorView)
            assertNotNull("dialog has a Compose root", root)
            val node = root!!.semanticsOwner.unmergedRootSemanticsNode.find(description)
            assertNotNull("description node found", node)
            val results = mutableListOf<TextLayoutResult>()
            node!!.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results)
            result = results.single()
        }
        // Don't close the scenario: dismissing the dialog hangs the looper (see the screenshot test).
        return result!!
    }

    private fun assertEveryLineAtStart(layout: TextLayoutResult, direction: CometChatLayoutDirection) {
        val width = layout.size.width.toFloat()
        assertTrue("description should wrap, has ${layout.lineCount} line(s)", layout.lineCount >= 2)
        val last = layout.lineCount - 1
        assertTrue(
            "last line must be shorter than the box so the check means something",
            layout.getLineRight(last) - layout.getLineLeft(last) < width - 50f,
        )
        for (line in 0 until layout.lineCount) {
            if (direction == CometChatLayoutDirection.RTL) {
                assertEquals("RTL: line $line ends at the box's right edge", width, layout.getLineRight(line), 1.5f)
            } else {
                assertEquals("LTR: line $line starts at the box's left edge", 0f, layout.getLineLeft(line), 1.5f)
            }
        }
    }

    @Test
    fun wrappedEnglishDescription_everyLineAtTheStart_inRtl() =
        assertEveryLineAtStart(descriptionLayout(CometChatLayoutDirection.RTL, longEnglish), CometChatLayoutDirection.RTL)

    @Test
    fun wrappedEnglishDescription_everyLineAtTheStart_inLtr() =
        assertEveryLineAtStart(descriptionLayout(CometChatLayoutDirection.LTR, longEnglish), CometChatLayoutDirection.LTR)

    @Test
    fun wrappedArabicDescription_everyLineAtTheStart_inRtl() =
        assertEveryLineAtStart(descriptionLayout(CometChatLayoutDirection.RTL, longArabic), CometChatLayoutDirection.RTL)
}
