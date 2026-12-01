package com.cometchat.uikit.core.utils

import android.content.Context
import org.robolectric.RuntimeEnvironment
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.Action
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * ENG-57300: [GroupActionText] builds each group-member action from one translated template,
 * with the names isolated (FSI U+2068 … PDI U+2069).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GroupActionTextTest {

    private val context: Context get() = RuntimeEnvironment.getApplication()

    // ── A2: English, the 9 cases ──────────────────────────────────────────

    @Test fun en_joined() = assertBuilt("${A} joined", groupMember(ACTION_JOINED))
    @Test fun en_left() = assertBuilt("${A} left", groupMember(ACTION_LEFT))
    @Test fun en_added() = assertBuilt("${A} added ${G}", groupMember(ACTION_ADDED))
    @Test fun en_kicked() = assertBuilt("${A} removed ${G}", groupMember(ACTION_KICKED))
    @Test fun en_banned() = assertBuilt("${A} banned ${G}", groupMember(ACTION_BANNED))
    @Test fun en_unbanned() = assertBuilt("${A} unbanned ${G}", groupMember(ACTION_UNBANNED))
    @Test fun en_madeAdmin() = assertBuilt("${A} made ${G} admin", scope(CometChatConstants.SCOPE_ADMIN))
    @Test fun en_madeModerator() = assertBuilt("${A} made ${G} moderator", scope(CometChatConstants.SCOPE_MODERATOR))
    @Test fun en_madeParticipant() = assertBuilt("${A} made ${G} participant", scope(CometChatConstants.SCOPE_PARTICIPANT))

    @Test fun en_scopeIsCaseInsensitive() = assertBuilt("${A} made ${G} admin", scope("ADMIN"))

    // ── A3: Arabic, the 9 cases, Latin names isolated ─────────────────────

    @Test @Config(qualifiers = "ar") fun ar_joined() = assertBuilt("${A} انضم", groupMember(ACTION_JOINED))
    @Test @Config(qualifiers = "ar") fun ar_left() = assertBuilt("${A} غادر", groupMember(ACTION_LEFT))
    @Test @Config(qualifiers = "ar") fun ar_added() = assertBuilt("${A} أضاف ${G}", groupMember(ACTION_ADDED))
    @Test @Config(qualifiers = "ar") fun ar_kicked() = assertBuilt("${A} أزال ${G}", groupMember(ACTION_KICKED))
    @Test @Config(qualifiers = "ar") fun ar_banned() = assertBuilt("${A} حظر ${G}", groupMember(ACTION_BANNED))
    @Test @Config(qualifiers = "ar") fun ar_unbanned() = assertBuilt("${A} رفع الحظر عن ${G}", groupMember(ACTION_UNBANNED))
    @Test @Config(qualifiers = "ar") fun ar_madeAdmin() = assertBuilt("${A} جعل ${G} مسؤولًا", scope(CometChatConstants.SCOPE_ADMIN))
    @Test @Config(qualifiers = "ar") fun ar_madeModerator() = assertBuilt("${A} جعل ${G} مشرفًا", scope(CometChatConstants.SCOPE_MODERATOR))
    @Test @Config(qualifiers = "ar") fun ar_madeParticipant() = assertBuilt("${A} جعل ${G} مشاركًا", scope(CometChatConstants.SCOPE_PARTICIPANT))

    // ── A4: everything else returns the server text ───────────────────────

    @Test fun edited_returnsServerText() =
        assertBuilt(SERVER, action(CometChatConstants.ActionKeys.ACTION_TYPE_MESSAGE, CometChatConstants.ActionKeys.ACTION_MESSAGE_EDITED))

    @Test fun deleted_returnsServerText() =
        assertBuilt(SERVER, action(CometChatConstants.ActionKeys.ACTION_TYPE_MESSAGE, CometChatConstants.ActionKeys.ACTION_MESSAGE_DELETED))

    @Test fun unknownAction_returnsServerText() = assertBuilt(SERVER, groupMember("promoted"))

    @Test fun nullAction_returnsServerText() = assertBuilt(SERVER, groupMember(null))

    @Test fun unknownScope_returnsServerText() = assertBuilt(SERVER, scope("owner"))

    @Test fun nullScope_returnsServerText() = assertBuilt(SERVER, scope(null))

    @Test fun nonGroupMemberType_returnsServerText() = assertBuilt(SERVER, action("someOtherType", ACTION_JOINED))

    /** The old dead guard compared `action.action` with groupMember; that must not be built. */
    @Test fun actionKeyGroupMember_isNotTheType() =
        assertBuilt(SERVER, action(CometChatConstants.ActionKeys.ACTION_TYPE_MESSAGE, CometChatConstants.ActionKeys.ACTION_TYPE_GROUP_MEMBER))

    @Test fun nullServerText_returnsEmpty() {
        assertBuilt("", action(CometChatConstants.ActionKeys.ACTION_TYPE_MESSAGE, CometChatConstants.ActionKeys.ACTION_MESSAGE_EDITED, message = null))
        assertBuilt("", groupMember("promoted", message = null))
        assertBuilt("", scope("owner", message = null))
    }

    // ── A5: a missing or empty name the template needs gives the server text ──
    // (Hritika, 17 Nov: fall back rather than build a sentence around a gap; still never an
    // empty isolate pair.)

    @Test fun nullActor_returnsServerText() =
        assertBuilt(SERVER, groupMember(ACTION_ADDED, by = null))

    @Test fun emptyActorName_returnsServerText() =
        assertBuilt(SERVER, groupMember(ACTION_ADDED, by = User().apply { uid = "andrew"; name = "" }))

    @Test fun nullTarget_returnsServerText() =
        assertBuilt(SERVER, scope(CometChatConstants.SCOPE_ADMIN, on = null))

    @Test fun emptyTargetName_returnsServerText() =
        assertBuilt(SERVER, groupMember(ACTION_KICKED, on = User().apply { uid = "george"; name = "" }))

    @Test fun nonUserTarget_returnsServerText() =
        assertBuilt(SERVER, groupMember(ACTION_BANNED, on = Group().apply { guid = "g1"; name = "Team" }))

    @Test fun missingName_nullServerText_returnsEmpty() =
        assertBuilt("", groupMember(ACTION_ADDED, by = null, message = null))

    /** joined and left name only the actor, so a missing target does not matter. */
    @Test fun joinedAndLeft_doNotNeedTheTarget() {
        assertBuilt("${A} joined", groupMember(ACTION_JOINED, on = null))
        assertBuilt("${A} left", groupMember(ACTION_LEFT, on = User().apply { uid = "george"; name = "" }))
    }

    @Test fun joinedAndLeft_missingActor_returnServerText() {
        assertBuilt(SERVER, groupMember(ACTION_JOINED, by = null))
        assertBuilt(SERVER, groupMember(ACTION_LEFT, by = User().apply { uid = "andrew"; name = "" }))
    }

    @Test @Config(qualifiers = "ar") fun ar_missingNames_returnServerText() {
        assertBuilt(SERVER, groupMember(ACTION_ADDED, by = null))
        assertBuilt(SERVER, groupMember(ACTION_ADDED, on = User().apply { uid = "george"; name = "" }))
    }

    /** Review round 1, suggestion 1: no stray ", …" in Turkish. */
    @Test @Config(qualifiers = "tr") fun tr_missingActor_returnsServerText() =
        assertBuilt(SERVER, groupMember(ACTION_ADDED, by = null))

    /** Review round 1, suggestion 1: no stray "…:" in Hungarian. */
    @Test @Config(qualifiers = "hu") fun hu_missingTarget_returnsServerText() =
        assertBuilt(SERVER, groupMember(ACTION_ADDED, on = null))

    @Test fun everyCaseWithAMissingName_returnsServerText_neverAnEmptyIsolatePair() {
        val empty = User().apply { uid = "x"; name = "" }
        val keys = listOf(ACTION_JOINED, ACTION_LEFT, ACTION_ADDED, ACTION_KICKED, ACTION_BANNED, ACTION_UNBANNED)
        val actions = keys.flatMap { k ->
            listOf(groupMember(k, by = null), groupMember(k, by = empty), groupMember(k, by = null, on = null), groupMember(k, by = empty, on = empty))
        } + listOf(CometChatConstants.SCOPE_ADMIN, CometChatConstants.SCOPE_MODERATOR, CometChatConstants.SCOPE_PARTICIPANT)
            .flatMap { s -> listOf(scope(s, by = null), scope(s, on = null), scope(s, by = empty), scope(s, on = empty)) } +
            listOf(ACTION_ADDED, ACTION_KICKED, ACTION_BANNED, ACTION_UNBANNED).flatMap { k -> listOf(groupMember(k, on = null), groupMember(k, on = empty)) }
        actions.forEach { action ->
            val text = GroupActionText.build(context, action)
            assertEquals(SERVER, text)
            assertFalse(text.contains("$FSI$PDI"))
        }
    }

    // ── A6 (ENG-57302): the logged-in user is "You" ──────────────────────

    @Test fun loggedInUserAsActor_saysYou() = asMe("andrew") {
        assertBuilt("You joined", groupMember(ACTION_JOINED))
        assertBuilt("You left", groupMember(ACTION_LEFT))
        assertBuilt("You added ${G}", groupMember(ACTION_ADDED))
        assertBuilt("You removed ${G}", groupMember(ACTION_KICKED))
        assertBuilt("You banned ${G}", groupMember(ACTION_BANNED))
        assertBuilt("You unbanned ${G}", groupMember(ACTION_UNBANNED))
        assertBuilt("You made ${G} admin", scope(CometChatConstants.SCOPE_ADMIN))
        assertBuilt("You made ${G} moderator", scope(CometChatConstants.SCOPE_MODERATOR))
        assertBuilt("You made ${G} participant", scope(CometChatConstants.SCOPE_PARTICIPANT))
    }

    @Test fun loggedInUserAsTarget_saysYou() = asMe("george") {
        assertBuilt("${A} added you", groupMember(ACTION_ADDED))
        assertBuilt("${A} removed you", groupMember(ACTION_KICKED))
        assertBuilt("${A} banned you", groupMember(ACTION_BANNED))
        assertBuilt("${A} unbanned you", groupMember(ACTION_UNBANNED))
        assertBuilt("${A} made you admin", scope(CometChatConstants.SCOPE_ADMIN))
        assertBuilt("${A} made you moderator", scope(CometChatConstants.SCOPE_MODERATOR))
        assertBuilt("${A} made you participant", scope(CometChatConstants.SCOPE_PARTICIPANT))
    }

    @Test @Config(qualifiers = "ar") fun ar_loggedInUser_saysYou() {
        asMe("andrew") {
            assertBuilt("انضممت", groupMember(ACTION_JOINED))
            assertBuilt("أضفت ${G}", groupMember(ACTION_ADDED))
            assertBuilt("جعلت ${G} مسؤولًا", scope(CometChatConstants.SCOPE_ADMIN))
        }
        asMe("george") {
            assertBuilt("${A} أضافك", groupMember(ACTION_ADDED))
            assertBuilt("${A} جعلك مسؤولًا", scope(CometChatConstants.SCOPE_ADMIN))
        }
    }

    /** "You" needs no name of its own, so an unnamed logged-in actor still builds. */
    @Test fun youAsActor_doesNotNeedItsOwnName() = asMe("andrew") {
        val unnamedMe = User().apply { uid = "andrew"; name = "" }
        assertBuilt("You joined", groupMember(ACTION_JOINED, by = unnamedMe))
        assertBuilt("You added ${G}", groupMember(ACTION_ADDED, by = unnamedMe))
    }

    @Test fun youAsActor_missingTarget_returnsServerText() = asMe("andrew") {
        assertBuilt(SERVER, groupMember(ACTION_ADDED, on = null))
        assertBuilt(SERVER, scope(CometChatConstants.SCOPE_ADMIN, on = User().apply { uid = "george"; name = "" }))
    }

    @Test fun youAsTarget_missingActor_returnsServerText() = asMe("george") {
        assertBuilt(SERVER, groupMember(ACTION_ADDED, by = null))
        assertBuilt(SERVER, groupMember(ACTION_KICKED, by = User().apply { uid = "andrew"; name = "" }))
    }

    /** joined and left have no target, so a logged-in target never turns them into "you". */
    @Test fun joinedAndLeft_loggedInTarget_keepTheActorName() = asMe("george") {
        assertBuilt("${A} joined", groupMember(ACTION_JOINED))
        assertBuilt("${A} left", groupMember(ACTION_LEFT))
    }

    @Test fun loggedInUserIsBoth_actorSentenceWins() = asMe("andrew") {
        val me = User().apply { uid = "andrew"; name = ACTOR }
        assertBuilt("You added ${A}", groupMember(ACTION_ADDED, on = me))
    }

    @Test fun someoneElseLoggedIn_namesBoth() = asMe("someone") {
        assertBuilt("${A} added ${G}", groupMember(ACTION_ADDED))
    }

    @Test fun nobodyLoggedIn_namesBoth() = asMe(null) {
        assertBuilt("${A} added ${G}", groupMember(ACTION_ADDED))
        assertBuilt("${A} joined", groupMember(ACTION_JOINED))
    }

    private fun asMe(uid: String?, block: () -> Unit) {
        val me = uid?.let { User().apply { this.uid = it; name = "Me" } }
        Mockito.mockStatic(CometChat::class.java).use { cc ->
            cc.`when`<User> { CometChat.getLoggedInUser() }.thenReturn(me)
            block()
        }
    }

    // ── helpers ───────────────────────────────────────────────────────────

    private fun assertBuilt(expected: String, action: Action) =
        assertEquals(expected, GroupActionText.build(context, action))

    private fun action(
        type: String?,
        key: String?,
        by: User? = User().apply { uid = "andrew"; name = ACTOR },
        on: com.cometchat.chat.models.AppEntity? = User().apply { uid = "george"; name = TARGET },
        newScope: String? = null,
        message: String? = SERVER,
    ): Action = Action().apply {
        this.type = type
        this.action = key
        actionBy = by
        actionOn = on
        this.newScope = newScope
        this.message = message
    }

    private fun groupMember(
        key: String?,
        by: User? = User().apply { uid = "andrew"; name = ACTOR },
        on: com.cometchat.chat.models.AppEntity? = User().apply { uid = "george"; name = TARGET },
        message: String? = SERVER,
    ) = action(CometChatConstants.ActionKeys.ACTION_TYPE_GROUP_MEMBER, key, by, on, message = message)

    private fun scope(
        newScope: String?,
        by: User? = User().apply { uid = "andrew"; name = ACTOR },
        on: com.cometchat.chat.models.AppEntity? = User().apply { uid = "george"; name = TARGET },
        message: String? = SERVER,
    ) = action(CometChatConstants.ActionKeys.ACTION_TYPE_GROUP_MEMBER, CometChatConstants.ActionKeys.ACTION_SCOPE_CHANGED, by, on, newScope, message)

    private companion object {
        const val FSI = "\u2068"
        const val PDI = "\u2069"
        const val ACTOR = "Andrew Joseph"
        const val TARGET = "George Alan"
        const val A = "$FSI$ACTOR$PDI"
        const val G = "$FSI$TARGET$PDI"
        const val SERVER = "Andrew Joseph added George Alan"
        const val ACTION_JOINED = CometChatConstants.ActionKeys.ACTION_JOINED
        const val ACTION_LEFT = CometChatConstants.ActionKeys.ACTION_LEFT
        const val ACTION_ADDED = CometChatConstants.ActionKeys.ACTION_MEMBER_ADDED
        const val ACTION_KICKED = CometChatConstants.ActionKeys.ACTION_KICKED
        const val ACTION_BANNED = CometChatConstants.ActionKeys.ACTION_BANNED
        const val ACTION_UNBANNED = CometChatConstants.ActionKeys.ACTION_UNBANNED
    }
}
