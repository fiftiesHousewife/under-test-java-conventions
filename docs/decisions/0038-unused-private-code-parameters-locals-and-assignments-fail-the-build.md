---
status: accepted
decision-makers: Maintainers
group: Duplication and structure
---

# Unused private methods and fields, unused parameters of private methods, unused locals and values never read fail the build

## Context and Problem Statement

Only unused imports were checked. A private method no one calls, a field no one reads, a parameter a private method ignores, a local never used or a value overwritten before it is read is dead code: read, kept in step and tested for nothing.

## Considered Options

* **PMD's unused-code rules: `UnusedPrivateMethod`, `UnusedPrivateField`, `UnusedFormalParameter`, `UnusedLocalVariable`, `UnusedAssignment`**
* **The compiler's warnings**: javac has none for unused code
* **No rule**

## Decision Outcome

Each of the five fails the build, at PMD's defaults: a parameter is checked on private methods only, since a public method's parameters may be fixed by those calling it. PMD leaves out what Lombok generates code for, a field or variable named `ignored` or `unused`, and what `@SuppressWarnings("unused")` marks.

### Consequences

* The five rules in pmd-ruleset.xml, in every source set's `pmd` task.
* Code a framework reads or writes by reflection, such as a field only a JSON library fills, says so with `@SuppressWarnings("unused")`; an assignment a bytecode library reads back, such as to a ByteBuddy `@Advice.Return` parameter, with `@SuppressWarnings("PMD.UnusedAssignment")`.
