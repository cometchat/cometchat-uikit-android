package com.cometchat.uikit.kotlin.shared.resources.utils

import android.content.Context
import android.graphics.RectF
import android.view.ContextThemeWrapper
import androidx.test.core.app.ApplicationProvider
import com.google.android.material.card.MaterialCardView
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * ENG-58022 — Robolectric tests for [setCornerRadiusCompat].
 *
 * Android 8.x (OpenGL HWUI) draws nothing when a card's outline radius is more than half the
 * view, so below API 28 the corner must be clamped to half the shortest side; on API 28+ the
 * plain `radius` is kept so rendering there is unchanged.
 *
 * Run: ./gradlew :chatuikit-kotlin:testDebugUnitTest --tests "*CardCornerRadiusCompatTest"
 */
@RunWith(RobolectricTestRunner::class)
class CardCornerRadiusCompatTest {

    private lateinit var card: MaterialCardView

    @Before
    fun setUp() {
        val context = ContextThemeWrapper(
            ApplicationProvider.getApplicationContext<Context>(),
            com.google.android.material.R.style.Theme_MaterialComponents_Light
        )
        card = MaterialCardView(context)
    }

    private fun cornerSizes(bounds: RectF): List<Float> = card.shapeAppearanceModel.run {
        listOf(topLeftCornerSize, topRightCornerSize, bottomRightCornerSize, bottomLeftCornerSize)
            .map { it.getCornerSize(bounds) }
    }

    @Test
    @Config(sdk = [26])
    fun api26_fullyRoundRadius_isClampedToHalfTheShortestSide() {
        card.setCornerRadiusCompat(FULLY_ROUND)

        assertEquals(List(4) { 20f }, cornerSizes(RectF(0f, 0f, 100f, 40f)))
        assertEquals(List(4) { 30f }, cornerSizes(RectF(0f, 0f, 60f, 200f)))
    }

    @Test
    @Config(sdk = [26])
    fun api26_smallRadius_isKeptAsIs() {
        card.setCornerRadiusCompat(8f)

        assertEquals(List(4) { 8f }, cornerSizes(RectF(0f, 0f, 100f, 40f)))
    }

    @Test
    @Config(sdk = [28])
    fun api28_radiusIsSetUnchanged() {
        card.setCornerRadiusCompat(FULLY_ROUND)

        assertEquals(FULLY_ROUND, card.radius, 0f)
    }

    private companion object {
        const val FULLY_ROUND = 1000f
    }
}
