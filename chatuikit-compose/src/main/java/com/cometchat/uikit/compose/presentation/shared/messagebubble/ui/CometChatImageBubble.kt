package com.cometchat.uikit.compose.presentation.shared.messagebubble.ui

import com.cometchat.uikit.compose.presentation.shared.utils.toPlusCount
import com.cometchat.uikit.compose.presentation.shared.layoutdirection.CometChatDirectionRoot
import com.cometchat.uikit.compose.presentation.shared.utils.toLocalizedString
import com.cometchat.uikit.core.CometChatLayoutDirection
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.cometchat.chat.models.Attachment
import com.cometchat.chat.models.MediaMessage
import com.cometchat.uikit.core.utils.MediaSource
import com.cometchat.uikit.core.utils.MediaLoadRecovery
import com.cometchat.uikit.core.utils.MediaSourceResolver
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.compose.R
import com.cometchat.uikit.compose.presentation.shared.formatters.CometChatTextFormatter
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatImageBubbleStyle
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.utils.CometChatLogger
import org.json.JSONObject
import com.cometchat.uikit.compose.presentation.shared.utils.withKitDefaults

private const val TAG = "CometChatImageBubble"

/**
 * A composable that displays an image message bubble.
 *
 * This component renders image messages with support for:
 * - Single image display
 * - Multiple images in a grid layout (2x2 with "+N" overlay for 5+ images)
 * - Caption text
 * - Loading state with progress indicator
 * - GIF support
 *
 * Grid Layout Rules:
 * - 1 image: Full width single image
 * - 2 images: 2 columns side by side
 * - 3-4 images: 2x2 grid
 * - 5+ images: 2x2 grid with "+N" overlay on 4th item
 *
 * Example usage:
 * ```kotlin
 * CometChatImageBubble(
 *     message = mediaMessage,
 *     alignment = MessageBubbleAlignment.LEFT,
 *     style = CometChatImageBubbleStyle.incoming()
 * )
 * ```
 *
 * @param message The [MediaMessage] containing image attachment(s)
 * @param alignment The bubble alignment (LEFT, RIGHT, or CENTER)
 * @param modifier Modifier for the bubble container
 * @param layoutDirection This component's direction: `null`/AUTO inherits (enclosing kit component, else the global UIKitSettings direction, else the app); LTR/RTL force it
 * @param style Style configuration for the bubble appearance
 * @param onImageClick Callback when an image is clicked (index, attachment)
 * @param onMoreClick Callback when the "+N" overlay is clicked (all attachments)
 * @param onLongClick Callback when the bubble is long-pressed (propagates to parent message bubble)
 */
private const val MAX_VISIBLE_ITEMS = 4

