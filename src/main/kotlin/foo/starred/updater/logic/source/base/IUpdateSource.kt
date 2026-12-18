package foo.starred.updater.logic.source.base

import foo.starred.updater.Main
import foo.starred.updater.logic.network.NetworkClient
import foo.starred.updater.logic.source.data.UpdateSourceData
import net.fabricmc.loader.api.FabricLoader
import java.util.concurrent.CompletableFuture
import kotlin.jvm.optionals.getOrNull

interface IUpdateSource {
    val id: String
    val name: String
    val minecraft: String

    fun check(current: String): CompletableFuture<UpdateSourceData?>

    fun init(version: String? = null): IUpdateSource {
        Main.track(this, version ?: FabricLoader.getInstance().getModContainer(id).getOrNull()?.metadata?.version?.friendlyString ?: "1.0.0")
        return this
    }

    fun http(url: String): CompletableFuture<String> {
        return NetworkClient.get(url)
    }
}
