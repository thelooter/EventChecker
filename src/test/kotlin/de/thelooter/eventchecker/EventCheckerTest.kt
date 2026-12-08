package de.thelooter.eventchecker

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockbukkit.mockbukkit.MockBukkit

internal class EventCheckerTest {
    private lateinit var eventChecker: EventChecker

    @BeforeEach
    fun setUp() {
        MockBukkit.mock()
        eventChecker = MockBukkit.load(EventChecker::class.java)
    }

    @AfterEach
    fun tearDown() {
        MockBukkit.unmock()
    }

    @Test
    fun `plugin enables successfully`() {
        assertTrue(eventChecker.isEnabled)
        assertInstanceOf(EventChecker::class.java, eventChecker)
    }
}
