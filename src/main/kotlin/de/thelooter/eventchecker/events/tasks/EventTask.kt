package de.thelooter.eventchecker.events.tasks

import org.bukkit.event.Event
import org.bukkit.event.EventPriority

interface EventTask {

    /**
     * The type of the [Event] handled by this task.
     *
     * @since 1.3.0
     */
    val eventType: Class<out Event>

    /**
     * The [EventPriority] used for this task.
     *
     * @since 1.3.0
     */
    val eventPriority: EventPriority

    /**
     * The type of task to perform.
     *
     * @since 1.3.0
     */
    val taskType: String

    /**
     * The current lifecycle [State] of the task.
     *
     * @since 1.3.0
     */
    val taskState: State

    /**
     * Executes this task.
     *
     * @since 1.3.0
     */
    suspend fun execute()

    enum class State {
        SCHEDULED,
        RUNNING,
        FINISHED,
    }
}
