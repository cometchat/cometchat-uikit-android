package com.cometchat.uikit.core.utils

import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.models.CustomMessage
import com.cometchat.chat.models.MediaMessage
import com.cometchat.chat.models.TextMessage
import com.cometchat.uikit.core.constants.UIKitConstants
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll
import org.json.JSONObject

/**
 * ENG-58566: an app-defined custom message type has no default long-press options in the message
 * list of either kit (only quick reactions); every other message keeps its defaults.
 */
class AppDefinedCustomMessageTest : FunSpec({

    val kitCustomTypes = listOf(
        UIKitConstants.MessageType.MEETING,
        UIKitConstants.MessageType.EXTENSION_POLL,
        UIKitConstants.MessageType.EXTENSION_STICKER,
        UIKitConstants.MessageType.EXTENSION_DOCUMENT,
        UIKitConstants.MessageType.EXTENSION_WHITEBOARD
    )

    fun custom(type: String) =
        CustomMessage("peer", CometChatConstants.RECEIVER_TYPE_USER, type, JSONObject())

    test("an app-defined custom type is app-defined") {
        MessageOptionsUtils.isAppDefinedCustomMessage(custom("order_card")) shouldBe true
        MessageOptionsUtils.isAppDefinedCustomMessage(custom(CometChatConstants.MESSAGE_TYPE_CUSTOM)) shouldBe true
    }

    test("custom types the kit renders keep their defaults") {
        kitCustomTypes.forEach { MessageOptionsUtils.isAppDefinedCustomMessage(custom(it)) shouldBe false }
    }

    test("text, media and null are not app-defined custom messages") {
        MessageOptionsUtils.isAppDefinedCustomMessage(
            TextMessage("peer", "hi", CometChatConstants.RECEIVER_TYPE_USER)
        ) shouldBe false
        MessageOptionsUtils.isAppDefinedCustomMessage(
            MediaMessage("peer", null as java.io.File?, CometChatConstants.MESSAGE_TYPE_IMAGE, CometChatConstants.RECEIVER_TYPE_USER)
        ) shouldBe false
        MessageOptionsUtils.isAppDefinedCustomMessage(null) shouldBe false
    }

    test("property: any custom type outside the kit's own set is app-defined") {
        checkAll(Arb.string(1..24).filter { it.lowercase() !in kitCustomTypes }) { type ->
            MessageOptionsUtils.isAppDefinedCustomMessage(custom(type)) shouldBe true
        }
    }
})
