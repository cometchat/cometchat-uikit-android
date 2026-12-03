package com.cometchat.uikit.kotlin.presentation.messageheader.ui

import com.cometchat.uikit.core.CometChatLayoutDirection
import com.cometchat.uikit.kotlin.shared.layoutdirection.CometChatDirectedView
import com.cometchat.uikit.kotlin.shared.layoutdirection.CometChatLayoutDirectionDelegate
import android.content.Context
import com.cometchat.uikit.kotlin.shared.resources.utils.setCornerRadiusCompat
import android.content.res.TypedArray
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.annotation.ColorInt
import androidx.annotation.Dimension
import androidx.annotation.StyleRes
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.exceptions.CometChatException
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.TypingIndicator
import com.cometchat.chat.models.User
import com.cometchat.uikit.core.factory.CometChatMessageHeaderViewModelFactory
import com.cometchat.uikit.core.offline.OfflinePresence
import com.cometchat.uikit.core.state.MessageHeaderUIState
import com.cometchat.uikit.core.utils.AgentChatDetector
import com.cometchat.uikit.core.utils.CallsUtils
import com.cometchat.uikit.core.viewmodel.CometChatMessageHeaderViewModel
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.shared.resources.utils.bidiIsolated
import com.cometchat.uikit.kotlin.shared.resources.utils.toLocalizedString
import com.cometchat.uikit.kotlin.theme.cometchatThemedContext
import com.cometchat.uikit.kotlin.databinding.CometchatMessageHeaderBinding
import com.cometchat.uikit.kotlin.presentation.callbuttons.CometChatCallButtons
import com.cometchat.uikit.kotlin.presentation.messageheader.style.CometChatMessageHeaderStyle
import com.cometchat.uikit.kotlin.presentation.messageheader.utils.MessageHeaderViewHolderListener
import com.cometchat.uikit.kotlin.presentation.shared.popupmenu.CometChatPopupMenu
import com.cometchat.uikit.kotlin.presentation.shared.statusindicator.StatusIndicator
import com.cometchat.uikit.kotlin.presentation.shared.statusindicator.rebindOnPresenceChange
import com.cometchat.uikit.kotlin.shared.resources.utils.Utils
import com.cometchat.uikit.kotlin.theme.CometChatTheme
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * CometChatMessageHeader is a custom Android View that displays the header of a chat conversation.
 * Shows user/group information including avatar, name, status, and typing indicators.
 * 
 * This component uses the shared CometChatMessageHeaderViewModel from chatuikit-core,
 * ensuring consistent business logic with the Jetpack Compose version.
 * 
 * Usage in XML:
 * ```xml
 * <com.cometchat.uikit.kotlin.presentation.messageheader.ui.CometChatMessageHeader
 *     android:id="@+id/messageHeader"
 *     android:layout_width="match_parent"
 *     android:layout_height="wrap_content"
 *     app:cometchatMessageHeaderStyle="@style/CometChatMessageHeader" />
 * ```
 * 
 * Usage in Kotlin:
 * ```kotlin
 * val messageHeader = CometChatMessageHeader(context)
 * messageHeader.setUser(user)
 * messageHeader.setOnBackPress { /* Handle back */ }
 * ```
 */