@OptIn(ExperimentalFoundationApi::class)
@Composable
public fun CometChatImageBubble(
    message: MediaMessage,
    alignment: UIKitConstants.MessageBubbleAlignment,
    modifier: Modifier = Modifier,
    style: CometChatImageBubbleStyle = when (alignment) {
        UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatImageBubbleStyle.outgoing()
        else -> CometChatImageBubbleStyle.incoming()
    },
    caption: String? = message.caption,
    textFormatters: List<CometChatTextFormatter> = emptyList(),
    onImageClick: ((Int, Attachment) -> Unit)? = null,
    onMoreClick: ((List<Attachment>) -> Unit)? = null,
    layoutDirection: CometChatLayoutDirection? = null,
    onLongClick: (() -> Unit)? = null
) {
    CometChatDirectionRoot(layoutDirection) {
        // Extract attachments from message
        val attachments = remember(message.id) {
            extractAttachments(message)
        }
        val cdHoist2 = stringResource(R.string.cometchat_a11y_image_message_with_image_s, attachments.size)

        // Extract local file path from metadata (for in-progress uploads)
        val localFilePath = remember(message.id) {
            getLocalFilePathFromMetadata(message)
        }

        // Extract thumbnail URL from metadata (for completed uploads)
        val thumbnailUrl = remember(message.id) {
            extractThumbnailUrlFromMetadata(message)
        }

        // Debug logging
        CometChatLogger.d(TAG, "=== CometChatImageBubble Debug ===")
        CometChatLogger.d(TAG, "Message ID: ${message.id}")
        CometChatLogger.d(TAG, "Attachments count: ${attachments.size}")
        CometChatLogger.d(TAG, "Local file path: $localFilePath")
        CometChatLogger.d(TAG, "Thumbnail URL from metadata: $thumbnailUrl")
        CometChatLogger.d(TAG, "Attachment URL: ${attachments.firstOrNull()?.fileUrl}")
        CometChatLogger.d(TAG, "Metadata: ${message.metadata}")

        Column(
            modifier = modifier
                .width(240.dp)
                .padding(start = 4.dp, top = 4.dp, end = 4.dp)
                .semantics {
                    contentDescription = cdHoist2
                }
        ) {
            when {
                attachments.isEmpty() -> {
                    // No attachments yet — message may be in-progress (uploading).
                    // Use the local file path for preview if available.
                    val previewUrl = localFilePath ?: message.file?.absolutePath ?: ""
                    SingleImageView(
                        url = previewUrl,
                        style = style,
                        onClick = { },
                        onLongClick = onLongClick
                    )
                }
                attachments.size == 1 -> {
                    // Java flow (MessageBubbleUtils):
                    // 1. Local file from metadata "path" → if exists, use it
                    // 2. attachment.fileUrl (primary URL)
                    // 3. If no local file AND thumbnail exists → override with thumbnail
                // Offline (G9): local path → URL → placeholder. Null when offline is off: today's path.
                // Re-resolve when the connection comes back (G9).
                val mediaEpoch by MediaSourceResolver.connectionEpoch.collectAsState()
                val offlineSource = remember(message, message.attachment?.localPath, mediaEpoch) {
                    MediaSourceResolver.resolve(message.attachment)
                }
                if (offlineSource is MediaSource.Placeholder) {
                    OfflineMediaPlaceholderBox(
                        placeholder = offlineSource,
                        onClick = { message.attachment?.let { MediaSourceResolver.download(it) { } } },
                        onLongClick = onLongClick
                    )
                } else {
                    val offlineLocalPath = (offlineSource as? MediaSource.Local)?.path ?: localFilePath
                    val attachmentUrl = attachments[0].fileUrl ?: ""
                    val effectiveUrl = when {
                        offlineLocalPath != null -> offlineLocalPath
                        thumbnailUrl != null -> thumbnailUrl
                        else -> attachmentUrl
                    }
                    // Fallback: if thumbnail URL fails (403), retry with attachment URL
                    val fallbackUrl = if (offlineLocalPath == null && thumbnailUrl != null) attachmentUrl else null
                    // Offline (G9, BEH-MEDIA-13): when the URL fails after that fallback, ask the
                    // SDK to download once. Null when offline is off or a local file is shown.
                    val recovery = remember(offlineSource, offlineLocalPath) {
                        if (offlineLocalPath != null) null else MediaLoadRecovery.forSource(offlineSource, message.attachment)
                    }
                
                    CometChatLogger.d(TAG, "=== SingleImageView URL Resolution ===")
                    CometChatLogger.d(TAG, "Local file path: $localFilePath")
                    CometChatLogger.d(TAG, "Thumbnail URL from metadata: $thumbnailUrl")
                    CometChatLogger.d(TAG, "Attachment URL: $attachmentUrl")
                    CometChatLogger.d(TAG, "Effective URL: $effectiveUrl")
                    CometChatLogger.d(TAG, "Fallback URL: $fallbackUrl")
                
                    SingleImageView(
                        url = effectiveUrl,
                        fallbackUrl = fallbackUrl,
                        recovery = recovery,
                        style = style,
                        onClick = { onImageClick?.invoke(0, attachments[0]) },
                        onLongClick = onLongClick
                    )
                }
            }
                else -> {
                    // Multiple images - grid layout
                    ImageGrid(
                        attachments = attachments,
                        style = style,
                        onImageClick = onImageClick,
                        onMoreClick = onMoreClick,
                        onLongClick = onLongClick
                    )
                }
            }

            // Caption — same formatter + block markdown pipeline as the text bubble (see
            // MarkdownSegments), so mentions, rich text and code/quote/list blocks all render.
            if (!caption.isNullOrEmpty()) {
                val formatted = rememberCaptionFormatterOutput(caption, message, alignment, textFormatters)
                MarkdownSegments(
                    sourceText = formatted?.text ?: caption,
                    formattedText = formatted,
                    textStyle = style.captionTextStyle,
                    textColor = style.captionTextColor,
                    linkColor = style.captionTextColor,
                    isOutgoing = alignment == UIKitConstants.MessageBubbleAlignment.RIGHT,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
                if (message.editedAt > 0) {
                    Text(
                        text = stringResource(R.string.cometchat_edited),
                        style = CometChatTheme.typography.caption2Regular,
                        color = style.captionTextColor,
                        modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
                    )
                }
            }
        }
    }
}

/**
 * Extracts attachments from a MediaMessage.
 * Checks both the single attachment and metadata for multiple attachments.
 */
private fun extractAttachments(message: MediaMessage): List<Attachment> {
    // First check metadata for multiple attachments
    val metadataAttachments = extractAttachmentsFromMetadata(message)
    if (metadataAttachments != null && metadataAttachments.isNotEmpty()) {
        return metadataAttachments
    }

    // Fall back to single attachment
    val attachment = message.attachment
    return if (attachment != null) listOf(attachment) else emptyList()
}

/**
 * Extracts multiple attachments from message metadata if available.
 */
private fun extractAttachmentsFromMetadata(message: MediaMessage): List<Attachment>? {
    return try {
        val metadata = message.metadata ?: return null
        if (metadata.has("attachments")) {
            val attachmentsArray = metadata.getJSONArray("attachments")
            val result = mutableListOf<Attachment>()
            for (i in 0 until attachmentsArray.length()) {
                val attachmentJson = attachmentsArray.getJSONObject(i)
                val attachment = Attachment().apply {
                    fileUrl = attachmentJson.optString("url", "")
                    fileName = attachmentJson.optString("fileName", "")
                    fileExtension = attachmentJson.optString("extension", "")
                    fileMimeType = attachmentJson.optString("mimeType", "")
                    fileSize = attachmentJson.optLong("size", 0).toInt()
                }
                result.add(attachment)
            }
            if (result.isNotEmpty()) result else null
        } else null
    } catch (e: Exception) {
        null
    }
}

/**
 * Extracts the thumbnail URL from the message metadata if available.
 * Looks for the thumbnail-generation extension at:
 * metadata.@injected.extensions.thumbnail-generation.url_medium
 *
 * @param message The MediaMessage to extract thumbnail URL from
 * @return The thumbnail URL if found, null otherwise
 */
private fun extractThumbnailUrlFromMetadata(message: MediaMessage): String? {
    return try {
        val metadata = message.metadata ?: return null
        val injected = metadata.optJSONObject("@injected") ?: return null
        val extensions = injected.optJSONObject("extensions") ?: return null
        val thumbnailGeneration = extensions.optJSONObject("thumbnail-generation") ?: return null
        val urlMedium = thumbnailGeneration.optString("url_medium", null)
        if (urlMedium.isNullOrEmpty()) null else sanitizeUrl(urlMedium)
    } catch (e: Exception) {
        null
    }
}

/**
 * Sanitizes a URL by removing the `fat` (File Access Token) parameter.
 * The CometChat SDK appends a `fat=` token to CloudFront-signed thumbnail URLs,
 * which invalidates the CloudFront signature and causes HTTP 403 errors.
 * Since CloudFront signed URLs already contain their own authentication
 * (Signature + Key-Pair-Id), the `fat` parameter is redundant and must be removed.
 */
private fun sanitizeUrl(url: String): String {
    // Remove &fat=... from the URL (everything after &fat= to the end)
    val fatIndex = url.indexOf("&fat=")
    if (fatIndex > 0) return url.substring(0, fatIndex)
    // Also handle ?fat= (in case it's the only query param, though unlikely for thumbnails)
    val fatIndex2 = url.indexOf("?fat=")
    if (fatIndex2 > 0) return url.substring(0, fatIndex2)
    return url
}

/**
 * Extracts the local file path from the message metadata if available.
 * The local file path is stored in metadata.path during upload.
 *
 * @param message The MediaMessage to extract local file path from
 * @return The local file path if found and file exists, null otherwise
 */
private fun getLocalFilePathFromMetadata(message: MediaMessage): String? {
    return try {
        val metadata = message.metadata ?: return null
        val path = metadata.optString("path", null)
        if (path.isNullOrEmpty()) return null
        val file = java.io.File(path)
        if (file.exists()) path else null
    } catch (e: Exception) {
        null
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SingleImageView(
    url: String,
    style: CometChatImageBubbleStyle,
    onClick: () -> Unit,
    fallbackUrl: String? = null,
    onLongClick: (() -> Unit)? = null,
    recovery: MediaLoadRecovery? = null
) {
    var useFallback by remember(url) { mutableStateOf(false) }
    val effectiveUrl = if (useFallback && !fallbackUrl.isNullOrEmpty()) fallbackUrl else url
    
    CometChatLogger.d(TAG, "SingleImageView loading URL: $effectiveUrl (useFallback=$useFallback)")
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(224.dp)
            .mediaStroke(style.imageStrokeWidth, style.imageStrokeColor, style.imageCornerRadius)
            .clip(RoundedCornerShape(style.imageCornerRadius))
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(LocalContext.current).withKitDefaults()
                .data(effectiveUrl)
                .crossfade(true)
                .listener(
                    onStart = { CometChatLogger.d(TAG, "Coil: Started loading: $effectiveUrl") },
                    onSuccess = { _, _ -> CometChatLogger.d(TAG, "Coil: Successfully loaded: $effectiveUrl") },
                    onError = { _, result ->
                        CometChatLogger.e(TAG, "Coil: Failed to load: $effectiveUrl, error: ${result.throwable}")
                        if (!useFallback && !fallbackUrl.isNullOrEmpty()) {
                            CometChatLogger.d(TAG, "Coil: Switching to fallback URL: $fallbackUrl")
                            useFallback = true
                        } else {
                            // Fallback exhausted (G9): ask the SDK to download once; offline on only.
                            recovery?.onFileUrlFailed()
                        }
                    }
                )
                .build(),
            contentDescription = stringResource(R.string.cometchat_a11y_image),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            loading = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp),
                        color = style.progressIndicatorColor
                    )
                }
            },
            error = {
                // Only show error if fallback also failed or no fallback available
                if (useFallback || fallbackUrl.isNullOrEmpty()) {
                    CometChatLogger.e(TAG, "SubcomposeAsyncImage error state for URL: $effectiveUrl (fallback exhausted)")
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(CometChatTheme.colorScheme.backgroundColor3),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.cometchat_failed_to_load),
                            style = CometChatTheme.typography.caption1Regular,
                            color = CometChatTheme.colorScheme.textColorTertiary
                        )
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ImageGrid(
    attachments: List<Attachment>,
    style: CometChatImageBubbleStyle,
    onImageClick: ((Int, Attachment) -> Unit)?,
    onMoreClick: ((List<Attachment>) -> Unit)?,
    onLongClick: (() -> Unit)? = null
) {
    val visibleCount = minOf(attachments.size, MAX_VISIBLE_ITEMS)
    val hasMore = attachments.size > MAX_VISIBLE_ITEMS
    val moreCount = attachments.size - MAX_VISIBLE_ITEMS

    Column(
        verticalArrangement = Arrangement.spacedBy(style.gridSpacing)
    ) {
        when (visibleCount) {
            2 -> {
                // 2 images: side by side
                Row(
                    horizontalArrangement = Arrangement.spacedBy(style.gridSpacing),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GridImageItem(
                        attachment = attachments[0],
                        index = 0,
                        style = style,
                        modifier = Modifier.weight(1f),
                        onClick = { onImageClick?.invoke(0, attachments[0]) },
                        onLongClick = onLongClick
                    )
                    GridImageItem(
                        attachment = attachments[1],
                        index = 1,
                        style = style,
                        modifier = Modifier.weight(1f),
                        onClick = { onImageClick?.invoke(1, attachments[1]) },
                        onLongClick = onLongClick
                    )
                }
            }
            3 -> {
                // 3 images: 2 on top, 1 on bottom
                Row(
                    horizontalArrangement = Arrangement.spacedBy(style.gridSpacing),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GridImageItem(
                        attachment = attachments[0],
                        index = 0,
                        style = style,
                        modifier = Modifier.weight(1f),
                        onClick = { onImageClick?.invoke(0, attachments[0]) },
                        onLongClick = onLongClick
                    )
                    GridImageItem(
                        attachment = attachments[1],
                        index = 1,
                        style = style,
                        modifier = Modifier.weight(1f),
                        onClick = { onImageClick?.invoke(1, attachments[1]) },
                        onLongClick = onLongClick
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(style.gridSpacing),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GridImageItem(
                        attachment = attachments[2],
                        index = 2,
                        style = style,
                        modifier = Modifier.weight(1f),
                        onClick = { onImageClick?.invoke(2, attachments[2]) },
                        onLongClick = onLongClick
                    )
                    // Empty space for symmetry
                    Box(modifier = Modifier.weight(1f))
                }
            }
            else -> {
                // 4+ images: 2x2 grid
                Row(
                    horizontalArrangement = Arrangement.spacedBy(style.gridSpacing),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GridImageItem(
                        attachment = attachments[0],
                        index = 0,
                        style = style,
                        modifier = Modifier.weight(1f),
                        onClick = { onImageClick?.invoke(0, attachments[0]) },
                        onLongClick = onLongClick
                    )
                    GridImageItem(
                        attachment = attachments[1],
                        index = 1,
                        style = style,
                        modifier = Modifier.weight(1f),
                        onClick = { onImageClick?.invoke(1, attachments[1]) },
                        onLongClick = onLongClick
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(style.gridSpacing),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GridImageItem(
                        attachment = attachments[2],
                        index = 2,
                        style = style,
                        modifier = Modifier.weight(1f),
                        onClick = { onImageClick?.invoke(2, attachments[2]) },
                        onLongClick = onLongClick
                    )
                    // Last item with potential "+N" overlay
                    GridImageItem(
                        attachment = attachments[3],
                        index = 3,
                        style = style,
                        modifier = Modifier.weight(1f),
                        showMoreOverlay = hasMore,
                        moreCount = moreCount,
                        onClick = {
                            if (hasMore) {
                                onMoreClick?.invoke(attachments)
                            } else {
                                onImageClick?.invoke(3, attachments[3])
                            }
                        },
                        onLongClick = onLongClick
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GridImageItem(
    attachment: Attachment,
    index: Int,
    style: CometChatImageBubbleStyle,
    modifier: Modifier = Modifier,
    showMoreOverlay: Boolean = false,
    moreCount: Int = 0,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .mediaStroke(style.imageStrokeWidth, style.imageStrokeColor, style.imageCornerRadius)
            .clip(RoundedCornerShape(style.imageCornerRadius))
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(LocalContext.current).withKitDefaults()
                .data(attachment.fileUrl ?: "")
                .crossfade(true)
                .build(),
            contentDescription = stringResource(R.string.cometchat_a11y_image_2, index + 1),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            loading = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = style.progressIndicatorColor,
                        strokeWidth = 2.dp
                    )
                }
            },
            error = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CometChatTheme.colorScheme.backgroundColor3),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "!",
                        style = CometChatTheme.typography.bodyMedium,
                        color = CometChatTheme.colorScheme.textColorTertiary
                    )
                }
            }
        )

        // "+N" overlay for more images
        if (showMoreOverlay && moreCount > 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(style.moreOverlayBackgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = moreCount.toPlusCount(),
                    style = style.moreOverlayTextStyle,
                    color = style.moreOverlayTextColor
                )
            }
        }
    }
}

