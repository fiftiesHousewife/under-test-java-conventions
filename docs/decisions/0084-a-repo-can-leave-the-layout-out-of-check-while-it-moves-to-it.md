---
status: accepted
decision-makers: Maintainers
group: Settings
---

# A repo can leave the layout check out of check while it moves to it

## Context and Problem Statement

Laying out a repo's code with the formatter of [record 0083](0083-java-is-laid-out-by-palantir-java-format.md) changes most of its files: 1,805 of 2,099 in one trial. A repo moving to the plugin's newer version may want to do that in a commit of its own, after fixing what the other checks find.

## Considered Options

* **A setting, `underTest.format`, on by default, whose `false` leaves `spotlessCheck` out of `check`**
* **No setting: the layout fails the build from the first build on the new version**

## Decision Outcome

`underTest.format` is `true` unless set: `check` runs `spotlessCheck`. With `false`, `check` leaves it out, and `spotlessCheck` and `spotlessApply` still run when named. With `underTest.codeStyle = NONE` it is left out too.

### Consequences

* Set in the build script or as a Gradle property, `underTest.format=false`, as every setting can be.
* FormatTest has a sample laid out otherwise that passes `check` with the setting `false`.
