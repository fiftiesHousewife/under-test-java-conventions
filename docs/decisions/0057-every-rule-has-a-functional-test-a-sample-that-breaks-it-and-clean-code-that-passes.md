---
status: proposed
decision-makers: Maintainers
group: Build
---

# Every rule has a functional test: a sample that breaks it, and clean code that passes

## Context and Problem Statement

A rule file that loads can still check nothing: a misspelt module, an XPath that matches no node, or a rule left out of the file all pass silently. A rule can also fire on clean code and fail every repo applying the plugin.

## Considered Options

* **Sample projects built with Gradle TestKit: a breach of each rule, and clean code, built with the plugin**
* **Unit tests of the rule files alone**: miss how the plugin wires them into each task
* **Trying each version on a real repo**: slow, and covers only what that repo happens to contain

## Decision Outcome

Each rule has a sample breaking it, and the functional tests build the samples with the plugin and check each rule reports its own breach; clean samples pass every check. A setting has a test that changes it. A sample compiles with no warning, as the build makes every warning an error ([record 0013](0013-compiled-on-java-25-with-every-warning-an-error.md)).

### Consequences

* `functionalTest`, in its own source set, runs in `check`. `StyleBreaches`, `ApiBreaches`, `RuleRequestBreaches` and `CommentBreaches` hold the breaches; `EachRuleTest` builds them once and checks every report.
* The sample builds run one at a time in a reused TestKit daemon, which was faster on a laptop than running them in parallel.
