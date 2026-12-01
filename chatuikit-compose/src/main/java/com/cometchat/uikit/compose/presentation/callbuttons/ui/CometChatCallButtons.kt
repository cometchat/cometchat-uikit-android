package com.cometchat.uikit.compose.presentation.callbuttons.ui

import com.cometchat.uikit.compose.presentation.shared.snackbar.kitSnackbarHost
import com.cometchat.uikit.compose.presentation.shared.layoutdirection.CometChatDirectionRoot
import com.cometchat.uikit.core.CometChatLayoutDirection
import android.view.View
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.Call
import com.cometchat.chat.exceptions.CometChatException
import com.cometchat.chat.models.BaseMessage
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.R
import com.cometchat.uikit.compose.presentation.callbuttons.style.CallButtonStyle
import com.cometchat.uikit.compose.presentation.callbuttons.style.CometChatCallButtonsStyle
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.factory.CometChatCallButtonsViewModelFactory
import com.cometchat.uikit.core.state.CallButtonsEvent
import com.cometchat.uikit.core.viewmodel.CometChatCallButtonsViewModel

/**
 * CometChatCallButtons is a composable that displays voice and video call buttons
 * for initiating calls with users or groups.
 *
 * @param modifier Modifier for the component
 * @param layoutDirection This component's direction: `null`/AUTO inherits (enclosing kit component, else the global UIKitSettings direction, else the app); LTR/RTL force it
 * @param viewModel Optional ViewModel instance. If not provided, a default one will be created.
 * @param style Style configuration for the call buttons
 * @param user The User to call (for 1-to-1 calls)
 * @param group The Group to call (for conference calls)
 * @param voiceCallButtonVisibility Visibility of the voice call button (View.VISIBLE, View.INVISIBLE, View.GONE)
 * @param videoCallButtonVisibility Visibility of the video call button (View.VISIBLE, View.INVISIBLE, View.GONE)
 * @param voiceButtonText Optional text for the voice call button
 * @param videoButtonText Optional text for the video call button
 * @param buttonTextVisibility Visibility of button text (View.VISIBLE or View.GONE)
 * @param buttonIconVisibility Visibility of button icons (View.VISIBLE or View.GONE)
 * @param onVoiceCallClick Custom click handler for voice call button. If set, overrides default behavior.
 * @param onVideoCallClick Custom click handler for video call button. If set, overrides default behavior.
 * @param onCallInitiated Callback when a user call is successfully initiated
 * @param onStartDirectCall Callback when a group call message is successfully sent
 * @param onError Callback when an error occurs
 */
@Composable
public fun CometChatCallButtons(
    modifier: Modifier = Modifier,
    viewModel: CometChatCallButtonsViewModel? = null,
    style: CometChatCallButtonsStyle = CometChatCallButtonsStyle.default(),

    // Entity configuration
    user: User? = null,
    group: Group? = null,

    // Button visibility
    voiceCallButtonVisibility: Int = View.VISIBLE,
    videoCallButtonVisibility: Int = View.VISIBLE,

    // Button text
    voiceButtonText: String? = null,
    videoButtonText: String? = null,
    buttonTextVisibility: Int = View.GONE,
    buttonIconVisibility: Int = View.VISIBLE,

    // Custom click handlers
    onVoiceCallClick: ((User?, Group?) -> Unit)? = null,
    onVideoCallClick: ((User?, Group?) -> Unit)? = null,

    // Callbacks
    onCallInitiated: ((Call) -> Unit)? = null,
    onStartDirectCall: ((BaseMessage) -> Unit)? = null,
    layoutDirection: CometChatLayoutDirection? = null,
    onError: ((CometChatException) -> Unit)? = null
) {
    CometChatDirectionRoot(layoutDirection) {
        val context = LocalContext.current
        val kitSnackbar = kitSnackbarHost()
        val actualViewModel = viewModel ?: viewModel(factory = CometChatCallButtonsViewModelFactory())
    
        // Set user or group
        LaunchedEffect(user) {
            user?.let { actualViewModel.setUser(it) }
        }

        LaunchedEffect(group) {
            group?.let { actualViewModel.setGroup(it) }
        }

        // Collect events
        LaunchedEffect(Unit) {
            actualViewModel.events.collect { event ->
                when (event) {
                    is CallButtonsEvent.CallInitiated -> {
                        if (onCallInitiated != null) {
                            // Custom callback provided - let the app handle it
                            onCallInitiated.invoke(event.call)
                        } else {
                            // No custom callback - automatically launch outgoing call screen.
                            // CometChatCallActivity guards against a double launch itself. A
                            // remembered "already launched" flag here was only reset by the old
                            // Chat SDK CallRejected event, so with ringing v2 every later call from
                            // the same open chat was placed without its outgoing screen.
                            com.cometchat.uikit.compose.calls.CometChatCallActivity.launchOutgoingCallScreen(
                                context,
                                event.call,
                                null
                            )
                        }
                    }
                    is CallButtonsEvent.StartDirectCall -> {
                        if (onStartDirectCall != null) {
                            // Custom callback provided - let the app handle it
                            onStartDirectCall.invoke(event.message)
                        } else {
                            // No custom callback - automatically launch conference call screen
                            com.cometchat.uikit.compose.calls.CometChatCallActivity.launchConferenceCallScreen(
                                context,
                                event.message,
                                null
                            )
                        }
                    }
                    is CallButtonsEvent.CallRejected -> Unit
                }
            }
        }

        // Collect errors
        LaunchedEffect(Unit) {
            actualViewModel.errorEvent.collect { exception ->
                val handler = onError
                if (handler != null) {
                    handler(exception)
                } else if (exception.code == UIKitConstants.CallErrorCodes.NO_INTERNET) {
                    // Without an app error handler an offline tap showed nothing (ENG-40540).
                    kitSnackbar.show(context.getString(com.cometchat.uikit.core.R.string.cometchat_call_no_internet))
                }
            }
        }

        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(style.marginBetweenButtons),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Voice Call Button
            if (voiceCallButtonVisibility == View.VISIBLE) {
                CallButton(
                    style = style.voiceCallButtonStyle,
                    text = voiceButtonText,
                    showText = buttonTextVisibility == View.VISIBLE,
                    showIcon = buttonIconVisibility == View.VISIBLE,
                    contentDescription = stringResource(R.string.cometchat_a11y_voice_call),
                    onClick = {
                        if (onVoiceCallClick != null) {
                            onVoiceCallClick.invoke(
                                actualViewModel.getUser(),
                                actualViewModel.getGroup()
                            )
                        } else {
                            actualViewModel.initiateCall(CometChatConstants.CALL_TYPE_AUDIO)
                        }
                    }
                )
            }

            // Video Call Button
            if (videoCallButtonVisibility == View.VISIBLE) {
                CallButton(
                    style = style.videoCallButtonStyle,
                    text = videoButtonText,
                    showText = buttonTextVisibility == View.VISIBLE,
                    showIcon = buttonIconVisibility == View.VISIBLE,
                    contentDescription = stringResource(R.string.cometchat_a11y_video_call),
                    onClick = {
                        if (onVideoCallClick != null) {
                            onVideoCallClick.invoke(
                                actualViewModel.getUser(),
                                actualViewModel.getGroup()
                            )
                        } else {
                            actualViewModel.initiateCall(CometChatConstants.CALL_TYPE_VIDEO)
                        }
                    }
                )
            }
        }
    }
}

