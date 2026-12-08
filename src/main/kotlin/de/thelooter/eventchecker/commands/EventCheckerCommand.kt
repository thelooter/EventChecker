package de.thelooter.eventchecker.commands

import de.thelooter.eventchecker.EventChecker
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender

/**
 * The [CommandExecutor] for the `/eventchecker` command.
 *
 * @since 1.2.0
 */
class EventCheckerCommand : CommandExecutor {

    companion object {
        internal const val PAGE_SIZE = 25
        internal const val ALL_KEY = "all"
        internal const val BLACKLIST_KEY = "blacklist"
        internal const val WHITELIST_KEY = "whitelist"
        internal const val EXCLUDED_EVENTS_KEY = "excluded-events"
        internal const val INCLUDED_EVENTS_KEY = "included-events"
        private const val ADMIN_PERMISSION = "eventchecker.admin"
    }

    override fun onCommand(
        sender: CommandSender,
        command: Command,
        label: String,
        args: Array<out String>,
    ): Boolean {
        if (!sender.hasPermission(ADMIN_PERMISSION)) {
            sender.sendMessage(Component.text("You don't have the permission to execute the command", NamedTextColor.RED))
            return true
        }

        if (args.isEmpty()) {
            sender.sendMessage(Component.text("Usage: /eventchecker <reload|list>", NamedTextColor.RED))
            return false
        }

        if (args[0] == "list") {
            handleListCommand(sender, args)
        }

        return true
    }

    private fun handleListCommand(sender: CommandSender, args: Array<out String>) {
        when (args.size) {
            1 -> sender.sendMessage(
                Component.text("Usage: /eventchecker list <$ALL_KEY|$BLACKLIST_KEY|$WHITELIST_KEY> <page>", NamedTextColor.RED),
            )

            2 -> {
                val listType = args[1]
                if (listType in setOf(ALL_KEY, BLACKLIST_KEY, WHITELIST_KEY)) {
                    sender.sendMessage(Component.text("Usage: /eventchecker list $listType <page>", NamedTextColor.RED))
                }
            }

            3 -> {
                val listType = args[1]
                val page = args[2].toIntOrNull()
                if (page == null) {
                    sender.sendMessage(Component.text("This page does not exist!", NamedTextColor.RED))
                    return
                }

                when (listType) {
                    ALL_KEY -> sendEventPage(
                        sender = sender,
                        events = EventChecker.eventNames,
                        page = page,
                        headerPrefix = "Events",
                    )

                    BLACKLIST_KEY -> sendConfiguredEventPage(
                        sender = sender,
                        listType = BLACKLIST_KEY,
                        configListKey = EXCLUDED_EVENTS_KEY,
                        page = page,
                        headerPrefix = "Blacklisted Events",
                    )

                    WHITELIST_KEY -> sendConfiguredEventPage(
                        sender = sender,
                        listType = WHITELIST_KEY,
                        configListKey = INCLUDED_EVENTS_KEY,
                        page = page,
                        headerPrefix = "Whitelisted Events",
                    )
                }
            }
        }
    }

    private fun sendConfiguredEventPage(
        sender: CommandSender,
        listType: String,
        configListKey: String,
        page: Int,
        headerPrefix: String,
    ) {
        val config = EventChecker.instance.config
        if (!config.getBoolean(listType, false)) {
            sender.sendMessage(Component.text("The $listType is disabled!", NamedTextColor.RED))
            return
        }

        val events = config.getStringList(configListKey)
        if (events.isEmpty()) {
            sender.sendMessage(Component.text("The $listType is empty!", NamedTextColor.RED))
            return
        }

        sendEventPage(sender, events, page, headerPrefix)
    }

    private fun sendEventPage(
        sender: CommandSender,
        events: List<String>,
        page: Int,
        headerPrefix: String,
    ) {
        val pages = events.chunked(PAGE_SIZE)
        val pageEntries = pages.getOrNull(page - 1)
        if (pageEntries == null) {
            sender.sendMessage(Component.text("This page does not exist!", NamedTextColor.RED))
            return
        }

        sender.sendMessage(Component.text("$headerPrefix (Page $page):", NamedTextColor.GRAY))
        pageEntries.forEach { event ->
            sender.sendMessage(
                Component.text("- ", NamedTextColor.DARK_GRAY)
                    .append(Component.text(event, NamedTextColor.GRAY)),
            )
        }
    }
}
