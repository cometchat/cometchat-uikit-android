package com.cometchat.sampleapp.compose.push.appflow.dialogs

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cometchat.chat.core.BannedGroupMembersRequest
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.exceptions.CometChatException
import com.cometchat.chat.models.Action
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.GroupMember
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.R
import com.cometchat.uikit.compose.presentation.shared.defaultstates.CometChatEmptyState
import com.cometchat.uikit.compose.presentation.shared.defaultstates.CometChatErrorState
import com.cometchat.uikit.compose.presentation.users.ui.CometChatUsersListItem
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.events.CometChatEvents
import com.cometchat.uikit.core.events.CometChatGroupEvent
import com.cometchat.sampleapp.compose.push.R as AppR

/**
 * Dialog for viewing and managing banned members.
 *
 * @param group The group to show banned members for
 * @param onDismiss Callback when dialog is dismissed
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BannedMembersDialog(
    group: Group,
    onDismiss: () -> Unit
) {
    val backgroundColor = CometChatTheme.colorScheme.backgroundColor1
    val textColorPrimary = CometChatTheme.colorScheme.textColorPrimary
    
    var bannedMembers by remember { mutableStateOf<List<GroupMember>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    // ENG-39698: BannedGroupMembersRequest serves a stale local cache after an unban, so a
    // just-unbanned member can reappear on a refetch. Track members unbanned this session and
    // filter them out; a re-ban clears the uid so a genuinely re-banned member shows again.
    val unbannedUids = remember { mutableSetOf<String>() }
    // With offline on, a read that fails offline with nothing shown is the offline state, and it
    // reads again once on reconnect; any other failure is the error state. Offline off keeps
    // today's screen.
    val offlineOn = remember { runCatching { CometChat.isOfflineEnabled() }.getOrDefault(false) }
    var offlineError by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableStateOf(0) }

    // Fetch banned members — two-phase: a non-empty cached page paints first, the server page
    // replaces it. An error after a cached paint keeps the cached rows (offline).
    LaunchedEffect(group, reloadKey) {
        var cachedShown = false
        fetchBannedMembers(
            group = group,
            onCached = { members ->
                cachedShown = true
                bannedMembers = members.filter { it.uid !in unbannedUids }
                isLoading = false
            },
            onSuccess = { members ->
                bannedMembers = members.filter { it.uid !in unbannedUids }
                error = null
                isLoading = false
            },
            onError = { exception ->
                if (!cachedShown) {
                    offlineError = exception.code == CometChatConstants.Errors.ERROR_INTERNET_UNAVAILABLE
                    error = exception.message
                    isLoading = false
                }
            }
        )
    }

    // The offline state reloads once when the connection returns.
    val showError = offlineOn && error != null && bannedMembers.isEmpty()
    val reloadOnConnect = showError && offlineError
    DisposableEffect(group, reloadOnConnect) {
        val listenerId = "BannedMembersDialog_reconnect_${group.guid}"
        if (reloadOnConnect) {
            CometChat.addConnectionListener(listenerId, object : CometChat.ConnectionListener {
                override fun onConnected() {
                    CometChat.removeConnectionListener(listenerId)
                    error = null
                    isLoading = true
                    reloadKey++
                }
                override fun onConnecting() = Unit
                override fun onDisconnected() = Unit
                override fun onFeatureThrottled() = Unit
                override fun onConnectionError(e: CometChatException?) = Unit
            })
        }
        onDispose { if (reloadOnConnect) CometChat.removeConnectionListener(listenerId) }
    }

    // ENG-39698: keep the list live for bans/unbans done through the kit (this user) and
    // elsewhere (another admin/device). The UIKit event bus fires immediately; the SDK group
    // listener covers out-of-app changes.
    LaunchedEffect(group) {
        CometChatEvents.groupEvents.collect { event ->
            when (event) {
                is CometChatGroupEvent.MemberBanned ->
                    if (event.group.guid == group.guid) {
                        unbannedUids.remove(event.user.uid)
                        fetchBannedMembers(group, onSuccess = { members ->
                            bannedMembers = members.filter { it.uid !in unbannedUids }
                        }, onError = {})
                    }
                is CometChatGroupEvent.MemberUnbanned ->
                    if (event.group.guid == group.guid) {
                        unbannedUids.add(event.user.uid)
                        bannedMembers = bannedMembers.filter { it.uid != event.user.uid }
                    }
                else -> {}
            }
        }
    }
    DisposableEffect(group) {
        val listenerId = "BannedMembersDialog_${group.guid}"
        CometChat.addGroupListener(listenerId, object : CometChat.GroupListener() {
            override fun onGroupMemberBanned(action: Action, bannedUser: User, bannedBy: User, bannedFrom: Group) {
                if (bannedFrom.guid == group.guid) {
                    unbannedUids.remove(bannedUser.uid)
                    fetchBannedMembers(group, onSuccess = { members ->
                        bannedMembers = members.filter { it.uid !in unbannedUids }
                    }, onError = {})
                }
            }

            override fun onGroupMemberUnbanned(action: Action, unbannedUser: User, unbannedBy: User, unbannedFrom: Group) {
                if (unbannedFrom.guid == group.guid) {
                    unbannedUids.add(unbannedUser.uid)
                    bannedMembers = bannedMembers.filter { it.uid != unbannedUser.uid }
                }
            }
        })
        onDispose { CometChat.removeGroupListener(listenerId) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.8f)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = backgroundColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(AppR.string.app_banned_members),
                            style = CometChatTheme.typography.heading3Bold,
                            color = textColorPrimary
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                painter = painterResource(id = R.drawable.cometchat_ic_back),
                                contentDescription = stringResource(R.string.cometchat_a11y_back),
                                tint = CometChatTheme.colorScheme.iconTintPrimary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = backgroundColor
                    )
                )
                
                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = CometChatTheme.colorScheme.primary
                            )
                        }
                    }
                    showError && offlineError -> {
                        // Offline with nothing shown: the offline state, no Retry.
                        CometChatEmptyState(
                            title = stringResource(com.cometchat.uikit.core.R.string.cometchat_connect_to_load_members),
                            subtitle = ""
                        )
                    }
                    showError -> {
                        CometChatErrorState(
                            onRetry = {
                                error = null
                                isLoading = true
                                reloadKey++
                            }
                        )
                    }
                    bannedMembers.isEmpty() -> {
                        CometChatEmptyState(
                            title = stringResource(AppR.string.app_no_banned_members),
                            subtitle = stringResource(AppR.string.app_no_banned_members_subtitle)
                        )
                    }
                    else -> {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(bannedMembers, key = { it.uid }) { member ->
                                BannedMemberItem(
                                    member = member,
                                    group = group,
                                    onUnban = {
                                        unbannedUids.add(member.uid)
                                        bannedMembers = bannedMembers.filter { it.uid != member.uid }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Item for displaying a banned member with unban option.
 */
