package com.cometchat.uikit.compose.presentation.shared.mediarecorder

import com.cometchat.uikit.compose.presentation.shared.snackbar.kitSnackbarHost
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cometchat.uikit.compose.theme.CometChatTheme

/**
 * Example usage of CometChatMediaRecorder component
 */
@Composable
public fun MediaRecorderExample(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val kitSnackbar = kitSnackbarHost()
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "CometChat Media Recorder",
            style = CometChatTheme.typography.heading2Bold,
            color = CometChatTheme.colorScheme.textColorPrimary,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        
        CometChatMediaRecorder(
            modifier = Modifier.fillMaxWidth(),
            onClose = {
                kitSnackbar.show("Recording cancelled")
            },
            onSubmit = { file, ctx ->
                if (file != null) {
                    kitSnackbar.show("Recording submitted: ${file.name}")
                } else {
                    kitSnackbar.show("No recording to submit")
                }
            }
        )
    }
}

/**
 * Preview for MediaRecorderExample
 */
@Preview(showBackground = true)
@Composable
public fun MediaRecorderExamplePreview() {
    CometChatTheme {
        MediaRecorderExample()
    }
}

/**
 * Customized MediaRecorder with custom colors
 */
@Composable
public fun CustomMediaRecorderExample(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val kitSnackbar = kitSnackbarHost()
    
    CometChatMediaRecorder(
        modifier = modifier,
        style = MediaRecorderStyle(
            backgroundColor = CometChatTheme.colorScheme.backgroundColor2,
            recordingIconBackgroundColor = CometChatTheme.colorScheme.primary,
            recordingIconTint = CometChatTheme.colorScheme.colorWhite,
            startIconTint = CometChatTheme.colorScheme.errorColor,
            sendIconTint = CometChatTheme.colorScheme.primary,
            cornerRadius = 12.dp,
            strokeWidth = 2.dp
        ),
        onClose = {
            // Handle close action
            kitSnackbar.show("Recording cancelled")
        },
        onSubmit = { file, ctx ->
            // Handle submit action
            file?.let {
                // Process the recorded file
                kitSnackbar.show("Processing audio file: ${it.absolutePath}", long = true)
            }
        }
    )
}

/**
 * Preview for CustomMediaRecorderExample
 */
@Preview(showBackground = true)
@Composable
public fun CustomMediaRecorderExamplePreview() {
    CometChatTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            CustomMediaRecorderExample(
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}