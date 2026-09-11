package foo.starred.updater.logic.source.base

import foo.starred.updater.Main
import foo.starred.updater.logic.source.data.UpdateSourceData
import net.fabricmc.loader.api.FabricLoader
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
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
        return runCatching {
            val request = HttpRequest.newBuilder().uri(URI.create(url)).header("User-Agent", "starred/updater").header("Accept", "application/json").timeout(Duration.ofSeconds(15)).GET().build()

            client.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply { res ->
                if (res.statusCode() !in 200..299) throw RuntimeException("HTTP ${res.statusCode()}")
                res.body()
            }
        }.getOrElse { CompletableFuture.failedFuture(it) }
    }

    companion object {
        private val client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).followRedirects(HttpClient.Redirect.NORMAL).build()
    }
}
