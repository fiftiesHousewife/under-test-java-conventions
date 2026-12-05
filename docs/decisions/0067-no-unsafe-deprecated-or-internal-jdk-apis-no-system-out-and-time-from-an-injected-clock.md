---
status: accepted
decision-makers: Maintainers
group: Bugs and APIs
---

# No unsafe, deprecated or internal JDK APIs, no System.out, and time from an injected Clock

## Context and Problem Statement

Some JDK APIs are unsafe, deprecated or internal; `System.out` bypasses logging; reading the clock directly makes code untestable in time. [Record 0009](0009-forbidden-apis.md) also forbade non-portable JDK APIs, by forbiddenapis' `jdk-non-portable` set: every class outside the Java SE packages. That set forbids exported, documented JDK modules too, such as the JDK's own HTTP server (`com.sun.net.httpserver`, module `jdk.httpserver`) and `com.sun.management`, which every OpenJDK-based JDK ships. Code standing in for a service in tests uses that server, and the set can't allow one package: forbiddenapis decides what is non-portable from the running JDK, not from a signature a setting could suppress.

## Considered Options

* **Forbid the unsafe, deprecated and internal APIs, without the non-portable set**
* **Keep the non-portable set, with a setting to turn it off**: one more setting, for a set whose remaining value is small
* **Keep it, each use marked `@SuppressForbidden`**: a mark on every class using a supported JDK API

## Decision Outcome

The forbidden-APIs check fails the build on: unsafe, deprecated and internal JDK APIs; `System.out` and `System.err`; reflection tricks; `java.util.logging` (log through Lombok `@Slf4j`); and `now()` and `currentTimeMillis()` (inject a `java.time.Clock`). The JDK's exported APIs outside Java SE, such as `com.sun.net.httpserver`, are allowed.

### Consequences

* Replaces [record 0009](0009-forbidden-apis.md).
* The JDK sets are forbiddenapis' bundled `jdk-unsafe`, `jdk-deprecated`, `jdk-internal`, `jdk-system-out` and `jdk-reflection`; the logging and clock signatures ship in the plugin. `jdk-internal` still forbids the JDK's internal classes, such as `sun.misc.Unsafe`, and the compiler refuses classes of packages a module doesn't export.
* ForbiddenApisEverywhereTest checks that the JDK's HTTP server passes and `sun.misc.Unsafe` still fails.
