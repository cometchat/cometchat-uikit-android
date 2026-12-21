package com.cometchat.uikit.compose.presentation.messagelist.ui

import com.cometchat.uikit.compose.presentation.shared.snackbar.KitSnackbar
import com.cometchat.uikit.compose.presentation.shared.utils.localizedString
import com.cometchat.uikit.compose.presentation.shared.snackbar.kitSnackbarHost
import com.cometchat.uikit.compose.presentation.shared.layoutdirection.CometChatOverlayDirection
import com.cometchat.uikit.compose.presentation.shared.layoutdirection.CometChatDirectionRoot
import com.cometchat.uikit.core.CometChatLayoutDirection
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.CompositionLocalProvider
import com.cometchat.uikit.compose.presentation.shared.mediaselection.cometchatFileProviderAuthority
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.LocalEnableMultipleAttachments
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.batchId
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.core.MessagesRequest
import com.cometchat.chat.core.ReactionsRequest
import com.cometchat.chat.exceptions.CometChatException
import com.cometchat.chat.models.BaseMessage
import com.cometchat.chat.models.FlagReason
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.MediaMessage
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.R
import com.cometchat.uikit.compose.presentation.messageinformation.style.CometChatMessageInformationStyle
import com.cometchat.uikit.compose.presentation.messageinformation.ui.CometChatMessageInformation
import com.cometchat.uikit.compose.presentation.messagelist.style.CometChatMessageListStyle
import com.cometchat.uikit.compose.presentation.messagelist.style.CometChatMessagePopupMenuStyle
import com.cometchat.uikit.compose.presentation.messagelist.style.CometChatOfflineRowStyle
import com.cometchat.uikit.compose.presentation.reactionlist.style.CometChatReactionListStyle
import com.cometchat.uikit.compose.presentation.reactionlist.ui.CometChatReactionList
import com.cometchat.uikit.compose.presentation.emojikeyboard.ui.CometChatEmojiKeyboard
import com.cometchat.uikit.compose.presentation.messagelist.utils.getMessageAlignment
import com.cometchat.uikit.compose.presentation.messagelist.utils.shouldShowDateSeparator
import com.cometchat.uikit.compose.presentation.messagelist.utils.SwipeToReplyWrapper
import com.cometchat.uikit.compose.presentation.report.CometChatFlagMessageDialog
import com.cometchat.uikit.compose.presentation.shared.aiconversationstarter.CometChatAIConversationStarterStyle
import com.cometchat.uikit.compose.presentation.shared.aiconversationstarter.CometChatAIConversationStarterView
import com.cometchat.uikit.compose.presentation.shared.aiconversationsummary.CometChatAIConversationSummaryStyle
import com.cometchat.uikit.compose.presentation.shared.aiconversationsummary.CometChatAIConversationSummaryView
import com.cometchat.uikit.compose.presentation.shared.aismartreplies.CometChatAISmartRepliesStyle
import com.cometchat.uikit.compose.presentation.shared.aismartreplies.CometChatAISmartRepliesView
import com.cometchat.uikit.compose.presentation.shared.dialog.CometChatConfirmDialog
import com.cometchat.uikit.compose.presentation.shared.dialog.CometChatConfirmDialogStyle
import com.cometchat.uikit.compose.presentation.shared.formatters.CometChatMentionsFormatter
import com.cometchat.uikit.compose.presentation.shared.baseelements.date.defaultTimePattern
import com.cometchat.uikit.compose.presentation.shared.formatters.CometChatTextFormatter
import com.cometchat.uikit.compose.presentation.shared.formatters.FormatterUtils
import com.cometchat.uikit.compose.presentation.shared.interfaces.DateTimeFormatterCallback
import com.cometchat.uikit.compose.presentation.shared.messagebubble.BubbleFactory
import com.cometchat.uikit.compose.presentation.shared.messagebubble.LocalOnReactionOverflowClick
import com.cometchat.uikit.compose.presentation.shared.messagebubble.toFactoryMap
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatMessageBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.buildFactoryKey
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.data.repository.MessageListRepositoryImpl
import com.cometchat.uikit.core.domain.model.CometChatMessageOption
import com.cometchat.uikit.core.events.CometChatEvents
import com.cometchat.uikit.core.events.CometChatUIEvent
import com.cometchat.uikit.core.offline.OfflineUi
import com.cometchat.uikit.core.state.ConversationStarterUIState
import com.cometchat.uikit.core.state.ConversationSummaryUIState
import com.cometchat.uikit.core.state.MessageAlignment
import com.cometchat.uikit.core.state.MessageFlagState
import com.cometchat.uikit.core.state.MessageListUIState
import com.cometchat.uikit.core.state.SmartRepliesUIState
import com.cometchat.uikit.core.utils.AgentChatDetector
import com.cometchat.uikit.core.utils.CometChatLogger
import com.cometchat.uikit.core.utils.CometChatThreadSubscription
import com.cometchat.uikit.core.utils.PinSaveUtils
import com.cometchat.uikit.core.utils.MessageOptionsUtils
import com.cometchat.uikit.core.viewmodel.CometChatMessageListViewModel
import com.cometchat.uikit.core.factory.CometChatMessageListViewModelFactory
import androidx.lifecycle.viewmodel.compose.viewModel as composeViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import com.cometchat.uikit.compose.presentation.shared.utils.currentDigitsLocale

