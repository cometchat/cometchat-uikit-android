package com.cometchat.uikit.kotlin.presentation.shared.messagebubble

import android.content.Context
import android.content.res.TypedArray
import android.graphics.RectF
import android.view.View
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.models.CustomMessage
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.testutils.MockFactory
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.audiobubble.CometChatAudioBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.collaborativebubble.CometChatCollaborativeBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.deletebubble.CometChatDeleteBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.filebubble.CometChatFileBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.imagebubble.CometChatImageBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.meetcallbubble.CometChatMeetCallBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.pollbubble.CometChatPollBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.stickerbubble.CometChatStickerBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.textbubble.CometChatTextBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.videobubble.CometChatVideoBubbleStyle
import com.google.android.material.card.MaterialCardView
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config

/**
 * Views: per-corner radius on the incoming/outgoing bubble style. A corner set on the side style
 * wins for that corner; unset corners use the resolved `cornerRadius`; start/end mirror in RTL.
 * Bound through the real path (side style set on the bubble, then `setMessage`) so the style
 * layering done at bind time is exercised.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class BubbleCornerRadiusTest {

    private companion object {
        val OUTGOING = UIKitConstants.MessageBubbleAlignment.RIGHT
        val BOUNDS = RectF(0f, 0f, 400f, 200f)
    }

    private fun withActivity(block: (ComponentActivity) -> Unit) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            block(activity)
        }
        scenario.close()
    }

    private fun withBubble(block: (Context, CometChatMessageBubble) -> Unit) = withActivity { activity ->
        block(activity, CometChatMessageBubble(activity))
    }

    private fun text(body: String) =
        TextMessage("user-2", body, CometChatConstants.RECEIVER_TYPE_USER).apply {
            id = body.hashCode().toLong()
            sender = User("user-1", "Sender")
            sentAt = MockFactory.FIXED_SENT_AT
        }

    private fun CometChatMessageBubble.card() = findViewById<MaterialCardView>(R.id.message_bubble)

    /** topLeft, topRight, bottomRight, bottomLeft sizes on a 400x200 rect. */
    private fun MaterialCardView.corners(): List<Float> = shapeAppearanceModel.run {
        listOf(topLeftCornerSize, topRightCornerSize, bottomRightCornerSize, bottomLeftCornerSize)
            .map { it.getCornerSize(BOUNDS) }
    }

    private fun CometChatMessageBubble.bindOutgoing(style: CometChatMessageBubbleStyle, body: String = "Hi") {
        setOutgoingMessageBubbleStyleObject(style)
        setMessage(text(body), OUTGOING)
    }

    @Test
    fun flatTopEnd_ltr() = withBubble { context, bubble ->
        bubble.bindOutgoing(
            CometChatMessageBubbleStyle.outgoing(context).copy(cornerRadius = 24f, topEndCornerRadius = 0f)
        )
        assertEquals(listOf(24f, 0f, 24f, 24f), bubble.card().corners())
    }

    @Test
    fun flatTopEnd_rtl_afterBind() = withActivity { activity ->
        val bubble = CometChatMessageBubble(activity)
        activity.setContentView(bubble)
        bubble.bindOutgoing(
            CometChatMessageBubbleStyle.outgoing(activity).copy(cornerRadius = 24f, topEndCornerRadius = 0f)
        )
        assertEquals("bound while LTR", listOf(24f, 0f, 24f, 24f), bubble.card().corners())

        bubble.layoutDirection = View.LAYOUT_DIRECTION_RTL

        assertEquals(View.LAYOUT_DIRECTION_RTL, bubble.layoutDirection)
        assertEquals(listOf(0f, 24f, 24f, 24f), bubble.card().corners())
    }

    @Test
    fun recycled_resetsCorners() = withBubble { context, bubble ->
        val base = CometChatMessageBubbleStyle.outgoing(context).copy(cornerRadius = 24f)
        bubble.bindOutgoing(base.copy(topStartCornerRadius = 0f, bottomEndCornerRadius = 4f))
        assertEquals(listOf(0f, 24f, 4f, 24f), bubble.card().corners())

        bubble.bindOutgoing(base, "Next")
        assertEquals(listOf(24f, 24f, 24f, 24f), bubble.card().corners())
    }

    @Test
    @Config(sdk = [26])
    fun api26_clampsEachCorner() = withBubble { context, bubble ->
        bubble.bindOutgoing(
            CometChatMessageBubbleStyle.outgoing(context).copy(cornerRadius = 24f, topStartCornerRadius = 500f)
        )
        val corners = bubble.card().corners()
        assertEquals(100f, corners[0], 0f)
        assertEquals(24f, corners[1], 0f)
    }

    @Test
    fun xmlAttrs_read() = withActivity { activity ->
        val set = Robolectric.buildAttributeSet()
            .addAttribute(R.attr.cometchatMessageBubbleTopEndCornerRadius, "0dp")
            .build()
        val style = CometChatMessageBubbleStyle.fromTypedArray(
            activity, activity.obtainStyledAttributes(set, R.styleable.CometChatMessageBubble)
        )
        assertEquals(0f, style.topEndCornerRadius, 0f)
        assertEquals(-1f, style.topStartCornerRadius, 0f)
        assertEquals(-1f, style.bottomStartCornerRadius, 0f)
        assertEquals(-1f, style.bottomEndCornerRadius, 0f)

        val none = CometChatMessageBubbleStyle.fromTypedArrayOutgoing(
            activity, activity.obtainStyledAttributes(null, R.styleable.CometChatMessageBubble)
        )
        assertEquals(-1f, none.topEndCornerRadius, 0f)
        assertEquals(-1f, CometChatMessageBubbleStyle.incoming(activity).bottomEndCornerRadius, 0f)
    }

    @Test
    fun unset_keepsUniformPath() = withBubble { context, bubble ->
        bubble.bindOutgoing(CometChatMessageBubbleStyle.outgoing(context).copy(cornerRadius = 24f))
        assertEquals(listOf(24f, 24f, 24f, 24f), bubble.card().corners())
    }

    @Test
    fun sideStyleFromScratch_keepsCorners() = withBubble { _, bubble ->
        // No background set: layeredOnSideDefault copies the style; the corners must survive it.
        bubble.bindOutgoing(CometChatMessageBubbleStyle(cornerRadius = 10f, bottomStartCornerRadius = 0f))
        assertEquals(listOf(10f, 10f, 10f, 0f), bubble.card().corners())
    }

    @Test
    fun sideStyleFromScratch_zeroCornerRadius_drawsSquare() = withBubble { _, bubble ->
        // No background set, so the side's defaults fill the values left out. 0 is set, so it stays square.
        bubble.bindOutgoing(CometChatMessageBubbleStyle(cornerRadius = 0f))
        assertEquals(listOf(0f, 0f, 0f, 0f), bubble.card().corners())
    }

    @Test
    fun sideStyleFromScratch_noCornerRadius_usesTheSideDefault() = withBubble { _, bubble ->
        // The theme's outgoing radius is cometchat_radius_3, 12dp, which is 12px at Robolectric's mdpi density.
        bubble.bindOutgoing(CometChatMessageBubbleStyle())
        assertEquals(listOf(12f, 12f, 12f, 12f), bubble.card().corners())
    }

    @Test
    fun sideStyleFromScratch_backgroundButNoCornerRadius_staysSquare() = withBubble { _, bubble ->
        // With a background set, nothing comes from the side's defaults, so a radius left out draws square.
        bubble.bindOutgoing(CometChatMessageBubbleStyle(backgroundColor = android.graphics.Color.RED))
        assertEquals(listOf(0f, 0f, 0f, 0f), bubble.card().corners())
    }

    @Test
    fun perTypeCornerRadius_isTheFallbackForUnsetCorners() = withBubble { context, bubble ->
        val nested = com.cometchat.uikit.kotlin.presentation.shared.messagebubble.textbubble.CometChatTextBubbleStyle
            .outgoing(context).copy(cornerRadius = 12f)
        bubble.bindOutgoing(
            CometChatMessageBubbleStyle.outgoing(context).copy(
                cornerRadius = 24f, topEndCornerRadius = 0f, textBubbleStyle = nested
            )
        )
        assertEquals(listOf(12f, 0f, 12f, 12f), bubble.card().corners())
    }

    @Test
    fun api34_oversizeCorner_isClampedToHalfTheShorterSide() = withBubble { context, bubble ->
        bubble.bindOutgoing(
            CometChatMessageBubbleStyle.outgoing(context).copy(cornerRadius = 24f, topStartCornerRadius = 500f)
        )
        val corners = bubble.card().corners()
        // BOUNDS is 400x200: half the shorter side is 100. An unclamped corner would read back 500.
        assertEquals(100f, corners[0], 0f)
        assertEquals(24f, corners[1], 0f)
    }

    @Test
    fun recycled_perCornerThenUniform_clipsContentAgain() = withBubble { context, bubble ->
        val base = CometChatMessageBubbleStyle.outgoing(context).copy(cornerRadius = 24f)
        bubble.bindOutgoing(base.copy(topEndCornerRadius = 0f))
        bubble.bindOutgoing(base, "Next")
        assertEquals(true, bubble.card().clipToOutline)
    }

    @Test
    fun unsetCorners_clipContent() = withBubble { context, bubble ->
        bubble.bindOutgoing(CometChatMessageBubbleStyle.outgoing(context).copy(cornerRadius = 24f))
        assertEquals(true, bubble.card().clipToOutline)
    }

    @Test
    @Config(sdk = [33])
    fun api33_perCorner_clipsContent() = withBubble { context, bubble ->
        bubble.bindOutgoing(
            CometChatMessageBubbleStyle.outgoing(context).copy(cornerRadius = 24f, topEndCornerRadius = 0f)
        )
        assertEquals(true, bubble.card().clipToOutline)
    }

    // --- Per-type corners -------------------------------------------------------------------

    @Test
    fun perTypeCorner_winsOverTheSide_andUnsetOnesFallBackToIt() = withBubble { context, bubble ->
        val text = CometChatTextBubbleStyle.outgoing(context).copy(topStartCornerRadius = 0f, bottomEndCornerRadius = 6f)
        bubble.bindOutgoing(
            CometChatMessageBubbleStyle.outgoing(context).copy(
                cornerRadius = 24f, topEndCornerRadius = 3f, bottomEndCornerRadius = 0f, textBubbleStyle = text
            )
        )
        assertEquals(listOf(0f, 3f, 6f, 24f), bubble.card().corners())
    }

    @Test
    fun perTypeCorner_alone_mirrorsInRtl() = withActivity { activity ->
        val bubble = CometChatMessageBubble(activity)
        activity.setContentView(bubble)
        bubble.layoutDirection = View.LAYOUT_DIRECTION_RTL
        bubble.bindOutgoing(
            CometChatMessageBubbleStyle.outgoing(activity).copy(
                cornerRadius = 24f,
                textBubbleStyle = CometChatTextBubbleStyle.outgoing(activity).copy(topEndCornerRadius = 0f)
            )
        )
        assertEquals(listOf(0f, 24f, 24f, 24f), bubble.card().corners())
    }

    @Test
    fun perTypeCorner_negativeIsUnset() = withBubble { context, bubble ->
        bubble.bindOutgoing(
            CometChatMessageBubbleStyle.outgoing(context).copy(
                cornerRadius = 24f, topEndCornerRadius = 3f,
                textBubbleStyle = CometChatTextBubbleStyle.outgoing(context).copy(topEndCornerRadius = -1f)
            )
        )
        assertEquals(listOf(24f, 3f, 24f, 24f), bubble.card().corners())
    }

    @Test
    fun perTypeCorner_appliesOnlyToItsOwnType() = withBubble { context, bubble ->
        bubble.bindOutgoing(
            CometChatMessageBubbleStyle.outgoing(context).copy(
                cornerRadius = 24f,
                imageBubbleStyle = CometChatImageBubbleStyle.outgoing(context).copy(topEndCornerRadius = 0f)
            )
        )
        assertEquals(listOf(24f, 24f, 24f, 24f), bubble.card().corners())
    }

    @Test
    fun sideCornerAtTheNotSetSentinel_isUnset() = withBubble { context, bubble ->
        bubble.bindOutgoing(
            CometChatMessageBubbleStyle.outgoing(context).copy(cornerRadius = 24f, topEndCornerRadius = DIMENSION_NOT_SET)
        )
        assertEquals(listOf(24f, 24f, 24f, 24f), bubble.card().corners())
    }

    private fun sticker() =
        CustomMessage("user-2", CometChatConstants.RECEIVER_TYPE_USER, InternalContentRenderer.EXTENSION_STICKER, JSONObject()).apply {
            id = 77L
            category = CometChatConstants.CATEGORY_CUSTOM
            sender = User("user-1", "Sender")
            sentAt = MockFactory.FIXED_SENT_AT
        }

    @Test
    fun stickerCorner_winsOverTheSide_andUnsetOnesFallBackToIt() = withBubble { context, bubble ->
        bubble.setOutgoingMessageBubbleStyleObject(
            CometChatMessageBubbleStyle.outgoing(context).copy(
                topStartCornerRadius = 5f, topEndCornerRadius = 5f,
                stickerBubbleStyle = CometChatStickerBubbleStyle.outgoing(context).copy(cornerRadius = 24f, topStartCornerRadius = 0f)
            )
        )
        bubble.setMessage(sticker(), OUTGOING)
        assertEquals(listOf(0f, 5f, 24f, 24f), bubble.card().corners())
    }

    /** The four corners of any per-type style, in start-to-end, top-to-bottom order. */
    private fun cornersOf(style: Any): List<Float> = when (style) {
        is CometChatTextBubbleStyle -> listOf(style.topStartCornerRadius, style.topEndCornerRadius, style.bottomStartCornerRadius, style.bottomEndCornerRadius)
        is CometChatImageBubbleStyle -> listOf(style.topStartCornerRadius, style.topEndCornerRadius, style.bottomStartCornerRadius, style.bottomEndCornerRadius)
        is CometChatVideoBubbleStyle -> listOf(style.topStartCornerRadius, style.topEndCornerRadius, style.bottomStartCornerRadius, style.bottomEndCornerRadius)
        is CometChatFileBubbleStyle -> listOf(style.topStartCornerRadius, style.topEndCornerRadius, style.bottomStartCornerRadius, style.bottomEndCornerRadius)
        is CometChatAudioBubbleStyle -> listOf(style.topStartCornerRadius, style.topEndCornerRadius, style.bottomStartCornerRadius, style.bottomEndCornerRadius)
        is CometChatDeleteBubbleStyle -> listOf(style.topStartCornerRadius, style.topEndCornerRadius, style.bottomStartCornerRadius, style.bottomEndCornerRadius)
        is CometChatStickerBubbleStyle -> listOf(style.topStartCornerRadius, style.topEndCornerRadius, style.bottomStartCornerRadius, style.bottomEndCornerRadius)
        is CometChatPollBubbleStyle -> listOf(style.topStartCornerRadius, style.topEndCornerRadius, style.bottomStartCornerRadius, style.bottomEndCornerRadius)
        is CometChatCollaborativeBubbleStyle -> listOf(style.topStartCornerRadius, style.topEndCornerRadius, style.bottomStartCornerRadius, style.bottomEndCornerRadius)
        is CometChatMeetCallBubbleStyle -> listOf(style.topStartCornerRadius, style.topEndCornerRadius, style.bottomStartCornerRadius, style.bottomEndCornerRadius)
        else -> error("not a per-type style: $style")
    }

    private fun attrs(activity: ComponentActivity, styleable: IntArray, vararg corners: Pair<Int, String>): TypedArray {
        val builder = Robolectric.buildAttributeSet()
        corners.forEach { (attr, value) -> builder.addAttribute(attr, value) }
        return activity.obtainStyledAttributes(builder.build(), styleable)
    }

    @Test
    fun everyPerTypeStyle_readsItsCornersFromXml_andMergesUnsetOnesFromTheBase() = withActivity { a ->
        val styles = listOf(
            CometChatTextBubbleStyle.fromTypedArray(a, attrs(a, R.styleable.CometChatTextBubble, R.attr.cometchatTextBubbleTopStartCornerRadius to "0px", R.attr.cometchatTextBubbleTopEndCornerRadius to "2px", R.attr.cometchatTextBubbleBottomStartCornerRadius to "3px")),
            CometChatImageBubbleStyle.fromTypedArray(a, attrs(a, R.styleable.CometChatImageBubble, R.attr.cometchatImageBubbleTopStartCornerRadius to "0px", R.attr.cometchatImageBubbleTopEndCornerRadius to "2px", R.attr.cometchatImageBubbleBottomStartCornerRadius to "3px")),
            CometChatVideoBubbleStyle.fromTypedArray(a, attrs(a, R.styleable.CometChatVideoBubble, R.attr.cometchatVideoBubbleTopStartCornerRadius to "0px", R.attr.cometchatVideoBubbleTopEndCornerRadius to "2px", R.attr.cometchatVideoBubbleBottomStartCornerRadius to "3px")),
            CometChatFileBubbleStyle.fromTypedArray(a, attrs(a, R.styleable.CometChatFileBubble, R.attr.cometchatFileBubbleTopStartCornerRadius to "0px", R.attr.cometchatFileBubbleTopEndCornerRadius to "2px", R.attr.cometchatFileBubbleBottomStartCornerRadius to "3px")),
            CometChatAudioBubbleStyle.fromTypedArray(a, attrs(a, R.styleable.CometChatAudioBubble, R.attr.cometchatAudioBubbleTopStartCornerRadius to "0px", R.attr.cometchatAudioBubbleTopEndCornerRadius to "2px", R.attr.cometchatAudioBubbleBottomStartCornerRadius to "3px")),
            CometChatDeleteBubbleStyle.fromTypedArray(a, attrs(a, R.styleable.CometChatDeleteBubble, R.attr.cometchatDeleteBubbleTopStartCornerRadius to "0px", R.attr.cometchatDeleteBubbleTopEndCornerRadius to "2px", R.attr.cometchatDeleteBubbleBottomStartCornerRadius to "3px")),
            CometChatStickerBubbleStyle.fromTypedArray(a, attrs(a, R.styleable.CometChatStickerBubble, R.attr.cometchatStickerBubbleTopStartCornerRadius to "0px", R.attr.cometchatStickerBubbleTopEndCornerRadius to "2px", R.attr.cometchatStickerBubbleBottomStartCornerRadius to "3px")),
            CometChatPollBubbleStyle.fromTypedArray(a, attrs(a, R.styleable.CometChatPollBubble, R.attr.cometchatPollBubbleTopStartCornerRadius to "0px", R.attr.cometchatPollBubbleTopEndCornerRadius to "2px", R.attr.cometchatPollBubbleBottomStartCornerRadius to "3px")),
            CometChatCollaborativeBubbleStyle.fromTypedArray(a, attrs(a, R.styleable.CometChatCollaborativeBubble, R.attr.cometchatCollaborativeBubbleTopStartCornerRadius to "0px", R.attr.cometchatCollaborativeBubbleTopEndCornerRadius to "2px", R.attr.cometchatCollaborativeBubbleBottomStartCornerRadius to "3px")),
            CometChatMeetCallBubbleStyle.fromTypedArray(a, attrs(a, R.styleable.CometChatMeetCallBubble, R.attr.cometchatMeetCallBubbleTopStartCornerRadius to "0px", R.attr.cometchatMeetCallBubbleTopEndCornerRadius to "2px", R.attr.cometchatMeetCallBubbleBottomStartCornerRadius to "3px")),
        )
        val base = CometChatMessageBubbleStyle(topStartCornerRadius = 7f, bottomEndCornerRadius = 8f)
        styles.forEach { style ->
            val name = style::class.simpleName
            assertEquals("$name from XML", listOf(0f, 2f, 3f, DIMENSION_NOT_SET), cornersOf(style))
            assertEquals("$name merged", listOf(0f, 2f, 3f, 8f), cornersOf(mergeWithBase(style, base)))
        }
    }
}
