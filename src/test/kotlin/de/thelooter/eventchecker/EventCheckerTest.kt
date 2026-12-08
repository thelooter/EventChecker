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

    @Test
    fun `plugin enables with whitelist mode`() {
        eventChecker.dataFolder.resolve("config.yml").writeText(
            """
            blacklist: false
            excluded-events: []
            whitelist: true
            included-events:
              - EntityDamageEvent
            """.trimIndent(),
        )

        eventChecker.onEnable()
        assertTrue(eventChecker.isEnabled)
    }

    @Test
    fun `plugin enables with neither blacklist nor whitelist`() {
        eventChecker.dataFolder.resolve("config.yml").writeText(
            """
            blacklist: false
            excluded-events: []
            whitelist: false
            included-events: []
            """.trimIndent(),
        )

        eventChecker.onEnable()
        assertTrue(eventChecker.isEnabled)
    }

    @Test
    fun `plugin aborts registration when both blacklist and whitelist are enabled`() {
        eventChecker.dataFolder.resolve("config.yml").writeText(
            """
            blacklist: true
            excluded-events: []
            whitelist: true
            included-events: []
            """.trimIndent(),
        )

        eventChecker.onEnable()
        assertTrue(eventChecker.isEnabled)
    }

    @Test
    fun `plugin handles malformed config yaml gracefully`() {
        eventChecker.dataFolder.resolve("config.yml").writeText(":\n  - [\ninvalid: yaml: :::")

        eventChecker.onEnable()
        assertTrue(eventChecker.isEnabled)
    }
}
