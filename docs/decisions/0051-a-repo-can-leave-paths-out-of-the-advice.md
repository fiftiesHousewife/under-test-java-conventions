---
status: accepted
decision-makers: Maintainers
group: Settings
---

# A repo can leave paths out of the advice

## Context and Problem Statement

Some code shouldn't follow the advice: code running inside the JDK methods it intercepts, where a lambda or stream loads classes and calls intercepted code mid-decision, keeps its loops. Advice on it buries the advice worth reading, and `underTest.codeStyleExcludes` would take the code out of the failing checks too.

## Considered Options

* **A setting of paths only the advice leaves out**
* **`codeStyleExcludes`**: leaves the code out of every check
* **Each repo leaves the paths out of each advice task itself**

## Decision Outcome

`underTest.adviceExcludes`: Ant-style path patterns from the source folder, like `codeStyleExcludes`, which `pmdAdvice`, `cpdAdvice` and `testOnlyCodeAdvice` leave out on top of `codeStyleExcludes`. Set in the `underTest { }` block, or as a Gradle property with the patterns separated by commas.

### Consequences

* The failing checks still see the code.
* Empty by default. AdviceTest checks that a loop's file is advised without it, and left out with it, set either way.
