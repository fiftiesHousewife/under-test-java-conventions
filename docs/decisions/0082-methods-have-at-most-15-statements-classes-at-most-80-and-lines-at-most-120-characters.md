---
status: accepted
decision-makers: Maintainers
group: Size and simplicity
---

# Methods have at most 15 statements, classes at most 80, and lines at most 120 characters

## Context and Problem Statement

[Record 0001](0001-methods-files-and-lines-have-size-limits.md) limits methods to 20 lines and files to 150, counted in lines. [Record 0083](0083-java-is-laid-out-by-palantir-java-format.md) lays Java out with a formatter, which puts each call of a chain that doesn't fit on one line on a line of its own. The same code then takes more lines. A trial on a repo applying the plugin, of 2,099 Java files, added about 11,600 lines: files over 150 lines went from 3 to 144, and methods over 20 lines from about 23 to about 240. So a limit in lines would fail code for its layout, not its size.

## Considered Options

* **Count statements (PMD's NCSS): methods of at most 15, classes of at most 80; lines of at most 120 characters**
* **Raise the line limits to fit the formatter's layout**
* **Keep the line limits, and the layout code had before**

## Decision Outcome

How long a method or a class is counts its statements, not its lines: PMD's NCSS, where the declaration counts one and so does each statement in it, a field or a nested declaration. A method has at most 15; a class at most 80. A line has at most 120 characters. On the trial repo's code before formatting, 26 of 10,306 methods were over 15 (its largest 19, 99 in 100 at 13 or fewer), and 5 of 2,289 classes over 80 (its largest 87), about as many as were over the line limits. This replaces record 0001.

### Consequences

* PMD's NcssCount (`methodReportLevel` 16, `classReportLevel` 81) fails the build in place of Checkstyle's MethodLength and FileLength; Checkstyle's LineLength stays at 120.
* A file is no longer limited as a file: each class in it is limited. `equals` and `hashCode` are no longer exempt, since their statements are few however they are laid out.
* A repo moving from 0.10.0 may find a few methods or classes over the new limits that were within the old ones, and many that were over the old ones and are now within.
* SizeRulesTest has a method and a class just within and just over each limit; EachRuleTest and JavaConventionsTest have samples over them.
