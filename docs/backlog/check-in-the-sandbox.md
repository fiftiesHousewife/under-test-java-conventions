# Backlog: `./gradlew check` runs in full inside Claude Code's sandbox

Wanted: an AI assistant working in its sandbox can run every check, so it never hands a build back unverified.

## Where it stands

* Gradle's worker processes (Checkstyle, PMD, tests, plugin validation) connect back to the daemon over the loopback
  interface. The machine's `JAVA_TOOL_OPTIONS` forces IPv4, and the sandbox refuses IPv4 loopback connections ("Operation
  not permitted"). Preferring IPv6 lets the workers connect:
  `JAVA_TOOL_OPTIONS=-Djava.net.preferIPv6Addresses=true ./gradlew --offline --no-daemon ...`.
* With IPv6 preferred, nothing reaches the network proxy, so the build runs offline from Gradle's cache. That covers this
  build's own tasks: detekt, the unit tests, and every check the plugin runs on its own Java.
* The functional tests don't run: their sample builds use TestKit's own Gradle home, with nothing cached, so they must
  download, which IPv6 prevents. Pointing them at the main cache read-only (`GRADLE_RO_DEP_CACHE`) fails, as the outer
  build has it open read-write.
* A Gradle daemon started in the sandbox can be reused by a build outside it, which then fails the same way; sandboxed
  builds use `--no-daemon`, and TestKit's daemons a temporary folder of their own.

## Ways to try

* A read-only dependency cache of the functional tests' own, filled once outside the sandbox (or by a task that
  resolves every sample build's dependencies), passed to the TestKit builds as `GRADLE_RO_DEP_CACHE`.
* Run the functional tests' sample builds with the outer build's dependency cache by setting TestKit's Gradle home
  (`withTestKitDir`) beside it, if the locks allow.
* A sandbox setting allowing loopback connections, so no IPv6 workaround is needed: a decision for the person whose
  machine it is, not for the build.
