package com.cometchat.uikit.compose.presentation.shared.layoutdirection

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.core.CometChatLayoutDirection.AUTO
import com.cometchat.uikit.core.CometChatLayoutDirection.LTR
import com.cometchat.uikit.core.CometChatLayoutDirection.RTL
import com.cometchat.uikit.core.CometChatUIKit
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * RTL developer-experience doc (D-RTL-2): base composables have no direction setting of their
 * own. Inside a kit component they follow it; on their own they follow the global setting, and
 * under AUTO the app.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class CometChatBaseDirectionTest {

    @get:Rule
    val composeRule = createComposeRule()

    @After
    fun resetGlobal() = CometChatUIKit.setLayoutDirection(AUTO)

    @Test
    fun rule_insideAComponent_neverForces() {
        assertNull(resolveBaseDirection(enclosed = true, global = RTL))
        assertNull(resolveBaseDirection(enclosed = true, global = LTR))
    }

    @Test
    fun rule_onItsOwn_followsAForcedGlobal_elseTheApp() {
        assertEquals(LayoutDirection.Rtl, resolveBaseDirection(enclosed = false, global = RTL))
        assertEquals(LayoutDirection.Ltr, resolveBaseDirection(enclosed = false, global = LTR))
        assertNull(resolveBaseDirection(enclosed = false, global = AUTO))
    }

    private fun directionInside(app: LayoutDirection, wrap: @androidx.compose.runtime.Composable (@androidx.compose.runtime.Composable () -> Unit) -> Unit): LayoutDirection {
        var seen: LayoutDirection? = null
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides app) {
                wrap { CometChatBaseDirection { seen = LocalLayoutDirection.current } }
            }
        }
        composeRule.waitForIdle()
        return seen!!
    }

    @Test
    fun onItsOwn_globalRtl_inAnLtrApp_isRtl() {
        CometChatUIKit.setLayoutDirection(RTL)
        assertEquals(LayoutDirection.Rtl, directionInside(LayoutDirection.Ltr) { it() })
    }

    @Test
    fun onItsOwn_underAuto_keepsTheApp() {
        assertEquals(LayoutDirection.Rtl, directionInside(LayoutDirection.Rtl) { it() })
    }

    @Test
    fun insideAComponentSetToLtr_followsIt_notGlobalRtl() {
        CometChatUIKit.setLayoutDirection(RTL)
        assertEquals(LayoutDirection.Ltr, directionInside(LayoutDirection.Rtl) { CometChatDirectionRoot(LTR) { it() } })
    }
}
