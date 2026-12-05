---
status: accepted
decision-makers: Maintainers
group: Build
---

# Skills for maintaining this repo come from APM, pinned to a release, and record decisions in this repo's form

## Context and Problem Statement

An AI assistant working here is asked to settle decisions with a person and record them. Skills that interview a person one question at a time and write records as they go exist outside this repo; copied in by hand, they drift from their source and from the other repos using them. One of them writes records to `docs/adr/` in its own form by default, where this repo keeps its records in `docs/decisions/` in MADR form.

## Considered Options

* **APM installs them for maintaining this repo, each pinned to a release tag, and AGENTS.md says where and in what form records go**
* **Copy the skills into `.github/skills/`**: they drift from their source
* **No such skills**: each assistant asks and records in its own way

## Decision Outcome

`apm.yml` lists, as development dependencies, the grilling skill and grill-with-docs with domain-modeling, each at a release tag; a maintainer runs `apm install`, which fetches them. [AGENTS.md](../../AGENTS.md) says that the records they write go in `docs/decisions/`, from [the template](template.md) and [this repo's skill for writing one](../../.github/skills/write-a-decision-record/SKILL.md), and glossary terms in `GLOSSARY.md`. This repo's own skills stay in `.github/skills/`.

### Consequences

* A repo applying the plugin gets none of them.
* Installed skills are ignored by git and rebuilt from APM's lock file.
