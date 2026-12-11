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

    private val skipped: MutableSet<String> = ConcurrentHashMap.newKeySet()

    override fun onFinish(event: FinishEvent) {
        val result = event.result
        if (event is TaskFinishEvent && result is TaskSkippedResult && result.skipMessage == SKIPPED) {
            skipped.add(event.descriptor.taskPath)
        }
    }

    /** Whether this build skipped the task at that path because an `onlyIf` said not to run it. */
    fun wasSkipped(path: String): Boolean = path in skipped

    /** Hands Gradle's registry of build event listeners to the plugin's script, which can't be injected with it. */
    abstract class Registration @Inject constructor(val registry: BuildEventsListenerRegistry)

    companion object {
        /** The name the build service is shared under. */
        const val NAME = "underTestSkippedTasks"

        private const val SKIPPED = "SKIPPED"
    }
}
