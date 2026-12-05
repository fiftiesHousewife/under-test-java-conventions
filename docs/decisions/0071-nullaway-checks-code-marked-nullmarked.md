---
status: accepted
decision-makers: Maintainers
group: Bugs and APIs
---

# NullAway checks code marked @NullMarked

## Context and Problem Statement

A null dereference is a commonest Java failure, and the type system doesn't say what may be null. JSpecify's annotations do: `@NullMarked` on a package or class makes its types non-null unless marked `@Nullable`. NullAway checks code against them as it compiles. Checking a whole codebase at once fails every existing file; checking only code a repo has marked lets it adopt the annotations a package at a time.

## Considered Options

* **NullAway, in Error Prone, only in code marked `@NullMarked`, in JSpecify mode**
* **NullAway everywhere**: an existing codebase fails until every file is annotated
* **The Checker Framework's nullness checker**: thorough, but slower, and more work to adopt

## Decision Outcome

NullAway runs as an Error Prone check, failing the build, in code marked `@NullMarked` only, reading JSpecify's annotations, which each source set compiles against. Code not marked is not checked.

### Consequences

* Depends on [record 0070](0070-error-prone-checks-the-code-as-it-compiles.md).
* ErrorProneTest checks that a dereference of a `@Nullable` value in `@NullMarked` code fails, and that unmarked code compiles.
