---
status: accepted
decision-makers: Maintainers
group: Bugs and APIs
---

# A deliberate use of a forbidden API is marked with any annotation named SuppressForbidden

## Context and Problem Statement

Some code uses a forbidden API on purpose, such as a tool that writes to `System.out` as its interface. The forbidden-APIs check ([record 0009](0009-forbidden-apis.md)) recognises only its own `de.thetaphi.forbiddenapis.SuppressForbidden` unless told otherwise, so a repo marking such a use with an annotation of its own had to set `suppressAnnotations` on each check itself, or put forbiddenapis on its compile class path.

## Considered Options

* **Any annotation named `SuppressForbidden`, in any package (`**.SuppressForbidden`)**
* **Only forbiddenapis' own annotation**: a dependency on the check, in the repo's code, for one annotation
* **A setting naming the annotation**: one more setting, for a name every repo can share

## Decision Outcome

Every forbidden-API check recognises an annotation named `SuppressForbidden` in any package, on a class, method or field, as marking its uses deliberate. A repo writes its own, with retention `CLASS` or `RUNTIME` so the check sees it in the class files.

### Consequences

* The `forbiddenApis` extension's `suppressAnnotations` is `**.SuppressForbidden`, which each check takes, including one for a source set added later.
* ForbiddenApisEverywhereTest checks that a use marked with a repo's own annotation passes.
* A repo can still set `suppressAnnotations` itself, to add or change annotations.
