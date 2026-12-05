package io.github.fiftieshousewife.javaconventions

import java.io.File

/**
 * Cycles between a source set's packages, read from each file's package and imports: package `a` depends on `b` when
 * a file in `a` imports something from `b`. With no star imports and no fully qualified names, which the rules refuse,
 * the imports name every use of another package.
 */
object PackageCycles {

    private val PACKAGE = Regex("""^\s*package\s+([\w.]+)\s*;""", RegexOption.MULTILINE)
    private val IMPORT = Regex("""^\s*import\s+(?:static\s+)?([\w.]+?)(?:\.\*)?\s*;""", RegexOption.MULTILINE)

    /** Each cycle, as the names of the packages in it, sorted; the cycles sorted by their first package. */
    fun cycles(files: Collection<File>): List<List<String>> = cyclesIn(files.map { it.readText() })

    /** The same, from the sources' text. */
    fun cyclesIn(sources: Collection<String>): List<List<String>> {
        val imports = sources.map { source ->
            (PACKAGE.find(source)?.groupValues?.get(1) ?: "") to IMPORT.findAll(source).map { it.groupValues[1] }
        }
        val packages = imports.map { it.first }.toSet()
        val edges = imports.groupBy({ it.first }, { it.second }).mapValues { (from, names) ->
            names.asSequence().flatten().mapNotNull { packageOf(it, packages) }.filter { it != from }.toSet()
        }
        return StronglyConnected(edges).components().filter { it.size > 1 }.map { it.sorted() }
            .sortedBy { it.first() }
    }

    // The package of the imported type, when it is one of the source set's: the name up to the type, whose name, like
    // a nested type's or a static member's after it, starts with a capital. Never an enclosing package: an import from
    // a package the source set doesn't have, such as main code's from a test, is no use of its parent.
    private fun packageOf(name: String, packages: Set<String>): String? =
        name.split('.').takeWhile { it.firstOrNull()?.isLowerCase() == true }.joinToString(".")
            .takeIf { it in packages }

    /** Tarjan's strongly connected components of a directed graph. */
    private class StronglyConnected(private val edges: Map<String, Set<String>>) {
        private val index = mutableMapOf<String, Int>()
        private val lowest = mutableMapOf<String, Int>()
        private val stack = ArrayDeque<String>()
        private val components = mutableListOf<List<String>>()

        fun components(): List<List<String>> {
            edges.keys.sorted().filter { it !in index }.forEach(::visit)
            return components
        }

        private fun visit(node: String) {
            index[node] = index.size
            lowest[node] = index.getValue(node)
            stack.addLast(node)
            edges[node].orEmpty().sorted().forEach { next ->
                if (next !in index) {
                    visit(next)
                    lowest[node] = minOf(lowest.getValue(node), lowest.getValue(next))
                } else if (next in stack) {
                    lowest[node] = minOf(lowest.getValue(node), index.getValue(next))
                }
            }
            if (lowest[node] == index[node]) {
                components += generateSequence { stack.removeLast() }.takeWhileInclusive { it != node }.toList()
            }
        }

        private fun <T> Sequence<T>.takeWhileInclusive(keep: (T) -> Boolean): Sequence<T> = sequence {
            for (item in this@takeWhileInclusive) {
                yield(item)
                if (!keep(item)) break
            }
        }
    }
}
