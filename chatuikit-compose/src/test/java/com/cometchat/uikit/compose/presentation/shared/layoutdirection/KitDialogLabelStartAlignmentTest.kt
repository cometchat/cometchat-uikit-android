package com.cometchat.uikit.compose.presentation.shared.layoutdirection

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.compose.presentation.shared.aiconversationsummary.CometChatAIConversationSummaryView
import com.cometchat.uikit.compose.presentation.shared.aismartreplies.CometChatAISmartRepliesView
import com.cometchat.uikit.compose.presentation.shared.erroralert.CometChatErrorAlert
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.compose.theme.lightColorScheme
import com.cometchat.uikit.core.CometChatLayoutDirection
import com.cometchat.uikit.core.state.ConversationSummaryUIState
import com.cometchat.uikit.core.state.SmartRepliesUIState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * ENG-57197 (option A, part 3), Compose side: labels the kit draws in panels and alerts sit
 * at the component's start whatever their language, also when they wrap. Kit text styles read
 * in their own language (`TextDirection.Content`), so a plain `TextAlign.Start` put an English
 * label on the left of an RTL panel; [layoutStartTextAlign] puts it on the right.
 *
 * Each check reads the label's own text layout: in RTL every line ends at the right edge of the
 * label's box, in LTR every line starts at its left edge. Each box is wider than its text, so
 * the check can't pass by accident. The flag dialog is in [KitFlagDialogDescriptionAlignmentTest].
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class KitDialogLabelStartAlignmentTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun SemanticsNodeInteraction.textLayout(): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        val action = fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action
        assertTrue("text layout available", action?.invoke(results) == true)
        return results.single()
    }

    /** Asserts every line of [text] sits at the start of its box for [direction]. */
    private fun assertLinesAtStart(text: String, direction: CometChatLayoutDirection, minLines: Int = 1) {
        val layout = composeRule.onNodeWithText(text, useUnmergedTree = true).textLayout()
        val width = layout.size.width.toFloat()
        assertTrue("'$text' should have at least $minLines line(s), has ${layout.lineCount}", layout.lineCount >= minLines)
        if (minLines == 1) {
            val textWidth = layout.getLineRight(0) - layout.getLineLeft(0)
            assertTrue("'$text' box ($width) must be wider than its text ($textWidth)", width > textWidth + 50f)
        }
        for (line in 0 until layout.lineCount) {
            if (direction == CometChatLayoutDirection.RTL) {
                assertEquals("RTL: '$text' line $line ends at the box's right edge", width, layout.getLineRight(line), 1.5f)
            } else {
                assertEquals("LTR: '$text' line $line starts at the box's left edge", 0f, layout.getLineLeft(line), 1.5f)
            }
        }
    }

    private fun setThemed(content: @androidx.compose.runtime.Composable () -> Unit) =
        composeRule.setContent { CometChatTheme(colorScheme = lightColorScheme()) { content() } }

    // ── error alert ─────────────────────────────────────────────────────────

    private fun errorAlert(direction: CometChatLayoutDirection, message: String) {
        setThemed {
            CometChatDirectionRoot(direction) {
                CometChatErrorAlert(message = message, onDismiss = {}, displayDurationMillis = 60_000L)
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun errorAlert_englishMessage_sitsAtTheStart_inRtl() {
        errorAlert(CometChatLayoutDirection.RTL, "Couldn't send.")
        assertLinesAtStart("Couldn't send.", CometChatLayoutDirection.RTL)
    }

    @Test
    fun errorAlert_englishMessage_sitsAtTheStart_inLtr() {
        errorAlert(CometChatLayoutDirection.LTR, "Couldn't send.")
        assertLinesAtStart("Couldn't send.", CometChatLayoutDirection.LTR)
    }

    @Test
    fun errorAlert_arabicMessage_sitsAtTheStart_inRtl() {
        errorAlert(CometChatLayoutDirection.RTL, "تعذّر الإرسال.")
        assertLinesAtStart("تعذّر الإرسال.", CometChatLayoutDirection.RTL)
    }

    // ── AI conversation summary title ───────────────────────────────────────

    private fun summary(direction: CometChatLayoutDirection, title: String) {
        setThemed {
            CometChatAIConversationSummaryView(
                layoutDirection = direction,
                uiState = ConversationSummaryUIState.Loaded("A short summary."),
                title = title,
            )
        }
        composeRule.waitForIdle()
    }

    @Test
    fun summaryTitle_english_sitsAtTheStart_inRtl() {
        summary(CometChatLayoutDirection.RTL, "Summary")
        assertLinesAtStart("Summary", CometChatLayoutDirection.RTL)
    }

    @Test
    fun summaryTitle_english_sitsAtTheStart_inLtr() {
        summary(CometChatLayoutDirection.LTR, "Summary")
        assertLinesAtStart("Summary", CometChatLayoutDirection.LTR)
    }

    @Test
    fun summaryTitle_arabic_sitsAtTheStart_inRtl() {
        summary(CometChatLayoutDirection.RTL, "ملخص المحادثة")
        assertLinesAtStart("ملخص المحادثة", CometChatLayoutDirection.RTL)
    }

    // ── AI smart replies title ──────────────────────────────────────────────

    private fun smartReplies(direction: CometChatLayoutDirection, title: String) {
        setThemed {
            CometChatAISmartRepliesView(
                layoutDirection = direction,
                uiState = SmartRepliesUIState.Loaded(listOf("Sure!", "Thanks!")),
                title = title,
            )
        }
        composeRule.waitForIdle()
    }

    @Test
    fun smartRepliesTitle_english_sitsAtTheStart_inRtl() {
        smartReplies(CometChatLayoutDirection.RTL, "Suggest a reply")
        assertLinesAtStart("Suggest a reply", CometChatLayoutDirection.RTL)
    }

    @Test
    fun smartRepliesTitle_english_sitsAtTheStart_inLtr() {
        smartReplies(CometChatLayoutDirection.LTR, "Suggest a reply")
        assertLinesAtStart("Suggest a reply", CometChatLayoutDirection.LTR)
    }

    @Test
    fun smartRepliesTitle_arabic_sitsAtTheStart_inRtl() {
        smartReplies(CometChatLayoutDirection.RTL, "اقترح ردًا")
        assertLinesAtStart("اقترح ردًا", CometChatLayoutDirection.RTL)
    }
}