/**
 * A composable that displays a list of messages in a chat interface.
 *
 * This composable provides:
 * - Message display in reverse chronological order (newest at bottom)
 * - Automatic pagination when scrolling
 * - Real-time message updates via ViewModel
 * - Date separators between messages from different days
 * - New message indicator when scrolled up
 * - Customizable slot providers for all bubble areas
 * - Intelligent avatar visibility based on conversation type
 *
 * ## Avatar Visibility Behavior
 *
 * Avatar visibility is automatically managed based on message direction and conversation type:
 *
 * - **Outgoing messages (RIGHT alignment)**: Avatars are always hidden by default
 * - **Incoming messages in group conversations**: Avatars are shown by default
 * - **Incoming messages in 1-on-1 conversations**: Avatars are hidden by default
 * - **Action messages (CENTER alignment)**: Avatars are never shown
 *
 * The [hideAvatar] parameter takes precedence and will hide all avatars when set to `true`.
 *
 * ### Avatar Visibility Examples
 *
 * ```kotlin
 * // Group conversation - incoming messages show avatars by default
 * CometChatMessageList(
 *     group = myGroup
 * )
 *
 * // 1-on-1 conversation - avatars hidden by default
 * CometChatMessageList(
 *     user = myUser
 * )
 *
 * // Force hide all avatars regardless of conversation type
 * CometChatMessageList(
 *     group = myGroup,
 *     hideAvatar = true
 * )
 *
 * // Custom avatar logic using leadingView slot
 * CometChatMessageList(
 *     user = myUser,
 *     leadingView = { message, alignment ->
 *         // Custom leadingView overrides default avatar visibility
 *         if (alignment == MessageAlignment.LEFT) {
 *             CometChatAvatar(user = message.sender)
 *         }
 *     }
 * )
 * ```
 *
 * ## Slot Provider Callbacks
 *
 * **IMPORTANT:** This composable accepts slot provider callbacks that receive BOTH
 * the message AND its alignment. This allows customization based on message direction:
 *
 * ```kotlin
 * CometChatMessageList(
 *     user = user,
 *     leadingView = { message, alignment ->
 *         if (alignment == MessageAlignment.LEFT) {
 *             CometChatAvatar(user = message.sender)
 *         }
 *     },
 *     statusInfoView = { message, alignment ->
 *         if (alignment == MessageAlignment.RIGHT) {
 *             MessageReceipts(message = message)
 *         }
 *     }
 * )
 * ```
 *
 * ## MessageAlignment Values
 *
 * - [MessageAlignment.LEFT]: Incoming messages from other users
 * - [MessageAlignment.RIGHT]: Outgoing messages from current user
 * - [MessageAlignment.CENTER]: Action/system messages (group actions, call actions)
 *
 * ## Timestamp Alignment
 *
 * Control where timestamps are displayed using [timeStampAlignment]:
 *
 * - [UIKitConstants.TimeStampAlignment.TOP]: Timestamp appears in the header alongside sender name
 * - [UIKitConstants.TimeStampAlignment.BOTTOM]: Timestamp appears in the status info view (default)
 *
 * ```kotlin
 * // Show timestamp at the top of message bubbles
 * CometChatMessageList(
 *     user = user,
 *     timeStampAlignment = UIKitConstants.TimeStampAlignment.TOP
 * )
 * ```
 *
 * ## Message Alignment
 *
 * Control the overall layout of messages using [messageAlignment]:
 *
 * - [UIKitConstants.MessageListAlignment.STANDARD]: Outgoing messages on right, incoming on left (default)
 * - [UIKitConstants.MessageListAlignment.LEFT_ALIGNED]: All messages aligned to the left
 *
 * ```kotlin
 * // All messages aligned to the left (like Slack)
 * CometChatMessageList(
 *     user = user,
 *     messageAlignment = UIKitConstants.MessageListAlignment.LEFT_ALIGNED
 * )
 * ```
 *
 * ## AI Features
 *
 * Enable AI-powered features to enhance the chat experience:
 *
 * ```kotlin
 * CometChatMessageList(
 *     user = user,
 *     enableConversationStarter = true,  // Show AI conversation starters
 *     enableSmartReplies = true,          // Show AI smart reply suggestions
 *     enableConversationSummary = true    // Enable AI conversation summaries
 * )
 * ```
 *
 * ## BubbleFactory Integration
 *
 * Content rendering is handled internally by default for all standard message types.
 * Custom [BubbleFactory] instances can be provided via [bubbleFactories] parameter
 * for custom message types or to override default rendering:
 *
 * ```kotlin
 * val customFactories = listOf(
 *     MyLocationBubbleFactory()
 * )
 *
 * CometChatMessageList(
 *     user = user,
 *     bubbleFactories = customFactories
 * )
 * ```
 *
 * @param modifier Modifier for the root composable
 * @param layoutDirection This component's direction: `null`/AUTO inherits (enclosing kit component, else the global UIKitSettings direction, else the app); LTR/RTL force it
 * @param viewModel Optional ViewModel instance. If not provided, a new instance is created
 *   internally with default configuration.
 * @param style Visual style configuration for the message list. Defaults to
 *   [CometChatMessageListStyle.default].
 * @param user The user for a 1-on-1 conversation. When set, avatars are hidden for incoming
 *   messages by default. Mutually exclusive with [group] - if both are provided, [group]
 *   takes precedence.
 * @param group The group for a group conversation. When set, avatars are shown for incoming
 *   messages by default. Takes precedence over [user] if both are provided.
 * @param parentMessageId Parent message ID for threaded conversations. Use -1 (default) for
 *   the main conversation thread. Deprecated in favour of [parentMessage], and honoured only when
 *   [parentMessage] is null.
 * @param parentMessage The thread's root message in a thread view. Preferred over [parentMessageId]:
 *   the parent is the authority for its thread's subscription state, which realtime replies — which
 *   arrive with no flag — inherit. Re-pass it when the parent updates.
 * @param messagesRequestBuilder Optional custom builder for message requests. Allows
 *   customization of message fetching parameters.
 * @param scrollToBottomOnNewMessage Whether to automatically scroll to the bottom when new
 *   messages arrive and the user is already at the bottom. Defaults to `true`.
 * @param swipeToReplyEnabled Whether the swipe-to-reply gesture is enabled. Defaults to `true`.
 * @param autoFetch Whether to automatically fetch messages when the component initializes.
 *   Defaults to `true`.
 * @param startFromUnreadMessages Whether to start the message list from the first unread
 *   message. Defaults to `false`.
 * @param unreadMessageThreshold The threshold count for showing the unread message anchor.
 *   Defaults to 30.
 * @param disableSoundForMessages Whether to disable notification sounds for incoming messages.
 *   Defaults to `false`.
 * @param disableReceipt Whether to disable sending read receipts when messages are viewed.
 *   Defaults to `false`.
 * @param hideLoadingState Whether to hide the loading state view during initial fetch.
 *   Defaults to `false`.
 * @param hideEmptyState Whether to hide the empty state view when no messages exist.
 *   Defaults to `false`.
 * @param hideErrorState Whether to hide the error state view when an error occurs.
 *   Defaults to `false`.
 * @param hideAvatar Whether to hide avatars in message bubbles. When `true`, avatars are
 *   hidden for all messages regardless of conversation type. When `false` (default), avatar
 *   visibility follows the conversation type rules:
 *   - Group conversations: Show avatars for incoming messages
 *   - 1-on-1 conversations: Hide avatars for incoming messages
 *   - Outgoing messages: Always hide avatars
 * @param hideReceipts Whether to hide read/delivery receipt indicators. Defaults to `false`.
 * @param hideGroupActionMessages Whether to hide group action messages (member joined, left,
 *   etc.). Defaults to `false`.
 * @param hideDateSeparator Whether to hide date separators between messages from different
 *   days. Defaults to `false`.
 * @param hideReplyInThreadOption Whether to hide the "Reply in Thread" option in message
 *   options menu. Defaults to `false`.
 * @param hideReplyOption Whether to hide the "Reply" option in message options menu.
 *   Defaults to `false`.
 * @param hideCopyMessageOption Whether to hide the "Copy" option in message options menu.
 *   Defaults to `false`.
 * @param hideEditMessageOption Whether to hide the "Edit" option in message options menu.
 *   Defaults to `false`.
 * @param hideDeleteMessageOption Whether to hide the "Delete" option in message options menu.
 *   Defaults to `false`.
 * @param hideShareMessageOption Whether to hide the "Share" option in message options menu.
 *   Defaults to `false`.
 * @param hideMessagePrivatelyOption Whether to hide the "Message Privately" option in message
 *   options menu. Defaults to `false`.
 * @param hideMessageInfoOption Whether to hide the "Message Info" option in message options
 *   menu. Defaults to `false`.
 * @param hideMarkAsUnreadOption Whether to hide the "Mark as Unread" option in message
 *   options menu. Defaults to `false`.
 * @param hideTranslateMessageOption Whether to hide the "Translate" option in message options
 *   menu. Defaults to `false`.
 * @param hideMessageReactionOption Whether to hide the reaction option in message options
 *   menu. Defaults to `false`.
 * @param hideFlagOption Whether to hide the flag/report option in message options menu.
 *   When `true`, users cannot report messages. Defaults to `false`.
 * @param hideFlagRemarkInputField Whether to hide the remark input field in the flag message
 *   dialog. When `true`, users can only select a reason without adding additional remarks.
 *   Defaults to `false`.
 * @param hideAiAssistantSuggestedMessages Whether to hide AI assistant suggested messages.
 *   When `true`, AI-generated message suggestions are not displayed. Defaults to `false`.
 * @param hideModerationView Whether to hide the moderation view in message bubbles. When
 *   `true`, moderation indicators (e.g., flagged content warnings) are not shown.
 *   Defaults to `false`.
 * @param hideStickyDate Whether to hide the sticky date header that appears at the top of
 *   the message list while scrolling. Defaults to `false`.
 * @param timeFormat Pattern for the timestamp on each message bubble, e.g.
 *   `SimpleDateFormat("HH:mm")`. Defaults to the device's 12/24-hour setting.
 * @param dateFormat Pattern for date separators and the sticky date header, applied to dates
 *   older than yesterday. "Today" and "Yesterday" come from string resources and are not
 *   affected — use [dateTimeFormatter] to change those.
 * @param dateTimeFormatter Callback for full control over both the bubble timestamps and the
 *   date separators, per category. Takes precedence over [timeFormat] and [dateFormat]; every
 *   method may return `null` to fall through to the default for that category.
 * @param timeStampAlignment Controls where the timestamp is displayed in message bubbles.
 *   - [UIKitConstants.TimeStampAlignment.TOP]: Timestamp in header view with sender name
 *   - [UIKitConstants.TimeStampAlignment.BOTTOM]: Timestamp in status info view (default)
 * @param messageAlignment Controls the overall alignment of messages in the list.
 *   - [UIKitConstants.MessageListAlignment.STANDARD]: Outgoing right, incoming left (default)
 *   - [UIKitConstants.MessageListAlignment.LEFT_ALIGNED]: All messages aligned to the left
 * @param enableConversationStarter Whether to enable AI conversation starters. When `true`,
 *   AI-generated conversation starter suggestions are shown to help users begin conversations.
 *   Defaults to `false`.
 * @param enableSmartReplies Whether to enable AI smart replies. When `true`, AI-generated
 *   smart reply suggestions are shown based on the conversation context. Defaults to `false`.
 * @param enableConversationSummary Whether to enable AI conversation summary. When `true`,
 *   AI-generated conversation summaries are available to provide quick overviews of the
 *   conversation. Defaults to `false`.
 * @param conversationStarterStyle Style configuration for the AI conversation starter view.
 *   Allows customization of colors, typography, and spacing for the conversation starter
 *   suggestions displayed in the empty state.
 * @param conversationStarterView Custom composable for the conversation starter view.
 *   When provided, this replaces the default CometChatAIConversationStarterView.
 *   Receives the UI state and an onClick callback.
 * @param conversationSummaryStyle Style configuration for the AI conversation summary view.
 *   Allows customization of colors, typography, and spacing for the conversation summary
 *   displayed at the top of the message list.
 * @param conversationSummaryView Custom composable for the conversation summary view.
 *   When provided, this replaces the default CometChatAIConversationSummaryView.
 *   Receives the UI state and an onCloseClick callback.
 * @param smartRepliesStyle Style configuration for the AI smart replies view.
 *   Allows customization of colors, typography, and spacing for the smart reply
 *   suggestions displayed above the message composer.
 * @param smartRepliesView Custom composable for the smart replies view.
 *   When provided, this replaces the default CometChatAISmartRepliesView.
 *   Receives the UI state, an onClick callback for reply selection, and an onCloseClick callback.
 * @param bubbleFactories List of [BubbleFactory] instances for custom content rendering.
 *   Each factory declares its own category and type. The list is converted to an internal map
 *   once at this level. Defaults to empty list which uses internal rendering for all standard
 *   message types. Custom factories can be provided for custom message types.
 * @param leadingView Provider for the leading area of message bubbles. Receives the message
 *   and its alignment. When provided, this overrides the default avatar visibility logic.
 * @param headerView Provider for the header area of message bubbles. Receives the message
 *   and its alignment.
 * @param replyView Provider for the reply preview area of message bubbles. Receives the
 *   message and its alignment.
 * @param contentView Provider to override factory-based content rendering. Receives the
 *   message and its alignment.
 * @param bottomView Provider for the bottom area of message bubbles. Receives the message
 *   and its alignment.
 * @param statusInfoView Provider for the status info area (timestamp, receipts). Receives
 *   the message and its alignment.
 * @param threadView Provider for the thread indicator area. Receives the message and its
 *   alignment.
 * @param footerView Provider for the footer area of message bubbles. Receives the message
 *   and its alignment.
 * @param loadingView Custom composable for the loading state view.
 * @param emptyView Custom composable for the empty state view.
 * @param errorView Custom composable for the error state view. Receives a retry callback.
 * @param newMessageIndicatorView Custom composable for the new message indicator. Receives
 *   the count of new messages and an onClick callback.
 * @param quickReactions List of emoji strings for quick reactions. Defaults to common emojis.
 * @param onError Callback invoked when an error occurs during message operations.
 * @param onLoad Callback invoked when messages are successfully loaded.
 * @param onEmpty Callback invoked when the message list is empty.
 * @param onMessageClick Callback invoked when a message is clicked.
 * @param onMessageLongClick Callback invoked when a message is long-clicked.
 * @param onThreadRepliesClick Callback invoked when the thread indicator is clicked.
 * @param onReactionClick Callback invoked when a reaction is clicked.
 * @param onReactionLongClick Callback invoked when a reaction is long-clicked.
 * @param onAddMoreReactionsClick Callback invoked when the add reaction button is clicked.
 * @param onMessageOptionClick Callback invoked when a message option is clicked. Receives the message, option ID, and option display name.
 * @param onEmojiPickerClick Callback invoked when the emoji picker is requested.
 * @param onQuickReactionClick Callback invoked when a quick reaction is clicked.
 * @param onMessageEdit Callback invoked when edit message is requested.
 * @param onMessageReply Callback invoked when reply to message is requested.
 * @param onConversationStarterClick Callback invoked when a conversation starter is clicked.
 *   If provided, this callback is invoked instead of the default behavior (emitting
 *   ComposeMessage event). The callback receives the starter text and its position in the list.
 * @param onSmartReplyClick Callback invoked when a smart reply is clicked.
 *   If provided, this callback is invoked instead of the default behavior (emitting
 *   ComposeMessage event). The callback receives the reply text and its position in the list.
 *
 * @see CometChatMessageListStyle
 * @see CometChatMessageListViewModel
 * @see MessageAlignment
 * @see BubbleFactory
 * @see UIKitConstants.TimeStampAlignment
 * @see UIKitConstants.MessageListAlignment
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun CometChatMessageList(
    modifier: Modifier = Modifier,
    viewModel: CometChatMessageListViewModel? = null,
    style: CometChatMessageListStyle = CometChatMessageListStyle.default(),
    
    // Configuration
    user: User? = null,
    group: Group? = null,
    // Deprecated: pass [parentMessage] instead — the list needs the whole parent to resolve
    // thread-subscription state for realtime replies, which arrive with no flag. Kept working, and
    // honoured only when [parentMessage] is null. (Kotlin cannot annotate a value parameter, so this
    // deprecation lives in the KDoc above rather than in an @Deprecated tag.)
    parentMessageId: Long = -1,
    parentMessage: BaseMessage? = null,
    // ENG-39321: declares a thread view. Set true on a thread screen so a missing/invalid parent
    // shows the empty state instead of the whole conversation. A valid parent already implies this.
    threaded: Boolean = false,
    messagesRequestBuilder: MessagesRequest.MessagesRequestBuilder? = null,

    // Behavior
    scrollToBottomOnNewMessage: Boolean = true,
    swipeToReplyEnabled: Boolean = true,
    autoFetch: Boolean = true,
    startFromUnreadMessages: Boolean = false,
    unreadMessageThreshold: Int = 30,
    disableSoundForMessages: Boolean = false,
    customSoundForMessages: Int? = null,
    disableReceipt: Boolean = false,

    /**
     * When true (default), multi-attachment messages render as the new per-type bubbles
     * (Images/Videos/Audios/VoiceNote/Files). When false, the deprecated single-attachment bubbles
     * are used. See ENG-36737.
     */
    enableMultipleAttachments: Boolean = true,
    
    // Visibility controls
    hideLoadingState: Boolean = false,
    hideEmptyState: Boolean = false,
    hideErrorState: Boolean = false,
    hideAvatar: Boolean = false,
    hideReceipts: Boolean = false,
    /** Hides reactions rendered under message bubbles. Parity with setReactionVisibility. */
    hideReactions: Boolean = false,
    hideGroupActionMessages: Boolean = false,
    hideDateSeparator: Boolean = false,
    
    // Message option visibility
    hideReplyInThreadOption: Boolean = false,
    hideThreadSubscriptionOption: Boolean = false,
    hideReplyOption: Boolean = false,
    hideCopyMessageOption: Boolean = false,
    hideEditMessageOption: Boolean = false,
    hideDeleteMessageOption: Boolean = false,
    hideShareMessageOption: Boolean = false,
    hideMessagePrivatelyOption: Boolean = false,
    hideMessageInfoOption: Boolean = false,
    hideMarkAsUnreadOption: Boolean = false,
    hideTranslateMessageOption: Boolean = false,
    hideMessageReactionOption: Boolean = false,
    hideFlagOption: Boolean = false,
    hideFlagRemarkInputField: Boolean = false,
    hideAiAssistantSuggestedMessages: Boolean = false,
    hideModerationView: Boolean = false,
    hideStickyDate: Boolean = false,

    /** Whether to hide the "New Messages" separator above the first unread message. */
    hideNewMessagesSeparator: Boolean = false,
    
    // Alignment controls
    timeStampAlignment: UIKitConstants.TimeStampAlignment = UIKitConstants.TimeStampAlignment.BOTTOM,
    messageAlignment: UIKitConstants.MessageListAlignment = UIKitConstants.MessageListAlignment.STANDARD,
    
    // AI feature controls
    /**
     * Enable AI conversation starters.
     * When true, AI-generated conversation starter suggestions will be shown
     * to help users begin conversations.
     */
    enableConversationStarter: Boolean = false,
    /**
     * Enable AI smart replies.
     * When true, AI-generated smart reply suggestions will be shown
     * based on the conversation context.
     */
    enableSmartReplies: Boolean = false,
    /**
     * Enable AI conversation summary.
     * When true, AI-generated conversation summaries will be available
     * to provide quick overviews of the conversation.
     */
    enableConversationSummary: Boolean = false,

    /**
     * Keywords that gate smart-reply fetching. When non-empty, smart replies are only
     * requested for messages containing at least one of these keywords (case-insensitive).
     * An empty list — the default — means every message triggers a fetch.
     *
     * Parity with chatuikit-kotlin's `setSmartRepliesKeywords`.
     */
    smartRepliesKeywords: List<String> = emptyList(),

    /**
     * Delay in milliseconds before smart replies are fetched after a message arrives.
     * A later message inside the window resets the timer. `null` keeps the ViewModel
     * default of 10000 ms.
     *
     * Parity with chatuikit-kotlin's `setSmartRepliesDelayDuration`.
     */
    smartRepliesDelayDuration: Int? = null,

    /**
     * Style configuration for the AI conversation starter view.
     * Allows customization of colors, typography, and spacing for the
     * conversation starter suggestions displayed in the empty state.
     */
    conversationStarterStyle: CometChatAIConversationStarterStyle = CometChatAIConversationStarterStyle.default(),

    /**
     * Custom composable for the conversation starter view.
     * When provided, this replaces the default CometChatAIConversationStarterView.
     * Receives the UI state and an onClick callback.
     */
    conversationStarterView: (@Composable (
        uiState: ConversationStarterUIState,
        onClick: (starter: String, position: Int) -> Unit
    ) -> Unit)? = null,

    /**
     * Style configuration for the AI conversation summary view.
     * Allows customization of colors, typography, and spacing for the
     * conversation summary displayed at the top of the message list.
     */
    conversationSummaryStyle: CometChatAIConversationSummaryStyle = CometChatAIConversationSummaryStyle.default(),

    /**
     * Custom composable for the conversation summary view.
     * When provided, this replaces the default CometChatAIConversationSummaryView.
     * Receives the UI state and an onCloseClick callback.
     */
    conversationSummaryView: (@Composable (
        uiState: ConversationSummaryUIState,
        onCloseClick: () -> Unit
    ) -> Unit)? = null,

    /**
     * Style configuration for the AI smart replies view.
     * Allows customization of colors, typography, and spacing for the
     * smart reply suggestions displayed above the message composer.
     */
    smartRepliesStyle: CometChatAISmartRepliesStyle = CometChatAISmartRepliesStyle.default(),

    /**
     * Custom composable for the smart replies view.
     * When provided, this replaces the default CometChatAISmartRepliesView.
     * Receives the UI state, an onClick callback for reply selection,
     * and an onCloseClick callback for dismissal.
     */
    smartRepliesView: (@Composable (
        uiState: SmartRepliesUIState,
        onClick: (reply: String, position: Int) -> Unit,
        onCloseClick: () -> Unit
    ) -> Unit)? = null,
    
    // Reaction list style
    reactionListStyle: CometChatReactionListStyle = CometChatReactionListStyle.default(),

    /**
     * Request builder used by the reaction list sheet opened from a message's reactions.
     * Without it the sheet always queries with the default limit.
     *
     * Parity with chatuikit-kotlin's `setReactionsRequestBuilder`.
     */
    reactionsRequestBuilder: ReactionsRequest.ReactionsRequestBuilder? = null,
    
    // Text formatters
    textFormatters: List<CometChatTextFormatter>? = null,

    /**
     * Suppresses the "@All" entry in the mention suggestion list. Only applied to the default
     * formatter — a caller-supplied [textFormatters] list is used as given.
     * Parity with chatuikit-kotlin's setDisableMentionAll.
     */
    disableMentionAll: Boolean = false,

    /**
     * Overrides the id and display text of the "@All" mention entry. Both must be non-empty to take
     * effect. Parity with chatuikit-kotlin's setMentionAllLabelId.
     */
    mentionAllLabelId: String? = null,
    mentionAllLabel: String? = null,

    // Date/time formatting (parity with chatuikit-kotlin's setTimeFormat / setDateFormat /
    // setDateTimeFormatter)
    timeFormat: SimpleDateFormat? = null,
    dateFormat: SimpleDateFormat? = null,
    dateTimeFormatter: DateTimeFormatterCallback? = null,

    // BubbleFactory integration
    bubbleFactories: List<BubbleFactory> = emptyList(),
    
    // Slot provider callbacks (receive message AND alignment)
    leadingView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    headerView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    replyView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    contentView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    bottomView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    statusInfoView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    threadView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    footerView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    
    // Custom state views
    loadingView: (@Composable () -> Unit)? = null,
    emptyView: (@Composable () -> Unit)? = null,
    errorView: (@Composable (onRetry: () -> Unit) -> Unit)? = null,
    newMessageIndicatorView: (@Composable (count: Int, onClick: () -> Unit) -> Unit)? = null,

    /** Custom composable for the "New Messages" separator above the first unread message. */
    newMessagesSeparatorView: (@Composable () -> Unit)? = null,

    /**
     * Pinned view above the message list, outside the scrolling area.
     * Parity with chatuikit-kotlin's `setHeaderView`, which adds the view to a container
     * sibling of the RecyclerView rather than to the list itself.
     */
    listHeaderView: (@Composable () -> Unit)? = null,

    /**
     * Pinned view below the message list, outside the scrolling area.
     * Parity with chatuikit-kotlin's `setFooterView`.
     */
    listFooterView: (@Composable () -> Unit)? = null,
    
    // Quick reactions
    quickReactions: List<String> = listOf("👍", "❤️", "😂", "😮", "😢", "🙏"),
    
    // Message options customization
    /**
     * Callback that **replaces** the default message options for a given message.
     *
     * When this callback returns a non-null list, that list is used as the entire set of
     * options (default options are discarded). When it returns `null`, the default options
     * are shown as usual.
     *
     * Takes precedence over [addOptions] — when this returns a non-null list,
     * [addOptions] is not invoked.
     */
    options: ((BaseMessage) -> List<CometChatMessageOption>?)? = null,
    /**
     * Callback that **appends** additional options after the default message options.
     *
     * Invoked only when [options] is not set or returns `null`.
     */
    addOptions: ((BaseMessage) -> List<CometChatMessageOption>)? = null,
    
    // Callbacks
    onError: ((CometChatException) -> Unit)? = null,
    onLoad: ((List<BaseMessage>) -> Unit)? = null,
    onEmpty: (() -> Unit)? = null,
    onMessageClick: ((BaseMessage) -> Unit)? = null,
    onMessageLongClick: ((BaseMessage) -> Unit)? = null,
    onThreadRepliesClick: ((BaseMessage) -> Unit)? = null,
    onReactionClick: ((BaseMessage, String) -> Unit)? = null,
    onReactionLongClick: ((BaseMessage, String) -> Unit)? = null,
    onAddMoreReactionsClick: ((BaseMessage) -> Unit)? = null,
    onMessageOptionClick: ((BaseMessage, String, String) -> Unit)? = null,
    onEmojiPickerClick: ((BaseMessage) -> Unit)? = null,
    onQuickReactionClick: ((BaseMessage, String) -> Unit)? = null,
    onMessageEdit: ((BaseMessage) -> Unit)? = null,
    onMessageReply: ((BaseMessage) -> Unit)? = null,
    /**
     * Callback invoked when a conversation starter is clicked.
     * If provided, this callback is invoked instead of the default behavior
     * (emitting ComposeMessage event). The callback receives the starter text
     * and its position in the list.
     */
    onConversationStarterClick: ((starter: String, position: Int) -> Unit)? = null,
    /**
     * Callback invoked when a smart reply is clicked.
     * If provided, this callback is invoked instead of the default behavior
     * (emitting ComposeMessage event). The callback receives the reply text
     * and its position in the list.
     */
    onSmartReplyClick: ((reply: String, position: Int) -> Unit)? = null,
    /**
     * Callback invoked when the "Message Privately" option is selected.
     * The callback receives the fetched [User] object representing the message sender.
     * This allows integrators to navigate to a private conversation with the sender.
     */
    onMessagePrivately: ((User) -> Unit)? = null,

    /**
     * When provided, the message list will scroll to and highlight the message
     * with this ID after loading. Used for search-to-message navigation.
     */
    goToMessageId: Long? = null,

    /**
     * When true and the conversation is an agent chat with no explicit parentMessageId,
     * the message list will attempt to load the most recent agent conversation thread
     * instead of showing the empty/greeting state.
     *
     * When false (default), a new agent chat is always started.
     */
    loadLastAgentConversation: Boolean = false,

    /**
     * Style of the caption under an unsent message ("Not sent yet" / "Not sent. Tap to retry"),
     * shown when offline messaging is on.
     */
    offlineRowStyle: CometChatOfflineRowStyle = CometChatOfflineRowStyle.default(),

    /**
     * When true, the one-line offline notices (for example "Too many messages waiting to send")
     * are not shown. Default `false`.
     */
    hideOfflineNotices: Boolean = false,
    layoutDirection: CometChatLayoutDirection? = null,

    /**
     * Callback invoked when the "+N" reactions chip (the overflow chip shown when a message has
     * more reactions than fit) is tapped. When `null` (default), the reaction list opens on the
     * "All" tab. Set it to replace that behaviour. The add-reaction button is separate: it calls
     * [onAddMoreReactionsClick].
     */
    onReactionOverflowClick: ((BaseMessage) -> Unit)? = null
) {
    CometChatDirectionRoot(layoutDirection) {
        val cdHoist1 = stringResource(R.string.cometchat_a11y_message_list)
        // ========================================
        // State Management (Task 39)
        // ========================================
    
        // Convert list of factories to map once, keyed by "category_type"
        val factoryMap = remember(bubbleFactories) {
            bubbleFactories.toFactoryMap()
        }

        // Build option visibility map from hide* parameters (negated: !hide* → visible)
        val optionVisibilityMap = remember(
            hideReplyInThreadOption,
            hideThreadSubscriptionOption,
            hideReplyOption,
            hideCopyMessageOption,
            hideEditMessageOption,
            hideDeleteMessageOption,
            hideShareMessageOption,
            hideMessagePrivatelyOption,
            hideMessageInfoOption,
            hideMarkAsUnreadOption,
            hideTranslateMessageOption,
            hideMessageReactionOption,
            hideFlagOption
        ) {
            mapOf(
                UIKitConstants.MessageOption.REPLY_IN_THREAD to !hideReplyInThreadOption,
                UIKitConstants.MessageOption.THREAD_SUBSCRIPTION to !hideThreadSubscriptionOption,
                UIKitConstants.MessageOption.REPLY to !hideReplyOption,
                UIKitConstants.MessageOption.REPLY_TO_MESSAGE to !hideReplyOption,
                UIKitConstants.MessageOption.COPY to !hideCopyMessageOption,
                UIKitConstants.MessageOption.EDIT to !hideEditMessageOption,
                UIKitConstants.MessageOption.DELETE to !hideDeleteMessageOption,
                UIKitConstants.MessageOption.TRANSLATE to !hideTranslateMessageOption,
                UIKitConstants.MessageOption.SHARE to !hideShareMessageOption,
                UIKitConstants.MessageOption.MESSAGE_PRIVATELY to !hideMessagePrivatelyOption,
                UIKitConstants.MessageOption.MESSAGE_INFORMATION to !hideMessageInfoOption,
                UIKitConstants.MessageOption.REPORT to !hideFlagOption,
                UIKitConstants.MessageOption.MARK_AS_UNREAD to !hideMarkAsUnreadOption,
                UIKitConstants.MessageOption.REACT to !hideMessageReactionOption
            )
        }

        // Get or create ViewModel — scoped to the ViewModelStoreOwner (Activity or
        // NavBackStackEntry) so only one instance exists per composition scope.
        // Using remember{} previously caused duplicate VMs when the composable
        // re-entered composition, leading to two CometChatAIStreamService instances
        // fighting over the singleton and SDK listener tags.
        val vm = viewModel ?: composeViewModel<CometChatMessageListViewModel>(
            factory = CometChatMessageListViewModelFactory(
                repository = MessageListRepositoryImpl(),
                enableListeners = true
            )
        )

        // Detect agent chat directly from the user parameter so it's available
        // immediately during composition (before LaunchedEffect calls setUser on the ViewModel).
        // This matches the chatuikit-kotlin approach where isAgentChat is detected from the user
        // before any ViewModel setup.
        val isAgentChat = remember(user) {
            user?.let { AgentChatDetector.isAgentChat(it) } ?: false
        }

        // Swipe-to-reply is globally disabled in agent chat mode
        val effectiveSwipeToReplyEnabled = swipeToReplyEnabled && !isAgentChat

        // The whole parent message wins over the deprecated id-only input; all existing scoping is
        // unchanged, so callers still passing only an id keep working.
        @Suppress("DEPRECATION")
        val effectiveParentMessageId = parentMessage?.id ?: parentMessageId

        // Derive isThreadView from the effective parent id
        val isThreadView = effectiveParentMessageId > 0

        // Wire options/addOptions callbacks into the ViewModel
        LaunchedEffect(vm, options, addOptions) {
            if (options != null) vm.setOptions(options)
            if (addOptions != null) vm.addOptions(addOptions)
        }

    // Offline send UI (W4, ENG-41089): the mode captured once for this list (G1).
    val offlineSendUiOn = remember { com.cometchat.uikit.core.offline.OfflineUi.keyMode() }

    // D83: a read that failed while rows stay on screen shows no error view, but the app's
    // onError still hears it. With nothing shown the Error state below reports it instead.
    val currentOnError by rememberUpdatedState(onError)
    LaunchedEffect(vm) {
        vm.offlineReadError.collect { error -> currentOnError?.invoke(error) }
    }

        // Context for MessageOptionsUtils
        val context = LocalContext.current
        val kitSnackbar = kitSnackbarHost()

        // Offline notices (W4): one kit snackbar each, in the list's direction, shown once; not
        // collected when hidden.
        LaunchedEffect(vm, hideOfflineNotices) {
            if (hideOfflineNotices || !offlineSendUiOn) return@LaunchedEffect
            vm.offlineNotices.collect { notice ->
                kitSnackbar.show(com.cometchat.uikit.core.offline.OfflineNoticeText.resolve(context, notice))
            }
        }
    
    
        // Coroutine scope for async operations (e.g., image sharing)
        val scope = rememberCoroutineScope()

        // Create default text formatters if none provided.
        // Matches kotlin reference's processMentionsFormatter(): creates a CometChatMentionsFormatter
        // and uses it as the default formatter list for text message rendering.
        val effectiveTextFormatters = textFormatters
            ?: remember(context, disableMentionAll, mentionAllLabelId, mentionAllLabel) {
                listOf(
                    CometChatMentionsFormatter(context).apply {
                        setDisableMentionAll(disableMentionAll)
                        if (!mentionAllLabelId.isNullOrEmpty() && !mentionAllLabel.isNullOrEmpty()) {
                            setMentionAllLabel(mentionAllLabelId, mentionAllLabel)
                        }
                    }
                )
            }

        // Bubble timestamps: an explicit timeFormat wins over the device 12/24-hour default, and
        // dateTimeFormatter.time() wins over both. The bubble renderers take a plain
        // (sentAtSeconds) -> String, so adapt the callback here — it is handed milliseconds, as
        // DateTimeFormatterCallback is everywhere else — and fall back per message when it
        // declines to format one by returning null.
        val effectiveTimePattern = timeFormat?.toPattern() ?: defaultTimePattern()
        val bubbleTimeLocale = currentDigitsLocale()
        val bubbleDateTimeFormatter: ((Long) -> String)? =
            remember(dateTimeFormatter, effectiveTimePattern, bubbleTimeLocale) {
                dateTimeFormatter?.let { callback ->
                    { sentAtSeconds: Long ->
                        val millis = sentAtSeconds * 1000
                        callback.time(millis)
                            ?: SimpleDateFormat(effectiveTimePattern, bubbleTimeLocale)
                                .format(Date(millis))
                    }
                }
            }

        // State for the long-pressed message and its computed options
        var longPressedMessage by remember { mutableStateOf<BaseMessage?>(null) }
        var messageOptions by remember { mutableStateOf<List<CometChatMessageOption>>(emptyList()) }
        var showPopupMenu by remember { mutableStateOf(false) }

        // State for delete confirmation dialog
        var deleteConfirmationMessage by remember { mutableStateOf<BaseMessage?>(null) }
        // State for the pin/save confirmation dialog: the option id (PIN/UNPIN/SAVE/UNSAVE) + its message.
        var pinSaveConfirmation by remember { mutableStateOf<Pair<String, BaseMessage>?>(null) }

        // State for message information bottom sheet
        var showMessageInformation by remember { mutableStateOf(false) }
        var messageInformationMessage by remember { mutableStateOf<BaseMessage?>(null) }
    
        // State for flag message dialog
        var showFlagDialog by remember { mutableStateOf(false) }
        var flagDialogMessage by remember { mutableStateOf<BaseMessage?>(null) }
        var flagReasons by remember { mutableStateOf<List<FlagReason>>(emptyList()) }
        var showFlagError by remember { mutableStateOf(false) }
        var showFlagProgress by remember { mutableStateOf(false) }

        // State for reaction list bottom sheet
        var showReactionListSheet by remember { mutableStateOf(false) }
        var reactionListMessage by remember { mutableStateOf<BaseMessage?>(null) }
        var reactionListSelectedEmoji by remember { mutableStateOf<String?>(null) }
        // "+N" reactions chip: the app's handler when set, else open the reaction list on the
        // "All" tab (null selection).
        val currentOnReactionOverflowClick = rememberUpdatedState(onReactionOverflowClick)
        val handleReactionOverflowClick: (BaseMessage) -> Unit = remember {
            { msg ->
                val custom = currentOnReactionOverflowClick.value
                if (custom != null) {
                    custom(msg)
                } else {
                    reactionListMessage = msg
                    reactionListSelectedEmoji = null
                    showReactionListSheet = true
                }
            }
        }

        // State for emoji keyboard bottom sheet (add more reactions)
        var showEmojiKeyboardSheet by remember { mutableStateOf(false) }
        var emojiKeyboardMessage by remember { mutableStateOf<BaseMessage?>(null) }

        // Build message options using the core pipeline when a message is long-pressed
        val deleteErrorColor = CometChatTheme.colorScheme.errorColor
        val handleMessageLongClick: (BaseMessage) -> Unit = remember(
            optionVisibilityMap, user, group, isThreadView, hideMessageReactionOption
        ) {
            handleLongClick@{ boundMessage: BaseMessage ->
                // Build the sheet from the list's current copy, not the one captured when the row was
                // composed: a send stamps `threadSubscribed` on the send result and a subscription
                // event writes it onto the list's objects, neither of which rewrites a captured
                // instance — so a stale copy would render "Subscribe to thread" on a followed thread.
                val message = vm.currentMessage(boundMessage)
            if (com.cometchat.uikit.core.offline.OfflineRowState.isUnsent(message, offlineSendUiOn)) {
                // Offline (G4, G5): an unsent or failed row offers Retry, Delete and Copy only.
                val errorColorInt = deleteErrorColor.toArgb()
                longPressedMessage = message
                messageOptions = MessageOptionsUtils.getUnsentMessageOptions(
                    context, message, optionVisibilityMap
                ).map { option ->
                    if (option.id == UIKitConstants.MessageOption.DELETE && option.titleColor == 0) {
                        option.copy(titleColor = errorColorInt, iconTintColor = errorColorInt)
                    } else {
                        option
                    }
                }
                showPopupMenu = true
                onMessageLongClick?.invoke(message)
                return@handleLongClick
            }
                // Skip showing options for in-progress or deleted messages
                if (message.id == 0L || message.sentAt == 0L || message.deletedAt > 0) {
                    return@handleLongClick
                }

                // Step 1: Default options with business rules applied. An app-defined custom message
                // type has none; the app adds its options through `options` / `addOptions` (ENG-58566).
                val defaults = if (MessageOptionsUtils.isAppDefinedCustomMessage(message)) {
                    emptyList()
                } else {
                    MessageOptionsUtils.getDefaultMessageOptions(context, message, user, group, isThreadView)
                }
                // Step 2: Filter by presentation-layer visibility map
                val filtered = MessageOptionsUtils.getFilteredMessageOptions(defaults, optionVisibilityMap)
                // Step 3: Apply error color to delete option (core module can't resolve theme colors)
                val errorColorInt = deleteErrorColor.toArgb()
                val themed = filtered.map { option ->
                    if (option.id == UIKitConstants.MessageOption.DELETE && option.titleColor == 0) {
                        option.copy(titleColor = errorColorInt, iconTintColor = errorColorInt)
                    } else {
                        option
                    }
                }
                // Step 4: Resolve final options via ViewModel callbacks (setOptions / addOptions)
                val finalOptions = vm.resolveMessageOptions(message, themed)

                // As in v5, open the popup only when it has something to show: options or reactions.
                if (finalOptions.isEmpty() && !showQuickReactions(message, hideMessageReactionOption, offlineSendUiOn)) {
                    onMessageLongClick?.invoke(message)
                    return@handleLongClick
                }

                longPressedMessage = message
                messageOptions = finalOptions
                showPopupMenu = true

                // Still invoke the integrator's callback
                onMessageLongClick?.invoke(message)
            }
        }

        /**
         * Handles a message option selection from the option sheet.
         *
         * Flow:
         * 1. Delegates to ViewModel for business-logic actions (copy, edit, reply, delete, mark unread, translate)
         * 2. If ViewModel doesn't handle it, handles locally for UI-context actions (thread, share, info, report, message privately)
         * 3. Always invokes the integrator's [onMessageOptionClick] callback
         */
        val handleMessageOptionSelected: (String, BaseMessage) -> Unit = remember(vm, context, textFormatters) {
            { optionId: String, message: BaseMessage ->
                // Create text formatter callback if formatters are available
                val textFormatterCallback = if (!textFormatters.isNullOrEmpty()) {
                    CometChatMessageListViewModel.TextFormatterCallback { ctx, msg, formattingType, alignment, text ->
                        FormatterUtils.getFormattedText(ctx, msg, formattingType, alignment, text, textFormatters)
                    }
                } else {
                    null
                }

                // 1. Delegate to ViewModel for business-logic actions
                val handled = when (optionId) {
                    UIKitConstants.MessageOption.DELETE -> {
                        // Handle delete directly in the UI layer to avoid SharedFlow duplicate-collector issue.
                        // The popup menu Dialog creates a second composition scope, causing two LaunchedEffect
                        // collectors on the same SharedFlow, which results in double dialogs.
                        deleteConfirmationMessage = message
                        true
                    }
                    UIKitConstants.MessageOption.PIN,
                    UIKitConstants.MessageOption.SAVE -> {
                        // Pin and Save are immediate — no confirmation dialog. (Unpin/Unsave confirm below.)
                        performPinSaveAction(context, optionId, message, kitSnackbar, vm)
                        true
                    }
                    UIKitConstants.MessageOption.UNPIN,
                    UIKitConstants.MessageOption.UNSAVE -> {
                        // Confirm, then fire the SDK call. The bubble/panels refresh via the core VM's
                        // realtime pin/save listeners → updateMessage → UIKit bus, so no manual flip here.
                        pinSaveConfirmation = optionId to message
                        true
                    }
                    else -> vm.handleMessageOptionClick(context, optionId, message, textFormatterCallback)
                }

                // 2. If ViewModel didn't handle it, handle locally (UI-context actions)
                if (!handled) {
                    when (optionId) {
                        UIKitConstants.MessageOption.REPLY_IN_THREAD -> {
                            onThreadRepliesClick?.invoke(message)
                        }
                        UIKitConstants.MessageOption.THREAD_SUBSCRIPTION -> {
                            // Case 1. A root targets its own thread, a reply its parent thread. The
                            // controller owns the debounce, in-flight lock, optimistic publish and
                            // revert-on-failure; the dismissed sheet only needs a toast.
                            CometChatThreadSubscription.toggle(
                                message,
                                message.isThreadSubscribed()
                            ) { result ->
                                val toast = when (result) {
                                    is CometChatThreadSubscription.ToggleResult.Success -> {
                                        // A reply already lives in a thread → "in this thread"; a root doesn't yet.
                                        val inThread = message.parentMessageId != 0L
                                        context.getString(
                                            when {
                                                !result.subscribed && inThread -> R.string.cometchat_thread_unsubscribed_toast
                                                !result.subscribed -> R.string.cometchat_thread_unsubscribed_toast_no_replies
                                                inThread -> R.string.cometchat_thread_subscribed_toast
                                                else -> R.string.cometchat_thread_subscribed_toast_no_replies
                                            }
                                        )
                                    }

                                    is CometChatThreadSubscription.ToggleResult.Failure ->
                                        context.getString(R.string.cometchat_thread_subscription_failed)
                                }
                                kitSnackbar.show(toast)
                            }
                        }
                        UIKitConstants.MessageOption.SHARE -> {
                            shareMessage(context, message, scope, textFormatters)
                        }
                        UIKitConstants.MessageOption.MESSAGE_INFORMATION -> {
                            // Show message information bottom sheet
                            messageInformationMessage = message
                            showMessageInformation = true
                        }
                        UIKitConstants.MessageOption.REPORT -> {
                            // Show flag message dialog
                            flagDialogMessage = message
                            showFlagError = false
                            showFlagProgress = false
                            // Fetch flag reasons from SDK
                            CometChat.getFlagReasons(object : CometChat.CallbackListener<List<FlagReason>>() {
                                override fun onSuccess(reasons: List<FlagReason>?) {
                                    flagReasons = reasons ?: emptyList()
                                    showFlagDialog = true
                                }
                                override fun onError(e: CometChatException?) {
                                    flagReasons = emptyList()
                                    showFlagDialog = true
                                }
                            })
                        }
                        UIKitConstants.MessageOption.MESSAGE_PRIVATELY -> {
                            // Fetch the message sender
                            vm.fetchMessageSender(message)
                        }
                    }
                }

                // 3. Always invoke integrator callback with optionName from messageOptions
                val optionName = messageOptions.find { it.id == optionId }?.title ?: optionId
                onMessageOptionClick?.invoke(message, optionId, optionName)

                // Clear the long-pressed state
                longPressedMessage = null
                messageOptions = emptyList()
            }
        }

        // Collect state flows
        val uiState by vm.uiState.collectAsState()
        val messagesFromVm by vm.messages.collectAsState()
        val isInProgress by vm.isInProgress.collectAsState()
        val scrollToMessageId by vm.scrollToMessageId.collectAsState()
        val unreadCount by vm.unreadCount.collectAsState()
        val unreadMessageAnchor by vm.unreadMessageAnchor.collectAsState()
        val hasMoreNewMessages by vm.hasMoreNewMessages.collectAsState()
        val hasMorePreviousMessages by vm.hasMorePreviousMessages.collectAsState()
        val highlightScroll by vm.highlightScroll.collectAsState()
    // Offline reads (ENG-41087): the key mode is captured once per binding; the edge and pill
    // flows stay false with offline off, so nothing they drive renders.
    val offlineKeyMode = remember(vm) { OfflineUi.keyMode() }
    val offlineLoadMoreOlder by vm.offlineLoadMoreOlder.collectAsState()
    val offlineLoadMoreNewer by vm.offlineLoadMoreNewer.collectAsState()
    val offlineJumpToLatest by vm.offlineJumpToLatest.collectAsState()

        // Conversation starter state flows
        val conversationStarterUIState by vm.conversationStarterUIState.collectAsState()
    
        // Conversation summary state flows
        val conversationSummaryUIState by vm.conversationSummaryUIState.collectAsState()
    
        // Smart replies state flows
        val smartRepliesUIState by vm.smartRepliesUIState.collectAsState()
    
        // Track whether conversation starter should be shown
        // It should be hidden when removeConversationStarter event is emitted
        var showConversationStarter by remember { mutableStateOf(true) }
    
        // Track whether conversation summary should be shown
        // It should be hidden when removeConversationSummary event is emitted
        var showConversationSummary by remember { mutableStateOf(true) }
    
        // Highlight state for jump-to-parent-message feature
        // When a user clicks on a reply preview, we scroll to and highlight the parent message
        var highlightedMessageId by remember { mutableStateOf(-1L) }
        var highlightAlpha by remember { mutableStateOf(0f) }

        // Derive unread anchor ID for separator rendering
        val unreadAnchorId = unreadMessageAnchor?.id

        // Force recomposition when a message is updated in-place (e.g., reply count change).
        // StreamMessage updates use clone() and no longer need this mechanism.
        // This remains for updateReplyCount() which mutates BaseMessage in-place.
        var messageUpdateTick by remember { mutableIntStateOf(0) }
        // Per-message revision bumped on messageTranslated (ENG-57925), see the collector below.
        val translationRevisions = remember { mutableStateMapOf<Long, Int>() }
        LaunchedEffect(Unit) {
            vm.messageUpdated.collect {
                messageUpdateTick++
            }
        }
    
        // Messages for display with reverseLayout=false
        // ViewModel stores: [oldest, ..., newest] (index 0 = oldest)
        // With reverseLayout=false, index 0 appears at TOP
        // So we keep the order as-is: [oldest, ..., newest] so oldest appears at top, newest at bottom
        // Filter out duplicates by message ID to prevent LazyColumn key conflicts
        val messages = remember(messagesFromVm, messageUpdateTick) { 
            messagesFromVm.distinctBy { if (it.id == 0L) it.muid ?: it.hashCode() else it.id }
        }
    
        // LazyListState for scroll control
        val listState = rememberLazyListState()
    
        // Track if we've done the initial scroll to unread anchor
        // When startFromUnreadMessages is enabled, we hide the list until scroll is complete
        // to prevent the visible "jump" from position 0 to the target position
        var hasCompletedInitialScroll by remember { mutableStateOf(!startFromUnreadMessages) }
    
        // Track if we've done the initial scroll to bottom for the default case
        // Hide the list until scroll completes to prevent visible "jump" from top to bottom
        var hasCompletedDefaultInitialScroll by remember { mutableStateOf(false) }

        // Calculate target index for initial scroll
        val targetUnreadIndex = remember(messages, unreadAnchorId) {
            if (unreadAnchorId != null && messages.isNotEmpty()) {
                messages.indexOfFirst { it.id == unreadAnchorId }.takeIf { it >= 0 }
            } else {
                null
            }
        }
    
        // Determine if the unread anchor scroll will handle positioning
        val unreadAnchorWillHandle = startFromUnreadMessages && targetUnreadIndex != null

        // Determine if we should show the list content
        // Hide until initial scroll is complete to avoid visible jump
        // For unread anchor case: hide until hasCompletedInitialScroll
        // For default scroll-to-bottom case: hide until hasCompletedDefaultInitialScroll
        val shouldShowListContent = when {
            // Not loaded yet — show whatever we have (loading state handles visibility)
            uiState !is MessageListUIState.Loaded || messages.isEmpty() -> true
            // Unread anchor case: wait for unread anchor scroll to complete
            unreadAnchorWillHandle -> hasCompletedInitialScroll
            // GoToMessage case: no need to hide
            scrollToMessageId != null -> true
            // Default scroll-to-bottom case: wait for scroll to complete
            else -> hasCompletedDefaultInitialScroll
        }
    
        // Track if user is at bottom (last items visible due to reverseLayout=false)
        // With reverseLayout=false, user is at bottom when viewing the last items (highest indices)
        // Uses a threshold of 2 items (matching v5's lenient check) to avoid race conditions
        // where adding a new item increments totalItems before the scroll catches up.
        val isAtBottom by remember {
            derivedStateOf {
                val layoutInfo = listState.layoutInfo
                val totalItems = layoutInfo.totalItemsCount
                if (totalItems == 0) {
                    true // Empty list is considered "at bottom"
                } else {
                    val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()
                    lastVisibleItem != null && lastVisibleItem.index >= totalItems - 2
                }
            }
        }
    
        // Track new message count when scrolled up
        var newMessageCount by remember { mutableIntStateOf(0) }
    
        // Track if we need to scroll to bottom after a refresh (scroll-to-bottom button click)
        var pendingScrollToBottom by remember { mutableStateOf(false) }
    
        // Track previous message count and "was at bottom" state for auto-scroll logic.
        // These capture the state BEFORE new messages arrive, matching the kotlin XML
        // version's handleMessagesUpdate pattern where wasAtBottom is checked before
        // the adapter processes new items.
        var previousMessageCount by remember { mutableIntStateOf(0) }
    // Bottom (last) message's collision-free identity from the previous update, used to tell an
    // append (new message at the bottom) from a prepend (older page from pagination). It is the
    // id-or-muid composite, not plain id, because optimistic own sends all have id == 0 until
    // ack. See bottomMessageIdentity.
    var previousLastMessageId by remember { mutableStateOf<String?>(null) }
        var wasAtBottom by remember { mutableStateOf(true) }
    
        // Continuously sync wasAtBottom with actual scroll position.
        // This ensures that when a new message arrives, we know the user's scroll
        // position from BEFORE the message was added (not after totalItems increased).
        LaunchedEffect(isAtBottom) {
            wasAtBottom = isAtBottom
        }
    
        // Get logged in user
        val loggedInUser = remember { CometChat.getLoggedInUser() }
    
        // Derive conversation type for avatar visibility logic
        // Edge cases:
        // - Both user and group null → isGroupConversation = false
        // - Both user and group provided → group takes precedence (matches XML behavior)
        val isGroupConversation = group != null
    
        /**
         * Handles click on message preview (quoted message) to jump to parent message.
         *
         * If the quoted message is in the current list, scrolls to it and highlights.
         * If not in the list, calls ViewModel to fetch and navigate to it.
         */
        val handleMessagePreviewClick: (BaseMessage) -> Unit = remember(vm, messages) {
            { quotedMessage: BaseMessage ->
                val existingMessage = messages.find { it.id == quotedMessage.id }

                if (existingMessage != null) {
                    // Message is in current list - scroll to it directly with highlight
                    val index = messages.indexOfFirst { it.id == quotedMessage.id }
                    if (index >= 0) {
                        scope.launch {
                            // Scroll item to the top of the viewport (matching Java behavior)
                            listState.scrollToItem(index)
                            // Trigger highlight animation - start at 1.0 alpha (matching Java implementation)
                            highlightedMessageId = quotedMessage.id
                            highlightAlpha = 1.0f
                        }
                    }
                } else {
                    // Message not in list - fetch it via goToMessage
                    vm.goToMessage(quotedMessage.id, highlight = true)
                }
            }
        }

        // ========================================
        // Effects (Task 40)
        // ========================================

        // The authority a realtime reply is stamped from. Keyed on the parent object itself and kept
        // outside the init effect below: that effect is keyed on user/group and early-returns on a
        // duplicate compose, so putting this inside it would leave the ViewModel without a parent after
        // a Navigation re-compose, and would ignore a refreshed parent carrying a newer fetched flag.
        LaunchedEffect(vm, parentMessage) {
            vm.setParentMessage(parentMessage)
        }

        // ENG-39321: declare thread mode before the user/group init effect fetches, so a thread view
        // with no valid parent shows the empty state instead of the whole conversation.
        LaunchedEffect(vm, threaded) {
            vm.setThreaded(threaded)
        }

        // User/Group initialization effect
        // Navigation Compose can compose the destination multiple times during transitions,
        // causing this effect to fire redundantly with the same keys.
        // We track the last-initialized ID in the ViewModel to skip duplicate setup.
        LaunchedEffect(user?.uid, group?.guid, goToMessageId) {
            val currentId = user?.uid ?: group?.guid
            if (currentId != null && currentId == vm.getInitializedId() && goToMessageId == null) {
                return@LaunchedEffect
            }
            vm.setDisableReceipt(disableReceipt)
            vm.setHideDeleteMessage(false)
            vm.setStartFromUnreadMessages(startFromUnreadMessages)
            vm.setUnreadThreshold(unreadMessageThreshold)
            vm.setDisableSoundForMessages(disableSoundForMessages)
            customSoundForMessages?.let { vm.setCustomSoundForMessages(it) }
            vm.setLoadLastAgentConversation(loadLastAgentConversation)

            // AI feature controls
            vm.setEnableConversationStarter(enableConversationStarter)
            vm.setEnableSmartReplies(enableSmartReplies)
            vm.setEnableConversationSummary(enableConversationSummary)
            vm.setSmartReplyKeywords(smartRepliesKeywords)
            smartRepliesDelayDuration?.let { vm.setSmartRepliesDelay(it) }
        
            when {
                user != null -> {
                    // For agent chats, disable all AI features — the agent has its own
                    // greeting view with suggested messages from user metadata.
                    if (isAgentChat) {
                        vm.setEnableConversationStarter(false)
                        vm.setEnableSmartReplies(false)
                        vm.setEnableConversationSummary(false)
                    }

                    vm.setUser(
                        user = user,
                        parentMessageId = effectiveParentMessageId,
                        gotoMessageId = goToMessageId ?: 0,
                        messagesRequestBuilder = messagesRequestBuilder
                    )
                }
                group != null -> {
                    vm.setGroup(
                        group = group,
                        parentMessageId = effectiveParentMessageId,
                        gotoMessageId = goToMessageId ?: 0,
                        messagesRequestBuilder = messagesRequestBuilder
                    )
                }
            }
        
            if (isAgentChat && effectiveParentMessageId <= 0) {
                // Main agent conversation
                if (loadLastAgentConversation) {
                    // Attempt to load the most recent agent conversation thread
                    vm.fetchLastAgentConversation()
                } else {
                    // Show empty/greeting state directly, do NOT fetch messages
                    vm.setUIStateEmpty()
                }
            } else if (autoFetch && (user != null || group != null)) {
                if (goToMessageId != null && goToMessageId > 0) {
                    // Navigate to specific message (e.g., from search)
                    vm.goToMessage(goToMessageId, highlight = true)
                } else if (startFromUnreadMessages) {
                    vm.fetchMessagesWithUnreadCount()
                } else {
                    vm.fetchMessages()
                }
            }
        }
    
    // Offline reads (ENG-41087): after a newest-window refresh, stay at the bottom when the user
    // is there; otherwise the "Jump to latest" pill shows until tapped or the bottom is reached.
    LaunchedEffect(offlineJumpToLatest, isAtBottom) {
        if (offlineJumpToLatest && isAtBottom) {
            vm.consumeOfflineJumpToLatest()
            if (messages.isNotEmpty()) listState.scrollToItem(messages.lastIndex, Int.MAX_VALUE)
        }
    }

        // Scroll to message effect
        // Must depend on BOTH scrollToMessageId AND messages because:
        // 1. scrollToMessageId is set by goToMessage() BEFORE messages are populated
        // 2. When messages arrive, we need to re-check if we can scroll to the target
        // Without messages dependency, the effect runs when scrollToMessageId is set but
        // messages is still empty, so indexOfFirst returns -1 and scroll never happens.
        LaunchedEffect(scrollToMessageId, messages, highlightScroll) {
            scrollToMessageId?.let { messageId ->
                val index = messages.indexOfFirst { it.id == messageId }
                if (index >= 0) {
                    // Mark initial scroll as done so the default scroll-to-bottom
                    // effect doesn't override this goToMessage scroll
                    hasCompletedDefaultInitialScroll = true

                    // Scroll the target item to the top of the viewport
                    // This matches Java's behavior where the message appears at the top
                    listState.scrollToItem(index)

                    vm.clearScrollToMessage()

                    // Trigger highlight animation if requested - start at 1.0 alpha (matching Java)
                    if (highlightScroll) {
                        highlightedMessageId = messageId
                        highlightAlpha = 1.0f
                        vm.clearHighlightScroll()
                    }
                }
            }
        }

        // Highlight fade-out animation effect
        // When a message is highlighted, animate the alpha from 1.0 to 0 over 2 seconds
        LaunchedEffect(highlightedMessageId) {
            if (highlightedMessageId > 0) {
                // Wait a brief moment before starting fade-out
                kotlinx.coroutines.delay(100)
                // Animate alpha from current value to 0 over 2 seconds
                val startAlpha = highlightAlpha
                val duration = 2000L
                val startTime = System.currentTimeMillis()
                while (highlightAlpha > 0f) {
                    val elapsed = System.currentTimeMillis() - startTime
                    val progress = (elapsed.toFloat() / duration).coerceIn(0f, 1f)
                    highlightAlpha = startAlpha * (1f - progress)
                    if (progress >= 1f) break
                    kotlinx.coroutines.delay(16) // ~60fps
                }
                // Clear highlight after animation
                highlightedMessageId = -1L
                highlightAlpha = 0f
            }
        }

        // Initial scroll to unread anchor effect
        // When startFromUnreadMessages is enabled and we have an unread anchor,
        // scroll to position the first unread message (with separator) in the middle of the screen.
        // This runs BEFORE the first visible frame to avoid the "jump" effect.
        LaunchedEffect(targetUnreadIndex, startFromUnreadMessages) {
            if (startFromUnreadMessages && targetUnreadIndex != null && !hasCompletedInitialScroll) {
                // Wait for layout to be measured
                snapshotFlow { listState.layoutInfo.viewportSize.height }
                    .first { it > 0 }
            
                // Scroll item to top first, then center it
                listState.scrollToItem(targetUnreadIndex)
                val viewportHeight = listState.layoutInfo.viewportSize.height
                if (viewportHeight > 0) {
                    listState.scroll { scrollBy(-viewportHeight.toFloat() / 2) }
                }
                hasCompletedInitialScroll = true
            }
        }
    
        // Pagination effect - Bidirectional pagination support
        // With reverseLayout=false and messages list in [oldest, ..., newest] order:
        // - Index 0 = oldest message (at top visually)
        // - Last index = newest message (at bottom visually)
        // - Scrolling UP decreases firstVisibleIndex toward 0
        // - Scrolling DOWN increases lastVisibleIndex toward the end
        // - Fetch older messages when near the top (start of list)
        // - Fetch newer messages when near the bottom (end of list)
        LaunchedEffect(listState) {
            snapshotFlow { listState.layoutInfo }
                .map { layoutInfo ->
                    val totalItems = layoutInfo.totalItemsCount
                    val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                    val firstVisibleIndex = layoutInfo.visibleItemsInfo.firstOrNull()?.index ?: 0
                    Triple(totalItems, lastVisibleIndex, firstVisibleIndex)
                }
                .distinctUntilChanged()
                .debounce(100)
                .collect { (totalItems, lastVisibleIndex, firstVisibleIndex) ->
                    if (!isInProgress && totalItems > 0) {
                        // Fetch older messages when scrolled near the top
                        // With reverseLayout=false: firstVisibleIndex approaches 0 when scrolling up
                        // Skip for main agent conversations without loadLastAgentConversation — they don't paginate backwards
                        if (firstVisibleIndex <= 5 && hasMorePreviousMessages && !(isAgentChat && effectiveParentMessageId <= 0 && !loadLastAgentConversation)) {
                            vm.fetchMessages()
                        }
                        // Fetch newer messages when scrolled near the bottom
                        // With reverseLayout=false: lastVisibleIndex approaches totalItems-1 when scrolling down
                        else if (lastVisibleIndex >= totalItems - 5 && hasMoreNewMessages) {
                            vm.fetchNextMessages()
                        }
                    }
                }
        }
    
        // Track the ID of the last message to detect real-time new messages (not pagination)
        var lastKnownMessageId by remember { mutableStateOf(0L) }
    
        // Track the previous isInProgress state to detect when pagination completes
        var wasInProgress by remember { mutableStateOf(false) }
    
        // New message tracking effect
        // Only increment when NEW messages arrive via real-time listeners, NOT via fetchNextMessages() pagination
        // The ViewModel stores messages as [oldest, ..., newest], so new messages are appended at the end
        // 
        // Key distinction:
        // - fetchNextMessages() pagination: isInProgress transitions from true -> false when messages are added
        // - Real-time listener messages: isInProgress remains false when messages are added
        LaunchedEffect(messagesFromVm, isInProgress) {
            val currentLastMessageId = messagesFromVm.lastOrNull()?.id ?: 0L
        
            // Detect if this update came from pagination completing (isInProgress was true, now false)
            val isPaginationComplete = wasInProgress && !isInProgress
        
            // If the last message ID changed and is greater than what we knew before,
            // AND this is NOT from pagination completing, it means real-time messages arrived
            if (currentLastMessageId > lastKnownMessageId && lastKnownMessageId > 0L && !isAtBottom && !isPaginationComplete) {
                // Real-time new message arrived while user is scrolled up
                // Count only messages from OTHER users (exclude own sent messages)
                val loggedInUserId = CometChat.getLoggedInUser()?.uid
            // A swept message (offline reconnect, source == SYNC) never adds +1 (W5, BEH-SYNC-12).
                val newMessagesCount = messagesFromVm.count { 
                it.id > lastKnownMessageId && it.sender?.uid != loggedInUserId &&
                    it.source != com.cometchat.chat.models.MessageSource.SYNC
                }
                newMessageCount += newMessagesCount
            }
        
            // Reset the count and mark the newest message read once the user is at the bottom.
            // v5 parity (CometChatMessageList.handleScroll → markLastMessageAsRead): the receipt is
            // per-message, not per-conversation, so it fires once for a given message instead of on
            // every recomposition that leaves the list at the bottom. Its own guards cover own
            // messages, already-read, thread mismatch and disabled receipts. The unread count is
            // cleared locally — the server receipt is markLastMessageAsRead's job.
            if (isAtBottom) {
                newMessageCount = 0
                vm.resetUnreadCount()
                messagesFromVm.lastOrNull()?.let { vm.markLastMessageAsRead(it) }
            }
        
            // Update the last known message ID
            if (currentLastMessageId > 0L) {
                lastKnownMessageId = currentLastMessageId
            }
        
            // Track the previous isInProgress state for next iteration
            wasInProgress = isInProgress
        }
    
        // Sync newMessageCount with ViewModel's unreadCount
        // When markConversationRead() succeeds, unreadCount becomes 0, so reset local count too
        LaunchedEffect(unreadCount) {
            if (unreadCount == 0) {
                newMessageCount = 0
            }
        }
    
        // Initial scroll to bottom for default case
        // Scrolls to bottom when no goToMessage target and unread anchor won't handle it
        if (!hasCompletedDefaultInitialScroll
            && uiState is MessageListUIState.Loaded
            && messages.isNotEmpty()
            && scrollToMessageId == null
            && !unreadAnchorWillHandle
        ) {
            LaunchedEffect(Unit) {
                // Wait for the LazyColumn to have items visible on screen
                snapshotFlow { listState.layoutInfo.visibleItemsInfo.size }
                    .first { it > 0 }
                // Use a large scrollOffset to ensure the bottom of the last item is visible,
                // not just the top (important for tall message bubbles)
                listState.scrollToItem(messages.lastIndex, Int.MAX_VALUE)
                hasCompletedDefaultInitialScroll = true
            }
        }

        // Collision-free identity of the bottom (last) message. Keyed into the auto-scroll effect
        // below so the effect re-runs — and refreshes its tracking — whenever the bottom identity
        // changes, NOT only when the list size changes. This matters because an optimistic own
        // message acks IN PLACE (its id flips 0 → serverId, muid:… → id:…) with NO size change; if
        // the effect only watched size, the tracked previousLastMessageId would go stale at the
        // pre-ack value and the next prepend (same bottom message) would read as "bottom changed"
        // → a spurious snap-to-bottom. See bottomMessageIdentity / shouldScrollToBottomOnUpdate.
        val bottomMessageId: String? = bottomMessageIdentity(messages.lastOrNull())

        // Auto-scroll effect — matches the kotlin XML v6 handleMessagesUpdate logic:
        // 1. If message count increased AND user was at bottom → scroll to bottom
        // 2. If message count increased AND last message is from logged-in user → always scroll
        // This captures "wasAtBottom" before the list size changes via previousMessageCount tracking.
        //
        // Uses scrollToItem (instant) instead of animateScrollToItem to prevent the "glitch"
        // in AI agent chats where multiple rapid message additions (user msg + StreamMessage)
        // caused competing animated scrolls that visually bounced the list up and down.
        // The kotlin XML version also uses instant scroll (scrollToPositionWithOffset) for this.
        //
        // Keyed on (size, bottomMessageId): size keeps the count/within-5 tracking fresh across
        // prepends; bottomMessageId makes the in-place ack (0 → serverId, no size change) re-run
        // the effect so the tracked identity never goes stale. An in-place ack re-runs with
        // newCount == previousMessageCount, so shouldScrollToBottomOnUpdate returns false (not an
        // append) — it only refreshes tracking, it does not scroll.
        LaunchedEffect(messages.size, bottomMessageId) {
            if (!hasCompletedDefaultInitialScroll || messages.isEmpty()) {
                previousMessageCount = messages.size
                previousLastMessageId = bottomMessageId
                return@LaunchedEffect
            }

            val newCount = messages.size
            val newLastId = bottomMessageId
            val lastMessage = messages.lastOrNull()
            val loggedInUserId = loggedInUser?.uid
            val lastIsOwn = lastMessage != null && loggedInUserId != null &&
                lastMessage.sender?.uid == loggedInUserId
            val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            // A go-to-message window replaced the list (the old bottom is gone and the list no longer
            // reaches the newest message) or a jump target is pending: the scroll-to-message effect
            // owns the landing. Scrolling to the bottom here would override it, and each newer page
            // it then loads would scroll again, until the newest message (matches the View kit).
            val previousLastStillPresent = !hasMoreNewMessages || previousLastMessageId == null ||
                messages.any { bottomMessageIdentity(it) == previousLastMessageId }
            if (scrollToMessageId != null) {
                previousMessageCount = newCount
                previousLastMessageId = newLastId
                return@LaunchedEffect
            }

            // Only a genuine append (new message at the bottom) scrolls. A prepend (older page
            // from pagination) grows the count but leaves the bottom message unchanged, so it
            // must NOT scroll — otherwise a fling up that triggers the older-page fetch snaps the
            // list back to the bottom. The previousMessageCount > 0 guard keeps the first-load
            // scroll owned by the dedicated initial-scroll effect. See shouldScrollToBottomOnUpdate.
            if (previousMessageCount > 0 &&
                shouldScrollToBottomOnUpdate(
                    previousCount = previousMessageCount,
                    newCount = newCount,
                    previousLastId = previousLastMessageId,
                    newLastId = newLastId,
                    wasAtBottom = wasAtBottom,
                    scrollToBottomOnNewMessage = scrollToBottomOnNewMessage,
                    lastIsOwn = lastIsOwn,
                    lastVisiblePos = lastVisibleIndex,
                    previousLastStillPresent = previousLastStillPresent
                )
            ) {
                listState.scrollToItem(messages.lastIndex, Int.MAX_VALUE)
            }

            // Update tracking state for the next change
            previousMessageCount = newCount
            previousLastMessageId = newLastId
        }
    
        // Scroll to bottom after refresh (triggered by scroll-to-bottom button click)
        // This effect watches for the pendingScrollToBottom flag and scrolls when messages are loaded
        LaunchedEffect(pendingScrollToBottom, messages.size, uiState) {
            if (pendingScrollToBottom && uiState is MessageListUIState.Loaded && messages.isNotEmpty()) {
                listState.scrollToItem(messages.lastIndex, Int.MAX_VALUE)
                pendingScrollToBottom = false
            }
        }
    
        // Observe removeConversationStarter event to hide conversation starter view
        // This is emitted when a message is added to the conversation
        LaunchedEffect(Unit) {
            vm.removeConversationStarter.collect {
                showConversationStarter = false
            }
        }
    
        // Reset showConversationStarter when conversation starter is re-enabled or user/group changes
        LaunchedEffect(enableConversationStarter, user?.uid, group?.guid) {
            if (enableConversationStarter) {
                showConversationStarter = true
            }
        }
    
        // Observe removeConversationSummary event to hide conversation summary view
        // This is emitted when the user dismisses the summary
        LaunchedEffect(Unit) {
            vm.removeConversationSummary.collect {
                showConversationSummary = false
            }
        }
    
        // Reset showConversationSummary when conversation summary is re-enabled or user/group changes
        LaunchedEffect(enableConversationSummary, user?.uid, group?.guid) {
            if (enableConversationSummary) {
                showConversationSummary = true
            }
        }
    
        // Observe scrollToBottomEvent to scroll to newest messages
        // This is emitted after initial message load and when new messages arrive
        // With reverseLayout=false, newest messages are at the end (highest index)
        //
        // Uses scrollToItem (instant) instead of animateScrollToItem to prevent
        // competing animations in AI agent chats. When the ViewModel emits this event
        // (e.g., for incoming AI response), the auto-scroll LaunchedEffect(messages.size)
        // may also fire simultaneously. Two concurrent animateScrollToItem calls cause
        // the visible "bounce" glitch. Instant scroll matches kotlin XML's behavior
        // (scrollToPositionWithOffset via post{}).
        LaunchedEffect(Unit) {
            vm.scrollToBottomEvent.collect {
                if (messages.isNotEmpty()) {
                    listState.scrollToItem(messages.lastIndex.coerceAtLeast(0), Int.MAX_VALUE)
                    if (!hasCompletedDefaultInitialScroll) {
                        hasCompletedDefaultInitialScroll = true
                    }
                }
            }
        }
    
        // Get receiver ID for ComposeMessage event
        val receiverId = remember(user, group) {
            user?.uid ?: group?.guid ?: ""
        }

        // Observe delete confirmation requests from ViewModel
        // Instead of collecting from SharedFlow (which can have duplicate collectors
        // when the composable is in multiple composition scopes due to Dialog overlays),
        // we set deleteConfirmationMessage directly from handleMessageOptionSelected.
        // The ViewModel's requestDeleteMessage/SharedFlow path is bypassed for Compose.
    
        // Observe message sender fetched from ViewModel
        // When the user selects "Message Privately", the ViewModel fetches the sender
        // and emits the User via SharedFlow. The composable invokes the callback.
        LaunchedEffect(Unit) {
            vm.messageSenderFetched.collect { fetchedUser ->
                onMessagePrivately?.invoke(fetchedUser)
            }
        }
    
        // Observe flag state from ViewModel
        // When the user reports a message, the ViewModel updates the flag state.
        val flagState by vm.flagState.collectAsState()
        LaunchedEffect(flagState) {
            when (flagState) {
                is MessageFlagState.Success -> {
                    showFlagDialog = false
                    flagDialogMessage = null
                    showFlagError = false
                    showFlagProgress = false
                    vm.resetFlagState()
                }
                is MessageFlagState.Error -> {
                    showFlagError = true
                    showFlagProgress = false
                    vm.resetFlagState()
                }
                is MessageFlagState.InProgress -> {
                    // Progress is shown by the dialog
                }
                is MessageFlagState.Idle -> {
                    // No action needed
                }
            }
        }

        // Observe message translation completions from ViewModel (ENG-57925).
        // translateMessage() writes the translation into the same message instance in place, so
        // vm.messages does not change and the row would only redraw after being scrolled off
        // screen. Bump a per-message revision; the row is keyed on it and is recreated.
        LaunchedEffect(vm) {
            vm.messageTranslated.collect { translated ->
                translationRevisions[translated.id] = (translationRevisions[translated.id] ?: 0) + 1
            }
        }

        // ========================================
        // UI Rendering (Task 41)
        // ========================================
    
        val shape = RoundedCornerShape(style.cornerRadius)
    
        Column(modifier = modifier.fillMaxSize()) {
            listHeaderView?.invoke()

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(color = style.backgroundColor, shape = shape)
                .then(
                    if (style.strokeWidth > 0.dp) {
                        Modifier.border(style.strokeWidth, style.strokeColor, shape)
                    } else {
                        Modifier
                    }
                )
                .semantics { contentDescription = cdHoist1 }
        ) {
            when (uiState) {
                // Loading state — skip for main agent conversations without loadLastAgentConversation
                // (greeting view handles it). When loadLastAgentConversation is true, show loading.
                is MessageListUIState.Loading -> {
                    if (isAgentChat && effectiveParentMessageId <= 0 && !loadLastAgentConversation) {
                        // Agent main conversation: skip loading shimmer, the Empty state
                        // will show the greeting view once the ViewModel settles.
                    } else if (!hideLoadingState) {
                        loadingView?.invoke() ?: DefaultLoadingView()
                    }
                }
            
                // Empty state
                is MessageListUIState.Empty -> {
                    // Show conversation starter if enabled and starters have been fetched
                    val shouldShowConversationStarter = enableConversationStarter &&
                        showConversationStarter && 
                        conversationStarterUIState !is ConversationStarterUIState.Idle
                
                    if (shouldShowConversationStarter) {
                        // Handle conversation starter click
                        val handleConversationStarterClick: (String, Int) -> Unit = { starter, position ->
                            if (onConversationStarterClick != null) {
                                // Use custom callback if provided
                                onConversationStarterClick.invoke(starter, position)
                            } else {
                                // Default behavior: emit ComposeMessage event
                                CometChatEvents.emitUIEvent(
                                    CometChatUIEvent.ComposeMessage(
                                        id = receiverId,
                                        text = starter
                                    )
                                )
                            }
                            // Clear conversation starter after selection
                            vm.clearConversationStarter()
                        }
                    
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (conversationStarterView != null) {
                                // Use custom conversation starter view
                                conversationStarterView.invoke(
                                    conversationStarterUIState,
                                    handleConversationStarterClick
                                )
                            } else {
                                // Use default conversation starter view
                                CometChatAIConversationStarterView(
                                    uiState = conversationStarterUIState,
                                    style = conversationStarterStyle,
                                    onClick = handleConversationStarterClick
                                )
                            }
                        }
                    } else if (!hideEmptyState) {
                        emptyView?.invoke() ?: DefaultEmptyView(
                            style = style,
                            user = user,
                            group = group,
                            isAgentChat = isAgentChat,
                            onSuggestedMessageClick = { suggestion ->
                                CometChatEvents.emitUIEvent(
                                    CometChatUIEvent.ComposeMessage(
                                        id = receiverId,
                                        text = suggestion
                                    )
                                )
                            }
                        )
                    }
                    onEmpty?.invoke()
                }
            
                // Error state
                is MessageListUIState.Error -> {
                    val error = (uiState as MessageListUIState.Error).exception
                    if (!hideErrorState) {
                    errorView?.invoke { vm.fetchMessages() }
                        ?: if (vm.isOfflineConnectError(uiState as MessageListUIState.Error)) {
                            // D84 rule 3: offline with nothing on screen: the offline state, no Retry.
                            OfflineConnectView(style)
                        } else {
                            DefaultErrorView(
                            style = style,
                            onRetry = { vm.fetchMessages() }
                        )
                    }
                }
                if (vm.isOfflineOn) {
                    // Once per error, not per recomposition (ENG-41551 / D84: an offline open with
                    // nothing cached lands here, so a recomposing offline state is common).
                    LaunchedEffect(error) {
                        currentOnError?.invoke(
                            error as? CometChatException
                                ?: CometChatException("Unknown", error.message ?: "Unknown error")
                        )
                    }
                } else {
                    // Offline off: exactly as before the offline feature (D84 rule 11).
                    onError?.invoke(
                        error as? CometChatException
                            ?: CometChatException("Unknown", error.message ?: "Unknown error")
                    )
                }
            }
            
                // Loaded state
                is MessageListUIState.Loaded -> {
                    onLoad?.invoke(messages)
                
                    // Track the topmost visible message for sticky date header
                    // With reverseLayout=false and messages list in [oldest, ..., newest] order:
                    // - visibleItemsInfo is ordered from top to bottom (index 0 = top, last = bottom)
                    // - firstVisibleIndex points to the topmost visible item
                    // - We want the timestamp of that message for the sticky header
                    //
                    // Key insight for reverseLayout=false:
                    // - firstVisibleItemIndex is the TOP of the visible area (oldest visible messages)
                    // - visibleItemsInfo.firstOrNull()?.index is the TOP of the visible area
                    val topmostVisibleMessageTimestamp by remember(messages) {
                        derivedStateOf {
                            val firstVisibleIndex = listState.layoutInfo.visibleItemsInfo.firstOrNull()?.index
                            if (firstVisibleIndex != null && firstVisibleIndex < messages.size) {
                                messages[firstVisibleIndex].sentAt
                            } else if (messages.isNotEmpty()) {
                                messages.first().sentAt // oldest message
                            } else {
                                0L
                            }
                        }
                    }
                
                    // Calculate the date ID for the sticky header
                    // This is used to coordinate with date separators to prevent duplicate dates
                    // When the sticky header shows a date, we hide the inline date separator for that date
                    val stickyHeaderDate = remember(topmostVisibleMessageTimestamp) {
                        if (topmostVisibleMessageTimestamp > 0L) {
                            getDateId(topmostVisibleMessageTimestamp)
                        } else null
                    }
                
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Track whether the list content fills the viewport.
                        // Used to coordinate sticky header visibility and inline date separator suppression.
                        val isListScrollable by remember {
                            derivedStateOf {
                                listState.canScrollForward || listState.canScrollBackward
                            }
                        }

                        // Message list
                        // Use alpha to hide list during initial scroll to prevent visible "jump"
                        LazyColumn(
                            state = listState,
                            reverseLayout = false,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { alpha = if (shouldShowListContent) 1f else 0f }
                        ) {
                            // Message items
                            // Note: messages list is in chronological order [oldest, ..., newest]:
                            // - index 0 = oldest message (at top visually)
                            // - last index = newest message (at bottom visually)
                            // - index-1 = older message (above current in visual order)
                            itemsIndexed(
                                items = messages,
                                key = { _, message ->
                                // Offline off: today's key (id; StreamMessages with id=0 use
                                // muid, else hashCode). Offline on: the render key (ENG-41087).
                                messageListItemKey(message, offlineKeyMode)
                                }
                            ) { index, message ->
                                // With chronological list, index-1 is the OLDER message (visually above)
                                val previousMessage = messages.getOrNull(index - 1)
                            
                                // Determine if this message needs a date separator
                                val needsDateSeparator = !hideDateSeparator &&
                                        shouldShowDateSeparator(message, previousMessage)
                            
                                // Determine if the separator should be visually hidden (but still occupy space)
                                // to avoid layout oscillation when the sticky header shows the same date.
                                // Using alpha instead of conditional composition prevents the feedback loop
                                // where hiding the separator shifts layout → changes first visible item →
                                // changes sticky header date → shows separator again → repeat (vibration).
                                val isSeparatorHiddenByStickyHeader = needsDateSeparator &&
                                        isListScrollable && isDateSeparatorHiddenByStickyHeader(
                                            messageIndex = index,
                                            messageDate = getDateId(message.sentAt),
                                            stickyHeaderDate = stickyHeaderDate,
                                            firstVisibleIndex = listState.layoutInfo.visibleItemsInfo.firstOrNull()?.index
                                        )
                            
                                // Compute bubble alignment for this message
                                val alignment = remember(message.id, message.sender?.uid, loggedInUser?.uid) {
                                    getMessageAlignment(message, loggedInUser)
                                }
                                // When messageAlignment is LEFT_ALIGNED, override alignment to LEFT
                                // regardless of sender (except for CENTER-aligned action messages)
                                val bubbleAlignment = remember(alignment, messageAlignment) {
                                    if (messageAlignment == UIKitConstants.MessageListAlignment.LEFT_ALIGNED) {
                                        // LEFT_ALIGNED mode: all messages align LEFT
                                        UIKitConstants.MessageBubbleAlignment.LEFT
                                    } else {
                                        // STANDARD mode: use normal alignment based on sender
                                        when (alignment) {
                                            MessageAlignment.LEFT -> UIKitConstants.MessageBubbleAlignment.LEFT
                                            MessageAlignment.RIGHT -> UIKitConstants.MessageBubbleAlignment.RIGHT
                                            MessageAlignment.CENTER -> UIKitConstants.MessageBubbleAlignment.CENTER
                                        }
                                    }
                                }
                            
                                // Check if this message is the first unread message (unread anchor)
                                val isUnreadAnchor = unreadAnchorId != null && message.id == unreadAnchorId
                            
                                Column {
                                    // Date separator (shown above message in visual order)
                                    // Always compose when needed to maintain stable layout;
                                    // use alpha=0 to visually hide when the sticky header covers it.
                                    if (needsDateSeparator) {
                                        DateSeparator(
                                            timestamp = message.sentAt,
                                            style = style,
                                            modifier = Modifier.graphicsLayer {
                                                alpha = if (isSeparatorHiddenByStickyHeader) 0f else 1f
                                            },
                                            dateFormat = dateFormat,
                                            dateTimeFormatter = dateTimeFormatter
                                        )
                                    }
                                
                                    // New messages separator (shown above the first unread message)
                                    // Rendered after date separator so it appears below the date
                                    if (isUnreadAnchor && !hideNewMessagesSeparator) {
                                        newMessagesSeparatorView?.invoke() ?: NewMessagesSeparator(
                                            style = style
                                        )
                                    }

                                    // Calculate highlight color for this message
                                    // Applied at MessageBubbleWrapper level to cover full row width
                                    val messageHighlightColor = if (message.id == highlightedMessageId && highlightAlpha > 0f) {
                                        CometChatTheme.colorScheme.extendedPrimaryColor800.copy(alpha = highlightAlpha)
                                    } else {
                                        Color.Transparent
                                    }

                                    // SwipeToReplyWrapper wraps the full row so the reply icon
                                    // is positioned relative to the row edge (matching Kotlin XML)
                                    SwipeToReplyWrapper(
                                        message = message,
                                        enabled = effectiveSwipeToReplyEnabled,
                                        onReply = { msg -> vm.onMessageReply(msg) }
                                    ) {
                                        // ENG-36737: group a multi-attachment batch by batchId list
                                        // adjacency (iOS contract). Messages are chronological (older =
                                        // index-1, above; newer = index+1, below). Avatar/name show on
                                        // the first (oldest), time/receipt on the last (newest); tighten
                                        // the gap between consecutive same-batch bubbles.
                                        val curBatchId = message.batchId()
                                        val isBatched = enableMultipleAttachments && curBatchId != null
                                        val isFirstInBatch = !isBatched ||
                                            messages.getOrNull(index - 1)?.batchId() != curBatchId
                                        val isLastInBatch = !isBatched ||
                                            messages.getOrNull(index + 1)?.batchId() != curBatchId
                                        // Same-batch bubbles sit tight: the bubble's own Row already adds
                                        // 4dp top+bottom (8dp between adjacent bubbles), so the wrapper
                                        // adds 0 on shared batch edges. Distinct messages keep 8dp.
                                        val batchTopPadding = if (isBatched && !isFirstInBatch) 0.dp else 8.dp
                                        val batchBottomPadding = if (isBatched && !isLastInBatch) 0.dp else 8.dp
                                        MessageBubbleWrapper(
                                            alignment = bubbleAlignment,
                                            highlightColor = messageHighlightColor,
                                            topPadding = batchTopPadding,
                                            bottomPadding = batchBottomPadding
                                        ) {
                                          CompositionLocalProvider(
                                            LocalEnableMultipleAttachments provides enableMultipleAttachments,
                                            // ENG-58567: "+N" opens the reaction list on "All".
                                            LocalOnReactionOverflowClick provides handleReactionOverflowClick
                                          ) {
                                       // Offline send caption (W4): ON path only; NONE with offline off.
                                       val offlineCaption = com.cometchat.uikit.core.offline.OfflineRowState
                                           .caption(message, offlineSendUiOn)
                                       val renderMessageItem: @Composable () -> Unit = {
                                            MessageListItem(
                                                isBatched = isBatched,
                                                isFirstInBatch = isFirstInBatch,
                                                isLastInBatch = isLastInBatch,
                                                message = message,
                                                loggedInUser = loggedInUser,
                                                style = style,
                                                bubbleFactories = factoryMap,
                                                hideAvatar = hideAvatar,
                                                isGroupConversation = isGroupConversation,
                                                isAgentChat = isAgentChat,
                                                hideReceipts = hideReceipts,
                                                hideReactions = hideReactions,
                                                hideGroupActionMessages = hideGroupActionMessages,
                                                hideModerationView = hideModerationView,
                                                timeStampAlignment = timeStampAlignment,
                                                messageListAlignment = messageAlignment,
                                                incomingMessageBubbleStyle = style.incomingMessageBubbleStyle,
                                                outgoingMessageBubbleStyle = style.outgoingMessageBubbleStyle,
                                                leadingView = leadingView,
                                                headerView = headerView,
                                                replyView = replyView,
                                                contentView = contentView,
                                                bottomView = bottomView,
                                                statusInfoView = statusInfoView,
                                                threadView = threadView,
                                                footerView = footerView,
                                            // Offline (G4): tapping a failed unsent row (its receipt
                                            // included) retries; the integrator still gets the click.
                                            onMessageClick = if (offlineCaption ==
                                                com.cometchat.uikit.core.offline.OfflineRowState.Caption.NOT_SENT_TAP_TO_RETRY
                                            ) {
                                                { msg ->
                                                    vm.handleMessageOptionClick(
                                                        context, UIKitConstants.MessageOption.RETRY, msg
                                                    )
                                                    onMessageClick?.invoke(msg)
                                                    Unit
                                                }
                                            } else {
                                                onMessageClick
                                            },
                                                onMessageLongClick = handleMessageLongClick,
                                                onThreadRepliesClick = onThreadRepliesClick,
                                                onReactionClick = onReactionClick ?: { msg, emoji ->
                                                    // Default toggle: remove if already reacted, add otherwise
                                                    val alreadyReacted = msg.reactions?.any {
                                                        it.reaction == emoji && it.reactedByMe
                                                    } == true
                                                    if (alreadyReacted) {
                                                        vm.removeReaction(msg, emoji)
                                                    } else {
                                                        vm.addReaction(msg, emoji)
                                                    }
                                                },
                                                onReactionLongClick = onReactionLongClick ?: { msg, emoji ->
                                                    reactionListMessage = msg
                                                    reactionListSelectedEmoji = emoji
                                                    showReactionListSheet = true
                                                },
                                                onAddMoreReactionsClick = onAddMoreReactionsClick ?: { msg ->
                                                    emojiKeyboardMessage = msg
                                                    showEmojiKeyboardSheet = true
                                                },
                                                onMessagePreviewClick = handleMessagePreviewClick,
                                                // Pass -1 for highlightedMessageId since highlight is now at wrapper level
                                                highlightedMessageId = -1L,
                                                highlightAlpha = 0f,
                                                textFormatters = effectiveTextFormatters,
                                                timeFormat = effectiveTimePattern,
                                                dateTimeFormatter = bubbleDateTimeFormatter
                                            )
                                          }
                                       // Recreate the row when its message was translated in place
                                       // (ENG-57925), as scrolling it off screen and back would.
                                       key(translationRevisions[message.id] ?: 0) {
                                       if (offlineCaption == com.cometchat.uikit.core.offline.OfflineRowState.Caption.NONE) {
                                           renderMessageItem()
                                       } else {
                                           Column(horizontalAlignment = Alignment.End) {
                                               renderMessageItem()
                                               OfflineRowCaption(offlineCaption, offlineRowStyle) {
                                                   vm.handleMessageOptionClick(
                                                       context, UIKitConstants.MessageOption.RETRY, message
                                                   )
                                               }
                                           }
                                       }
                                       }
                                      }
                                        }
                                    }
                                }
                            }

                            // Loading indicator at the start (top visually with reverseLayout=false)
                            // This shows when loading older messages via pagination
                            if (isInProgress) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = CometChatTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                        }
                    
                        // Sticky date header overlay (shown at top of list when scrollable)
                        // Only show when:
                        // 1. hideStickyDate is false
                        // 2. There are messages with valid timestamps
                        // 3. Content fills the viewport (canScrollForward or canScrollBackward)
                        //    When content doesn't fill the viewport (few messages with Arrangement.Bottom),
                        //    inline date separators are already visible, so the sticky header is hidden
                        //    to avoid overlapping the first message bubble.
                        if (!hideStickyDate && messages.isNotEmpty() && topmostVisibleMessageTimestamp > 0L && isListScrollable) {
                            StickyDateHeader(
                                timestamp = topmostVisibleMessageTimestamp,
                                style = style,
                                modifier = Modifier.align(Alignment.TopCenter),
                                dateFormat = dateFormat,
                                dateTimeFormatter = dateTimeFormatter
                            )
                        }
                    
                        // Conversation summary view (shown at top of list when enabled)
                        // Displayed when there are many unread messages (above threshold)
                        val shouldShowConversationSummary = enableConversationSummary && 
                            showConversationSummary && 
                            conversationSummaryUIState !is ConversationSummaryUIState.Idle
                    
                        if (shouldShowConversationSummary) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                if (conversationSummaryView != null) {
                                    // Use custom conversation summary view
                                    conversationSummaryView.invoke(
                                        conversationSummaryUIState,
                                        { vm.dismissConversationSummary() }
                                    )
                                } else {
                                    // Use default conversation summary view
                                    CometChatAIConversationSummaryView(
                                        uiState = conversationSummaryUIState,
                                        style = conversationSummaryStyle,
                                        onCloseClick = { vm.dismissConversationSummary() }
                                    )
                                }
                            }
                        }
                    
                        // Smart replies view (shown at bottom of list when enabled)
                        // Displayed when smart replies are available after receiving a message
                        val shouldShowSmartReplies = enableSmartReplies && 
                            smartRepliesUIState !is SmartRepliesUIState.Idle
                    
                        if (shouldShowSmartReplies) {
                            // Handle smart reply click
                            val handleSmartReplyClick: (String, Int) -> Unit = { reply, position ->
                                if (onSmartReplyClick != null) {
                                    // Use custom callback if provided
                                    onSmartReplyClick.invoke(reply, position)
                                } else {
                                    // Default behavior: emit ComposeMessage event
                                    CometChatEvents.emitUIEvent(
                                        CometChatUIEvent.ComposeMessage(
                                            id = receiverId,
                                            text = reply
                                        )
                                    )
                                }
                                // Clear smart replies after selection
                                vm.clearSmartReplies()
                            }
                        
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                if (smartRepliesView != null) {
                                    // Use custom smart replies view
                                    smartRepliesView.invoke(
                                        smartRepliesUIState,
                                        handleSmartReplyClick,
                                        { vm.clearSmartReplies() }
                                    )
                                } else {
                                    // Use default smart replies view
                                    CometChatAISmartRepliesView(
                                        uiState = smartRepliesUIState,
                                        style = smartRepliesStyle,
                                        onClick = handleSmartReplyClick,
                                        onCloseClick = { vm.clearSmartReplies() }
                                    )
                                }
                            }
                        }
                    
                    // Offline reads (ENG-41087): "Connect to load more" edges and the
                    // "Jump to latest" pill. Overlays, so list indices are untouched.
                    if (offlineLoadMoreOlder) {
                        OfflineLoadMoreEdge(
                            onClick = { vm.retryOfflineLoadMore() },
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 40.dp)
                        )
                    }
                    if (offlineLoadMoreNewer) {
                        OfflineLoadMoreEdge(
                            onClick = { vm.retryOfflineLoadMore() },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp)
                        )
                    } else if (offlineJumpToLatest && !isAtBottom) {
                        OfflineJumpToLatestPill(
                            onClick = {
                                vm.consumeOfflineJumpToLatest()
                                scope.launch {
                                    if (messages.isNotEmpty()) {
                                        listState.scrollToItem(messages.lastIndex, Int.MAX_VALUE)
                                    }
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp)
                        )
                    }

                        // New message indicator / Scroll-to-bottom button
                        // Show whenever user is NOT at bottom, regardless of new message count
                        // This matches the XML implementation behavior
                        if (!isAtBottom) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 8.dp, bottom = 8.dp)
                            ) {
                                newMessageIndicatorView?.invoke(newMessageCount) {
                                    // Scroll-to-bottom works independently from streaming.
                                    // If we already have the latest messages, just scroll.
                                    // Only clear+refetch when user has paginated away.
                                    newMessageCount = 0
                                    if (hasMoreNewMessages) {
                                        // User paginated away — need to refetch latest messages
                                        pendingScrollToBottom = true
                                        vm.clear()
                                        vm.fetchMessages()
                                    } else {
                                        // User has the latest messages — just scroll to bottom
                                        scope.launch {
                                            if (messages.isNotEmpty()) {
                                                listState.scrollToItem(messages.lastIndex, Int.MAX_VALUE)
                                            }
                                        }
                                    }
                                } ?: DefaultNewMessageIndicator(
                                    count = newMessageCount,
                                    style = style,
                                    onClick = {
                                        // Scroll-to-bottom works independently from streaming.
                                        // If we already have the latest messages, just scroll.
                                        // Only clear+refetch when user has paginated away.
                                        newMessageCount = 0
                                        if (hasMoreNewMessages) {
                                            // User paginated away — need to refetch latest messages
                                            pendingScrollToBottom = true
                                            vm.clear()
                                            vm.fetchMessages()
                                        } else {
                                            // User has the latest messages — just scroll to bottom
                                            scope.launch {
                                                if (messages.isNotEmpty()) {
                                                    listState.scrollToItem(messages.lastIndex, Int.MAX_VALUE)
                                                }
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

            listFooterView?.invoke()
        }

        // Delete confirmation dialog
        // Shown when the ViewModel emits a delete confirmation request via SharedFlow
        deleteConfirmationMessage?.let { message ->
            CometChatConfirmDialog(
                title = stringResource(R.string.cometchat_delete_message_title),
                subtitle = stringResource(R.string.cometchat_delete_message_subtitle),
                positiveButtonText = stringResource(R.string.cometchat_delete),
                negativeButtonText = stringResource(R.string.cometchat_cancel),
                icon = painterResource(R.drawable.cometchat_ic_delete),
                style = style.deleteDialogStyle ?: CometChatConfirmDialogStyle.deleteConfirmation(
                    icon = painterResource(R.drawable.cometchat_ic_delete)
                ),
                dismissOnClickOutside = false,
                onPositiveClick = {
                    vm.deleteMessage(message)
                    deleteConfirmationMessage = null
                },
                onNegativeClick = {
                    deleteConfirmationMessage = null
                },
                onDismiss = {
                    deleteConfirmationMessage = null
                }
            )
        }

        // Pin / save confirmation dialog. Non-destructive (no icon, primary positive button), matching
        // the View module. On confirm it fires the SDK call and toasts the result.
        pinSaveConfirmation?.let { (optionId, message) ->
            val (titleRes, bodyRes, positiveRes) = when (optionId) {
                UIKitConstants.MessageOption.PIN -> Triple(
                    R.string.cometchat_pin_message_confirm_title,
                    R.string.cometchat_pin_message_confirm_body,
                    R.string.cometchat_pin
                )
                UIKitConstants.MessageOption.UNPIN -> Triple(
                    R.string.cometchat_unpin_message_confirm_title,
                    R.string.cometchat_unpin_message_confirm_body,
                    R.string.cometchat_unpin
                )
                UIKitConstants.MessageOption.SAVE -> Triple(
                    R.string.cometchat_save_message_confirm_title,
                    R.string.cometchat_save_message_confirm_body,
                    R.string.cometchat_save
                )
                else -> Triple(
                    R.string.cometchat_unsave_message_confirm_title,
                    R.string.cometchat_unsave_message_confirm_body,
                    R.string.cometchat_unsave
                )
            }
            CometChatConfirmDialog(
                title = stringResource(titleRes),
                subtitle = stringResource(bodyRes),
                positiveButtonText = stringResource(positiveRes),
                negativeButtonText = stringResource(R.string.cometchat_cancel),
                hideIcon = true,
                // Non-destructive: primary (purple) positive button, not the default red (View parity).
                style = CometChatConfirmDialogStyle.default(
                    positiveButtonBackgroundColor = CometChatTheme.colorScheme.primary
                ),
                dismissOnClickOutside = false,
                onPositiveClick = {
                    performPinSaveAction(context, optionId, message, kitSnackbar, vm)
                    pinSaveConfirmation = null
                },
                onNegativeClick = { pinSaveConfirmation = null },
                onDismiss = { pinSaveConfirmation = null }
            )
        }

        // Flag message dialog
        // Shown when the user selects the REPORT option
        if (showFlagDialog && flagDialogMessage != null) {
            CometChatFlagMessageDialog(
                flagReasons = flagReasons,
                showError = showFlagError,
                showProgress = showFlagProgress,
                dismissOnClickOutside = false,
                onReportClick = { flagDetail ->
                    showFlagProgress = true
                    showFlagError = false
                    flagDialogMessage?.let { message ->
                        vm.flagMessage(message, flagDetail.reasonId ?: "", flagDetail.remark ?: "")
                    }
                },
                onCancelClick = {
                    showFlagDialog = false
                    flagDialogMessage = null
                    showFlagError = false
                    showFlagProgress = false
                },
                onCloseClick = {
                    showFlagDialog = false
                    flagDialogMessage = null
                    showFlagError = false
                    showFlagProgress = false
                },
                onDismiss = {
                    showFlagDialog = false
                    flagDialogMessage = null
                    showFlagError = false
                    showFlagProgress = false
                }
            )
        }

        // Message popup menu overlay
        // Shown when a message is long-pressed with computed options
        if (showPopupMenu && longPressedMessage != null) {
            val popupMessage = longPressedMessage!!

            // Determine quick reactions visibility based on message properties
        val showReactions = showQuickReactions(popupMessage, hideMessageReactionOption, offlineSendUiOn)

            // Compute bubble alignment for the preview
            val previewAlignment = getMessageAlignment(popupMessage)
            val bubbleAlignment = if (messageAlignment == UIKitConstants.MessageListAlignment.LEFT_ALIGNED) {
                UIKitConstants.MessageBubbleAlignment.LEFT
            } else {
                when (previewAlignment) {
                    MessageAlignment.LEFT -> UIKitConstants.MessageBubbleAlignment.LEFT
                    MessageAlignment.RIGHT -> UIKitConstants.MessageBubbleAlignment.RIGHT
                    MessageAlignment.CENTER -> UIKitConstants.MessageBubbleAlignment.CENTER
                }
            }

            CometChatMessagePopupMenu(
                message = popupMessage,
                menuItems = messageOptions,
                quickReactions = quickReactions,
                showQuickReactions = showReactions,
                messageAlignment = messageAlignment,
                style = style.messageOptionSheetStyle ?: CometChatMessagePopupMenuStyle.default(),
                onOptionClick = { option ->
                    val clickHandler = option.onClick
                    if (clickHandler != null) {
                        clickHandler.invoke()
                    } else {
                        handleMessageOptionSelected(option.id, popupMessage)
                    }
                    showPopupMenu = false
                },
                onReactionClick = { emoji ->
                    if (onQuickReactionClick != null) {
                        onQuickReactionClick.invoke(popupMessage, emoji)
                    } else {
                        vm.addReaction(popupMessage, emoji)
                    }
                    showPopupMenu = false
                    longPressedMessage = null
                    messageOptions = emptyList()
                },
                onEmojiPickerClick = {
                    onEmojiPickerClick?.invoke(popupMessage)
                    showPopupMenu = false
                    longPressedMessage = null
                    messageOptions = emptyList()
                },
                onDismiss = {
                    showPopupMenu = false
                    longPressedMessage = null
                    messageOptions = emptyList()
                },
                messageBubbleContent = {
                    // Filter the appropriate factory from the map based on message type
                    val popupFactory = remember(popupMessage.id, popupMessage.deletedAt, factoryMap) {
                        factoryMap[buildFactoryKey(popupMessage)]
                    }
                
                    PopupPreviewBubble(
                        message = popupMessage,
                        alignment = bubbleAlignment,
                        style = style,
                        factory = popupFactory,
                        timeStampAlignment = timeStampAlignment,
                        textFormatters = effectiveTextFormatters,
                        timeFormat = effectiveTimePattern,
                        dateTimeFormatter = bubbleDateTimeFormatter,
                        enableMultipleAttachments = enableMultipleAttachments,
                        hideReceipts = hideReceipts,
                        hideReactions = hideReactions,
                        hideModerationView = hideModerationView
                    )
                }
            )
        }

        // Dismiss popup menu when the displayed message is deleted
        LaunchedEffect(Unit) {
            vm.messageDeleted.collect { deletedMessage ->
                if (showPopupMenu && longPressedMessage != null
                    && deletedMessage.id == longPressedMessage?.id
                ) {
                    showPopupMenu = false
                    longPressedMessage = null
                    messageOptions = emptyList()
                }
            }
        }

        // Message Information bottom sheet
        if (showMessageInformation && messageInformationMessage != null) {
            val messageInformationBaseStyle =
                style.messageInformationStyle ?: CometChatMessageInformationStyle.default()
            CometChatMessageInformation(
                message = messageInformationMessage!!,
                style = messageInformationBaseStyle.copy(
                    messageBubbleStyle = messageInformationBaseStyle.messageBubbleStyle
                        ?: style.messageInformationBubbleStyle()
                ),
                bubbleFactories = bubbleFactories,
                textFormatters = effectiveTextFormatters,
                onDismiss = {
                    showMessageInformation = false
                    messageInformationMessage = null
                },
                onError = onError
            )
        }

        // Reaction list bottom sheet
        // Shown when a reaction is long-clicked (default handler) — mirrors the Java UIKit behavior
        // Java UIKit opens the bottom sheet at 50% of screen height
        if (showReactionListSheet && reactionListMessage != null) {
            val reactionSheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = false
            )

            ModalBottomSheet(
                onDismissRequest = {
                    showReactionListSheet = false
                    reactionListMessage = null
                    reactionListSelectedEmoji = null
                },
                sheetState = reactionSheetState,
                shape = RoundedCornerShape(
                    topStart = reactionListStyle.cornerRadius,
                    topEnd = reactionListStyle.cornerRadius,
                    bottomStart = 0.dp,
                    bottomEnd = 0.dp
                ),
                containerColor = reactionListStyle.backgroundColor,
                scrimColor = Color.Black.copy(alpha = 0.5f),
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .size(width = 32.dp, height = 4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(reactionListStyle.strokeColor)
                    )
                }
            ) {
                CometChatOverlayDirection {
                    CometChatReactionList(
                        baseMessage = reactionListMessage!!,
                        selectedReaction = reactionListSelectedEmoji,
                        reactionsRequestBuilder = reactionsRequestBuilder,
                        style = reactionListStyle,
                        modifier = Modifier.fillMaxHeight(0.5f),
                        onEmpty = {
                            showReactionListSheet = false
                            reactionListMessage = null
                            reactionListSelectedEmoji = null
                        }
                    )
            
                }
            }
        }

        // Emoji keyboard bottom sheet
        // Shown when the "+" add-more-reactions button is clicked in the message bubble footer
        if (showEmojiKeyboardSheet && emojiKeyboardMessage != null) {
            val emojiSheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = false
            )

            ModalBottomSheet(
                onDismissRequest = {
                    showEmojiKeyboardSheet = false
                    emojiKeyboardMessage = null
                },
                sheetState = emojiSheetState,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                containerColor = CometChatTheme.colorScheme.backgroundColor1,
                scrimColor = Color.Black.copy(alpha = 0.5f),
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .size(width = 32.dp, height = 4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(CometChatTheme.colorScheme.strokeColorLight)
                    )
                }
            ) {
                CometChatOverlayDirection {
                    CometChatEmojiKeyboard(
                        modifier = Modifier.fillMaxHeight(0.5f),
                        onClick = { emoji ->
                            emojiKeyboardMessage?.let { msg ->
                                vm.addReaction(msg, emoji)
                            }
                            showEmojiKeyboardSheet = false
                            emojiKeyboardMessage = null
                        }
                    )
            
                }
            }
        }
    }
}

