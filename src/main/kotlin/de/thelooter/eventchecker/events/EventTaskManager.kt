package de.thelooter.eventchecker.events

import de.thelooter.eventchecker.events.tasks.EventTask
import kotlinx.coroutines.runBlocking
import org.bukkit.event.Event
import org.bukkit.event.EventPriority

class EventTaskManager {

    private val _tasks = ArrayDeque<EventTask>()

    /**
     * All currently queued tasks.
     *
     * @since 1.3.0
     */
    val tasks: List<EventTask>
        get() = _tasks.toList()

    /**
     * Adds a new [task] to the queue.
     *
     * @since 1.3.0
     */
    fun addTask(task: EventTask) {
        _tasks.addLast(task)
    }

    /**
     * Returns all queued tasks matching the given [type].
     *
     * @since 1.3.0
     */
    fun getTasksByType(type: String): List<EventTask> =
        _tasks.filter { it.taskType == type }

    /**
     * Returns all queued tasks matching the given [event] class.
     *
     * @since 1.3.0
     */
    fun getTasksByEvent(event: Class<out Event>): List<EventTask> =
        _tasks.filter { it.eventType == event }

    /**
     * Returns all queued tasks matching the given [priority].
     */
    fun getTasksByPriority(priority: EventPriority): List<EventTask> =
        _tasks.filter { it.eventPriority == priority }

    /**
     * Processes all queued tasks in FIFO order.
     *
     * @since 1.3.0
     */
    fun processTasks() = runBlocking {
        while (_tasks.isNotEmpty()) {
            _tasks.removeFirst().execute()
        }
    }
}