/**
 * Overload for displaying image bubble with a list of attachments directly.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
public fun CometChatImageBubble(
    attachments: List<Attachment>,
    alignment: UIKitConstants.MessageBubbleAlignment,
    modifier: Modifier = Modifier,
    style: CometChatImageBubbleStyle = when (alignment) {
        UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatImageBubbleStyle.outgoing()
        else -> CometChatImageBubbleStyle.incoming()
    },
    caption: String? = null,
    onImageClick: ((Int, Attachment) -> Unit)? = null,
    onMoreClick: ((List<Attachment>) -> Unit)? = null,
    layoutDirection: CometChatLayoutDirection? = null,
    onLongClick: (() -> Unit)? = null
) {
    CometChatDirectionRoot(layoutDirection) {
        val cdHoist1 = stringResource(R.string.cometchat_a11y_image_message_with_image_s, attachments.size)
        Column(
            modifier = modifier
                .widthIn(max = style.maxGridWidth)
                .semantics {
                    contentDescription = cdHoist1
                }
        ) {
            when {
                attachments.isEmpty() -> {
                    SingleImageView(
                        url = "",
                        style = style,
                        onClick = { },
                        onLongClick = onLongClick
                    )
                }
                attachments.size == 1 -> {
                    SingleImageView(
                        url = attachments[0].fileUrl ?: "",
                        style = style,
                        onClick = { onImageClick?.invoke(0, attachments[0]) },
                        onLongClick = onLongClick
                    )
                }
                else -> {
                    ImageGrid(
                        attachments = attachments,
                        style = style,
                        onImageClick = onImageClick,
                        onMoreClick = onMoreClick,
                        onLongClick = onLongClick
                    )
                }
            }

            if (!caption.isNullOrEmpty()) {
                Text(
                    text = caption,
                    style = style.captionTextStyle,
                    color = style.captionTextColor,
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 8.dp
                    )
                )
            }
        }
    }
}

/**
 * The 6.3.0 signature, kept for binary compatibility (6.4.0 added `layoutDirection`).
 */
@Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
@OptIn(ExperimentalFoundationApi::class)
@Composable
public fun CometChatImageBubble(
    message: MediaMessage,
    alignment: UIKitConstants.MessageBubbleAlignment,
    modifier: Modifier = Modifier,
    style: CometChatImageBubbleStyle = when (alignment) { UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatImageBubbleStyle.outgoing() else -> CometChatImageBubbleStyle.incoming() },
    caption: String? = message.caption,
    textFormatters: List<CometChatTextFormatter> = emptyList(),
    onImageClick: ((Int, Attachment) -> Unit)? = null,
    onMoreClick: ((List<Attachment>) -> Unit)? = null,
    onLongClick: (() -> Unit)? = null
) {
    CometChatImageBubble(
        message = message,
        alignment = alignment,
        modifier = modifier,
        style = style,
        caption = caption,
        textFormatters = textFormatters,
        onImageClick = onImageClick,
        onMoreClick = onMoreClick,
        onLongClick = onLongClick
    )
}

/**
 * The 6.3.0 signature, kept for binary compatibility (6.4.0 added `layoutDirection`).
 */
@Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
@OptIn(ExperimentalFoundationApi::class)
@Composable
public fun CometChatImageBubble(
    attachments: List<Attachment>,
    alignment: UIKitConstants.MessageBubbleAlignment,
    modifier: Modifier = Modifier,
    style: CometChatImageBubbleStyle = when (alignment) { UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatImageBubbleStyle.outgoing() else -> CometChatImageBubbleStyle.incoming() },
    caption: String? = null,
    onImageClick: ((Int, Attachment) -> Unit)? = null,
    onMoreClick: ((List<Attachment>) -> Unit)? = null,
    onLongClick: (() -> Unit)? = null
) {
    CometChatImageBubble(
        attachments = attachments,
        alignment = alignment,
        modifier = modifier,
        style = style,
        caption = caption,
        onImageClick = onImageClick,
        onMoreClick = onMoreClick,
        onLongClick = onLongClick
    )
}
