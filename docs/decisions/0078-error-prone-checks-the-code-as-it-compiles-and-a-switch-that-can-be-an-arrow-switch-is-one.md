---
status: accepted
decision-makers: Maintainers
group: Bugs and APIs
---

# Error Prone checks the code as it compiles, and a switch that can be an arrow switch is one

## Context and Problem Statement

[Record 0070](0070-error-prone-checks-the-code-as-it-compiles.md) runs Error Prone with its warnings off, except four as errors. An old-style switch whose every case returns or assigns, with `case X:` and `return`, falls through by mistake when a `return` is missed, and is longer than the arrow switch (`case X ->`) Java has had since 14. Error Prone's `StatementSwitchToExpressionSwitch` finds one that can be an arrow switch, but was off with the other warnings.

## Considered Options

* **`StatementSwitchToExpressionSwitch` as an error, beside the four of record 0070**
* **Leave it off**

## Decision Outcome

As record 0070, with a fifth of Error Prone's warnings as an error: `StatementSwitchToExpressionSwitch`. Error Prone applies it only where the language version has arrow switches, so code compiled for an older Java isn't affected.

### Consequences

* Replaces [record 0070](0070-error-prone-checks-the-code-as-it-compiles.md).
* ErrorProneTest has an old-style switch that fails. Tried on two repos applying the plugin: two such switches.
