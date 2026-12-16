# The standards

Every standard the plugin checks, what checks it, and the decision record saying why. `./gradlew check` fails on
any breach, except the advice, which `pmdAdvice`, `cpdAdvice`, `testOnlyCodeAdvice` and `packagePrivacyAdvice` report
without failing the build. How to mark a deliberate exception: [moving to the plugin](moving-to-the-plugin.md).

## Size and simplicity

| Standard | Checked by | Why |
|---|---|---|
| Methods of 15 statements or fewer, classes of 80, the declaration counted (PMD's NCSS, so a layout can't fail them); lines of 120 characters | PMD (NcssCount), Checkstyle (LineLength) | [0082](../decisions/0082-methods-have-at-most-15-statements-classes-at-most-80-and-lines-at-most-120-characters.md) |
| Cyclomatic complexity 5 or less, cognitive complexity 6 or less, NPath under 50; boolean expressions of 3 operators or fewer | Checkstyle, PMD | [0002](../decisions/0002-methods-stay-simple.md) |
| At most three parameters and three record components; a method with `@Override` takes the parameters its supertype fixed | Checkstyle, PMD | [0003](../decisions/0003-at-most-three-parameters-and-three-record-components.md), [0031](../decisions/0031-a-method-overriding-another-takes-the-parameters-its-supertype-fixed.md) |
| No array read only by constant indexes as a parameter object | PMD | [0045](../decisions/0045-an-array-is-not-a-parameter-object.md) |

## Comments

