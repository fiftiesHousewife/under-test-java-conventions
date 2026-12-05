package io.github.fiftieshousewife.javaconventions

import io.github.fiftieshousewife.javaconventions.ClassFiles.Compiled
import io.github.fiftieshousewife.javaconventions.ClassFiles.Member
import io.github.fiftieshousewife.javaconventions.ClassFiles.Use
import org.objectweb.asm.Type
import java.io.File
import java.net.URLClassLoader

/**
 * Public classes, methods, constructors and fields of the main code that nothing in another package uses, so they
 * could be package-private. Read from the compiled classes: a use is a reference from a class in another package, of
 * this project's main or test code or of another project's. Left alone, as they must stay public or their use can't be
 * seen: a method overriding or implementing a supertype's, a member of an interface, a record's accessors, an enum's
 * constants, a class with `main` and that method, a constant javac copies into the code using it, and the members
 * of a class reported itself.
 */
object PackagePrivacy {

    private const val CONSTRUCTOR = "<init>"

    /**
     * What could be package-private in the classes of [subjects], used by [users] (which include the subjects), with
     * [classpath] for their supertypes outside the build: one line each, such as `com.example.Box.size() could be
     * package-private`.
     */
    fun find(subjects: Collection<File>, users: Collection<File>, classpath: Collection<File>): List<String> {
        val all = (subjects + users).distinct()
        val classes = all.map(ClassFiles::read).associateBy { it.name }
        val packageOf = all.associateWith { ClassFiles.read(it).packageName }
        val bytesByPackage = users.distinct().groupBy({ packageOf.getValue(it) }, { it.readBytes() })
        val uses = users.distinct().flatMap { file -> ClassFiles.usesIn(file).map { it to packageOf.getValue(file) } }
        val urls = classpath.map { it.toURI().toURL() }.toTypedArray()
        return URLClassLoader(urls, ClassLoader.getPlatformClassLoader()).use { loader ->
            val supertypes = Supertypes(classes, loader)
            subjects.map { ClassFiles.read(it) }.filter { it.isPublic && !it.isLaunchable }.flatMap { type ->
                val usedOutside = bytesByPackage.any { (pkg, files) ->
                    pkg != type.packageName && files.any { ClassFiles.mentions(it, type.name) }
                }
                if (usedOutside) unusedMembers(type, uses, supertypes) else listOf("${dotted(type.name)} $COULD")
            }.sorted()
        }
    }

    private const val COULD = "could be package-private"

    private fun unusedMembers(type: Compiled, uses: List<Pair<Use, String>>, supertypes: Supertypes): List<String> {
        if (type.isInterface) {
            return emptyList()
        }
        val usedOutside = uses.filter { (_, pkg) -> pkg != type.packageName }
            .mapNotNull { (use, _) -> supertypes.declaring(use)?.let { Use(it, use.name, use.descriptor) } }.toSet()
        val methods = type.methods.filter { it.isPublic && isOwnMethod(type, it) }
            .filterNot { supertypes.overridden(type, it) }
            .filterNot { Use(type.name, it.name, it.descriptor) in usedOutside }
            .map { "${dotted(type.name)}.${describe(type, it)} $COULD" }
        val fields = type.fields.filter { it.isPublic && !it.isConstant && !type.isEnum }
            .filterNot { Use(type.name, it.name, it.descriptor) in usedOutside }
            .map { "${dotted(type.name)}.${it.name} $COULD" }
        return methods + fields
    }

    private fun isOwnMethod(type: Compiled, method: Member): Boolean {
        val required = type.isRecord && type.fields.any { it.name == method.name } ||
            type.isEnum && method.name in setOf("values", "valueOf")
        return !method.isGenerated && method.name != "<clinit>" && !method.isMain && !required
    }

    private fun describe(type: Compiled, method: Member): String {
        val parameters = Type.getArgumentTypes(method.descriptor)
            .joinToString(", ") { it.className.substringAfterLast('.') }
        val simpleName = type.name.substringAfterLast('/').substringAfterLast('$')
        return "${if (method.name == CONSTRUCTOR) simpleName else method.name}($parameters)"
    }

    private fun dotted(name: String) = name.replace('/', '.')

    // The build's classes, and those outside it through a class loader, by what they declare.
    private class Supertypes(val classes: Map<String, Compiled>, val loader: ClassLoader) {

        // The class declaring what a use names: its owner, or the nearest superclass in the build declaring it.
        fun declaring(use: Use): String? =
            generateSequence(classes[use.owner]) { it.superName?.let(classes::get) }
                .firstOrNull { it.declares(use.name, use.descriptor) }?.name ?: use.owner.takeIf { it in classes }

        // Whether a supertype, in the build or outside it, declares the method, so its visibility is fixed.
        fun overridden(type: Compiled, method: Member): Boolean {
            val seen = mutableSetOf<String>()
            val pending = ArrayDeque(type.supertypes)
            var found = method.name == CONSTRUCTOR || method.isStatic
            while (!found && pending.isNotEmpty()) {
                val name = pending.removeFirst()
                val inBuild = classes[name]
                found = seen.add(name) && when {
                    inBuild == null -> declaresOutside(name, method)
                    inBuild.declares(method.name, method.descriptor) -> true
                    else -> pending.addAll(inBuild.supertypes).let { false }
                }
            }
            return found && method.name != CONSTRUCTOR && !method.isStatic
        }

        // A supertype that can't be loaded is taken to declare the method, so nothing it may fix is reported.
        private fun declaresOutside(name: String, method: Member): Boolean = runCatching {
            val type = Class.forName(dotted(name), false, loader)
            val declared = generateSequence(type) { it.superclass }.flatMap { it.declaredMethods.asSequence() }
            (type.methods.asSequence() + declared)
                .any { it.name == method.name && Type.getMethodDescriptor(it) == method.descriptor }
        }.getOrDefault(true)
    }
}
