---
status: accepted
decision-makers: Maintainers
group: Build
---

# A version tag releases the plugin to Maven Central, with that version's release notes

## Context and Problem Statement

A release made by hand from a laptop can skip the checks, publish a version that doesn't match its tag, or go out with no word of what changed. A release on Maven Central can't be changed or removed.

## Considered Options

* **A pushed `v*` tag runs every check, then publishes that version and makes a GitHub release with its notes**
* **Publishing from a maintainer's machine**
* **Publishing every commit to main**: a version for each commit, which repos pinning one don't need

## Decision Outcome

Pushing a tag such as `v0.7.0` runs the release workflow: every check, then publishing that version, signed, to Maven Central through its Central Portal, and a GitHub release whose notes are `docs/releases/<version>.md`, which say each change with its record. The tag's version is published, whatever `gradle.properties` says. After a release, the README's "Using it" names the released version and `gradle.properties` the next one.

### Consequences

* `.github/workflows/release.yml`, with four repository secrets for the Central Portal and signing.
* AGENTS.md says how to release.