public class CometChatMessageHeader @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = R.attr.cometchatMessageHeaderStyle
) : MaterialCardView(cometchatThemedContext(context), attrs, defStyleAttr), CometChatDirectedView {

    // Layout direction (ENG-41326): own setting + the global captured at creation
    private val cometChatLayoutDirectionDelegate = CometChatLayoutDirectionDelegate(this, attrs, defStyleAttr)

    public companion object {
        private val TAG = CometChatMessageHeader::class.java.simpleName
    }

    // View Binding
    private val binding: CometchatMessageHeaderBinding

    // ViewModel (shared from chatuikit-core)
    private var viewModel: CometChatMessageHeaderViewModel? = null
    private var isExternalViewModel: Boolean = false

    // Lifecycle owner for observing flows
    private var lifecycleOwner: LifecycleOwner? = null

    // Coroutine scope for collecting flows
    private var viewScope: CoroutineScope? = null

    // Data
    private var user: User? = null
    private var group: Group? = null

    // Callbacks
    private var onBackPress: (() -> Unit)? = null
    private var onError: ((CometChatException) -> Unit)? = null
    private var onNewChatClick: (() -> Unit)? = null
    private var onChatHistoryClick: (() -> Unit)? = null
    private var onVideoCallClick: ((User?, Group?) -> Unit)? = null
    private var onVoiceCallClick: ((User?, Group?) -> Unit)? = null

    // Custom view listeners (matching chatuikit pattern)
    private var leadingViewListener: MessageHeaderViewHolderListener? = null
    private var titleViewListener: MessageHeaderViewHolderListener? = null
    private var subtitleViewListener: MessageHeaderViewHolderListener? = null
    private var trailingViewListener: MessageHeaderViewHolderListener? = null
    private var auxiliaryViewListener: MessageHeaderViewHolderListener? = null
    private var itemViewListener: MessageHeaderViewHolderListener? = null

    // Formatters
    private var lastSeenTextFormatter: ((Context, User) -> String)? = null
    private var dateTimeFormatter: com.cometchat.uikit.kotlin.shared.interfaces.DateTimeFormatterCallback? = null

    // Menu
    private var menuOptions: List<CometChatPopupMenu.MenuItem>? = null
    private val popupMenu: CometChatPopupMenu

    // Visibility controls
    private var backButtonVisibility = View.GONE
    private var userStatusVisibility = View.VISIBLE
    private var groupStatusVisibility = View.VISIBLE
    private var menuIconVisibility = View.GONE
    private var showPinnedMessagesOption = false
    private var onPinnedMessagesClick: (() -> Unit)? = null
    // Call button visibility defaults to GONE if calling is not enabled
    private var videoCallButtonVisibility = if (CallsUtils.isCallingEnabled()) View.VISIBLE else View.GONE
    private var voiceCallButtonVisibility = if (CallsUtils.isCallingEnabled()) View.VISIBLE else View.GONE
    private var newChatButtonVisibility = View.GONE
    private var chatHistoryButtonVisibility = View.GONE
    private var isAgentChat: Boolean = false

    // Single style object - NO individual style properties
    private var style: CometChatMessageHeaderStyle = CometChatMessageHeaderStyle()

    init {
        binding = CometchatMessageHeaderBinding.inflate(
            LayoutInflater.from(getContext()), this
        )
        Utils.initMaterialCard(this)
        popupMenu = CometChatPopupMenu(context, 0)
        applyStyleAttributes(attrs, defStyleAttr)
        setupClickListeners()
        initViewModel()
    }

    /**
     * Applies style attributes from XML using the style class factory method.
     */
    private fun applyStyleAttributes(attrs: AttributeSet?, defStyleAttr: Int) {
        var typedArray = context.theme.obtainStyledAttributes(
            attrs, R.styleable.CometChatMessageHeader, defStyleAttr, 0
        )
        val styleResId = typedArray.getResourceId(
            R.styleable.CometChatMessageHeader_cometchatMessageHeaderStyle, 0
        )
        typedArray.recycle()

        typedArray = context.theme.obtainStyledAttributes(
            attrs, R.styleable.CometChatMessageHeader, defStyleAttr, styleResId
        )
        // fromTypedArray handles recycling internally
        style = CometChatMessageHeaderStyle.fromTypedArray(context, typedArray)
        applyStyle()
    }

    /**
     * Applies all style properties from the style object to views.
     */
    private fun applyStyle() {
        // Container styling
        if (style.backgroundColor != 0) setCardBackgroundColor(style.backgroundColor)
        if (style.strokeColor != 0) setStrokeColor(style.strokeColor)
        if (style.strokeWidth != 0) strokeWidth = style.strokeWidth
        if (style.cornerRadius != 0) setCornerRadiusCompat(style.cornerRadius.toFloat())

        // Title styling
        if (style.titleTextColor != 0) binding.tvMessageHeaderName.setTextColor(style.titleTextColor)
        if (style.titleTextAppearance != 0) binding.tvMessageHeaderName.setTextAppearance(style.titleTextAppearance)

        // Subtitle styling
        if (style.subtitleTextColor != 0) binding.tvMessageHeaderSubtitle.setTextColor(style.subtitleTextColor)
        if (style.subtitleTextAppearance != 0) binding.tvMessageHeaderSubtitle.setTextAppearance(style.subtitleTextAppearance)

        // Typing indicator styling
        if (style.typingIndicatorTextColor != 0) binding.tvMessageHeaderTypingIndicator.setTextColor(style.typingIndicatorTextColor)
        if (style.typingIndicatorTextAppearance != 0) binding.tvMessageHeaderTypingIndicator.setTextAppearance(style.typingIndicatorTextAppearance)

        // Back icon styling
        style.backIcon?.let { binding.ivMessageHeaderBack.setImageDrawable(it) }
        if (style.backIconTint != 0) binding.ivMessageHeaderBack.setColorFilter(style.backIconTint)

        // Menu icon styling
        style.menuIcon?.let { binding.messageHeaderMenuIcon.setImageDrawable(it) }
        if (style.menuIconTint != 0) binding.messageHeaderMenuIcon.setColorFilter(style.menuIconTint)

        // AI buttons styling
        style.newChatIcon?.let { binding.ivNewChat.setImageDrawable(it) }
        if (style.newChatIconTint != 0) binding.ivNewChat.setColorFilter(style.newChatIconTint)
        style.chatHistoryIcon?.let { binding.ivChatHistory.setImageDrawable(it) }
        if (style.chatHistoryIconTint != 0) binding.ivChatHistory.setColorFilter(style.chatHistoryIconTint)

        // Call buttons styling - apply to CometChatCallButtons
        style.videoCallIcon?.let { binding.callButtons.setVideoCallIcon(it) }
        if (style.videoCallIconTint != 0) binding.callButtons.setVideoCallIconTint(style.videoCallIconTint)
        style.voiceCallIcon?.let { binding.callButtons.setVoiceCallIcon(it) }
        if (style.voiceCallIconTint != 0) binding.callButtons.setVoiceCallIconTint(style.voiceCallIconTint)
    }

    /**
     * Sets up click listeners for interactive elements.
     */
    private fun setupClickListeners() {
        binding.ivMessageHeaderBack.setOnClickListener {
            onBackPress?.invoke()
        }

        binding.messageHeaderMenuIcon.setOnClickListener {
            showPopupMenu()
        }

        binding.ivNewChat.setOnClickListener {
            onNewChatClick?.invoke()
        }

        binding.ivChatHistory.setOnClickListener {
            onChatHistoryClick?.invoke()
        }

        // CometChatCallButtons handles its own click listeners internally
        // Custom callbacks are set via setOnVideoCallClick/setOnVoiceCallClick
        setupCallButtonsCallbacks()
    }

    /**
     * Sets up callbacks for CometChatCallButtons.
     */
    private fun setupCallButtonsCallbacks() {
        binding.callButtons.setOnVideoCallClick(onVideoCallClick)
        binding.callButtons.setOnVoiceCallClick(onVoiceCallClick)
        binding.callButtons.setOnError(onError)
    }

    /**
     * Initializes the ViewModel.
     */
    private fun initViewModel() {
        if (!isExternalViewModel) {
            viewModel = CometChatMessageHeaderViewModelFactory()
                .create(CometChatMessageHeaderViewModel::class.java)
        }
        lifecycleOwner = Utils.getLifecycleOwner(context)
        startCollectingFlows()
    }

    /**
     * Starts collecting flows from the ViewModel.
     */
    private fun startCollectingFlows() {
        viewScope?.cancel()
        viewScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

        // ENG-41551 A: a connection flip re-renders the user's presence (subtitle and dot).
        viewScope?.rebindOnPresenceChange {
            (viewModel?.uiState?.value as? MessageHeaderUIState.UserContent)?.let { updateUserUI(it.user) }
        }

        viewScope?.launch {
            viewModel?.uiState?.collectLatest { state ->
                when (state) {
                    is MessageHeaderUIState.UserContent -> updateUserUI(state.user)
                    is MessageHeaderUIState.GroupContent -> updateGroupUI(state.group)
                    is MessageHeaderUIState.Error -> onError?.invoke(state.exception)
                    is MessageHeaderUIState.Loading -> { /* Show loading if needed */ }
                }
            }
        }

        viewScope?.launch {
            viewModel?.typingIndicator?.collectLatest { indicator ->
                updateTypingIndicator(indicator)
            }
        }

        viewScope?.launch {
            viewModel?.memberCount?.collectLatest { count ->
                updateMemberCount(count)
            }
        }

        viewScope?.launch {
            viewModel?.errorEvent?.collect { error ->
                onError?.invoke(error)
            }
        }
    }

    /**
     * Sets the user for the message header.
     */
    public fun setUser(user: User) {
        this.user = user
        this.group = null
        isAgentChat = AgentChatDetector.isAgentChat(user)

        if (isAgentChat) {
            videoCallButtonVisibility = View.GONE
            voiceCallButtonVisibility = View.GONE
            userStatusVisibility = View.GONE
            newChatButtonVisibility = View.VISIBLE
            chatHistoryButtonVisibility = View.VISIBLE
        }

        viewModel?.setUser(user)
        binding.callButtons.setUser(user)
        updateCallButtonsVisibility()

        // Apply AI button visibility after call buttons are updated
        binding.ivNewChat.visibility = newChatButtonVisibility
        binding.ivChatHistory.visibility = chatHistoryButtonVisibility

        invokeViewCallbacks()
    }

    /**
     * Sets the group for the message header.
     */
    public fun setGroup(group: Group) {
        this.group = group
        this.user = null
        viewModel?.setGroup(group)
        binding.callButtons.setGroup(group)
        updateCallButtonsVisibility()
        invokeViewCallbacks()
    }

    /**
     * Updates the visibility of CometChatCallButtons based on visibility flags and calling availability.
     * 
     * Call buttons are only shown when:
     * 1. The visibility flag is set to VISIBLE
     * 2. CallsUtils.isCallingEnabled() returns true (SDK available AND enableCalling is true)
     * 3. A user or group is set
     * 
     * **Validates: Requirements 4.1-4.4**
     */
    private fun updateCallButtonsVisibility() {
        val isCallingEnabled = CallsUtils.isCallingEnabled()
        val showVideoCall = videoCallButtonVisibility == View.VISIBLE && isCallingEnabled
        val showVoiceCall = voiceCallButtonVisibility == View.VISIBLE && isCallingEnabled
        
        binding.callButtons.setVideoCallButtonVisibility(if (showVideoCall) View.VISIBLE else View.GONE)
        binding.callButtons.setVoiceCallButtonVisibility(if (showVoiceCall) View.VISIBLE else View.GONE)
        
        // Show the call buttons container if at least one button is visible and we have a user/group
        val hasEntity = user != null || group != null
        binding.callButtons.visibility = if ((showVideoCall || showVoiceCall) && hasEntity) View.VISIBLE else View.GONE
    }

    /**
     * Updates the UI for a user.
     */
    private fun updateUserUI(user: User) {
        this.user = user
        // An id-only user (BEH-CONV-01) has no name yet (D-354).
        binding.messageHeaderAvatarView.setAvatar(user.name ?: "", user.avatar)
        binding.tvMessageHeaderName.text = user.name

        if (subtitleViewListener == null) {
            if (isAgentChat) {
                binding.tvMessageHeaderSubtitle.visibility = View.VISIBLE
                binding.tvMessageHeaderSubtitle.text = context.getString(R.string.cometchat_ai_assistant)
                binding.messageHeaderStatusIndicatorView.visibility = View.GONE
            } else if (!isBlocked(user)) {
                binding.messageHeaderStatusIndicatorView.visibility = userStatusVisibility
                showUserStatusAndLastSeen(user)
            } else {
                binding.messageHeaderStatusIndicatorView.visibility = View.GONE
                binding.messageHeaderSubtitleLayout.visibility = View.GONE
            }
        }
    }

    /**
     * Updates the UI for a group.
     */
    private fun updateGroupUI(group: Group) {
        this.group = group
        // An id-only group (BEH-CONV-01) has no name yet (D-354).
        binding.messageHeaderAvatarView.setAvatar(group.name ?: "", group.icon)
        binding.tvMessageHeaderName.text = group.name

        if (subtitleViewListener == null) {
            updateMemberCount(group.membersCount)
            updateGroupStatusIndicator(group)
        }
    }

    /**
     * Shows user status and last seen time.
     */
    private fun showUserStatusAndLastSeen(user: User) {
        if (subtitleViewListener == null) {
            if (userStatusVisibility == View.GONE) {
                binding.tvMessageHeaderSubtitle.visibility = View.GONE
            } else if (OfflinePresence.hideOnline()) {
                // ENG-41551 A: offline on and not connected: no presence at all (no "Online",
                // no last seen, no dot). The next connection flip re-renders this header. The text
                // is cleared too, so a typing-ended re-show cannot bring the old presence back.
                binding.tvMessageHeaderSubtitle.text = ""
                binding.tvMessageHeaderSubtitle.visibility = View.GONE
                binding.messageHeaderStatusIndicatorView.setStatusIndicator(StatusIndicator.OFFLINE)
            } else {
                binding.tvMessageHeaderSubtitle.visibility = View.VISIBLE
                if (user.status == CometChatConstants.USER_STATUS_ONLINE) {
                    binding.tvMessageHeaderSubtitle.text = context.getString(R.string.cometchat_online)
                    binding.messageHeaderStatusIndicatorView.setStatusIndicator(StatusIndicator.ONLINE)
                } else {
                    binding.messageHeaderStatusIndicatorView.setStatusIndicator(StatusIndicator.OFFLINE)
                    val lastSeenText = lastSeenTextFormatter?.invoke(context, user)
                        ?: if (user.lastActiveAt == 0L) {
                            context.getString(R.string.cometchat_offline)
                        } else {
                            getFormattedLastSeenTime(user.lastActiveAt)
                        }
                    binding.tvMessageHeaderSubtitle.text = lastSeenText
                }
            }
        }
    }

    /**
     * Gets formatted last seen time using dateTimeFormatter if available, otherwise uses default.
     */
    private fun getFormattedLastSeenTime(timestamp: Long): String {
        dateTimeFormatter?.let { formatter ->
            // Try each formatter method in order of specificity
            val now = java.util.Calendar.getInstance()
            val lastSeen = java.util.Calendar.getInstance()
            var timestampMs = timestamp
            if (timestamp.toString().length == 10) {
                timestampMs = timestamp * 1000
            }
            lastSeen.timeInMillis = timestampMs

            val diffInMillis = now.timeInMillis - lastSeen.timeInMillis
            val diffInMinutes = java.util.concurrent.TimeUnit.MILLISECONDS.toMinutes(diffInMillis)
            val diffInHours = java.util.concurrent.TimeUnit.MILLISECONDS.toHours(diffInMillis)

            // Check minutes
            if (diffInMinutes == 1L) {
                formatter.minute(timestampMs)?.let { return it }
            }
            if (diffInMinutes in 2..59) {
                formatter.minutes(diffInMinutes, timestampMs)?.let { return it }
            }

            // Check hours
            if (diffInHours == 1L) {
                formatter.hour(timestampMs)?.let { return it }
            }
            if (diffInHours in 2..23) {
                formatter.hours(diffInHours, timestampMs)?.let { return it }
            }

            // Check day-based patterns
            val isSameDay = now.get(java.util.Calendar.DAY_OF_YEAR) == lastSeen.get(java.util.Calendar.DAY_OF_YEAR) &&
                    now.get(java.util.Calendar.YEAR) == lastSeen.get(java.util.Calendar.YEAR)
            if (isSameDay) {
                formatter.today(timestampMs)?.let { return it }
            }

            val yesterday = java.util.Calendar.getInstance()
            yesterday.add(java.util.Calendar.DAY_OF_YEAR, -1)
            val isYesterday = yesterday.get(java.util.Calendar.DAY_OF_YEAR) == lastSeen.get(java.util.Calendar.DAY_OF_YEAR) &&
                    yesterday.get(java.util.Calendar.YEAR) == lastSeen.get(java.util.Calendar.YEAR)
            if (isYesterday) {
                formatter.yesterday(timestampMs)?.let { return it }
            }

            val diffInDays = java.util.concurrent.TimeUnit.MILLISECONDS.toDays(diffInMillis)
            if (diffInDays in 2..7) {
                formatter.lastWeek(timestampMs)?.let { return it }
            }

            // Other days
            formatter.otherDays(timestampMs)?.let { return it }
        }

        // Fall back to default formatting
        return Utils.getLastSeenTime(context, timestamp)
    }

    /**
     * Updates the group status indicator.
     */
    private fun updateGroupStatusIndicator(group: Group) {
        if (groupStatusVisibility == View.VISIBLE) {
            when (group.groupType) {
                CometChatConstants.GROUP_TYPE_PASSWORD ->
                    binding.messageHeaderStatusIndicatorView.setStatusIndicator(StatusIndicator.PROTECTED_GROUP)
                CometChatConstants.GROUP_TYPE_PRIVATE ->
                    binding.messageHeaderStatusIndicatorView.setStatusIndicator(StatusIndicator.PRIVATE_GROUP)
                else ->
                    binding.messageHeaderStatusIndicatorView.visibility = View.GONE
            }
        } else {
            binding.messageHeaderStatusIndicatorView.visibility = View.GONE
        }
    }

    /**
     * Updates the member count display.
     */
    private fun updateMemberCount(count: Int) {
        if (subtitleViewListener == null && group != null) {
            val memberText = if (count > 1) {
                "${count.toLocalizedString(context).bidiIsolated()} ${context.getString(R.string.cometchat_members)}"
            } else {
                "${count.toLocalizedString(context).bidiIsolated()} ${context.getString(R.string.cometchat_member)}"
            }
            binding.tvMessageHeaderSubtitle.text = memberText
        }
    }

    /**
     * Updates the typing indicator display.
     */
    private fun updateTypingIndicator(indicator: TypingIndicator?) {
        if (subtitleViewListener == null) {
            if (indicator != null) {
                binding.tvMessageHeaderSubtitle.visibility = View.GONE
                binding.tvMessageHeaderTypingIndicator.visibility = View.VISIBLE
                val typingText = if (indicator.receiverType == CometChatConstants.RECEIVER_TYPE_USER) {
                    context.getString(R.string.cometchat_typing)
                } else {
                    "${indicator.sender.name.bidiIsolated()} ${context.getString(R.string.cometchat_is_typing)}"
                }
                binding.tvMessageHeaderTypingIndicator.text = typingText
            } else {
                binding.tvMessageHeaderSubtitle.visibility = View.VISIBLE
                binding.tvMessageHeaderTypingIndicator.visibility = View.GONE
            }
        }
    }

    /**
     * Invokes custom view callbacks.
     */
    private fun invokeViewCallbacks() {
        if (itemViewListener != null) {
            Utils.handleView(binding.parentLayout, itemViewListener?.createView(context, user, group), true)
        } else {
            leadingViewListener?.let {
                Utils.handleView(binding.messageHeaderAvatarLayout, it.createView(context, user, group), true)
            }
            titleViewListener?.let {
                Utils.handleView(binding.titleView, it.createView(context, user, group), true)
            }
            subtitleViewListener?.let {
                Utils.handleView(binding.messageHeaderSubtitleLayout, it.createView(context, user, group), true)
            }
            trailingViewListener?.let {
                Utils.handleView(binding.messageHeaderTailView, it.createView(context, user, group), true)
            }
            auxiliaryViewListener?.let {
                Utils.handleView(binding.messageHeaderAuxiliaryView, it.createView(context, user, group), true)
            }
        }
    }

    /**
     * Shows the popup menu.
     */
    private fun showPopupMenu() {
        val items = mutableListOf<CometChatPopupMenu.MenuItem>()
        // Built-in "Pinned Messages" entry — opens the conversation's pinned-messages list.
        if (showPinnedMessagesOption && com.cometchat.uikit.core.CometChatUIKit.isPinMessageEnabled()) {
            items.add(
                CometChatPopupMenu.MenuItem(
                    id = "pinned_messages",
                    name = context.getString(R.string.cometchat_pinned_messages_header),
                    startIcon = androidx.core.content.res.ResourcesCompat.getDrawable(
                        resources, com.cometchat.uikit.core.R.drawable.cometchat_ic_pin, null
                    ),
                    onClick = { onPinnedMessagesClick?.invoke() }
                )
            )
        }
        menuOptions?.let { items.addAll(it) }
        if (items.isNotEmpty()) {
            popupMenu.setMenuItems(items)
            popupMenu.showAsDropDown(binding.messageHeaderMenuIcon)
        }
    }

    /**
     * Enables the built-in "Pinned Messages" option in the header ⋮ menu (opens the conversation's
     * pinned-messages list via [setOnPinnedMessagesClickListener]). Enabling it shows the menu icon.
     */
    public fun setShowPinnedMessagesOption(show: Boolean) {
        showPinnedMessagesOption = show
        if (show) {
            menuIconVisibility = View.VISIBLE
            binding.messageHeaderMenuIcon.visibility = View.VISIBLE
        }
    }

    /** Sets the callback invoked when the built-in "Pinned Messages" header option is tapped. */
    public fun setOnPinnedMessagesClickListener(listener: () -> Unit) {
        onPinnedMessagesClick = listener
    }

    /**
     * Checks if a user is blocked.
     */
    private fun isBlocked(user: User?): Boolean {
        return user?.let { it.isBlockedByMe || it.isHasBlockedMe } ?: false
    }

    // ==================== Public Visibility Setters ====================

    public fun setBackButtonVisibility(visibility: Int) {
        backButtonVisibility = visibility
        binding.ivMessageHeaderBack.visibility = visibility
    }

    public fun setUserStatusVisibility(visibility: Int) {
        if (isAgentChat) return // Agent chat always hides user status
        userStatusVisibility = visibility
    }

    public fun setGroupStatusVisibility(visibility: Int) {
        groupStatusVisibility = visibility
    }

    public fun setMenuIconVisibility(visibility: Int) {
        menuIconVisibility = visibility
        binding.messageHeaderMenuIcon.visibility = visibility
    }

    public fun setVideoCallButtonVisibility(visibility: Int) {
        if (isAgentChat) return // Agent chat always hides call buttons
        videoCallButtonVisibility = visibility
        updateCallButtonsVisibility()
    }

    public fun setVoiceCallButtonVisibility(visibility: Int) {
        if (isAgentChat) return // Agent chat always hides call buttons
        voiceCallButtonVisibility = visibility
        updateCallButtonsVisibility()
    }

    public fun setNewChatButtonVisibility(visibility: Int) {
        newChatButtonVisibility = visibility
        binding.ivNewChat.visibility = visibility
    }

    public fun setChatHistoryButtonVisibility(visibility: Int) {
        chatHistoryButtonVisibility = visibility
        binding.ivChatHistory.visibility = visibility
    }

    // ==================== Public Callback Setters ====================

    public fun setOnBackPress(callback: () -> Unit) {
        onBackPress = callback
    }

    public fun setOnError(callback: (CometChatException) -> Unit) {
        onError = callback
        binding.callButtons.setOnError(callback)
    }

    public fun setOnNewChatClick(callback: () -> Unit) {
        onNewChatClick = callback
    }

    public fun setOnChatHistoryClick(callback: () -> Unit) {
        onChatHistoryClick = callback
    }

    public fun setOnVideoCallClick(callback: ((User?, Group?) -> Unit)?) {
        onVideoCallClick = callback
        binding.callButtons.setOnVideoCallClick(callback)
    }

    public fun setOnVoiceCallClick(callback: ((User?, Group?) -> Unit)?) {
        onVoiceCallClick = callback
        binding.callButtons.setOnVoiceCallClick(callback)
    }

    // ==================== Public Custom View Listener Setters ====================

    public fun setLeadingViewListener(listener: MessageHeaderViewHolderListener) {
        leadingViewListener = listener
    }

    public fun setTitleViewListener(listener: MessageHeaderViewHolderListener) {
        titleViewListener = listener
    }

    public fun setSubtitleViewListener(listener: MessageHeaderViewHolderListener) {
        subtitleViewListener = listener
    }

    public fun setTrailingViewListener(listener: MessageHeaderViewHolderListener) {
        trailingViewListener = listener
    }

    public fun setAuxiliaryViewListener(listener: MessageHeaderViewHolderListener) {
        auxiliaryViewListener = listener
    }

    public fun setItemViewListener(listener: MessageHeaderViewHolderListener) {
        itemViewListener = listener
    }

    // ==================== Public Formatter Setters ====================

    public fun setLastSeenTextFormatter(formatter: (Context, User) -> String) {
        lastSeenTextFormatter = formatter
    }

    /**
     * Sets the date/time formatter callback for customizing how dates are displayed.
     * This provides granular control over different time periods (today, yesterday, etc.).
     *
     * @param formatter The DateTimeFormatterCallback for custom formatting, or null to use default.
     */
    public fun setDateTimeFormatter(formatter: com.cometchat.uikit.kotlin.shared.interfaces.DateTimeFormatterCallback?) {
        dateTimeFormatter = formatter
    }

    /**
     * Gets the current date/time formatter callback.
     *
     * @return The current DateTimeFormatterCallback, or null if using default.
     */
    public fun getDateTimeFormatter(): com.cometchat.uikit.kotlin.shared.interfaces.DateTimeFormatterCallback? = dateTimeFormatter

    // ==================== Public Menu Options Setter ====================

    public fun setMenuOptions(options: List<CometChatPopupMenu.MenuItem>) {
        menuOptions = options
        binding.messageHeaderMenuIcon.visibility = if (options.isNotEmpty()) View.VISIBLE else View.GONE
    }

    /**
     * Sets the menu options for the message header popup menu.
     * This method provides API parity with the Java chatuikit module.
     * Delegates to [setMenuOptions].
     *
     * @param options A list of CometChatPopupMenu.MenuItem to be displayed in the menu.
     */
    public fun setOptions(options: List<CometChatPopupMenu.MenuItem>) {
        setMenuOptions(options)
    }

    /**
     * Gets the current menu options.
     * This method provides API parity with the Java chatuikit module.
     *
     * @return A list of CometChatPopupMenu.MenuItem representing the options in the menu.
     */
    public fun getOptions(): List<CometChatPopupMenu.MenuItem> {
        return menuOptions ?: emptyList()
    }

    // ==================== Public Style Methods ====================

    /**
     * Sets the style from a style object.
     */
    public fun setStyle(style: CometChatMessageHeaderStyle) {
        this.style = style
        applyStyle()
    }

    /**
     * Sets the style from a style resource.
     */
    public fun setStyle(@StyleRes styleRes: Int) {
        if (styleRes != 0) {
            val typedArray = context.theme.obtainStyledAttributes(
                styleRes, R.styleable.CometChatMessageHeader
            )
            // fromTypedArray handles recycling internally
            setStyle(CometChatMessageHeaderStyle.fromTypedArray(context, typedArray))
        }
    }

    // ==================== Getters (read from style object) ====================

    public fun getHeaderBackgroundColor(): Int = style.backgroundColor
    public fun getHeaderStrokeColor(): Int = style.strokeColor
    public fun getHeaderStrokeWidth(): Int = style.strokeWidth
    public fun getHeaderCornerRadius(): Int = style.cornerRadius
    public fun getTitleTextColor(): Int = style.titleTextColor
    public fun getTitleTextAppearance(): Int = style.titleTextAppearance
    public fun getSubtitleTextColor(): Int = style.subtitleTextColor
    public fun getSubtitleTextAppearance(): Int = style.subtitleTextAppearance
    public fun getBackIcon(): Drawable? = style.backIcon
    public fun getBackIconTint(): Int = style.backIconTint
    public fun getMenuIcon(): Drawable? = style.menuIcon
    public fun getMenuIconTint(): Int = style.menuIconTint
    public fun getTypingIndicatorTextColor(): Int = style.typingIndicatorTextColor
    public fun getTypingIndicatorTextAppearance(): Int = style.typingIndicatorTextAppearance
    public fun getNewChatIcon(): Drawable? = style.newChatIcon
    public fun getNewChatIconTint(): Int = style.newChatIconTint
    public fun getChatHistoryIcon(): Drawable? = style.chatHistoryIcon
    public fun getChatHistoryIconTint(): Int = style.chatHistoryIconTint
    public fun getVideoCallIcon(): Drawable? = style.videoCallIcon
    public fun getVideoCallIconTint(): Int = style.videoCallIconTint
    public fun getVoiceCallIcon(): Drawable? = style.voiceCallIcon
    public fun getVoiceCallIconTint(): Int = style.voiceCallIconTint

    // ==================== Setters (update style object + apply) ====================

    public fun setHeaderBackgroundColor(@ColorInt color: Int) {
        style = style.copy(backgroundColor = color)
        if (color != 0) setCardBackgroundColor(color)
    }

    public fun setHeaderStrokeColor(@ColorInt color: Int) {
        style = style.copy(strokeColor = color)
        if (color != 0) setStrokeColor(color)
    }

    public fun setHeaderStrokeWidth(@Dimension width: Int) {
        style = style.copy(strokeWidth = width)
        if (width != 0) strokeWidth = width
    }

    public fun setHeaderCornerRadius(@Dimension radius: Int) {
        style = style.copy(cornerRadius = radius)
        if (radius != 0) setCornerRadiusCompat(radius.toFloat())
    }

    public fun setTitleTextColor(@ColorInt color: Int) {
        style = style.copy(titleTextColor = color)
        if (color != 0) binding.tvMessageHeaderName.setTextColor(color)
    }

    public fun setTitleTextAppearance(@StyleRes appearance: Int) {
        style = style.copy(titleTextAppearance = appearance)
        if (appearance != 0) binding.tvMessageHeaderName.setTextAppearance(appearance)
    }

    public fun setSubtitleTextColor(@ColorInt color: Int) {
        style = style.copy(subtitleTextColor = color)
        if (color != 0) binding.tvMessageHeaderSubtitle.setTextColor(color)
    }

    public fun setSubtitleTextAppearance(@StyleRes appearance: Int) {
        style = style.copy(subtitleTextAppearance = appearance)
        if (appearance != 0) binding.tvMessageHeaderSubtitle.setTextAppearance(appearance)
    }

    public fun setBackIcon(icon: Drawable?) {
        style = style.copy(backIcon = icon)
        icon?.let { binding.ivMessageHeaderBack.setImageDrawable(it) }
    }

    public fun setBackIconTint(@ColorInt color: Int) {
        style = style.copy(backIconTint = color)
        if (color != 0) binding.ivMessageHeaderBack.setColorFilter(color)
    }

    public fun setMenuIcon(icon: Drawable?) {
        style = style.copy(menuIcon = icon)
        icon?.let { binding.messageHeaderMenuIcon.setImageDrawable(it) }
    }

    public fun setMenuIconTint(@ColorInt color: Int) {
        style = style.copy(menuIconTint = color)
        if (color != 0) binding.messageHeaderMenuIcon.setColorFilter(color)
    }

    public fun setTypingIndicatorTextColor(@ColorInt color: Int) {
        style = style.copy(typingIndicatorTextColor = color)
        if (color != 0) binding.tvMessageHeaderTypingIndicator.setTextColor(color)
    }

    public fun setTypingIndicatorTextAppearance(@StyleRes appearance: Int) {
        style = style.copy(typingIndicatorTextAppearance = appearance)
        if (appearance != 0) binding.tvMessageHeaderTypingIndicator.setTextAppearance(appearance)
    }

    public fun setNewChatIcon(icon: Drawable?) {
        style = style.copy(newChatIcon = icon)
        icon?.let { binding.ivNewChat.setImageDrawable(it) }
    }

    public fun setNewChatIconTint(@ColorInt color: Int) {
        style = style.copy(newChatIconTint = color)
        if (color != 0) binding.ivNewChat.setColorFilter(color)
    }

    public fun setChatHistoryIcon(icon: Drawable?) {
        style = style.copy(chatHistoryIcon = icon)
        icon?.let { binding.ivChatHistory.setImageDrawable(it) }
    }

    public fun setChatHistoryIconTint(@ColorInt color: Int) {
        style = style.copy(chatHistoryIconTint = color)
        if (color != 0) binding.ivChatHistory.setColorFilter(color)
    }

    public fun setVideoCallIcon(icon: Drawable?) {
        style = style.copy(videoCallIcon = icon)
        icon?.let { binding.callButtons.setVideoCallIcon(it) }
    }

    public fun setVideoCallIconTint(@ColorInt color: Int) {
        style = style.copy(videoCallIconTint = color)
        if (color != 0) binding.callButtons.setVideoCallIconTint(color)
    }

    public fun setVoiceCallIcon(icon: Drawable?) {
        style = style.copy(voiceCallIcon = icon)
        icon?.let { binding.callButtons.setVoiceCallIcon(it) }
    }

    public fun setVoiceCallIconTint(@ColorInt color: Int) {
        style = style.copy(voiceCallIconTint = color)
        if (color != 0) binding.callButtons.setVoiceCallIconTint(color)
    }

    // ==================== Public ViewModel Setter ====================

    public fun setViewModel(viewModel: CometChatMessageHeaderViewModel) {
        this.viewModel = viewModel
        isExternalViewModel = true
        startCollectingFlows()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        cometChatLayoutDirectionDelegate.apply()
        viewModel?.let { vm ->
            user?.let { vm.setUser(it) }
            group?.let { vm.setGroup(it) }
        }
    }

    override fun onDetachedFromWindow() {
        viewScope?.cancel()
        super.onDetachedFromWindow()
    }

    /**
     * Sets this component's layout direction.
     *
     * `null` or [CometChatLayoutDirection.AUTO] means inherit: the nearest enclosing kit
     * component, else the global [com.cometchat.uikit.core.UIKitSettings] direction, else the
     * app. [CometChatLayoutDirection.LTR] / [CometChatLayoutDirection.RTL] force this component
     * and everything inside it. Also available as `app:cometchatLayoutDirection="ltr|rtl"`.
     */
    public fun setCometChatLayoutDirection(direction: CometChatLayoutDirection?) {
        cometChatLayoutDirectionDelegate.set(direction)
    }

    /** This component's own layout direction setting, or `null` when it inherits. */
    public fun getCometChatLayoutDirection(): CometChatLayoutDirection? = cometChatLayoutDirectionDelegate.own
}
