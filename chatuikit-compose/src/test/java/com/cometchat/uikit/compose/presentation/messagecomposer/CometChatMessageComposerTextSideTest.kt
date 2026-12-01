package com.cometchat.uikit.compose.presentation.messagecomposer

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.presentation.messagecomposer.ui.CometChatMessageComposer
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.CometChatLayoutDirection
import com.cometchat.uikit.core.data.datasource.MessageComposerDataSource
import com.cometchat.uikit.core.data.repository.MessageComposerRepositoryImpl
import com.cometchat.uikit.core.domain.usecase.EditMessageUseCase
import com.cometchat.uikit.core.domain.usecase.SendCustomMessageUseCase
import com.cometchat.uikit.core.domain.usecase.SendMediaMessageUseCase
import com.cometchat.uikit.core.domain.usecase.SendTextMessageUseCase
import com.cometchat.uikit.core.viewmodel.CometChatMessageComposerViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config

/**
 * Each line typed in the composer sits on its own language's side, whatever the
 * composer's direction: English lines on the left, Arabic lines on the right.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class CometChatMessageComposerTextSideTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var cometChatMock: MockedStatic<CometChat>

    @Before
    fun setUp() {
        cometChatMock = Mockito.mockStatic(CometChat::class.java)
        val loggedInUser = mock<User>()
        whenever(loggedInUser.uid).thenReturn("logged-in-user")
        cometChatMock.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(loggedInUser)
    }

    @After
    fun tearDown() {
        cometChatMock.close()
    }

    @Test
    fun mixedLanguageInputInRtl_spansTheFieldWidth_soEnglishLinesStartAtTheLeftEdge() {
        val layout = inputLayout("One\nواحد", CometChatLayoutDirection.RTL)

        assertEquals(ResolvedTextDirection.Ltr, layout.getParagraphDirection(0))
        assertEquals(ResolvedTextDirection.Rtl, layout.getParagraphDirection(layout.getLineStart(1)))
        // The text is laid out across the whole field, not in a block shrunk to the
        // longest line (which RTL then pushes to the right edge).
        assertEquals(fieldWidth.toFloat(), layout.size.width.toFloat(), 1f)
        assertEquals(0f, layout.getLineLeft(0), 1f)
        assertEquals(layout.size.width.toFloat(), layout.getLineRight(1), 1f)
    }

    @Test
    fun mixedLanguageInputInLtr_staysTheSame() {
        val layout = inputLayout("One\nواحد", CometChatLayoutDirection.LTR)

        assertEquals(fieldWidth.toFloat(), layout.size.width.toFloat(), 1f)
        assertEquals(0f, layout.getLineLeft(0), 1f)
        assertEquals(layout.size.width.toFloat(), layout.getLineRight(1), 1f)
    }

    private var fieldWidth = 0

    private fun inputLayout(text: String, direction: CometChatLayoutDirection): TextLayoutResult {
        val user = User().apply {
            uid = "user_target"
            name = "Iron Man"
        }
        val viewModel = createViewModel().apply {
            setUser(user)
            setComposeText(text)
        }
        composeRule.setContent {
            CometChatTheme {
                CometChatMessageComposer(
                    modifier = Modifier.fillMaxWidth(),
                    user = user,
                    viewModel = viewModel,
                    layoutDirection = direction
                )
            }
        }
        composeRule.waitForIdle()

        val field = composeRule.onNode(hasSetTextAction()).fetchSemanticsNode()
        fieldWidth = field.size.width
        val layouts = mutableListOf<TextLayoutResult>()
        field.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(layouts)
        return layouts.first().also { assertEquals(text, it.layoutInput.text.text) }
    }

    private fun createViewModel(): CometChatMessageComposerViewModel {
        val repository = MessageComposerRepositoryImpl(mock<MessageComposerDataSource>())
        return CometChatMessageComposerViewModel(
            sendTextMessageUseCase = SendTextMessageUseCase(repository),
            sendMediaMessageUseCase = SendMediaMessageUseCase(repository),
            sendCustomMessageUseCase = SendCustomMessageUseCase(repository),
            editMessageUseCase = EditMessageUseCase(repository),
            enableListeners = false
        )
    }
}
