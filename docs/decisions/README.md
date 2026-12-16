# Decision records

The code-quality standards java-conventions applies, one record each: what each is, and why. A standard changes only
by a new record here, which the change names; an accepted record is never edited
([how to write one](../../.github/skills/write-a-decision-record/SKILL.md)).

Groups: **Size and simplicity**, **Tests**, **Comments**, **Duplication and structure**, **Bugs and APIs**, **Coverage and evidence**, **Style**, **Build**, **Settings**.

| Record | Standard | Group | Status |
|---|---|---|---|
| [0001](0001-methods-files-and-lines-have-size-limits.md) | Methods, files and lines have size limits | Size and simplicity | replaced by 0082 |
| [0002](0002-methods-stay-simple.md) | Methods stay simple: cyclomatic complexity 5, cognitive complexity 6, NPath under 50, boolean expressions of 3 operators | Size and simplicity | accepted |
| [0003](0003-at-most-three-parameters-and-three-record-components.md) | At most three parameters, and at most three components in a record | Size and simplicity | accepted |
| [0004](0004-a-test-makes-exactly-one-assertion.md) | A test makes exactly one assertion statement | Tests | accepted |
| [0005](0005-comments-only-where-they-belong.md) | No comment on a field or an enum entry, and Javadoc only on public API | Comments | accepted |
| [0006](0006-copy-pasted-code-fails-from-50-tokens.md) | Copy-pasted code fails the build from 50 tokens | Duplication and structure | accepted |
| [0007](0007-no-package-holds-more-than-20-classes.md) | No package holds more than 20 classes | Duplication and structure | accepted |
| [0008](0008-no-bug-patterns-or-security-bugs.md) | No bug patterns or security bugs | Bugs and APIs | accepted |
| [0009](0009-forbidden-apis.md) | No unsafe, deprecated, internal or non-portable JDK APIs, no System.out, and time from an injected Clock | Bugs and APIs | replaced by 0067 |
| [0010](0010-line-coverage-at-least-80-percent.md) | Line coverage is at least 80%, and code with no tests fails | Coverage and evidence | accepted |
| [0011](0011-style-basics.md) | Local variables final, braces always, no star imports | Style | accepted |
| [0012](0012-for-each-loops-are-advice.md) | A for-each loop is advice, never failing the build | Style | replaced by 0048 |
| [0013](0013-compiled-on-java-25-with-every-warning-an-error.md) | Code compiles on Java 25, with every warning an error | Build | accepted |
| [0014](0014-an-organisation-can-replace-the-rules-not-the-evidence.md) | An organisation can replace the code-quality rules, but not the testing evidence | Settings | accepted |
| [0015](0015-mutation-testing-is-available-not-required.md) | Mutation testing is available, not required | Coverage and evidence | accepted |
| [0016](0016-out-of-date-dependencies-are-reported.md) | Out-of-date dependencies are reported, and fail only when asked | Build | accepted |
| [0017](0017-the-standards-are-one-plugin-each-repo-applies-at-a-pinned-version.md) | The standards are one plugin that each repo applies at a pinned version, with its rule files and tool versions inside | Build | accepted |
| [0018](0018-the-plugins-own-tools-may-come-from-the-gradle-plugin-portal.md) | The plugin's own tools may come from the Gradle Plugin Portal | Build | replaced by 0022 |
| [0019](0019-dependencies-are-checked-for-known-vulnerabilities-against-osv.md) | Dependencies are checked for known vulnerabilities against the OSV database | Bugs and APIs | proposed |
| [0020](0020-an-organisation-can-change-the-copy-paste-and-package-size-limits.md) | An organisation can change the copy-paste and package-size limits | Settings | accepted |
| [0021](0021-a-library-leaves-its-users-to-choose-their-logging.md) | An application logs through Log4j 2; a library leaves its users to choose their logging | Build | accepted |
| [0022](0022-pit-runs-from-its-command-line-and-only-spotbugs-and-the-versions-report-come-from-the-plugin-portal.md) | PIT runs from its command line, and only SpotBugs' and the versions report's Gradle plugins come from the Gradle Plugin Portal | Build | replaced by 0023 |
| [0023](0023-spotbugs-pit-and-cpd-run-from-their-command-lines-and-only-the-versions-report-comes-from-the-plugin-portal.md) | SpotBugs, PIT and CPD run from their command lines, and only the versions report comes from the Gradle Plugin Portal | Build | accepted |
| [0024](0024-compiling-for-an-older-java-is-not-a-warning-that-fails-the-build.md) | Compiling for an older Java is not a warning that fails the build | Build | accepted |
| [0025](0025-a-repo-can-require-a-minimum-mutation-score.md) | A repo can require a minimum mutation score | Coverage and evidence | accepted |
| [0026](0026-code-kept-below-the-standards-on-purpose-can-be-left-out-of-the-code-quality-checks.md) | Code kept below the standards on purpose can be left out of the code-quality checks | Settings | accepted |
| [0027](0027-a-test-librarys-own-assertion-call-counts-as-the-tests-assertion.md) | A test library's own assertion call counts as the test's assertion | Tests | accepted |
| [0028](0028-junits-fail-counts-as-the-tests-assertion.md) | JUnit's fail(...) counts as the test's assertion | Tests | accepted |
| [0029](0029-a-repo-can-run-mutation-testing-in-check.md) | A repo can run mutation testing in check | Coverage and evidence | accepted |
| [0030](0030-code-that-logs-nothing-can-leave-out-the-logging-dependencies.md) | Code that logs nothing can leave out the logging dependencies | Build | accepted |
| [0031](0031-a-method-overriding-another-takes-the-parameters-its-supertype-fixed.md) | A method overriding another takes the parameters its supertype fixed | Size and simplicity | accepted |
| [0032](0032-a-test-run-ends-in-one-line-naming-its-report-by-a-path-from-the-project.md) | A test run ends in one line, naming its report by a path from the project | Build | accepted |
| [0033](0033-integration-tests-are-their-own-suite-run-by-check-and-in-ci-none-may-skip.md) | Integration tests are their own suite, run by check, and in CI none may skip | Coverage and evidence | accepted |
| [0034](0034-a-test-jvm-with-mockito-starts-with-mockitos-agent.md) | A test JVM with Mockito starts with Mockito's agent | Build | replaced by 0062 |
| [0035](0035-a-repo-can-list-each-tests-result-in-a-quiet-build.md) | A repo can list each test's result in a quiet build | Settings | accepted |
| [0036](0036-code-testing-how-mockito-attaches-itself-can-leave-out-mockitos-agent.md) | Code testing how Mockito attaches itself can leave out Mockito's agent | Settings | accepted |
| [0037](0037-a-fully-qualified-name-is-written-only-where-two-types-share-a-simple-name.md) | A fully qualified name is written only where two types share a simple name | Style | accepted |
| [0038](0038-unused-private-code-parameters-locals-and-assignments-fail-the-build.md) | Unused private methods and fields, unused parameters of private methods, unused locals and values never read fail the build | Duplication and structure | accepted |
| [0039](0039-a-regular-expression-is-compiled-once-as-a-constant-pattern.md) | A regular expression is compiled once, as a constant Pattern, not on every call | Bugs and APIs | accepted |
| [0040](0040-copies-of-25-tokens-or-more-are-advice.md) | Copies of 25 tokens or more are advice, never failing the build | Duplication and structure | accepted |
| [0041](0041-copy-pasted-code-fails-between-a-builds-projects-as-within-one.md) | Copy-pasted code fails between a build's projects as within one | Duplication and structure | accepted |
| [0042](0042-no-package-cycles.md) | A source set's packages do not import each other in a cycle | Duplication and structure | accepted |
| [0043](0043-a-catch-block-that-does-nothing-says-why-in-a-comment.md) | A catch block that does nothing says why in a comment, not in a statement that does nothing | Comments | accepted |
| [0044](0044-what-try-with-resources-can-close-it-closes.md) | What a try-with-resources statement can close, it closes | Bugs and APIs | accepted |
| [0045](0045-an-array-is-not-a-parameter-object.md) | An array read only by constant indexes is not a parameter object | Size and simplicity | accepted |
| [0046](0046-static-fields-then-instance-fields-then-constructors-then-methods.md) | Static fields come first, then instance fields, then constructors, then methods | Style | accepted |
| [0047](0047-javadoc-documents-a-declaration-and-names-each-of-its-parameters.md) | Javadoc documents a declaration, and names each of its method's parameters | Comments | replaced by 0052 |
| [0048](0048-a-for-each-loop-is-advice-unless-it-is-clearer-as-a-loop.md) | A for-each loop is advice, never failing the build, unless it is clearer as a loop | Style | replaced by 0075 |
| [0049](0049-a-lookup-repeated-in-a-method-is-advice.md) | The same lookup repeated in a method is advice | Duplication and structure | replaced by 0076 |
| [0050](0050-code-only-tests-use-is-advice.md) | Main code only tests call is advice | Tests | accepted |
| [0051](0051-a-repo-can-leave-paths-out-of-the-advice.md) | A repo can leave paths out of the advice | Settings | accepted |
| [0052](0052-javadoc-documents-a-declaration-and-a-param-tag-says-more-than-its-name.md) | Javadoc documents a declaration, and a @param tag says more than its parameter's name | Comments | accepted |
| [0053](0053-a-javadoc-first-sentence-says-more-than-the-name-it-documents.md) | A Javadoc comment's first sentence says more than the name it documents | Comments | accepted |
| [0054](0054-a-comment-says-more-than-the-code-it-is-about.md) | A // comment says more than the code it is about | Comments | accepted |
| [0055](0055-a-deliberate-forbidden-api-use-is-marked-with-any-suppressforbidden-annotation.md) | A deliberate use of a forbidden API is marked with any annotation named SuppressForbidden | Bugs and APIs | accepted |
| [0056](0056-a-standard-changes-only-by-a-decision-record-which-cites-nothing-outside-this-repo.md) | A standard changes only by a decision record, and the records cite nothing outside this repo | Build | accepted |
| [0057](0057-every-rule-has-a-functional-test-a-sample-that-breaks-it-and-clean-code-that-passes.md) | Every rule has a functional test: a sample that breaks it, and clean code that passes | Build | accepted |
| [0058](0058-the-plugin-is-tested-as-published-on-the-current-gradle-and-the-oldest-it-supports.md) | The plugin is tested as published, on the current Gradle and the oldest it supports | Build | accepted |
| [0059](0059-a-version-tag-releases-the-plugin-to-maven-central-with-that-versions-release-notes.md) | A version tag releases the plugin to Maven Central, with that version's release notes | Build | accepted |
| [0060](0060-detekt-checks-this-repos-own-kotlin-and-nothing-of-it-reaches-a-repo-applying-the-plugin.md) | detekt checks this repo's own Kotlin, and nothing of it reaches a repo applying the plugin | Build | accepted |
| [0061](0061-check-works-with-gradles-configuration-cache.md) | check works with Gradle's configuration cache | Build | accepted |
| [0062](0062-a-test-jvm-on-jdk-21-or-later-starts-with-mockitos-agent-when-its-mockito-has-one.md) | A test JVM on JDK 21 or later starts with Mockito's agent, when its Mockito has one | Build | accepted |
| [0063](0063-a-project-can-be-left-out-of-the-copy-paste-check-across-projects.md) | A project can be left out of the copy-paste check across projects | Settings | accepted |
| [0064](0064-a-complex-method-has-tests.md) | A complex method has tests: no method leaves more than two of its paths untested | Coverage and evidence | accepted |
| [0065](0065-public-code-only-its-own-package-uses-is-advice.md) | Public code only its own package uses is advice: it could be package-private | Duplication and structure | accepted |
| [0066](0066-the-plugin-checks-its-own-java-with-its-last-release.md) | The plugin checks its own Java with its last release | Build | accepted |
| [0067](0067-no-unsafe-deprecated-or-internal-jdk-apis-no-system-out-and-time-from-an-injected-clock.md) | No unsafe, deprecated or internal JDK APIs, no System.out, and time from an injected Clock | Bugs and APIs | accepted |
| [0068](0068-an-error-is-handled-with-its-cause-kept.md) | An error is handled with its cause kept, and catching everything is advice | Bugs and APIs | accepted |
| [0069](0069-a-test-runs-and-checks-something.md) | A test runs, and checks something | Tests | replaced by 0074 |
| [0070](0070-error-prone-checks-the-code-as-it-compiles.md) | Error Prone checks the code as it compiles | Bugs and APIs | replaced by 0078 |
| [0071](0071-nullaway-checks-code-marked-nullmarked.md) | NullAway checks code marked @NullMarked | Bugs and APIs | accepted |
| [0072](0072-the-readme-is-the-front-door-with-the-detail-in-guides.md) | The README is the front door, in a set order, with the detail in guides | Build | accepted |
| [0073](0073-skills-for-maintaining-this-repo-come-from-apm-pinned-to-a-release.md) | Skills for maintaining this repo come from APM, pinned to a release, and record decisions in this repo's form | Build | accepted |
| [0074](0074-a-test-runs-and-checks-something-and-a-lincheck-test-may-be-public.md) | A test runs and checks something, and a Lincheck test may be public | Tests | accepted |
| [0075](0075-a-for-each-loop-is-advice-unless-it-is-clearer-as-a-loop-nested-or-long.md) | A for-each loop is advice, never failing the build, unless it is clearer as a loop, including a nested or long one | Style | accepted |
| [0076](0076-the-same-lookup-repeated-in-a-method-with-nothing-changed-between-is-advice.md) | The same lookup repeated in a method, with nothing changed between, is advice | Duplication and structure | accepted |
| [0077](0077-a-lambda-parameter-never-used-says-so-in-its-name.md) | A lambda parameter never used says so in its name | Duplication and structure | accepted |
| [0078](0078-error-prone-checks-the-code-as-it-compiles-and-a-switch-that-can-be-an-arrow-switch-is-one.md) | Error Prone checks the code as it compiles, and a switch that can be an arrow switch is one | Bugs and APIs | accepted |
| [0079](0079-a-regular-expression-is-written-as-simply-as-it-can-be.md) | A regular expression is written as simply as it can be | Style | accepted |
| [0080](0080-a-resource-never-closed-is-advice.md) | A resource never closed is advice | Bugs and APIs | accepted |
| [0081](0081-a-comparison-whose-answer-is-known-fails-the-build.md) | A comparison whose answer is known fails the build | Bugs and APIs | accepted |
| [0082](0082-methods-have-at-most-15-statements-classes-at-most-80-and-lines-at-most-120-characters.md) | Methods have at most 15 statements, classes at most 80, and lines at most 120 characters | Size and simplicity | accepted |
| [0083](0083-java-is-laid-out-by-palantir-java-format.md) | Java is laid out by Palantir Java Format | Style | accepted |
| [0084](0084-a-repo-can-leave-the-layout-out-of-check-while-it-moves-to-it.md) | A repo can leave the layout check out of check while it moves to it | Settings | accepted |