/**
 * Internal composable for rendering an individual call button.
 */
@Composable
private fun CallButton(
    style: CallButtonStyle,
    text: String?,
    showText: Boolean,
    showIcon: Boolean,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clickable(onClick = onClick)
            .semantics {
                this.contentDescription = contentDescription
                this.role = Role.Button
            },
        shape = RoundedCornerShape(style.cornerRadius),
        color = style.backgroundColor,
        border = if (style.strokeWidth > 0.dp) {
            BorderStroke(style.strokeWidth, style.strokeColor)
        } else null
    ) {
        Row(
            modifier = Modifier.padding(style.buttonPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (showIcon && style.icon != null) {
                Icon(
                    painter = style.icon,
                    contentDescription = null,
                    modifier = Modifier.size(style.iconSize),
                    tint = style.iconTint
                )
            }

            if (showText && !text.isNullOrEmpty()) {
                if (showIcon && style.icon != null) {
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = text,
                    color = style.textColor,
                    style = style.textStyle
                )
            }
        }
    }
}

/**
 * The 6.3.0 signature, kept for binary compatibility (6.4.0 added `layoutDirection`).
 */
@Deprecated("Kept for binary compatibility.", level = DeprecationLevel.HIDDEN)
@Composable
public fun CometChatCallButtons(
    modifier: Modifier = Modifier,
    viewModel: CometChatCallButtonsViewModel? = null,
    style: CometChatCallButtonsStyle = CometChatCallButtonsStyle.default(),
    user: User? = null,
    group: Group? = null,
    voiceCallButtonVisibility: Int = View.VISIBLE,
    videoCallButtonVisibility: Int = View.VISIBLE,
    voiceButtonText: String? = null,
    videoButtonText: String? = null,
    buttonTextVisibility: Int = View.GONE,
    buttonIconVisibility: Int = View.VISIBLE,
    onVoiceCallClick: ((User?, Group?) -> Unit)? = null,
    onVideoCallClick: ((User?, Group?) -> Unit)? = null,
    onCallInitiated: ((Call) -> Unit)? = null,
    onStartDirectCall: ((BaseMessage) -> Unit)? = null,
    onError: ((CometChatException) -> Unit)? = null
) {
    CometChatCallButtons(
        modifier = modifier,
        viewModel = viewModel,
        style = style,
        user = user,
        group = group,
        voiceCallButtonVisibility = voiceCallButtonVisibility,
        videoCallButtonVisibility = videoCallButtonVisibility,
        voiceButtonText = voiceButtonText,
        videoButtonText = videoButtonText,
        buttonTextVisibility = buttonTextVisibility,
        buttonIconVisibility = buttonIconVisibility,
        onVoiceCallClick = onVoiceCallClick,
        onVideoCallClick = onVideoCallClick,
        onCallInitiated = onCallInitiated,
        onStartDirectCall = onStartDirectCall,
        onError = onError
    )
}
