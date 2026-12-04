---
status: accepted
decision-makers: Maintainers
group: Duplication and structure
---

# Copies of 25 tokens or more are advice, never failing the build

## Context and Problem Statement

The copy-paste check fails from 50 tokens ([record 0006](0006-copy-pasted-code-fails-from-50-tokens.md)). Smaller copies, a two-line helper written in two classes or one expression in four, stay hidden below it, and are fixed in one place and left in the others.

## Considered Options

* **A second copy-paste run at 25 tokens, as advice**
* **Fail from 25 tokens**: at that size boilerplate, such as a short builder chain, is found too, and a build failing on it would be suppressed rather than read
* **No rule**

## Decision Outcome

`cpdAdvice` runs PMD's copy-paste detector at 25 tokens over every source set's Java and writes what it finds to `build/reports/cpd/advice.txt`, with one line in the build's output when it finds any. It never fails the build.

### Consequences

* `cpdAdvice` runs in `check`, skipped with `codeStyle = NONE` or when there is no Java code; `underTest.codeStyleExcludes` and `underTest.adviceExcludes` leave paths out of it.
* Copies of 50 tokens or more are in its report too, and fail `cpdCheck` as before.
