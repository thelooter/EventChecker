package de.thelooter.eventchecker.events

import de.thelooter.eventchecker.events.tasks.EventRegistrationTask
import de.thelooter.eventchecker.events.tasks.EventTask
import io.github.classgraph.ClassGraph
import io.github.classgraph.ClassInfo
import io.github.classgraph.ScanResult
import org.bukkit.event.Event
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityDamageEvent
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

internal class EventTaskManagerTest {

    private lateinit var eventTaskManager: EventTaskManager

    companion object {
        private lateinit var scanResult: ScanResult
        private lateinit var entityDamageEventInfo: ClassInfo

        @JvmStatic
        @BeforeAll
        fun scanOnce() {
            scanResult = ClassGraph()
                .enableClasspath()
                .enableClassInfo()
                .acceptClasses(EntityDamageEvent::class.java.name)
                .scan()
            entityDamageEventInfo = requireNotNull(scanResult.getClassInfo(EntityDamageEvent::class.java.name))
        }

        @JvmStatic
        @AfterAll
        fun closeScan() {
            scanResult.close()
        }
    }

    @BeforeEach
    fun setUp() {
        eventTaskManager = EventTaskManager()
    }

    @Test
    fun testAddTask() {
        val task = EventRegistrationTask(entityDamageEventInfo)
        eventTaskManager.addTask(task)

        assertEquals(1, eventTaskManager.tasks.size)
        assertTrue(task in eventTaskManager.tasks)
    }

    @Test
    fun testGetTasksDefault() {
        assertTrue(eventTaskManager.tasks.isEmpty())
    }

    @Test
    fun testGetTasksByType() {
        val task = EventRegistrationTask(entityDamageEventInfo)
        eventTaskManager.addTask(task)

        val tasksByType = eventTaskManager.getTasksByType("registration")
        assertEquals(1, tasksByType.size)
        assertTrue(task in tasksByType)
        assertTrue(eventTaskManager.getTasksByType("other").isEmpty())
    }

    @Test
    fun testGetTaskByEvent() {
        val task = EventRegistrationTask(entityDamageEventInfo)
        eventTaskManager.addTask(task)

        val eventClass = Class.forName(entityDamageEventInfo.name).asSubclass(Event::class.java)
        val tasksByEvent = eventTaskManager.getTasksByEvent(eventClass)
        assertEquals(1, tasksByEvent.size)
        assertTrue(task in tasksByEvent)
        assertTrue(eventTaskManager.getTasksByEvent(Event::class.java).isEmpty())
    }

    @Test
    fun testGetTasksByPriority() {
        val task = EventRegistrationTask(entityDamageEventInfo)
        eventTaskManager.addTask(task)

        val tasksByPriority = eventTaskManager.getTasksByPriority(EventPriority.NORMAL)
        assertEquals(1, tasksByPriority.size)
        assertTrue(task in tasksByPriority)
        assertTrue(eventTaskManager.getTasksByPriority(EventPriority.HIGH).isEmpty())
    }

    @Test
    fun testProcessTasksExecutesAndDrainsQueue() {
        var executed = false
        val fakeTask = object : EventTask {
            override val eventType: Class<out Event> = Event::class.java
            override val eventPriority: EventPriority = EventPriority.NORMAL
            override val taskType: String = "fake"
            override var taskState: EventTask.State = EventTask.State.SCHEDULED
                private set

            override suspend fun execute() {
                executed = true
                taskState = EventTask.State.FINISHED
            }
        }

        eventTaskManager.processTasks()
        eventTaskManager.addTask(fakeTask)
        eventTaskManager.processTasks()

        assertTrue(executed)
        assertEquals(EventTask.State.FINISHED, fakeTask.taskState)
        assertTrue(eventTaskManager.tasks.isEmpty())
    }
}
