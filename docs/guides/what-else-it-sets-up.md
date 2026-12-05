# What else it sets up

Beside the checks, the plugin sets up a repo's build the same way everywhere.

## Compiling

* **Java 25 by toolchain.** A repo may still build for an older Java with `options.release`
  ([record 0013](../decisions/0013-compiled-on-java-25-with-every-warning-an-error.md),
  [record 0024](../decisions/0024-compiling-for-an-older-java-is-not-a-warning-that-fails-the-build.md)).
* **Every warning about the code is an error** (`-Xlint:all -Werror`), and parameter names are kept.
* **Error Prone runs in javac**, in a JVM of its own, so every Java compilation is forked. Each source set compiles
  against JSpecify's annotations and the Checker Framework's
  ([record 0070](../decisions/0070-error-prone-checks-the-code-as-it-compiles.md),
  [record 0071](../decisions/0071-nullaway-checks-code-marked-nullmarked.md)).
* **Archives are built reproducibly:** the same code gives the same jar.

## Libraries

* **Lombok, JUnit and AssertJ** at the plugin's versions.
* **Logging:** the SLF4J API, with Log4j 2 behind it at run time for an application. A library (one that applies
  `java-library`) gets Log4j for its own tests only, leaving its users to choose their logging; `underTest.logging =
  false` adds neither, for code that logs nothing
  ([record 0021](../decisions/0021-a-library-leaves-its-users-to-choose-their-logging.md),
  [record 0030](../decisions/0030-code-that-logs-nothing-can-leave-out-the-logging-dependencies.md)).

## Tests

* **A test run ends in one line:** "All 7 tests passed.", or "3 of 7 tests failed. Report:
  build/reports/tests/test/index.html", naming the report by a path from the project's folder. In a quiet build
  (`--quiet`), nothing shows a person's home folder; `underTest.listEachTest` shows each test's result
  ([record 0032](../decisions/0032-a-test-run-ends-in-one-line-naming-its-report-by-a-path-from-the-project.md),
  [record 0035](../decisions/0035-a-repo-can-list-each-tests-result-in-a-quiet-build.md)).
* **Integration tests are their own suite**, in `src/integrationTest`, with the unit tests' libraries. `check` runs them,
  and in CI one that didn't run fails the build
  ([record 0033](../decisions/0033-integration-tests-are-their-own-suite-run-by-check-and-in-ci-none-may-skip.md)).
* **Mockito's agent:** a test JVM on JDK 21 or later with Mockito 5 or later starts with Mockito's agent, which those
  JDKs warn about attaching at run time; with an older JDK or Mockito, Mockito attaches it itself
  ([record 0062](../decisions/0062-a-test-jvm-on-jdk-21-or-later-starts-with-mockitos-agent-when-its-mockito-has-one.md)).
* **Mutation testing** is available as `pitest`, with a plain-English summary after it
  ([record 0015](../decisions/0015-mutation-testing-is-available-not-required.md)).

## Dependencies and the build

* **Out-of-date dependencies** are reported by `dependencyUpdates`, and checked in CI
  ([record 0016](../decisions/0016-out-of-date-dependencies-are-reported.md)).
* **`check` works with the configuration cache**
  ([record 0061](../decisions/0061-check-works-with-gradles-configuration-cache.md)).
