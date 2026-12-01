package com.cometchat.uikit.compose.presentation.shared.messagebubble.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.compose.theme.CometChatTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * ENG-58494 (QA RTL_029): a message with no letters ("123 + 456 = 579 !") reads left to right in an
 * RTL chat instead of taking the RTL layout and showing backwards. Text with a letter still follows
 * its first letter, and an explicit direction from the style is kept.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class LetterlessTextLtrTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun SemanticsNodeInteraction.textLayout(): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        val action = fetchSemanticsNode().config.getOrNull(SemanticsActions.GetTextLayoutResult)
            ?: error("node has no text layout")
        action.action?.invoke(results)
        return results.single()
    }

    private fun inRtl(content: @Composable () -> Unit) {
        composeRule.setContent {
            CometChatTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.width(300.dp)) { content() }
                }
            }
        }
    }

    private fun bubbleText(text: String) = inRtl {
        MarkdownSegments(
            sourceText = text,
            formattedText = null,
            textStyle = CometChatTheme.typography.bodyRegular,
            textColor = Color.Black,
            linkColor = Color.Blue,
            isOutgoing = false
        )
    }

    private fun directionOf(text: String): ResolvedTextDirection =
        composeRule.onNodeWithText(text).textLayout().getParagraphDirection(0)

    @Test
    fun digitsAndSymbolsOnly_inAnRtlChat_readLeftToRight() {
        bubbleText("123 + 456 = 579 !")
        assertEquals(ResolvedTextDirection.Ltr, directionOf("123 + 456 = 579 !"))
    }

    @Test
    fun arabicMessage_inAnRtlChat_staysRightToLeft() {
        bubbleText("مرحبا 123")
        assertEquals(ResolvedTextDirection.Rtl, directionOf("مرحبا 123"))
    }

    @Test
    fun englishMessage_inAnRtlChat_staysLeftToRight() {
        bubbleText("Hello 123")
        assertEquals(ResolvedTextDirection.Ltr, directionOf("Hello 123"))
    }

    @Test
    fun explicitDirectionInTheStyle_isKept() {
        inRtl {
            ClickableLinkText(
                text = AnnotatedString("123 + 456"),
                style = CometChatTheme.typography.bodyRegular.copy(textDirection = TextDirection.Rtl),
                onLinkClick = null
            )
        }
        assertEquals(ResolvedTextDirection.Rtl, directionOf("123 + 456"))
    }
}
