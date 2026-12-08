package de.thelooter.eventchecker.events.tasks

import io.github.classgraph.ClassGraph
import io.github.classgraph.ClassInfo
import io.github.classgraph.ScanResult
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityDamageEvent
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

internal class EventRegistrationTaskTest {

    private lateinit var eventRegistrationTask: EventRegistrationTask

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
}
