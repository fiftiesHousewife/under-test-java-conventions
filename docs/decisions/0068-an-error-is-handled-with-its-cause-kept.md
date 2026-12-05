---
status: accepted
decision-makers: Maintainers
group: Bugs and APIs
---

# An error is handled with its cause kept, and catching everything is advice

## Context and Problem Statement

Error handling is where AI-written code most often goes wrong, by reviews of such code: an exception rethrown without the one it caught, so the stack trace that would explain a failure is lost; a raw `RuntimeException` thrown, which a caller can't tell from any other; a caught exception rethrown unchanged, which does nothing; `equals(null)`, which is always false; and a method meant to override another missing `@Override`, so a misspelt name silently overrides nothing. Catching `Exception` or `RuntimeException` hides failures too, but it is often deliberate at a boundary: code running inside another program, or reflection where any failure means "not available".

## Considered Options

* **PMD's rules for each, failing; catching `Exception`, `RuntimeException`, `Throwable` or `Error` as advice**
* **Catching everything failing too**: on code it was tried on, most such catches were deliberate boundaries, each needing a suppression
* **PMD's `CloseResource` and `CompareObjectsWithEquals` too**: on code they were tried on, most findings were resources closed elsewhere and deliberate identity checks; SpotBugs already finds streams left open

## Decision Outcome

PMD's `PreserveStackTrace`, `AvoidThrowingRawExceptionTypes`, `AvoidRethrowingException`, `EqualsNull` and `MissingOverride` fail the build. `AvoidCatchingGenericException` is advice. A switch case falling through needs no rule: the compiler warns of it, and every warning is an error ([record 0013](0013-compiled-on-java-25-with-every-warning-an-error.md)).

### Consequences

* ErrorHandlingTest has a breach of each, and checks catching `RuntimeException` is advised.
* A repo moving to this version passes the caught exception on as the cause, throws a specific exception type, and adds `@Override`.
