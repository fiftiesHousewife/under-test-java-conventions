---
status: accepted
decision-makers: Maintainers
group: Comments
---

# A Javadoc comment's first sentence says more than the name it documents

## Context and Problem Statement

Javadoc whose first sentence repeats the name it documents, such as "A decider." on the constructor of `Decider`, "The JNDI hooks." on `JndiHooks`, or "Returns the count." on `getCount()`, tells a reader nothing the name hasn't. The first sentence is what an index of the API shows, so one that repeats the name leaves that index empty.

## Considered Options

* **Fail a first sentence whose words are all in the name it documents**
* **No Javadoc on a constructor**: misses the same filler on types and methods, and refuses a constructor's Javadoc that says something
* **No rule**

## Decision Outcome

A Javadoc comment's first sentence, once words such as "the", "a", "returns", "creates" and "new" are dropped, has a word that is not part of the name it documents: a type's name, a constructor's class, or a method's name and the type it returns. Javadoc that only inherits (`{@inheritDoc}`) and Javadoc without a first sentence are left alone.

### Consequences

* The plugin's own PMD rule `JavadocSaysOnlyTheName`, loaded from its jar.
* A repo fixes a failing comment by saying what the name doesn't, such as what the type is for, or removing the comment. As Javadoc is never required ([record 0005](0005-comments-only-where-they-belong.md)), removing it always passes.
