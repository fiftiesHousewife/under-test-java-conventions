# Running the checks in an AI assistant's sandbox

An AI coding assistant often runs commands in a sandbox that refuses some network connections. Gradle's worker
processes, which run Checkstyle, PMD and tests, connect back to the Gradle daemon over the loopback interface, and a
sandbox refusing IPv4 loopback connections fails them with "java.net.SocketException: Operation not permitted".

Until the build runs in full in such a sandbox (a [backlog item](../backlog/check-in-the-sandbox.md)):

* **Prefer IPv6,** where the sandbox allows IPv6 loopback, and run offline from Gradle's cache, as IPv6 may not reach
  the network proxy:
  `JAVA_TOOL_OPTIONS=-Djava.net.preferIPv6Addresses=true ./gradlew --offline --no-daemon check`.
* **Always `--no-daemon`.** A daemon started inside the sandbox can be reused by a build outside it, which then fails
  in the same way; and stopping daemons stops other builds on the machine.
* **What still fails:** tests that build a URL from the local address (an IPv6 address in it isn't bracketed), and
  anything that downloads. In this repo, the functional tests' sample builds, which download into TestKit's own Gradle
  home. Run those outside the sandbox.
