---
status: accepted
decision-makers: Maintainers
group: Duplication and structure
---

# Public code only its own package uses is advice: it could be package-private

## Context and Problem Statement

Code is made public by habit, and AI-written code especially: a class, method or field public that nothing outside its package uses widens what callers can depend on, so it can't change freely, and hides what a package's own API is. PMD and Checkstyle look at one file at a time, so they can't tell whether anything outside the package uses it.

## Considered Options

* **Advice, read from the compiled classes: a public class or member nothing in another package uses, in the build's main or test code**
* **Fail the build**: a library's API is public for callers outside the build, and code a framework calls by reflection looks unused
* **From the source, by name**: confuses overloaded names

## Decision Outcome

`packagePrivacyAdvice` reads the compiled classes with ASM and reports each public class, method, constructor and field of the main code that no class in another package uses, in this project's main and test code or another project's of the build. It never fails the build. Left alone, as they must stay public or their use can't be seen: a method overriding or implementing a supertype's, a member of an interface, a record's accessors, an enum's constants, a class with `main` and that method, a constant javac copies into the code using it, and the members of a class reported itself.

### Consequences

* `build/reports/advice/package-privacy.txt`, with a one-line warning; `underTest.codeStyleExcludes` and `underTest.adviceExcludes` leave paths out.
* The plugin depends on ASM. PackagePrivacyTest checks what is and isn't reported on compiled samples; AdviceTest that the task reports.
* Whether an application should fail on it is left for when the advice has been read on real code.
