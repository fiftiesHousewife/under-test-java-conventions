---
status: accepted
decision-makers: Maintainers
group: Build
---

# check works with Gradle's configuration cache

## Context and Problem Statement

A plugin whose tasks can't be stored in Gradle's configuration cache stops every build applying it from using the cache, so each build configures from scratch. A repo that turns the cache on finds out only when the build fails.

## Considered Options

* **Every task the plugin adds or configures works with the configuration cache, tested in CI's environment**
* **Leave it to each repo**: one task that breaks the cache breaks it for the whole build

## Decision Outcome

`check`, with everything it runs, works with the configuration cache, including with `CI` set, as the steps CI alone runs change what tasks do. The plugin's task actions use no build-script state, and settings set after a task exists are read when it runs.

### Consequences

* `BuildOutputTest` runs `check --configuration-cache` on a clean sample with `CI=true`.
* The README says `check` works with the configuration cache.
