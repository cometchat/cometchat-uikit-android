package com.cometchat.uikit.kotlin.presentation.shared.messagebubble

import com.cometchat.uikit.kotlin.presentation.messageinformation.style.CometChatMessageInformationStyle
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
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Java has no default arguments, so it calls the constructor and `copy` with every parameter. The signatures
 * without the newest parameters must stay visible to it: `javac` can't call a synthetic method.
 */
class StyleJavaCallersTest {

    /** Each style, with the number of parameters it gained after its first release. */
    private val styles = mapOf(
        CometChatMessageBubbleStyle::class.java to 4,
        CometChatTextBubbleStyle::class.java to 4,
        CometChatImageBubbleStyle::class.java to 4,
        CometChatVideoBubbleStyle::class.java to 4,
        CometChatAudioBubbleStyle::class.java to 4,
        CometChatFileBubbleStyle::class.java to 4,
        CometChatDeleteBubbleStyle::class.java to 4,
        CometChatStickerBubbleStyle::class.java to 4,
        CometChatPollBubbleStyle::class.java to 4,
        CometChatCollaborativeBubbleStyle::class.java to 4,
        CometChatMeetCallBubbleStyle::class.java to 4,
        CometChatMessageInformationStyle::class.java to 1
    )

    @Test
    fun constructorWithoutTheNewestParameters_isCallableFromJava() = styles.forEach { (style, added) ->
        val visible = style.constructors.filterNot { it.isSynthetic }.map { it.parameterTypes.toList() }
        val full = visible.maxBy { it.size }
        assertTrue("${style.simpleName} constructor", full.dropLast(added) in visible)
    }

    @Test
    fun copyWithoutTheNewestParameters_isCallableFromJava() = styles.forEach { (style, added) ->
        val visible = style.methods.filter { it.name == "copy" && !it.isSynthetic }.map { it.parameterTypes.toList() }
        val full = visible.maxBy { it.size }
        assertTrue("${style.simpleName} copy", full.dropLast(added) in visible)
    }
}
