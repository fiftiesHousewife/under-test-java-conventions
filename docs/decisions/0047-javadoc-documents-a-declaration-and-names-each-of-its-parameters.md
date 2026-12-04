---
status: replaced by 0052
decision-makers: Maintainers
group: Comments
---

# Javadoc documents a declaration, and names each of its method's parameters

## Context and Problem Statement

A `/** ... */` block that isn't before a declaration, or before a method without naming its parameters, isn't Javadoc: it is a comment written in Javadoc's form, which a reader takes for the API's documentation.

## Considered Options

* **Checkstyle's `InvalidJavadocPosition`, and `JavadocMethod` requiring a `@param` tag for each parameter**
* **`JavadocMethod` requiring `@return` too**: more than the problem needs; a method's first sentence often says what it returns
* **No rule**

## Decision Outcome

A Javadoc comment sits only before a declaration. A method or constructor with Javadoc names each of its parameters in a `@param` tag. Javadoc stays only on public API ([record 0005](0005-comments-only-where-they-belong.md)), and is never required.

### Consequences

* Checkstyle's `InvalidJavadocPosition`, and `JavadocMethod` with `allowMissingParamTags` false and `allowMissingReturnTag` true.
* A repo moving to this version adds `@param` tags to its public methods' Javadoc, or says it as a `//` comment.
