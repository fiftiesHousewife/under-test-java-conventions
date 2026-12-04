---
status: accepted
decision-makers: Maintainers
group: Tests
---

# Main code only tests call is advice

## Context and Problem Statement

Accessors and constructors kept in main code for tests alone grow the code tests have to cover, and widen what other code may call.

## Considered Options

* **Advice, reporting each main-code method that only test code calls, found by name**
* **Fail the build**: found by name, so a library's API meant for others, or an overload, would fail it wrongly
* **Error Prone's `@VisibleForTesting` checks**: a compiler plugin, and an annotation each repo must remember to write

## Decision Outcome

`testOnlyCodeAdvice` reports each method declared in main code, not private and not overriding another, whose name is called in test code but nowhere in main code, in `build/reports/advice/test-only-code.txt`, with one line in the build's output when it finds any. It never fails the build.

### Consequences

* `testOnlyCodeAdvice` runs in `check`, skipped with `codeStyle = NONE`; `underTest.codeStyleExcludes` and `underTest.adviceExcludes` leave main-code paths out.
* By name only: a name main code calls hides an overload only tests use, and constructors aren't checked.
