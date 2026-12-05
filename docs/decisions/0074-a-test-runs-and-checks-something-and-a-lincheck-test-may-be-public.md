---
status: accepted
decision-makers: Maintainers
group: Tests
---

# A test runs and checks something, and a Lincheck test may be public

## Context and Problem Statement

[Record 0069](0069-a-test-runs-and-checks-something.md) fails a public JUnit 5 test class, as JUnit 5 needs none to be public. Lincheck, which tests concurrent code by calling a class's methods from several threads, creates the test class by reflection, and fails if it isn't public. A repo using it had to mark each such class `// NOPMD`, which its readers then see.

## Considered Options

* **Leave out of the rule a class with a method annotated `@Operation`, Lincheck's mark for what it calls**
* **A setting turning the rule off in a project**: off for every test there, for the sake of one kind
* **Leave each to a `// NOPMD`**: a mark in code people read

## Decision Outcome

As record 0069: PMD's `UnitTestShouldUseTestAnnotation` and `DetachedTestCase` (a test method that never runs), `UnnecessaryBooleanAssertion` (an assertion of a constant) and `JUnitJupiterTestShouldBePackagePrivate` fail the build. A class with a method annotated `@Operation` is left out of the last.

### Consequences

* Replaces [record 0069](0069-a-test-runs-and-checks-something.md).
* The rule's `violationSuppressXPath` matches the annotation by its simple name. TestRulesTest checks a public JUnit 5 test is reported and a Lincheck test is not.
