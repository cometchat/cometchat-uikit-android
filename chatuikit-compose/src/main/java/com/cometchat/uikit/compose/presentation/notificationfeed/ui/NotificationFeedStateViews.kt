package com.cometchat.uikit.compose.presentation.notificationfeed.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.cometchat.chat.exceptions.CometChatException
import com.cometchat.uikit.compose.R
import com.cometchat.uikit.compose.presentation.shared.defaultstates.CometChatEmptyState
import com.cometchat.uikit.compose.presentation.shared.defaultstates.CometChatEmptyStateStyle
import com.cometchat.uikit.compose.presentation.shared.defaultstates.CometChatErrorState
import com.cometchat.uikit.compose.presentation.shared.defaultstates.CometChatErrorStateStyle
import com.cometchat.uikit.compose.theme.CometChatTheme

/**
 * Loading state — centered spinner with "Loading..." text below.
 * Matches Figma: Campaigns - Loading State
 */
@Composable
public fun NotificationFeedLoadingState(
    modifier: Modifier = Modifier
) {
    val cdHoist1 = stringResource(R.string.cometchat_a11y_loading_notifications)
    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("notification-feed-loading-state")
            .semantics { contentDescription = cdHoist1 },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(40.dp),
            color = CometChatTheme.colorScheme.primary,
            trackColor = CometChatTheme.colorScheme.strokeColorDefault,
            strokeWidth = 4.dp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.cometchat_loading),
            style = CometChatTheme.typography.bodyRegular,
            color = CometChatTheme.colorScheme.textColorSecondary
        )
    }
}


/**
 * Empty state — illustration + title + description. No button.
 * Matches Figma: Campaigns - Empty State
 *
 * Uses shared CometChatEmptyState component with notification-specific styling.
 */
@Composable
public fun NotificationFeedEmptyState(
    modifier: Modifier = Modifier
) {
    CometChatEmptyState(
        modifier = modifier.testTag("notification-feed-empty-state"),
        title = stringResource(R.string.cometchat_notification_feed_empty_title),
        subtitle = stringResource(R.string.cometchat_notification_feed_empty_subtitle),
        style = CometChatEmptyStateStyle.default(
            backgroundColor = CometChatTheme.colorScheme.backgroundColor2,
            icon = painterResource(R.drawable.cometchat_ic_empty_box),
            iconTint = CometChatTheme.colorScheme.neutralColor400,
            iconSize = 120.dp,
            titleTextColor = CometChatTheme.colorScheme.textColorPrimary,
            titleTextStyle = CometChatTheme.typography.heading3Bold,
            subtitleTextColor = CometChatTheme.colorScheme.textColorTertiary,
            subtitleTextStyle = CometChatTheme.typography.bodyRegular
        )
    )
}

/**
 * Offline state (D84 rule 3): the feed was read offline with nothing to show. The error
 * illustration and "Connect to load notifications", no Retry: the feed reads once by itself on
 * reconnect.
 */
@Composable
internal fun NotificationFeedOfflineState(modifier: Modifier = Modifier) {
    CometChatEmptyState(
        modifier = modifier.testTag("notification-feed-offline-state"),
        title = stringResource(com.cometchat.uikit.core.R.string.cometchat_connect_to_load_notifications),
        subtitle = "",
        style = CometChatEmptyStateStyle.default(
            backgroundColor = CometChatTheme.colorScheme.backgroundColor2,
            icon = painterResource(R.drawable.cometchat_ic_error),
            iconTint = CometChatTheme.colorScheme.neutralColor400,
            iconSize = 120.dp,
            titleTextColor = CometChatTheme.colorScheme.textColorPrimary,
            titleTextStyle = CometChatTheme.typography.heading3Bold
        )
    )
}

/**
 * Error state — illustration + "Oops!" + description + Retry button.
 * Matches Figma: Campaigns - Full Page Error
 *
 * Uses shared CometChatErrorState component with notification-specific styling.
 */
@Composable
public fun NotificationFeedErrorState(
    exception: CometChatException,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    CometChatErrorState(
        onRetry = onRetry,
        modifier = modifier.testTag("notification-feed-error-state"),
        title = stringResource(R.string.cometchat_error_conversations_title),
        subtitle = stringResource(R.string.cometchat_error_conversations_subtitle),
        style = CometChatErrorStateStyle.default(
            backgroundColor = CometChatTheme.colorScheme.backgroundColor2,
            icon = painterResource(R.drawable.cometchat_ic_error),
            iconTint = CometChatTheme.colorScheme.neutralColor400,
            iconSize = 120.dp,
            titleTextColor = CometChatTheme.colorScheme.textColorPrimary,
            titleTextStyle = CometChatTheme.typography.heading3Bold,
            subtitleTextColor = CometChatTheme.colorScheme.textColorTertiary,
            subtitleTextStyle = CometChatTheme.typography.bodyRegular,
            retryButtonBackgroundColor = CometChatTheme.colorScheme.primary,
            retryButtonTextColor = CometChatTheme.colorScheme.colorWhite
        )
    )
}
