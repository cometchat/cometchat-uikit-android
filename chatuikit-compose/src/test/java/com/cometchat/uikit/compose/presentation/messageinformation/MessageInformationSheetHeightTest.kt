package com.cometchat.uikit.compose.presentation.messageinformation

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.BaseMessage
import com.cometchat.chat.models.MessageReceipt
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.presentation.messageinformation.ui.CometChatMessageInformation
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.data.datasource.MessageReceiptEventListener
import com.cometchat.uikit.core.domain.repository.MessageInformationRepository
import com.cometchat.uikit.core.viewmodel.CometChatMessageInformationViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.robolectric.annotation.Config

/**
 * Checks how much of the screen the message information sheet covers: it opens at half height and can be
 * expanded to full height. Drag gestures do not reach the sheet's window under Robolectric, so they are
 * covered by the instrumented `CometChatMessageInformationListTest`.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class MessageInformationSheetHeightTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var cometChat: MockedStatic<CometChat>

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val me = User().apply { uid = "me"; name = "Me" }
        cometChat = Mockito.mockStatic(CometChat::class.java)
        cometChat.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(me)
    }

    @After
    fun tearDown() {
        cometChat.close()
        Dispatchers.resetMain()
    }

    @Test
    fun opensAtHalfHeight() {
        showSheet(receiptCount = 3)

        assertTrue("title top was ${titleTop()}", titleTop() in HALF_SCREEN..(HALF_SCREEN + 100.dp))
        composeRule.onNodeWithText("User 1").assertIsDisplayed()
    }

    @Test
    fun opensAtHalfHeightForAUserConversation() {
        showSheet(receiptCount = 0, receiverType = CometChatConstants.RECEIVER_TYPE_USER)

        assertTrue("title top was ${titleTop()}", titleTop() in HALF_SCREEN..(HALF_SCREEN + 100.dp))
        composeRule.onNodeWithText("Read").assertIsDisplayed()
        composeRule.onNodeWithText("Delivered").assertIsDisplayed()
    }

    @Test
    fun expandsToFullHeight() {
        showSheet(receiptCount = 3)

        composeRule.onNode(hasExpandAction()).performSemanticsAction(SemanticsActions.Expand)
        composeRule.waitForIdle()

        assertTrue("title top was ${titleTop()}", titleTop() < 100.dp)
    }

    private fun titleTop(): Dp = composeRule.onNodeWithText(TITLE).getUnclippedBoundsInRoot().top

    private fun hasExpandAction() = SemanticsMatcher.keyIsDefined(SemanticsActions.Expand)

    private fun showSheet(receiptCount: Int, receiverType: String = CometChatConstants.RECEIVER_TYPE_GROUP) {
        val message = TextMessage("receiver", "Hello", receiverType).apply {
            id = 100L
            sender = User().apply { uid = "me"; name = "Me" }
            readAt = 2000L
            deliveredAt = 1000L
        }
        val viewModel = CometChatMessageInformationViewModel(
            repository = FakeRepository(receipts(receiptCount)),
            eventListener = MessageReceiptEventListener(),
            enableListeners = false
        )
        composeRule.setContent {
            CometChatTheme { CometChatMessageInformation(message = message, viewModel = viewModel) }
        }
        composeRule.waitForIdle()
    }

    private fun receipts(count: Int): List<MessageReceipt> = (1..count).map { i ->
        MessageReceipt().apply {
            messageId = 100L
            deliveredAt = 1000L + i
            readAt = 2000L + i
            sender = User().apply { uid = "user-$i"; name = "User $i" }
        }
    }

    private class FakeRepository(private val receipts: List<MessageReceipt>) : MessageInformationRepository {
        override suspend fun fetchReceipts(messageId: Long): Result<List<MessageReceipt>> = Result.success(receipts)

        override fun createReceiptFromMessage(message: BaseMessage): MessageReceipt = MessageReceipt()
    }

    private companion object {
        const val TITLE = "Message Info"
        val HALF_SCREEN = 400.dp
    }
}
