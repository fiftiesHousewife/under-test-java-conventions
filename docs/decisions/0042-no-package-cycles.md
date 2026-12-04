---
status: accepted
decision-makers: Maintainers
group: Duplication and structure
---

# A source set's packages do not import each other in a cycle

## Context and Problem Statement

Two packages that import each other, such as a `json` package and the package above it, are one package in two folders: neither can be understood, tested or moved without the other, and splitting a package that has grown past 20 classes ([record 0007](0007-no-package-holds-more-than-20-classes.md)) can make one.

## Considered Options

* **A check of each source set's imports, by the plugin**
* **An ArchUnit test the plugin adds to each repo's tests**: a test dependency and a test class in every repo, and its result among the tests rather than the checks
* **No rule**

## Decision Outcome

`checkPackageCycles` reads each source set's package and import lines, and fails if packages import each other in a cycle, naming the packages. With star imports and fully qualified names refused ([record 0037](0037-a-fully-qualified-name-is-written-only-where-two-types-share-a-simple-name.md)), the imports name every use of another package.

### Consequences

* `checkPackageCycles` runs in `check`, for every source set, skipped with `codeStyle = NONE`; `underTest.codeStyleExcludes` leaves paths out.
* A repo with a cycle moves what both packages need into one of them, or into a package of its own.
