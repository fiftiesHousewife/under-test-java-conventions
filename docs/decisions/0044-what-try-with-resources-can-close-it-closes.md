---
status: accepted
decision-makers: Maintainers
group: Bugs and APIs
---

# What a try-with-resources statement can close, it closes

## Context and Problem Statement

A `finally` block closing a resource by hand forgets one, closes them in the wrong order, or loses the first exception when closing throws another.

## Considered Options

* **PMD's `UseTryWithResources`**
* **No rule**

## Decision Outcome

A resource closed in a `finally` block that a try-with-resources statement could close fails the build.

### Consequences

* PMD's `UseTryWithResources` (pmd-ruleset.xml), in every source set's `pmd` task.
