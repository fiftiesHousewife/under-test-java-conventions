# java-conventions

[![build](https://img.shields.io/github/actions/workflow/status/fiftiesHousewife/under-test-java-conventions/build.yml?branch=main&label=build)](https://github.com/fiftiesHousewife/under-test-java-conventions/actions/workflows/build.yml)
[![maven central](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Frepo1.maven.org%2Fmaven2%2Fio%2Fgithub%2Ffiftieshousewife%2Fjava-conventions%2Fmaven-metadata.xml&label=maven%20central)](https://central.sonatype.com/artifact/io.github.fiftieshousewife/java-conventions)
[![runs on](https://img.shields.io/badge/runs%20on-Gradle%209.1%2B%2C%20JDK%2021%2B-blue)](#quick-start)
[![licence](https://img.shields.io/badge/licence-Apache--2.0-blue)](LICENSE)
[![decisions](https://img.shields.io/badge/decisions-MADR-informational)](docs/decisions/README.md)

Part of under-test.

**One set of code-quality standards for Java, as one Gradle plugin: each repo applies a pinned version instead of
keeping its own copy of the rules.**

## What it does

* **For Java repos on Gradle**, and especially code written with AI assistants: its checks aim at the slips such code
  makes, such as comments that repeat the code, exceptions that lose their cause, and complex methods left untested.
* **One rule set, pinned:** Checkstyle, PMD and its copy-paste detector, SpotBugs with FindSecBugs, Error Prone with
  NullAway, forbidden APIs and coverage floors, with the rule files and tool versions inside the plugin. A rule changes
  in one place, and reaches a repo when it moves to the new version.
* **Checks and advice:** `./gradlew check` fails on any breach; the advice reports what may be worth changing, and
  never fails the build. Each standard has a [decision record](docs/decisions/README.md) saying why.

## Quick start

```kotlin
// settings.gradle.kts
pluginManagement {
    repositories {
        gradlePluginPortal() // the versions report's Gradle plugin is only here
        mavenCentral()
    }
}

// build.gradle.kts
plugins {
    id("io.github.fiftieshousewife.java-conventions") version "0.10.0"
}
```

```shell
./gradlew check
```

## What you get

```text
[ERROR] src/main/java/com/example/Basket.java:12:5: Cyclomatic Complexity is 7 (max allowed is 5). [CyclomaticComplexity]
src/main/java/com/example/Basket.java:30:	PreserveStackTrace:	Thrown exception does not preserve the stack trace of e
src/main/java/com/example/Basket.java:41: error: [ReturnValueIgnored] Return value of 'trim' must be used
3 of 7 tests failed. Report: build/reports/tests/test/index.html
Advice: 2 methods are called only by tests; see build/reports/advice/test-only-code.txt
```

## Guides

| Guide | |
|---|---|
| [The standards](docs/guides/standards.md) | Every standard, what checks it, and its decision record |
| [Settings](docs/guides/settings.md) | What an organisation or a repo can change, and the defaults |
| [What else it sets up](docs/guides/what-else-it-sets-up.md) | The toolchain, compiler, libraries, logging, test output and Mockito's agent |
| [Moving to the plugin](docs/guides/moving-to-the-plugin.md) | Adopting it, moving to a new version, and marking a deliberate exception |
| [Common breaches](docs/guides/common-breaches.md) | The rules AI-written code breaks most, with code that breaks each and code that doesn't |
| [Running in a sandbox](docs/guides/running-in-a-sandbox.md) | Running the checks where an AI assistant's sandbox refuses some connections |
| [Release notes](docs/releases/) | What changed in each version, and how to move to it |
| [AGENTS.md](AGENTS.md) | Building, testing and releasing the plugin itself |

## Limits

* It needs Gradle 9.1 or later, running on JDK 21 or later, and a JDK 25 for the toolchain.
* It checks Java: Kotlin in the same project is left to the project.
* The advice reads code by its shape, and can be wrong; code a framework calls by reflection looks unused.
* Error Prone runs javac in a JVM of its own, so compiling is slower than without the plugin.

## Licence

Apache License 2.0; see [LICENSE](LICENSE).
