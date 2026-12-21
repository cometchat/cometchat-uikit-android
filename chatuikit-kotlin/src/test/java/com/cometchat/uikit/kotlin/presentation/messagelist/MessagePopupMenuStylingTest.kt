package com.cometchat.uikit.kotlin.presentation.messagelist

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.core.testutils.MockFactory
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.BubbleStyles
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.CometChatMessageBubble
import com.cometchat.uikit.kotlin.presentation.messagelist.style.CometChatMessageListStyle
import com.cometchat.uikit.kotlin.presentation.messagelist.ui.CometChatMessageList
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.CometChatMessageBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.imagebubble.CometChatImageBubble
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.imagesbubble.CometChatImagesBubble
import com.cometchat.chat.models.Attachment
import com.cometchat.chat.models.MediaMessage
import android.view.View
import android.view.ViewGroup
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.textbubble.CometChatTextBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.popupmenu.CometChatPopupMenuStyle
import com.google.android.material.card.MaterialCardView
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.annotation.Config

/**
 * Views: the long-press preview bubble takes the list's incoming/outgoing styles, and the options
 * card takes [CometChatPopupMenuStyle] (`messageOptionSheetStyle`).
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class MessagePopupMenuStylingTest {

    private companion object {
        const val YELLOW = 0xFFFFD600.toInt()
        const val SLATE = 0xFF263238.toInt()
        const val ME = "me"
    }

    private fun withContext(block: (Context) -> Unit) {
        Mockito.mockStatic(CometChat::class.java).use { cometChat ->
            cometChat.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(User().apply { uid = ME; name = "Me" })
            val scenario = ActivityScenario.launch(ComponentActivity::class.java)
            scenario.onActivity { activity ->
                activity.setTheme(R.style.CometChatTheme_DayNight)
                block(activity)
            }
            scenario.close()
        }
    }

    private fun ownText() =
        TextMessage("user-2", "Plain", CometChatConstants.RECEIVER_TYPE_USER).apply {
            id = 1L
            sender = User(ME, "Me")
            sentAt = MockFactory.FIXED_SENT_AT
        }

    private fun CometChatMessageBubble.cardColor(): Int =
        findViewById<MaterialCardView>(R.id.message_bubble).cardBackgroundColor.defaultColor

    private fun bubbleStyles(): BubbleStyles = BubbleStyles()

    @Test
    fun preview_codeSetOutgoingTextStyle_isApplied() = withContext { context ->
        val outgoing = CometChatMessageBubbleStyle.outgoing(context)
            .copy(textBubbleStyle = CometChatTextBubbleStyle.outgoing(context).copy(backgroundColor = YELLOW))
        val popup = CometChatMessagePopupMenu(context, 0)
        popup.setBubbleStyling(incoming = null, outgoing = outgoing, bubbleStyles = bubbleStyles())
        val bubble = CometChatMessageBubble(context)
        popup.configureMessagePreview(bubble, ownText())
        assertEquals(YELLOW, bubble.cardColor())
    }

    @Test
    fun preview_stylingIsReappliedOnEveryLongPress() = withContext { context ->
        val outgoing = CometChatMessageBubbleStyle.outgoing(context)
            .copy(textBubbleStyle = CometChatTextBubbleStyle.outgoing(context).copy(backgroundColor = YELLOW))
        val popup = CometChatMessagePopupMenu(context, 0)
        popup.setBubbleStyling(incoming = null, outgoing = outgoing, bubbleStyles = bubbleStyles())
        // A fresh preview bubble is inflated for each long-press; the stored styling must reach each one.
        repeat(2) {
            val bubble = CometChatMessageBubble(context)
            popup.configureMessagePreview(bubble, ownText())
            assertEquals(YELLOW, bubble.cardColor())
        }
    }

    @Test
    fun preview_withoutStyling_matchesThemeDefault() = withContext { context ->
        val popup = CometChatMessagePopupMenu(context, 0)
        val bubble = CometChatMessageBubble(context)
        popup.configureMessagePreview(bubble, ownText())
        assertEquals(CometChatMessageBubbleStyle.outgoing(context).backgroundColor, bubble.cardColor())
    }

    @Test
    fun popup_objectStyle_overridesTheme() = withContext { context ->
        val popup = CometChatMessagePopupMenu(context, 0)
        popup.setStyle(CometChatPopupMenuStyle(backgroundColor = SLATE, cornerRadius = 4))
        val snapshot = popup.menuStyleSnapshot()
        assertEquals(SLATE, snapshot.backgroundColor)
        assertEquals(4, snapshot.cornerRadius)
    }

    @Test
    fun popup_zeroFields_keepThemeValues() = withContext { context ->
        val popup = CometChatMessagePopupMenu(context, 0)
        val before = popup.menuStyleSnapshot()
        popup.setStyle(CometChatPopupMenuStyle())
        assertEquals(before, popup.menuStyleSnapshot())
    }

    // ---- The default theme must not change the options card ----

    @Test
    fun list_defaultTheme_leavesOptionsCardAsBarePopup() = withContext { context ->
        val bare = CometChatMessagePopupMenu(context, 0).menuStyleSnapshot()
        val list = CometChatMessageList(context)
        assertEquals(bare, list.messagePopupMenuForTesting()!!.menuStyleSnapshot())
    }

    @Test
    fun list_codeSetOptionSheetStyle_stillOverrides() = withContext { context ->
        val list = CometChatMessageList(context)
        list.setStyle(
            CometChatMessageListStyle.default(context)
                .copy(messageOptionSheetStyle = CometChatPopupMenuStyle(backgroundColor = SLATE, itemStartIconTint = YELLOW))
        )
        val snapshot = list.messagePopupMenuForTesting()!!.menuStyleSnapshot()
        assertEquals(SLATE, snapshot.backgroundColor)
        assertEquals(YELLOW, snapshot.itemStartIconTint)
    }

    private fun CometChatMessageList.setOptionSheetStyle(style: CometChatPopupMenuStyle?) =
        setStyle(CometChatMessageListStyle.default(context).copy(messageOptionSheetStyle = style))

    @Test
    fun list_clearingTheOptionSheetStyle_restoresTheThemeLook() = withContext { context ->
        val list = CometChatMessageList(context)
        val themed = list.messagePopupMenuForTesting()!!.menuStyleSnapshot()
        list.setOptionSheetStyle(
            CometChatPopupMenuStyle(
                elevation = 9, cornerRadius = 4, backgroundColor = SLATE, itemTextColor = YELLOW, itemTextAppearance = 7,
                strokeColor = YELLOW, strokeWidth = 3, itemStartIconTint = YELLOW, itemEndIconTint = YELLOW
            )
        )
        list.setOptionSheetStyle(null)
        assertEquals(themed, list.messagePopupMenuForTesting()!!.menuStyleSnapshot())
    }

    @Test
    fun list_replacingTheOptionSheetStyle_dropsTheOldValues() = withContext { context ->
        val list = CometChatMessageList(context)
        val themed = list.messagePopupMenuForTesting()!!.menuStyleSnapshot()
        list.setOptionSheetStyle(CometChatPopupMenuStyle(backgroundColor = SLATE, strokeWidth = 3))
        list.setOptionSheetStyle(CometChatPopupMenuStyle(itemTextColor = YELLOW))
        assertEquals(themed.copy(itemTextColor = YELLOW), list.messagePopupMenuForTesting()!!.menuStyleSnapshot())
    }

    @Test
    fun popup_objectStyle_fallsBackToTheStyleItWasCreatedWith() = withContext { context ->
        val popup = CometChatMessagePopupMenu(context, R.style.CometChatPopupMenuStyle)
        val created = popup.menuStyleSnapshot()
        popup.setStyle(CometChatPopupMenuStyle(backgroundColor = SLATE))
        popup.setStyle(CometChatPopupMenuStyle())
        assertEquals(created, popup.menuStyleSnapshot())
    }

    // ---- The preview follows the row's multi-attachment flag ----

    private fun multiImage() =
        MediaMessage("user-2", null as java.io.File?, CometChatConstants.MESSAGE_TYPE_IMAGE, CometChatConstants.RECEIVER_TYPE_USER).apply {
            id = 7L
            sender = User(ME, "Me")
            sentAt = MockFactory.FIXED_SENT_AT
            attachment = Attachment().apply {
                fileUrl = "https://example.com/a.jpg"
                fileMimeType = "image/jpeg"
                fileName = "a.jpg"
            }
        }

    private fun <T : View> findFirst(root: View, type: Class<T>): T? {
        if (type.isInstance(root)) return type.cast(root)
        if (root is ViewGroup) for (i in 0 until root.childCount) findFirst(root.getChildAt(i), type)?.let { return it }
        return null
    }

    @Test
    fun preview_defaultList_usesTheGridLikeItsRow() = withContext { context ->
        val list = CometChatMessageList(context)
        val bubble = CometChatMessageBubble(context)
        list.messagePopupMenuForTesting()!!.configureMessagePreview(bubble, multiImage())
        assertNotNull(findFirst(bubble, CometChatImagesBubble::class.java))
        assertNull(findFirst(bubble, CometChatImageBubble::class.java))
    }

    @Test
    fun preview_listWithMultipleAttachmentsOff_usesSingleBubble() = withContext { context ->
        val list = CometChatMessageList(context)
        list.setEnableMultipleAttachments(false)
        val bubble = CometChatMessageBubble(context)
        list.messagePopupMenuForTesting()!!.configureMessagePreview(bubble, multiImage())
        assertNull(findFirst(bubble, CometChatImagesBubble::class.java))
        assertNotNull(findFirst(bubble, CometChatImageBubble::class.java))
    }

    @Test
    fun preview_listHidingReactions_hidesThemInThePreview() = withContext { context ->
        val list = CometChatMessageList(context)
        list.setReactionVisibility(View.GONE)
        val bubble = CometChatMessageBubble(context)
        list.messagePopupMenuForTesting()!!.configureMessagePreview(bubble, ownText())
        assertEquals(View.GONE, bubble.getReactionVisibility())
    }
}
