---
status: accepted
decision-makers: Maintainers
group: Comments
---

# Javadoc documents a declaration, and a @param tag says more than its parameter's name

## Context and Problem Statement

Requiring a `@param` tag for each parameter of a method with Javadoc ([record 0047](0047-javadoc-documents-a-declaration-and-names-each-of-its-parameters.md)) filled Javadoc with tags that repeat the parameter: `@param port the port`, `@param text the text`. A tag that says nothing a reader can't see in the signature is noise, and requiring one asks for it.

## Considered Options

* **A `@param` tag is optional, and one that is written says more than its parameter's name and type**
* **Keep requiring a tag for each parameter**: what produced the tags that say nothing
* **A tag is optional, and may say anything**: leaves the tags already written that say nothing

## Decision Outcome

A Javadoc comment sits only before a declaration, as before. A `@param` tag is optional. One that is written says more than its parameter's name and type: once words such as "the", "its" and "a" are dropped, a word that is not part of the parameter's name or type remains. `@param port the port` fails; `@param port where the server listens, 0 for any free port` passes.

### Consequences

* Replaces [record 0047](0047-javadoc-documents-a-declaration-and-names-each-of-its-parameters.md).
* Checkstyle's `InvalidJavadocPosition`, and `JavadocMethod` with `allowMissingParamTags` true, which still fails a `@param` tag naming no parameter.
* The plugin's own PMD rule `ParamTagSaysOnlyTheName`, loaded from its jar. A name's words are its camel-case parts, and each word loses a plural or verb ending, so `@param ports the ports` fails on `int port` as well.
* A repo fixes a failing tag by saying more, or removing it.
