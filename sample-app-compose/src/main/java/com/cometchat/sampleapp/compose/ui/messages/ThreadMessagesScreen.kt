package com.cometchat.sampleapp.compose.ui.messages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.exceptions.CometChatException
import com.cometchat.chat.models.BaseMessage
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.User
import com.cometchat.sampleapp.compose.navigation.RouteEntities
import com.cometchat.sampleapp.compose.R
import com.cometchat.uikit.compose.presentation.messagecomposer.ui.CometChatMessageComposer
import com.cometchat.uikit.compose.presentation.messagelist.ui.CometChatMessageList
import com.cometchat.uikit.compose.presentation.threadheader.ui.CometChatThreadHeader
import com.cometchat.uikit.compose.presentation.threadheader.ui.ThreadSubscriptionBell
import com.cometchat.uikit.core.formatter.RichTextFormat

/**
 * Thread messages screen composable for displaying thread replies.
 *
 * This screen displays thread replies using CometChat UI Kit components:
 * - CometChatThreadHeader: Shows the parent message
 * - CometChatMessageList: Displays thread replies
 * - CometChatMessageComposer: Allows composing thread replies
 *
 * ## Features:
 * - Display parent message context
 * - Real-time thread reply updates
 * - Support for all message types in replies
 *
 * ## Usage:
 * ```kotlin
 * ThreadMessagesScreen(
 *     parentMessageId = 12345,
 *     onBackPress = { navController.popBackStack() }
 * )
 * ```
 *
 * @param parentMessageId The ID of the parent message
 * @param onBackPress Callback when back button is pressed
 *
 * Validates: Requirements 6.9
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadMessagesScreen(
    parentMessageId: Long,
    goToMessageId: Long? = null,
    onBackPress: () -> Unit
) {
    // State for parent message and receiver
    var parentMessage by remember { mutableStateOf<BaseMessage?>(null) }
    var user by remember { mutableStateOf<User?>(null) }
    var group by remember { mutableStateOf<Group?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    // Load parent message
    LaunchedEffect(parentMessageId) {
        isLoading = true
        // Two-phase read (BEH-READ-35): the first phase to land (cached, else server) sets the parent
        // and resolves the user/group once; the server's parent then replaces a cached one. An
        // offline error after the cached phase keeps the thread open on the cached parent.
        CometChat.getMessageDetails(parentMessageId, object : CometChat.MessageDetailsListener() {
            private var parentResolved = false

            override fun onCachedMessage(message: BaseMessage?) {
                message?.let { onParent(it) }
            }

            override fun onServerMessage(message: BaseMessage?) {
                // A server phase without a parent ends like an error.
                if (message != null) {
                    onParent(message)
                } else {
                    onError(CometChatException("ERR_NO_VALUE", "The server returned no message"))
                }
            }

            private fun onParent(message: BaseMessage) {
                parentMessage = message
                if (parentResolved) return
                parentResolved = true
                // Load receiver based on message type: the copy the calling screen held, else the server's
                when (message.receiverType) {
                    CometChatConstants.RECEIVER_TYPE_USER -> {
                        // The other person in the 1:1 chat: the receiver, or the sender when the
                        // parent came from them (then the receiver is the logged-in user).
                        val loggedInUid = CometChat.getLoggedInUser()?.uid
                        val peerUid = if (message.receiverUid == loggedInUid) message.sender?.uid ?: message.receiverUid else message.receiverUid
                        RouteEntities.getUser(peerUid, object : CometChat.CallbackListener<User>() {
                            override fun onSuccess(fetchedUser: User) {
                                user = fetchedUser
                                isLoading = false
                            }

                            override fun onError(e: CometChatException) {
                                isLoading = false
                            }
                        })
                    }
                    CometChatConstants.RECEIVER_TYPE_GROUP -> {
                        RouteEntities.getGroup(message.receiverUid, object : CometChat.CallbackListener<Group>() {
                            override fun onSuccess(fetchedGroup: Group) {
                                group = fetchedGroup
                                isLoading = false
                            }

                            override fun onError(e: CometChatException) {
                                isLoading = false
                            }
                        })
                    }
                    else -> {
                        isLoading = false
                    }
                }
            }

            override fun onError(e: CometChatException) {
                if (parentResolved) return
                isLoading = false
            }
        })
    }

    // Show content when data is loaded
    if (!isLoading && parentMessage != null && (user != null || group != null)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                // Pad for the navigation bar as well as the IME: MainActivity goes
                // edge-to-edge, so without this the composer's send button renders
                // behind the nav bar and taps land on the system gesture area
                // instead. Matches master-app-compose's ThreadMessageScreen.
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Top App Bar with back navigation
            TopAppBar(
                title = { Text(stringResource(R.string.app_thread)) },
                navigationIcon = {
                    IconButton(onClick = onBackPress) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(com.cometchat.uikit.compose.R.string.cometchat_a11y_back)
                        )
                    }
                },
                actions = {
                    // Thread-subscription bell lives in the title bar (Figma / Flutter parity), not
                    // beside the reply count. The bell hides itself outside a group and when the
                    // feature is off, so it needs no gate here.
                    ThreadSubscriptionBell(parentMessage = parentMessage!!)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )

            // Thread Header - shows parent message
            CometChatThreadHeader(
                modifier = Modifier.fillMaxWidth(),
                parentMessage = parentMessage!!,
                // The bell lives in the title bar above, so hide the reply-bar bell (only one shows).
                hideThreadSubscription = true
            )

            // Message List - displays thread replies
            CometChatMessageList(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                user = user,
                group = group,
                // The whole parent, not just its id: the list stamps realtime replies from it.
                parentMessage = parentMessage!!,
                goToMessageId = goToMessageId,
                // Enable real-time updates
                scrollToBottomOnNewMessage = true,
                // Hide thread option in thread view (no nested threads)
                hideReplyInThreadOption = true
            )

            // Message Composer - for composing thread replies
            CometChatMessageComposer(
                modifier = Modifier.fillMaxWidth(),
                user = user,
                group = group,
                parentMessageId = parentMessageId.toLong(),
                enableRichTextFormatting = true,
                // Enable all rich-text formats so the formatting toolbar is shown, matching the
                // main messages screen and the master app's thread screen.
                enabledFormats = RichTextFormat.entries.toSet(),
                // Enable all attachment types. The three option flags default to true
                // (hidden), so they have to be set explicitly -- hideAttachmentButton only
                // controls the button itself.
                hideAttachmentButton = false,
                hideVoiceRecordingButton = false,
                hideSendButton = false,
                hidePollOption = false,
                hideCollaborativeDocumentOption = false,
                hideCollaborativeWhiteboardOption = false
            )
        }
    }
}
