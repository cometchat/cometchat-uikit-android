package com.cometchat.uikit.kotlin.presentation.messagelist

import android.app.Dialog
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.core.ReactionsRequest
import com.cometchat.chat.models.BaseMessage
import com.cometchat.chat.models.Reaction
import com.cometchat.chat.models.ReactionCount
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.core.domain.repository.MessageListRepository
import com.cometchat.uikit.core.domain.repository.ReactionListRepository
import com.cometchat.uikit.core.factory.CometChatReactionListViewModelFactory
import com.cometchat.uikit.core.testutils.MockFactory
import com.cometchat.uikit.core.viewmodel.CometChatMessageListViewModel
import com.cometchat.uikit.core.viewmodel.CometChatReactionListViewModel
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.emojikeyboard.ui.CometChatEmojiKeyboard
import com.cometchat.uikit.kotlin.presentation.messagelist.ui.CometChatMessageList
import com.cometchat.uikit.kotlin.presentation.reactionlist.ui.CometChatReactionList
import com.cometchat.uikit.kotlin.presentation.shared.reaction.CometChatMessageReaction
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

/**
 * Views: long-pressing a reaction chip opens the reaction list on that emoji's tab, as in v5.
 *
 * Before the fix the sheet always opened on "All": `CometChatReactionList` loaded the message into
 * its view model after the long-press had selected the emoji (and again on attach), and the view
 * model's `setBaseMessage` resets the selection to "All".
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class ReactionLongPressTabTest {

    private lateinit var cometChat: MockedStatic<CometChat>

    private val emojis = listOf("👍", "❤️", "😂", "😮", "😢", "🙏")

    @Before
    fun mockStatic() {
        val me = MockFactory.createUser(uid = "me", name = "Me")
        cometChat = Mockito.mockStatic(CometChat::class.java)
        cometChat.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(me)
        cometChat.`when`<Boolean> { CometChat.isOfflineEnabled() }.thenReturn(false)
    }

    @After
    fun closeStatic() = cometChat.close()

    // Sent by the logged-in user, so the list marks nothing read.
    private fun messageWithSixReactions(): BaseMessage =
        TextMessage("u1", "six reactions", CometChatConstants.RECEIVER_TYPE_USER).apply {
            id = 1L
            sender = MockFactory.createUser(uid = "me", name = "Me")
            sentAt = 1_700_000_001L
            reactions = emojis.map { e ->
                ReactionCount().apply {
                    reaction = e
                    count = 1
                    reactedByMe = false
                }
            }
        }

    private fun messageListViewModel(): CometChatMessageListViewModel {
        val repository: MessageListRepository = mock {
            onBlocking { fetchPreviousMessages() }.thenReturn(Result.success(emptyList()))
            on { hasMorePreviousMessages() }.thenReturn(false)
            onBlocking { markAsRead(any()) }.thenReturn(Result.success(Unit))
            onBlocking { markAsDelivered(any()) }.thenReturn(Result.success(Unit))
        }
        return CometChatMessageListViewModel(repository = repository, enableListeners = false).apply {
            addItems(listOf(messageWithSixReactions()))
        }
    }

    /** Reactors served locally, so the reaction list sheet never reaches the SDK's network layer. */
    private class LocalReactions(private val emojis: List<String>) : ReactionListRepository {
        override suspend fun fetchReactions(request: ReactionsRequest): Result<List<Reaction>> =
            Result.success(emojis.map { e ->
                Reaction().apply {
                    reaction = e
                    uid = "peer"
                    reactedBy = User("peer", "Peer")
                    messageId = 1L
                }
            })

        override suspend fun removeReaction(messageId: Long, emoji: String): Result<BaseMessage> =
            Result.failure(UnsupportedOperationException())
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    private fun <T : View> findFirst(root: View, type: Class<T>): T? {
        if (type.isInstance(root)) return type.cast(root)
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) findFirst(root.getChildAt(i), type)?.let { return it }
        }
        return null
    }

    private class Screen(val activity: AppCompatActivity, val list: CometChatMessageList)

    /** A message list showing one message with 6 reactions; the emoji keyboard needs an AppCompatActivity. */
    private fun screen(): Screen {
        val controller = Robolectric.buildActivity(AppCompatActivity::class.java)
        val activity = controller.get()
        activity.setTheme(R.style.CometChatTheme_DayNight)
        controller.setup()
        // The sheet's CometChatReactionList takes its view model from the activity's store; seed it
        // with one backed by local data (the default one calls ReactionsRequest -> ApiConnection).
        ViewModelProvider(
            activity,
            CometChatReactionListViewModelFactory(LocalReactions(emojis), enableListeners = false)
        )[CometChatReactionListViewModel::class.java]

        val list = CometChatMessageList(activity)
        activity.setContentView(list)
        list.setViewModel(messageListViewModel())
        idle()
        list.measure(
            View.MeasureSpec.makeMeasureSpec(1200, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(2400, View.MeasureSpec.EXACTLY)
        )
        list.layout(0, 0, 1200, 2400)
        idle()
        return Screen(activity, list)
    }

    private fun chips(screen: Screen): ViewGroup {
        val footer = findFirst(screen.list, CometChatMessageReaction::class.java)
        assertNotNull("precondition: the message row renders a reactions footer", footer)
        val chips = footer!!.findViewById<ViewGroup>(R.id.parent_view)
        assertTrue(
            "precondition: the footer shows 4 chips and a \"+N\" chip, was ${chips.childCount}",
            chips.childCount == 5
        )
        return chips
    }

    private fun shownReactionList(): CometChatReactionList? =
        ShadowDialog.getShownDialogs()
            .filter(Dialog::isShowing)
            .firstNotNullOfOrNull { d -> d.window?.decorView?.let { findFirst(it, CometChatReactionList::class.java) } }

    private fun emojiKeyboardShown(screen: Screen): Boolean =
        screen.activity.supportFragmentManager.fragments.any { it is CometChatEmojiKeyboard }

    private fun reactionListViewModel(screen: Screen): CometChatReactionListViewModel =
        ViewModelProvider(screen.activity)[CometChatReactionListViewModel::class.java]

    @Test
    fun longPressChip_opensReactionListOnThatEmojisTab() {
        val screen = screen()

        // Chip 2 is 😂 (emojis[2]); tab 0 is "All", so 😂 is tab 3.
        chips(screen).getChildAt(2).performLongClick()
        idle()

        val sheet = shownReactionList()
        assertNotNull("long-press on 😂 opens the reaction list sheet", sheet)
        val vm = reactionListViewModel(screen)
        assertEquals("selected reaction after long-press on 😂", "😂", vm.selectedReaction.value)
        assertEquals("active tab after long-press on 😂", 3, vm.activeTabIndex.value)
        assertEquals("the sheet's own selected reaction", "😂", sheet!!.getSelectedReaction())
    }

    @Test
    fun overflowChip_stillOpensOnAllTab() {
        val screen = screen()

        chips(screen).getChildAt(4).performClick()
        idle()

        assertNotNull("\"+N\" opens the reaction list sheet", shownReactionList())
        val vm = reactionListViewModel(screen)
        assertEquals("active tab after \"+N\"", 0, vm.activeTabIndex.value)
    }

    @Test
    fun reusedList_newMessageWithoutTheSelectedEmoji_fallsBackToAll() {
        val screen = screen()
        chips(screen).getChildAt(2).performLongClick()
        idle()
        val sheet = shownReactionList()!!

        val other = TextMessage("u1", "only thumbs", CometChatConstants.RECEIVER_TYPE_USER).apply {
            id = 2L
            sender = MockFactory.createUser(uid = "me", name = "Me")
            reactions = listOf(ReactionCount().apply { reaction = "👍"; count = 1 })
        }
        sheet.setBaseMessage(other)
        idle()

        val vm = reactionListViewModel(screen)
        assertEquals("no 😂 on the new message, so the list shows All", 0, vm.activeTabIndex.value)
    }
}
