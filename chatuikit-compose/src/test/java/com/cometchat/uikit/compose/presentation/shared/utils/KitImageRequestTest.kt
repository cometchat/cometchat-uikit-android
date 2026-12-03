package com.cometchat.uikit.compose.presentation.shared.utils

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import coil.request.ImageRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * The kit's Coil requests avoid hardware bitmaps on Android 8.x (API 26–27), where decoding into
 * one crashes natively in BitmapFactory, and keep them from Android 9 (API 28) on.
 */
@RunWith(AndroidJUnit4::class)
class KitImageRequestTest {

    private fun request() = ImageRequest.Builder(ApplicationProvider.getApplicationContext())
        .data("https://example.com/a.png")
        .withKitDefaults()
        .build()

    @Test
    fun allowHardwareBitmaps_isOffOnAndroid8_andOnFromAndroid9() {
        assertFalse(allowHardwareBitmaps(26))
        assertFalse(allowHardwareBitmaps(27))
        assertTrue(allowHardwareBitmaps(28))
        assertTrue(allowHardwareBitmaps(35))
    }

    @Test
    @Config(sdk = [26])
    fun kitRequest_onApi26_doesNotAllowHardwareBitmaps() {
        assertFalse(request().allowHardware)
    }

    @Test
    @Config(sdk = [27])
    fun kitRequest_onApi27_doesNotAllowHardwareBitmaps() {
        assertFalse(request().allowHardware)
    }

    @Test
    @Config(sdk = [28])
    fun kitRequest_onApi28_keepsHardwareBitmaps() {
        assertTrue(request().allowHardware)
    }

    @Test
    @Config(sdk = [34])
    fun kitRequest_onApi34_keepsHardwareBitmaps() {
        assertTrue(request().allowHardware)
    }

    @Test
    @Config(sdk = [26])
    fun kitDefaults_keepTheRequestsOwnSettings() {
        val original = ImageRequest.Builder(ApplicationProvider.getApplicationContext())
            .data("https://example.com/b.png")
            .crossfade(true)
            .build()
        val wrapped = original.newBuilder().withKitDefaults().build()
        assertEquals(original.data, wrapped.data)
        assertFalse(wrapped.allowHardware)
    }
}
