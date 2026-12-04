package io.github.fiftieshousewife.javaconventions

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class PackageCyclesTest {

    private fun source(pkg: String, vararg imports: String) =
        "package $pkg;\n\n" + imports.joinToString("") { "import $it;\n" } + "\npublic class X {\n}\n"

    @Test
    fun `two packages importing each other are a cycle`() {
        val cycles = PackageCycles.cyclesIn(
            listOf(source("com.example", "com.example.json.Json"), source("com.example.json", "com.example.Settings")),
        )
        assertThat(cycles).containsExactly(listOf("com.example", "com.example.json"))
    }

    @Test
    fun `imports one way only are no cycle`() {
        val cycles = PackageCycles.cyclesIn(
            listOf(source("com.example", "com.example.json.Json", "java.util.List"), source("com.example.json")),
        )
        assertThat(cycles).isEmpty()
    }

    @Test
    fun `a cycle through three packages, by static and nested imports, is one cycle`() {
        val cycles = PackageCycles.cyclesIn(
            listOf(
                source("a", "static b.B.make"),
                source("b", "c.C.Inner"),
                source("c", "a.A"),
                source("d", "a.A"),
            ),
        )
        assertThat(cycles).containsExactly(listOf("a", "b", "c"))
    }
}
