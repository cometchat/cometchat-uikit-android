package com.cometchat.uikit.kotlin.presentation.conversations.ui

import com.cometchat.uikit.kotlin.presentation.shared.statusindicator.rebindAllRows
import com.cometchat.uikit.kotlin.shared.resources.utils.setCornerRadiusCompat
import com.cometchat.uikit.kotlin.presentation.shared.statusindicator.rebindOnPresenceChange
import com.cometchat.uikit.kotlin.presentation.shared.snackbar.showKitSnackbar
import com.cometchat.uikit.kotlin.shared.resources.utils.localizedString
import com.cometchat.uikit.kotlin.shared.layoutdirection.copyLayoutDirectionFrom
import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.annotation.ColorInt
import androidx.annotation.Dimension
import androidx.annotation.RawRes
import androidx.annotation.StyleRes
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SimpleItemAnimator
import com.cometchat.chat.core.ConversationsRequest
import com.cometchat.chat.exceptions.CometChatException
import com.cometchat.chat.models.Conversation
import com.cometchat.uikit.core.CometChatLayoutDirection
import com.cometchat.uikit.kotlin.shared.layoutdirection.CometChatDirectedView
import com.cometchat.uikit.kotlin.shared.layoutdirection.CometChatLayoutDirectionDelegate
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.offline.OfflineNotice
import com.cometchat.uikit.core.resources.soundmanager.CometChatSoundManager
import com.cometchat.uikit.core.resources.soundmanager.Sound
import com.cometchat.uikit.core.viewmodel.CometChatConversationsViewModel
import com.cometchat.uikit.core.factory.CometChatConversationsViewModelFactory
import com.cometchat.uikit.core.state.UIState
import com.cometchat.uikit.core.state.DeleteState
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.core.R as CoreR
import com.cometchat.uikit.kotlin.theme.cometchatThemedContext
import com.cometchat.uikit.kotlin.databinding.CometchatConversationsListViewBinding
import com.cometchat.uikit.kotlin.presentation.conversations.style.CometChatConversationsStyle
import com.cometchat.uikit.kotlin.presentation.conversations.utils.ConversationsViewHolderListener
import com.cometchat.uikit.kotlin.shared.formatters.CometChatTextFormatter
import com.cometchat.uikit.kotlin.shared.formatters.CometChatMentionsFormatter
import com.cometchat.uikit.kotlin.shared.interfaces.DateTimeFormatterCallback
import com.cometchat.uikit.kotlin.shared.resources.utils.Utils
import com.cometchat.uikit.kotlin.presentation.shared.popupmenu.CometChatPopupMenu
import com.cometchat.uikit.kotlin.presentation.shared.dialog.CometChatConfirmDialog
import com.cometchat.uikit.kotlin.presentation.shared.shimmer.CometChatShimmerAdapter
import com.cometchat.uikit.kotlin.presentation.shared.shimmer.CometChatShimmerUtils
import com.cometchat.uikit.kotlin.presentation.shared.toolbar.CometChatToolbarStyle
import com.cometchat.uikit.kotlin.shared.formatters.style.CometChatMentionStyle
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.HashMap


/**
 * CometChatConversations is a custom Android View that displays a list of conversations
 * with support for real-time updates, selection modes, custom views, and full styling.
 *
 * This component uses the shared CometChatConversationsViewModel from chatuikit-core,
 * ensuring consistent business logic with the Jetpack Compose version.
 *
 * Usage in XML:
 * ```xml
 * <com.cometchat.uikit.kotlin.presentation.ui.conversations.CometChatConversations
 *     android:id="@+id/conversationList"
 *     android:layout_width="match_parent"
 *     android:layout_height="match_parent"
 *     app:cometchatConversationsStyle="@style/CometChatConversationsStyle" />
 * ```
 *
 * Usage in Kotlin:
 * ```kotlin
 * val conversationList = CometChatConversations(context)
 * conversationList.setOnItemClick { conversation ->
 *     // Handle click
 * }
 * ```
 */
