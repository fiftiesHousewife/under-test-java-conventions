package io.github.fiftieshousewife.javaconventions

import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters
import org.gradle.build.event.BuildEventsListenerRegistry
import org.gradle.tooling.events.FinishEvent
import org.gradle.tooling.events.OperationCompletionListener
import org.gradle.tooling.events.task.TaskFinishEvent
import org.gradle.tooling.events.task.TaskSkippedResult
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * The tasks this build skipped because an `onlyIf` said not to run them, by path: a test task's summary asks it, so
 * as not to report the results an earlier build left. A task up to date, from the cache or with no source is not
 * among them, as its results are this build's.
 */
abstract class SkippedTasks : BuildService<BuildServiceParameters.None>, OperationCompletionListener {

    // Each finished task's path, and whether an onlyIf skipped it
    private val finished = ConcurrentHashMap<String, Boolean>()

    override fun onFinish(event: FinishEvent) {
        if (event is TaskFinishEvent) {
            val result = event.result
            finished[event.descriptor.taskPath] = result is TaskSkippedResult && result.skipMessage == SKIPPED
        }
    }

    /**
     * Whether this build skipped the task at that path because an `onlyIf` said not to run it. Gradle tells its
     * listeners a task has finished on a thread of its own, so a task run straight after it, as a finalizer is, may
     * ask before it is told: it waits for the news, a few seconds at most.
     */
    fun wasSkipped(path: String): Boolean {
        val deadline = System.nanoTime() + WAIT_NANOS
        while (!finished.containsKey(path) && System.nanoTime() < deadline) {
            Thread.sleep(POLL_MILLIS)
        }
        return finished[path] == true
    }

    /** Hands Gradle's registry of build event listeners to the plugin's script, which can't be injected with it. */
    abstract class Registration @Inject constructor(val registry: BuildEventsListenerRegistry)

    companion object {
        /** The name the build service is shared under. */
        const val NAME = "underTestSkippedTasks"

        private const val SKIPPED = "SKIPPED"
        private const val WAIT_NANOS = 5_000_000_000L
        private const val POLL_MILLIS = 10L
    }
}
