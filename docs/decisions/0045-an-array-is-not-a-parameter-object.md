---
status: accepted
decision-makers: Maintainers
group: Size and simplicity
---

# An array read only by constant indexes is not a parameter object

## Context and Problem Statement

Under the limit of three parameters ([record 0003](0003-at-most-three-parameters-and-three-record-components.md)), separate values were passed as one array, such as `new String[] {dialect, how, run}`, and read back as `values[0]`, `values[1]` and `values[2]`. Each value loses its name and its type, and the limit no longer does its job.

## Considered Options

* **A rule against an array parameter, or a local array made in place, read only by constant indexes**
* **No rule**

## Decision Outcome

An array parameter, or a local array made from an initializer or `new`, read at least twice and only by constant indexes, fails the build: a record or a builder names each value. A `main` method's arguments and a varargs parameter are left alone, and so is an array from elsewhere, such as the result of `split`.

### Consequences

* PMD's `ArrayAsParameterObject` (pmd-ruleset.xml), in every source set's `pmd` task.
