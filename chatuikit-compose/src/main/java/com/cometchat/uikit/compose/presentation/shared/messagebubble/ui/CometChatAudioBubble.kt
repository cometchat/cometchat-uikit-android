package com.cometchat.uikit.compose.presentation.shared.messagebubble.ui

import com.cometchat.uikit.compose.presentation.shared.utils.digitsLocale
import com.cometchat.uikit.compose.presentation.shared.layoutdirection.CometChatMediaLtr
import com.cometchat.uikit.compose.presentation.shared.layoutdirection.CometChatDirectionRoot
import com.cometchat.uikit.core.CometChatLayoutDirection
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cometchat.chat.models.Attachment
import com.cometchat.chat.models.MediaMessage
import com.cometchat.uikit.compose.R
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatAudioBubbleStyle
import com.cometchat.uikit.core.utils.MediaSource
import com.cometchat.uikit.core.utils.MediaSourceResolver
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.utils.AudioBubbleStateManager
import com.cometchat.uikit.core.utils.CometChatLogger
import com.cometchat.uikit.core.utils.PlayState
import com.cometchat.uikit.core.utils.WaveformUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import com.cometchat.uikit.compose.presentation.shared.utils.currentDigitsLocale

private const val TAG = "AudioBubble"
private const val BAR_COUNT = 28
private const val POLL_INTERVAL_MS = 50L

@Composable
public fun CometChatAudioBubble(
    message: MediaMessage,
    alignment: UIKitConstants.MessageBubbleAlignment,
    modifier: Modifier = Modifier,
    style: CometChatAudioBubbleStyle = when (alignment) {
        UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatAudioBubbleStyle.outgoing()
        else -> CometChatAudioBubbleStyle.incoming()
    },
    layoutDirection: CometChatLayoutDirection? = null,
    onLongClick: (() -> Unit)? = null
) {
    CometChatDirectionRoot(layoutDirection) {
        val audioUrl = message.attachment?.fileUrl ?: ""
        val messageId = message.id.toInt()
        val fileName = message.attachment?.fileName ?: "audio_${messageId}.m4a"
        val fileSize = message.attachment?.fileSize ?: 0
        // Offline (G9): local path → URL → placeholder. Null when offline is off: today's path.
        // Re-resolve when the connection comes back (G9).
        val mediaEpoch by MediaSourceResolver.connectionEpoch.collectAsState()
        val offlineSource = remember(message, message.attachment?.localPath, mediaEpoch) {
            MediaSourceResolver.resolve(message.attachment)
        }
        CometChatAudioBubbleContent(
            audioUrl, messageId, fileName, fileSize, style, alignment, onLongClick, modifier,
            offlineSource = offlineSource, offlineAttachment = message.attachment
        )
    }
}

