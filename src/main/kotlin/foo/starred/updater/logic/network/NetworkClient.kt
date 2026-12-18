package foo.starred.updater.logic.network

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.concurrent.CompletableFuture

internal object NetworkClient {
    private val client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).followRedirects(HttpClient.Redirect.NORMAL).build()

    fun get(url: String): CompletableFuture<String> {
        return runCatching {
            val request = HttpRequest.newBuilder().uri(URI.create(url)).header("User-Agent", "starred.foo/updater").header("Accept", "application/json").timeout(Duration.ofSeconds(15)).GET().build()

            client.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply { res ->
                if (res.statusCode() !in 200..299) throw RuntimeException("HTTP ${res.statusCode()}")
                res.body()
            }
        }.getOrElse { CompletableFuture.failedFuture(it) }
    }
}
