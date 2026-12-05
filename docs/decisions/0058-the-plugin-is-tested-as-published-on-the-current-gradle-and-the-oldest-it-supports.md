---
status: accepted
decision-makers: Maintainers
group: Build
---

# The plugin is tested as published, on the current Gradle and the oldest it supports

## Context and Problem Statement

Tests that load the plugin from the build's class path can't see a resource left out of the jar, a wrong POM or a plugin marker pointing nowhere. A plugin built on the latest Gradle can use an API older Gradle lacks.

## Considered Options

* **A sample build applies the plugin by id and version from a local copy of what would be published, on this build's Gradle and on the oldest supported**
* **Class-path tests only**
* **Every Gradle version since the oldest**: slow, for little more than its two ends

## Decision Outcome

`check` publishes the plugin to `build/local-repo`, as it would go to Maven Central, and a sample build applies it from there on this build's Gradle and on Gradle 9.1, the first to run on and fully support Java 25. The plugin's classes target Java 21, the oldest JDK Gradle 9.1 runs on, whichever JDK builds them.

### Consequences

* `PublishedPluginTest`; the oldest version is `oldest-gradle` in the version catalogue.
* The README says the plugin needs Gradle 9.1 or later, on JDK 21 or later, with a JDK 25 for the toolchain.
