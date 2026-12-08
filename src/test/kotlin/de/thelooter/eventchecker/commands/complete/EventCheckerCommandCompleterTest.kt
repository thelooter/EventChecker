package de.thelooter.eventchecker.commands.complete

import de.thelooter.eventchecker.EventChecker
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockbukkit.mockbukkit.MockBukkit
import org.mockbukkit.mockbukkit.MockBukkitExtension
import org.mockbukkit.mockbukkit.MockBukkitInject
import org.mockbukkit.mockbukkit.ServerMock
import org.mockbukkit.mockbukkit.entity.PlayerMock

@Suppress("unstableApiUsage")
@ExtendWith(MockBukkitExtension::class)
internal class EventCheckerCommandCompleterTest {

    @MockBukkitInject
    private lateinit var server: ServerMock
    private lateinit var player: PlayerMock

    @BeforeEach
    fun setUp() {
        MockBukkit.load(EventChecker::class.java)
        player = server.addPlayer()
    }

    @Test
    fun testCompleteNoArgs() {
        val completions = server.getCommandTabComplete(player, "eventchecker ")
        assertTrue("reload" in completions)
        assertTrue("list" in completions)
    }

    @Test
    fun testCompleteNonListSubcommand() {
        assertTrue(server.getCommandTabComplete(player, "eventchecker reload ").isEmpty())
        assertTrue(server.getCommandTabComplete(player, "eventchecker reload extra ").isEmpty())
    }

    @Test
    fun testCompleteList() {
        val completions = server.getCommandTabComplete(player, "eventchecker list ")
        assertTrue("all" in completions)
        assertTrue("blacklist" in completions)
        assertTrue("whitelist" in completions)
    }

    @Test
    fun testCompleteListAll() {
        val completions = server.getCommandTabComplete(player, "eventchecker list all ")
        assertTrue(completions.isNotEmpty())
        assertTrue(completions.all { page -> page.all(Char::isDigit) })
    }

    @Test
    fun testCompleteListAllPage() {
        val completions = server.getCommandTabComplete(player, "eventchecker list all 1 ")
        assertTrue(completions.isEmpty())
    }

    @Test
    fun testCompleteListBlacklist() {
        val completions = server.getCommandTabComplete(player, "eventchecker list blacklist ")
        assertTrue(completions.isEmpty())
    }

    @Test
    fun testCompleteListWhitelist() {
        val completions = server.getCommandTabComplete(player, "eventchecker list whitelist ")
        assertTrue(completions.isEmpty())
    }

    @Test
    fun testCompleteListInvalidType() {
        val completions = server.getCommandTabComplete(player, "eventchecker list invalid ")
        assertTrue(completions.isEmpty())
    }
}