/**
 * Shares a message's content via Android's share intent.
 *
 * For text messages, shares the formatted text content (applying text formatters if available).
 * For image messages, downloads the image via Coil and shares it as a file.
 * For other media messages, downloads the file and shares it.
 *
 * @param context The Android context.
 * @param message The [BaseMessage] to share.
 * @param scope The coroutine scope for async operations.
 * @param textFormatters The list of text formatters to apply for text messages.
 */
/**
 * Fires the SDK pin/save/unpin/unsave call for [optionId] on [message] and shows the result in [snackbar]. The
 * bubble and any pinned/saved panels refresh via the core VM's realtime listeners, so there is no
 * manual optimistic flip here.
 */
@Deprecated(
    "Kept for binary compatibility. Use the overload with offlineRowStyle and hideOfflineNotices.",
    level = DeprecationLevel.HIDDEN
)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun CometChatMessageList(
    modifier: Modifier = Modifier,
    viewModel: CometChatMessageListViewModel? = null,
    style: CometChatMessageListStyle = CometChatMessageListStyle.default(),
    
    // Configuration
    user: User? = null,
    group: Group? = null,
    // Deprecated: pass [parentMessage] instead — the list needs the whole parent to resolve
    // thread-subscription state for realtime replies, which arrive with no flag. Kept working, and
    // honoured only when [parentMessage] is null. (Kotlin cannot annotate a value parameter, so this
    // deprecation lives in the KDoc above rather than in an @Deprecated tag.)
    parentMessageId: Long = -1,
    parentMessage: BaseMessage? = null,
    // ENG-39321: declares a thread view. Set true on a thread screen so a missing/invalid parent
    // shows the empty state instead of the whole conversation. A valid parent already implies this.
    threaded: Boolean = false,
    messagesRequestBuilder: MessagesRequest.MessagesRequestBuilder? = null,

    // Behavior
    scrollToBottomOnNewMessage: Boolean = true,
    swipeToReplyEnabled: Boolean = true,
    autoFetch: Boolean = true,
    startFromUnreadMessages: Boolean = false,
    unreadMessageThreshold: Int = 30,
    disableSoundForMessages: Boolean = false,
    customSoundForMessages: Int? = null,
    disableReceipt: Boolean = false,

    /**
     * When true (default), multi-attachment messages render as the new per-type bubbles
     * (Images/Videos/Audios/VoiceNote/Files). When false, the deprecated single-attachment bubbles
     * are used. See ENG-36737.
     */
    enableMultipleAttachments: Boolean = true,
    
    // Visibility controls
    hideLoadingState: Boolean = false,
    hideEmptyState: Boolean = false,
    hideErrorState: Boolean = false,
    hideAvatar: Boolean = false,
    hideReceipts: Boolean = false,
    /** Hides reactions rendered under message bubbles. Parity with setReactionVisibility. */
    hideReactions: Boolean = false,
    hideGroupActionMessages: Boolean = false,
    hideDateSeparator: Boolean = false,
    
    // Message option visibility
    hideReplyInThreadOption: Boolean = false,
    hideThreadSubscriptionOption: Boolean = false,
    hideReplyOption: Boolean = false,
    hideCopyMessageOption: Boolean = false,
    hideEditMessageOption: Boolean = false,
    hideDeleteMessageOption: Boolean = false,
    hideShareMessageOption: Boolean = false,
    hideMessagePrivatelyOption: Boolean = false,
    hideMessageInfoOption: Boolean = false,
    hideMarkAsUnreadOption: Boolean = false,
    hideTranslateMessageOption: Boolean = false,
    hideMessageReactionOption: Boolean = false,
    hideFlagOption: Boolean = false,
    hideFlagRemarkInputField: Boolean = false,
    hideAiAssistantSuggestedMessages: Boolean = false,
    hideModerationView: Boolean = false,
    hideStickyDate: Boolean = false,

    /** Whether to hide the "New Messages" separator above the first unread message. */
    hideNewMessagesSeparator: Boolean = false,
    
    // Alignment controls
    timeStampAlignment: UIKitConstants.TimeStampAlignment = UIKitConstants.TimeStampAlignment.BOTTOM,
    messageAlignment: UIKitConstants.MessageListAlignment = UIKitConstants.MessageListAlignment.STANDARD,
    
    // AI feature controls
    /**
     * Enable AI conversation starters.
     * When true, AI-generated conversation starter suggestions will be shown
     * to help users begin conversations.
     */
    enableConversationStarter: Boolean = false,
    /**
     * Enable AI smart replies.
     * When true, AI-generated smart reply suggestions will be shown
     * based on the conversation context.
     */
    enableSmartReplies: Boolean = false,
    /**
     * Enable AI conversation summary.
     * When true, AI-generated conversation summaries will be available
     * to provide quick overviews of the conversation.
     */
    enableConversationSummary: Boolean = false,

    /**
     * Keywords that gate smart-reply fetching. When non-empty, smart replies are only
     * requested for messages containing at least one of these keywords (case-insensitive).
     * An empty list — the default — means every message triggers a fetch.
     *
     * Parity with chatuikit-kotlin's `setSmartRepliesKeywords`.
     */
    smartRepliesKeywords: List<String> = emptyList(),

    /**
     * Delay in milliseconds before smart replies are fetched after a message arrives.
     * A later message inside the window resets the timer. `null` keeps the ViewModel
     * default of 10000 ms.
     *
     * Parity with chatuikit-kotlin's `setSmartRepliesDelayDuration`.
     */
    smartRepliesDelayDuration: Int? = null,

    /**
     * Style configuration for the AI conversation starter view.
     * Allows customization of colors, typography, and spacing for the
     * conversation starter suggestions displayed in the empty state.
     */
    conversationStarterStyle: CometChatAIConversationStarterStyle = CometChatAIConversationStarterStyle.default(),

    /**
     * Custom composable for the conversation starter view.
     * When provided, this replaces the default CometChatAIConversationStarterView.
     * Receives the UI state and an onClick callback.
     */
    conversationStarterView: (@Composable (
        uiState: ConversationStarterUIState,
        onClick: (starter: String, position: Int) -> Unit
    ) -> Unit)? = null,

    /**
     * Style configuration for the AI conversation summary view.
     * Allows customization of colors, typography, and spacing for the
     * conversation summary displayed at the top of the message list.
     */
    conversationSummaryStyle: CometChatAIConversationSummaryStyle = CometChatAIConversationSummaryStyle.default(),

    /**
     * Custom composable for the conversation summary view.
     * When provided, this replaces the default CometChatAIConversationSummaryView.
     * Receives the UI state and an onCloseClick callback.
     */
    conversationSummaryView: (@Composable (
        uiState: ConversationSummaryUIState,
        onCloseClick: () -> Unit
    ) -> Unit)? = null,

    /**
     * Style configuration for the AI smart replies view.
     * Allows customization of colors, typography, and spacing for the
     * smart reply suggestions displayed above the message composer.
     */
    smartRepliesStyle: CometChatAISmartRepliesStyle = CometChatAISmartRepliesStyle.default(),

    /**
     * Custom composable for the smart replies view.
     * When provided, this replaces the default CometChatAISmartRepliesView.
     * Receives the UI state, an onClick callback for reply selection,
     * and an onCloseClick callback for dismissal.
     */
    smartRepliesView: (@Composable (
        uiState: SmartRepliesUIState,
        onClick: (reply: String, position: Int) -> Unit,
        onCloseClick: () -> Unit
    ) -> Unit)? = null,
    
    // Reaction list style
    reactionListStyle: CometChatReactionListStyle = CometChatReactionListStyle.default(),

    /**
     * Request builder used by the reaction list sheet opened from a message's reactions.
     * Without it the sheet always queries with the default limit.
     *
     * Parity with chatuikit-kotlin's `setReactionsRequestBuilder`.
     */
    reactionsRequestBuilder: ReactionsRequest.ReactionsRequestBuilder? = null,
    
    // Text formatters
    textFormatters: List<CometChatTextFormatter>? = null,

    /**
     * Suppresses the "@All" entry in the mention suggestion list. Only applied to the default
     * formatter — a caller-supplied [textFormatters] list is used as given.
     * Parity with chatuikit-kotlin's setDisableMentionAll.
     */
    disableMentionAll: Boolean = false,

    /**
     * Overrides the id and display text of the "@All" mention entry. Both must be non-empty to take
     * effect. Parity with chatuikit-kotlin's setMentionAllLabelId.
     */
    mentionAllLabelId: String? = null,
    mentionAllLabel: String? = null,

    // Date/time formatting (parity with chatuikit-kotlin's setTimeFormat / setDateFormat /
    // setDateTimeFormatter)
    timeFormat: SimpleDateFormat? = null,
    dateFormat: SimpleDateFormat? = null,
    dateTimeFormatter: DateTimeFormatterCallback? = null,

    // BubbleFactory integration
    bubbleFactories: List<BubbleFactory> = emptyList(),
    
    // Slot provider callbacks (receive message AND alignment)
    leadingView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    headerView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    replyView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    contentView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    bottomView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    statusInfoView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    threadView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    footerView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    
    // Custom state views
    loadingView: (@Composable () -> Unit)? = null,
    emptyView: (@Composable () -> Unit)? = null,
    errorView: (@Composable (onRetry: () -> Unit) -> Unit)? = null,
    newMessageIndicatorView: (@Composable (count: Int, onClick: () -> Unit) -> Unit)? = null,

    /** Custom composable for the "New Messages" separator above the first unread message. */
    newMessagesSeparatorView: (@Composable () -> Unit)? = null,

    /**
     * Pinned view above the message list, outside the scrolling area.
     * Parity with chatuikit-kotlin's `setHeaderView`, which adds the view to a container
     * sibling of the RecyclerView rather than to the list itself.
     */
    listHeaderView: (@Composable () -> Unit)? = null,

    /**
     * Pinned view below the message list, outside the scrolling area.
     * Parity with chatuikit-kotlin's `setFooterView`.
     */
    listFooterView: (@Composable () -> Unit)? = null,
    
    // Quick reactions
    quickReactions: List<String> = listOf("👍", "❤️", "😂", "😮", "😢", "🙏"),
    
    // Message options customization
    /**
     * Callback that **replaces** the default message options for a given message.
     *
     * When this callback returns a non-null list, that list is used as the entire set of
     * options (default options are discarded). When it returns `null`, the default options
     * are shown as usual.
     *
     * Takes precedence over [addOptions] — when this returns a non-null list,
     * [addOptions] is not invoked.
     */
    options: ((BaseMessage) -> List<CometChatMessageOption>?)? = null,
    /**
     * Callback that **appends** additional options after the default message options.
     *
     * Invoked only when [options] is not set or returns `null`.
     */
    addOptions: ((BaseMessage) -> List<CometChatMessageOption>)? = null,
    
    // Callbacks
    onError: ((CometChatException) -> Unit)? = null,
    onLoad: ((List<BaseMessage>) -> Unit)? = null,
    onEmpty: (() -> Unit)? = null,
    onMessageClick: ((BaseMessage) -> Unit)? = null,
    onMessageLongClick: ((BaseMessage) -> Unit)? = null,
    onThreadRepliesClick: ((BaseMessage) -> Unit)? = null,
    onReactionClick: ((BaseMessage, String) -> Unit)? = null,
    onReactionLongClick: ((BaseMessage, String) -> Unit)? = null,
    onAddMoreReactionsClick: ((BaseMessage) -> Unit)? = null,
    onMessageOptionClick: ((BaseMessage, String, String) -> Unit)? = null,
    onEmojiPickerClick: ((BaseMessage) -> Unit)? = null,
    onQuickReactionClick: ((BaseMessage, String) -> Unit)? = null,
    onMessageEdit: ((BaseMessage) -> Unit)? = null,
    onMessageReply: ((BaseMessage) -> Unit)? = null,
    /**
     * Callback invoked when a conversation starter is clicked.
     * If provided, this callback is invoked instead of the default behavior
     * (emitting ComposeMessage event). The callback receives the starter text
     * and its position in the list.
     */
    onConversationStarterClick: ((starter: String, position: Int) -> Unit)? = null,
    /**
     * Callback invoked when a smart reply is clicked.
     * If provided, this callback is invoked instead of the default behavior
     * (emitting ComposeMessage event). The callback receives the reply text
     * and its position in the list.
     */
    onSmartReplyClick: ((reply: String, position: Int) -> Unit)? = null,
    /**
     * Callback invoked when the "Message Privately" option is selected.
     * The callback receives the fetched [User] object representing the message sender.
     * This allows integrators to navigate to a private conversation with the sender.
     */
    onMessagePrivately: ((User) -> Unit)? = null,

    /**
     * When provided, the message list will scroll to and highlight the message
     * with this ID after loading. Used for search-to-message navigation.
     */
    goToMessageId: Long? = null,

    /**
     * When true and the conversation is an agent chat with no explicit parentMessageId,
     * the message list will attempt to load the most recent agent conversation thread
     * instead of showing the empty/greeting state.
     *
     * When false (default), a new agent chat is always started.
     */
    loadLastAgentConversation: Boolean = false
) {
    CometChatMessageList(
        modifier = modifier,
        viewModel = viewModel,
        style = style,
        user = user,
        group = group,
        parentMessageId = parentMessageId,
        parentMessage = parentMessage,
        threaded = threaded,
        messagesRequestBuilder = messagesRequestBuilder,
        scrollToBottomOnNewMessage = scrollToBottomOnNewMessage,
        swipeToReplyEnabled = swipeToReplyEnabled,
        autoFetch = autoFetch,
        startFromUnreadMessages = startFromUnreadMessages,
        unreadMessageThreshold = unreadMessageThreshold,
        disableSoundForMessages = disableSoundForMessages,
        customSoundForMessages = customSoundForMessages,
        disableReceipt = disableReceipt,
        enableMultipleAttachments = enableMultipleAttachments,
        hideLoadingState = hideLoadingState,
        hideEmptyState = hideEmptyState,
        hideErrorState = hideErrorState,
        hideAvatar = hideAvatar,
        hideReceipts = hideReceipts,
        hideReactions = hideReactions,
        hideGroupActionMessages = hideGroupActionMessages,
        hideDateSeparator = hideDateSeparator,
        hideReplyInThreadOption = hideReplyInThreadOption,
        hideThreadSubscriptionOption = hideThreadSubscriptionOption,
        hideReplyOption = hideReplyOption,
        hideCopyMessageOption = hideCopyMessageOption,
        hideEditMessageOption = hideEditMessageOption,
        hideDeleteMessageOption = hideDeleteMessageOption,
        hideShareMessageOption = hideShareMessageOption,
        hideMessagePrivatelyOption = hideMessagePrivatelyOption,
        hideMessageInfoOption = hideMessageInfoOption,
        hideMarkAsUnreadOption = hideMarkAsUnreadOption,
        hideTranslateMessageOption = hideTranslateMessageOption,
        hideMessageReactionOption = hideMessageReactionOption,
        hideFlagOption = hideFlagOption,
        hideFlagRemarkInputField = hideFlagRemarkInputField,
        hideAiAssistantSuggestedMessages = hideAiAssistantSuggestedMessages,
        hideModerationView = hideModerationView,
        hideStickyDate = hideStickyDate,
        hideNewMessagesSeparator = hideNewMessagesSeparator,
        timeStampAlignment = timeStampAlignment,
        messageAlignment = messageAlignment,
        enableConversationStarter = enableConversationStarter,
        enableSmartReplies = enableSmartReplies,
        enableConversationSummary = enableConversationSummary,
        smartRepliesKeywords = smartRepliesKeywords,
        smartRepliesDelayDuration = smartRepliesDelayDuration,
        conversationStarterStyle = conversationStarterStyle,
        conversationStarterView = conversationStarterView,
        conversationSummaryStyle = conversationSummaryStyle,
        conversationSummaryView = conversationSummaryView,
        smartRepliesStyle = smartRepliesStyle,
        smartRepliesView = smartRepliesView,
        reactionListStyle = reactionListStyle,
        reactionsRequestBuilder = reactionsRequestBuilder,
        textFormatters = textFormatters,
        disableMentionAll = disableMentionAll,
        mentionAllLabelId = mentionAllLabelId,
        mentionAllLabel = mentionAllLabel,
        timeFormat = timeFormat,
        dateFormat = dateFormat,
        dateTimeFormatter = dateTimeFormatter,
        bubbleFactories = bubbleFactories,
        leadingView = leadingView,
        headerView = headerView,
        replyView = replyView,
        contentView = contentView,
        bottomView = bottomView,
        statusInfoView = statusInfoView,
        threadView = threadView,
        footerView = footerView,
        loadingView = loadingView,
        emptyView = emptyView,
        errorView = errorView,
        newMessageIndicatorView = newMessageIndicatorView,
        newMessagesSeparatorView = newMessagesSeparatorView,
        listHeaderView = listHeaderView,
        listFooterView = listFooterView,
        quickReactions = quickReactions,
        options = options,
        addOptions = addOptions,
        onError = onError,
        onLoad = onLoad,
        onEmpty = onEmpty,
        onMessageClick = onMessageClick,
        onMessageLongClick = onMessageLongClick,
        onThreadRepliesClick = onThreadRepliesClick,
        onReactionClick = onReactionClick,
        onReactionLongClick = onReactionLongClick,
        onAddMoreReactionsClick = onAddMoreReactionsClick,
        onMessageOptionClick = onMessageOptionClick,
        onEmojiPickerClick = onEmojiPickerClick,
        onQuickReactionClick = onQuickReactionClick,
        onMessageEdit = onMessageEdit,
        onMessageReply = onMessageReply,
        onConversationStarterClick = onConversationStarterClick,
        onSmartReplyClick = onSmartReplyClick,
        onMessagePrivately = onMessagePrivately,
        goToMessageId = goToMessageId,
        loadLastAgentConversation = loadLastAgentConversation,
        offlineRowStyle = CometChatOfflineRowStyle.default(),
        hideOfflineNotices = false
    )
}

