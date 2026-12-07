# Backlog: more checks to discuss

Not urgent. From a review of checks the plugin doesn't run; each becomes a decision record if it's taken on. Taken on
already: PMD's error-handling and correctness rules, PMD's test-quality rules, Error Prone and NullAway (0.8.0);
unused lambda parameters and switches that can be arrow switches (0.9.0); from the reviews with IntelliJ's
inspections below, regular expressions that can be simpler, a comparison whose answer is known, and a resource never
closed as advice (0.10.0).

| Check | What it catches | Tool | For and against |
|---|---|---|---|
| Dependency verification | A dependency whose checksum or signature doesn't match the repo's record: a squatted name an assistant made up, or a tampered artifact | Gradle's own, `gradle/verification-metadata.xml` | Built in; but each repo keeps the file current (`--write-verification-metadata`), and the plugin reads nothing of a repo's own files, so it could only check that verification is on. Pairs with the OSV check of [record 0019](../decisions/0019-dependencies-are-checked-for-known-vulnerabilities-against-osv.md) |
| Unused and undeclared dependencies | Dependencies declared but unused, transitive ones used directly, the wrong configuration (`api` against `implementation`), unused annotation processors | `com.autonomousapps.dependency-analysis` | Assistants add dependencies speculatively; but it's a settings plugin from the Plugin Portal, and heavy. Advice first |
| A default minimum mutation score | Tests that run code without checking what it does, which coverage can't see | PIT, already available ([record 0025](../decisions/0025-a-repo-can-require-a-minimum-mutation-score.md)) | The main defence against weak tests; but PIT takes time, so perhaps only on changed classes |
| Binary compatibility | A library removing or changing public API in a minor release | `me.champeau.gradle.japicmp` | Only for repos that publish a library; slowly maintained |
| IntelliJ's inspections | What an IDE flags and the build doesn't: an unused lambda parameter, a switch that can be an arrow switch, and many more. Each found so far became a rule, one at a time | JetBrains' Qodana, running the inspections from the command line or in CI | A way to find the gaps systematically: run it on the repos applying the plugin, and turn what it finds often into rules here. As a check of its own, it's a second toolchain and slow; better as a periodic review than in every build |

## IntelliJ's inspections: the first review, on airgap (December 2026)

Qodana for JVM Community 2026.3.1 ran twice on a copy of airgap: once with its recommended inspections, and once with
64 of IntelliJ's own warnings added (switches, unused code, lambdas and method references, stream and `Optional`
simplifications, redundant casts and type arguments). Leaving out 715 warnings about Gradle's incubating APIs in the
build scripts, it found 335 problems, and no gap common enough for a rule:

* **The recommended inspections are too narrow for this.** They report neither an unused lambda parameter nor a
  switch that can be an arrow switch, the two gaps that started the review. A review needs its own `qodana.yaml`
  naming the inspections to add.
* **Qodana missed every unused lambda parameter,** even with `unused` on; the rule of 0.9.0 finds 153 in airgap.
* **Unused non-private methods (142) are the one gap worth discussing.** PMD finds only unused private ones. But
  nearly all Qodana reported are reached in ways it can't see: Byte Buddy advice, an agent's entry point, SQL
  functions loaded by name, fields Maven sets, stand-ins for a vendor's classes in tests. A rule would need a way for
  a repo to name its entry points, or it would be mostly noise.
* **The rest were few or cosmetic:** explicit type arguments in code compiled for Java 8 (45), Lombok getters in a
  repo that doesn't use Lombok's (28), regular expressions that could be simpler (17), and a handful each of
  conditions always true, results ignored, and resources in tests outside try-with-resources. Those that were real
  went to airgap to fix.

## The second review, on lessons

The same run on lessons found 73 problems beyond Gradle's incubating APIs, most of them one or two of a kind:
regular expressions that could be simpler (9), `serialVersionUID` without `@Serial` (5), `public` on a `main` that
Java 25 doesn't need (3), `Optional` as a field or parameter (3). Its 30 unused methods, constructors and classes are
reached by Spring, Gatling and Spring Batch, or are a lesson's example code called only from its tests; the rest are
the anti-patterns lesson's deliberate breaches.

So across both repos, a check of unused non-private methods would be almost all noise: what IntelliJ reports there is
code reached by a framework or by reflection, which the plugin can't tell from dead code without each repo naming its
entry points. It stays here, not taken on. The plugin's rules already catch what IntelliJ catches often; a review like
this is worth repeating when a repo applying the plugin is new to it, or after a large change.
