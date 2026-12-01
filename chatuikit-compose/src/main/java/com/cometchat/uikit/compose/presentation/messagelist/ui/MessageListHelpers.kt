package com.cometchat.uikit.compose.presentation.messagelist.ui

import androidx.compose.foundation.background
import com.cometchat.uikit.compose.presentation.shared.utils.localizedStringResource
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cometchat.uikit.compose.presentation.shared.shimmer.ui.CometChatMessageListShimmer
import com.cometchat.uikit.compose.presentation.shared.shimmer.utils.ProvideShimmerAnimation
import com.cometchat.uikit.compose.presentation.shared.baseelements.badgecount.CometChatBadgeCount
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.R
import com.cometchat.uikit.compose.presentation.messagelist.style.CometChatMessageListStyle
import com.cometchat.uikit.compose.presentation.shared.interfaces.DateTimeFormatterCallback
import com.cometchat.uikit.compose.theme.CometChatTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import com.cometchat.uikit.compose.presentation.shared.utils.currentDigitsLocale
import com.cometchat.uikit.compose.presentation.shared.utils.digitsLocale

/**
 * Displays a date separator between messages from different days.
 *
 * The separator shows the formatted date (Today, Yesterday, or the actual date)
 * centered with a styled background.
 *
 * @param timestamp The timestamp in seconds to display
 * @param style The message list style containing date separator styling
 * @param modifier Optional modifier for the composable
 * @param dateFormat Optional pattern for dates older than yesterday
 * @param dateTimeFormatter Optional callback taking precedence over [dateFormat]
 */
