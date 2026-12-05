---
status: accepted
decision-makers: Maintainers
group: Build
---

# The plugin checks its own Java with its last release

## Context and Problem Statement

The plugin's own PMD rules are Java, held to none of the standards they help enforce: detekt checks this repo's Kotlin ([record 0060](0060-detekt-checks-this-repos-own-kotlin-and-nothing-of-it-reaches-a-repo-applying-the-plugin.md)), and nothing checked its Java. Applied to them, the plugin found two possible null dereferences, methods over the complexity limits, Javadoc on package-private code, and a trailing-comment bug its unit tests now catch.

## Considered Options

* **This build applies the plugin's last release, pinned like any repo's, to its own Java**
* **Apply the plugin being built**: a build can't apply the plugin it builds
* **No check of its own Java**

## Decision Outcome

This build applies the plugin's last release from Maven Central, at the version in the version catalogue, raised after each release. The checks that read compiled classes (forbidden APIs, SpotBugs, JaCoCo) read only the Java compiler's output: the rest is Kotlin and build scripts, which detekt checks. Checkstyle and PMD read only Java sources anyway. The rules' unit tests run each through PMD's API, so their coverage counts.

### Consequences

* `check` runs every check of the plugin on `src/main/java`, with the line coverage floor and its other evidence.
* Each release is checked by the one before it; a new rule reaches the plugin's own code a release later.
