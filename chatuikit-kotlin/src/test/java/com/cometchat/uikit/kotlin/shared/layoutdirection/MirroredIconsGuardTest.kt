package com.cometchat.uikit.kotlin.shared.layoutdirection

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Icon mirroring guard (ENG-41259, AN2.1). The design system's storybook keeps one
 * `mirroredIcons` set (Web-Foundation-Design-System, `tokens/icons.ts`): the Material
 * Symbols glyphs that flip in RTL — arrows, send, reply, forward, the call-direction arrows,
 * chat bubbles, sticky notes, videocam, content_copy. Everything else, in particular read
 * receipts, status and object icons, media controls and conversation preview glyphs, stays
 * as drawn. On Android the flip is `android:autoMirrored="true"` on the vector drawable.
 *
 * This test encodes that list in **both** directions for the `chatuikit-kotlin` module: a drawable that
 * stands for a mirrored glyph must carry the flag, and a drawable that does not must not.
 * Adding a flag to `cometchat_ic_share` or a list icon fails here just as dropping it from
 * `cometchat_ic_send_active` does. The numbered-list icon is deliberately absent: it gets its
 * own RTL drawing (`cometchat_ic_format_list_numbered_rtl`) instead of a mirror.
 *
 * To change the set, change the storybook first (or get the design decision), then update
 * [MIRRORED_BY_GLYPH] and the drawable together.
 */
class MirroredIconsGuardTest {

    private companion object {
        /** Storybook glyph → the drawables in this module that stand for it. */
        val MIRRORED_BY_GLYPH: Map<String, Set<String>> = mapOf(
            "arrow_back" to setOf("cometchat_ic_back", "cometchat_ic_back_selected"),
            "arrow_back_ios" to setOf("cometchat_baseline_arrow_back_ios"),
            "arrow_forward" to setOf("cometchat_ic_arrow_forward"),
            "call_made" to setOf(
                "cometchat_ic_outgoing_call",
                "cometchat_ic_outgoing_video_call",
                "cometchat_ic_outgoing_voice_call",
                "cometchat_ic_conversations_outgoing_video_call",
                "cometchat_ic_conversations_outgoing_voice_call",
            ),
            "call_received" to setOf(
                "cometchat_ic_incoming_call",
                "cometchat_ic_incoming_video_call",
                "cometchat_ic_incoming_voice_call",
                "cometchat_ic_conversations_incoming_video_call",
                "cometchat_ic_conversations_incoming_voice_call",
            ),
            "call_missed" to setOf(
                "cometchat_ic_missed_call",
                "cometchat_ic_missed_voice_call",
                "cometchat_ic_conversations_missed_voice_call",
            ),
            "missed_video_call" to setOf(
                "cometchat_ic_missed_video_call",
                "cometchat_ic_conversations_missed_video_call",
            ),
            "chat" to setOf("cometchat_ic_chat_history", "cometchat_ic_new_chat"),
            "content_copy" to setOf("cometchat_ic_copy_paste"),
            "reply" to setOf("cometchat_ic_reply_to_message"),
            "send" to setOf(
                "cometchat_ic_send_active",
                "cometchat_ic_send_inactive",
                "cometchat_ic_send_message_privately",
                "cometchat_ic_media_recorder_send",
            ),
            "sticky_note_2" to setOf(
                "cometchat_ic_sticker",
                "cometchat_ic_filled_sticker",
                "cometchat_ic_message_preview_sticker",
                "cometchat_ic_conversations_stricker",
            ),
            "subdirectory_arrow_right" to setOf(
                "cometchat_ic_thread",
                "cometchat_ic_threaded_message",
                "cometchat_ic_conversations_thread",
            ),
            "videocam" to setOf(
                "cometchat_ic_call_video",
                "cometchat_ic_video_call",
                "cometchat_ic_video_outlined",
                "cometchat_ic_conversations_video",
                "cometchat_ic_video",
            ),
            // Mirrored by the design system in its RTL stories (device check, 11 Nov 2026),
            // although not Material Symbols names in the storybook set.
            "video_library" to setOf("cometchat_ic_video_library"),
            "format_list_bulleted" to setOf("cometchat_ic_format_list_bullet"),
        )

        /** Drawables one might be tempted to flag, pinned as "must not mirror" by name. */
        val NEVER_MIRRORED: Set<String> = setOf(
            "cometchat_ic_share",
            "cometchat_ic_format_list_numbered",
            "cometchat_ic_format_list_numbered_rtl",
        )

        /** Gradle and Robolectric run tests with the module directory as the working directory. */
        val RES_DIR: File = File("src/main/res")
    }

    private fun drawableFiles(): List<File> =
        RES_DIR.listFiles { f -> f.isDirectory && f.name.startsWith("drawable") }
            .orEmpty()
            .flatMap { dir -> dir.listFiles { f -> f.extension == "xml" }.orEmpty().toList() }
            .sortedBy { it.path }

    private val File.drawableName: String get() = nameWithoutExtension

    private fun isAutoMirrored(file: File): Boolean =
        file.readText().contains("android:autoMirrored=\"true\"")

    private val expected: Set<String> = MIRRORED_BY_GLYPH.values.flatten().toSet()

    @Test
    fun theResourceTreeIsWhereWeExpect() {
        val files = drawableFiles()
        assertTrue("no drawables found under ${RES_DIR.absolutePath}", files.isNotEmpty())
    }

    @Test
    fun everyDrawableOnTheMirrorListIsAutoMirrored() {
        val present = drawableFiles().map { it.drawableName }.toSet()
        val missingFiles = expected - present
        assertEquals("mirror list names drawables this module does not have", emptySet<String>(), missingFiles)

        val unflagged = drawableFiles()
            .filter { it.drawableName in expected && !isAutoMirrored(it) }
            .map { it.path }
        assertEquals(
            "these drawables stand for a storybook-mirrored glyph but lack android:autoMirrored=\"true\"",
            emptyList<String>(), unflagged
        )
    }

    @Test
    fun noDrawableOffTheMirrorListIsAutoMirrored() {
        val flagged = drawableFiles()
            .filter { it.drawableName !in expected && isAutoMirrored(it) }
            .map { it.path }
        assertEquals(
            "these drawables carry android:autoMirrored=\"true\" but the storybook does not mirror their glyph; " +
                "drop the flag, or add the glyph to MIRRORED_BY_GLYPH with the design decision",
            emptyList<String>(), flagged
        )
    }

    @Test
    fun theNamedNeverMirroredDrawablesAreNotOnTheList() {
        val onList = NEVER_MIRRORED intersect expected
        assertEquals("deliberately unmirrored drawables must stay off the list", emptySet<String>(), onList)
    }

    @Test
    fun everyNightVariantAgreesWithItsDayDrawable() {
        val byName = drawableFiles().groupBy { it.drawableName }
        val disagreeing = byName.filter { (_, files) -> files.map(::isAutoMirrored).toSet().size > 1 }.keys
        assertEquals("day and night variants must carry the same autoMirrored flag", emptySet<String>(), disagreeing)
    }
}
