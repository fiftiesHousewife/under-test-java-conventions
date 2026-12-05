# Backlog: merge Clean-Claude into this repo

Not urgent. A plan, not a decision: each choice below becomes a decision record when the work starts.

## The two plugins

They overlap in the tools they run, not in what they are for.

| | java-conventions | Clean-Claude |
|---|---|---|
| Purpose | Enforces standards: a breach fails the build | Advises: maps findings to *Clean Code* heuristic codes (G5, F2, N1…), writes HTML/JSON reports, agent briefs and Claude skills, and can fix code |
| Plugin id | `io.github.fiftieshousewife.java-conventions` | `io.github.fiftieshousewife.cleancode` (artifact `clean-code`) |
| Releases | Maven Central, from a version tag | Maven Central, published by hand; 0.2.1, with many commits unreleased when this plan was written |
| Tools | PMD, Checkstyle, SpotBugs with FindSecBugs, CPD, forbiddenapis, JaCoCo, PIT, the versions report | PMD, Checkstyle, SpotBugs, CPD, JaCoCo at older versions, all reporting only; forbiddenapis and the versions report only if the repo applies them |
| Its own analysis | PMD rules in Java; package cycles, package size, advice tasks | About 60 detecting OpenRewrite recipes, about 35 refactoring recipes, parsers for nine tools' reports |
| Code and tests | Kotlin; functional tests with Gradle TestKit | Java, six modules; about 1,000 tests |
| Docs | A decision record per rule; release notes per version | README, CLAUDE.md, HEURISTICS.md, session notes and plans; no decision records |

Both apply the same tools, at different versions and with different rule files, and both set the same limits
(copies of 50 tokens; files or classes of 150 lines). Clean-Claude already reads the tools' XML reports and defers
to a repo's own `config/pmd` and `config/checkstyle` files, so it fits as a layer on top of the tools this plugin
sets up.

## Recommendation: one repo, two plugins, Clean-Claude on top

One plugin would force one stance on every rule: fail or advise. Two plugins keep the choice a repo's.

* **java-conventions owns the tools:** which run, at what versions, with which rule files, and what fails the build.
* **Clean-Claude becomes the layer on top:** it applies java-conventions and reads its reports. It keeps the
  heuristic mapping, the OpenRewrite detectors and fixes, reports, skills, briefs, its triage UI and its opt-in
  gates. It no longer configures PMD, Checkstyle, SpotBugs, CPD or JaCoCo itself, and its `thresholds { }` reads the
  `underTest` settings rather than keeping its own copies.
* **Its detectors are advice:** they never fail the build. One that proves reliable can become a failing rule, by a
  decision record.

## Steps

1. **Close Clean-Claude's loose ends where it is.** Add a LICENSE file: its POM says Apache-2.0 and its README badge
   says MIT; Apache-2.0 matches this repo. Remove `failOnViolation`, which nothing reads. Bring its CHANGELOG and
   README up to date, and release its unreleased work as it stands, before anything moves.
2. **Record the decisions here:** the two-plugin split; this plugin owning the tools; Clean-Claude's advice never
   failing the build; one version number for both plugins.
3. **Bring it in with its history**, for example `git subtree add --prefix=clean-code`, as an included Gradle build so
   its Java modules build unchanged. One CI workflow and this repo's tag-driven release workflow for both plugins.
4. **Remove the duplicate tool wiring.** Delete Clean-Claude's `StaticAnalysisConventions` and `CopyPasteDetection`
   and its bundled rule files. Point its report parsers at this plugin's report paths (PMD, CPD, SpotBugs and the
   advice reports), and map this plugin's own rules to heuristic codes. Its TestKit tests become tests of the two
   plugins together.
5. **Merge the docs.** Clean-Claude's lasting decisions, now in its session notes and plans, become decision records;
   its CLAUDE.md and HEURISTICS.md become guides. Its skill templates also cover the breaches AI-written code most
   often makes: declaration order, fully qualified names, `@param` tags that repeat the name, Javadoc on non-public
   code, complexity.
6. **Move the repos that apply either plugin.** A repo applying both drops its own Checkstyle and PMD files. One
   README front page for both plugins, with a table of guides.
7. **Archive Clean-Claude's repo**, its README pointing here. `io.github.fiftieshousewife:clean-code` carries on from
   this repo, so existing pins keep working.

## Risks

* **Tool versions:** Clean-Claude's report parsers and their tests were written against older PMD and Checkstyle
  versions; moving them to this plugin's versions is where breakage shows.
* **Leniency lost:** a repo using Clean-Claude alone gets advice only. Applying java-conventions too, its build starts
  failing on breaches. Release notes must say so; `underTest.codeStyle = NONE` turns the failing checks off.
* **Two languages in one build:** Java and Kotlin, each keeping its own checks.
* **Size:** step 4 is most of the work. Steps 1 to 3 change neither plugin's behaviour and can go first.
