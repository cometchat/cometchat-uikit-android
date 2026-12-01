package com.cometchat.uikit.compose.presentation.shared.layoutdirection

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.presentation.emojikeyboard.model.Emoji
import com.cometchat.uikit.compose.presentation.emojikeyboard.model.EmojiCategory
import com.cometchat.uikit.compose.presentation.emojikeyboard.style.CometChatEmojiKeyboardStyle
import com.cometchat.uikit.compose.presentation.emojikeyboard.ui.EmojiCategorySection
import com.cometchat.uikit.compose.presentation.search.ui.SearchMessageItem
import com.cometchat.uikit.compose.presentation.shared.messagepreview.CometChatMessagePreview
import com.cometchat.uikit.compose.shared.views.popupmenu.CometChatPopupMenuStyle
import com.cometchat.uikit.compose.shared.views.popupmenu.MenuItem
import com.cometchat.uikit.compose.shared.views.popupmenu.PopupMenuItem
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.compose.theme.lightColorScheme
import com.cometchat.uikit.core.CometChatLayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * ENG-57196 (option A, part 2), Compose side: text the kit draws in menus, search results, the
 * emoji keyboard and the message preview sits at the component's start whatever its language,
 * also when it wraps. Kit text styles read in their own language (`TextDirection.Content`), so a
 * plain `TextAlign.Start` in a full-width box put an English label on the left of an RTL menu;
 * [layoutStartTextAlign] puts it on the right.
 *
 * Text-layout checks read the label's own layout: in RTL every line ends at the right edge of
 * its box, in LTR every line starts at the left edge. Single-line boxes are wider than their
 * text, so the check can't pass by accident.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class KitMenuPreviewLabelStartAlignmentTest {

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
        val layout = composeRule.onNodeWithText(text, substring = true, useUnmergedTree = true).textLayout()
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

    private fun setDirected(direction: CometChatLayoutDirection, content: @Composable () -> Unit) {
        composeRule.setContent {
            CometChatTheme(colorScheme = lightColorScheme()) {
                CometChatDirectionRoot(direction) {
                    Box(Modifier.fillMaxWidth().testTag(ROOT)) { content() }
                }
            }
        }
        composeRule.waitForIdle()
    }

    private fun sender() = User().apply {
        uid = "user-1"
        name = "John Doe"
    }

    private fun textMessage(text: String) = TextMessage("user-2", text, CometChatConstants.RECEIVER_TYPE_USER).apply {
        id = 42
        sender = sender()
        sentAt = 1_700_000_000L
    }

    // ── popup menu item ─────────────────────────────────────────────────────

    private fun menuItem(direction: CometChatLayoutDirection, name: String) = setDirected(direction) {
        PopupMenuItem(item = MenuItem(id = "reply", name = name), style = CometChatPopupMenuStyle.default(), onClick = {})
    }

    @Test
    fun menuItem_english_sitsAtTheStart_inRtl() {
        menuItem(CometChatLayoutDirection.RTL, "Reply")
        assertLinesAtStart("Reply", CometChatLayoutDirection.RTL)
    }

    @Test
    fun menuItem_english_sitsAtTheStart_inLtr() {
        menuItem(CometChatLayoutDirection.LTR, "Reply")
        assertLinesAtStart("Reply", CometChatLayoutDirection.LTR)
    }

    @Test
    fun menuItem_arabic_sitsAtTheStart_inRtl() {
        menuItem(CometChatLayoutDirection.RTL, "رد")
        assertLinesAtStart("رد", CometChatLayoutDirection.RTL)
    }

    // ── message preview (quoted reply) ──────────────────────────────────────

    private fun preview(direction: CometChatLayoutDirection, text: String) = setDirected(direction) {
        CometChatMessagePreview(message = textMessage(text), layoutDirection = direction, showCloseIcon = false)
    }

    @Test
    fun messagePreview_englishTitleAndSubtitle_sitAtTheStart_inRtl() {
        preview(CometChatLayoutDirection.RTL, "Hey there")
        assertLinesAtStart("John Doe", CometChatLayoutDirection.RTL)
        assertLinesAtStart("Hey there", CometChatLayoutDirection.RTL)
    }

    @Test
    fun messagePreview_englishTitleAndSubtitle_sitAtTheStart_inLtr() {
        preview(CometChatLayoutDirection.LTR, "Hey there")
        assertLinesAtStart("John Doe", CometChatLayoutDirection.LTR)
        assertLinesAtStart("Hey there", CometChatLayoutDirection.LTR)
    }

    @Test
    fun messagePreview_arabicSubtitle_sitsAtTheStart_inRtl() {
        preview(CometChatLayoutDirection.RTL, "مرحبا")
        assertLinesAtStart("مرحبا", CometChatLayoutDirection.RTL)
    }

    // ── search message result: wrapped subtitle ─────────────────────────────

    private val longEnglish = "Can we move the design review to Thursday afternoon so the whole team can join?"

    private fun searchItem(direction: CometChatLayoutDirection, text: String) = setDirected(direction) {
        SearchMessageItem(message = textMessage(text), onClick = {}, uid = "user-1")
    }

    @Test
    fun searchResult_wrappedEnglishSubtitle_everyLineAtTheStart_inRtl() {
        searchItem(CometChatLayoutDirection.RTL, longEnglish)
        assertLinesAtStart(longEnglish, CometChatLayoutDirection.RTL, minLines = 2)
    }

    @Test
    fun searchResult_wrappedEnglishSubtitle_everyLineAtTheStart_inLtr() {
        searchItem(CometChatLayoutDirection.LTR, longEnglish)
        assertLinesAtStart(longEnglish, CometChatLayoutDirection.LTR, minLines = 2)
    }

    // ── emoji keyboard category title ───────────────────────────────────────

    private fun emojiSection(direction: CometChatLayoutDirection, name: String) = setDirected(direction) {
        EmojiCategorySection(
            category = EmojiCategory(id = "people", name = name, emojis = listOf(Emoji("😀"))),
            style = CometChatEmojiKeyboardStyle.default(),
            onClick = null,
            onLongClick = null,
        )
    }

    /** The title is wrap-width, so check where its box sits in the section instead. */
    private fun assertTitleBoxAtStart(name: String, direction: CometChatLayoutDirection) {
        val root = composeRule.onNodeWithTag(ROOT).fetchSemanticsNode().boundsInRoot
        val title = composeRule.onNodeWithText(name, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue("title is narrower than the section", title.width < root.width / 2)
        val padding = 12f * composeRule.activity.resources.displayMetrics.density
        if (direction == CometChatLayoutDirection.RTL) {
            assertEquals("RTL: '$name' ends at the section's right padding", root.right - padding, title.right, 2f)
        } else {
            assertEquals("LTR: '$name' starts at the section's left padding", root.left + padding, title.left, 2f)
        }
    }

    @Test
    fun emojiCategoryTitle_english_sitsAtTheStart_inRtl() {
        emojiSection(CometChatLayoutDirection.RTL, "Smileys")
        assertTitleBoxAtStart("Smileys", CometChatLayoutDirection.RTL)
    }

    @Test
    fun emojiCategoryTitle_english_sitsAtTheStart_inLtr() {
        emojiSection(CometChatLayoutDirection.LTR, "Smileys")
        assertTitleBoxAtStart("Smileys", CometChatLayoutDirection.LTR)
    }

    private companion object {
        const val ROOT = "root"
    }
}