private fun performPinSaveAction(
    context: android.content.Context,
    optionId: String,
    message: BaseMessage,
    snackbar: KitSnackbar,
    vm: CometChatMessageListViewModel? = null
) {
    val listener = object : CometChat.CallbackListener<BaseMessage>() {
        override fun onSuccess(result: BaseMessage?) {
            // G11 (T4): the row and the pin/save kit events update from onSuccess, offline on or off.
            vm?.onOwnPinSaveSuccess(optionId, message, result)
            val toastRes = when (optionId) {
                UIKitConstants.MessageOption.PIN -> R.string.cometchat_message_pinned
                UIKitConstants.MessageOption.UNPIN -> R.string.cometchat_message_unpinned
                UIKitConstants.MessageOption.SAVE -> R.string.cometchat_message_saved
                else -> R.string.cometchat_message_unsaved
            }
            snackbar.show(context.getString(toastRes))
        }

        override fun onError(e: CometChatException?) {
            snackbar.show(pinSaveErrorMessage(context, e))
        }
    }
    when (optionId) {
        UIKitConstants.MessageOption.PIN -> CometChat.pinMessage(message.id, listener)
        UIKitConstants.MessageOption.UNPIN -> CometChat.unpinMessage(message.id, listener)
        UIKitConstants.MessageOption.SAVE -> CometChat.saveMessage(message.id, listener)
        UIKitConstants.MessageOption.UNSAVE -> CometChat.unsaveMessage(message.id, listener)
    }
}

