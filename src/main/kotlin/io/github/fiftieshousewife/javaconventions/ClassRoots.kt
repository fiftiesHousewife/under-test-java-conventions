package io.github.fiftieshousewife.javaconventions

import java.io.File
import java.net.URI
import java.net.URL

/** Where a class was loaded from: the jar, or the folder of classes, that holds it. */
object ClassRoots {

    /** The plugin's own PMD rules, which PMD loads from its own class path: the jar or folder holding them. */
    fun pmdRules(): File = of(
        "io/github/fiftieshousewife/javaconventions/pmd/PreferStreamsToForEachLoopsRule.class",
        requireNotNull(ClassRoots::class.java.classLoader),
    )

    /** The jar or folder from which this loader gives the resource, such as `com/example/Foo.class`. */
    fun of(resource: String, loader: ClassLoader): File =
        rootOf(requireNotNull(loader.getResource(resource)) { "$resource is not on the class path" }, resource)

    /** The jar or folder in a resource's URL, for a `jar:` or `file:` URL. */
    fun rootOf(url: URL, resource: String): File = when (url.protocol) {
        "jar" -> File(URI(url.path.substringBefore("!/")))
        else -> File(URI(url.toString().removeSuffix(resource)))
    }
}
