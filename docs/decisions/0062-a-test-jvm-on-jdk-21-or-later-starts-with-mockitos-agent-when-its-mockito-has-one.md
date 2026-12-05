---
status: accepted
decision-makers: Maintainers
group: Build
---

# A test JVM on JDK 21 or later starts with Mockito's agent, when its Mockito has one

## Context and Problem Statement

Starting every test JVM with `mockito-core` on its class path with that jar as its agent ([record 0034](0034-a-test-jvm-with-mockito-starts-with-mockitos-agent.md)) broke test JVMs whose Mockito's jar is no agent: Mockito 4's jar declares no `Premain-Class`, so a JVM started with it as `-javaagent` exits before any test runs. Repos testing on an older JDK pin Mockito 4, the last to run on Java 8. The agent was started only to stop JDK 21 and later warning about a library attaching one as the JVM runs; older JDKs don't warn.

## Considered Options

* **Start the agent only for a test JVM on JDK 21 or later, and only when the Mockito jar declares `Premain-Class` (Mockito 5 and later)**
* **Keep starting it whenever Mockito is there**: each repo on Mockito 4 or an older JDK turns it off with `underTest.mockitoAgent = false`
* **Start it only on JDK 21 or later**: still breaks Mockito 4 on JDK 21

## Decision Outcome

Every test task, as it starts, looks for `mockito-core-*.jar` on its class path. The test JVM gets it as its agent, with class sharing off, when that JVM runs JDK 21 or later and the jar's manifest has a `Premain-Class`. Otherwise Mockito attaches its agent itself, as it does without the plugin. `underTest.mockitoAgent = false` still turns the agent off everywhere.

### Consequences

* Replaces [record 0034](0034-a-test-jvm-with-mockito-starts-with-mockitos-agent.md).
* TestRunsTest checks that a test JVM with Mockito 5 starts with its agent, and that one with Mockito 4 starts without it and runs its tests.
* A repo that set `underTest.mockitoAgent = false` only to get past this can remove it.
