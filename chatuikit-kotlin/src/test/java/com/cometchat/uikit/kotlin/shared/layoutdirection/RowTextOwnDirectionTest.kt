package com.cometchat.uikit.kotlin.shared.layoutdirection

import android.text.Layout
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.calls.model.CallLog
import com.cometchat.calls.model.CallUser
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.Attachment
import com.cometchat.chat.models.BaseMessage
import com.cometchat.chat.models.Conversation
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.GroupMember
import com.cometchat.chat.models.MediaMessage
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.calllogs.ui.CometChatCallLogsListItem
import com.cometchat.uikit.kotlin.presentation.conversations.ui.CometChatConversationListItem
import com.cometchat.uikit.kotlin.presentation.groupmembers.adapter.GroupMembersAdapter
import com.cometchat.uikit.kotlin.presentation.groups.ui.CometChatGroupsItem
import com.cometchat.uikit.kotlin.presentation.pinnedmessages.PinnedMessagesAdapter
import com.cometchat.uikit.kotlin.presentation.savedmessages.SavedMessagesAdapter
import com.cometchat.uikit.kotlin.presentation.search.adapter.CometChatSearchConversationsAdapter
import com.cometchat.uikit.kotlin.presentation.search.adapter.CometChatSearchMessageListAdapter
import com.cometchat.uikit.kotlin.presentation.search.ui.viewholders.SearchAudioMessageViewHolder
import com.cometchat.uikit.kotlin.presentation.search.ui.viewholders.SearchConversationViewHolder
import com.cometchat.uikit.kotlin.presentation.search.ui.viewholders.SearchDocumentMessageViewHolder
import com.cometchat.uikit.kotlin.presentation.search.ui.viewholders.SearchImageMessageViewHolder
import com.cometchat.uikit.kotlin.presentation.search.ui.viewholders.SearchLinkMessageViewHolder
import com.cometchat.uikit.kotlin.presentation.search.ui.viewholders.SearchTextMessageViewHolder
import com.cometchat.uikit.kotlin.presentation.search.ui.viewholders.SearchVideoMessageViewHolder
import com.cometchat.uikit.kotlin.presentation.users.ui.CometChatUsersListItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * RTL moves where things sit in a list row, not the text inside it (Hritika, 18 Nov). Every text
 * a row draws reads in its own direction (first strong character), in RTL and LTR rows alike:
 * an English "Hello!" stays "Hello!" in an RTL row and an Arabic "أنت:" reads ": أنت" in an LTR
 * row. The row itself still mirrors, and long texts keep the end cut.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class RowTextOwnDirectionTest {

    private val own = View.TEXT_DIRECTION_FIRST_STRONG
    private val directions = listOf(View.LAYOUT_DIRECTION_RTL, View.LAYOUT_DIRECTION_LTR)

    /** Adds the view [create] builds to an attached container in [direction], measures it and hands it to [check]. */
    private fun <V : View> attached(
        direction: Int,
        create: (ComponentActivity) -> V,
        width: Int = 1080,
        check: (FrameLayout, V) -> Unit,
    ) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val container = FrameLayout(activity)
            activity.setContentView(container)
            container.layoutDirection = direction
            val view = create(activity)
            container.addView(view, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            ShadowLooper.idleMainLooper()
            container.measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(2160, View.MeasureSpec.AT_MOST)
            )
            container.layout(0, 0, container.measuredWidth, container.measuredHeight)
            ShadowLooper.idleMainLooper()
            check(container, view)
        }
        scenario.close()
    }

    private fun <A : RecyclerView.Adapter<*>> listed(
        direction: Int,
        adapter: (ComponentActivity) -> A,
        width: Int = 1080,
        check: (RecyclerView) -> Unit,
    ) = attached(direction, { activity ->
        RecyclerView(activity).apply {
            layoutManager = LinearLayoutManager(activity)
            this.adapter = adapter(activity)
        }
    }, width) { _, list ->
        assertTrue("the list must show a row", list.childCount > 0)
        check(list)
    }

    /** Call-log, pinned, search and conversation rows read the logged-in user. */
    private fun withLoggedInUser(block: () -> Unit) {
        Mockito.mockStatic(CometChat::class.java).use { cometChat ->
            cometChat.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(User().apply { uid = "me"; name = "Me" })
            block()
        }
    }

    private fun allTextViews(view: View): List<TextView> = when (view) {
        is TextView -> listOf(view)
        is ViewGroup -> (0 until view.childCount).flatMap { allTextViews(view.getChildAt(it)) }
        else -> emptyList()
    }

    private fun assertOwnDirection(label: String, texts: List<TextView?>) {
        assertTrue("$label: no texts found", texts.isNotEmpty())
        texts.forEach { assertEquals("$label '${it?.text}'", own, it!!.textDirection) }
    }

    // ── fixtures ────────────────────────────────────────────────────────────

    private fun user(uid: String, name: String) = User().apply { this.uid = uid; this.name = name }

    private fun group(name: String) = Group().apply {
        guid = "g1"; this.name = name; groupType = CometChatConstants.GROUP_TYPE_PUBLIC; membersCount = 12; owner = "nobody"
    }

    private fun callLog(name: String) = CallLog().apply {
        type = "audio"; status = "ended"; initiatedAt = 1735689600L; endedAt = 1735689720L
        sessionID = "s1"; initiator = CallUser("u1", name); receiver = CallUser("u2", name)
    }

    private fun member(name: String) = GroupMember("m_${name.hashCode()}", CometChatConstants.SCOPE_ADMIN).apply { this.name = name }

    private fun textMessage(text: String, sender: String = "George Alan!") =
        TextMessage("me", text, CometChatConstants.RECEIVER_TYPE_USER).apply {
            id = text.hashCode().toLong()
            this.sender = user("u1", sender)
            receiver = user("me", "Me")
            sentAt = 1735689600L; updatedAt = 1735689600L
            category = CometChatConstants.CATEGORY_MESSAGE
        }

    private fun mediaMessage(type: String, mime: String, ext: String, id: Long, count: Int = 1, caption: String? = null) =
        MediaMessage("me", type, CometChatConstants.RECEIVER_TYPE_USER).apply {
            this.id = id
            sender = user("u1", "George Alan!")
            receiver = user("me", "Me")
            sentAt = 1735689600L; updatedAt = 1735689600L
            category = CometChatConstants.CATEGORY_MESSAGE
            if (count == 1) {
                attachment = Attachment().apply {
                    fileUrl = "https://cdn.example.com/f.$ext"; fileName = "Quarterly report final!.$ext"
                    fileExtension = ext; fileMimeType = mime; fileSize = 1000
                }
            } else {
                metadata = org.json.JSONObject().put("attachments", org.json.JSONArray().apply {
                    (1..count).forEach {
                        put(org.json.JSONObject().put("url", "https://cdn.example.com/f$it.$ext")
                            .put("fileName", "f$it.$ext").put("extension", ext).put("mimeType", mime).put("size", 1000))
                    }
                })
            }
            caption?.let { this.caption = it }
        }

    private fun groupConversation(name: String) = Conversation("c1", CometChatConstants.CONVERSATION_TYPE_GROUP).apply {
        conversationWith = group(name)
        lastMessage = textMessage("Hello!").apply {
            receiverType = CometChatConstants.RECEIVER_TYPE_GROUP
            receiver = conversationWith
        }
    }

    private fun savedAdapter(groupName: String = "Design Team!") = SavedMessagesAdapter({}, {}).apply {
        submit(listOf(textMessage("Hello!").apply {
            receiverType = CometChatConstants.RECEIVER_TYPE_GROUP; receiver = group(groupName)
        }))
    }

    /** The six message row types the search list draws, one message each. */
    private fun searchMessages(): List<BaseMessage> = listOf(
        textMessage("Hello!"),
        mediaMessage(CometChatConstants.MESSAGE_TYPE_IMAGE, "image/jpeg", "jpg", 11),
        mediaMessage(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4", 12),
        mediaMessage(CometChatConstants.MESSAGE_TYPE_AUDIO, "audio/mpeg", "mp3", 13, count = 3, caption = "Voice notes!"),
        mediaMessage(CometChatConstants.MESSAGE_TYPE_FILE, "application/pdf", "pdf", 14, count = 2, caption = "Docs!"),
        textMessage("See https://example.com now!"),
    )

    private fun searchMessageTexts(holder: RecyclerView.ViewHolder): List<TextView?> = when (holder) {
        is SearchTextMessageViewHolder -> listOf(holder.binding.tvMessageTitle, holder.binding.messageSubtitle)
        is SearchImageMessageViewHolder -> listOf(holder.binding.tvMessageTitle, holder.binding.tvSubtitleView)
        is SearchVideoMessageViewHolder -> listOf(holder.binding.tvMessageTitle, holder.binding.tvSubtitleView)
        is SearchAudioMessageViewHolder -> listOf(holder.binding.tvMessageTitle, holder.binding.tvSubtitleView, holder.binding.tvSubtitleSuffix)
        is SearchDocumentMessageViewHolder -> listOf(holder.binding.tvMessageTitle, holder.binding.tvSubtitleView, holder.binding.tvSubtitleSuffix)
        is SearchLinkMessageViewHolder -> listOf(holder.binding.tvMessageTitle, holder.binding.tvSubtitleView)
        else -> emptyList()
    }

    // ── every row text keeps its own direction, in RTL and LTR rows ─────────

    @Test
    fun conversationRow_titlePrefixAndPreview() = withLoggedInUser {
        directions.forEach { dir ->
            attached(dir, { CometChatConversationListItem(it).apply { setConversation(groupConversation("Design Team!")) } }) { _, row ->
                assertOwnDirection("conversation row ($dir)", listOf(row.binding.tvConversationsTitle) + allTextViews(row.binding.subtitleView))
            }
        }
    }

    @Test
    fun usersGroupsAndCallLogRows() = withLoggedInUser {
        directions.forEach { dir ->
            attached(dir, { CometChatUsersListItem(it).apply { setUser(user("u1", "George Alan!")) } }) { _, row ->
                assertOwnDirection("users ($dir)", listOf(row.binding.tvUserName))
            }
            attached(dir, { CometChatGroupsItem(it).apply { setGroup(group("Design Team!")) } }) { _, row ->
                assertOwnDirection("groups ($dir)", listOf(row.binding.tvGroupsTitle, row.binding.tvGroupsSubtitle))
            }
            attached(dir, { CometChatCallLogsListItem(it).apply { setCallLog(callLog("George Alan!")) } }) { _, row ->
                assertOwnDirection("call logs ($dir)", listOf(row.binding.tvTitle) + allTextViews(row.binding.dateView))
            }
        }
    }

    @Test
    fun groupMembersSavedAndPinnedRows() = withLoggedInUser {
        directions.forEach { dir ->
            listed(dir, { GroupMembersAdapter(it).apply { setGroup(group("Design Team")); setMemberList(listOf(member("George Alan!"))) } }) { list ->
                val row = list.getChildAt(0)
                assertOwnDirection("members ($dir)", listOf(row.findViewById(R.id.cometchat_member_name), row.findViewById(R.id.cometchat_scope_text)))
            }
            listed(dir, { savedAdapter() }) { list ->
                val row = list.getChildAt(0)
                assertOwnDirection("saved ($dir)", listOf(
                    row.findViewById(R.id.saved_item_title), row.findViewById(R.id.saved_item_sender_prefix), row.findViewById(R.id.saved_item_preview),
                ))
            }
            listed(dir, { PinnedMessagesAdapter({}, { _, _ -> }).apply { submit(listOf(textMessage("Hello!"))) } }) { list ->
                val row = list.getChildAt(0)
                assertOwnDirection("pinned header ($dir)", listOf(
                    row.findViewById(R.id.pinned_header_name), row.findViewById(R.id.pinned_header_dot), row.findViewById(R.id.pinned_header_date),
                ))
            }
        }
    }

    @Test
    fun searchConversationAndEveryMessageRowType() = withLoggedInUser {
        directions.forEach { dir ->
            listed(dir, { CometChatSearchConversationsAdapter().apply { submitList(listOf(groupConversation("Design Team!"))) } }) { list ->
                val holder = list.getChildViewHolder(list.getChildAt(0)) as SearchConversationViewHolder
                assertOwnDirection("search conversation ($dir)", listOf(holder.binding.tvConversationsTitle) + allTextViews(holder.binding.subtitleView))
            }
            listed(dir, { CometChatSearchMessageListAdapter().apply { submitList(searchMessages()) } }) { list ->
                val holders = (0 until list.childCount).map { list.getChildViewHolder(list.getChildAt(it)) }
                val drawn = holders.filter { searchMessageTexts(it).isNotEmpty() }
                assertEquals("all six message row types are drawn ($dir)", 6, drawn.map { it.javaClass }.toSet().size)
                drawn.forEach { assertOwnDirection("search ${it.javaClass.simpleName} ($dir)", searchMessageTexts(it)) }
            }
        }
    }

    // ── the row mirrors, the text doesn't ───────────────────────────────────

    @Test
    fun aRowFlippedOnScreen_mirrors_andItsTextsKeepTheirOwnDirection() = withLoggedInUser {
        listed(View.LAYOUT_DIRECTION_LTR, { savedAdapter() }) { list ->
            val container = list.parent as View
            container.layoutDirection = View.LAYOUT_DIRECTION_RTL
            ShadowLooper.idleMainLooper()
            val row = list.getChildAt(0)
            assertEquals("the row mirrors", View.LAYOUT_DIRECTION_RTL, row.layoutDirection)
            assertOwnDirection("saved after the flip", listOf(row.findViewById(R.id.saved_item_title), row.findViewById(R.id.saved_item_preview)))
        }
    }

    /** Native graphics, so the text is really measured and the cut is real. */
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Test
    fun englishInAnRtlRow_readsLeftToRight_andALongNameIsCutAtItsEnd() = attached(
        View.LAYOUT_DIRECTION_RTL,
        { CometChatUsersListItem(it).apply { setUser(user("u1", "Alexander Maximilian Montgomery-Wellington the Third!")) } },
        width = 400,
    ) { _, row ->
        val name = row.binding.tvUserName
        val layout = name.layout
        assertEquals("an English name keeps its own direction", Layout.DIR_LEFT_TO_RIGHT, layout.getParagraphDirection(0))
        assertEquals("cut at the end", android.text.TextUtils.TruncateAt.END, name.ellipsize)
        assertTrue("the name is cut", layout.getEllipsisCount(0) > 0)
        assertTrue("the cut keeps the beginning", layout.getEllipsisStart(0) > 0)
    }

    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Test
    fun arabicInAnLtrRow_readsRightToLeft() = attached(
        View.LAYOUT_DIRECTION_LTR,
        { CometChatUsersListItem(it).apply { setUser(user("u1", "جورج آلان!")) } },
    ) { _, row ->
        assertEquals(Layout.DIR_RIGHT_TO_LEFT, row.binding.tvUserName.layout.getParagraphDirection(0))
    }
}
