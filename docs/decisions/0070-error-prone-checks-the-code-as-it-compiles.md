---
status: replaced by 0078
decision-makers: Maintainers
group: Bugs and APIs
---

# Error Prone checks the code as it compiles

## Context and Problem Statement

Some bugs are plain in the source but beyond PMD and SpotBugs, or found by them later and less precisely: a return value that must be used and isn't, such as `text.trim();` or a `Future` dropped; a switch over an enum missing a case; `printStackTrace()` in a catch block; a `toString()` that prints only an object's identity. Reviews of AI-written code find ignored results among its commonest slips. Error Prone finds these in javac, with the types javac knows.

## Considered Options

* **Error Prone in javac: its error-level checks, and four of its warnings as errors**
* **All its warnings too**: the build makes every warning an error ([record 0013](0013-compiled-on-java-25-with-every-warning-an-error.md)), and many are matters of style, such as preferring an arrow switch
* **Through the `net.ltgt.errorprone` Gradle plugin**: one more tool from the Gradle Plugin Portal ([record 0023](0023-spotbugs-pit-and-cpd-run-from-their-command-lines-and-only-the-versions-report-comes-from-the-plugin-portal.md)), for a few lines of javac options

## Decision Outcome

Every Java compilation runs Error Prone, from Maven Central at the plugin's version, in a javac of its own JVM: its error-level checks, with its warnings off except `FutureReturnValueIgnored`, `MissingCasesInEnumSwitch`, `CatchAndPrintStackTrace` and `ObjectToString`, as errors. `underTest.codeStyleExcludes` leaves paths out, as do the sources annotation processors generate; `underTest.codeStyle = NONE` turns it off. Each source set compiles against the Checker Framework's annotations (the 3.x line, which code for Java 8 can use): many libraries carry them without depending on them, and Error Prone reading a library's annotations would make javac warn of the missing types.

### Consequences

* A deliberate use is marked `@SuppressWarnings("CheckName")`, with a comment saying why.
* Error Prone runs on JDK 21 and later, in the toolchain's javac, and checks code compiled for older Java too.
* ErrorProneTest has a breach of each chosen warning and of an error-level check; tried on two repos, it found nine deliberate uses (JNDI probes, a method lookup used as a test of existence) and no false failures once the Checker Framework's annotations were on the class path.
