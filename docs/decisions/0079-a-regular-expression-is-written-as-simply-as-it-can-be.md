---
status: accepted
decision-makers: Maintainers
group: Style
---

# A regular expression is written as simply as it can be

## Context and Problem Statement

A regular expression is read by matching its characters in the head, and each one that adds nothing slows that down: an escape a character doesn't need (`\]` or `\}` outside a class, `\.` inside one), a class of one member (`[\w]`), a non-capturing group that groups nothing (`(?:x)`, or `(?:([+-]\d+))?` around a group already), a choice of single characters that a class says more simply (`(\?|:)`), and spaces in a row a reader has to count. A review of two repos applying the plugin with IntelliJ's inspections found 17 and 9 such, more than any other finding the plugin's checks didn't already make. None of the plugin's tools reads a regular expression's syntax.

## Considered Options

* **Fail on what can be written more simply, read where the expression is known as the code compiles**
* **Advice only**: each finding is cosmetic; but each is certain, and its fix mechanical
* **IntelliJ's inspections, through Qodana**: a second toolchain, and slow; and it reads a constant used inside a larger expression as if it were the whole, so it reports groups the whole needs

## Decision Outcome

A regular expression passed to `Pattern.compile` or `Pattern.matches`, or to String's `matches`, `split`, `replaceAll` or `replaceFirst`, as a constant or constants joined, fails the build where it can be written more simply: an escape it doesn't need, a class of one member, a non-capturing group that groups nothing, a choice of single characters, or spaces in a row. An expression built as the code runs isn't read. Where `Pattern.COMMENTS` may be set, an escaped space or `#` is needed, and spaces mean nothing, so neither is reported.

### Consequences

* `RegularExpressionCanBeSimpler`, the plugin's own PMD rule, in pmd-ruleset.xml; each finding says what is simpler. RegexRulesTest and the every-rule samples have breaches of it.
* Tried on two repos applying the plugin: 9 and 5 expressions, each a small edit.
