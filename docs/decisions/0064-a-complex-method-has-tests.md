---
status: accepted
decision-makers: Maintainers
group: Coverage and evidence
---

# A complex method has tests: no method leaves more than two of its paths untested

## Context and Problem Statement

The line coverage floor ([record 0010](0010-line-coverage-at-least-80-percent.md)) is a project's total: a complex method with no test at all passes, as long as enough simple code elsewhere is tested. A method's complexity is where its bugs are, so an untested complex method is the gap that matters most.

## Considered Options

* **JaCoCo's count of a method's untested paths (missed cyclomatic complexity) at most two**
* **Line coverage per method**: fails simple getters and one-line delegation left untested, where a test adds nothing
* **A custom task matching complexity against coverage**: JaCoCo already counts both

## Decision Outcome

No method may leave more than two of its paths untested, counted as JaCoCo's missed cyclomatic complexity. A method of complexity one or two passes untested; an untested method of three or more paths fails, as does one whose tests leave three or more of its paths unrun. `underTest.maxUntestedPaths` changes the two.

### Consequences

* A rule on `jacocoTestCoverageVerification`, beside the line coverage floor; JaCoCo's message names each method.
* Methods Lombok generates are not counted, as JaCoCo leaves them out.
* CoverageTest checks that an untested method of three paths fails however much else is covered, that the setting raises the limit, and that Lombok's methods pass untested.
