---
status: accepted
decision-makers: Maintainers
group: Style
---

# Static fields come first, then instance fields, then constructors, then methods

## Context and Problem Statement

A static constant declared among instance fields reads as part of an instance's state, and is missed when looking for the class's constants.

## Considered Options

* **Checkstyle's `DeclarationOrder`**
* **No rule**

## Decision Outcome

A class declares its static fields, then its instance fields, then its constructors, then its methods; within the fields, public before protected, package and private.

### Consequences

* Checkstyle's `DeclarationOrder`, in every source set's `checkstyle` task.
