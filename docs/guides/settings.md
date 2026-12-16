# Settings

What an organisation or a repo can change. Each can be set in the `underTest { }` block or as a Gradle property, so
an organisation's init script can set it for every build; a list of patterns as a Gradle property separates them with
commas. File settings are paths from the root project's folder.

| Setting | Default | What it does | Why |
|---|---|---|---|
| `underTest.codeStyle` | `TOOLKIT` | `ORGANISATION` uses the organisation's rule files below; `NONE` switches the code-quality checks off, for an organisation whose own plugin does them | [0014](../decisions/0014-an-organisation-can-replace-the-rules-not-the-evidence.md) |
| `underTest.checkstyleConfig`, `underTest.pmdRuleset`, `underTest.forbiddenApiSignatures` | none | The organisation's files, with `ORGANISATION` | [0014](../decisions/0014-an-organisation-can-replace-the-rules-not-the-evidence.md) |
| `underTest.codeStyleExcludes` | none | Paths the code-quality checks leave out, as Ant-style patterns from the source folder (`**/legacy/**`, `**/*WeakTest.java`): code kept below the standards on purpose. It is how a file is left out of `checkPackageCycles`, which has no exclusion of its own. A Gradle property separates them with commas | [0026](../decisions/0026-code-kept-below-the-standards-on-purpose-can-be-left-out-of-the-code-quality-checks.md) |
| `underTest.adviceExcludes` | none | Paths the advice (`pmdAdvice`, `cpdAdvice`, `testOnlyCodeAdvice`) leaves out, on top of `codeStyleExcludes`, the same patterns: code the advice would be wrong for, such as code where a stream isn't safe. The failing checks still see it | [0051](../decisions/0051-a-repo-can-leave-paths-out-of-the-advice.md) |
| `underTest.copiesAcrossProjects` | `true` | `false` leaves this project's main code out of the copy-paste check across projects (`cpdAcrossProjects`), for projects meant to read alone, such as independent examples; its own `cpdCheck`, Checkstyle and PMD still check it | [0063](../decisions/0063-a-project-can-be-left-out-of-the-copy-paste-check-across-projects.md) |
| `underTest.format` | `true` | `false` leaves the layout check (`spotlessCheck`) out of `check`, for a repo moving to the plugin until it has laid its code out once with `spotlessApply`; both still run when named | [0084](../decisions/0084-a-repo-can-leave-the-layout-out-of-check-while-it-moves-to-it.md) |
| `underTest.spotbugsExcludeFilter` | none | A SpotBugs filter file of findings to leave out, kept in the repo | [0008](../decisions/0008-no-bug-patterns-or-security-bugs.md) |
| `underTest.cpdMinimumTokens` | `50` | The fewest copied tokens that fail the copy-paste check | [0006](../decisions/0006-copy-pasted-code-fails-from-50-tokens.md), [0020](../decisions/0020-an-organisation-can-change-the-copy-paste-and-package-size-limits.md) |
| `underTest.integrationTestsMaySkip` | `false` | `true` lets an integration test that didn't run pass in CI, for a runner that can't give the tests what they need, such as one whose containers aren't the kind the tests start | [0033](../decisions/0033-integration-tests-are-their-own-suite-run-by-check-and-in-ci-none-may-skip.md) |
| `underTest.listEachTest` | `false` | `true` shows each test's result even in a quiet build (`--quiet`), as a recording uses; failures without stack traces | [0035](../decisions/0035-a-repo-can-list-each-tests-result-in-a-quiet-build.md) |
| `underTest.mockitoAgent` | `true` | `false` starts no test JVM with Mockito's agent, so Mockito attaches it itself as it runs: for code that tests how that behaves | [0036](../decisions/0036-code-testing-how-mockito-attaches-itself-can-leave-out-mockitos-agent.md), [0062](../decisions/0062-a-test-jvm-on-jdk-21-or-later-starts-with-mockitos-agent-when-its-mockito-has-one.md) |
| `underTest.maxClassesPerPackage` | `20` | The most classes a package may hold | [0007](../decisions/0007-no-package-holds-more-than-20-classes.md), [0020](../decisions/0020-an-organisation-can-change-the-copy-paste-and-package-size-limits.md) |
| `underTest.maxUntestedPaths` | `2` | The most paths through one method (its cyclomatic complexity) that no test may run | [0064](../decisions/0064-a-complex-method-has-tests.md) |
| `underTest.minLineCoverage` | `0.80` | The smallest line coverage, as a fraction | [0010](../decisions/0010-line-coverage-at-least-80-percent.md) |
| `underTest.minMutationScore` | none | With it, `pitest` fails unless the tests catch at least this percentage of planted bugs | [0025](../decisions/0025-a-repo-can-require-a-minimum-mutation-score.md) |
| `underTest.logging` | `true` | `false` adds neither the SLF4J API nor Log4j, for code that logs nothing and should publish no logging dependency | [0030](../decisions/0030-code-that-logs-nothing-can-leave-out-the-logging-dependencies.md) |
| `underTest.mutationTestingInCheck` | `false` | `true` makes `check` run `pitest` too, so a minimum mutation score is checked on every build | [0029](../decisions/0029-a-repo-can-run-mutation-testing-in-check.md) |
| `quality.failOnStaleDependencies` | `false` | `true` fails the build on an out-of-date dependency (checked in CI) | [0016](../decisions/0016-out-of-date-dependencies-are-reported.md) |

Code a repo keeps below the standards on purpose, such as a teaching example of code before it is improved, goes in
`underTest.codeStyleExcludes` rather than switching the checks off for the whole project.
