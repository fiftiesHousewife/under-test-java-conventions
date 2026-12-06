---
status: accepted
decision-makers: Maintainers
group: Duplication and structure
---

# A lambda parameter never used says so in its name

## Context and Problem Statement

Unused code fails the build ([record 0038](0038-unused-private-code-parameters-locals-and-assignments-fail-the-build.md)), but PMD's rules don't look at a lambda's parameters. A lambda that ignores one, such as `key` in `computeIfAbsent(name, key -> new ArrayList<>())`, reads as though the key matters. The functional interface fixes the parameter, so it can't be removed, only named to say it is unused.

## Considered Options

* **Fail on a lambda parameter never used, unless it is named `_` or starts `ignored` or `unused`**
* **Advice only**: the fix is a rename, never a judgement
* **Error Prone's unused-variable check**: it doesn't look at lambda parameters either

## Decision Outcome

A lambda parameter the lambda never uses fails the build, unless it is named `_` (Java 22 and later) or a name starting `ignored` or `unused` (before Java 22, where `_` is not a name), as PMD's own unused rules accept.

### Consequences

* `UnusedLambdaParameter`, the plugin's own PMD rule, in pmd-ruleset.xml. UnusedRulesTest and the every-rule samples have a breach of it.
* Tried on two repos applying the plugin: 153 and 21 such parameters, each a rename.
