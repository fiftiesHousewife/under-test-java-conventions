---
status: accepted
decision-makers: Maintainers
group: Style
---

# Java is laid out by Palantir Java Format

## Context and Problem Statement

Without a formatter, each author lays code out their own way, and a review spends time on it. A chain of calls too long for one line is the worst case: wrapped wherever the line ran out, its calls are hard to read one at a time. The checks before this one fix nothing of layout beyond braces and line length.

## Considered Options

* **Palantir Java Format, through Spotless, checked in `check`**
* **google-java-format**: two-space indents, and long chains still wrapped where they run out
* **Checkstyle's layout rules**: they fail code, but don't fix it
* **No formatter**

## Decision Outcome

Java is laid out as Palantir Java Format lays it out: four-space indents, lines of 120 characters, a chain that doesn't fit on one line one call to a line, each starting with `.call(...)`, and imports in order, static ones first, with none unused. Spotless runs it on every Java source set, less the paths `underTest.codeStyleExcludes` leaves out and any source folder under the build folder, where generated code is. `check` runs `spotlessCheck`, which fails on a file laid out otherwise; `spotlessApply` lays it out. Javadoc is left as written.

### Consequences

* A repo moving to it lays its code out once with `spotlessApply`, in a commit of its own; [record 0084](0084-a-repo-can-leave-the-layout-out-of-check-while-it-moves-to-it.md) lets it leave the check out until then.
* The formatter is fetched from the repo's repositories when `spotlessCheck` or `spotlessApply` runs, as Spotless does.
* The build never rewrites code by itself: formatting on save belongs in the editor, for which Palantir publishes an IntelliJ plugin.
* Counting size in lines would fail code for this layout, so size counts statements ([record 0082](0082-methods-have-at-most-15-statements-classes-at-most-80-and-lines-at-most-120-characters.md)).
* None of the Checkstyle rules checks layout that Palantir's differs from: they check braces, line length and declaration order, which it keeps. One thing it can't keep is a line's length: it never splits a string literal, and it indents the `+ "..."` lines of a string joined over several lines more deeply, so some of those go over 120 characters. In a trial on a repo of 2,104 Java files, 113 such lines did, and no other kind of line. LineLength stays as it is: a repo rewraps those strings once, in shorter pieces, or as a text block where the code compiles for Java 15 or later.
* FormatTest has a sample laid out otherwise, which `check` fails and `spotlessApply` fixes.
