# Moving to the plugin, or to a new version

## Moving to it

1. Apply it, as the [README](../../README.md#quick-start) shows.
2. Drop the Gradle plugins whose tasks it now provides: PIT's (`info.solidsoft.pitest`) and SpotBugs'
   (`com.github.spotbugs`). Their `pitest` and `spotbugsMain` tasks have the same names as the plugin's.
3. Drop the repo's own Checkstyle and PMD rule files and settings, and its own Spotless `java { }` formatting; the
   plugin brings its own.
4. Lay the code out with `./gradlew spotlessApply`, in a commit of its own. To do it later, set
   `underTest.format = false` until then ([settings](settings.md)).
5. Run `./gradlew check` and fix what it finds. [Common breaches](common-breaches.md) shows the usual fixes.

## Moving to a new version

Read that version's notes in [docs/releases](../releases/), which say what newly fails and how to fix it, then change
the version in the `plugins { }` block.

## A deliberate exception

Fix what a check finds where you can. Where the code is right as it is, mark it, with a comment saying why:

| Check | How to mark a deliberate exception |
|---|---|
| Error Prone, NullAway | `@SuppressWarnings("CheckName")`, such as `@SuppressWarnings("ReturnValueIgnored")` |
| PMD | `@SuppressWarnings("PMD.RuleName")`, or `// NOPMD - why` on the line |
| SpotBugs | A filter file, named by `underTest.spotbugsExcludeFilter` |
| Forbidden APIs | An annotation named `SuppressForbidden`, in any package, with retention `CLASS` or `RUNTIME` |
| Checkstyle | No mark in the code: `underTest.codeStyleExcludes` |
| Layout (Spotless) | `// spotless:off` and `// spotless:on` around the lines, such as a table laid out by hand |

Code kept below the standards on purpose, such as an example of code before it is improved, goes in
`underTest.codeStyleExcludes`, which every check leaves out. Code the advice is wrong for goes in
`underTest.adviceExcludes`, which only the advice leaves out. A project meant to read on its own, such as one of several
independent examples, can leave itself out of the copy-paste check across projects with
`underTest.copiesAcrossProjects = false`. See [settings](settings.md).
