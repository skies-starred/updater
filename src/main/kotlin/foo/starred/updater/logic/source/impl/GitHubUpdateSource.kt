package foo.starred.updater.logic.source.impl

import com.google.gson.JsonParser
import foo.starred.kontext.api.version.impl.KontextVersion
import foo.starred.updater.logic.source.base.IUpdateSource
import foo.starred.updater.logic.source.data.UpdateSourceData
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.SharedConstants
import java.util.concurrent.CompletableFuture
import kotlin.jvm.optionals.getOrNull

class GitHubUpdateSource(
    val repo: String,
    override val id: String = repo.substringAfterLast('/'),
    override val name: String = FabricLoader.getInstance().getModContainer(id).getOrNull()?.metadata?.name ?: id,
    override val minecraft: String = SharedConstants.getCurrentVersion().name()
) : IUpdateSource {
    override fun check(current: String): CompletableFuture<UpdateSourceData?> {
        return http("https://api.github.com/repos/$repo/releases").thenApply { res ->
            val releases = JsonParser.parseString(res).asJsonArray
            if (releases.isEmpty) return@thenApply null

            val release = releases.firstOrNull { !(it.asJsonObject.get("prerelease")?.asBoolean ?: false) }?.asJsonObject ?: releases[0].asJsonObject
            val tag = release.get("tag_name")?.asString ?: release.get("name")?.asString ?: return@thenApply null
            if (KontextVersion(tag) <= KontextVersion(current)) return@thenApply null

            val body = release.get("body")?.asString ?: "No release notes provided."
            val page = release.get("html_url")?.asString ?: "https://github.com/$repo/releases"

            val assets = release.getAsJsonArray("assets")?.mapNotNull { it.asJsonObject.takeIf { obj -> obj.get("name")?.asString?.endsWith(".jar") == true } } ?: emptyList()
            val jar = assets.firstOrNull { it.get("name")?.asString?.contains(minecraft) == true } ?: minecraft.takeIf { it.count { c -> c == '.' } == 2 }?.substringBeforeLast('.')?.let { c -> assets.firstOrNull { it.get("name")?.asString?.contains(c) == true } }
            val download = jar?.get("browser_download_url")?.asString
            val filename = jar?.get("name")?.asString

            UpdateSourceData(id, name, current, tag, body, download, page, filename)
        }.exceptionally { null }
    }
}
