package com.cometchat.uikit.core.rtl

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import java.io.File

/**
 * Icon mirroring guard (ENG-41259, AN2.1). The design system's storybook keeps one
 * `mirroredIcons` set (Web-Foundation-Design-System, `tokens/icons.ts`): the Material
 * Symbols glyphs that flip in RTL — arrows, send, reply, forward, the call-direction arrows,
 * chat bubbles, sticky notes, videocam, content_copy. Everything else, in particular read
 * receipts, status and object icons, media controls and conversation preview glyphs, stays
 * as drawn. On Android the flip is `android:autoMirrored="true"` on the vector drawable.
 *
 * This spec encodes that list in **both** directions for the `chatuikit-core` module: a
 * drawable that stands for a mirrored glyph must carry the flag, and a drawable that does not
 * must not. The Views and Compose modules carry the same guard for their own drawables.
 *
 * To change the set, change the storybook first (or get the design decision), then update
 * [MIRRORED_BY_GLYPH] and the drawable together.
 */
class MirroredIconsGuardTest : FunSpec({

    /** Storybook glyph → the drawables in this module that stand for it. */
    val mirroredByGlyph: Map<String, Set<String>> = mapOf(
        "content_copy" to setOf("cometchat_ic_copy_paste"),
        "reply" to setOf("cometchat_ic_reply_to_message"),
        "send" to setOf("cometchat_ic_send_message_privately"),
        "subdirectory_arrow_right" to setOf("cometchat_ic_thread"),
    )
    val expected: Set<String> = mirroredByGlyph.values.flatten().toSet()

    /** Gradle runs the test worker with the module directory as the working directory. */
    val resDir = File("src/main/res")

    fun drawableFiles(): List<File> =
        resDir.listFiles { f -> f.isDirectory && f.name.startsWith("drawable") }
            .orEmpty()
            .flatMap { dir -> dir.listFiles { f -> f.extension == "xml" }.orEmpty().toList() }
            .sortedBy { it.path }

    fun File.drawableName(): String = nameWithoutExtension

    fun isAutoMirrored(file: File): Boolean = file.readText().contains("android:autoMirrored=\"true\"")

    test("the resource tree is where we expect") {
        drawableFiles().shouldNotBeEmpty()
    }

    test("every drawable on the mirror list exists and is autoMirrored") {
        val present = drawableFiles().map { it.drawableName() }.toSet()
        (expected - present) shouldBe emptySet()
        drawableFiles()
            .filter { it.drawableName() in expected && !isAutoMirrored(it) }
            .map { it.path }
            .shouldBeEmpty()
    }

    test("no drawable off the mirror list is autoMirrored") {
        drawableFiles()
            .filter { it.drawableName() !in expected && isAutoMirrored(it) }
            .map { it.path }
            .shouldBeEmpty()
    }
})
