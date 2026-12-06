# Backlog: more checks to discuss

Not urgent. From a review of checks the plugin doesn't run; each becomes a decision record if it's taken on. Taken on
already: PMD's error-handling and correctness rules, PMD's test-quality rules, Error Prone and NullAway (0.8.0);
unused lambda parameters and switches that can be arrow switches (0.9.0).

| Check | What it catches | Tool | For and against |
|---|---|---|---|
| Dependency verification | A dependency whose checksum or signature doesn't match the repo's record: a squatted name an assistant made up, or a tampered artifact | Gradle's own, `gradle/verification-metadata.xml` | Built in; but each repo keeps the file current (`--write-verification-metadata`), and the plugin reads nothing of a repo's own files, so it could only check that verification is on. Pairs with the OSV check of [record 0019](../decisions/0019-dependencies-are-checked-for-known-vulnerabilities-against-osv.md) |
| Unused and undeclared dependencies | Dependencies declared but unused, transitive ones used directly, the wrong configuration (`api` against `implementation`), unused annotation processors | `com.autonomousapps.dependency-analysis` | Assistants add dependencies speculatively; but it's a settings plugin from the Plugin Portal, and heavy. Advice first |
| A default minimum mutation score | Tests that run code without checking what it does, which coverage can't see | PIT, already available ([record 0025](../decisions/0025-a-repo-can-require-a-minimum-mutation-score.md)) | The main defence against weak tests; but PIT takes time, so perhaps only on changed classes |
| Binary compatibility | A library removing or changing public API in a minor release | `me.champeau.gradle.japicmp` | Only for repos that publish a library; slowly maintained |
| IntelliJ's inspections | What an IDE flags and the build doesn't: an unused lambda parameter, a switch that can be an arrow switch, and many more. Each found so far became a rule, one at a time | JetBrains' Qodana, running the inspections from the command line or in CI | A way to find the gaps systematically: run it on the repos applying the plugin, and turn what it finds often into rules here. As a check of its own, it's a second toolchain and slow; better as a periodic review than in every build |