@Composable
public fun CometChatAudioBubble(
    audioUrl: String, fileSize: Int,
    alignment: UIKitConstants.MessageBubbleAlignment,
    modifier: Modifier = Modifier,
    style: CometChatAudioBubbleStyle = when (alignment) {
        UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatAudioBubbleStyle.outgoing()
        else -> CometChatAudioBubbleStyle.incoming()
    },
    layoutDirection: CometChatLayoutDirection? = null,
    onLongClick: (() -> Unit)? = null
) {
    CometChatDirectionRoot(layoutDirection) {
        CometChatAudioBubbleContent(audioUrl, audioUrl.hashCode(), "audio_${audioUrl.hashCode()}.m4a", fileSize, style, alignment, onLongClick, modifier)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CometChatAudioBubbleContent(
    audioUrl: String, messageId: Int, fileName: String, fileSize: Int,
    style: CometChatAudioBubbleStyle,
    alignment: UIKitConstants.MessageBubbleAlignment,
    onLongClick: (() -> Unit)?, modifier: Modifier = Modifier,
    offlineSource: MediaSource? = null,
    offlineAttachment: Attachment? = null
) {
    val cdHoist1 = stringResource(R.string.cometchat_a11y_audio_message)
    val context = LocalContext.current
    val digits = currentDigitsLocale()
    val scope = rememberCoroutineScope()
    val (playedColor, unplayedColor) = resolveAudioWaveColors(style, audioBubbleAlignmentDefault(alignment))
    val durationColor = style.durationTextColor

    var waveformData by remember { mutableStateOf(WaveformUtils.generatePlaceholder(BAR_COUNT)) }
    var isDownloaded by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var progress by remember { mutableFloatStateOf(0f) }
    val offlineLocalPath = (offlineSource as? MediaSource.Local)?.path
    val offlinePlaceholder = offlineSource as? MediaSource.Placeholder
    val initialDisplayText = when {
        offlinePlaceholder != null -> offlineMediaCaption(context, offlinePlaceholder).replace("\n", " · ")
        fileSize > 0 -> formatFileSize(fileSize, digits)
        else -> "${formatDurationMs(0, digits)} / ${formatDurationMs(0, digits)}"
    }
    var durationText by remember { mutableStateOf(initialDisplayText) }

    val playbackState = remember(messageId) { AudioBubbleStateManager.getOrCreate(messageId, audioUrl, null) }
    var playState by remember { mutableStateOf(playbackState.playState) }
    var isInitializing by remember { mutableStateOf(playbackState.isInitializing) }

    LaunchedEffect(messageId, offlineLocalPath) {
        val cacheDir = context.externalCacheDir ?: context.cacheDir
        // Offline (G9): the SDK's downloaded copy plays in place of the kit's cache file.
        val offlineFile = offlineLocalPath?.let { File(it) }?.takeIf { it.exists() && it.length() > 0 }
        val cachedFile = offlineFile ?: File(cacheDir, "${messageId}_${fileName}")
        if (cachedFile.exists() && cachedFile.length() > 0) {
            isDownloaded = true
            playbackState.localPath = cachedFile.absolutePath
            waveformData = WaveformUtils.generateDeterministicWaveform(cachedFile.absolutePath, BAR_COUNT)
            playbackState.initFromFile(cachedFile.absolutePath, onError = {
                // Corrupt cache entry — evict it and fall back to the download flow on next tap.
                // The SDK's own offline copy is never deleted by the kit.
                if (cachedFile !== offlineFile) cachedFile.delete()
                isDownloaded = false
                durationText = initialDisplayText
            }) {
                durationText = "${formatDurationMs(0, digits)} / ${formatDurationMs(playbackState.totalDuration, digits)}"
            }
        } else if (audioUrl.isNotEmpty()) {
            waveformData = WaveformUtils.generateDeterministicWaveform(audioUrl, BAR_COUNT)
        }
        playState = playbackState.playState
        if (playbackState.totalDuration > 0) {
            durationText = "${formatDurationMs(playbackState.currentPosition, digits)} / ${formatDurationMs(playbackState.totalDuration, digits)}"
            progress = playbackState.progress
        }
    }

    LaunchedEffect(playState) {
        while (playState == PlayState.PLAYING) {
            playbackState.updatePosition()
            progress = playbackState.progress
            val pos = playbackState.currentPosition; val dur = playbackState.totalDuration
            durationText = "${formatDurationMs(pos, digits)} / ${formatDurationMs(dur, digits)}"
            playState = playbackState.playState
            delay(POLL_INTERVAL_MS)
        }
        if (playState == PlayState.STOPPED || playState == PlayState.PAUSED) {
            val dur = playbackState.totalDuration; val pos = playbackState.currentPosition
            if (dur > 0) { durationText = "${formatDurationMs(pos, digits)} / ${formatDurationMs(dur, digits)}"; progress = playbackState.progress }
        }
    }

    DisposableEffect(messageId) { onDispose { } }

    fun onPlayTap() {
        // Offline placeholder (G9): ask the SDK to download; MediaReady re-resolves the row.
        if (offlinePlaceholder != null && !isDownloaded) {
            offlineAttachment?.let { MediaSourceResolver.download(it) { } }
            return
        }
        if (!isDownloaded) {
            scope.launch {
                isDownloading = true; downloadProgress = 0f
                val cacheDir = context.externalCacheDir ?: context.cacheDir
                val targetFile = File(cacheDir, "${messageId}_${fileName}")
                val localPath = downloadFile(audioUrl, targetFile) { downloadProgress = it }
                isDownloading = false
                if (localPath != null) {
                    isDownloaded = true; playbackState.localPath = localPath
                    waveformData = WaveformUtils.generateDeterministicWaveform(localPath, BAR_COUNT)
                    isInitializing = true
                    playbackState.initFromFile(localPath, onError = {
                        File(localPath).delete()
                        isInitializing = false; isDownloaded = false
                        durationText = initialDisplayText
                    }) {
                        isInitializing = false
                        durationText = "${formatDurationMs(0, digits)} / ${formatDurationMs(playbackState.totalDuration, digits)}"
                        playbackState.play(); playState = PlayState.PLAYING
                    }
                }
            }
        } else {
            when (playbackState.playState) {
                PlayState.PLAYING -> { playbackState.pause(); playState = PlayState.PAUSED }
                else -> { playbackState.play(); playState = PlayState.PLAYING }
            }
        }
    }

    fun onSeek(seekProgress: Float) {
        playbackState.seekToProgress(seekProgress); progress = seekProgress
        val dur = playbackState.totalDuration; val pos = (dur * seekProgress).toLong()
        durationText = "${formatDurationMs(pos, digits)} / ${formatDurationMs(dur, digits)}"
    }

    // Media player row: left-to-right in every language and kit direction (ENG-41258).
    CometChatMediaLtr {
        Row(
            modifier = modifier.width(240.dp)
                .combinedClickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {}, onLongClick = onLongClick)
                .padding(start = 8.dp, end = 8.dp, top = 10.dp, bottom = 4.dp)
                .semantics { contentDescription = cdHoist1 },
            verticalAlignment = Alignment.CenterVertically
        ) {
            AudioBubblePlayPauseButton(playState, isDownloading, downloadProgress, isInitializing, ::onPlayTap, style.playIconTint, style.pauseIconTint, style.buttonBackgroundColor)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                SeekableWaveform(waveformData, progress, playedColor, unplayedColor, if (isDownloaded) ::onSeek else null, isDownloaded, height = 32.dp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = durationText, color = durationColor, style = style.durationTextStyle, fontSize = 12.sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun AudioBubblePlayPauseButton(
    playState: PlayState, isDownloading: Boolean, downloadProgress: Float, isInitializing: Boolean,
    onClick: () -> Unit, iconColor: androidx.compose.ui.graphics.Color, pauseIconColor: androidx.compose.ui.graphics.Color,
    backgroundColor: androidx.compose.ui.graphics.Color
) {
    val audioBubbleCd = when {
        isDownloading -> stringResource(R.string.cometchat_a11y_downloading)
        isInitializing -> stringResource(R.string.cometchat_a11y_loading_short)
        playState == PlayState.PLAYING -> stringResource(R.string.cometchat_a11y_pause)
        else -> stringResource(R.string.cometchat_a11y_play)
    }
    // 34dp circle with a 24dp glyph — matches the Views (kotlin) audio bubble button.
    Box(
        modifier = Modifier.size(34.dp).clip(CircleShape).background(backgroundColor)
            .then(if (!isDownloading && !isInitializing) Modifier.clickable(onClick = onClick) else Modifier)
            .semantics { contentDescription = audioBubbleCd },
        contentAlignment = Alignment.Center
    ) {
        when {
            isDownloading || isInitializing -> {
                if (isDownloading && downloadProgress > 0f) CircularProgressIndicator(progress = { downloadProgress }, modifier = Modifier.size(34.dp), strokeWidth = 3.dp, color = iconColor)
                else CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 3.dp, color = iconColor)
            }
            playState == PlayState.PLAYING -> Icon(painter = painterResource(id = R.drawable.cometchat_ic_pause), contentDescription = null, tint = pauseIconColor, modifier = Modifier.size(24.dp))
            else -> Icon(painter = painterResource(id = R.drawable.cometchat_play_icon), contentDescription = null, tint = iconColor, modifier = Modifier.size(24.dp))
        }
    }
}

/** The factory style for [alignment]; [resolveAudioWaveColors] compares against it. */
@Composable
internal fun audioBubbleAlignmentDefault(alignment: UIKitConstants.MessageBubbleAlignment): CometChatAudioBubbleStyle =
    when (alignment) {
        UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatAudioBubbleStyle.outgoing()
        else -> CometChatAudioBubbleStyle.incoming()
    }

/**
 * Played/unplayed waveform colours for [style]. A custom `audioWaveColor` colours the played
 * bars while `playedBarColor` is still the factory value, with unplayed bars at 50% alpha
 * unless `unplayedBarColor` is set too — the same mapping as the Views kit (ENG-58568).
 */
internal fun resolveAudioWaveColors(
    style: CometChatAudioBubbleStyle,
    defaults: CometChatAudioBubbleStyle
): Pair<Color, Color> {
    val useWaveColor = style.playedBarColor == defaults.playedBarColor &&
        style.audioWaveColor != defaults.audioWaveColor
    if (!useWaveColor) return style.playedBarColor to style.unplayedBarColor
    val unplayed = if (style.unplayedBarColor == defaults.unplayedBarColor) {
        style.audioWaveColor.copy(alpha = 0.5f)
    } else {
        style.unplayedBarColor
    }
    return style.audioWaveColor to unplayed
}

private suspend fun downloadFile(url: String, targetFile: File, onProgress: (Float) -> Unit): String? = withContext(Dispatchers.IO) {
    // Stream into a temp file and rename on completion — if the process dies mid-download, no
    // truncated file survives to pass the cache check and feed MediaPlayer a corrupt source.
    val tempFile = File(targetFile.parentFile, "${targetFile.name}.part")
    try {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000; connection.readTimeout = 15_000; connection.connect()
        if (connection.responseCode !in 200..299) { connection.disconnect(); return@withContext null }
        val totalBytes = connection.contentLength.toLong(); var downloaded = 0L
        connection.inputStream.use { input -> tempFile.outputStream().use { output ->
            val buffer = ByteArray(8192); var bytesRead: Int
            while (input.read(buffer).also { bytesRead = it } != -1) {
                output.write(buffer, 0, bytesRead); downloaded += bytesRead
                if (totalBytes > 0) withContext(Dispatchers.Main) { onProgress((downloaded.toFloat() / totalBytes).coerceIn(0f, 1f)) }
            }
        }}
        connection.disconnect()
        if (tempFile.length() > 0 && tempFile.renameTo(targetFile)) targetFile.absolutePath else { tempFile.delete(); null }
    } catch (e: Exception) { CometChatLogger.e(TAG, "Download failed: ${e.message}"); tempFile.delete(); null }
}

public fun formatDurationMs(ms: Long): String = formatDurationMs(ms, digitsLocale(Locale.getDefault()))

/** [formatDurationMs] in [locale]'s digits (Arabic-Indic in Arabic), including the zero clock. */
internal fun formatDurationMs(ms: Long, locale: Locale): String {
    if (ms <= 0) return String.format(locale, "%02d:%02d", 0, 0)
    val totalSeconds = ms / 1000; val minutes = (totalSeconds / 60).toInt(); val seconds = (totalSeconds % 60).toInt()
    return String.format(locale, "%02d:%02d", minutes, seconds)
}

private fun formatFileSize(bytes: Int, locale: Locale): String {
    return when {
        bytes <= 0 -> String.format(locale, "%d KB", 0)
        bytes < 1024 -> String.format(locale, "%d B", bytes)
        bytes < 1024 * 1024 -> String.format(locale, "%d KB", bytes / 1024)
        else -> String.format(locale, "%.1f MB", bytes / (1024.0 * 1024.0))
    }
}

/**
 * The 6.3.0 signature, kept for binary compatibility (6.4.0 added `layoutDirection`).
 */
@Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
@Composable
public fun CometChatAudioBubble(
    message: MediaMessage,
    alignment: UIKitConstants.MessageBubbleAlignment,
    modifier: Modifier = Modifier,
    style: CometChatAudioBubbleStyle = when (alignment) { UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatAudioBubbleStyle.outgoing() else -> CometChatAudioBubbleStyle.incoming() },
    onLongClick: (() -> Unit)? = null
) {
    CometChatAudioBubble(
        message = message,
        alignment = alignment,
        modifier = modifier,
        style = style,
        onLongClick = onLongClick
    )
}

/**
 * The 6.3.0 signature, kept for binary compatibility (6.4.0 added `layoutDirection`).
 */
@Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
@Composable
public fun CometChatAudioBubble(
    audioUrl: String,
    fileSize: Int,
    alignment: UIKitConstants.MessageBubbleAlignment,
    modifier: Modifier = Modifier,
    style: CometChatAudioBubbleStyle = when (alignment) { UIKitConstants.MessageBubbleAlignment.RIGHT -> CometChatAudioBubbleStyle.outgoing() else -> CometChatAudioBubbleStyle.incoming() },
    onLongClick: (() -> Unit)? = null
) {
    CometChatAudioBubble(
        audioUrl = audioUrl,
        fileSize = fileSize,
        alignment = alignment,
        modifier = modifier,
        style = style,
        onLongClick = onLongClick
    )
}