/**
 * Builds a user-facing error message. A limit error is always reported as one — the cap comes from
 * the error, else from app settings, else the number-less copy — so the user never sees "Something
 * went wrong" for a cap they can act on. See [PinSaveUtils.classifyFailure].
 */
private fun pinSaveErrorMessage(
    context: android.content.Context,
    e: CometChatException?
): String = when (val failure = PinSaveUtils.classifyFailure(e)) {
    is PinSaveUtils.Failure.LimitReached -> when (failure.scope) {
        PinSaveUtils.LimitScope.PINNED_MESSAGES ->
            failure.limit?.let { context.localizedString(R.string.cometchat_pin_limit_reached, it) }
                ?: context.getString(R.string.cometchat_pin_limit_reached_unknown)
        PinSaveUtils.LimitScope.SAVED_MESSAGES ->
            failure.limit?.let { context.localizedString(R.string.cometchat_save_limit_reached, it) }
                ?: context.getString(R.string.cometchat_save_limit_reached_unknown)
    }
    PinSaveUtils.Failure.PermissionDenied ->
        context.getString(R.string.cometchat_action_permission_denied)
    is PinSaveUtils.Failure.Other ->
        context.getString(R.string.cometchat_pin_save_generic_error)
}

@androidx.annotation.VisibleForTesting
internal fun shareMessage(
    context: android.content.Context,
    message: BaseMessage,
    scope: kotlinx.coroutines.CoroutineScope,
    textFormatters: List<CometChatTextFormatter>? = null
) {
    // Offline on (D-324): a media message whose file is on the device is shared from that copy
    // through the kit's FileProvider, with no network call. Otherwise today's share below.
    if (message is MediaMessage &&
        com.cometchat.uikit.compose.presentation.imageviewer.ui.ViewerLocalMedia
            .shareAttachment(context, message.attachment)
    ) return
    when {
        message is TextMessage -> {
            // Share text message with formatted text (similar to copy)
            try {
                val rawText = message.text
                val shareText = if (!textFormatters.isNullOrEmpty()) {
                    FormatterUtils.getFormattedText(
                        context,
                        message,
                        UIKitConstants.FormattingType.MESSAGE_BUBBLE,
                        UIKitConstants.MessageBubbleAlignment.RIGHT,
                        rawText,
                        textFormatters
                    ).toString()
                } else {
                    rawText
                }
                if (shareText.isNotEmpty()) {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.cometchat_share))
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.cometchat_share)))
                }
            } catch (e: Exception) {
                CometChatLogger.e("CometChatMessageList", "Share failed: ${e.message}")
            }
        }
        message is MediaMessage && 
            message.type == com.cometchat.chat.constants.CometChatConstants.MESSAGE_TYPE_IMAGE -> {
            // Share image message via Coil bitmap download
            val attachment = message.attachment ?: return
            val fileUrl = attachment.fileUrl ?: return
            // Offline on, only an http(s) URL is fetched and shared, never a path from the message
            // (BEH-MEDIA-21). Offline off openableUrl is the fileUrl itself: unchanged.
            if (com.cometchat.uikit.core.utils.MediaViewerSource.openableUrl(attachment) != fileUrl) return
            val mediaName = attachment.fileName ?: "shared_image"
            val mimeType = attachment.fileMimeType ?: "image/*"
            
            scope.launch {
                try {
                    val imageLoader = coil.ImageLoader(context)
                    val request = coil.request.ImageRequest.Builder(context)
                        .data(fileUrl)
                        .allowHardware(false)
                        .build()
                    
                    val result = imageLoader.execute(request)
                    val bitmap = (result.drawable as? android.graphics.drawable.BitmapDrawable)?.bitmap
                    
                    if (bitmap != null) {
                        @Suppress("DEPRECATION")
                        val path = android.provider.MediaStore.Images.Media.insertImage(
                            context.contentResolver,
                            bitmap,
                            mediaName,
                            null
                        )
                        if (path != null) {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                putExtra(Intent.EXTRA_STREAM, android.net.Uri.parse(path))
                                type = mimeType
                            }
                            context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.cometchat_share)))
                        }
                    }
                } catch (e: Exception) {
                    CometChatLogger.e("CometChatMessageList", "Failed to share image: ${e.message}")
                }
            }
        }
        message is MediaMessage -> {
            // Share other media types (video, audio, files) via file download
            val attachment = message.attachment ?: return
            val fileUrl = attachment.fileUrl ?: return
            // Offline on, only an http(s) URL is fetched and shared, never a path from the message
            // (BEH-MEDIA-21). Offline off openableUrl is the fileUrl itself: unchanged.
            if (com.cometchat.uikit.core.utils.MediaViewerSource.openableUrl(attachment) != fileUrl) return
            val fileName = "${message.id}${attachment.fileName ?: "media_file"}"
            val mimeType = attachment.fileMimeType ?: "*/*"
            
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    val downloadsDir = android.os.Environment.getExternalStoragePublicDirectory(
                        android.os.Environment.DIRECTORY_DOWNLOADS
                    )
                    val file = java.io.File(downloadsDir, fileName)
                    
                    if (!file.exists()) {
                        val url = java.net.URL(fileUrl)
                        val connection = url.openConnection() as java.net.HttpURLConnection
                        connection.connect()
                        
                        if (connection.responseCode != java.net.HttpURLConnection.HTTP_OK) {
                            throw Exception("HTTP error: ${connection.responseCode}")
                        }
                        
                        connection.inputStream.use { input ->
                            java.io.FileOutputStream(file).use { output ->
                                val buffer = ByteArray(4096)
                                var bytesRead: Int
                                while (input.read(buffer).also { bytesRead = it } != -1) {
                                    output.write(buffer, 0, bytesRead)
                                }
                                output.flush()
                            }
                        }
                    }
                    
                    // Share the file on the main thread
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        try {
                            val authority = context.cometchatFileProviderAuthority
                            val fileUri = androidx.core.content.FileProvider.getUriForFile(context, authority, file)
                            
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                putExtra(Intent.EXTRA_STREAM, fileUri)
                                type = mimeType
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(
                                Intent.createChooser(shareIntent, context.getString(R.string.cometchat_share))
                            )
                        } catch (e: Exception) {
                            CometChatLogger.e("CometChatMessageList", "Failed to share file: ${e.message}")
                        }
                    }
                } catch (e: Exception) {
                    CometChatLogger.e("CometChatMessageList", "Failed to download and share media: ${e.message}")
                }
            }
        }
    }
}

