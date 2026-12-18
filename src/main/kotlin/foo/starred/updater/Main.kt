package foo.starred.updater

import foo.starred.updater.logic.core.UpdaterJsonStore
import foo.starred.updater.logic.incompatible.data.IncompatibleModData
import foo.starred.updater.logic.incompatible.impl.IncompatibilityChecker
import foo.starred.updater.logic.source.base.IUpdateSource
import foo.starred.updater.logic.source.data.UpdateSourceData
import foo.starred.updater.ui.impl.incompatible.IncompatibleModScreen
import foo.starred.updater.ui.impl.post.PostUpdateScreen
import foo.starred.updater.ui.impl.pre.PreUpdateScreen
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.minecraft.client.gui.screens.TitleScreen
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CopyOnWriteArrayList

object Main : ClientModInitializer {
    private val futures = CopyOnWriteArrayList<CompletableFuture<*>>()

    val logger: Logger = LoggerFactory.getLogger("Updater")

    val pre = CopyOnWriteArrayList<UpdateSourceData>()
    val post = CopyOnWriteArrayList<UpdateSourceData>()
    val incompatible = CopyOnWriteArrayList<IncompatibleModData>()

    var bool: Boolean = false

    override fun onInitializeClient() {
        UpdaterJsonStore.load()

        runCatching {
            futures += IncompatibilityChecker.check().thenAccept { conflicts ->
                incompatible.addAll(conflicts)
            }.exceptionally {
                logger.error("Failed to check incompatible mods: ${it.message}")
                null
            }
        }.onFailure {
            logger.error("Failed to initiate incompatibility check: ${it.message}")
        }

        ClientLifecycleEvents.CLIENT_STARTED.register { _ ->
            runCatching {
                CompletableFuture.allOf(*futures.toTypedArray()).join()
            }.onFailure {
                logger.error("Failed to finish all update checks: ${it.message}")
            }
        }

        ScreenEvents.AFTER_INIT.register { _, screen, _, _ ->
            if (screen !is TitleScreen) return@register
            if (bool) return@register

            if (incompatible.isNotEmpty()) {
                IncompatibleModScreen(incompatible.toList()).open()
                incompatible.clear()
                return@register
            }

            bool = true
            when {
                pre.isNotEmpty() -> PreUpdateScreen(pre).open()
                post.isNotEmpty() -> PostUpdateScreen(post).open()
            }
        }
    }

    fun track(source: IUpdateSource, version: String) {
        val previous = UpdaterJsonStore.versions.value[source.id]

        if (previous != version) {
            UpdaterJsonStore.versions.update { put(source.id, version) }

            runCatching {
                futures += source.check(previous ?: "0.0.0").thenAccept { update ->
                    post += update ?: UpdateSourceData(source.id, source.name, previous ?: version, version, "Initial installation.", null, "")
                }.exceptionally {
                    logger.error("Failed to check previous version for ${source.name} (${source.id}): ${it.message}")
                    null
                }
            }.onFailure {
                logger.error("Failed to initiate previous version check for ${source.name} (${source.id}): ${it.message}")
            }
        }

        runCatching {
            futures += source.check(version).thenAccept { update ->
                if (update == null) return@thenAccept
                if (UpdaterJsonStore.skipped.value[update.id] == update.new) return@thenAccept

                pre.add(update)
            }.exceptionally {
                logger.error("Failed to check updates for ${source.name} (${source.id}): ${it.message}")
                null
            }
        }.onFailure {
            logger.error("Failed to initiate update check for ${source.name} (${source.id}): ${it.message}")
        }
    }
}

