package de.thelooter.eventchecker.events.tasks

import de.thelooter.eventchecker.EventChecker
import io.github.classgraph.ClassGraph
import io.github.classgraph.ClassInfo
import io.github.classgraph.ScanResult
import kotlinx.coroutines.runBlocking
import org.bukkit.event.Event
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityDamageEvent
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.mockbukkit.mockbukkit.MockBukkit

internal class EventRegistrationTaskTest {

    private lateinit var eventRegistrationTask: EventRegistrationTask

    companion object {
        private lateinit var scanResult: ScanResult
        private lateinit var entityDamageEventInfo: ClassInfo
        private lateinit var nonEventClassInfo: ClassInfo

        @JvmStatic
        @BeforeAll
        fun scanOnce() {
            scanResult = ClassGraph()
                .enableClasspath()
                .enableClassInfo()
                .acceptClasses(
                    EntityDamageEvent::class.java.name,
                    EventRegistrationTask::class.java.name,
                )
                .scan()
            entityDamageEventInfo = requireNotNull(scanResult.getClassInfo(EntityDamageEvent::class.java.name))
            nonEventClassInfo = requireNotNull(scanResult.getClassInfo(EventRegistrationTask::class.java.name))
        }

        @JvmStatic
        @AfterAll
        fun closeScan() {
            scanResult.close()
        }
    }

    @BeforeEach
    fun setUp() {
        eventRegistrationTask = EventRegistrationTask(entityDamageEventInfo)
    }

    @Test
    @DisplayName("Test Event Type")
    fun testGetEventType() {
        assertEquals(
            EntityDamageEvent::class.java.name,
            eventRegistrationTask.eventType.name,
        )
    }

    @Test
    @DisplayName("Test Event Priority")
    fun testGetEventPriority() {
        assertEquals(
            EventPriority.NORMAL,
            eventRegistrationTask.eventPriority,
        )
    }

    @Test
    @DisplayName("Test Task Type")
    fun testGetTaskType() {
        assertEquals(
            "registration",
            eventRegistrationTask.taskType,
        )
    }

    @Test
    @DisplayName("Test Task State")
    fun testGetStateDefault() {
        assertEquals(
            EventTask.State.SCHEDULED,
            eventRegistrationTask.taskState,
        )
    }

    @Test
    @DisplayName("Test Execute Registers Event Using Default Plugin Instance")
    fun testExecuteWithDefaultPluginInstance() {
        MockBukkit.mock()
        try {
            MockBukkit.load(EventChecker::class.java)
            runBlocking {
                eventRegistrationTask.execute()
            }
            assertEquals(EventTask.State.FINISHED, eventRegistrationTask.taskState)
        } finally {
            MockBukkit.unmock()
        }
    }

    @Test
    @DisplayName("Test Invalid Event Class Falls Back Gracefully")
    fun testInvalidEventClassFallback() {
        MockBukkit.mock()
        try {
            val plugin = MockBukkit.load(EventChecker::class.java)
            val invalidTask = EventRegistrationTask(nonEventClassInfo, plugin)

            assertEquals(Event::class.java, invalidTask.eventType)

            runBlocking {
                invalidTask.execute()
            }
            assertEquals(EventTask.State.FINISHED, invalidTask.taskState)
        } finally {
            MockBukkit.unmock()
        }
    }
}
