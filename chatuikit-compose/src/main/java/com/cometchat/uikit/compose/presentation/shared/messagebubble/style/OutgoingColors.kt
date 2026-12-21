package com.cometchat.uikit.compose.presentation.shared.messagebubble.style

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import kotlin.reflect.KProperty1

/**
 * This per-type style as drawn on the outgoing side's default background.
 *
 * A style built with `default(...)` can't know which side it will be drawn on, so it carries neutral
 * colours meant for a light bubble. Each colour the app left out becomes the one the type's `outgoing()`
 * style uses; a colour the app set is kept.
 */
@Composable
internal fun CometChatMessageBubbleStyle.withOutgoingColors(): CometChatMessageBubbleStyle = when (this) {
    is CometChatTextBubbleStyle -> {
        val side = SideColors(this, CometChatTextBubbleStyle.outgoing())
        copy(
            textColor = side(CometChatTextBubbleStyle::textColor),
            linkColor = side(CometChatTextBubbleStyle::linkColor),
            translatedTextColor = side(CometChatTextBubbleStyle::translatedTextColor),
            linkPreviewBackgroundColor = side(CometChatTextBubbleStyle::linkPreviewBackgroundColor),
            linkPreviewLinkColor = side(CometChatTextBubbleStyle::linkPreviewLinkColor),
            defaultColors = side.defaults()
        )
    }
    is CometChatImageBubbleStyle -> {
        val side = SideColors(this, CometChatImageBubbleStyle.outgoing())
        copy(
            captionTextColor = side(CometChatImageBubbleStyle::captionTextColor),
            defaultColors = side.defaults()
        )
    }
    is CometChatVideoBubbleStyle -> {
        val side = SideColors(this, CometChatVideoBubbleStyle.outgoing())
        copy(
            captionTextColor = side(CometChatVideoBubbleStyle::captionTextColor),
            playIconBackgroundColor = side(CometChatVideoBubbleStyle::playIconBackgroundColor),
            defaultColors = side.defaults()
        )
    }
    is CometChatAudioBubbleStyle -> {
        val side = SideColors(this, CometChatAudioBubbleStyle.outgoing())
        copy(
            playedBarColor = side(CometChatAudioBubbleStyle::playedBarColor),
            unplayedBarColor = side(CometChatAudioBubbleStyle::unplayedBarColor),
            durationTextColor = side(CometChatAudioBubbleStyle::durationTextColor),
            audioWaveColor = side(CometChatAudioBubbleStyle::audioWaveColor),
            subtitleTextColor = side(CometChatAudioBubbleStyle::subtitleTextColor),
            defaultColors = side.defaults()
        )
    }
    is CometChatFileBubbleStyle -> {
        val side = SideColors(this, CometChatFileBubbleStyle.outgoing())
        copy(
            titleTextColor = side(CometChatFileBubbleStyle::titleTextColor),
            subtitleTextColor = side(CometChatFileBubbleStyle::subtitleTextColor),
            downloadIconTint = side(CometChatFileBubbleStyle::downloadIconTint),
            defaultColors = side.defaults()
        )
    }
    is CometChatDeleteBubbleStyle -> {
        val side = SideColors(this, CometChatDeleteBubbleStyle.outgoing())
        copy(
            textColor = side(CometChatDeleteBubbleStyle::textColor),
            iconTint = side(CometChatDeleteBubbleStyle::iconTint),
            defaultColors = side.defaults()
        )
    }
    is CometChatPollBubbleStyle -> {
        val side = SideColors(this, CometChatPollBubbleStyle.outgoing())
        copy(
            titleTextColor = side(CometChatPollBubbleStyle::titleTextColor),
            optionTextColor = side(CometChatPollBubbleStyle::optionTextColor),
            selectedRadioButtonStrokeColor = side(CometChatPollBubbleStyle::selectedRadioButtonStrokeColor),
            selectedIconTint = side(CometChatPollBubbleStyle::selectedIconTint),
            unselectedRadioButtonStrokeColor = side(CometChatPollBubbleStyle::unselectedRadioButtonStrokeColor),
            unselectedIconTint = side(CometChatPollBubbleStyle::unselectedIconTint),
            progressColor = side(CometChatPollBubbleStyle::progressColor),
            progressBackgroundColor = side(CometChatPollBubbleStyle::progressBackgroundColor),
            voteCountTextColor = side(CometChatPollBubbleStyle::voteCountTextColor),
            defaultColors = side.defaults()
        )
    }
    is CometChatCollaborativeBubbleStyle -> {
        val side = SideColors(this, CometChatCollaborativeBubbleStyle.outgoing())
        copy(
            titleTextColor = side(CometChatCollaborativeBubbleStyle::titleTextColor),
            subtitleTextColor = side(CometChatCollaborativeBubbleStyle::subtitleTextColor),
            iconTint = side(CometChatCollaborativeBubbleStyle::iconTint),
            buttonTextColor = side(CometChatCollaborativeBubbleStyle::buttonTextColor),
            separatorColor = side(CometChatCollaborativeBubbleStyle::separatorColor),
            defaultColors = side.defaults()
        )
    }
    is CometChatMeetCallBubbleStyle -> {
        val side = SideColors(this, CometChatMeetCallBubbleStyle.outgoing())
        copy(
            titleTextColor = side(CometChatMeetCallBubbleStyle::titleTextColor),
            subtitleTextColor = side(CometChatMeetCallBubbleStyle::subtitleTextColor),
            joinButtonTextColor = side(CometChatMeetCallBubbleStyle::joinButtonTextColor),
            defaultColors = side.defaults()
        )
    }
    else -> this
}

/** The colours of [style] on the side whose own style is [outgoing]: the app's as given, the others from that side. */
private class SideColors<S : CometChatMessageBubbleStyle>(private val style: S, private val outgoing: S) {
    private val replaced = HashMap<String, Color>()

    operator fun invoke(color: KProperty1<S, Color>): Color =
        if (style.isDefault(color)) color.get(outgoing).also { replaced[color.name] = it } else color.get(style)

    fun defaults(): DefaultColors = DefaultColors(replaced)
}
