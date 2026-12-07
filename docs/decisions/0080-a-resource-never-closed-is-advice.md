---
status: accepted
decision-makers: Maintainers
group: Bugs and APIs
---

# A resource never closed is advice

## Context and Problem Statement

A stream, connection or result set opened and never closed holds a file handle, a socket or a database cursor until the garbage collector finds it, if it ever does. What try-with-resources can close, it closes ([record 0044](0044-what-try-with-resources-can-close-it-closes.md)), but that rule finds only a resource closed by hand in a `finally` block, not one never closed at all. A review of two repos applying the plugin with IntelliJ's inspections found 6 and 3 resources outside try-with-resources.

## Considered Options

* **Advice: PMD's CloseResource, reported by `pmdAdvice`**
* **Fail on it**: PMD can't follow a resource closed by what wraps it, nor one a framework or its owner closes, such as a result set closed with its statement
* **Error Prone's MustBeClosedChecker**: only for methods annotated `@MustBeClosed`, which the JDK's aren't

## Decision Outcome

A resource opened and never closed is advice, reported and never failing the build: PMD's CloseResource with its defaults.

### Consequences

* CloseResource in pmd-advice.xml. AdviceTest has a resource never closed, advised, and one closed by try-with-resources, not.
* Tried on two repos applying the plugin: 7 and 3 findings, some of them resources rightly closed by what wraps them, which is why it is advice.
