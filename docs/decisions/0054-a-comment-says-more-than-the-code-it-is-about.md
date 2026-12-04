---
status: accepted
decision-makers: Maintainers
group: Comments
---

# A // comment says more than the code it is about

## Context and Problem Statement

A comment that repeats its code, such as `// increment the count` above `count++;`, or `// @return the name` above `getName()`, costs a reader a line and says nothing. It also goes stale when the code changes and the comment doesn't. A comment earns its place by saying what the code can't: why.

## Considered Options

* **Fail a comment whose words are all in the code it is about**
* **No comments inside a method**: refuses the comments that say why, which are the ones worth keeping
* **Advice only**: what the rule finds is a comment to remove, with no case a person needs to judge, so it can fail the build

## Decision Outcome

A `//` comment, once words such as "the" are dropped, has a word that is not part of the code it is about. For a comment on its own line, that is the names on the next line of code; for one after code, the names before it on its line. `++`, `--`, `+=` and `-=` count as "increment", "decrement", "add" and "subtract", and string literals don't count. Consecutive `//` lines are one comment. A comment marking something for a tool (NOPMD, CHECKSTYLE, a TODO or FIXME) is left alone.

### Consequences

* The plugin's own PMD rule `CommentSaysOnlyTheCode`, loaded from its jar.
* `/* */` comments, and Javadoc ([record 0053](0053-a-javadoc-first-sentence-says-more-than-the-name-it-documents.md)), aren't affected.
* A repo fixes a failing comment by saying why, or removing it.
