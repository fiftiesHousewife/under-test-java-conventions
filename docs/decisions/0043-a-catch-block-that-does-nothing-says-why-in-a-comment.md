---
status: accepted
decision-makers: Maintainers
group: Comments
---

# A catch block that does nothing says why in a comment, not in a statement that does nothing

## Context and Problem Statement

An empty catch block failed nothing in Checkstyle, but SpotBugs reports some, so catch blocks were filled with statements that do nothing, such as `e.getClass();` or `latch.getCount();`. Such a statement hides that the block ignores what it caught, where a comment would say why.

## Considered Options

* **Checkstyle's `EmptyCatchBlock`, which accepts a block holding a comment, and a rule against a statement that only calls a getter**
* **Fail every empty catch block**: some exceptions are ignored on purpose, such as one from closing what was already read
* **No rule**

## Decision Outcome

A catch block with no statement holds a comment saying why. A statement that is only a getter called on a variable, a field or `this` (`get...`, `is...` or `has...`, with no arguments), and so does nothing, fails the build anywhere. `get()` itself and `getAnd...()`, which change things, are left alone, and so is the end of a chain, such as an assertion's `isTrue()`.

### Consequences

* Checkstyle's `EmptyCatchBlock`, and PMD's `GetterCallDoesNothing` (pmd-ruleset.xml).
* SpotBugs accepts a catch block holding only a comment: CatchBlockTest checks that it passes Checkstyle, PMD and SpotBugs.
