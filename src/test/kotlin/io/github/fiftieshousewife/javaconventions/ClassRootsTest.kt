package io.github.fiftieshousewife.javaconventions

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.net.URI

class ClassRootsTest {

    private val resource = "com/example/Foo.class"

    @Test
    fun `a class in a jar has the jar as its root`(@TempDir dir: File) {
        val jar = dir.resolve("rules.jar")
        val url = URI("jar:${jar.toURI()}!/$resource").toURL()
        assertThat(ClassRoots.rootOf(url, resource)).isEqualTo(jar)
    }

    @Test
    fun `a class in a folder has the folder as its root`(@TempDir dir: File) {
        val url = dir.resolve(resource).toURI().toURL()
        assertThat(ClassRoots.rootOf(url, resource).canonicalFile).isEqualTo(dir.canonicalFile)
    }
}
