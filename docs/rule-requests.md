# Rule requests

Patterns a repo applying the plugin let through, which a person then found by reading. Each is a request, not a rule:
a rule changes only by a decision record ([how](decisions/README.md)). Ordered by how often each was found and how
cheaply a rule catches it.

Found by four reviews of under-test-airgap's code (its agent, dialect, local-start and plugin modules, about 24,000
lines), each looking for duplication, dead code and needless work, after the plugin's checks had passed.

| Request | What slipped through, and how often | A rule that catches it | Cost |
|---|---|---|---|
| Fully-qualified class names where an import belongs | In all four reviews, about 15 places; often to keep a file at 150 lines by saving an import line | PMD `codestyle/UnnecessaryFullyQualifiedName` | Built in |
| Unused private methods, fields, parameters and variables | None left after the reviews, but nothing stops them: only unused imports are checked | PMD `bestpractices/UnusedPrivateMethod`, `UnusedPrivateField`, `UnusedFormalParameter`, `UnusedLocalVariable`, `UnusedAssignment` | Built in |
| A regular expression compiled on every call | In all four reviews, about 20 places: `String.replaceAll`, `replaceFirst`, `matches`, and `split` with more than one plain character, some inside loops | Forbidden-API signatures on `String#replaceAll`, `#replaceFirst` and `#matches(String)`, saying to use a constant `Pattern`; `split` as advice, since a one-character split is fast | Three signature lines |
| Copies too small for the copy-paste detector, and copies between projects | Many: a `startsWithAny` method in two classes, a file-name expression in four, a class-path search in three, a whole 48-line class identical in two projects | A second copy-paste run as advice at about 25 tokens; and one run over every project's main sources at once, since each project's run can't see another's | A task setting |
| Package cycles | One: a `json` package and the package above it importing each other | An architecture test that each project's packages are free of cycles (ArchUnit's `slices().should().beFreeOfCycles()`), run by `check` | A test the plugin adds |
| A statement that does nothing, written to fill a catch block | Six places: `e.getClass();`, `latch.getCount();`, written to satisfy the empty-block check or SpotBugs' ignored-exception check | Checkstyle `EmptyCatchBlock` accepting a block that holds only a comment saying why; and a custom PMD rule against an expression statement that is only a getter call | One setting and a small XPath rule |
| try/finally closing what try-with-resources would | One place | PMD `bestpractices/UseTryWithResources` | Built in |
| An array used as a parameter object, to stay within three parameters | Several places: `new String[] {dialect, how, run}` passed and read back by index | A custom PMD rule: an array parameter or local read only by constant indexes | Small XPath rule |
| A static constant declared among instance fields | One place | Checkstyle `DeclarationOrder` | Built in |
| Javadoc on public methods that isn't Javadoc | Two places: a `//` header over a `/** path: … Returns … */` block | Checkstyle `InvalidJavadocPosition`, and `JavadocMethod` with `allowMissingParamTags=false` | Built in |
| `String.format` without a `Locale` | One place, in a project whose forbidden-API check should have caught it | Check that the bundled `jdk-unsafe` signatures run on every source set of every project, as they are meant to | A check of the plugin |
| The same call with the same arguments repeated in one method | About ten places, such as one map lookup written four times | No built-in rule; a custom PMD rule counting identical calls on the same receiver and arguments in a method | A harder custom rule; advice only |
| Code only tests use | A few accessors and constructors kept for tests | No built-in rule; an architecture test, or Error Prone's `@VisibleForTesting` checks | Later |

## What the limits encourage

Two of these come from the plugin's own limits being worked around rather than met: fully-qualified names save a line
under the 150-line file limit, and arrays passed by index stay under the three-parameter limit. A rule for each
workaround keeps the limits doing their job.

## Advice that reports what should stay as it is

`PreferStreamsToForEachLoops` (advice, in `pmd-advice.xml`) matches every `ForeachStatement`. A review of all 234 of
its findings in under-test-airgap converted 31 and kept 203, and most of those kept fall into kinds a rule can tell
apart, so the advice report buries the loops worth changing among ones that shouldn't change. Each refinement below
narrows what the rule reports; none changes that a for-each loop is advice, never failing the build.

| Refinement | Loops kept for this reason | How | Cost |
|---|---|---|---|
| Leave out a loop that returns, breaks, continues or throws | 33, with the next | `//ForeachStatement[not(.//ReturnStatement \| .//BreakStatement \| .//ContinueStatement \| .//ThrowStatement)]`, not counting those inside a lambda or local class in the body | XPath |
| Leave out a loop that assigns to a local declared before it (a running value) | With the above | No assignment or increment in the body whose target is a local declared outside the loop | XPath |
| Leave out a loop whose body calls something that throws a checked exception | 45 | Needs the thrown types of each call: a small Java rule using PMD's type resolution, or an XPath approximation that accepts some misses | Small Java rule |
| Leave out a loop that only appends to one `StringBuilder`, or adds to more than one collection | Part of 53 | The body's statements are `append` calls on one builder, or `add`/`put` calls on more than one receiver | XPath |
| Leave a project's chosen paths out of advice only | 71 | `underTest.adviceExcludes`, like `codeStyleExcludes` but for `pmdAdvice` alone: under-test-airgap's agent code runs inside the JDK methods it hooks, where lambdas and streams load classes and call hooked code mid-decision, so its loops stay loops | A setting |

With all five, that review's report would have held about 85 findings instead of 234, most of them loops worth
converting.
