---
status: proposed
decision-makers: Maintainers
group: Build
---

# detekt checks this repo's own Kotlin, and nothing of it reaches a repo applying the plugin

## Context and Problem Statement

The plugin and its tests are Kotlin, which the plugin's own Java standards don't check. Unchecked, the code holding the standards would be held to none.

## Considered Options

* **detekt on the plugin, its tests and the build scripts, in this build only**
* **detekt applied by the plugin too**: a Kotlin tool imposed on Java repos
* **No check**

## Decision Outcome

detekt, on its default rules with [this repo's configuration](../../config/detekt.yml), runs in `check` on `src/main/kotlin`, the tests and the build scripts. It runs on the Kotlin it was built with. The plugin's jar and POM carry nothing of it.

### Consequences

* `./gradlew check` runs it; its findings are fixed, not suppressed.
* The Gradle daemon needs 2 GiB of heap and 1 GiB of metaspace, as detekt and the Kotlin compiler run inside it (`gradle.properties`).
