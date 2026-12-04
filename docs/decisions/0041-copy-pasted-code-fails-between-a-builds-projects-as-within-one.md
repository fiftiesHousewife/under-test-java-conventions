---
status: accepted
decision-makers: Maintainers
group: Duplication and structure
---

# Copy-pasted code fails between a build's projects as within one

## Context and Problem Statement

Each project's copy-paste check sees only that project's code. A class copied whole from one project of a build into another, or a method in two of them, passes every project's check.

## Considered Options

* **One copy-paste run over the main code of every project applying the plugin**
* **Each project's run over every project's code**: the same copies found once for each project, and the same work done as many times
* **No rule**

## Decision Outcome

`cpdAcrossProjects` runs PMD's copy-paste detector, at `underTest.cpdMinimumTokens` (50), over the main source sets of every project in the build that applies the plugin, and fails on any copy. It runs in the first of those projects by path, wherever the root project applies the plugin or not, and is skipped in the others and in a build of one project.

### Consequences

* `cpdAcrossProjects` runs in `check`; each project's `underTest.codeStyleExcludes` leaves its own paths out.
* Test code is left out: tests of two projects often build the same fixtures, and are held to the 50 tokens in each project's own `cpdCheck`.
* A copy within one project is reported by both checks.
