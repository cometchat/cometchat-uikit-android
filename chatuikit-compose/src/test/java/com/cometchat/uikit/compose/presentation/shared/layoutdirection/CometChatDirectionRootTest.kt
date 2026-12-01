package com.cometchat.uikit.compose.presentation.shared.layoutdirection

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Dialog
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.core.CometChatLayoutDirection.AUTO
import com.cometchat.uikit.core.CometChatLayoutDirection.LTR
import com.cometchat.uikit.core.CometChatLayoutDirection.RTL
import com.cometchat.uikit.core.CometChatUIKit
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * ENG-41326, Compose side: the resolution rule as a table, and [CometChatDirectionRoot]
 * providing the resolved direction to its content, nested roots and overlays
 * (QA rows 26–31).
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class CometChatDirectionRootTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    @After
    fun resetGlobal() = CometChatUIKit.setLayoutDirection(AUTO)

    // ── the rule ────────────────────────────────────────────────────────────

    @Test
    fun ownSettingWinsOverEverything() {
        assertEquals(LayoutDirection.Rtl, resolveLayoutDirection(RTL, enclosed = true, global = LTR, outer = LayoutDirection.Ltr))
        assertEquals(LayoutDirection.Ltr, resolveLayoutDirection(LTR, enclosed = true, global = RTL, outer = LayoutDirection.Rtl))
    }

    @Test
    fun nestedComponentWithoutSettingInheritsTheEnclosingOne_notTheGlobal() {
        assertEquals(LayoutDirection.Ltr, resolveLayoutDirection(null, enclosed = true, global = RTL, outer = LayoutDirection.Ltr))
        assertEquals(LayoutDirection.Rtl, resolveLayoutDirection(AUTO, enclosed = true, global = LTR, outer = LayoutDirection.Rtl))
    }

    @Test
    fun topLevelComponentWithoutSettingFollowsTheGlobal() {
        assertEquals(LayoutDirection.Rtl, resolveLayoutDirection(null, enclosed = false, global = RTL, outer = LayoutDirection.Ltr))
        assertEquals(LayoutDirection.Ltr, resolveLayoutDirection(null, enclosed = false, global = LTR, outer = LayoutDirection.Rtl))
    }

    @Test
    fun globalAutoAndNoSettingMeansTheApp() {
        assertEquals(LayoutDirection.Ltr, resolveLayoutDirection(null, enclosed = false, global = AUTO, outer = LayoutDirection.Ltr))
        assertEquals(LayoutDirection.Rtl, resolveLayoutDirection(AUTO, enclosed = false, global = AUTO, outer = LayoutDirection.Rtl))
    }

    // ── the root in a composition ───────────────────────────────────────────

    private fun compose(content: @androidx.compose.runtime.Composable () -> Unit) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { it.setContent(content = content) }
        composeRule.waitForIdle()
        scenario.close()
    }

    @Test
    fun globalRtl_mirrorsTheComponent_inAnLtrApp() {
        CometChatUIKit.setLayoutDirection(RTL)
        var inside: LayoutDirection? = null
        compose { CometChatDirectionRoot(layoutDirection = null) { inside = LocalLayoutDirection.current; Text("x") } }
        assertEquals(LayoutDirection.Rtl, inside)
    }

    @Test
    fun ownSettingOverridesTheGlobal() {
        CometChatUIKit.setLayoutDirection(RTL)
        var inside: LayoutDirection? = null
        compose { CometChatDirectionRoot(layoutDirection = LTR) { inside = LocalLayoutDirection.current; Text("x") } }
        assertEquals(LayoutDirection.Ltr, inside)
    }

    @Test
    fun nestedRootWithoutSettingFollowsTheEnclosingRoot_notTheGlobal() {
        CometChatUIKit.setLayoutDirection(LTR)
        var inner: LayoutDirection? = null
        compose {
            CometChatDirectionRoot(layoutDirection = RTL) {
                CometChatDirectionRoot(layoutDirection = null) { inner = LocalLayoutDirection.current; Text("x") }
            }
        }
        assertEquals(LayoutDirection.Rtl, inner)
    }

    @Test
    fun globalAuto_followsTheAppDirectionAroundTheComponent() {
        CometChatUIKit.setLayoutDirection(AUTO)
        var inside: LayoutDirection? = null
        compose {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                CometChatDirectionRoot(layoutDirection = null) { inside = LocalLayoutDirection.current; Text("x") }
            }
        }
        assertEquals(LayoutDirection.Rtl, inside)
    }

    @Test
    fun aBareDialogOpenedInsideTheRoot_takesItsOwnWindowDirection_notTheComponentOne() {
        // Documents why CometChatOverlayDirection exists: Dialog composes its content in a new
        // window and provides LocalLayoutDirection from that window (LTR under this test's locale).
        CometChatUIKit.setLayoutDirection(AUTO)
        var inDialog: LayoutDirection? = null
        compose {
            CometChatDirectionRoot(layoutDirection = RTL) {
                Dialog(onDismissRequest = {}) { inDialog = LocalLayoutDirection.current; Text("x") }
            }
        }
        assertEquals(LayoutDirection.Ltr, inDialog)
    }

    @Test
    fun aDialogWrappedInOverlayDirection_copiesTheComponentDirection() {
        CometChatUIKit.setLayoutDirection(AUTO)
        var inDialog: LayoutDirection? = null
        compose {
            CometChatDirectionRoot(layoutDirection = RTL) {
                Dialog(onDismissRequest = {}) {
                    CometChatOverlayDirection { inDialog = LocalLayoutDirection.current; Text("x") }
                }
            }
        }
        assertEquals(LayoutDirection.Rtl, inDialog)
    }

    @Test
    fun mediaPlayersStayLtr_insideAnRtlComponent() {
        // QA row 31: the player row is media and ignores the component's direction.
        CometChatUIKit.setLayoutDirection(RTL)
        var around: LayoutDirection? = null
        var player: LayoutDirection? = null
        compose {
            CometChatDirectionRoot(layoutDirection = null) {
                around = LocalLayoutDirection.current
                CometChatMediaLtr { player = LocalLayoutDirection.current; Text("x") }
            }
        }
        assertEquals(LayoutDirection.Rtl, around)
        assertEquals(LayoutDirection.Ltr, player)
    }

    @Test
    fun overlayDirectionOutsideAnyComponent_isANoOp() {
        var inside: LayoutDirection? = null
        compose {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                CometChatOverlayDirection { inside = LocalLayoutDirection.current; Text("x") }
            }
        }
        assertEquals(LayoutDirection.Rtl, inside)
    }

    // ── text reads in its own language (storybook Mixed Languages) ─────────────

    @Test
    fun kitTypographyReadsInItsOwnLanguage() {
        val typography = com.cometchat.uikit.compose.theme.CometChatTypography()
        val styles = listOf(
            typography.titleBold, typography.heading1Regular, typography.heading4Medium,
            typography.bodyRegular, typography.caption1Regular, typography.caption2Medium,
            typography.buttonMedium, typography.linkRegular
        )
        styles.forEach { assertEquals(TextDirection.Content, it.textDirection) }
    }

    @Test
    fun unstyledTextInsideTheRoot_readsInItsOwnLanguage() {
        CometChatUIKit.setLayoutDirection(RTL)
        var direction: TextDirection? = null
        compose {
            CometChatDirectionRoot(layoutDirection = null) {
                direction = LocalTextStyle.current.textDirection
                Text("x")
            }
        }
        assertEquals(TextDirection.Content, direction)
    }

    @Test
    fun englishTextInAnRtlComponent_staysLeftToRight_andArabicStaysRightToLeft() {
        // Gap 1 of the storybook cross-check: "Best time?" must not become "?Best time".
        CometChatUIKit.setLayoutDirection(RTL)
        var english: ResolvedTextDirection? = null
        var arabic: ResolvedTextDirection? = null
        compose {
            CometChatDirectionRoot(layoutDirection = null) {
                val style = com.cometchat.uikit.compose.theme.CometChatTextAppearanceBody
                Text("Best time for team meeting?", style = style, onTextLayout = { english = it.getParagraphDirection(0) })
                Text("مرحباً، كيف حالك؟", style = style, onTextLayout = { arabic = it.getParagraphDirection(0) })
            }
        }
        assertEquals(ResolvedTextDirection.Ltr, english)
        assertEquals(ResolvedTextDirection.Rtl, arabic)
    }

    @Test
    fun textLayoutDirection_followsTheFirstStrongCharacter() {
        assertEquals(LayoutDirection.Ltr, textLayoutDirection("Hello"))
        assertEquals(LayoutDirection.Rtl, textLayoutDirection("مرحبا"))
        assertEquals(LayoutDirection.Ltr, textLayoutDirection("12 items مرحبا"))
        assertEquals(LayoutDirection.Rtl, textLayoutDirection("12 مرحبا items"))
        assertEquals(null, textLayoutDirection("123 😀"))
    }

    @Test
    fun layoutStartTextAlign_putsWrappedLinesAtTheLayoutStart() {
        // Same direction as the layout: the paragraph's start is the layout's start
        assertEquals(TextAlign.Start, layoutStartTextAlign("Hello", LayoutDirection.Ltr))
        assertEquals(TextAlign.Start, layoutStartTextAlign("مرحبا", LayoutDirection.Rtl))
        // Opposite direction: the layout's start is the paragraph's end
        assertEquals(TextAlign.End, layoutStartTextAlign("Hello", LayoutDirection.Rtl))
        assertEquals(TextAlign.End, layoutStartTextAlign("مرحبا", LayoutDirection.Ltr))
        // No strong character: the paragraph follows the layout
        assertEquals(TextAlign.Start, layoutStartTextAlign("123 😀", LayoutDirection.Rtl))
    }
}
