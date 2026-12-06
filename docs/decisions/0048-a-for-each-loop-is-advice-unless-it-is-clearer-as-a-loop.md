---
status: replaced by 0075
decision-makers: Maintainers
group: Style
---

# A for-each loop is advice, never failing the build, unless it is clearer as a loop

## Context and Problem Statement

Advising every for-each loop ([record 0012](0012-for-each-loops-are-advice.md)) buried the loops worth turning into streams among those that should stay loops. Most loops a review kept were of kinds a rule can tell apart: a loop that exits early or keeps a running value, one calling code that throws a checked exception, which a lambda can't throw, and one that builds a string or fills several collections, which a stream says no more plainly.

## Considered Options

* **Leave out the loops clearer as loops, telling them apart by what the body does**
* **Advise every loop**, as before
* **No advice**

## Decision Outcome

A for-each loop is reported by `pmdAdvice`, suggesting a stream or `forEach`, unless its body (not counting lambdas and classes declared in it): returns, breaks, continues or throws; assigns to a local declared before the loop; calls a method or constructor that throws a checked exception; only appends to one builder; or adds to more than one collection. It never fails the build.

### Consequences

* `PreferStreamsToForEachLoops` in pmd-advice.xml is the plugin's own PMD rule, a class in its jar that PMD loads, since telling a checked exception apart needs PMD's types.
* Replaces [record 0012](0012-for-each-loops-are-advice.md).