@Composable
private fun BannedMemberItem(
    member: GroupMember,
    group: Group,
    onUnban: () -> Unit
) {
    CometChatUsersListItem(
        user = member,
        onItemClick = { /* No action */ },
        trailingView = {
            IconButton(
                onClick = {
                    unbanMember(
                        group = group,
                        member = member,
                        onSuccess = onUnban,
                        onError = { exception ->
                            Log.e("BannedMembersDialog", "Failed to unban: ${exception.message}")
                        }
                    )
                }
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.cometchat_ic_close),
                    contentDescription = stringResource(R.string.cometchat_unban),
                    tint = CometChatTheme.colorScheme.errorColor
                )
            }
        }
    )
}

/**
 * Fetch banned members from the group with the two-phase read.
 *
 * [onCached] gets a non-empty cached page (an empty one — a cache miss — is skipped, so the caller
 * keeps loading until the server answers); omit it to take the server page only, as the realtime
 * refetches do. Both phases deliver one row per uid.
 */
private fun fetchBannedMembers(
    group: Group,
    onCached: ((List<GroupMember>) -> Unit)? = null,
    onSuccess: (List<GroupMember>) -> Unit,
    onError: (CometChatException) -> Unit
) {
    val request = BannedGroupMembersRequest.BannedGroupMembersRequestBuilder(group.guid)
        .setLimit(30)
        .build()
    
    request.fetchNext(object : CometChat.BannedGroupMemberFetchListener() {
        override fun onCachedBannedGroupMembers(members: List<GroupMember>?) {
            if (onCached == null || members.isNullOrEmpty()) return
            onCached(members.distinctBy { it.uid })
        }

        override fun onServerBannedGroupMembers(members: List<GroupMember>?) {
            onSuccess(members.orEmpty().distinctBy { it.uid })
        }
        
        override fun onError(exception: CometChatException?) {
            exception?.let { onError(it) }
        }
    })
}

/**
 * Unban a member from the group.
 */
private fun unbanMember(
    group: Group,
    member: GroupMember,
    onSuccess: () -> Unit,
    onError: (CometChatException) -> Unit
) {
    CometChat.unbanGroupMember(
        member.uid,
        group.guid,
        object : CometChat.CallbackListener<String>() {
            override fun onSuccess(result: String?) {
                Log.d("BannedMembersDialog", "Member unbanned successfully")
                onSuccess()
            }
            
            override fun onError(exception: CometChatException?) {
                exception?.let { onError(it) }
            }
        }
    )
}
