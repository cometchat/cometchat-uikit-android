package com.cometchat.uikit.compose.presentation.notificationfeed.ui

import com.cometchat.uikit.compose.presentation.shared.layoutdirection.CometChatDirectionRoot
import com.cometchat.uikit.core.CometChatLayoutDirection
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cometchat.chat.core.NotificationCategoriesRequest
import com.cometchat.chat.core.NotificationFeedRequest
import com.cometchat.chat.exceptions.CometChatException
import com.cometchat.chat.models.NotificationFeedItem
import com.cometchat.uikit.compose.R
import com.cometchat.uikit.compose.presentation.notificationfeed.style.CometChatNotificationFeedStyle
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.factory.CometChatNotificationFeedViewModelFactory
import com.cometchat.uikit.core.state.NotificationFeedUIState
import com.cometchat.uikit.core.viewmodel.CometChatNotificationFeedViewModel

/**
 * CometChatNotificationFeed displays a full-screen notification feed with
 * category-based filtering, timestamp grouping, rich card rendering,
 * real-time updates, and engagement reporting.
 *
 * @param modifier Modifier applied to the root container
 * @param layoutDirection This component's direction: `null`/AUTO inherits (enclosing kit component, else the global UIKitSettings direction, else the app); LTR/RTL force it
 * @param viewModel The ViewModel managing feed state (optional, creates default if not provided)
 * @param title Header title text (default: "Notifications")
 * @param showHeader Whether to show the header bar
 * @param showBackButton Whether to show the back navigation button
 * @param showFilterChips Whether to show the category filter chips row
 * @param scrollToItemId Optional item ID for deep link (shows item in dialog)
 * @param style Style configuration for the component
 * @param feedRequestBuilder Optional custom request builder for feed items
 * @param categoriesRequestBuilder Optional custom request builder for categories
 * @param headerView Optional custom composable to replace the entire header
 * @param emptyStateView Optional custom composable for empty state
 * @param errorStateView Optional custom composable for error state
 * @param loadingStateView Optional custom composable for loading state
 * @param onItemClick Callback when a feed item card is tapped
 * @param onActionClick Callback when an action button within a card is tapped
 * @param onError Callback when an error occurs
 * @param onBackPress Callback for back navigation
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun CometChatNotificationFeed(
    modifier: Modifier = Modifier,
    feedRequestBuilder: NotificationFeedRequest.NotificationFeedRequestBuilder? = null,
    categoriesRequestBuilder: NotificationCategoriesRequest.NotificationCategoriesRequestBuilder? = null,
    viewModel: CometChatNotificationFeedViewModel = viewModel(
        factory = CometChatNotificationFeedViewModelFactory(
            feedRequestBuilder = feedRequestBuilder,
            categoriesRequestBuilder = categoriesRequestBuilder
        )
    ),
    title: String = stringResource(R.string.cometchat_notifications),
    showHeader: Boolean = true,
    showBackButton: Boolean = false,
    showFilterChips: Boolean = true,
    style: CometChatNotificationFeedStyle = CometChatNotificationFeedStyle(),
    headerView: (@Composable () -> Unit)? = null,
    emptyStateView: (@Composable () -> Unit)? = null,
    errorStateView: (@Composable (CometChatException, () -> Unit) -> Unit)? = null,
    loadingStateView: (@Composable () -> Unit)? = null,
    onItemClick: ((NotificationFeedItem) -> Unit)? = null,
    onActionClick: ((NotificationFeedItem, Map<String, Any>) -> Unit)? = null,
    onError: ((CometChatException) -> Unit)? = null,
    layoutDirection: CometChatLayoutDirection? = null,
    onBackPress: (() -> Unit)? = null
) {
    CometChatDirectionRoot(layoutDirection) {
        val uiState by viewModel.uiState.collectAsState()
        val connectToLoad by viewModel.connectToLoad.collectAsState()
    val filterChips by viewModel.filterChips.collectAsState()
        val isRefreshing by viewModel.isRefreshing.collectAsState()
        val isLoadingMore by viewModel.isLoadingMore.collectAsState()
        val hasMorePages by viewModel.hasMorePages.collectAsState()
        val activeCategory by viewModel.activeCategory.collectAsState()
        val isPaginationError by viewModel.isPaginationError.collectAsState()

        // Resolve style from theme
        val resolvedStyle = CometChatNotificationFeedStyle.fromTheme(style)

        // Report errors via callback
        LaunchedEffect(uiState) {
            if (uiState is NotificationFeedUIState.Error) {
                onError?.invoke((uiState as NotificationFeedUIState.Error).exception)
            }
        }

        // D84 rule 5: offline on, a load that fails online while cached rows stay reports to onError.
    val currentOnError by rememberUpdatedState(onError)
    LaunchedEffect(viewModel) {
        viewModel.loadErrorWithRows.collect { currentOnError?.invoke(it) }
    }

    val backgroundColor = resolvedStyle.backgroundColor

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(resolvedStyle.headerBackgroundColor)
                .testTag("notification-feed-screen")
        ) {
            // Header
            if (showHeader) {
                if (headerView != null) {
                    headerView()
                } else {
                    TopAppBar(
                        title = {
                            Text(
                                text = title,
                                color = resolvedStyle.headerTitleColor,
                                style = CometChatTheme.typography.heading1Bold,
                                modifier = Modifier.semantics {
                                    contentDescription = title
                                }
                            )
                        },
                        navigationIcon = {
                            if (showBackButton) {
                                IconButton(
                                    onClick = { onBackPress?.invoke() },
                                    modifier = Modifier.testTag("notification-feed-back-button")
                                ) {
                                    Icon(
                                        painter = painterResource(id = android.R.drawable.ic_menu_close_clear_cancel),
                                        contentDescription = stringResource(R.string.cometchat_a11y_back),
                                        tint = CometChatTheme.colorScheme.iconTintPrimary
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = resolvedStyle.headerBackgroundColor,
                            scrolledContainerColor = resolvedStyle.headerBackgroundColor
                        )
                        // ENG-38657 (T5): the WindowInsets(0) override made the header
                        // render under the status bar on edge-to-edge (API 35+) hosts;
                        // TopAppBar's default insets handle it correctly.
                    )
                    HorizontalDivider(
                        color = resolvedStyle.headerBorderColor,
                        thickness = 1.dp
                    )
                }
            }

            // Content below header with gray background
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(backgroundColor)
            ) {
                // Filter Chips Row
                if (showFilterChips && filterChips.isNotEmpty()) {
                    NotificationFeedFilterChips(
                        chips = filterChips,
                        style = resolvedStyle,
                        onChipClick = { chipId ->
                            val categoryId = if (chipId == "all") null else chipId
                            viewModel.switchCategory(categoryId)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                // Content Area
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { viewModel.refresh() },
                    modifier = Modifier.fillMaxSize()
                ) {
                    when (val state = uiState) {
                        is NotificationFeedUIState.Loading -> {
                            if (loadingStateView != null) {
                                loadingStateView()
                            } else {
                                NotificationFeedLoadingState(
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        is NotificationFeedUIState.Empty -> {
                            if (emptyStateView != null) {
                                emptyStateView()
                            } else {
                                NotificationFeedEmptyState(
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        is NotificationFeedUIState.Error -> {
                            if (errorStateView != null) {
                                errorStateView(state.exception) {
                                    viewModel.fetchInitialItems()
                                }
                            } else if (connectToLoad) {
                            // D84 rule 3: offline with nothing shown: the offline state, no Retry.
                            NotificationFeedOfflineState(modifier = Modifier.fillMaxSize())
                        } else {
                                NotificationFeedErrorState(
                                    exception = state.exception,
                                    onRetry = { viewModel.fetchInitialItems() },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        is NotificationFeedUIState.Content -> {
                            NotificationFeedList(
                                groupedItems = state.groupedItems,
                                isLoadingMore = isLoadingMore,
                                hasMorePages = hasMorePages,
                                isPaginationError = isPaginationError,
                                style = resolvedStyle,
                                activeCategory = activeCategory,
                                onLoadMore = { viewModel.fetchNextPage() },
                                onRetryPagination = { viewModel.fetchNextPage() },
                                onItemVisible = { item -> viewModel.onItemBecameVisible(item) },
                                onItemHidden = { item -> viewModel.onItemBecameHidden(item) },
                                onItemClick = { item ->
                                    onItemClick?.invoke(item)
                                },
                                onActionClick = { item, action ->
                                    onActionClick?.invoke(item, action)
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * The 6.3.0 signature, kept for binary compatibility (6.4.0 added `layoutDirection`).
 */
@Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun CometChatNotificationFeed(
    modifier: Modifier = Modifier,
    feedRequestBuilder: NotificationFeedRequest.NotificationFeedRequestBuilder? = null,
    categoriesRequestBuilder: NotificationCategoriesRequest.NotificationCategoriesRequestBuilder? = null,
    viewModel: CometChatNotificationFeedViewModel = viewModel( factory = CometChatNotificationFeedViewModelFactory( feedRequestBuilder = feedRequestBuilder, categoriesRequestBuilder = categoriesRequestBuilder ) ),
    title: String = "Notifications",
    showHeader: Boolean = true,
    showBackButton: Boolean = false,
    showFilterChips: Boolean = true,
    style: CometChatNotificationFeedStyle = CometChatNotificationFeedStyle(),
    headerView: (@Composable () -> Unit)? = null,
    emptyStateView: (@Composable () -> Unit)? = null,
    errorStateView: (@Composable (CometChatException, () -> Unit) -> Unit)? = null,
    loadingStateView: (@Composable () -> Unit)? = null,
    onItemClick: ((NotificationFeedItem) -> Unit)? = null,
    onActionClick: ((NotificationFeedItem, Map<String, Any>) -> Unit)? = null,
    onError: ((CometChatException) -> Unit)? = null,
    onBackPress: (() -> Unit)? = null
) {
    CometChatNotificationFeed(
        modifier = modifier,
        feedRequestBuilder = feedRequestBuilder,
        categoriesRequestBuilder = categoriesRequestBuilder,
        viewModel = viewModel,
        title = title,
        showHeader = showHeader,
        showBackButton = showBackButton,
        showFilterChips = showFilterChips,
        style = style,
        headerView = headerView,
        emptyStateView = emptyStateView,
        errorStateView = errorStateView,
        loadingStateView = loadingStateView,
        onItemClick = onItemClick,
        onActionClick = onActionClick,
        onError = onError,
        onBackPress = onBackPress
    )
}
