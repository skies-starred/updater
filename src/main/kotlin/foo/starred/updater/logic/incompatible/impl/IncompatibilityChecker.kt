package foo.starred.updater.logic.incompatible.impl

import com.google.gson.JsonParser
import foo.starred.updater.Main
import foo.starred.updater.logic.core.UpdaterJsonStore
import foo.starred.updater.logic.incompatible.data.IncompatibleModData
import foo.starred.updater.logic.incompatible.data.IncompatibleModEntryData
import foo.starred.updater.logic.network.NetworkClient
import net.fabricmc.loader.api.FabricLoader
import net.fabricmc.loader.api.ModContainer
import java.util.concurrent.CompletableFuture
import kotlin.jvm.optionals.getOrNull

object IncompatibilityChecker {
    fun check(): CompletableFuture<List<IncompatibleModData>> {
        return NetworkClient.get("https://data.starred.foo/updater/incompatible.json").thenApply { json ->
            val root = JsonParser.parseString(json)
            if (!root.isJsonObject) return@thenApply emptyList()

            val conflicts = mutableListOf<IncompatibleModData>()
            for ((target, value) in root.asJsonObject.entrySet()) {
                if (!value.isJsonArray) continue
                val loaded = container(target) ?: continue
                val ignored = UpdaterJsonStore.ignored.value[target]?.toSet() ?: emptySet()

                val mods = value.asJsonArray.mapNotNull { element ->
                    if (!element.isJsonPrimitive) return@mapNotNull null
                    if (!element.asJsonPrimitive.isString) return@mapNotNull null

                    val id = element.asString
                    if (id in ignored) return@mapNotNull null

                    val entry = container(id) ?: return@mapNotNull null
                    IncompatibleModEntryData(id, entry.metadata.name.ifBlank { id })
                }

                if (mods.isEmpty()) {
                    continue
                }

                conflicts += IncompatibleModData(target, loaded.metadata.name.ifBlank { target }, mods)
            }

            conflicts
        }.exceptionally {
            Main.logger.error("Failed to check incompatible mods: ${it.message}")
            emptyList()
        }
    }

    private fun container(id: String): ModContainer? {
        val loader = FabricLoader.getInstance()
        return loader.getModContainer(id).getOrNull() ?: loader.getModContainer(id.lowercase()).getOrNull()
    }
}
