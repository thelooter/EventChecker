package de.thelooter.eventchecker

import de.thelooter.eventchecker.commands.EventCheckerCommand
import de.thelooter.eventchecker.commands.complete.EventCheckerCommandCompleter
import de.thelooter.eventchecker.events.EventTaskManager
import de.thelooter.eventchecker.events.tasks.EventRegistrationTask
import io.github.classgraph.ClassGraph
import io.github.classgraph.ClassInfo
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import org.bukkit.plugin.EventExecutor
import org.bukkit.plugin.java.JavaPlugin

open class EventChecker : JavaPlugin() {

    companion object {
        private val REJECTED_SCAN_PACKAGES = arrayOf(
            "kotlin",
            "kotlinx",
            "com.google",
            "io.netty",
            "org.apache",
            "it.unimi.dsi",
            "com.mojang",
            "net.kyori",
            "org.yaml",
            "org.slf4j",
            "org.junit",
            "org.mockbukkit",
            "net.bytebuddy",
            "org.hamcrest",
            "io.github.classgraph",
            "de.thelooter.classgraph",
            "org.joml",
            "org.objectweb.asm",
        )

        private val _eventNames = mutableListOf<String>()
        val eventNames: List<String>
            get() = _eventNames

        lateinit var instance: JavaPlugin
            private set

        val eventTaskManager = EventTaskManager()
    }

    override fun onEnable() {
        instance = this

        val configFile = dataFolder.resolve("config.yml").apply {
            if (!exists()) {
                parentFile.mkdirs()
                saveDefaultConfig()
            }
        }

        val config = YamlConfiguration().apply {
            runCatching {
                load(configFile)
            }.onFailure {
                logger.severe("Could not load config.yml: ${it.stackTraceToString()}")
            }
        }

        val blacklistEnabled = config.getBoolean("blacklist", false)
        val excludedEvents = config.getStringList("excluded-events").toSet()

        val whitelistEnabled = config.getBoolean("whitelist", false)
        val includedEvents = config.getStringList("included-events").toSet()

        if (blacklistEnabled && whitelistEnabled) {
            logger.severe("Both blacklist and whitelist are enabled. Please disable one of them.")
            return
        }

        ClassGraph()
            .enableClasspath()
            .enableClassInfo()
            .rejectPackages(*REJECTED_SCAN_PACKAGES)
            .scan()
            .use { scanResult ->
                val events = scanResult
                    .getAllSubclasses(Event::class.java)
                    .filterNot(ClassInfo::isAbstract)

                _eventNames.clear()
                _eventNames.addAll(events.map(ClassInfo::getName))

                val enabledEvents = when {
                    blacklistEnabled -> events.filterNot { it.name.substringAfterLast('.') in excludedEvents }
                    whitelistEnabled -> events.filter { it.name.substringAfterLast('.') in includedEvents }
                    else -> events
                }

                registerEvents(enabledEvents)
            }

        logger.info("HandlerList size: ${HandlerList.getHandlerLists().size}")

        getCommand("eventchecker")?.apply {
            setExecutor(EventCheckerCommand())
            tabCompleter = EventCheckerCommandCompleter()
        }
    }

    /**
     * Registers all events in [enabledEvents].
     *
     * @since 1.3.0
     */
    private fun registerEvents(enabledEvents: List<ClassInfo>) {
        val sharedExecutor = EventExecutor { _, firedEvent ->
            logger.info { "Event: ${firedEvent.eventName}" }
        }
        enabledEvents.forEach {
            eventTaskManager.addTask(EventRegistrationTask(it, this, executor = sharedExecutor))
        }
        eventTaskManager.processTasks()

        val simpleNames = enabledEvents.map { it.name.substringAfterLast('.') }
        logger.info("Enabled events: ${simpleNames.joinToString(", ")}")
        logger.info("Number of enabled events: ${simpleNames.size}")
    }
}
