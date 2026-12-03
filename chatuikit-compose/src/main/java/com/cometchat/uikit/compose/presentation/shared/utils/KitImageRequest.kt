package com.cometchat.uikit.compose.presentation.shared.utils

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import coil.request.ImageRequest

/**
 * Whether the kit's Coil requests may decode into hardware bitmaps on [sdkInt].
 *
 * On Android 8.x (API 26–27) decoding into a hardware bitmap crashes the app natively inside
 * `BitmapFactory` (SIGSEGV in `android::bitmap::createBitmap`), so any chat with an image message
 * closed the app. The kits support API 26 since ENG-58022; hardware bitmaps stay on from
 * Android 9 (API 28, the previous minSdk), so nothing changes there.
 */
internal fun allowHardwareBitmaps(sdkInt: Int = Build.VERSION.SDK_INT): Boolean =
    sdkInt >= Build.VERSION_CODES.P

/** Applies the kit's decoding defaults (see [allowHardwareBitmaps]) to a Coil request. */
internal fun ImageRequest.Builder.withKitDefaults(): ImageRequest.Builder =
    allowHardware(allowHardwareBitmaps())

/**
 * Wraps a bare Coil model (URL, Uri, File, …) in a request with the kit's decoding defaults.
 * An [ImageRequest] keeps its own settings and only gets the defaults added; null stays null.
 */
@Composable
internal fun rememberKitImageModel(data: Any?): Any? {
    val context = LocalContext.current
    return remember(data, context) {
        when (data) {
            null -> null
            is ImageRequest -> data.newBuilder().withKitDefaults().build()
            else -> ImageRequest.Builder(context).data(data).withKitDefaults().build()
        }
    }
}
