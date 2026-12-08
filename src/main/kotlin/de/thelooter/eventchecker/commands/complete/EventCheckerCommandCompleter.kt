package de.thelooter.eventchecker.commands.complete

import de.thelooter.eventchecker.EventChecker
import de.thelooter.eventchecker.commands.EventCheckerCommand
import org.bukkit.command.Command
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter

/**
 * The [TabCompleter] for the `/eventchecker` command.
 *
 * @since 1.2.0
 */
class EventCheckerCommandCompleter : TabCompleter {

    override fun onTabComplete(
        sender: CommandSender,
        command: Command,
        label: String,
        args: Array<out String>,
    ): List<String> = when {
        args.size == 1 -> listOf("reload", "list")

        args.size == 2 && args[0] == "list" -> listOf(
            EventCheckerCommand.ALL_KEY,
            EventCheckerCommand.BLACKLIST_KEY,
            EventCheckerCommand.WHITELIST_KEY,
        )

        args.size == 3 && args[0] == "list" -> when (args[1]) {
            EventCheckerCommand.ALL_KEY -> createPageList(EventChecker.eventNames)
            EventCheckerCommand.BLACKLIST_KEY -> createPageList(
                EventChecker.instance.config.getStringList(EventCheckerCommand.EXCLUDED_EVENTS_KEY),
            )
            EventCheckerCommand.WHITELIST_KEY -> createPageList(
                EventChecker.instance.config.getStringList(EventCheckerCommand.INCLUDED_EVENTS_KEY),
            )
            else -> emptyList()
        }

        else -> emptyList()
    }

    private fun createPageList(list: List<String>): List<String> =
        list.chunked(EventCheckerCommand.PAGE_SIZE).indices.map { (it + 1).toString() }
}
