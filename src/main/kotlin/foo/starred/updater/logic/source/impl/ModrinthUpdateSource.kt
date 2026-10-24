package foo.starred.updater.logic.source.impl

import com.google.gson.JsonParser
import foo.starred.kontext.api.version.impl.KontextVersion
import foo.starred.updater.logic.source.base.IUpdateSource
import foo.starred.updater.logic.source.data.UpdateSourceData
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.SharedConstants
import java.util.concurrent.CompletableFuture
import kotlin.jvm.optionals.getOrNull

class ModrinthUpdateSource(
    val project: String,
    override val id: String = project,
    override val name: String = FabricLoader.getInstance().getModContainer(id).getOrNull()?.metadata?.name ?: id.replaceFirstChar { it.uppercase() },
    override val minecraft: String = SharedConstants.getCurrentVersion().name(),
    val loader: String = "fabric",
) : IUpdateSource {
    override fun check(current: String): CompletableFuture<UpdateSourceData?> {
        val url = buildString {
            append("https://api.modrinth.com/v2/project/$project/version")
            val params = mutableListOf<String>()
            if (loader.isNotEmpty()) params.add("loaders=%5B%22$loader%22%5D")
            if (minecraft.isNotEmpty()) params.add("game_versions=%5B%22$minecraft%22%5D")
            if (params.isNotEmpty()) append("?").append(params.joinToString("&"))
        }

        return http(url).thenApply { res ->
            val versions = JsonParser.parseString(res).asJsonArray
            if (versions.isEmpty) return@thenApply null

            val version = versions.firstOrNull { (it.asJsonObject.get("version_type")?.asString ?: "release") == "release" }?.asJsonObject ?: versions[0].asJsonObject
            val tag = version.get("version_number")?.asString ?: return@thenApply null
            if (KontextVersion(tag) <= KontextVersion(current)) return@thenApply null

            val body = version.get("changelog")?.asString ?: "No changelog provided."
            val id1 = version.get("id")?.asString ?: ""
            val page = "https://modrinth.com/mod/$project/version/$id1"
            val file = version.getAsJsonArray("files")?.map { it.asJsonObject }?.firstOrNull { it.get("primary")?.asBoolean == true || it.get("filename")?.asString?.endsWith(".jar") == true }
            val jar = file?.get("url")?.asString
            val filename = file?.get("filename")?.asString

            UpdateSourceData(id, name, current, tag, body, jar, page, filename)
        }.exceptionally { null }
    }
}
