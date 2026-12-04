package io.github.fiftieshousewife.javaconventions

import java.io.File

/**
 * Methods of the main code that only tests call, found by name: a method declared in main code, not private and not
 * overriding another, whose name is called from test code but nowhere in main code. By name only, so it is advice: an
 * overloaded name called in main code hides an overload only tests use, and a library's API may be meant for others.
 */
object TestOnlyCode {

    private val DECLARATION = Regex(
        """^(\s*@\w+(?:\([^)]*\))?\s*)*\s*((?:(?:public|protected|static|final|synchronized|abstract|default)\s+)*)""" +
            """(?:<[^>]*>\s+)?[\w.]+(?:<[^;{}()]*>)?(?:\[])*\s+(\w+)\s*\(""",
    )
    private const val NAME_GROUP = 3
    private val NOT_A_TYPE = setOf("return", "new", "else", "throw", "case", "yield")

    /** A method only tests call: the main file declaring it, and its name. */
    data class Finding(val file: File, val method: String)

    /** The methods declared in the main files that only the test files call. */
    fun find(mainFiles: Collection<File>, testFiles: Collection<File>): List<Finding> {
        val main = mainFiles.associateWith { it.readText() }
        val tests = testFiles.joinToString("\n") { it.readText() }
        val mainText = main.values.joinToString("\n")
        return main.flatMap { (file, source) -> declaredIn(source).map { Finding(file, it) } }
            .filter { calls(mainText, it.method) == 0 && calls(tests, it.method) > 0 }
            .distinct().sortedWith(compareBy({ it.file.path }, { it.method }))
    }

    /** The names of the methods a source declares, not private and not overriding another. */
    fun declaredIn(source: String): List<String> {
        val lines = source.lines()
        return lines.indices.mapNotNull { index ->
            DECLARATION.find(lines[index])?.takeIf { match ->
                val type = lines[index].trim().substringBefore(' ')
                type !in NOT_A_TYPE && !lines[index].contains("private ") && !overrides(lines, index) &&
                    !match.value.contains('=')
            }?.groupValues?.get(NAME_GROUP)
        }
    }

    private fun overrides(lines: List<String>, index: Int): Boolean =
        lines[index].contains("@Override") ||
            lines.subList(0, index).asReversed().takeWhile { it.trim().startsWith("@") }.any { "@Override" in it }

    // Calls of the name, not counting its declarations: `name(` after something other than a type, and `::name`.
    private fun calls(text: String, name: String): Int =
        Regex("""(?:[.(!,=+\-*/&|?:]\s*|::|^\s*|\breturn\s+)$name\s*\(|::$name\b""", RegexOption.MULTILINE)
            .findAll(text).count()
}
