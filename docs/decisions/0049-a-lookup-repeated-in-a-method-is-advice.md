---
status: replaced by 0076
decision-makers: Maintainers
group: Duplication and structure
---

# The same lookup repeated in a method is advice

## Context and Problem Statement

The same lookup written several times in one method, such as one map lookup written four times, does the work again each time and makes a reader check that each is the same.

## Considered Options

* **Advice, reporting a lookup repeated with the same receiver and arguments**
* **Fail the build**: a lookup made again after what it reads has changed is right, and a rule can't always tell
* **No rule**

## Decision Outcome

A call named like a lookup (`get...`, `is...`, `has...`, `contains...`, `find...`, `lookup...`, `resolve...`) with at least one argument, on a variable, field, `this` or class, with only variables, fields and literals as arguments, made more than once in one method or constructor, is reported by `pmdAdvice` at its second appearance. It never fails the build.

### Consequences

* `RepeatedLookup` in pmd-advice.xml, the plugin's own PMD rule.