/**
 * Whether the long-press sheet shows quick reactions. Today's rules (not interactive, the reaction
 * option not hidden, not disapproved), plus, with offline on only, none on an unsent row (no server
 * id, G5). With offline off ([offlineSendUiOn] false) this is exactly today's condition.
 */
internal fun showQuickReactions(
    message: BaseMessage,
    hideMessageReactionOption: Boolean,
    offlineSendUiOn: Boolean
): Boolean {
    val isDisapproved = when (message) {
        is TextMessage -> message.moderationStatus?.name == "DISAPPROVED"
        is MediaMessage -> message.moderationStatus?.name == "DISAPPROVED"
        else -> false
    }
    return message.category != UIKitConstants.MessageCategory.INTERACTIVE &&
        !hideMessageReactionOption &&
        !isDisapproved &&
        !(offlineSendUiOn && message.id <= 0L)
}

/**
 * The 6.3.0 signature, kept for binary compatibility (6.4.0 added `layoutDirection`).
 */
@Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun CometChatMessageList(
    modifier: Modifier = Modifier,
    viewModel: CometChatMessageListViewModel? = null,
    style: CometChatMessageListStyle = CometChatMessageListStyle.default(),
    user: User? = null,
    group: Group? = null,
    parentMessageId: Long = -1,
    parentMessage: BaseMessage? = null,
    threaded: Boolean = false,
    messagesRequestBuilder: MessagesRequest.MessagesRequestBuilder? = null,
    scrollToBottomOnNewMessage: Boolean = true,
    swipeToReplyEnabled: Boolean = true,
    autoFetch: Boolean = true,
    startFromUnreadMessages: Boolean = false,
    unreadMessageThreshold: Int = 30,
    disableSoundForMessages: Boolean = false,
    customSoundForMessages: Int? = null,
    disableReceipt: Boolean = false,
    enableMultipleAttachments: Boolean = true,
    hideLoadingState: Boolean = false,
    hideEmptyState: Boolean = false,
    hideErrorState: Boolean = false,
    hideAvatar: Boolean = false,
    hideReceipts: Boolean = false,
    hideReactions: Boolean = false,
    hideGroupActionMessages: Boolean = false,
    hideDateSeparator: Boolean = false,
    hideReplyInThreadOption: Boolean = false,
    hideThreadSubscriptionOption: Boolean = false,
    hideReplyOption: Boolean = false,
    hideCopyMessageOption: Boolean = false,
    hideEditMessageOption: Boolean = false,
    hideDeleteMessageOption: Boolean = false,
    hideShareMessageOption: Boolean = false,
    hideMessagePrivatelyOption: Boolean = false,
    hideMessageInfoOption: Boolean = false,
    hideMarkAsUnreadOption: Boolean = false,
    hideTranslateMessageOption: Boolean = false,
    hideMessageReactionOption: Boolean = false,
    hideFlagOption: Boolean = false,
    hideFlagRemarkInputField: Boolean = false,
    hideAiAssistantSuggestedMessages: Boolean = false,
    hideModerationView: Boolean = false,
    hideStickyDate: Boolean = false,
    hideNewMessagesSeparator: Boolean = false,
    timeStampAlignment: UIKitConstants.TimeStampAlignment = UIKitConstants.TimeStampAlignment.BOTTOM,
    messageAlignment: UIKitConstants.MessageListAlignment = UIKitConstants.MessageListAlignment.STANDARD,
    enableConversationStarter: Boolean = false,
    enableSmartReplies: Boolean = false,
    enableConversationSummary: Boolean = false,
    smartRepliesKeywords: List<String> = emptyList(),
    smartRepliesDelayDuration: Int? = null,
    conversationStarterStyle: CometChatAIConversationStarterStyle = CometChatAIConversationStarterStyle.default(),
    conversationStarterView: (@Composable ( uiState: ConversationStarterUIState, onClick: (starter: String, position: Int) -> Unit ) -> Unit)? = null,
    conversationSummaryStyle: CometChatAIConversationSummaryStyle = CometChatAIConversationSummaryStyle.default(),
    conversationSummaryView: (@Composable ( uiState: ConversationSummaryUIState, onCloseClick: () -> Unit ) -> Unit)? = null,
    smartRepliesStyle: CometChatAISmartRepliesStyle = CometChatAISmartRepliesStyle.default(),
    smartRepliesView: (@Composable ( uiState: SmartRepliesUIState, onClick: (reply: String, position: Int) -> Unit, onCloseClick: () -> Unit ) -> Unit)? = null,
    reactionListStyle: CometChatReactionListStyle = CometChatReactionListStyle.default(),
    reactionsRequestBuilder: ReactionsRequest.ReactionsRequestBuilder? = null,
    textFormatters: List<CometChatTextFormatter>? = null,
    disableMentionAll: Boolean = false,
    mentionAllLabelId: String? = null,
    mentionAllLabel: String? = null,
    timeFormat: SimpleDateFormat? = null,
    dateFormat: SimpleDateFormat? = null,
    dateTimeFormatter: DateTimeFormatterCallback? = null,
    bubbleFactories: List<BubbleFactory> = emptyList(),
    leadingView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    headerView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    replyView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    contentView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    bottomView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    statusInfoView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    threadView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    footerView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    loadingView: (@Composable () -> Unit)? = null,
    emptyView: (@Composable () -> Unit)? = null,
    errorView: (@Composable (onRetry: () -> Unit) -> Unit)? = null,
    newMessageIndicatorView: (@Composable (count: Int, onClick: () -> Unit) -> Unit)? = null,
    newMessagesSeparatorView: (@Composable () -> Unit)? = null,
    listHeaderView: (@Composable () -> Unit)? = null,
    listFooterView: (@Composable () -> Unit)? = null,
    quickReactions: List<String> = listOf("👍", "❤️", "😂", "😮", "😢", "🙏"),
    options: ((BaseMessage) -> List<CometChatMessageOption>?)? = null,
    addOptions: ((BaseMessage) -> List<CometChatMessageOption>)? = null,
    onError: ((CometChatException) -> Unit)? = null,
    onLoad: ((List<BaseMessage>) -> Unit)? = null,
    onEmpty: (() -> Unit)? = null,
    onMessageClick: ((BaseMessage) -> Unit)? = null,
    onMessageLongClick: ((BaseMessage) -> Unit)? = null,
    onThreadRepliesClick: ((BaseMessage) -> Unit)? = null,
    onReactionClick: ((BaseMessage, String) -> Unit)? = null,
    onReactionLongClick: ((BaseMessage, String) -> Unit)? = null,
    onAddMoreReactionsClick: ((BaseMessage) -> Unit)? = null,
    onMessageOptionClick: ((BaseMessage, String, String) -> Unit)? = null,
    onEmojiPickerClick: ((BaseMessage) -> Unit)? = null,
    onQuickReactionClick: ((BaseMessage, String) -> Unit)? = null,
    onMessageEdit: ((BaseMessage) -> Unit)? = null,
    onMessageReply: ((BaseMessage) -> Unit)? = null,
    onConversationStarterClick: ((starter: String, position: Int) -> Unit)? = null,
    onSmartReplyClick: ((reply: String, position: Int) -> Unit)? = null,
    onMessagePrivately: ((User) -> Unit)? = null,
    goToMessageId: Long? = null,
    loadLastAgentConversation: Boolean = false,
    offlineRowStyle: CometChatOfflineRowStyle = CometChatOfflineRowStyle.default(),
    hideOfflineNotices: Boolean = false
) {
    CometChatMessageList(
        modifier = modifier,
        viewModel = viewModel,
        style = style,
        user = user,
        group = group,
        parentMessageId = parentMessageId,
        parentMessage = parentMessage,
        threaded = threaded,
        messagesRequestBuilder = messagesRequestBuilder,
        scrollToBottomOnNewMessage = scrollToBottomOnNewMessage,
        swipeToReplyEnabled = swipeToReplyEnabled,
        autoFetch = autoFetch,
        startFromUnreadMessages = startFromUnreadMessages,
        unreadMessageThreshold = unreadMessageThreshold,
        disableSoundForMessages = disableSoundForMessages,
        customSoundForMessages = customSoundForMessages,
        disableReceipt = disableReceipt,
        enableMultipleAttachments = enableMultipleAttachments,
        hideLoadingState = hideLoadingState,
        hideEmptyState = hideEmptyState,
        hideErrorState = hideErrorState,
        hideAvatar = hideAvatar,
        hideReceipts = hideReceipts,
        hideReactions = hideReactions,
        hideGroupActionMessages = hideGroupActionMessages,
        hideDateSeparator = hideDateSeparator,
        hideReplyInThreadOption = hideReplyInThreadOption,
        hideThreadSubscriptionOption = hideThreadSubscriptionOption,
        hideReplyOption = hideReplyOption,
        hideCopyMessageOption = hideCopyMessageOption,
        hideEditMessageOption = hideEditMessageOption,
        hideDeleteMessageOption = hideDeleteMessageOption,
        hideShareMessageOption = hideShareMessageOption,
        hideMessagePrivatelyOption = hideMessagePrivatelyOption,
        hideMessageInfoOption = hideMessageInfoOption,
        hideMarkAsUnreadOption = hideMarkAsUnreadOption,
        hideTranslateMessageOption = hideTranslateMessageOption,
        hideMessageReactionOption = hideMessageReactionOption,
        hideFlagOption = hideFlagOption,
        hideFlagRemarkInputField = hideFlagRemarkInputField,
        hideAiAssistantSuggestedMessages = hideAiAssistantSuggestedMessages,
        hideModerationView = hideModerationView,
        hideStickyDate = hideStickyDate,
        hideNewMessagesSeparator = hideNewMessagesSeparator,
        timeStampAlignment = timeStampAlignment,
        messageAlignment = messageAlignment,
        enableConversationStarter = enableConversationStarter,
        enableSmartReplies = enableSmartReplies,
        enableConversationSummary = enableConversationSummary,
        smartRepliesKeywords = smartRepliesKeywords,
        smartRepliesDelayDuration = smartRepliesDelayDuration,
        conversationStarterStyle = conversationStarterStyle,
        conversationStarterView = conversationStarterView,
        conversationSummaryStyle = conversationSummaryStyle,
        conversationSummaryView = conversationSummaryView,
        smartRepliesStyle = smartRepliesStyle,
        smartRepliesView = smartRepliesView,
        reactionListStyle = reactionListStyle,
        reactionsRequestBuilder = reactionsRequestBuilder,
        textFormatters = textFormatters,
        disableMentionAll = disableMentionAll,
        mentionAllLabelId = mentionAllLabelId,
        mentionAllLabel = mentionAllLabel,
        timeFormat = timeFormat,
        dateFormat = dateFormat,
        dateTimeFormatter = dateTimeFormatter,
        bubbleFactories = bubbleFactories,
        leadingView = leadingView,
        headerView = headerView,
        replyView = replyView,
        contentView = contentView,
        bottomView = bottomView,
        statusInfoView = statusInfoView,
        threadView = threadView,
        footerView = footerView,
        loadingView = loadingView,
        emptyView = emptyView,
        errorView = errorView,
        newMessageIndicatorView = newMessageIndicatorView,
        newMessagesSeparatorView = newMessagesSeparatorView,
        listHeaderView = listHeaderView,
        listFooterView = listFooterView,
        quickReactions = quickReactions,
        options = options,
        addOptions = addOptions,
        onError = onError,
        onLoad = onLoad,
        onEmpty = onEmpty,
        onMessageClick = onMessageClick,
        onMessageLongClick = onMessageLongClick,
        onThreadRepliesClick = onThreadRepliesClick,
        onReactionClick = onReactionClick,
        onReactionLongClick = onReactionLongClick,
        onAddMoreReactionsClick = onAddMoreReactionsClick,
        onMessageOptionClick = onMessageOptionClick,
        onEmojiPickerClick = onEmojiPickerClick,
        onQuickReactionClick = onQuickReactionClick,
        onMessageEdit = onMessageEdit,
        onMessageReply = onMessageReply,
        onConversationStarterClick = onConversationStarterClick,
        onSmartReplyClick = onSmartReplyClick,
        onMessagePrivately = onMessagePrivately,
        goToMessageId = goToMessageId,
        loadLastAgentConversation = loadLastAgentConversation,
        offlineRowStyle = offlineRowStyle,
        hideOfflineNotices = hideOfflineNotices
    )
}

