package com.cometchat.uikit.core

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * ENG-41326: the kit-wide layout direction setting.
 *
 * `UIKitSettings` carries it (AUTO by default), and `CometChatUIKit` exposes a runtime
 * setter whose value is what components read when they are created.
 */
class LayoutDirectionSettingTest : FunSpec({

    afterTest { CometChatUIKit.setLayoutDirection(CometChatLayoutDirection.AUTO) }

    test("UIKitSettings defaults to AUTO") {
        UIKitSettings.UIKitSettingsBuilder()
            .setAppId("app").setRegion("us")
            .build()
            .layoutDirection shouldBe CometChatLayoutDirection.AUTO
    }

    test("UIKitSettings keeps the direction set on the builder") {
        UIKitSettings.UIKitSettingsBuilder()
            .setAppId("app").setRegion("us")
            .setLayoutDirection(CometChatLayoutDirection.RTL)
            .build()
            .layoutDirection shouldBe CometChatLayoutDirection.RTL
    }

    test("CometChatUIKit reports AUTO before anything is set") {
        CometChatUIKit.getLayoutDirection() shouldBe CometChatLayoutDirection.AUTO
    }

    test("CometChatUIKit.setLayoutDirection is what getLayoutDirection returns") {
        CometChatUIKit.setLayoutDirection(CometChatLayoutDirection.LTR)
        CometChatUIKit.getLayoutDirection() shouldBe CometChatLayoutDirection.LTR
        CometChatUIKit.setLayoutDirection(CometChatLayoutDirection.RTL)
        CometChatUIKit.getLayoutDirection() shouldBe CometChatLayoutDirection.RTL
    }

    // #984 review: init used to reset the direction to AUTO on every call

    test("init with settings that don't set a direction keeps the runtime direction") {
        CometChatUIKit.setLayoutDirection(CometChatLayoutDirection.RTL)
        CometChatUIKit.applyLayoutDirection(
            UIKitSettings.UIKitSettingsBuilder().setAppId("app").setRegion("us").build()
        )
        CometChatUIKit.getLayoutDirection() shouldBe CometChatLayoutDirection.RTL
    }

    test("init with a direction set on the builder applies it, AUTO included") {
        CometChatUIKit.setLayoutDirection(CometChatLayoutDirection.RTL)
        CometChatUIKit.applyLayoutDirection(
            UIKitSettings.UIKitSettingsBuilder().setAppId("app").setRegion("us")
                .setLayoutDirection(CometChatLayoutDirection.AUTO).build()
        )
        CometChatUIKit.getLayoutDirection() shouldBe CometChatLayoutDirection.AUTO
        CometChatUIKit.applyLayoutDirection(
            UIKitSettings.UIKitSettingsBuilder().setAppId("app").setRegion("us")
                .setLayoutDirection(CometChatLayoutDirection.LTR).build()
        )
        CometChatUIKit.getLayoutDirection() shouldBe CometChatLayoutDirection.LTR
    }
})
