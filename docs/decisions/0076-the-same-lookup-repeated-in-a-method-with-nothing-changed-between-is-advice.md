---
status: accepted
decision-makers: Maintainers
group: Duplication and structure
---

# The same lookup repeated in a method, with nothing changed between, is advice

## Context and Problem Statement

[Record 0049](0049-a-lookup-repeated-in-a-method-is-advice.md) reports a lookup made again with the same receiver and arguments. A review of the advice on a repo applying the plugin found it reporting a lookup made again on purpose, after a call that changed what it reads: a file's path resolved, the file written by another call, then resolved again to read it.

## Considered Options

* **Leave out a repeat with a statement that only calls something between it and the lookup before**
* **Only known pure lookups** (`Map.get`, `Path.resolve`): misses a repo's own lookups
* **Keep record 0049 as it is**

## Decision Outcome

As record 0049, a lookup made more than once in one method or constructor is reported by `pmdAdvice` at its second appearance, unless a statement that only calls something, such as `write(...)` or `run()`, comes wholly between the two. It never fails the build.

### Consequences

* Replaces [record 0049](0049-a-lookup-repeated-in-a-method-is-advice.md).
* `RepeatedLookup`, the plugin's own PMD rule. On the repo reviewed, 42 findings became 34.
