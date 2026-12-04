---
status: accepted
decision-makers: Maintainers
group: Style
---

# A fully qualified name is written only where two types share a simple name

## Context and Problem Statement

A type written with its package, such as `java.util.Locale.ROOT` or `java.nio.file.Path`, where an import would let the code say `Locale.ROOT`, is longer to read, hides what a file depends on from its imports, and saves the file an import line. Under the 150-line file limit that line is a reason to write it; nothing stopped it.

## Considered Options

* **A rule against a fully qualified name where an import would do, and PMD's `UnnecessaryFullyQualifiedName` for one its import already covers**
* **PMD's `UnnecessaryFullyQualifiedName` alone**: it reports only a qualified name whose simple name is already imported, not one written to save the import
* **No rule**

## Decision Outcome

A type is written by its simple name, imported. A fully qualified name fails the build, unless the file imports, declares or names plainly another type of the same simple name, which the qualified name tells apart. A class qualifying a nested class (`Outer.Inner`) is not a package, and is left alone.

### Consequences

* PMD's `UnnecessaryFullyQualifiedName` and the plugin's own `FullyQualifiedNameWhereAnImportBelongs` (pmd-ruleset.xml), in every source set's `pmd` task.
* With star imports refused, a file's imports name every other package it uses, which the package-cycle check ([record 0042](0042-no-package-cycles.md)) reads.
* A repo moving to this version imports what it wrote in full; a file at the line limit splits.
