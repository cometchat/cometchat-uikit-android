package com.cometchat.uikit.compose.presentation.shared.layoutdirection

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.calls.model.CallLog
import com.cometchat.calls.model.CallUser
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.MessagesRequest
import com.cometchat.chat.models.Attachment
import com.cometchat.chat.models.BaseMessage
import com.cometchat.chat.models.Conversation
import com.cometchat.chat.models.GroupMember
import com.cometchat.chat.models.MediaMessage
import com.cometchat.chat.models.TextMessage
import com.cometchat.uikit.compose.presentation.groupmembers.ui.CometChatGroupMemberListItem
import com.cometchat.uikit.compose.presentation.pinnedmessages.ui.CometChatPinnedMessages
import com.cometchat.uikit.compose.presentation.savedmessages.ui.CometChatSavedMessages
import com.cometchat.uikit.compose.presentation.search.ui.SearchConversationItem
import com.cometchat.uikit.compose.presentation.search.ui.SearchMessageItem
import com.cometchat.uikit.core.viewmodel.CometChatPinnedMessagesViewModel
import com.cometchat.uikit.core.viewmodel.CometChatSavedMessagesViewModel
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.presentation.calllogs.ui.CometChatCallLogsListItem
import com.cometchat.uikit.compose.presentation.groups.ui.CometChatGroupsItem
import com.cometchat.uikit.compose.presentation.users.ui.CometChatUsersListItem
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.compose.theme.lightColorScheme
import com.cometchat.uikit.core.CometChatLayoutDirection
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * RTL moves where things sit in a list row, not the text inside it (Hritika, 18 Nov). Every text
 * the kit draws in a row reads in its own direction (the kit styles' `TextDirection.Content`), in
 * RTL and LTR rows alike: an English "Hello!" stays "Hello!" in an RTL row. The row still mirrors,
 * its texts sit at the row's start, and long texts keep the end cut.
 *
 * Each check reads the text's own layout input (`layoutInput.style.textDirection`), and, for the
 * long name, the resolved paragraph direction and the end cut.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class RowTextOwnDirectionTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var cometChat: MockedStatic<CometChat>

    /** Call-log rows read the logged-in user to pick the other party's name. */
    @Before
    fun stubLoggedInUser() {
        cometChat = Mockito.mockStatic(CometChat::class.java)
        cometChat.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(User().apply { uid = "me"; name = "Me" })
    }

    @After
    fun closeMocks() = cometChat.close()

    private fun user(name: String) = User().apply { uid = "u1"; this.name = name }

    private fun group(name: String) = Group().apply {
        guid = "g1"; this.name = name; groupType = "public"; membersCount = 12
    }

    private fun callLog(name: String) = CallLog().apply {
        type = "audio"; status = "ended"; initiatedAt = 1735689600L; endedAt = 1735689720L
        sessionID = "s1"; initiator = CallUser("u1", name); receiver = CallUser("me", "Me")
    }

    private fun SemanticsNodeInteraction.textLayout(): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        val action = fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action
        assertTrue("text layout available", action?.invoke(results) == true)
        return results.single()
    }

    private fun TextLayoutResult.lineWidth() = getLineRight(0) - getLineLeft(0)

    /**
     * The first line fits the text's box. Not `hasVisualOverflow`: a wrap-width text with an
     * ellipsis is laid out at the full available width and then sized to its line, so it always
     * reports a width overflow even when nothing is cut.
     */
    private fun TextLayoutResult.fitsItsBox() = lineWidth() <= size.width + 0.5f

    private fun directionOf(text: String): TextDirection =
        composeRule.onNodeWithText(text, useUnmergedTree = true).textLayout().layoutInput.style.textDirection

    /** The call-log date: the only text in the row with a digit (the names have none). */
    private fun dateDirection(): TextDirection {
        val hasDigit = SemanticsMatcher("text with a digit") { node ->
            node.config.getOrNull(SemanticsProperties.Text)?.any { s -> s.text.any(Char::isDigit) } == true
        }
        return composeRule.onNode(hasDigit, useUnmergedTree = true).textLayout().layoutInput.style.textDirection
    }

    private fun setThemed(appDirection: LayoutDirection = LayoutDirection.Ltr, content: @Composable () -> Unit) =
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides appDirection) {
                CometChatTheme(colorScheme = lightColorScheme()) { content() }
            }
        }

    /** Whatever the row's direction, a row text reads in its own. */
    @Suppress("UNUSED_PARAMETER")
    private fun expected(direction: CometChatLayoutDirection) = TextDirection.Content

    // ── the kit setting (in an LTR app) mirrors the row, not its texts ──────

    private fun assertUsersRow(direction: CometChatLayoutDirection, name: String) {
        setThemed { InKitDirection(direction) { CometChatUsersListItem(user = user(name), onItemClick = {}) } }
        assertEquals("users name", expected(direction), directionOf(name))
    }

    @Test fun usersRow_rtl() = assertUsersRow(CometChatLayoutDirection.RTL, "George Alan")
    @Test fun usersRow_ltr() = assertUsersRow(CometChatLayoutDirection.LTR, "جورج آلان")

    private fun assertGroupsRow(direction: CometChatLayoutDirection, name: String) {
        setThemed { InKitDirection(direction) { CometChatGroupsItem(group = group(name), onItemClick = {}) } }
        assertEquals("groups title", expected(direction), directionOf(name))
        assertEquals("groups members subtitle", expected(direction), directionOf("12 members"))
    }

    @Test fun groupsRow_rtl() = assertGroupsRow(CometChatLayoutDirection.RTL, "Design Team")
    @Test fun groupsRow_ltr() = assertGroupsRow(CometChatLayoutDirection.LTR, "فريق التصميم")

    private fun assertCallLogsRow(direction: CometChatLayoutDirection, name: String) {
        setThemed { InKitDirection(direction) { CometChatCallLogsListItem(callLog = callLog(name)) } }
        assertEquals("call-log title", expected(direction), directionOf(name))
        assertEquals("call-log date", expected(direction), dateDirection())
    }

    @Test fun callLogsRow_rtl() = assertCallLogsRow(CometChatLayoutDirection.RTL, "George Alan")
    @Test fun callLogsRow_ltr() = assertCallLogsRow(CometChatLayoutDirection.LTR, "جورج آلان")

    /** With no kit setting, the rows follow the app's direction. */
    @Test
    fun rows_followAnRtlApp_withNoKitSetting() {
        setThemed(appDirection = LayoutDirection.Rtl) {
            Column {
                CometChatUsersListItem(user = user("George Alan"), onItemClick = {})
                CometChatGroupsItem(group = group("Design Team"), onItemClick = {})
                CometChatCallLogsListItem(callLog = callLog("Peter Parker"))
            }
        }
        assertEquals("users", TextDirection.Content, directionOf("George Alan"))
        assertEquals("groups", TextDirection.Content, directionOf("Design Team"))
        assertEquals("call logs", TextDirection.Content, directionOf("Peter Parker"))
    }

    // ── a long English name keeps its own direction, cut at its end ─────────

    @Test
    fun longEnglishName_inAnRtlRow_readsLeftToRight_cutAtItsEnd() {
        val name = "Alexander Maximilian Montgomery-Wellington the Third of Westminster!"
        setThemed {
            InKitDirection(CometChatLayoutDirection.RTL) { CometChatUsersListItem(
                user = user(name), onItemClick = {},
                modifier = Modifier.width(240.dp)
            ) }
        }
        val layout = composeRule.onNodeWithText(name, useUnmergedTree = true).textLayout()
        assertEquals("paragraph direction", ResolvedTextDirection.Ltr, layout.getParagraphDirection(0))
        assertTrue("the name is cut", layout.isLineEllipsized(0))
        val visibleEnd = layout.getLineEnd(0, visibleEnd = true)
        assertTrue("the cut keeps the beginning and drops the end ($visibleEnd of ${name.length})", visibleEnd in 1 until name.length)
    }

    /**
     * A short title that fits is never cut. Every default row text, title and subtitle, must
     * show in full in an RTL row.
     */
    @Test
    fun shortTitlesWithPunctuation_inAnRtlRow_areNotCut() {
        val name = "S.H.I.E.L.D."
        setThemed {
            Column {
                InKitDirection(CometChatLayoutDirection.RTL) { CometChatUsersListItem(user = user(name), onItemClick = {}) }
                InKitDirection(CometChatLayoutDirection.RTL) { CometChatGroupsItem(group = group("A.B.C.D.E.F."), onItemClick = {}) }
                InKitDirection(CometChatLayoutDirection.RTL) { CometChatCallLogsListItem(callLog = callLog("X.Y.Z.W.V.U.")) }
            }
        }
        for (text in listOf(name, "A.B.C.D.E.F.", "12 members", "X.Y.Z.W.V.U.")) {
            val layout = composeRule.onNodeWithText(text, useUnmergedTree = true).textLayout()
            assertTrue("'$text' must not be cut", !layout.isLineEllipsized(0))
            assertTrue("'$text' must fit its box (${layout.size.width} vs line ${layout.lineWidth()})", layout.fitsItsBox())
        }
        val date = composeRule.onNode(
            SemanticsMatcher("date") { n -> n.config.getOrNull(SemanticsProperties.Text)?.any { it.text.any(Char::isDigit) && !it.text.contains("members") } == true },
            useUnmergedTree = true
        ).textLayout()
        assertTrue("the date must not be cut", !date.isLineEllipsized(0) && date.fitsItsBox())
    }

    // ═════ ENG-57299: group members, search results, saved and pinned rows ═════

    private fun inDirection(direction: LayoutDirection, content: @Composable () -> Unit) =
        setThemed(appDirection = direction) { content() }

    @Suppress("UNUSED_PARAMETER")
    private fun expected(direction: LayoutDirection) = TextDirection.Content

    /** Every text node on screen except the search timestamp ("dd MMM, yyyy"), which is out of scope. */
    private fun rowTextDirections(): Map<String, TextDirection> {
        val timestamp = Regex("""^\d\d \S+, \d{4}$""")
        return composeRule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes()
            .mapNotNull { node ->
                val text = node.config[SemanticsProperties.Text].joinToString("") { it.text }
                if (timestamp.matches(text)) return@mapNotNull null
                val results = mutableListOf<TextLayoutResult>()
                node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
                results.singleOrNull()?.let { text to it.layoutInput.style.textDirection }
            }.toMap()
    }

    private fun member(name: String, scope: String) = GroupMember("m_${name.hashCode()}", scope).apply { this.name = name }

    private fun textMessage(text: String, sender: String, receiverType: String = CometChatConstants.RECEIVER_TYPE_USER) =
        TextMessage("me", text, receiverType).apply {
            id = text.hashCode().toLong()
            this.sender = User().apply { uid = "u_${sender.hashCode()}"; name = sender }
            receiver = User().apply { uid = "me"; name = "Me" }
            sentAt = 1735689600L; updatedAt = 1735689600L
            category = CometChatConstants.CATEGORY_MESSAGE
        }

    private fun mediaMessage(type: String, mime: String, ext: String, sender: String, caption: String, count: Int = 1) =
        MediaMessage("me", type, CometChatConstants.RECEIVER_TYPE_USER).apply {
            id = sender.hashCode().toLong()
            this.sender = User().apply { uid = "u_${sender.hashCode()}"; name = sender }
            receiver = User().apply { uid = "me"; name = "Me" }
            sentAt = 1735689600L; updatedAt = 1735689600L
            category = CometChatConstants.CATEGORY_MESSAGE
            if (count == 1) {
                attachment = Attachment().apply {
                    fileUrl = "https://cdn.example.com/f.$ext"; fileName = "report.$ext"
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
            this.caption = caption
        }

    /** One message per search row type; each title (sender) and preview is unique. */
    private fun searchMessages(): List<BaseMessage> = listOf(
        textMessage("Hello there!", "Text Sender!"),
        mediaMessage(CometChatConstants.MESSAGE_TYPE_IMAGE, "image/jpeg", "jpg", "Image Sender!", "Image caption!"),
        mediaMessage(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4", "Video Sender!", "Video caption!"),
        mediaMessage(CometChatConstants.MESSAGE_TYPE_AUDIO, "audio/mpeg", "mp3", "Audio Sender!", "Audio caption!", count = 3),
        mediaMessage(CometChatConstants.MESSAGE_TYPE_FILE, "application/pdf", "pdf", "File Sender!", "File caption!", count = 2),
        textMessage("See https://example.com now!", "Link Sender!"),
    )

    private fun searchConversation(name: String) = Conversation("c1", CometChatConstants.CONVERSATION_TYPE_GROUP).apply {
        conversationWith = Group().apply { guid = "g1"; this.name = name; groupType = CometChatConstants.GROUP_TYPE_PUBLIC }
        lastMessage = textMessage("Hello there!", "George Alan!", CometChatConstants.RECEIVER_TYPE_GROUP).apply { receiver = conversationWith }
    }

    // ── AC6: group-member rows ──────────────────────────────────────────────

    private fun assertGroupMemberRow(direction: LayoutDirection, name: String) {
        inDirection(direction) {
            CometChatGroupMemberListItem(member = member(name, CometChatConstants.SCOPE_ADMIN), onItemClick = {})
        }
        val texts = rowTextDirections()
        assertEquals("name", expected(direction), texts[name])
        assertEquals("scope chip", expected(direction), texts["Admin"])
    }

    @Test fun groupMemberRow_rtl() = assertGroupMemberRow(LayoutDirection.Rtl, "George Alan!")
    @Test fun groupMemberRow_ltr() = assertGroupMemberRow(LayoutDirection.Ltr, "جورج آلان")

    // ── AC6: search rows ────────────────────────────────────────────────────

    private fun assertSearchConversationRow(direction: LayoutDirection, name: String) {
        inDirection(direction) { SearchConversationItem(conversation = searchConversation(name), onClick = {}) }
        val texts = rowTextDirections()
        assertEquals("title", expected(direction), texts[name])
        val subtitle = texts.entries.single { it.key.endsWith("Hello there!") }
        assertTrue("the subtitle carries the sender prefix ('${subtitle.key}')", subtitle.key.startsWith("George Alan!"))
        assertEquals("prefix + preview", expected(direction), subtitle.value)
    }

    @Test fun searchConversationRow_rtl() = assertSearchConversationRow(LayoutDirection.Rtl, "Design Team!")
    @Test fun searchConversationRow_ltr() = assertSearchConversationRow(LayoutDirection.Ltr, "فريق التصميم")

    private fun assertSearchMessageRows(direction: LayoutDirection) {
        inDirection(direction) {
            Column { searchMessages().forEach { SearchMessageItem(message = it, onClick = {}) } }
        }
        val texts = rowTextDirections()
        val titles = listOf("Text Sender!", "Image Sender!", "Video Sender!", "Audio Sender!", "File Sender!", "Link Sender!")
        titles.forEach { assertEquals("title '$it'", expected(direction), texts[it]) }
        val previews = listOf("Hello there!", "Image caption!", "Video caption!", "Audio caption!", "File caption!", "See https://example.com now!")
        previews.forEach { p ->
            val node = texts.entries.firstOrNull { it.key.contains(p) }
            assertTrue("preview '$p' is drawn (${texts.keys})", node != null)
            assertEquals("preview '$p'", expected(direction), node!!.value)
        }
        val suffixes = texts.filterKeys { it.startsWith(" · ") }
        assertEquals("count suffixes of the audio and file rows (${texts.keys})", 2, suffixes.size)
        suffixes.forEach { (k, v) -> assertEquals("suffix '$k'", expected(direction), v) }
        // Nothing else in the rows keeps the old content direction.
        texts.forEach { (k, v) -> assertEquals("'$k'", expected(direction), v) }
    }

    @Test fun searchMessageRow_everyType_rtl() = assertSearchMessageRows(LayoutDirection.Rtl)
    @Test fun searchMessageRow_everyType_ltr() = assertSearchMessageRows(LayoutDirection.Ltr)

    /** The two-line text and link previews keep their own direction, two lines and end cut. */
    @Test
    fun searchMessageRow_twoLinePreviews_keepTwoLines_andTheEndCut() {
        val filler = "This preview is long enough to need more than two lines in a narrow row. ".repeat(4)
        val textPreview = "Hello there! $filler"
        val linkPreview = "See https://example.com now! $filler"
        inDirection(LayoutDirection.Rtl) {
            Column(Modifier.width(300.dp)) {
                SearchMessageItem(message = textMessage(textPreview, "Text Sender!"), onClick = {})
                SearchMessageItem(message = textMessage(linkPreview, "Link Sender!"), onClick = {})
            }
        }
        listOf("Hello there! This", "See https://example.com now! This").forEach { text ->
            val layout = composeRule.onNodeWithText(text, substring = true, useUnmergedTree = true).textLayout()
            assertEquals("direction", TextDirection.Content, layout.layoutInput.style.textDirection)
            assertEquals("two lines", 2, layout.lineCount)
            assertTrue("cut at the end of the second line", layout.isLineEllipsized(1))
        }
    }

    @Test
    fun searchRows_customTitleView_keepsItsOwnDirection() {
        inDirection(LayoutDirection.Rtl) {
            SearchConversationItem(
                conversation = searchConversation("Design Team!"), onClick = {},
                titleView = { Text("Custom title", style = CometChatTheme.typography.heading4Medium) }
            )
        }
        assertEquals("custom title keeps the kit style's own direction", TextDirection.Content, directionOf("Custom title"))
        assertEquals("the default subtitle reads in its own direction too", TextDirection.Content,
            rowTextDirections().entries.single { it.key.endsWith("Hello there!") }.value)
    }

    // ── AC6: saved and pinned rows (whole screens with a scripted fetch) ────

    private fun <T> withMessagesRequest(page: List<BaseMessage>, block: () -> T): T {
        val pages = ArrayDeque(listOf(page, emptyList(), page))
        val request = mock<MessagesRequest>()
        doAnswer { invocation ->
            invocation.getArgument<CometChat.MessageFetchListener>(0).onServerMessages(pages.removeFirstOrNull() ?: emptyList())
            null
        }.whenever(request).fetchNext(any<CometChat.MessageFetchListener>())
        return Mockito.mockConstruction(MessagesRequest.MessagesRequestBuilder::class.java) { builder, _ ->
            whenever(builder.setPinned(any())).thenReturn(builder)
            whenever(builder.setSaved(any())).thenReturn(builder)
            whenever(builder.setLimit(any())).thenReturn(builder)
            whenever(builder.setTypes(any())).thenReturn(builder)
            whenever(builder.setCategories(any())).thenReturn(builder)
            whenever(builder.setUID(any())).thenReturn(builder)
            whenever(builder.setGUID(any())).thenReturn(builder)
            whenever(builder.build()).thenReturn(request)
        }.use { block() }
    }

    private fun savedPage() = listOf<BaseMessage>(
        textMessage("Hello there!", "George Alan!", CometChatConstants.RECEIVER_TYPE_GROUP).apply {
            receiver = Group().apply { guid = "g1"; name = "Design Team!"; groupType = CometChatConstants.GROUP_TYPE_PUBLIC }
            savedAt = 1735689600L
        }
    )

    private fun assertSavedRow(direction: CometChatLayoutDirection) = withMessagesRequest(savedPage()) {
        val vm = CometChatSavedMessagesViewModel(enableListeners = false)
        setThemed { CometChatSavedMessages(viewModel = vm, layoutDirection = direction) }
        composeRule.waitForIdle()
        assertEquals("title", expected(direction), directionOf("Design Team!"))
        assertEquals("sender prefix", expected(direction), directionOf("George Alan!:"))
        assertEquals("preview", expected(direction), directionOf("Hello there!"))
    }

    @Test
    fun savedRow_shortTitleWithPunctuation_inAnRtlRow_isNotCut() = withMessagesRequest(
        listOf(textMessage("Hi.", "X.Y.Z.", CometChatConstants.RECEIVER_TYPE_GROUP).apply {
            receiver = Group().apply { guid = "g1"; name = "S.H.I.E.L.D."; groupType = CometChatConstants.GROUP_TYPE_PUBLIC }
            savedAt = 1735689600L
        })
    ) {
        val vm = CometChatSavedMessagesViewModel(enableListeners = false)
        setThemed { CometChatSavedMessages(viewModel = vm, layoutDirection = CometChatLayoutDirection.RTL) }
        composeRule.waitForIdle()
        for (text in listOf("S.H.I.E.L.D.", "X.Y.Z.:", "Hi.")) {
            val layout = composeRule.onNodeWithText(text, useUnmergedTree = true).textLayout()
            assertTrue("'$text' must not be cut", !layout.isLineEllipsized(0))
        }
    }

    @Test fun savedRow_rtl() = assertSavedRow(CometChatLayoutDirection.RTL)
    @Test fun savedRow_ltr() = assertSavedRow(CometChatLayoutDirection.LTR)

    private fun assertPinnedHeader(direction: CometChatLayoutDirection) = withMessagesRequest(
        listOf(textMessage("Hello there!", "George Alan!").apply { pinnedAt = 1735689600L; pinnedBy = "me" })
    ) {
        val vm = CometChatPinnedMessagesViewModel(enableListeners = false).apply { configure(uid = "u1", guid = null) }
        setThemed { CometChatPinnedMessages(viewModel = vm, layoutDirection = direction) }
        composeRule.waitForIdle()
        val texts = rowTextDirections()
        assertEquals("header name", expected(direction), texts["George Alan!"])
        assertEquals("header dot", expected(direction), texts.entries.single { it.key.trim() == "•" }.value)
        assertEquals("header date", expected(direction), texts["01/01/25"])
    }

    @Test fun pinnedHeader_rtl() = assertPinnedHeader(CometChatLayoutDirection.RTL)
    @Test fun pinnedHeader_ltr() = assertPinnedHeader(CometChatLayoutDirection.LTR)

    // ── long English names keep their own direction, cut at the end ────────

    private fun assertLongNameCut(text: String) {
        val layout = composeRule.onNodeWithText(text, useUnmergedTree = true).textLayout()
        assertEquals("'$text' paragraph direction", ResolvedTextDirection.Ltr, layout.getParagraphDirection(0))
        assertTrue("'$text' is cut", layout.isLineEllipsized(0))
        val visibleEnd = layout.getLineEnd(0, visibleEnd = true)
        assertTrue("'$text': the cut keeps the beginning ($visibleEnd of ${text.length})", visibleEnd in 1 until text.length)
    }

    private val longName = "Alexander Maximilian Montgomery-Wellington the Third of Westminster!"

    @Test
    fun longEnglishName_inAnRtlRow_readsLeftToRight_cutAtItsEnd_groupMemberAndSearch() {
        inDirection(LayoutDirection.Rtl) {
            Column(Modifier.width(240.dp)) {
                CometChatGroupMemberListItem(member = member(longName, CometChatConstants.SCOPE_PARTICIPANT), onItemClick = {})
                SearchConversationItem(conversation = searchConversation("$longName "), onClick = {})
                SearchMessageItem(message = textMessage("Hi", "$longName  "), onClick = {})
            }
        }
        assertLongNameCut(longName)
        assertLongNameCut("$longName ")
        assertLongNameCut("$longName  ")
    }

    /**
     * Short texts in the other script (Arabic in an LTR row, English with punctuation in an RTL
     * row) fit and are not cut.
     */
    private fun assertNoShortTextIsCut(direction: CometChatLayoutDirection, name: String, text: String) {
        withMessagesRequest(listOf(textMessage(text, name, CometChatConstants.RECEIVER_TYPE_GROUP).apply {
            receiver = Group().apply { guid = "g1"; this.name = name; groupType = CometChatConstants.GROUP_TYPE_PUBLIC }
            savedAt = 1735689600L
        })) {
            val vm = CometChatSavedMessagesViewModel(enableListeners = false)
            val app = if (direction == CometChatLayoutDirection.RTL) LayoutDirection.Rtl else LayoutDirection.Ltr
            setThemed {
                Column {
                    CometChatSavedMessages(viewModel = vm, layoutDirection = direction, modifier = Modifier.height(200.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides app) {
                        CometChatGroupMemberListItem(member = member(name, CometChatConstants.SCOPE_ADMIN), onItemClick = {})
                        SearchConversationItem(conversation = searchConversation(name).apply {
                            lastMessage = textMessage(text, name, CometChatConstants.RECEIVER_TYPE_GROUP).apply { receiver = conversationWith }
                        }, onClick = {})
                        SearchMessageItem(message = textMessage(text, name), onClick = {})
                        SearchMessageItem(message = mediaMessage(CometChatConstants.MESSAGE_TYPE_IMAGE, "image/jpeg", "jpg", name, text), onClick = {})
                    }
                }
            }
            composeRule.waitForIdle()
            val timestamp = Regex("""^\d\d \S+, \d{4}$""")
            composeRule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
                .fetchSemanticsNodes().forEach { node ->
                    val shown = node.config[SemanticsProperties.Text].joinToString("") { it.text }
                    if (timestamp.matches(shown)) return@forEach
                    val results = mutableListOf<TextLayoutResult>()
                    node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
                    val layout = results.singleOrNull() ?: return@forEach
                    assertTrue("'$shown' must not be cut (at ${node.boundsInRoot})", (0 until layout.lineCount).none { layout.isLineEllipsized(it) })
                }
        }
    }

    @Test fun shortArabicTexts_inAnLtrRow_areNotCut() =
        assertNoShortTextIsCut(CometChatLayoutDirection.LTR, "جورج آلان", "هذا عنوان عشاء يوم الجمعة.")

    @Test fun shortEnglishTexts_inAnRtlRow_areNotCut() =
        assertNoShortTextIsCut(CometChatLayoutDirection.RTL, "S.H.I.E.L.D.", "See you at six!")

    @Test
    fun longEnglishName_inAnRtlRow_readsLeftToRight_cutAtItsEnd_savedAndPinned() {
        withMessagesRequest(listOf(textMessage("Hello there!", "Bob", CometChatConstants.RECEIVER_TYPE_GROUP).apply {
            receiver = Group().apply { guid = "g1"; name = longName; groupType = CometChatConstants.GROUP_TYPE_PUBLIC }
            savedAt = 1735689600L
        })) {
            val vm = CometChatSavedMessagesViewModel(enableListeners = false)
            setThemed { CometChatSavedMessages(viewModel = vm, layoutDirection = CometChatLayoutDirection.RTL) }
            composeRule.waitForIdle()
            assertLongNameCut(longName)
        }
    }

    @Test
    fun longEnglishName_inAnRtlPinnedHeader_isCutAtItsEnd_andTheDateKeepsItsWidth() = withMessagesRequest(
        listOf(textMessage("Hello there!", longName).apply { pinnedAt = 1735689600L; pinnedBy = "me" })
    ) {
        val vm = CometChatPinnedMessagesViewModel(enableListeners = false).apply { configure(uid = "u1", guid = null) }
        setThemed { CometChatPinnedMessages(viewModel = vm, layoutDirection = CometChatLayoutDirection.RTL) }
        composeRule.waitForIdle()
        assertLongNameCut(longName)
        val date = composeRule.onNodeWithText("01/01/25", useUnmergedTree = true).textLayout()
        assertEquals("the date stays on one line", 1, date.lineCount)
        assertTrue("the date is not cut", !date.isLineEllipsized(0))
    }

    /** Short titles with punctuation fit and are not cut in an RTL row (see shortTitlesWithPunctuation_*). */
    @Test
    fun shortTitlesWithPunctuation_inTheNewRtlRows_areNotCut() {
        inDirection(LayoutDirection.Rtl) {
            Column {
                CometChatGroupMemberListItem(member = member("S.H.I.E.L.D.", CometChatConstants.SCOPE_ADMIN), onItemClick = {})
                SearchConversationItem(conversation = searchConversation("A.B.C.D.E.F."), onClick = {})
                SearchMessageItem(message = textMessage("Hi.", "X.Y.Z.W.V.U."), onClick = {})
            }
        }
        rowTextDirections().keys.forEach { text ->
            val layout = composeRule.onNodeWithText(text, useUnmergedTree = true).textLayout()
            assertTrue("'$text' must not be cut", !layout.isLineEllipsized(0))
        }
    }

    // ── custom title views keep their own direction ─────────────────────────

    @Test
    fun customTitleView_inAnRtlRow_keepsItsOwnDirection() {
        setThemed {
            InKitDirection(CometChatLayoutDirection.RTL) { CometChatUsersListItem(
                user = user("George Alan"), onItemClick = {},
                titleView = { Text("Custom George", style = CometChatTheme.typography.heading4Medium) }
            ) }
        }
        assertEquals(
            "custom title keeps the kit style's own direction (Content, theme/Type.kt)",
            TextDirection.Content,
            directionOf("Custom George")
        )
    }

    // ── the row mirrors: an English name sits at the start (right) of an RTL row ──

    @Test
    fun englishNameInAnRtlRow_sitsAtTheRowsStart_andReadsLeftToRight() {
        setThemed {
            InKitDirection(CometChatLayoutDirection.RTL) { CometChatUsersListItem(user = user("George Alan!"), onItemClick = {}) }
        }
        val node = composeRule.onNodeWithText("George Alan!", useUnmergedTree = true)
        val rowWidth = composeRule.onRoot().fetchSemanticsNode().size.width
        assertTrue("the name sits in the right half of the RTL row", node.fetchSemanticsNode().boundsInRoot.left > rowWidth / 2f)
        assertEquals(ResolvedTextDirection.Ltr, node.textLayout().getParagraphDirection(0))
    }
}
