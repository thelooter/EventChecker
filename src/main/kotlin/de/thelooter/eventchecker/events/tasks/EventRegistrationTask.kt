package de.thelooter.eventchecker.events.tasks

import de.thelooter.eventchecker.EventChecker
import io.github.classgraph.ClassInfo
import kotlinx.coroutines.CancellationException
import org.bukkit.event.Event
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.plugin.EventExecutor
import org.bukkit.plugin.java.JavaPlugin

class EventRegistrationTask(
    private val event: ClassInfo,
    private val plugin: JavaPlugin? = null,
    private val listener: Listener = sharedListener,
    private val executor: EventExecutor? = null,
) : EventTask {

    companion object {
        private val sharedListener = object : Listener {}

        internal fun createExecutor(plugin: JavaPlugin): EventExecutor =
            EventExecutor { _, firedEvent ->
                plugin.logger.info { "Event: ${firedEvent.eventName}" }
            }
    }

    private val targetPlugin: JavaPlugin
        get() = plugin ?: EventChecker.instance

    override var taskState: EventTask.State = EventTask.State.SCHEDULED
        private set

    override val eventType: Class<out Event>
        get() = runCatching {
            Class.forName(event.name).asSubclass(Event::class.java)
        }.getOrElse {
            targetPlugin.logger.severe("Could not find class: ${it.stackTraceToString()}")
            Event::class.java
        }

    override val eventPriority: EventPriority = EventPriority.NORMAL

    override val taskType: String = "registration"

    override suspend fun execute() {
        taskState = EventTask.State.RUNNING
        val activePlugin = targetPlugin
        val activeExecutor = executor ?: createExecutor(activePlugin)

        try {
            val eventClass = Class.forName(event.name).asSubclass(Event::class.java)
            val hasHandlerList = eventClass.declaredMethods.any { method ->
                method.parameterCount == 0 && method.name == "getHandlers"
            }
            if (hasHandlerList) {
                activePlugin.server.pluginManager.registerEvent(
                    eventClass,
                    listener,
                    eventPriority,
                    activeExecutor,
                    activePlugin,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            activePlugin.logger.severe("Could not find class: ${t.stackTraceToString()}")
        } finally {
            taskState = EventTask.State.FINISHED
        }
    }
}