@Composable
internal fun DateSeparator(
    timestamp: Long,
    style: CometChatMessageListStyle,
    modifier: Modifier = Modifier,
    dateFormat: SimpleDateFormat? = null,
    dateTimeFormatter: DateTimeFormatterCallback? = null
) {
    val formattedDate = rememberDateSeparatorText(timestamp, dateFormat, dateTimeFormatter)
    val accessibilityDescription = "Date separator: $formattedDate"
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .semantics { contentDescription = accessibilityDescription },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = formattedDate,
            style = style.dateSeparatorTextStyle,
            color = style.dateSeparatorTextColor,
            modifier = Modifier
                .background(
                    color = style.dateSeparatorBackgroundColor,
                    shape = RoundedCornerShape(style.dateSeparatorCornerRadius)
                )
                .then(
                    if (style.dateSeparatorStrokeWidth > 0.dp) {
                        Modifier.border(
                            width = style.dateSeparatorStrokeWidth,
                            color = style.dateSeparatorStrokeColor,
                            shape = RoundedCornerShape(style.dateSeparatorCornerRadius)
                        )
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

/**
 * Default loading view for the message list.
 *
 * Displays a shimmer effect with alternating left and right aligned bubbles
 * to simulate message loading, matching the Java chatuikit implementation.
 *
 * @param modifier Optional modifier for the composable
 */
@Composable
internal fun DefaultLoadingView(
    modifier: Modifier = Modifier
) {
    ProvideShimmerAnimation {
        val cdHoist3 = stringResource(R.string.cometchat_a11y_loading_messages)
        CometChatMessageListShimmer(
            modifier = modifier
                .fillMaxSize()
                .semantics { contentDescription = cdHoist3 }
        )
    }
}

/**
 * Default empty view for the message list.
 *
 * Displays a greeting message when there are no messages in the conversation.
 *
 * @param style The message list style containing empty state styling
 * @param user The user for the conversation (null for group conversations)
 * @param group The group for the conversation (null for user conversations)
 * @param modifier Optional modifier for the composable
 */
@Composable
internal fun DefaultEmptyView(
    style: CometChatMessageListStyle,
    user: User? = null,
    group: Group? = null,
    isAgentChat: Boolean = false,
    onSuggestedMessageClick: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val name = user?.name ?: group?.name ?: ""

    // For agent chats, read greeting/introductory messages from user metadata
    val metadata = user?.metadata
    val greetingMessage = metadata?.optString("greetingMessage", "") ?: ""
    val introductoryMessage = metadata?.optString("introductoryMessage", "") ?: ""

    // Extract suggested messages from agent metadata
    val suggestedMessages = remember(metadata) {
        if (!isAgentChat || metadata == null) emptyList()
        else {
            try {
                val array = metadata.optJSONArray("suggestedMessages") ?: return@remember emptyList()
                (0 until array.length()).mapNotNull { array.optString(it, null) }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    val title = if (isAgentChat && greetingMessage.isNotEmpty()) {
        greetingMessage
    } else {
        stringResource(R.string.cometchat_no_messages_yet)
    }

    val subtitle = if (isAgentChat && introductoryMessage.isNotEmpty()) {
        introductoryMessage
    } else if (name.isNotEmpty()) {
        stringResource(R.string.cometchat_say_hi_to, name)
    } else {
        stringResource(R.string.cometchat_start_conversation)
    }
    
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val cdHoist2 = stringResource(R.string.cometchat_a11y_text, title, subtitle)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(32.dp)
                .semantics { contentDescription = cdHoist2 }
        ) {
            // Show avatar for agent chats
            if (isAgentChat && user != null) {
                com.cometchat.uikit.compose.presentation.shared.baseelements.avatar.CometChatAvatar(
                    name = user.name ?: "",
                    avatarUrl = user.avatar,
                    modifier = Modifier
                        .size(48.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            Text(
                text = title,
                style = style.emptyChatGreetingTitleTextStyle,
                color = style.emptyChatGreetingTitleTextColor,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = subtitle,
                style = style.emptyChatGreetingSubtitleTextStyle,
                color = style.emptyChatGreetingSubtitleTextColor,
                textAlign = TextAlign.Center
            )

            // Suggested messages chips for agent chats
            if (isAgentChat && suggestedMessages.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    suggestedMessages.forEach { suggestion ->
                        SuggestedMessageChip(
                            text = suggestion,
                            onClick = { onSuggestedMessageClick?.invoke(suggestion) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * A chip-style button for suggested messages in the agent greeting view.
 * Matches the Kotlin UIKit's MaterialButton outlined style with theme defaults:
 * - strokeColor: cometchatStrokeColorDefault, strokeWidth: 1dp
 * - cornerRadius: cometchat_radius_max (pill shape)
 * - backgroundColor: cometchatBackgroundColor1
 * - textColor: cometchatTextColorSecondary
 * - endIcon: cometchat_ic_arrow_forward, tint: cometchatIconTintSecondary
 */
@Composable
private fun SuggestedMessageChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .background(
                color = CometChatTheme.colorScheme.backgroundColor1,
                shape = shape
            )
            .border(
                width = 1.dp,
                color = CometChatTheme.colorScheme.strokeColorDefault,
                shape = shape
            )
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = text,
            style = CometChatTheme.typography.bodyRegular,
            color = CometChatTheme.colorScheme.textColorSecondary
        )
        Icon(
            painter = painterResource(id = R.drawable.cometchat_ic_arrow_forward),
            contentDescription = null,
            tint = CometChatTheme.colorScheme.iconTintSecondary,
            modifier = Modifier.size(16.dp)
        )
    }
}

/**
 * The message list's offline state (D84 rule 3): opened offline with nothing on screen. An icon
 * and "Connect to load messages", no Retry: the list reads once by itself on reconnect. Styled
 * with the error state's title text.
 */
@Composable
internal fun OfflineConnectView(
    style: CometChatMessageListStyle,
    modifier: Modifier = Modifier
) {
    val title = stringResource(com.cometchat.uikit.core.R.string.cometchat_connect_to_load_messages)
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(32.dp)
                .semantics { contentDescription = title }
        ) {
            Icon(
                painter = painterResource(R.drawable.cometchat_ic_error),
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = CometChatTheme.colorScheme.iconTintSecondary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = style.errorStateTitleTextStyle,
                color = style.errorStateTitleTextColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Default error view for the message list.
 *
 * Displays an error message with a retry button.
 *
 * @param style The message list style containing error state styling
 * @param onRetry Callback invoked when the retry button is clicked
 * @param modifier Optional modifier for the composable
 */
@Composable
internal fun DefaultErrorView(
    style: CometChatMessageListStyle,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val title = stringResource(R.string.cometchat_something_went_wrong)
    val subtitle = stringResource(R.string.cometchat_try_again_later)
    val retryText = stringResource(R.string.cometchat_retry)
    
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val cdHoist1 = stringResource(R.string.cometchat_a11y_text, title, subtitle)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(32.dp)
                .semantics { contentDescription = cdHoist1 }
        ) {
            Text(
                text = title,
                style = style.errorStateTitleTextStyle,
                color = style.errorStateTitleTextColor,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = subtitle,
                style = style.errorStateSubtitleTextStyle,
                color = style.errorStateSubtitleTextColor,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            TextButton(
                onClick = onRetry,
                modifier = Modifier.semantics { contentDescription = retryText }
            ) {
                Text(
                    text = retryText,
                    color = CometChatTheme.colorScheme.primary
                )
            }
        }
    }
}

/**
 * Default new message indicator for the message list.
 *
 * Displays a badge showing the count of new messages with a down arrow icon
 * in a vertical layout. The badge count appears above the arrow icon only when
 * there are new messages (count > 0). When count is 0, only the arrow icon is shown.
 * Clicking the indicator triggers a reset-and-fetch to show the latest messages.
 *
 * @param count The number of new messages (0 shows only arrow icon)
 * @param style The message list style containing indicator styling
 * @param onClick Callback invoked when the indicator is clicked
 * @param modifier Optional modifier for the composable
 */
@Composable
internal fun DefaultNewMessageIndicator(
    count: Int,
    style: CometChatMessageListStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tapToScroll = stringResource(R.string.cometchat_a11y_tap_to_scroll_bottom)
    val accessibilityText = when {
        count == 1 -> localizedStringResource(R.string.cometchat_new_message_count_singular, 1) + ". " + tapToScroll
        count > 0 -> localizedStringResource(R.string.cometchat_new_message_count_plural, count.coerceAtMost(999)) + ". " + tapToScroll
        else -> tapToScroll
    }
    
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(style.newMessageIndicatorCornerRadius),
        color = style.newMessageIndicatorBackgroundColor,
        shadowElevation = style.newMessageIndicatorElevation,
        modifier = modifier
            .border(
                width = style.newMessageIndicatorStrokeWidth,
                color = style.newMessageIndicatorStrokeColor,
                shape = RoundedCornerShape(style.newMessageIndicatorCornerRadius)
            )
            .semantics {
                contentDescription = accessibilityText
                role = Role.Button
            }
    ) {
        Column(
            modifier = Modifier.padding(style.newMessageIndicatorPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Only show badge when count > 0
            if (count > 0) {
                CometChatBadgeCount(count = count)
                Spacer(modifier = Modifier.height(4.dp))
            }
            
            Icon(
                painter = painterResource(id = R.drawable.cometchat_ic_arrow_down),
                contentDescription = null,
                tint = style.newMessageIndicatorIconTint,
                modifier = Modifier.size(style.newMessageIndicatorIconSize)
            )
        }
    }
}

/**
 * Displays a sticky date header that stays pinned at the top of the message list.
 *
 * This header shows the date of the topmost visible message and remains visible
 * while scrolling through messages from that day. It provides context about
 * when the currently visible messages were sent.
 *
 * The sticky header differs from inline date separators:
 * - Inline separators appear between messages from different days
 * - Sticky header stays pinned at the top showing the current scroll position's date
 *
 * @param timestamp The timestamp in seconds of the topmost visible message
 * @param style The message list style containing date separator styling
 * @param modifier Optional modifier for the composable
 * @param dateFormat Optional pattern for dates older than yesterday
 * @param dateTimeFormatter Optional callback taking precedence over [dateFormat]
 */
@Composable
internal fun StickyDateHeader(
    timestamp: Long,
    style: CometChatMessageListStyle,
    modifier: Modifier = Modifier,
    dateFormat: SimpleDateFormat? = null,
    dateTimeFormatter: DateTimeFormatterCallback? = null
) {
    val formattedDate = rememberDateSeparatorText(timestamp, dateFormat, dateTimeFormatter)
    val accessibilityDescription = "Current date: $formattedDate"
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .semantics { contentDescription = accessibilityDescription },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = formattedDate,
            style = style.dateSeparatorTextStyle,
            color = style.dateSeparatorTextColor,
            modifier = Modifier
                .background(
                    color = style.dateSeparatorBackgroundColor,
                    shape = RoundedCornerShape(style.dateSeparatorCornerRadius)
                )
                .then(
                    if (style.dateSeparatorStrokeWidth > 0.dp) {
                        Modifier.border(
                            width = style.dateSeparatorStrokeWidth,
                            color = style.dateSeparatorStrokeColor,
                            shape = RoundedCornerShape(style.dateSeparatorCornerRadius)
                        )
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

/**
 * Displays a "New Messages" separator above the first unread message.
 *
 * This separator visually divides read messages from unread messages,
 * helping users quickly identify where new messages begin in the conversation.
 * The layout consists of horizontal lines on either side of the "New" text.
 *
 * Layout: [--- line ---] [New] [--- line ---]
 *
 * @param style The message list style containing separator styling
 * @param modifier Optional modifier for the composable
 */
@Composable
internal fun NewMessagesSeparator(
    style: CometChatMessageListStyle,
    modifier: Modifier = Modifier
) {
    val newText = stringResource(R.string.cometchat_new)
    val accessibilityDescription = "New messages separator"
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = style.newMessagesSeparatorVerticalPadding)
            .semantics { contentDescription = accessibilityDescription },
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left line
        Box(
            modifier = Modifier
                .weight(1f)
                .height(style.newMessagesSeparatorLineHeight)
                .padding(horizontal = 5.dp)
                .background(style.newMessagesSeparatorLineColor)
        )
        
        // "New" text
        Text(
            text = newText,
            color = style.newMessagesSeparatorTextColor,
            style = style.newMessagesSeparatorTextStyle,
            modifier = Modifier.padding(horizontal = 5.dp)
        )
        
        // Right line
        Box(
            modifier = Modifier
                .weight(1f)
                .height(style.newMessagesSeparatorLineHeight)
                .padding(horizontal = 5.dp)
                .background(style.newMessagesSeparatorLineColor)
        )
    }
}

/**
 * Formats a timestamp for display in the date separator.
 *
 * Returns "Today" for today's date, "Yesterday" for yesterday,
 * or a formatted date string for older dates.
 *
 * @param timestamp The timestamp in seconds
 * @return The formatted date string
 */
/**
 * Which bucket a date separator timestamp falls into.
 *
 * Split out so the localised, formatter-aware [rememberDateSeparatorText] and the plain
 * [formatDateSeparator] fallback agree on where the day boundaries are.
 */
internal enum class DateSeparatorBucket { TODAY, YESTERDAY, OTHER }

/**
 * Buckets a timestamp relative to the current day.
 *
 * @param timestamp The timestamp in seconds
 */
internal fun dateSeparatorBucketOf(timestamp: Long): DateSeparatorBucket {
    val messageDate = Calendar.getInstance().apply {
        timeInMillis = timestamp * 1000
    }

    val today = Calendar.getInstance()
    val yesterday = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -1)
    }

    return when {
        isSameDay(messageDate, today) -> DateSeparatorBucket.TODAY
        isSameDay(messageDate, yesterday) -> DateSeparatorBucket.YESTERDAY
        else -> DateSeparatorBucket.OTHER
    }
}

/**
 * Resolves the text shown in a date separator or sticky date header.
 *
 * Precedence matches the XML UI Kit: [dateTimeFormatter] is asked first and a non-null
 * answer wins; otherwise "today" and "yesterday" come from the localised string
 * resources and older dates fall back to [dateFormat], then to [formatDateSeparator].
 *
 * Timestamps are handed to the callback in milliseconds, as they are everywhere else
 * [DateTimeFormatterCallback] is used.
 *
 * @param timestamp The timestamp in seconds
 * @param dateFormat Optional pattern for dates older than yesterday
 * @param dateTimeFormatter Optional callback taking precedence over [dateFormat]
 */
@Composable
internal fun rememberDateSeparatorText(
    timestamp: Long,
    dateFormat: SimpleDateFormat?,
    dateTimeFormatter: DateTimeFormatterCallback?
): String {
    val todayText = stringResource(R.string.cometchat_today)
    val yesterdayText = stringResource(R.string.cometchat_yesterday)
    val locale = currentDigitsLocale()
    return remember(timestamp, dateFormat, dateTimeFormatter, todayText, yesterdayText, locale) {
        resolveDateSeparatorText(timestamp, dateFormat, dateTimeFormatter, todayText, yesterdayText, locale)
    }
}

/**
 * The precedence itself, free of Compose so it can be exercised directly.
 *
 * @param timestamp The timestamp in seconds
 * @param dateFormat Optional pattern for dates older than yesterday
 * @param dateTimeFormatter Optional callback taking precedence over [dateFormat]
 * @param todayText Localised text for today, used when the callback declines
 * @param yesterdayText Localised text for yesterday, used when the callback declines
 * @param locale The locale for the built-in long date: the app language's, with its digits
 */
internal fun resolveDateSeparatorText(
    timestamp: Long,
    dateFormat: SimpleDateFormat?,
    dateTimeFormatter: DateTimeFormatterCallback?,
    todayText: String,
    yesterdayText: String,
    locale: Locale = digitsLocale(Locale.getDefault())
): String {
    val millis = timestamp * 1000
    return when (dateSeparatorBucketOf(timestamp)) {
        DateSeparatorBucket.TODAY -> dateTimeFormatter?.today(millis) ?: todayText
        DateSeparatorBucket.YESTERDAY -> dateTimeFormatter?.yesterday(millis) ?: yesterdayText
        DateSeparatorBucket.OTHER -> dateTimeFormatter?.otherDays(millis)
            ?: dateFormat?.format(Date(millis))
            ?: formatDateSeparator(timestamp, locale)
    }
}

internal fun formatDateSeparator(timestamp: Long, locale: Locale = digitsLocale(Locale.getDefault())): String =
    when (dateSeparatorBucketOf(timestamp)) {
        DateSeparatorBucket.TODAY -> "Today"
        DateSeparatorBucket.YESTERDAY -> "Yesterday"
        // The locale's own long date: "March 20, 2023" in English, "٢٠ مارس ٢٠٢٣" in Arabic
        // (no English comma or word order).
        DateSeparatorBucket.OTHER -> java.text.DateFormat
            .getDateInstance(java.text.DateFormat.LONG, locale)
            .format(Date(timestamp * 1000))
    }

/**
 * Checks if two calendar instances represent the same day.
 *
 * @param cal1 The first calendar
 * @param cal2 The second calendar
 * @return True if both calendars represent the same day
 */
private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}

/**
 * Gets a unique date identifier for grouping messages by day.
 * 
 * Returns a Long in YYYYMMDD format for consistent date comparison.
 * This matches the behavior of the Java implementation's Utils.getDateId()
 * but uses YYYYMMDD format for better chronological sorting.
 *
 * Example: December 25, 2024 returns 20241225L
 *
 * @param timestampSeconds The timestamp in seconds (Unix epoch)
 * @return A Long representing the date in YYYYMMDD format
 */
internal fun getDateId(timestampSeconds: Long): Long {
    val calendar = Calendar.getInstance(Locale.ENGLISH).apply {
        timeInMillis = timestampSeconds * 1000
    }
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH) + 1 // Calendar.MONTH is 0-indexed
    val day = calendar.get(Calendar.DAY_OF_MONTH)
    return (year * 10000L + month * 100L + day)
}

/**
 * Determines if a date separator should be hidden because the sticky header
 * is already showing the same date at the top of the viewport.
 *
 * This function prevents duplicate date displays by hiding the inline date separator
 * when it would appear at the top of the visible area and the sticky header is
 * already showing the same date.
 *
 * The logic ensures:
 * - Only the topmost visible message's date separator is considered for hiding
 * - The separator is only hidden when its date matches the sticky header's date
 * - Other date separators (not at the top) remain visible
 *
 * @param messageIndex The index of the message in the list
 * @param messageDate The date ID of the message (from getDateId())
 * @param stickyHeaderDate The date ID currently shown in the sticky header (null if not visible)
 * @param firstVisibleIndex The index of the topmost visible message (null if unknown)
 * @return True if the date separator should be hidden, false otherwise
 *
 * @see getDateId for date ID calculation
 */
internal fun isDateSeparatorHiddenByStickyHeader(
    messageIndex: Int,
    messageDate: Long,
    stickyHeaderDate: Long?,
    firstVisibleIndex: Int?
): Boolean {
    // Only hide if this is the topmost visible message with a date separator
    // and the sticky header is showing the same date
    if (stickyHeaderDate == null || firstVisibleIndex == null) return false
    
    // The message at firstVisibleIndex is the topmost visible message
    // If this message's date matches the sticky header, hide its separator
    return messageIndex == firstVisibleIndex && messageDate == stickyHeaderDate
}
