package com.cometchat.uikit.core.utils

import android.content.Context
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.Action
import com.cometchat.chat.models.User
import com.cometchat.uikit.core.R

/**
 * Builds the translated, full-sentence text of a group-member action, such as
 * "Andrew added George" or "Andrew made George admin".
 *
 * Each sentence comes from one template with positional arguments
 * (`cometchat_group_action_*`), so translators can reorder the names. The names are wrapped in
 * FSI … PDI isolates so a Latin name stays intact inside an Arabic sentence.
 *
 * Rules:
 * - Only an action whose message **type** is `groupMember` is built here. Every other action
 *   (edited and deleted are type `message`), an unknown action and an unknown scope return the
 *   server text, `action.message`, or "" when that is null.
 * - When the logged-in user is the actor or the target, a "You" sentence is used instead
 *   ("You added George", "Andrew made you admin"). These are their own templates
 *   (`cometchat_group_action_you_*` / `cometchat_group_action_*_you`) because the verb changes
 *   with the person in many languages. If the user is both, the actor sentence wins.
 * - If the template needs a name (the actor unless it is "You"; the target, unless it is "You", for
 *   every action except joined and left) and that name is missing or empty, the server text is returned instead, so no sentence
 *   is built around a gap and there is never an empty isolate pair.
 */
public object GroupActionText {

    /**
     * Returns the text to show for [action], in the locale of [context].
     */
    @JvmStatic
    public fun build(context: Context, action: Action): String {
        val fallback = action.message ?: ""
        if (!CometChatConstants.ActionKeys.ACTION_TYPE_GROUP_MEMBER.equals(action.type, ignoreCase = true)) {
            return fallback
        }
        val template = templateFor(action.action, action.newScope) ?: return fallback
        val actor = action.actionBy as? User
        val target = action.actionOn as? User
        val needsTarget = template !in ACTOR_ONLY_TEMPLATES
        val me = loggedInUid()
        val text = when {
            me != null && actor?.uid == me -> {
                val youTemplate = YOU_AS_ACTOR.getValue(template)
                if (!needsTarget) {
                    context.getString(youTemplate)
                } else {
                    if (target?.name.isNullOrEmpty()) return fallback
                    context.getString(youTemplate, target?.name.bidiIsolated())
                }
            }
            me != null && needsTarget && target?.uid == me -> {
                if (actor?.name.isNullOrEmpty()) return fallback
                context.getString(YOU_AS_TARGET.getValue(template), actor?.name.bidiIsolated())
            }
            else -> {
                if (actor?.name.isNullOrEmpty()) return fallback
                if (needsTarget && target?.name.isNullOrEmpty()) return fallback
                context.getString(template, actor?.name.bidiIsolated(), target?.name.bidiIsolated())
            }
        }
        return text.replace(REPEATED_SPACES, " ").trim()
    }

    /** The logged-in user's uid, or null when nobody is logged in or the SDK is not ready. */
    private fun loggedInUid(): String? =
        runCatching { CometChat.getLoggedInUser()?.uid }.getOrNull()?.takeIf { it.isNotEmpty() }

    /** Templates that name only the actor; every other template also needs the target. */
    private val ACTOR_ONLY_TEMPLATES = setOf(
        R.string.cometchat_group_action_joined,
        R.string.cometchat_group_action_left,
    )

    /** The "You …" sentence for each template, used when the logged-in user is the actor. */
    private val YOU_AS_ACTOR = mapOf(
        R.string.cometchat_group_action_joined to R.string.cometchat_group_action_you_joined,
        R.string.cometchat_group_action_left to R.string.cometchat_group_action_you_left,
        R.string.cometchat_group_action_added to R.string.cometchat_group_action_you_added,
        R.string.cometchat_group_action_kicked to R.string.cometchat_group_action_you_kicked,
        R.string.cometchat_group_action_banned to R.string.cometchat_group_action_you_banned,
        R.string.cometchat_group_action_unbanned to R.string.cometchat_group_action_you_unbanned,
        R.string.cometchat_group_action_made_admin to R.string.cometchat_group_action_you_made_admin,
        R.string.cometchat_group_action_made_moderator to R.string.cometchat_group_action_you_made_moderator,
        R.string.cometchat_group_action_made_participant to R.string.cometchat_group_action_you_made_participant,
    )

    /** The "… you" sentence for each template that has a target, used when the logged-in user is it. */
    private val YOU_AS_TARGET = mapOf(
        R.string.cometchat_group_action_added to R.string.cometchat_group_action_added_you,
        R.string.cometchat_group_action_kicked to R.string.cometchat_group_action_kicked_you,
        R.string.cometchat_group_action_banned to R.string.cometchat_group_action_banned_you,
        R.string.cometchat_group_action_unbanned to R.string.cometchat_group_action_unbanned_you,
        R.string.cometchat_group_action_made_admin to R.string.cometchat_group_action_made_you_admin,
        R.string.cometchat_group_action_made_moderator to R.string.cometchat_group_action_made_you_moderator,
        R.string.cometchat_group_action_made_participant to R.string.cometchat_group_action_made_you_participant,
    )

    private val REPEATED_SPACES = Regex(" {2,}")

    private fun templateFor(actionKey: String?, newScope: String?): Int? =
        when (actionKey) {
            CometChatConstants.ActionKeys.ACTION_JOINED -> R.string.cometchat_group_action_joined
            CometChatConstants.ActionKeys.ACTION_LEFT -> R.string.cometchat_group_action_left
            CometChatConstants.ActionKeys.ACTION_MEMBER_ADDED -> R.string.cometchat_group_action_added
            CometChatConstants.ActionKeys.ACTION_KICKED -> R.string.cometchat_group_action_kicked
            CometChatConstants.ActionKeys.ACTION_BANNED -> R.string.cometchat_group_action_banned
            CometChatConstants.ActionKeys.ACTION_UNBANNED -> R.string.cometchat_group_action_unbanned
            CometChatConstants.ActionKeys.ACTION_SCOPE_CHANGED -> when (newScope?.lowercase()) {
                CometChatConstants.SCOPE_ADMIN -> R.string.cometchat_group_action_made_admin
                CometChatConstants.SCOPE_MODERATOR -> R.string.cometchat_group_action_made_moderator
                CometChatConstants.SCOPE_PARTICIPANT -> R.string.cometchat_group_action_made_participant
                else -> null
            }
            else -> null
        }
}
