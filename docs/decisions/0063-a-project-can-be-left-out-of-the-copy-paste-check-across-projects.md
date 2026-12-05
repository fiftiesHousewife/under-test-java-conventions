---
status: proposed
decision-makers: Maintainers
group: Settings
---

# A project can be left out of the copy-paste check across projects

## Context and Problem Statement

Copy-pasted code fails between a build's projects as within one ([record 0041](0041-copy-pasted-code-fails-between-a-builds-projects-as-within-one.md)). Some builds hold projects meant to read alone, such as independent examples, each showing the whole of what it needs: a small helper repeated in each is the point, and moving it into a shared project would couple them. Raising `underTest.cpdMinimumTokens` weakens the check within each project too, and `underTest.codeStyleExcludes` takes the files out of Checkstyle and PMD as well.

## Considered Options

* **A per-project setting, `underTest.copiesAcrossProjects = false`, leaving that project's main code out of the check across projects**
* **A list of paths the check across projects leaves out**: per file, where the reason is per project
* **`codeStyleExcludes`**: takes the code out of every check

## Decision Outcome

`underTest.copiesAcrossProjects`, `true` unless set. With `false`, that project's main code is left out of `cpdAcrossProjects`; its own `cpdCheck`, Checkstyle and PMD still check it. Set in the project's `underTest { }` block, or as a Gradle property.

### Consequences

* CopyPasteAcrossProjectsTest checks that a copy between two projects passes with the setting off in one of them.
* Copies between the other projects still fail.
