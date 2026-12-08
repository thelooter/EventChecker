package de.thelooter.eventchecker.commands

import de.thelooter.eventchecker.EventChecker
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockbukkit.mockbukkit.MockBukkit
import org.mockbukkit.mockbukkit.entity.PlayerMock

internal class EventCheckerCommandTest {

    private lateinit var player: PlayerMock

    @BeforeEach
    fun setUp() {
        val server = MockBukkit.mock()
        MockBukkit.load(EventChecker::class.java)
        player = server.addPlayer()
    }

    @AfterEach
    fun tearDown() {
        MockBukkit.unmock()
    }

    private fun grantAdminPermission() {
        player.addAttachment(EventChecker.instance, "eventchecker.admin", true)
    }

    private fun assertNextMessage(expected: Component) {
        assertEquals(expected, player.nextComponentMessage())
    }

    @Test
    fun testNoPerm() {
        player.performCommand("eventchecker")
        assertNextMessage(
            Component.text("You don't have the permission to execute the command", NamedTextColor.RED),
        )
    }

    @Test
    fun testNoArgs() {
        grantAdminPermission()
        player.performCommand("eventchecker")
        assertNextMessage(Component.text("Usage: /eventchecker <reload|list>", NamedTextColor.RED))
    }

    @Test
    fun testUnknownSubcommand() {
        grantAdminPermission()
        player.performCommand("eventchecker reload")
        assertNull(player.nextComponentMessage())
    }

    @Test
    fun testList() {
        grantAdminPermission()
        player.performCommand("eventchecker list")
        assertNextMessage(
            Component.text("Usage: /eventchecker list <all|blacklist|whitelist> <page>", NamedTextColor.RED),
        )
    }

    @Test
    fun testListAll() {
        grantAdminPermission()
        player.performCommand("eventchecker list all")
        assertNextMessage(Component.text("Usage: /eventchecker list all <page>", NamedTextColor.RED))
    }

    @Test
    fun testListInvalidTypeNoPage() {
        grantAdminPermission()
        player.performCommand("eventchecker list invalid")
        assertNull(player.nextComponentMessage())
    }

    @Test
    fun testListInvalidTypeWithPage() {
        grantAdminPermission()
        player.performCommand("eventchecker list invalid 1")
        assertNull(player.nextComponentMessage())
    }

    @Test
    fun testListTooManyArgs() {
        grantAdminPermission()
        player.performCommand("eventchecker list all 1 extra")
        assertNull(player.nextComponentMessage())
    }

    @Test
    fun testListAllPage() {
        grantAdminPermission()
        player.performCommand("eventchecker list all 1")
        assertNextMessage(Component.text("Events (Page 1):", NamedTextColor.GRAY))
        assertNotNull(player.nextComponentMessage())
    }

    @Test
    fun testListAllPagesPageTooBig() {
        grantAdminPermission()
        player.performCommand("eventchecker list all 1000")
        assertNextMessage(Component.text("This page does not exist!", NamedTextColor.RED))
    }

    @Test
    fun testListAllPagesInvalidPage() {
        grantAdminPermission()
        player.performCommand("eventchecker list all abc")
        assertNextMessage(Component.text("This page does not exist!", NamedTextColor.RED))
    }

    @Test
    fun testListAllPagesZeroPage() {
        grantAdminPermission()
        player.performCommand("eventchecker list all 0")
        assertNextMessage(Component.text("This page does not exist!", NamedTextColor.RED))
    }

    @Test
    fun testListBlacklist() {
        grantAdminPermission()
        player.performCommand("eventchecker list blacklist")
        assertNextMessage(Component.text("Usage: /eventchecker list blacklist <page>", NamedTextColor.RED))
    }

    @Test
    fun testListWhitelist() {
        grantAdminPermission()
        player.performCommand("eventchecker list whitelist")
        assertNextMessage(Component.text("Usage: /eventchecker list whitelist <page>", NamedTextColor.RED))
    }

    @Test
    fun testListBlacklistPageEmpty() {
        grantAdminPermission()
        player.performCommand("eventchecker list blacklist 1")
        assertNextMessage(Component.text("The blacklist is empty!", NamedTextColor.RED))
        assertNull(player.nextComponentMessage())
    }

    @Test
    fun testListWhitelistPageDisabled() {
        grantAdminPermission()
        player.performCommand("eventchecker list whitelist 1")
        assertNextMessage(Component.text("The whitelist is disabled!", NamedTextColor.RED))
        assertNull(player.nextComponentMessage())
    }

    @Test
    fun testListWhitelistPageWithEntries() {
        grantAdminPermission()
        EventChecker.instance.config.set("whitelist", true)
        EventChecker.instance.config.set("included-events", listOf("EntityDamageEvent"))
        player.performCommand("eventchecker list whitelist 1")
        assertNextMessage(Component.text("Whitelisted Events (Page 1):", NamedTextColor.GRAY))
        assertNextMessage(
            Component.text("- ", NamedTextColor.DARK_GRAY)
                .append(Component.text("EntityDamageEvent", NamedTextColor.GRAY)),
        )
    }

    @Test
    fun testListBlacklistPageWithEntries() {
        grantAdminPermission()
        EventChecker.instance.config.set("excluded-events", listOf("EntityDamageEvent"))
        player.performCommand("eventchecker list blacklist 1")
        assertNextMessage(Component.text("Blacklisted Events (Page 1):", NamedTextColor.GRAY))
        assertNextMessage(
            Component.text("- ", NamedTextColor.DARK_GRAY)
                .append(Component.text("EntityDamageEvent", NamedTextColor.GRAY)),
        )
    }
}
