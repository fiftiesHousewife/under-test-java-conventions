---
status: replaced by 0074
decision-makers: Maintainers
group: Tests
---

# A test runs, and checks something

## Context and Problem Statement

A test can pass without testing anything: a method meant as a test but missing `@Test` never runs, and an assertion of a constant, such as `assertTrue(true)`, can't fail. AI-written tests reach high coverage with weak checks. JUnit 5 test classes and methods don't need to be public, and making them so suggests they are API.

## Considered Options

* **PMD's rules for each, failing**
* **A minimum mutation score by default**: catches weak tests in general, at the cost of a slow build; kept for later

## Decision Outcome

PMD's `UnitTestShouldUseTestAnnotation` and `DetachedTestCase` (a test method that never runs), `UnnecessaryBooleanAssertion` (an assertion of a constant) and `JUnitJupiterTestShouldBePackagePrivate` fail the build, beside the rule that a test makes exactly one assertion ([record 0004](0004-a-test-makes-exactly-one-assertion.md)).

### Consequences

* ErrorHandlingTest has a breach of each.