| Standard | Checked by | Why |
|---|---|---|
| No comment on a field or an enum entry; Javadoc only on public API, and only before a declaration | Checkstyle | [0005](../decisions/0005-comments-only-where-they-belong.md), [0052](../decisions/0052-javadoc-documents-a-declaration-and-a-param-tag-says-more-than-its-name.md) |
| No comment that only repeats its code: a Javadoc first sentence or `@param` tag repeating the name it documents, or a `//` comment repeating the code it is about | PMD (the plugin's own rules) | [0052](../decisions/0052-javadoc-documents-a-declaration-and-a-param-tag-says-more-than-its-name.md), [0053](../decisions/0053-a-javadoc-first-sentence-says-more-than-the-name-it-documents.md), [0054](../decisions/0054-a-comment-says-more-than-the-code-it-is-about.md) |
| A catch block that does nothing says why in a comment; no statement that only calls a getter | Checkstyle, PMD | [0043](../decisions/0043-a-catch-block-that-does-nothing-says-why-in-a-comment.md) |

## Errors and bugs

| Standard | Checked by | Why |
|---|---|---|
| An error keeps its cause: no rethrow dropping the caught exception, no raw `RuntimeException`, no pointless rethrow; `@Override` where a method overrides | PMD | [0068](../decisions/0068-an-error-is-handled-with-its-cause-kept.md) |
| Bug patterns as the code compiles: a return value that must be used, a `Future` dropped, an enum switch missing a case, `printStackTrace()` in a catch, an identity-only `toString()`, `equals(null)`; a switch that can be an arrow switch is one | Error Prone | [0078](../decisions/0078-error-prone-checks-the-code-as-it-compiles-and-a-switch-that-can-be-an-arrow-switch-is-one.md) |
| No null dereference in code marked `@NullMarked` | NullAway | [0071](../decisions/0071-nullaway-checks-code-marked-nullmarked.md) |
| No bug patterns or security bugs in the compiled classes | SpotBugs with FindSecBugs | [0008](../decisions/0008-no-bug-patterns-or-security-bugs.md) |
| No unsafe, deprecated or internal JDK APIs (exported ones outside Java SE, such as the JDK's HTTP server, are allowed), no `System.out`, no reflection tricks, no `java.util.logging`, time from an injected `Clock`; no `replaceAll`, `replaceFirst` or `matches`, which compile a regular expression on every call | forbidden APIs | [0067](../decisions/0067-no-unsafe-deprecated-or-internal-jdk-apis-no-system-out-and-time-from-an-injected-clock.md), [0039](../decisions/0039-a-regular-expression-is-compiled-once-as-a-constant-pattern.md), [0055](../decisions/0055-a-deliberate-forbidden-api-use-is-marked-with-any-suppressforbidden-annotation.md) |
| What try-with-resources can close, it closes | PMD | [0044](../decisions/0044-what-try-with-resources-can-close-it-closes.md) |
| No comparison whose answer the call's range decides, such as `signum() >= -1` or `indexOf(c) < -1` | PMD (the plugin's own rule) | [0081](../decisions/0081-a-comparison-whose-answer-is-known-fails-the-build.md) |

## Tests

| Standard | Checked by | Why |
|---|---|---|
| Exactly one assertion statement per test (one `assertThat` chain, one `verify`, or one `assertAll`); a test with none fails; a test library's own assertion call counts | PMD | [0004](../decisions/0004-a-test-makes-exactly-one-assertion.md), [0027](../decisions/0027-a-test-librarys-own-assertion-call-counts-as-the-tests-assertion.md), [0028](../decisions/0028-junits-fail-counts-as-the-tests-assertion.md) |
| A test runs and checks something: no test method missing `@Test`, no assertion of a constant; JUnit 5 tests package-private, except a Lincheck test | PMD | [0074](../decisions/0074-a-test-runs-and-checks-something-and-a-lincheck-test-may-be-public.md) |

## Duplication and structure

| Standard | Checked by | Why |
|---|---|---|
| No copy of 50 tokens or more, within a project or between a build's projects | PMD's copy-paste detector | [0006](../decisions/0006-copy-pasted-code-fails-from-50-tokens.md), [0041](../decisions/0041-copy-pasted-code-fails-between-a-builds-projects-as-within-one.md), [0063](../decisions/0063-a-project-can-be-left-out-of-the-copy-paste-check-across-projects.md) |
| No package cycles; no package of more than 20 classes | The plugin | [0042](../decisions/0042-no-package-cycles.md), [0007](../decisions/0007-no-package-holds-more-than-20-classes.md) |
| No unused private methods or fields, parameters of private methods, locals or values never read; a lambda parameter never used is named `_` or `ignored` | PMD | [0038](../decisions/0038-unused-private-code-parameters-locals-and-assignments-fail-the-build.md), [0077](../decisions/0077-a-lambda-parameter-never-used-says-so-in-its-name.md) |

## Coverage

| Standard | Checked by | Why |
|---|---|---|
| Line coverage at least 80%; code with no tests fails; no method leaves more than two of its paths untested | JaCoCo | [0010](../decisions/0010-line-coverage-at-least-80-percent.md), [0064](../decisions/0064-a-complex-method-has-tests.md) |
| Mutation testing available (`pitest`), with an optional minimum score | PIT | [0015](../decisions/0015-mutation-testing-is-available-not-required.md), [0025](../decisions/0025-a-repo-can-require-a-minimum-mutation-score.md), [0029](../decisions/0029-a-repo-can-run-mutation-testing-in-check.md) |

JaCoCo names a method that fails the coverage checks as the compiler does. `Basket.total(int)` is a method; a lambda is
named for the method it is written in, as `lambda$total$0` (the first lambda in `total`), and `lambda$static$0` is one
in a static field's value or a static block. `<init>` is a constructor, and `<clinit>` the class's static
initialisation. The number counts the lambdas of the class, so the source position is in the report:
`build/reports/jacoco/test/html`.

## Style

| Standard | Checked by | Why |
|---|---|---|
| Final local variables, braces always, no star, unused or redundant imports, no empty blocks, simplified boolean expressions; static fields, then instance fields, then constructors, then methods | Checkstyle | [0011](../decisions/0011-style-basics.md), [0046](../decisions/0046-static-fields-then-instance-fields-then-constructors-then-methods.md) |
| Laid out as Palantir Java Format lays it out: four-space indents, a chain too long for one line one call to a line, imports in order; `spotlessApply` lays it out | Spotless (`spotlessCheck`) | [0083](../decisions/0083-java-is-laid-out-by-palantir-java-format.md) |
| A type written by its simple name, imported, unless another type shares that name | PMD | [0037](../decisions/0037-a-fully-qualified-name-is-written-only-where-two-types-share-a-simple-name.md) |
| A regular expression known as the code compiles is written as simply as it can be: no escape it doesn't need, no class of one member, no non-capturing group that groups nothing, no choice of single characters, no spaces in a row | PMD (the plugin's own rule) | [0079](../decisions/0079-a-regular-expression-is-written-as-simply-as-it-can-be.md) |

## Advice

| Standard | Checked by | Why |
|---|---|---|
| Catching `Exception` or `RuntimeException`; a for-each loop that would read better as a stream; a lookup repeated with the same arguments; `split` by a regular expression; a resource never closed | PMD, in `pmdAdvice` | [0068](../decisions/0068-an-error-is-handled-with-its-cause-kept.md), [0075](../decisions/0075-a-for-each-loop-is-advice-unless-it-is-clearer-as-a-loop-nested-or-long.md), [0076](../decisions/0076-the-same-lookup-repeated-in-a-method-with-nothing-changed-between-is-advice.md), [0039](../decisions/0039-a-regular-expression-is-compiled-once-as-a-constant-pattern.md), [0080](../decisions/0080-a-resource-never-closed-is-advice.md) |
| Copies of 25 tokens or more; methods only tests call; public code only its own package uses | `cpdAdvice`, `testOnlyCodeAdvice`, `packagePrivacyAdvice` | [0040](../decisions/0040-copies-of-25-tokens-or-more-are-advice.md), [0050](../decisions/0050-code-only-tests-use-is-advice.md), [0065](../decisions/0065-public-code-only-its-own-package-uses-is-advice.md) |
