---
status: accepted
decision-makers: Maintainers
group: Bugs and APIs
---

# A regular expression is compiled once, as a constant Pattern, not on every call

## Context and Problem Statement

`String.replaceAll`, `replaceFirst` and `matches` compile their regular expression on every call, and `split` does unless its argument is one plain character. Written in a method, often in a loop, the same expression is compiled again each time it runs.

## Considered Options

* **Forbidden-API signatures on `replaceAll`, `replaceFirst` and `matches`; `split` with a regular expression as advice**
* **All four forbidden**: `split` on one character, such as `split(",")`, compiles nothing, and is the plainest way to say it
* **No rule**

## Decision Outcome

`String#replaceAll(String,String)`, `String#replaceFirst(String,String)` and `String#matches(String)` are forbidden APIs, with the message to use a constant `java.util.regex.Pattern`. A `String.split` whose argument is a regular expression, not one plain character or one escaped, is advice: reported by `pmdAdvice`, never failing the build.

### Consequences

* forbidden-signatures.txt, in every source set's `forbiddenApis` task; `SplitCompilesARegularExpression` in pmd-advice.xml.
* With `codeStyle = ORGANISATION`, an organisation's own signatures replace these, as they replace the rest of the file.