/**
 * The 6.4.x signature, kept for binary compatibility (`onReactionOverflowClick` was added after).
 */
@Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun CometChatMessageList(
    modifier: Modifier = Modifier,
    viewModel: CometChatMessageListViewModel? = null,
    style: CometChatMessageListStyle = CometChatMessageListStyle.default(),
    user: User? = null,
    group: Group? = null,
    parentMessageId: Long = -1,
    parentMessage: BaseMessage? = null,
    threaded: Boolean = false,
    messagesRequestBuilder: MessagesRequest.MessagesRequestBuilder? = null,
    scrollToBottomOnNewMessage: Boolean = true,
    swipeToReplyEnabled: Boolean = true,
    autoFetch: Boolean = true,
    startFromUnreadMessages: Boolean = false,
    unreadMessageThreshold: Int = 30,
    disableSoundForMessages: Boolean = false,
    customSoundForMessages: Int? = null,
    disableReceipt: Boolean = false,
    enableMultipleAttachments: Boolean = true,
    hideLoadingState: Boolean = false,
    hideEmptyState: Boolean = false,
    hideErrorState: Boolean = false,
    hideAvatar: Boolean = false,
    hideReceipts: Boolean = false,
    hideReactions: Boolean = false,
    hideGroupActionMessages: Boolean = false,
    hideDateSeparator: Boolean = false,
    hideReplyInThreadOption: Boolean = false,
    hideThreadSubscriptionOption: Boolean = false,
    hideReplyOption: Boolean = false,
    hideCopyMessageOption: Boolean = false,
    hideEditMessageOption: Boolean = false,
    hideDeleteMessageOption: Boolean = false,
    hideShareMessageOption: Boolean = false,
    hideMessagePrivatelyOption: Boolean = false,
    hideMessageInfoOption: Boolean = false,
    hideMarkAsUnreadOption: Boolean = false,
    hideTranslateMessageOption: Boolean = false,
    hideMessageReactionOption: Boolean = false,
    hideFlagOption: Boolean = false,
    hideFlagRemarkInputField: Boolean = false,
    hideAiAssistantSuggestedMessages: Boolean = false,
    hideModerationView: Boolean = false,
    hideStickyDate: Boolean = false,
    hideNewMessagesSeparator: Boolean = false,
    timeStampAlignment: UIKitConstants.TimeStampAlignment = UIKitConstants.TimeStampAlignment.BOTTOM,
    messageAlignment: UIKitConstants.MessageListAlignment = UIKitConstants.MessageListAlignment.STANDARD,
    enableConversationStarter: Boolean = false,
    enableSmartReplies: Boolean = false,
    enableConversationSummary: Boolean = false,
    smartRepliesKeywords: List<String> = emptyList(),
    smartRepliesDelayDuration: Int? = null,
    conversationStarterStyle: CometChatAIConversationStarterStyle = CometChatAIConversationStarterStyle.default(),
    conversationStarterView: (@Composable (
        uiState: ConversationStarterUIState,
        onClick: (starter: String, position: Int) -> Unit
    ) -> Unit)? = null,
    conversationSummaryStyle: CometChatAIConversationSummaryStyle = CometChatAIConversationSummaryStyle.default(),
    conversationSummaryView: (@Composable (
        uiState: ConversationSummaryUIState,
        onCloseClick: () -> Unit
    ) -> Unit)? = null,
    smartRepliesStyle: CometChatAISmartRepliesStyle = CometChatAISmartRepliesStyle.default(),
    smartRepliesView: (@Composable (
        uiState: SmartRepliesUIState,
        onClick: (reply: String, position: Int) -> Unit,
        onCloseClick: () -> Unit
    ) -> Unit)? = null,
    reactionListStyle: CometChatReactionListStyle = CometChatReactionListStyle.default(),
    reactionsRequestBuilder: ReactionsRequest.ReactionsRequestBuilder? = null,
    textFormatters: List<CometChatTextFormatter>? = null,
    disableMentionAll: Boolean = false,
    mentionAllLabelId: String? = null,
    mentionAllLabel: String? = null,
    timeFormat: SimpleDateFormat? = null,
    dateFormat: SimpleDateFormat? = null,
    dateTimeFormatter: DateTimeFormatterCallback? = null,
    bubbleFactories: List<BubbleFactory> = emptyList(),
    leadingView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    headerView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    replyView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    contentView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    bottomView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    statusInfoView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    threadView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    footerView: (@Composable (BaseMessage, MessageAlignment) -> Unit)? = null,
    loadingView: (@Composable () -> Unit)? = null,
    emptyView: (@Composable () -> Unit)? = null,
    errorView: (@Composable (onRetry: () -> Unit) -> Unit)? = null,
    newMessageIndicatorView: (@Composable (count: Int, onClick: () -> Unit) -> Unit)? = null,
    newMessagesSeparatorView: (@Composable () -> Unit)? = null,
    listHeaderView: (@Composable () -> Unit)? = null,
    listFooterView: (@Composable () -> Unit)? = null,
    quickReactions: List<String> = listOf("👍", "❤️", "😂", "😮", "😢", "🙏"),
    options: ((BaseMessage) -> List<CometChatMessageOption>?)? = null,
    addOptions: ((BaseMessage) -> List<CometChatMessageOption>)? = null,
    onError: ((CometChatException) -> Unit)? = null,
    onLoad: ((List<BaseMessage>) -> Unit)? = null,
    onEmpty: (() -> Unit)? = null,
    onMessageClick: ((BaseMessage) -> Unit)? = null,
    onMessageLongClick: ((BaseMessage) -> Unit)? = null,
    onThreadRepliesClick: ((BaseMessage) -> Unit)? = null,
    onReactionClick: ((BaseMessage, String) -> Unit)? = null,
    onReactionLongClick: ((BaseMessage, String) -> Unit)? = null,
    onAddMoreReactionsClick: ((BaseMessage) -> Unit)? = null,
    onMessageOptionClick: ((BaseMessage, String, String) -> Unit)? = null,
    onEmojiPickerClick: ((BaseMessage) -> Unit)? = null,
    onQuickReactionClick: ((BaseMessage, String) -> Unit)? = null,
    onMessageEdit: ((BaseMessage) -> Unit)? = null,
    onMessageReply: ((BaseMessage) -> Unit)? = null,
    onConversationStarterClick: ((starter: String, position: Int) -> Unit)? = null,
    onSmartReplyClick: ((reply: String, position: Int) -> Unit)? = null,
    onMessagePrivately: ((User) -> Unit)? = null,
    goToMessageId: Long? = null,
    loadLastAgentConversation: Boolean = false,
    offlineRowStyle: CometChatOfflineRowStyle = CometChatOfflineRowStyle.default(),
    hideOfflineNotices: Boolean = false,
    layoutDirection: CometChatLayoutDirection? = null
) {
    CometChatMessageList(
        modifier = modifier,
        viewModel = viewModel,
        style = style,
        user = user,
        group = group,
        parentMessageId = parentMessageId,
        parentMessage = parentMessage,
        threaded = threaded,
        messagesRequestBuilder = messagesRequestBuilder,
        scrollToBottomOnNewMessage = scrollToBottomOnNewMessage,
        swipeToReplyEnabled = swipeToReplyEnabled,
        autoFetch = autoFetch,
        startFromUnreadMessages = startFromUnreadMessages,
        unreadMessageThreshold = unreadMessageThreshold,
        disableSoundForMessages = disableSoundForMessages,
        customSoundForMessages = customSoundForMessages,
        disableReceipt = disableReceipt,
        enableMultipleAttachments = enableMultipleAttachments,
        hideLoadingState = hideLoadingState,
        hideEmptyState = hideEmptyState,
        hideErrorState = hideErrorState,
        hideAvatar = hideAvatar,
        hideReceipts = hideReceipts,
        hideReactions = hideReactions,
        hideGroupActionMessages = hideGroupActionMessages,
        hideDateSeparator = hideDateSeparator,
        hideReplyInThreadOption = hideReplyInThreadOption,
        hideThreadSubscriptionOption = hideThreadSubscriptionOption,
        hideReplyOption = hideReplyOption,
        hideCopyMessageOption = hideCopyMessageOption,
        hideEditMessageOption = hideEditMessageOption,
        hideDeleteMessageOption = hideDeleteMessageOption,
        hideShareMessageOption = hideShareMessageOption,
        hideMessagePrivatelyOption = hideMessagePrivatelyOption,
        hideMessageInfoOption = hideMessageInfoOption,
        hideMarkAsUnreadOption = hideMarkAsUnreadOption,
        hideTranslateMessageOption = hideTranslateMessageOption,
        hideMessageReactionOption = hideMessageReactionOption,
        hideFlagOption = hideFlagOption,
        hideFlagRemarkInputField = hideFlagRemarkInputField,
        hideAiAssistantSuggestedMessages = hideAiAssistantSuggestedMessages,
        hideModerationView = hideModerationView,
        hideStickyDate = hideStickyDate,
        hideNewMessagesSeparator = hideNewMessagesSeparator,
        timeStampAlignment = timeStampAlignment,
        messageAlignment = messageAlignment,
        enableConversationStarter = enableConversationStarter,
        enableSmartReplies = enableSmartReplies,
        enableConversationSummary = enableConversationSummary,
        smartRepliesKeywords = smartRepliesKeywords,
        smartRepliesDelayDuration = smartRepliesDelayDuration,
        conversationStarterStyle = conversationStarterStyle,
        conversationStarterView = conversationStarterView,
        conversationSummaryStyle = conversationSummaryStyle,
        conversationSummaryView = conversationSummaryView,
        smartRepliesStyle = smartRepliesStyle,
        smartRepliesView = smartRepliesView,
        reactionListStyle = reactionListStyle,
        reactionsRequestBuilder = reactionsRequestBuilder,
        textFormatters = textFormatters,
        disableMentionAll = disableMentionAll,
        mentionAllLabelId = mentionAllLabelId,
        mentionAllLabel = mentionAllLabel,
        timeFormat = timeFormat,
        dateFormat = dateFormat,
        dateTimeFormatter = dateTimeFormatter,
        bubbleFactories = bubbleFactories,
        leadingView = leadingView,
        headerView = headerView,
        replyView = replyView,
        contentView = contentView,
        bottomView = bottomView,
        statusInfoView = statusInfoView,
        threadView = threadView,
        footerView = footerView,
        loadingView = loadingView,
        emptyView = emptyView,
        errorView = errorView,
        newMessageIndicatorView = newMessageIndicatorView,
        newMessagesSeparatorView = newMessagesSeparatorView,
        listHeaderView = listHeaderView,
        listFooterView = listFooterView,
        quickReactions = quickReactions,
        options = options,
        addOptions = addOptions,
        onError = onError,
        onLoad = onLoad,
        onEmpty = onEmpty,
        onMessageClick = onMessageClick,
        onMessageLongClick = onMessageLongClick,
        onThreadRepliesClick = onThreadRepliesClick,
        onReactionClick = onReactionClick,
        onReactionLongClick = onReactionLongClick,
        onAddMoreReactionsClick = onAddMoreReactionsClick,
        onMessageOptionClick = onMessageOptionClick,
        onEmojiPickerClick = onEmojiPickerClick,
        onQuickReactionClick = onQuickReactionClick,
        onMessageEdit = onMessageEdit,
        onMessageReply = onMessageReply,
        onConversationStarterClick = onConversationStarterClick,
        onSmartReplyClick = onSmartReplyClick,
        onMessagePrivately = onMessagePrivately,
        goToMessageId = goToMessageId,
        loadLastAgentConversation = loadLastAgentConversation,
        offlineRowStyle = offlineRowStyle,
        hideOfflineNotices = hideOfflineNotices,
        layoutDirection = layoutDirection,
        onReactionOverflowClick = null
    )
}
