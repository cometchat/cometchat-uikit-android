package com.cometchat.uikit.compose.presentation.shared.messagebubble.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.presentation.messagecomposer.ui.CometChatMessageComposer
import com.cometchat.uikit.compose.presentation.shared.messagebubble.aiassistantbubble.CustomInlineCodeSpan
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.data.datasource.MessageComposerDataSource
import com.cometchat.uikit.core.data.repository.MessageComposerRepositoryImpl
import com.cometchat.uikit.core.domain.usecase.EditMessageUseCase
import com.cometchat.uikit.core.domain.usecase.SendCustomMessageUseCase
import com.cometchat.uikit.core.domain.usecase.SendMediaMessageUseCase
import com.cometchat.uikit.core.domain.usecase.SendTextMessageUseCase
import com.cometchat.uikit.core.formatter.RichTextFormat
import com.cometchat.uikit.core.viewmodel.CometChatMessageComposerViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.mock
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * ENG-57187: code always reads left to right. Code blocks are LTR and start at the left edge in
 * an RTL chat and composer, and inline code sits in a left-to-right isolate so it doesn't reorder
 * the Arabic sentence around it.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class CodeAlwaysLtrTest {

    private val composeRule = createComposeRule()

    /** CometChat statics stay mocked until the composer is disposed, which happens in [composeRule]. */
    private val cometChatStatics = object : ExternalResource() {
        lateinit var mock: MockedStatic<CometChat>
        override fun before() {
            mock = Mockito.mockStatic(CometChat::class.java)
            val me = mock<User>()
            Mockito.`when`(me.uid).thenReturn("me")
            mock.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(me)
        }
        override fun after() = mock.close()
    }

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(cometChatStatics).around(composeRule)

    private fun SemanticsNodeInteraction.textLayout(): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        val action = fetchSemanticsNode().config.getOrNull(SemanticsActions.GetTextLayoutResult)
            ?: error("node has no text layout")
        action.action?.invoke(results)
        return results.single()
    }

    // ── inline code isolate ─────────────────────────────────────────────────

    @Test
    fun isolateInlineCode_wrapsEachCodeRun_andKeepsItsAnnotationOnTheCode() {
        val styled = buildSegmentText("شغّل `npm run build` ثم `git push`", null, "", Color.Black, Color.Blue)
        val isolated = isolateInlineCode(styled)
        val lri = LEFT_TO_RIGHT_ISOLATE
        val pdi = POP_DIRECTIONAL_ISOLATE
        assertEquals("شغّل ${lri}npm run build$pdi ثم ${lri}git push$pdi", isolated.text)
        val code = isolated.getStringAnnotations("INLINE_CODE", 0, isolated.length)
            .map { isolated.text.substring(it.start, it.end) }
        assertEquals(listOf("npm run build", "git push"), code)
    }

    @Test
    fun isolateInlineCode_leavesTextWithoutCodeAlone() {
        val styled = buildSegmentText("مرحبا **بالعالم**", null, "", Color.Black, Color.Blue)
        assertSame(styled, isolateInlineCode(styled))
        assertEquals(AnnotatedString("x").text, isolateInlineCode(AnnotatedString("x")).text)
    }

    @Test
    fun textBubble_inAnRtlChat_rendersInlineCodeInAnIsolate() {
        composeRule.setContent {
            CometChatTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    MarkdownSegments(
                        sourceText = "شغّل `npm run build` الآن",
                        formattedText = null,
                        textStyle = CometChatTheme.typography.bodyRegular,
                        textColor = Color.Black,
                        linkColor = Color.Blue,
                        isOutgoing = false
                    )
                }
            }
        }
        composeRule.onNodeWithText("شغّل ${LEFT_TO_RIGHT_ISOLATE}npm run build$POP_DIRECTIONAL_ISOLATE الآن")
            .assertExists()
    }

    // ── code block in a bubble ──────────────────────────────────────────────

    @Test
    fun codeBlock_inAnRtlChat_startsAtTheLeftAndReadsLeftToRight() {
        composeRule.setContent {
            CometChatTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.width(300.dp)) {
                        CodeBlockBubble(code = "\"مرحبا\"\n}", language = "kotlin", isOutgoing = false)
                    }
                }
            }
        }
        val label = composeRule.onNodeWithText("kotlin")
        assertTrue("label at ${label.getBoundsInRoot().left}", label.getBoundsInRoot().left < 150.dp)
        val code = composeRule.onNodeWithText("\"مرحبا\"\n}")
        assertTrue("code at ${code.getBoundsInRoot().left}", code.getBoundsInRoot().left < 150.dp)
        val layout = code.textLayout()
        // The line that starts in Arabic and the line with no strong letter both read LTR.
        assertEquals(ResolvedTextDirection.Ltr, layout.getParagraphDirection(0))
        assertEquals(ResolvedTextDirection.Ltr, layout.getParagraphDirection(layout.getLineStart(1)))
        assertEquals(0f, layout.getLineLeft(1), 0.5f)
    }

    // ── code block in the composer ──────────────────────────────────────────

    @Test
    fun composerCodeBlock_inAnRtlComposer_isFullWidthAndReadsLeftToRight() {
        run {
            val repository = MessageComposerRepositoryImpl(mock<MessageComposerDataSource>())
            val viewModel = CometChatMessageComposerViewModel(
                sendTextMessageUseCase = SendTextMessageUseCase(repository),
                sendMediaMessageUseCase = SendMediaMessageUseCase(repository),
                sendCustomMessageUseCase = SendCustomMessageUseCase(repository),
                editMessageUseCase = EditMessageUseCase(repository),
                enableListeners = false
            )
            val user = User().apply { uid = "u1"; name = "Alice" }
            viewModel.setUser(user)
            composeRule.setContent {
                CometChatTheme {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Box(Modifier.width(360.dp)) {
                            CometChatMessageComposer(
                                user = user,
                                viewModel = viewModel,
                                enableRichTextFormatting = true,
                                enabledFormats = setOf(RichTextFormat.CODE_BLOCK)
                            )
                        }
                    }
                }
            }
            composeRule.onNode(hasContentDescription("Code Block")).performClick()
            composeRule.waitForIdle()

            // The placeholder comes from a string resource and sits in the LTR code field.
            val codeField = composeRule.onNode(
                hasSetTextAction() and hasAnyDescendant(hasText("Code Block")),
                useUnmergedTree = true
            )
            codeField.performTextInput("}")
            composeRule.waitForIdle()

            val field = composeRule.onNode(hasSetTextAction() and hasText("}"))
            val layout = field.textLayout()
            assertEquals(ResolvedTextDirection.Ltr, layout.getParagraphDirection(0))
            assertEquals(0f, layout.getLineLeft(0), 0.5f)
            // Full width: the text spans the whole field (inside its padding), not just "}".
            val bounds = field.getBoundsInRoot()
            val fieldWidthPx = with(composeRule.density) { (bounds.right - bounds.left).toPx() }
            assertTrue("field ${fieldWidthPx}px", fieldWidthPx > 50f)
            assertEquals(fieldWidthPx, layout.size.width.toFloat(), 2f)
        }
    }

    // ── AI assistant inline code span ───────────────────────────────────────

    @Test
    fun aiAssistantInlineCode_drawsAsALeftToRightParagraph() {
        val drawn = mutableListOf<String>()
        val canvas = object : Canvas(Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888)) {
            override fun drawText(text: CharSequence, start: Int, end: Int, x: Float, y: Float, paint: Paint) {
                drawn += text.subSequence(start, end).toString()
            }

            override fun drawText(text: String, start: Int, end: Int, x: Float, y: Float, paint: Paint) {
                drawn += text.substring(start, end)
            }
        }
        CustomInlineCodeSpan(14, 0, 0, 4f).draw(canvas, "قبل مرحبا() بعد", 4, 11, 0f, 0, 10, 12, Paint())
        assertEquals(listOf("‎مرحبا()"), drawn)
    }
}
