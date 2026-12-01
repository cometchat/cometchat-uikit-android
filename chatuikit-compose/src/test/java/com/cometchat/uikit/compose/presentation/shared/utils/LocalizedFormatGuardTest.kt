package com.cometchat.uikit.compose.presentation.shared.utils

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * ENG-57701 guard: a kit string or plural with a `%d` must be filled through
 * `localizedString` / `localizedQuantityString` / localizedStringResource, never `getString`,
 * `stringResource`, `getQuantityString` or `pluralStringResource`. The raw calls fill `%d`
 * with the device's number setting, so an Arabic phone set to "Numbers: Latin" shows "13 أعضاء"
 * instead of "١٣ أعضاء".
 */
class LocalizedFormatGuardTest {

    private val moduleDir = File(".").absoluteFile

    @Test
    fun noRawFormattingOfCountStrings() {
        val keys = numberKeys(File(moduleDir, "src/main/res/values/strings.xml"))
        assertTrue("no %d strings found; is the working directory the module?", keys.isNotEmpty())

        val raw = Regex(
            """(?<![\w.])(?:\w+\.)*(getString|stringResource|getQuantityString|getQuantityText|pluralStringResource)""" +
                """\(\s*R\.(string|plurals)\.(\w+)\b"""
        )
        val offenders = File(moduleDir, "src/main/java").walkTopDown()
            .filter { it.isFile && it.extension == "kt" && it.name != "LocalizedNumbers.kt" }
            .flatMap { file ->
                val text = file.readText()
                raw.findAll(text)
                    .filter { it.groupValues[3] in keys }
                    .map { "${file.relativeTo(moduleDir)}:${text.lineNumberOf(it.range.first)} ${it.groupValues[1]}(R.${it.groupValues[2]}.${it.groupValues[3]})" }
            }
            .toList()

        assertTrue(
            "Use localizedString / localizedQuantityString / localizedStringResource for strings with %d:\n" +
                offenders.joinToString("\n"),
            offenders.isEmpty()
        )
    }

    private fun numberKeys(strings: File): Set<String> =
        Regex("""<(string|plurals) name="([^"]+)"[^>]*>(.*?)</\1>""", RegexOption.DOT_MATCHES_ALL)
            .findAll(strings.readText())
            .filter { Regex("""%(\d+\$)?d""").containsMatchIn(it.groupValues[3]) }
            .map { it.groupValues[2] }
            .toSet()

    private fun String.lineNumberOf(index: Int): Int = substring(0, index).count { it == '\n' } + 1
}
