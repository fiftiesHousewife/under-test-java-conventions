---
status: accepted
decision-makers: Maintainers
group: Style
---

# A for-each loop is advice, never failing the build, unless it is clearer as a loop, including a nested or long one

## Context and Problem Statement

[Record 0048](0048-a-for-each-loop-is-advice-unless-it-is-clearer-as-a-loop.md) left out loops whose body exits early, keeps a running value, calls what throws a checked exception, builds one string or fills several collections. A review of the advice on a repo applying the plugin found two more kinds a stream says no more plainly: a loop holding another loop, such as one filling a builder for each pair of two lists, and a loop doing several things in turn, such as writing a record field by field. The loops worth a stream were short: a filter, a mapping, an add.

## Considered Options

* **Also leave out a loop whose body holds another loop, or has more than two statements**
* **Advise only named shapes** (a search, a filter-and-add, a map-and-add): misses short loops of other shapes worth a stream
* **Keep record 0048 as it is**

## Decision Outcome

A for-each loop is reported by `pmdAdvice`, suggesting a stream or `forEach`, unless its body (not counting lambdas and classes declared in it): returns, breaks, continues or throws; assigns to a local declared before the loop; calls a method or constructor that throws a checked exception; only appends to one builder; adds to more than one collection; holds another loop; or has more than two statements. It never fails the build.

### Consequences

* Replaces [record 0048](0048-a-for-each-loop-is-advice-unless-it-is-clearer-as-a-loop.md).
* `PreferStreamsToForEachLoops`, the plugin's own PMD rule. On the repo reviewed, 107 findings became 86.