public class CometChatConversations @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = R.attr.cometchatConversationsStyle
    // ENG-39309: theme the view's context so ?attr/cometchat* resolves even when the host app's
    // theme does not derive from CometChatTheme.DayNight (otherwise inflate crashes).
) : MaterialCardView(cometchatThemedContext(context), attrs, defStyleAttr), CometChatDirectedView {

    public companion object {
        private val TAG = CometChatConversations::class.java.simpleName
    }

    // View Binding
    private val binding: CometchatConversationsListViewBinding

    // Layout direction (ENG-41326): own setting + the global captured at creation
    private val cometChatLayoutDirectionDelegate = CometChatLayoutDirectionDelegate(this, attrs, defStyleAttr)

    // ViewModel (shared from chatuikit-core)
    // Can be externally provided via setViewModel() or internally created
    private var viewModel: CometChatConversationsViewModel? = null
    
    // Flag to track if ViewModel was externally provided
    private var isExternalViewModel: Boolean = false

    // Adapter
    private val conversationsAdapter: ConversationsAdapter

    // Lifecycle owner for observing flows
    private var lifecycleOwner: LifecycleOwner? = null

    // Coroutine scope for collecting flows
    private var viewScope: CoroutineScope? = null

    // Offline notices (ENG-41088): shown as a toast unless hidden
    private var hideOfflineNotices: Boolean = false
    private var offlineNoticesJob: Job? = null

    // Selection state
    private val selectedConversations = HashMap<Conversation, Boolean>()
    private var isFurtherSelectionEnabled = true

    // Callbacks
    private var onItemClick: ((Conversation) -> Unit)? = null
    private var onItemLongClick: ((Conversation) -> Unit)? = null
    private var onError: ((CometChatException) -> Unit)? = null
    private var onLoad: ((List<Conversation>) -> Unit)? = null
    private var onEmpty: (() -> Unit)? = null
    private var onBackPress: (() -> Unit)? = null
    private var onSearchClick: (() -> Unit)? = null
    private var onSelection: ((List<Conversation>) -> Unit)? = null

    // Configuration
    private var selectionMode: UIKitConstants.SelectionMode = UIKitConstants.SelectionMode.NONE
    private var disableSoundForMessages: Boolean = false
    @RawRes private var customSoundForMessage: Int = 0

    // Custom views using ViewHolderListener pattern (matching chatuikit)
    private var itemViewListener: ConversationsViewHolderListener? = null
    private var leadingViewListener: ConversationsViewHolderListener? = null
    private var titleViewListener: ConversationsViewHolderListener? = null
    private var subtitleViewListener: ConversationsViewHolderListener? = null
    private var trailingViewListener: ConversationsViewHolderListener? = null

    // Custom state views
    private var customEmptyView: View? = null
    private var customErrorView: View? = null
    private var customLoadingView: View? = null

    // Menu options
    private var options: ((Context, Conversation) -> List<CometChatPopupMenu.MenuItem>)? = null
    private var addOptions: ((Context, Conversation) -> List<CometChatPopupMenu.MenuItem>)? = null

    // Text formatters
    private val textFormatters: MutableList<CometChatTextFormatter> = mutableListOf()
    private var cometchatMentionsFormatter: CometChatMentionsFormatter? = null

    // Popup menu
    private val popupMenu: CometChatPopupMenu

    // Sound manager
    private val soundManager: CometChatSoundManager

    // Delete dialog
    private var deleteAlertDialog: CometChatConfirmDialog? = null


    // Visibility controls
    private var toolbarVisibility = VISIBLE
    private var backIconVisibility = GONE
    private var searchBoxVisibility = VISIBLE
    private var deleteConversationOptionVisibility = VISIBLE
    private var pinConversationOptionVisibility = VISIBLE
    private var userStatusVisibility = VISIBLE
    private var groupTypeVisibility = VISIBLE
    private var receiptsVisibility = VISIBLE
    private var separatorVisibility = VISIBLE
    private var errorStateVisibility = VISIBLE
    private var loadingStateVisibility = VISIBLE
    private var emptyStateVisibility = VISIBLE

    // Single style object - replaces individual style properties
    private var style: CometChatConversationsStyle = CometChatConversationsStyle()
    
    // Stored style resource ID for refreshStyle
    @StyleRes private var currentStyleResId: Int = 0

    init {
        // Inflate layout
        // Use the (themed) view context — ENG-39309 — so the layout's ?attr/cometchat* resolve.
        binding = CometchatConversationsListViewBinding.inflate(
            LayoutInflater.from(getContext()), this, true
        )

        // Reset the card view to default values
        Utils.initMaterialCard(this)

        // Initialize components
        soundManager = CometChatSoundManager(context)
        popupMenu = CometChatPopupMenu(context, 0)

        // Initialize adapter
        conversationsAdapter = ConversationsAdapter()

        // Setup RecyclerView
        setupRecyclerView()

        // Setup default text formatters
        getDefaultMentionsFormatter()

        // Apply XML attributes
        applyStyleAttributes(attrs, defStyleAttr)

        // Setup click listeners
        setupClickListeners()

        // Initialize ViewModel
        initViewModel()
    }


    /**
     * Sets up the RecyclerView with adapter and scroll listener.
     */
    private fun setupRecyclerView() {
        val layoutManager = LinearLayoutManager(context)
        binding.recyclerviewConversationsList.layoutManager = layoutManager
        binding.recyclerviewConversationsList.adapter = conversationsAdapter
        setSeparatorVisibility(GONE)
        // Disable change animations for smoother updates
        val animator = binding.recyclerviewConversationsList.itemAnimator
        if (animator is SimpleItemAnimator) {
            animator.supportsChangeAnimations = false
        }

        // Add scroll listener for pagination
        binding.recyclerviewConversationsList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                if (!recyclerView.canScrollVertically(1)) {
                    viewModel?.fetchConversations()
                }
            }
        })
    }

    /**
     * Gets the default mentions formatter.
     */
    private fun getDefaultMentionsFormatter() {
        // Create mentions formatter directly instead of using data source
        cometchatMentionsFormatter = CometChatMentionsFormatter(context)
        cometchatMentionsFormatter?.let { textFormatters.add(it) }
        processFormatters()
    }

    /**
     * Processes and applies text formatters to the adapter.
     */
    private fun processFormatters() {
        conversationsAdapter.setTextFormatters(textFormatters)
    }

    /**
     * Applies style attributes from XML.
     * Uses CometChatConversationsStyle.fromTypedArray() for centralized attribute extraction.
     */
    private fun applyStyleAttributes(attrs: AttributeSet?, defStyleAttr: Int) {
        // First, obtain attributes to check if an explicit style is set
        var typedArray = context.theme.obtainStyledAttributes(
            attrs, R.styleable.CometChatConversations, defStyleAttr, 0
        )
        val styleResId = typedArray.getResourceId(
            R.styleable.CometChatConversations_cometchatConversationsStyle, 0
        )
        typedArray.recycle()
        
        // Store the style resource ID for refreshStyle
        currentStyleResId = styleResId
        
        // Obtain final TypedArray with style resolution
        typedArray = if (styleResId != 0) {
            context.theme.obtainStyledAttributes(
                attrs, R.styleable.CometChatConversations, defStyleAttr, styleResId
            )
        } else {
            context.theme.obtainStyledAttributes(
                attrs, R.styleable.CometChatConversations, defStyleAttr, 0
            )
        }
        
        // Use fromTypedArray for centralized attribute extraction (handles recycling internally)
        style = CometChatConversationsStyle.fromTypedArray(context, typedArray)
        
        // Apply styles to views
        applyStyle()
    }

    /**
     * Applies the style object to all views.
     */
    private fun applyStyle() {
        // Container
        setCardBackgroundColor(style.backgroundColor)
        if (style.strokeWidth > 0) {
            setStrokeWidth(style.strokeWidth)
            setStrokeColor(style.strokeColor)
        }
        if (style.cornerRadius > 0) {
            setCornerRadiusCompat(style.cornerRadius.toFloat())
        }
        // Parent layout
        binding.parentLayout.setBackgroundColor(style.backgroundColor)

        // Toolbar styling using CometChatToolbar
        binding.toolbar.setBackgroundColor(style.backgroundColor)
        
        // Apply text appearance after setStyle to ensure it takes effect
        if (style.titleTextAppearance != 0) {
            binding.toolbar.setTitleTextAppearance(style.titleTextAppearance)
        }
        // Apply text color after text appearance (text appearance may override color)
        if (style.titleTextColor != 0) {
            binding.toolbar.setTitleTextColor(style.titleTextColor)
        }
        
        // Apply back icon properties
        style.backIcon?.let { binding.toolbar.setBackIcon(it) }
        if (style.backIconTint != 0) {
            binding.toolbar.setBackIconTint(style.backIconTint)
        }
        
        // IMPORTANT: Set back icon visibility LAST to ensure it's not overridden
        binding.toolbar.setBackIconVisibility(backIconVisibility)
        
        // Apply selection icons
        style.discardSelectionIcon?.let { binding.toolbar.setDiscardIcon(it) }
        style.submitSelectionIcon?.let { binding.toolbar.setSubmitIcon(it) }
        if (style.discardSelectionIconTint != 0) {
            binding.toolbar.setDiscardIconTint(style.discardSelectionIconTint)
        }
        if (style.submitSelectionIconTint != 0) {
            binding.toolbar.setSubmitIconTint(style.submitSelectionIconTint)
        }
        
        // Selection count styling - matches Java: uses item title styling
        if (style.itemStyle.titleTextAppearance != 0) {
            binding.toolbar.setSelectionCountTextAppearance(style.itemStyle.titleTextAppearance)
        }
        if (style.itemStyle.titleTextColor != 0) {
            binding.toolbar.setSelectionCountTextColor(style.itemStyle.titleTextColor)
        }

        // Search box styling
        if (style.searchBackgroundColor != 0) {
            binding.searchBox.setCardBackgroundColor(style.searchBackgroundColor)
        }
        if (style.searchTextColor != 0) {
            binding.searchBox.setSearchInputTextColor(style.searchTextColor)
        }
        if (style.searchTextAppearance != 0) {
            binding.searchBox.setSearchInputTextAppearance(style.searchTextAppearance)
        }
        if (style.searchPlaceholderColor != 0) {
            binding.searchBox.setSearchInputPlaceHolderTextColor(style.searchPlaceholderColor)
        }
        if (style.searchPlaceholderTextAppearance != 0) {
            binding.searchBox.setSearchInputPlaceHolderTextAppearance(style.searchPlaceholderTextAppearance)
        }
        style.searchStartIcon?.let { binding.searchBox.setSearchInputStartIcon(it) }
        if (style.searchStartIconTint != 0) {
            binding.searchBox.setSearchInputStartIconTint(style.searchStartIconTint)
        }
        style.searchEndIcon?.let { binding.searchBox.setSearchInputEndIcon(it) }
        if (style.searchEndIconTint != 0) {
            binding.searchBox.setSearchInputEndIconTint(style.searchEndIconTint)
        }
        if (style.searchCornerRadius > 0) {
            binding.searchBox.setCornerRadiusCompat(style.searchCornerRadius.toFloat())
        }
        if (style.searchStrokeWidth > 0) {
            binding.searchBox.strokeWidth = style.searchStrokeWidth
            binding.searchBox.strokeColor = style.searchStrokeColor
        }

        // Empty state
        if (style.emptyStateTitleTextColor != 0) {
            binding.tvEmptyConversationsTitle.setTextColor(style.emptyStateTitleTextColor)
        }
        if (style.emptyStateSubtitleTextColor != 0) {
            binding.tvEmptyConversationsSubtitle.setTextColor(style.emptyStateSubtitleTextColor)
        }
        if (style.emptyStateTitleTextAppearance != 0) {
            binding.tvEmptyConversationsTitle.setTextAppearance(style.emptyStateTitleTextAppearance)
        }
        if (style.emptyStateSubtitleTextAppearance != 0) {
            binding.tvEmptyConversationsSubtitle.setTextAppearance(style.emptyStateSubtitleTextAppearance)
        }

        // Error state
        if (style.errorStateTitleTextColor != 0) {
            binding.tvErrorTitle.setTextColor(style.errorStateTitleTextColor)
        }
        if (style.errorStateSubtitleTextColor != 0) {
            binding.tvErrorSubtitle.setTextColor(style.errorStateSubtitleTextColor)
        }
        if (style.errorStateTitleTextAppearance != 0) {
            binding.tvErrorTitle.setTextAppearance(style.errorStateTitleTextAppearance)
        }
        if (style.errorStateSubtitleTextAppearance != 0) {
            binding.tvErrorSubtitle.setTextAppearance(style.errorStateSubtitleTextAppearance)
        }

        // Update adapter item style
        updateAdapterItemStyle()
        
        // Apply mentions style to formatter
        applyMentionsStyle()
    }
    
    /**
     * Applies the mentions style to the mentions formatter.
     * This ensures the background color and text color are properly applied.
     */
    private fun applyMentionsStyle() {
        if (style.mentionsStyleResId != 0) {
            cometchatMentionsFormatter?.setConversationsMentionTextStyle(context, style.mentionsStyleResId)
        }
    }

    /**
     * Updates the adapter's item style.
     */
    private fun updateAdapterItemStyle() {
        conversationsAdapter.setItemStyle(style.itemStyle)
    }

    /**
     * Sets up click listeners for UI elements.
     */
    private fun setupClickListeners() {
        // Adapter item click
        conversationsAdapter.setOnItemClick { view, position, conversation ->
            if (onItemClick != null) {
                onItemClick?.invoke(conversation)
            } else {
                if (selectionMode != UIKitConstants.SelectionMode.NONE) {
                    selectConversation(conversation, selectionMode)
                }
            }
        }

        // Adapter item long click
        conversationsAdapter.setOnLongClick { view, position, conversation ->
            if (onItemLongClick != null) {
                onItemLongClick?.invoke(conversation)
            } else {
                preparePopupMenu(view, conversation)
            }
        }

        // Toolbar callbacks using CometChatToolbar
        binding.toolbar.setOnBackPress {
            onBackPress?.invoke()
        }
        
        binding.toolbar.setOnDiscardSelection {
            clearSelection()
        }
        
        binding.toolbar.setOnSubmitSelection {
            onSelection?.invoke(getSelectedConversations())
        }

        // Retry button
        binding.btnRetry.setOnClickListener {
            viewModel?.fetchConversations()
        }

        // Search box
        binding.searchBox.setOnSearchClick {
            onSearchClick?.invoke()
        }
        binding.searchBox.binding.etSearch.isFocusable = false
    }

    /**
     * Initializes the ViewModel and sets up observers.
     * Only creates an internal ViewModel if one was not externally provided.
     */
    private fun initViewModel() {
        lifecycleOwner = Utils.getLifecycleOwner(context)
        if (lifecycleOwner == null) return

        // Only create internal ViewModel if not externally provided
        if (!isExternalViewModel && viewModel == null) {
            // Create ViewModel using factory from chatuikit-core
            val factory = CometChatConversationsViewModelFactory()
            viewModel = ViewModelProvider(
                lifecycleOwner as ViewModelStoreOwner,
                factory
            )[CometChatConversationsViewModel::class.java]
        }

        // Initialize sound manager if ViewModel exists
        viewModel?.initSoundManager(context)

        // Set up observers
        observeViewModel()
    }
    
    /**
     * Sets up observers for the ViewModel's StateFlows and SharedFlows.
     * This method can be called to re-observe when the ViewModel changes.
     */
    private fun observeViewModel() {
        val vm = viewModel ?: return
        
        // Cancel any existing scope and create a new one
        viewScope?.cancel()

        // Create coroutine scope for collecting flows
        viewScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

        // ENG-41551 A: a connection flip re-binds the rows, so presence is re-read.
        viewScope?.rebindOnPresenceChange { rebindAllRows(conversationsAdapter) }

        // Observe conversations
        viewScope?.launch {
            vm.conversations.collectLatest { conversations ->
                conversationsAdapter.setList(conversations)
                onLoad?.invoke(conversations)
            }
        }

        // D84 rule 5: a read failed online while rows stay on screen; onError still fires.
        viewScope?.launch {
            vm.rowsKeptError.collect { onError?.invoke(it) }
        }

        // Observe UI state
        viewScope?.launch {
            vm.uiState.collectLatest { state ->
                handleStateChange(state)
            }
        }

        // Observe typing indicators
        viewScope?.launch {
            vm.typingIndicators.collectLatest { typingMap ->
                // Pass the typing indicators map directly to the adapter
                // The adapter will match indicators to conversations using the correct logic
                conversationsAdapter.setTypingIndicatorsFromViewModel(typingMap)
            }
        }

        // Observe selected conversations
        viewScope?.launch {
            vm.selectedConversations.collectLatest { selected ->
                val selectionMap = HashMap<Conversation, Boolean>()
                selected.forEach { selectionMap[it] = true }
                conversationsAdapter.selectConversation(selectionMap)
            }
        }

        // Observe delete state
        viewScope?.launch {
            vm.deleteState.collectLatest { state ->
                handleDeleteState(state)
            }
        }

        // Observe play sound event
        viewScope?.launch {
            vm.playSoundEvent.collectLatest { shouldPlay ->
                if (shouldPlay) playSound()
            }
        }

        // Observe scroll to top event
        viewScope?.launch {
            vm.scrollToTopEvent.collectLatest {
                scrollToTop()
            }
        }

        observeOfflineNotices()
    }

    /**
     * Renders the ViewModel's offline notices as a kit snackbar in the list's direction (ENG-41088). Not collected while
     * [hideOfflineNotices] is set, so a hidden list never takes a notice another list would show.
     */
    private fun observeOfflineNotices() {
        offlineNoticesJob?.cancel()
        offlineNoticesJob = null
        val vm = viewModel ?: return
        if (hideOfflineNotices) return
        offlineNoticesJob = viewScope?.launch {
            vm.offlineNotices.collect { notice ->
                showKitSnackbar(offlineNoticeText(context, notice))
            }
        }
    }


    private fun handleStateChange(state: UIState) {
        hideAllStates()

        when (state) {
            is UIState.Loading -> handleLoadingState()
            is UIState.Content -> handleContentState()
            is UIState.Empty -> handleEmptyState()
            is UIState.Error -> handleErrorState(state.exception)
        }
    }

    /**
     * Hides all state views.
     */
    private fun hideAllStates() {
        binding.recyclerviewConversationsList.visibility = GONE
        binding.emptyStateView.visibility = GONE
        binding.errorStateView.visibility = GONE
        binding.shimmerParentLayout.visibility = GONE
        binding.customLayout.visibility = GONE
    }

    /**
     * Handles loading state.
     */
    private fun handleLoadingState() {
        if (loadingStateVisibility == VISIBLE) {
            if (customLoadingView != null) {
                binding.customLayout.removeAllViews()
                binding.customLayout.addView(customLoadingView)
                binding.customLayout.visibility = VISIBLE
            } else {
                // Show shimmer
                binding.shimmerParentLayout.visibility = VISIBLE
                setupShimmer()
            }
        }
        // Announce loading state for accessibility
        announceForAccessibility(context.getString(R.string.cometchat_loading_conversations))
    }

    /**
     * Sets up shimmer loading effect.
     */
    private fun setupShimmer() {
        val shimmerAdapter = CometChatShimmerAdapter(30, R.layout.shimmer_list_base)
        binding.shimmerRecyclerview.adapter = shimmerAdapter
        binding.shimmerEffectFrame.setShimmer(CometChatShimmerUtils.getCometChatShimmerConfig(context))
        binding.shimmerEffectFrame.startShimmer()
    }

    /**
     * Handles content state.
     */
    private fun handleContentState() {
        binding.shimmerEffectFrame.stopShimmer()
        binding.recyclerviewConversationsList.visibility = VISIBLE
    }

    /**
     * Handles empty state.
     */
    private fun handleEmptyState() {
        binding.shimmerEffectFrame.stopShimmer()
        // D84 rule 7: an offline `searchKeyword` list reads "Connect to search".
        if (viewModel?.connectToSearch?.value == true) {
            applyConnectNotice(
                com.cometchat.uikit.core.R.string.cometchat_connect_to_search,
                com.cometchat.uikit.core.R.string.cometchat_connect_to_search_subtitle
            )
        } else {
            applyConnectNotice(null)
        }
        if (emptyStateVisibility == VISIBLE) {
            if (customEmptyView != null) {
                binding.customLayout.removeAllViews()
                binding.customLayout.addView(customEmptyView)
                binding.customLayout.visibility = VISIBLE
            } else {
                binding.emptyStateView.visibility = VISIBLE
            }
        }
        // Announce empty state for accessibility
        announceForAccessibility(context.getString(R.string.cometchat_no_conversations))
        onEmpty?.invoke()
    }

    // Offline: the empty state's title/subtitle before a connect notice replaced them; null while
    // no notice is shown.
    private var defaultEmptyTitle: CharSequence? = null
    private var defaultEmptySubtitle: CharSequence? = null
    private var defaultEmptySubtitleVisibility: Int = VISIBLE

    /**
     * Swaps the default empty state's text to [titleRes] for the offline states (D84): "Connect to
     * search" for an offline `searchKeyword` list, "Connect to load chats" for the list offline with
     * nothing on screen. `null` puts back what a notice replaced; with no notice shown (always,
     * offline off) it touches nothing. A custom view is left alone.
     * [subtitleRes], when given, replaces the subtitle and shows it: "Connect to search" carries
     * "Search needs an internet connection." (D84). Without it the subtitle is hidden.
     */
    private fun applyConnectNotice(titleRes: Int?, subtitleRes: Int? = null) {
        val title = binding.tvEmptyConversationsTitle
        val subtitle = binding.tvEmptyConversationsSubtitle
        if (titleRes != null) {
            if (defaultEmptyTitle == null) {
                defaultEmptyTitle = title.text
                defaultEmptySubtitle = subtitle.text
                defaultEmptySubtitleVisibility = subtitle.visibility
            }
            title.text = context.getString(titleRes)
            if (subtitleRes != null) {
                subtitle.text = context.getString(subtitleRes)
                subtitle.visibility = VISIBLE
            } else {
                subtitle.visibility = GONE
            }
        } else {
            val shownTitle = defaultEmptyTitle ?: return
            title.text = shownTitle
            subtitle.text = defaultEmptySubtitle
            subtitle.visibility = defaultEmptySubtitleVisibility
            defaultEmptyTitle = null
            defaultEmptySubtitle = null
        }
    }

    /**
     * Handles error state.
     */
    private fun handleErrorState(exception: CometChatException? = null) {
        binding.shimmerEffectFrame.stopShimmer()
        if (errorStateVisibility == VISIBLE) {
            if (customErrorView != null) {
                binding.customLayout.removeAllViews()
                binding.customLayout.addView(customErrorView)
                binding.customLayout.visibility = VISIBLE
            } else if (viewModel?.connectToLoad?.value == true) {
                // D84 rule 3: offline with nothing on screen: the kit's offline state, no Retry.
                applyConnectNotice(com.cometchat.uikit.core.R.string.cometchat_connect_to_load_chats)
                binding.emptyStateView.visibility = VISIBLE
            } else {
                binding.errorStateView.visibility = VISIBLE
            }
        }
        // Announce error state for accessibility
        announceForAccessibility(context.getString(R.string.cometchat_error_loading_conversations))
        exception?.let { onError?.invoke(it) }
    }

    /**
     * Handles delete state changes.
     */
    private fun handleDeleteState(state: DeleteState) {
        when (state) {
            is DeleteState.Success -> {
                deleteAlertDialog?.dismiss()
            }
            is DeleteState.Failure -> {
                deleteAlertDialog?.dismiss()
                showKitSnackbar(context.getString(R.string.cometchat_conversation_delete_error))
            }
            is DeleteState.InProgress -> {
                deleteAlertDialog?.showPositiveButtonProgress(true)
            }
            is DeleteState.Idle -> {
                // Do nothing
            }
        }
    }

    /**
     * Prepares and shows the popup menu for a conversation.
     */
    private fun preparePopupMenu(view: View, conversation: Conversation) {
        val menuItems = mutableListOf<CometChatPopupMenu.MenuItem>()

        if (options != null) {
            menuItems.addAll(options!!.invoke(context, conversation))
        } else {
            // Pin / Unpin conversation (toggles on the conversation's current pin state), gated by
            // the SDK feature flag. Backend RBAC is not applied to conversation pin.
            // System-pinned conversations (pinned via the REST API, pinnedBy = "app_system") are not
            // user-controllable, so neither pin nor unpin is offered for them.
            if (pinConversationOptionVisibility == VISIBLE &&
                com.cometchat.uikit.core.CometChatUIKit.isPinConversationEnabled() &&
                !conversation.isSystemPinned
            ) {
                val isPinned = conversation.isPinned
                menuItems.add(
                    CometChatPopupMenu.MenuItem(
                        if (isPinned) UIKitConstants.ConversationOption.UNPIN else UIKitConstants.ConversationOption.PIN,
                        context.getString(if (isPinned) R.string.cometchat_unpin_conversation else R.string.cometchat_pin_conversation),
                        ResourcesCompat.getDrawable(
                            resources,
                            if (isPinned) com.cometchat.uikit.core.R.drawable.cometchat_ic_pin_off else com.cometchat.uikit.core.R.drawable.cometchat_ic_pin,
                            null
                        ),
                        null,
                        // Neutral styling (0 = popup default) — pin is not a destructive action, so it
                        // must NOT inherit the delete option's red tint/text color.
                        0,
                        0,
                        0,
                        0,
                        null
                    )
                )
            }

            // Add default delete option
            if (deleteConversationOptionVisibility == VISIBLE) {
                menuItems.add(
                    CometChatPopupMenu.MenuItem(
                        UIKitConstants.ConversationOption.DELETE,
                        context.getString(R.string.cometchat_delete),
                        style.deleteOptionIcon ?: ResourcesCompat.getDrawable(
                            resources, R.drawable.cometchat_ic_delete, null
                        ),
                        null,
                        style.deleteOptionIconTint,
                        0,
                        style.deleteOptionTextColor,
                        style.deleteOptionTextAppearance,
                        null
                    )
                )
            }

            // Add additional options
            addOptions?.let { menuItems.addAll(it.invoke(context, conversation)) }
        }

        popupMenu.setMenuItems(menuItems)
        popupMenu.setOnMenuItemClickListener { id, name ->
            for (item in menuItems) {
                if (id.equals(item.id, ignoreCase = true)) {
                    if (item.onClick != null) {
                        item.onClick.invoke()
                    } else {
                        handleDefaultMenuClick(item, conversation)
                    }
                    break
                }
            }
            popupMenu.dismiss()
        }

        popupMenu.show(view)
    }

    /**
     * Handles default menu item clicks.
     */
    private fun handleDefaultMenuClick(item: CometChatPopupMenu.MenuItem, conversation: Conversation) {
        when {
            item.id.equals(UIKitConstants.ConversationOption.DELETE, ignoreCase = true) -> {
                showDeleteConfirmationDialog(conversation)
            }
            item.id.equals(UIKitConstants.ConversationOption.PIN, ignoreCase = true) -> {
                // Pinning is immediate — no confirmation dialog. (Unpin still confirms below.)
                viewModel?.pinConversation(
                    conversation,
                    onSuccess = {
                        showKitSnackbar(context.getString(R.string.cometchat_conversation_pinned))
                    },
                    onError = { e ->
                        showKitSnackbar(conversationPinErrorMessage(e))
                    }
                )
            }
            item.id.equals(UIKitConstants.ConversationOption.UNPIN, ignoreCase = true) -> {
                showUnpinConfirmationDialog(conversation)
            }
        }
    }

    /** Controls whether the pin/unpin conversation option appears in the long-press menu. */
    public fun setPinConversationOptionVisibility(visibility: Int) {
        pinConversationOptionVisibility = visibility
    }

    /**
     * Shows the unpin confirmation dialog — the same dialog component as delete, but
     * non-destructive: primary (purple) positive button, no icon. Only unpin confirms; pinning is
     * immediate (see [handleDefaultMenuClick]).
     */
    /**
     * User-facing message for a failed conversation PIN. When the pinned-conversation limit is hit,
     * shows the cap (read from errorParams, never hard-coded); otherwise a generic error.
     */
    private fun conversationPinErrorMessage(e: com.cometchat.chat.exceptions.CometChatException?): String {
        val limit = (e?.errorParams?.get("limit") as? Number)?.toInt()
        return if (limit != null) {
            context.localizedString(R.string.cometchat_pin_conversation_limit_reached, limit)
        } else {
            context.getString(R.string.cometchat_something_went_wrong)
        }
    }

    private fun showUnpinConfirmationDialog(conversation: Conversation) {
        val dialog = com.cometchat.uikit.kotlin.presentation.shared.dialog.CometChatConfirmDialog(
            context, R.style.CometChatConfirmDialogStyle
        )
        dialog.apply {
            hideDialogIcon(true)
            setTitleText(context.getString(R.string.cometchat_unpin_conversation_confirm_title))
            setSubtitleText(context.getString(R.string.cometchat_unpin_conversation_confirm_body))
            setPositiveButtonText(context.getString(R.string.cometchat_unpin))
            setNegativeButtonText(context.getString(R.string.cometchat_cancel))
            setOnPositiveButtonClick {
                dismiss()
                viewModel?.unpinConversation(conversation) {
                    showKitSnackbar(context.getString(R.string.cometchat_conversation_unpinned))
                }
            }
            setOnNegativeButtonClick { dismiss() }
            setConfirmDialogElevation(0)
            setCancelable(false)
            show()
            // Override the destructive error-red positive button (reset by applyDefaultValues during
            // show()) with the primary/purple color — must be after show().
            setPositiveButtonBackgroundColor(com.cometchat.uikit.kotlin.theme.CometChatTheme.getPrimaryColor(context))
        }
    }

    /**
     * Shows delete confirmation dialog.
     */
    private fun showDeleteConfirmationDialog(conversation: Conversation) {
        deleteAlertDialog = CometChatConfirmDialog(context, R.style.CometChatConfirmDialogStyle)
        deleteAlertDialog?.apply {
            copyLayoutDirectionFrom(this@CometChatConversations)
            setConfirmDialogIcon(
                ResourcesCompat.getDrawable(resources, R.drawable.cometchat_ic_delete, null)
            )
            setTitleText(context.getString(R.string.cometchat_conversation_delete_message_title))
            setSubtitleText(context.getString(R.string.cometchat_conversation_delete_message_subtitle))
            setPositiveButtonText(context.getString(R.string.cometchat_delete))
            setNegativeButtonText(context.getString(R.string.cometchat_cancel))
            setOnPositiveButtonClick {
                viewModel?.deleteConversation(conversation)
            }
            setOnNegativeButtonClick { dismiss() }
            setConfirmDialogElevation(0)
            setCancelable(false)
            show()
        }
    }

    /**
     * Plays notification sound.
     */
    private fun playSound() {
        if (!disableSoundForMessages) {
            soundManager.play(Sound.INCOMING_MESSAGE_FROM_OTHER, customSoundForMessage)
        }
    }

    /**
     * Scrolls to the top of the list only if the user is near the top (first 3 items visible).
     * This prevents disruptive scrolling when the user is browsing older conversations.
     */
    private fun scrollToTop() {
        val layoutManager = binding.recyclerviewConversationsList.layoutManager as? LinearLayoutManager
        val firstVisiblePosition = layoutManager?.findFirstVisibleItemPosition() ?: 0
        
        // Only scroll to top if the first 3 items are visible
        if (firstVisiblePosition < 3) {
            binding.recyclerviewConversationsList.scrollToPosition(0)
        }
    }


    // ==================== Public API Methods ====================

    /**
     * Sets the item click callback.
     */
    public fun setOnItemClick(callback: (Conversation) -> Unit) {
        onItemClick = callback
    }

    /**
     * Sets the item long click callback.
     */
    public fun setOnItemLongClick(callback: (Conversation) -> Unit) {
        onItemLongClick = callback
    }

    /**
     * Sets the error callback.
     */
    public fun setOnError(callback: (CometChatException) -> Unit) {
        onError = callback
    }

    /**
     * Sets the load callback.
     */
    public fun setOnLoad(callback: (List<Conversation>) -> Unit) {
        onLoad = callback
    }

    /**
     * Sets the empty callback.
     */
    public fun setOnEmpty(callback: () -> Unit) {
        onEmpty = callback
    }

    /**
     * Sets the back press callback.
     */
    public fun setOnBackPress(callback: () -> Unit) {
        onBackPress = callback
    }

    /**
     * Sets the search click callback.
     */
    public fun setOnSearchClick(callback: () -> Unit) {
        onSearchClick = callback
    }

    /**
     * Sets the selection callback.
     */
    public fun setOnSelection(callback: (List<Conversation>) -> Unit) {
        onSelection = callback
    }

    /**
     * Sets an external ViewModel instance to be used by this component.
     *
     * This allows developers to:
     * - Share a ViewModel instance across multiple components
     * - Pre-configure the ViewModel before passing it to the component
     * - Have more control over the ViewModel lifecycle
     *
     * If called before the component is attached to a window, the external
     * ViewModel will be used from the start. If called after initialization,
     * the component will switch to using the provided ViewModel and re-observe
     * all StateFlows.
     *
     * @param viewModel The external ViewModel instance, or null to reset to
     *                  internal ViewModel creation
     *
     * Usage:
     * ```kotlin
     * // Create and configure ViewModel externally
     * val factory = CometChatConversationsViewModelFactory(
     *     conversationsRequestBuilder = ConversationsRequest.ConversationsRequestBuilder()
     *         .setLimit(30)
     *         .build()
     * )
     * val viewModel = ViewModelProvider(viewModelStoreOwner, factory)
     *     .get(CometChatConversationsViewModel::class.java)
     *
     * // Inject into component
     * conversationList.setViewModel(viewModel)
     * ```
     */
    public fun setViewModel(viewModel: CometChatConversationsViewModel?) {
        val previousViewModel = this.viewModel
        this.viewModel = viewModel
        this.isExternalViewModel = viewModel != null
        
        // If we already have a lifecycle owner (component is initialized), handle the change
        if (lifecycleOwner != null) {
            if (viewModel != null) {
                // Initialize sound manager for the new ViewModel
                viewModel.initSoundManager(context)
                // Re-observe with new ViewModel
                observeViewModel()
            } else {
                // Reset to internal ViewModel creation
                isExternalViewModel = false
                initViewModel()
            }
        }
    }

    /**
     * Returns the current ViewModel instance being used by this component.
     *
     * @return The ViewModel instance, or null if not yet initialized
     */
    public fun getViewModel(): CometChatConversationsViewModel? = viewModel

    /**
     * Sets the selection mode.
     * 
     * This method configures the selection UI based on the mode:
     * - SINGLE/MULTIPLE: Clears existing selections, enables selection on adapter,
     *   shows discard icon and selection count in toolbar
     * - NONE: Disables selection on adapter, hides all selection UI elements
     * 
     * Matches the Java chatuikit implementation behavior.
     */
    public fun setSelectionMode(mode: UIKitConstants.SelectionMode) {
        // Clear existing selections (matches Java implementation)
        selectedConversations.clear()
        conversationsAdapter.selectConversation(selectedConversations)
        
        // Store the mode
        selectionMode = mode
        
        // Configure UI based on mode
        when (mode) {
            UIKitConstants.SelectionMode.SINGLE,
            UIKitConstants.SelectionMode.MULTIPLE -> {
                isFurtherSelectionEnabled = true
                conversationsAdapter.setSelectionEnabled(true)
                binding.toolbar.setSelectionMode(true)
                binding.toolbar.setSelectionCount(0)
            }
            UIKitConstants.SelectionMode.NONE -> {
                isFurtherSelectionEnabled = false
                conversationsAdapter.setSelectionEnabled(false)
                binding.toolbar.setSelectionMode(false)
            }
        }
    }

    /**
     * Selects a conversation based on the selection mode.
     */
    public fun selectConversation(conversation: Conversation, mode: UIKitConstants.SelectionMode?) {
        if (mode == null) return

        selectionMode = mode
        when (mode) {
            UIKitConstants.SelectionMode.SINGLE -> {
                selectedConversations.clear()
                selectedConversations[conversation] = true
                binding.toolbar.setSelectionMode(true)
                binding.toolbar.setSelectionCount(1)
                conversationsAdapter.selectConversation(selectedConversations)
            }
            UIKitConstants.SelectionMode.MULTIPLE -> {
                if (selectedConversations.containsKey(conversation)) {
                    selectedConversations.remove(conversation)
                } else if (isFurtherSelectionEnabled) {
                    selectedConversations[conversation] = true
                }

                if (selectedConversations.isEmpty()) {
                    binding.toolbar.setSelectionMode(false)
                } else {
                    binding.toolbar.setSelectionMode(true)
                    binding.toolbar.setSelectionCount(selectedConversations.size)
                }
                conversationsAdapter.selectConversation(selectedConversations)
            }
            UIKitConstants.SelectionMode.NONE -> {
                // Do nothing
            }
        }
    }

    /**
     * Gets the list of selected conversations.
     */
    public fun getSelectedConversations(): List<Conversation> {
        return selectedConversations.keys.toList()
    }

    /**
     * Clears the current selection.
     */
    public fun clearSelection() {
        selectedConversations.clear()
        binding.toolbar.setSelectionMode(false)
        binding.toolbar.setSelectionCount(0)
        conversationsAdapter.selectConversation(selectedConversations)
    }

    /**
     * Sets custom item view listener.
     */
    public fun setItemView(listener: ConversationsViewHolderListener?) {
        itemViewListener = listener
        conversationsAdapter.setItemView(listener)
    }

    /**
     * Sets custom leading view listener.
     */
    public fun setLeadingView(listener: ConversationsViewHolderListener?) {
        leadingViewListener = listener
        conversationsAdapter.setLeadingView(listener)
    }

    /**
     * Sets custom title view listener.
     */
    public fun setTitleView(listener: ConversationsViewHolderListener?) {
        titleViewListener = listener
        conversationsAdapter.setTitleView(listener)
    }

    /**
     * Sets custom subtitle view listener.
     */
    public fun setSubtitleView(listener: ConversationsViewHolderListener?) {
        subtitleViewListener = listener
        conversationsAdapter.setSubtitleView(listener)
    }

    /**
     * Sets custom trailing view listener.
     */
    public fun setTrailingView(listener: ConversationsViewHolderListener?) {
        trailingViewListener = listener
        conversationsAdapter.setTrailingView(listener)
    }

    /**
     * Sets custom empty view.
     */
    public fun setEmptyView(view: View?) {
        customEmptyView = view
    }

    /**
     * Sets custom error view.
     */
    public fun setErrorView(view: View?) {
        customErrorView = view
    }

    /**
     * Sets custom loading view.
     */
    public fun setLoadingView(view: View?) {
        customLoadingView = view
    }

    /**
     * Sets menu options callback.
     */
    public fun setOptions(callback: (Context, Conversation) -> List<CometChatPopupMenu.MenuItem>) {
        options = callback
    }

    /**
     * Sets additional menu options callback.
     */
    public fun setAddOptions(callback: (Context, Conversation) -> List<CometChatPopupMenu.MenuItem>) {
        addOptions = callback
    }

    /**
     * Sets text formatters.
     */
    public fun setTextFormatters(formatters: List<CometChatTextFormatter>) {
        textFormatters.clear()
        textFormatters.addAll(formatters)
        processFormatters()
    }

    /**
     * Sets the mentions style for conversation list previews.
     * This applies the style to the internal mentions formatter.
     *
     * @param style The CometChatMentionStyle to apply
     */
    public fun setMentionsStyle(style: CometChatMentionStyle) {
        cometchatMentionsFormatter?.setConversationsMentionStyle(style)
    }

    /**
     * Sets the mentions style from a style resource.
     * This applies the style to the internal mentions formatter.
     *
     * @param styleRes The style resource ID
     */
    public fun setMentionsStyle(@StyleRes styleRes: Int) {
        style = style.copy(mentionsStyleResId = styleRes)
        applyMentionsStyle()
    }

    /**
     * Disables sound for messages.
     */
    public fun setDisableSoundForMessages(disable: Boolean) {
        disableSoundForMessages = disable
    }

    /**
     * Sets custom sound for messages.
     */
    public fun setCustomSoundForMessages(@RawRes soundRes: Int) {
        customSoundForMessage = soundRes
    }

    /**
     * Sets toolbar visibility.
     */
    public fun setToolbarVisibility(visibility: Int) {
        toolbarVisibility = visibility
        binding.toolbar.visibility = visibility
    }

    /**
     * Sets back icon visibility.
     */
    public fun setBackIconVisibility(visibility: Int) {
        backIconVisibility = visibility
        binding.toolbar.setBackIconVisibility(visibility)
    }

    /**
     * Sets search box visibility.
     */
    public fun setSearchBoxVisibility(visibility: Int) {
        searchBoxVisibility = visibility
        binding.searchBoxLayout.visibility = visibility
    }

    /**
     * Sets delete conversation option visibility.
     */
    public fun setDeleteConversationOptionVisibility(visibility: Int) {
        deleteConversationOptionVisibility = visibility
    }

    /**
     * Sets user status visibility.
     */
    public fun setUserStatusVisibility(visibility: Int) {
        userStatusVisibility = visibility
        conversationsAdapter.setHideUserStatus(visibility != VISIBLE)
    }

    /**
     * Sets group type visibility.
     */
    public fun setGroupTypeVisibility(visibility: Int) {
        groupTypeVisibility = visibility
        conversationsAdapter.setHideGroupType(visibility != VISIBLE)
    }

    /**
     * Sets receipts visibility.
     */
    public fun setReceiptsVisibility(visibility: Int) {
        receiptsVisibility = visibility
        conversationsAdapter.setHideReceipts(visibility != VISIBLE)
    }

    /**
     * Sets separator visibility.
     * When visibility is View.GONE, the separator between list items will be hidden.
     */
    public fun setSeparatorVisibility(visibility: Int) {
        separatorVisibility = visibility
        conversationsAdapter.setHideSeparator(visibility != VISIBLE)
    }

    /**
     * Sets toolbar separator visibility.
     * When show is false, the separator line at the bottom of the toolbar will be hidden.
     */
    public fun setToolbarSeparatorVisibility(show: Boolean) {
        binding.toolbar.setShowSeparator(show)
    }

    /**
     * Sets toolbar separator color.
     */
    public fun setToolbarSeparatorColor(@ColorInt color: Int) {
        binding.toolbar.setSeparatorColor(color)
    }

    /**
     * Sets error state visibility.
     */
    public fun setErrorStateVisibility(visibility: Int) {
        errorStateVisibility = visibility
    }

    /**
     * Gets the current error state visibility.
     *
     * @return The error state visibility (View.VISIBLE, View.INVISIBLE, or View.GONE)
     */
    public fun getErrorStateVisibility(): Int = errorStateVisibility

    /**
     * Sets loading state visibility.
     */
    public fun setLoadingStateVisibility(visibility: Int) {
        loadingStateVisibility = visibility
    }

    /**
     * Gets the current loading state visibility.
     *
     * @return The loading state visibility (View.VISIBLE, View.INVISIBLE, or View.GONE)
     */
    public fun getLoadingStateVisibility(): Int = loadingStateVisibility

    /**
     * Sets empty state visibility.
     */
    public fun setEmptyStateVisibility(visibility: Int) {
        emptyStateVisibility = visibility
    }

    /**
     * Gets the current empty state visibility.
     *
     * @return The empty state visibility (View.VISIBLE, View.INVISIBLE, or View.GONE)
     */
    public fun getEmptyStateVisibility(): Int = emptyStateVisibility

    /**
     * Hides or shows the loading state.
     * When hidden, the loading shimmer will not be displayed during initial fetch.
     * 
     * @param hide true to hide the loading state, false to show it
     */
    public fun setHideLoadingState(hide: Boolean) {
        loadingStateVisibility = if (hide) GONE else VISIBLE
    }

    /**
     * Hides or shows the empty state.
     * When hidden, the empty state view will not be displayed when there are no conversations.
     * 
     * @param hide true to hide the empty state, false to show it
     */
    public fun setHideEmptyState(hide: Boolean) {
        emptyStateVisibility = if (hide) GONE else VISIBLE
    }

    /**
     * Hides or shows the one-line offline notices (for example "1 unsent message was removed").
     * Defaults to false (notices are shown).
     *
     * @param hide true to hide offline notices
     */
    public fun setHideOfflineNotices(hide: Boolean) {
        if (hideOfflineNotices == hide) return
        hideOfflineNotices = hide
        if (viewScope != null) observeOfflineNotices()
    }

    /**
     * Hides or shows the error state.
     * When hidden, the error state view will not be displayed when an error occurs.
     * 
     * @param hide true to hide the error state, false to show it
     */
    public fun setHideErrorState(hide: Boolean) {
        errorStateVisibility = if (hide) GONE else VISIBLE
    }

    /**
     * Sets the title text.
     */
    public fun setTitle(title: String) {
        binding.toolbar.setTitle(title)
    }

    /**
     * Sets overflow menu view.
     */
    public fun setOverflowMenu(view: View?) {
        binding.toolbar.clearActionViews()
        if (view != null) {
            binding.toolbar.addActionView(view)
        }
    }

    /**
     * Sets the style programmatically.
     * 
     * @param style The CometChatConversationsStyle to apply
     */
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

    public fun setStyle(style: CometChatConversationsStyle) {
        this.style = style
        applyStyle()
    }
    
    /**
     * Sets the style from a style resource.
     * 
     * @param styleRes The style resource ID
     */
    public fun setStyle(@StyleRes styleRes: Int) {
        if (styleRes != 0) {
            currentStyleResId = styleRes
            val typedArray = context.theme.obtainStyledAttributes(styleRes, R.styleable.CometChatConversations)
            // fromTypedArray handles recycling internally
            style = CometChatConversationsStyle.fromTypedArray(context, typedArray)
            applyStyle()
        }
    }
    
    /**
     * Gets the current style.
     * 
     * @return The current CometChatConversationsStyle
     */
    public fun getStyle(): CometChatConversationsStyle = style

    /**
     * Sets the toolbar style programmatically.
     */
    public fun setToolbarStyle(style: CometChatToolbarStyle) {
        binding.toolbar.setStyle(style)
    }

    // ==================== Toolbar Styling Methods ====================

    /**
     * Gets the title text color.
     */
    public fun getTitleTextColor(): Int = style.titleTextColor

    /**
     * Sets the title text color.
     */
    public fun setTitleTextColor(@ColorInt color: Int) {
        style = style.copy(titleTextColor = color)
        binding.toolbar.setTitleTextColor(color)
    }

    /**
     * Gets the title text appearance.
     */
    public fun getTitleTextAppearance(): Int = style.titleTextAppearance

    /**
     * Sets the title text appearance.
     */
    public fun setTitleTextAppearance(@StyleRes appearance: Int) {
        style = style.copy(titleTextAppearance = appearance)
        if (appearance != 0) {
            binding.toolbar.setTitleTextAppearance(appearance)
        }
    }

    /**
     * Gets the back icon.
     */
    public fun getBackIcon(): Drawable? = style.backIcon

    /**
     * Sets the back icon.
     */
    public fun setBackIcon(icon: Drawable?) {
        style = style.copy(backIcon = icon)
        icon?.let { binding.toolbar.setBackIcon(it) }
    }

    /**
     * Gets the back icon tint.
     */
    public fun getBackIconTint(): Int = style.backIconTint

    /**
     * Sets the back icon tint.
     */
    public fun setBackIconTint(@ColorInt tint: Int) {
        style = style.copy(backIconTint = tint)
        binding.toolbar.setBackIconTint(tint)
    }

    /**
     * Gets the discard selection icon.
     */
    public fun getDiscardSelectionIcon(): Drawable? = style.discardSelectionIcon

    /**
     * Sets the discard selection icon.
     */
    public fun setDiscardSelectionIcon(icon: Drawable?) {
        style = style.copy(discardSelectionIcon = icon)
        icon?.let { binding.toolbar.setDiscardIcon(it) }
    }

    /**
     * Gets the discard selection icon tint.
     */
    public fun getDiscardSelectionIconTint(): Int = style.discardSelectionIconTint

    /**
     * Sets the discard selection icon tint.
     */
    public fun setDiscardSelectionIconTint(@ColorInt tint: Int) {
        style = style.copy(discardSelectionIconTint = tint)
        binding.toolbar.setDiscardIconTint(tint)
    }

    /**
     * Gets the submit selection icon.
     */
    public fun getSubmitSelectionIcon(): Drawable? = style.submitSelectionIcon

    /**
     * Sets the submit selection icon.
     */
    public fun setSubmitSelectionIcon(icon: Drawable?) {
        style = style.copy(submitSelectionIcon = icon)
        icon?.let { binding.toolbar.setSubmitIcon(it) }
    }

    /**
     * Gets the submit selection icon tint.
     */
    public fun getSubmitSelectionIconTint(): Int = style.submitSelectionIconTint

    /**
     * Sets the submit selection icon tint.
     */
    public fun setSubmitSelectionIconTint(@ColorInt tint: Int) {
        style = style.copy(submitSelectionIconTint = tint)
        binding.toolbar.setSubmitIconTint(tint)
    }

    // ==================== Search Box Styling Methods ====================

    /**
     * Gets the background color for the search input.
     */
    public fun getSearchInputBackgroundColor(): Int = style.searchBackgroundColor

    /**
     * Sets the background color for the search input.
     */
    public fun setSearchInputBackgroundColor(@ColorInt color: Int) {
        style = style.copy(searchBackgroundColor = color)
        binding.searchBox.setCardBackgroundColor(color)
    }

    /**
     * Gets the text color for the search input.
     */
    public fun getSearchInputTextColor(): Int = style.searchTextColor

    /**
     * Sets the text color for the search input.
     */
    public fun setSearchInputTextColor(@ColorInt color: Int) {
        style = style.copy(searchTextColor = color)
        binding.searchBox.setSearchInputTextColor(color)
    }

    /**
     * Gets the text appearance for the search input.
     */
    public fun getSearchInputTextAppearance(): Int = style.searchTextAppearance

    /**
     * Sets the text appearance for the search input.
     */
    public fun setSearchInputTextAppearance(@StyleRes appearance: Int) {
        style = style.copy(searchTextAppearance = appearance)
        binding.searchBox.setSearchInputTextAppearance(appearance)
    }

    /**
     * Gets the placeholder text color for the search input.
     */
    public fun getSearchInputPlaceHolderTextColor(): Int = style.searchPlaceholderColor

    /**
     * Sets the placeholder text color for the search input.
     */
    public fun setSearchInputPlaceHolderTextColor(@ColorInt color: Int) {
        style = style.copy(searchPlaceholderColor = color)
        binding.searchBox.setSearchInputPlaceHolderTextColor(color)
    }

    /**
     * Gets the placeholder text appearance for the search input.
     */
    public fun getSearchInputPlaceHolderTextAppearance(): Int = style.searchPlaceholderTextAppearance

    /**
     * Sets the placeholder text appearance for the search input.
     */
    public fun setSearchInputPlaceHolderTextAppearance(@StyleRes appearance: Int) {
        style = style.copy(searchPlaceholderTextAppearance = appearance)
        binding.searchBox.setSearchInputPlaceHolderTextAppearance(appearance)
    }

    /**
     * Gets the start icon for the search input.
     */
    public fun getSearchInputStartIcon(): Drawable? = style.searchStartIcon

    /**
     * Sets the start icon for the search input.
     */
    public fun setSearchInputStartIcon(icon: Drawable?) {
        style = style.copy(searchStartIcon = icon)
        icon?.let { binding.searchBox.setSearchInputStartIcon(it) }
    }

    /**
     * Gets the start icon tint for the search input.
     */
    public fun getSearchInputStartIconTint(): Int = style.searchStartIconTint

    /**
     * Sets the start icon tint for the search input.
     */
    public fun setSearchInputStartIconTint(@ColorInt tint: Int) {
        style = style.copy(searchStartIconTint = tint)
        binding.searchBox.setSearchInputStartIconTint(tint)
    }

    /**
     * Gets the end icon for the search input.
     */
    public fun getSearchInputEndIcon(): Drawable? = style.searchEndIcon

    /**
     * Sets the end icon for the search input.
     */
    public fun setSearchInputEndIcon(icon: Drawable?) {
        style = style.copy(searchEndIcon = icon)
        icon?.let { binding.searchBox.setSearchInputEndIcon(it) }
    }

    /**
     * Gets the end icon tint for the search input.
     */
    public fun getSearchInputEndIconTint(): Int = style.searchEndIconTint

    /**
     * Sets the end icon tint for the search input.
     */
    public fun setSearchInputEndIconTint(@ColorInt tint: Int) {
        style = style.copy(searchEndIconTint = tint)
        binding.searchBox.setSearchInputEndIconTint(tint)
    }

    /**
     * Gets the corner radius for the search input.
     */
    public fun getSearchInputCornerRadius(): Int = style.searchCornerRadius

    /**
     * Sets the corner radius for the search input.
     */
    public fun setSearchInputCornerRadius(@Dimension radius: Int) {
        style = style.copy(searchCornerRadius = radius)
        binding.searchBox.setCornerRadiusCompat(radius.toFloat())
    }

    /**
     * Gets the stroke width for the search input.
     */
    public fun getSearchInputStrokeWidth(): Int = style.searchStrokeWidth

    /**
     * Sets the stroke width for the search input.
     */
    public fun setSearchInputStrokeWidth(@Dimension width: Int) {
        style = style.copy(searchStrokeWidth = width)
        binding.searchBox.strokeWidth = width
    }

    /**
     * Gets the stroke color for the search input.
     */
    public fun getSearchInputStrokeColor(): Int = style.searchStrokeColor

    /**
     * Sets the stroke color for the search input.
     */
    public fun setSearchInputStrokeColor(@ColorInt color: Int) {
        style = style.copy(searchStrokeColor = color)
        binding.searchBox.strokeColor = color
    }

    /**
     * Sets the end icon visibility for the search input.
     */
    public fun setSearchInputEndIconVisibility(visibility: Int) {
        binding.searchBox.setSearchInputEndIconVisibility(visibility)
    }

    /**
     * Sets the text for the search input.
     */
    public fun setSearchInputText(text: String) {
        binding.searchBox.setSearchInputText(text)
    }

    /**
     * Sets the placeholder text for the search input.
     */
    public fun setSearchPlaceholderText(placeholder: String?) {
        binding.searchBox.setSearchPlaceholderText(placeholder)
    }

    /**
     * Refreshes the component with current theme colors.
     * 
     * Call this method after a theme change to update all colors from the new theme.
     * This re-applies the style using the stored style resource ID, updating all
     * theme-dependent colors and properties.
     *
     * **Requirements:**
     * - 7.1: Theme adaptation for non-customized colors
     */
    public fun refreshStyle() {
        // Re-apply style attributes using the stored style resource ID
        val typedArray = if (currentStyleResId != 0) {
            context.theme.obtainStyledAttributes(
                null, R.styleable.CometChatConversations, R.attr.cometchatConversationsStyle, currentStyleResId
            )
        } else {
            context.theme.obtainStyledAttributes(
                null, R.styleable.CometChatConversations, R.attr.cometchatConversationsStyle, 0
            )
        }
        // fromTypedArray handles recycling internally
        style = CometChatConversationsStyle.fromTypedArray(context, typedArray)
        applyStyle()
    }
    
    /**
     * Sets the style resource ID and applies it.
     * 
     * @param styleResId The style resource ID to apply
     */
    public fun setStyleResource(@StyleRes styleResId: Int) {
        currentStyleResId = styleResId
        refreshStyle()
    }

    /**
     * Sets the style for the popup menu (option list) that appears on long press.
     * 
     * @param styleRes The style resource ID to apply to the popup menu
     */
    public fun setOptionListStyle(@StyleRes styleRes: Int) {
        if (styleRes == 0) return
        style = style.copy(optionListStyleResId = styleRes)
        popupMenu.setStyle(styleRes)
    }

    // ==================== Checkbox Styling Methods ====================

    /**
     * Sets the stroke width for the checkbox.
     * 
     * @param width The stroke width in pixels
     */
    public fun setCheckBoxStrokeWidth(@Dimension width: Int) {
        style = style.copy(checkBoxStrokeWidth = width)
        conversationsAdapter.setCheckBoxStrokeWidth(width)
    }

    /**
     * Sets the corner radius for the checkbox.
     * 
     * @param radius The corner radius in pixels
     */
    public fun setCheckBoxCornerRadius(@Dimension radius: Int) {
        style = style.copy(checkBoxCornerRadius = radius)
        conversationsAdapter.setCheckBoxCornerRadius(radius)
    }

    /**
     * Sets the stroke color for the checkbox.
     * 
     * @param color The stroke color
     */
    public fun setCheckBoxStrokeColor(@ColorInt color: Int) {
        style = style.copy(checkBoxStrokeColor = color)
        conversationsAdapter.setCheckBoxStrokeColor(color)
    }

    /**
     * Sets the background color for the checkbox.
     * 
     * @param color The background color
     */
    public fun setCheckBoxBackgroundColor(@ColorInt color: Int) {
        style = style.copy(checkBoxBackgroundColor = color)
        conversationsAdapter.setCheckBoxBackgroundColor(color)
    }

    /**
     * Sets the checked background color for the checkbox.
     * 
     * @param color The checked background color
     */
    public fun setCheckBoxCheckedBackgroundColor(@ColorInt color: Int) {
        style = style.copy(checkBoxCheckedBackgroundColor = color)
        conversationsAdapter.setCheckBoxCheckedBackgroundColor(color)
    }

    /**
     * Sets the select icon for the checkbox.
     * 
     * @param icon The select icon drawable
     */
    public fun setCheckBoxSelectIcon(icon: Drawable?) {
        style = style.copy(checkBoxSelectIcon = icon)
        conversationsAdapter.setCheckBoxSelectIcon(icon)
    }

    /**
     * Sets the select icon tint for the checkbox.
     * 
     * @param tint The select icon tint color
     */
    public fun setCheckBoxSelectIconTint(@ColorInt tint: Int) {
        style = style.copy(checkBoxSelectIconTint = tint)
        conversationsAdapter.setCheckBoxSelectIconTint(tint)
    }

    // ==================== Date Format Method ====================

    /**
     * Sets a custom date format for conversation timestamps.
     * 
     * @param dateFormat The SimpleDateFormat to use for formatting dates
     */
    public fun setDateFormat(dateFormat: SimpleDateFormat?) {
        conversationsAdapter.setDateFormat(dateFormat)
    }

    // ==================== Date Time Formatter Methods ====================

    /**
     * Sets a custom date/time formatter callback for conversation timestamps.
     * This provides more flexibility than setDateFormat by allowing different
     * formatting for different time contexts (today, yesterday, etc.).
     * 
     * @param formatter The DateTimeFormatterCallback to use, or null to use default formatting
     */
    public fun setDateTimeFormatter(formatter: DateTimeFormatterCallback?) {
        conversationsAdapter.setDateTimeFormatter(formatter)
    }

    /**
     * Gets the current date/time formatter callback.
     * 
     * @return The current DateTimeFormatterCallback, or null if using default formatting
     */
    public fun getDateTimeFormatter(): DateTimeFormatterCallback? {
        return conversationsAdapter.getDateTimeFormatter()
    }

    // ==================== Receipts Visibility Methods ====================

    /**
     * Hides or shows the read receipts in the conversations view.
     * This is a convenience method that wraps setReceiptsVisibility.
     * 
     * @param hide true to hide the read receipts, false to show them
     */
    public fun hideReceipts(hide: Boolean) {
        setReceiptsVisibility(if (hide) GONE else VISIBLE)
    }

    // ==================== Refresh Methods ====================

    /**
     * Refreshes the conversation list by clearing existing data and fetching fresh.
     * This resets pagination and fetches conversations from the beginning.
     */
    public fun refreshConversations() {
        viewModel?.refreshList()
    }

    // ==================== Request Builder Method ====================

    /**
     * Sets the conversations request builder for customizing conversation fetching.
     * 
     * @param builder The ConversationsRequest.ConversationsRequestBuilder to use
     */
    public fun setConversationsRequestBuilder(builder: ConversationsRequest.ConversationsRequestBuilder) {
        viewModel?.setConversationsRequestBuilder(builder)
    }

    // ==================== Mention All Label Method ====================

    /**
     * Sets a custom label for the "mention all" feature for a specific ID.
     *
     * @param id The unique identifier (such as a group or user ID) for which the mention all label should be set.
     * @param mentionAllLabel The custom label to display when mentioning all members.
     *
     * If either parameter is null or empty, or if the mentions formatter is not initialized, this method does nothing.
     */
    public fun setMentionAllLabelId(id: String, mentionAllLabel: String) {
        if (id.isNotEmpty() && mentionAllLabel.isNotEmpty()) {
            cometchatMentionsFormatter?.setMentionAllLabel(id, mentionAllLabel)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        // Parents exist now, so the nearest enclosing kit component can be found.
        cometChatLayoutDirectionDelegate.apply()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        // Cancel coroutine scope
        viewScope?.cancel()
        viewScope = null
    }
}

/** The text of one offline notice, from the strings shipped in every locale (ENG-41086). */
private fun offlineNoticeText(context: Context, notice: OfflineNotice): String = when (notice) {
    is OfflineNotice.QueueFull -> context.getString(CoreR.string.cometchat_queue_full)
    is OfflineNotice.FileTooLargeOffline -> context.getString(CoreR.string.cometchat_file_too_large_offline)
    is OfflineNotice.SendingTryAgain -> context.getString(CoreR.string.cometchat_sending_try_again)
    is OfflineNotice.UnsentRemoved -> context.getString(CoreR.string.cometchat_unsent_message_removed)
    is OfflineNotice.MessagesNotSent ->
        context.resources.getQuantityString(CoreR.plurals.cometchat_messages_not_sent, notice.count, notice.count)
    is OfflineNotice.UnsentLost ->
        context.resources.getQuantityString(CoreR.plurals.cometchat_unsent_messages_lost, notice.count, notice.count)
    is OfflineNotice.UnsentMaybeLost -> context.getString(CoreR.string.cometchat_unsent_messages_maybe_lost)
}
