---
status: accepted
decision-makers: Maintainers
group: Bugs and APIs
---

# A comparison whose answer is known fails the build

## Context and Problem Statement

A comparison that is always true, or always false, says something the code doesn't do. `new BigDecimal(text).signum() >= -1` reads as a check of the sign, but signum returns only -1, 0 or 1, so it checks nothing; `text.indexOf(c) < -1` can never hold. Either the condition is wrong, or it isn't needed. A review of two repos applying the plugin with IntelliJ's inspections found two such comparisons, both of signum. Error Prone already fails some (`size() >= 0`, a byte compared with 300, a value compared with itself), but not these.

## Considered Options

* **Fail on a comparison of a call whose range is known with a constant that decides it**
* **IntelliJ's data-flow analysis, through Qodana**: it finds more, such as a null check of what can't be null, but as a second toolchain, slowly, and with false positives where it can't see how a value is set

## Decision Outcome

A comparison of a call with a whole-number constant fails the build where the call's range decides the answer: `signum` of Integer, Long, BigDecimal and BigInteger, from -1 to 1; `indexOf` and `lastIndexOf` of String, StringBuilder, StringBuffer and List, from -1; `size` of a Collection or Map and `length` of a CharSequence, from 0. A condition known only by following values through the code, such as a null check of a value set non-null elsewhere, isn't found.

### Consequences

* `ComparisonAlwaysTheSame`, the plugin's own PMD rule, in pmd-ruleset.xml; the finding says whether the comparison is always true or always false, and why. RegexRulesTest and the every-rule samples have breaches of it.
* Tried on two repos applying the plugin: 2 and none.
