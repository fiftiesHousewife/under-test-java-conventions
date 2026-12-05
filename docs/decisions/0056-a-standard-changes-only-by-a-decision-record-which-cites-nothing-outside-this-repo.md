---
status: accepted
decision-makers: Maintainers
group: Build
---

# A standard changes only by a decision record, and the records cite nothing outside this repo

## Context and Problem Statement

A rule that changes without a written reason can't be argued with or reversed knowingly: a later reader sees the rule and not why. A record that cites another repo's code or history goes stale when that repo changes, and needs that repo to make sense.

## Considered Options

* **One record per standard, in MADR form; a change is a new record, and records stand on what the plugin does**
* **Reasons in commit messages**: scattered, and not read beside the rule
* **Reasons in the README**: one place, but rewritten in place, so a reason replaced is lost

## Decision Outcome

Each rule, limit and tool the plugin applies has a record in `docs/decisions/`, from [the template](template.md), listed in [the index](README.md). A change to one is a new record that replaces it; an accepted record is never edited, only marked `replaced by` its successor. A record, a comment or the README cites nothing outside this repo. The under-test brand may appear in names, such as the PMD rule sets'.

### Consequences

* [AGENTS.md](../../AGENTS.md) says so, and [a skill](../../.github/skills/write-a-decision-record/SKILL.md) says how to write one.
* A change names its record, and its release notes link to it.
* The README's tables of standards and settings say the same as the records.
