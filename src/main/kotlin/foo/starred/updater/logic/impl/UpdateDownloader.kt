package foo.starred.updater.logic.impl

import foo.starred.kontext.abstraction.client.impl.MinecraftClient
import foo.starred.updater.Main
import foo.starred.updater.logic.source.data.UpdateSourceData
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.util.Util
import java.io.File
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.time.Duration
import java.util.concurrent.CompletableFuture
import kotlin.jvm.optionals.getOrNull

object UpdateDownloader {
    private val client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).followRedirects(HttpClient.Redirect.NORMAL).build()
    private val mods = File(FabricLoader.getInstance().gameDir.toFile(), "mods").also { it.mkdirs() }
    private val jars = File(FabricLoader.getInstance().gameDir.toFile(), "config/updater/jars").also { it.mkdirs() }
    private val classes = File(FabricLoader.getInstance().gameDir.toFile(), "config/updater/classes").also { it.mkdirs() }

    fun get(update: UpdateSourceData): CompletableFuture<Boolean> {
        val url = update.download
        if (url == null) {
            MinecraftClient.url(update.page)
            return CompletableFuture.completedFuture(true)
        }

        val name = update.filename ?: "${update.id}-${update.new}.jar"
        val target = File(mods, name)
        val file = File(jars, name)

        val request = HttpRequest.newBuilder().uri(URI.create(url)).header("User-Agent", "starred/updater").timeout(Duration.ofMinutes(2)).GET().build()
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofInputStream()).thenApply { response ->
            if (response.statusCode() !in 200..299) throw RuntimeException("HTTP ${response.statusCode()}")

            val temp = File(jars, "$name.tmp")
            temp.outputStream().use { output ->
                response.body().use { input ->
                    val buffer = ByteArray(8192)
                    var total = 0L

                    while (true) {
                        val count = input.read(buffer)
                        if (count == -1) break

                        output.write(buffer, 0, count)
                        total += count
                    }
                }
            }

            Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
            launch(find(update, target), file, target)
            true
        }.exceptionally {
            Main.logger.error("Failed to download update for ${update.name} (${update.id}): ${it.message}", it)
            false
        }
    }

    private fun find(update: UpdateSourceData, target: File): File? {
        val loaded = runCatching { FabricLoader.getInstance().getModContainer(update.id).getOrNull()?.origin?.paths?.firstOrNull()?.toFile() }.getOrNull()
        if (loaded != null && loaded.parentFile.canonicalFile == mods.canonicalFile && loaded.exists()) return loaded

        val base = target.name.takeWhile { !it.isDigit() }.trimEnd('-', '+', '.', '_')
        return mods.listFiles { _, name ->
            if (name == target.name || !name.endsWith(".jar")) return@listFiles false
            listOf(update.id, base).any { it.isNotEmpty() && "-+.".any { c -> name.startsWith("$it$c", true) } || it.isNotEmpty() && name.startsWith("${it}_", true) && it == base }
        }?.firstOrNull()
    }

    private fun launch(old: File?, file: File, target: File) {
        runCatching {
            val java = File(System.getProperty("java.home"), "bin/java" + if (Util.getPlatform() == Util.OS.WINDOWS) ".exe" else "")
            if (!java.exists()) return
            val dir = extract() ?: return

            ProcessBuilder(java.absolutePath, "-cp", dir.absolutePath, "foo.starred.updater.worker.Worker", ProcessHandle.current().pid().toString(), old?.absolutePath ?: "", file.absolutePath, target.absolutePath)
                .directory(jars)
                .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start()
        }.onFailure {
            Main.logger.error("Failed to launch updater worker", it)
        }
    }

    private fun extract(): File? {
        val dir = File(classes, "foo/starred/updater/worker").apply { mkdirs() }
        val file = File(dir, "Worker.class")

        runCatching {
            javaClass.classLoader.getResourceAsStream("foo/starred/updater/worker/Worker.class")?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            }
        }

        return if (file.exists()) classes else null
    }
}

