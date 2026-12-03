package com.cometchat.uikit.kotlin.shared.resources.utils

import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.shared.baseelements.badgecount.CometChatBadgeCount
import com.cometchat.uikit.kotlin.presentation.utils.RoborazziConfig
import com.cometchat.uikit.kotlin.theme.CometChatTheme
import com.github.takahirom.roborazzi.RoborazziRule
import com.github.takahirom.roborazzi.captureRoboImage
import com.google.android.material.card.MaterialCardView
import com.google.android.material.shape.ShapeAppearanceModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-58022: fully round cards on Android 8 (API 26).
 *
 * The Views kit draws avatars, badges, pills and round buttons on a MaterialCardView with a
 * "fully round" radius. Android 8.x draws nothing when that radius is larger than half the card, so below API 28
 * the kit uses [setCornerRadiusCompat] and the `CometChatShapeAppearance.FullyRounded` overlay,
 * which cap the corner at half the shortest side. These baselines pin that both paths draw filled
 * circles and pills at API 26.
 *
 * Robolectric does not run Android 8's OpenGL renderer, so this cannot show the original blank
 * card, and it does not clip a card's children to its outline (so an avatar image would render
 * square here whatever the radius). It does draw the card's own shape, which is what is pinned;
 * [CardCornerRadiusCompatTest] pins the clamped corner sizes.
 *
 * Run:
 *   ./gradlew :chatuikit-kotlin:recordRoborazziDebug  --tests "*.FullyRoundedCardsApi26ScreenshotTest"
 *   ./gradlew :chatuikit-kotlin:compareRoborazziDebug --tests "*.FullyRoundedCardsApi26ScreenshotTest"
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [26], qualifiers = "w400dp-h800dp-xxhdpi")
class FullyRoundedCardsApi26ScreenshotTest {

    @get:Rule
    val roborazziRule = RoborazziRule(
        options = RoborazziRule.Options(
            outputDirectoryPath = "../screenshot-gallery/kotlin/roundcards"
        )
    )

    private companion object {
        const val CANVAS_LIGHT = 0xFFF4F4F4.toInt()
    }

    private fun capture(build: (ComponentActivity) -> List<View>) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val density = activity.resources.displayMetrics.density
            val gap = (16 * density).toInt()
            val column = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(CANVAS_LIGHT)
                setPadding(gap, gap, gap, gap)
            }
            build(activity).forEach { view ->
                val lp = view.layoutParams as? LinearLayout.LayoutParams ?: LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                )
                lp.bottomMargin = gap
                column.addView(view, lp)
            }
            activity.setContentView(
                column,
                ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT),
            )
            ShadowLooper.idleMainLooper()
            val widthSpec = View.MeasureSpec.makeMeasureSpec(1200, View.MeasureSpec.EXACTLY)
            val heightSpec = View.MeasureSpec.makeMeasureSpec(1200, View.MeasureSpec.EXACTLY)
            column.measure(widthSpec, heightSpec)
            column.layout(0, 0, 1200, 1200)
            column.captureRoboImage(roborazziOptions = RoborazziConfig.options())
        }
        scenario.close()
    }

    private fun sized(view: View, widthDp: Int, heightDp: Int, density: Float): View = view.apply {
        layoutParams = LinearLayout.LayoutParams((widthDp * density).toInt(), (heightDp * density).toInt())
    }

    /**
     * The two paths the kit uses for a fully round card, each as a circle and a pill:
     * [setCornerRadiusCompat] with the 1000dp `cometchat_radius_max` (code-set radii), and the
     * `CometChatShapeAppearance.FullyRounded` overlay (layouts). Both must draw a filled shape.
     */
    @Test
    fun cards() = capture { activity ->
        val d = activity.resources.displayMetrics.density
        val maxRadius = activity.resources.getDimension(R.dimen.cometchat_radius_max)
        val overlay = ShapeAppearanceModel.builder(activity, 0, R.style.CometChatShapeAppearance_FullyRounded).build()
        fun card(width: Int, height: Int, round: MaterialCardView.() -> Unit) = sized(
            MaterialCardView(activity).apply {
                cardElevation = 0f
                strokeWidth = 0
                setCardBackgroundColor(CometChatTheme.getPrimaryColor(activity))
                round()
            },
            width,
            height,
            d,
        )
        listOf(
            card(48, 48) { setCornerRadiusCompat(maxRadius) },
            card(160, 40) { setCornerRadiusCompat(maxRadius) },
            card(48, 48) { shapeAppearanceModel = overlay },
            card(160, 40) { shapeAppearanceModel = overlay },
        )
    }

    /** Unread badges, one and three digits: a circle and a pill. */
    @Test
    fun badges() = capture { activity ->
        listOf(3, 999).map { n -> CometChatBadgeCount(activity).apply { setCount(n) } }
    }
}
