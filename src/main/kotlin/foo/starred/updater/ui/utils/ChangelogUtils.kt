package foo.starred.updater.ui.utils

import foo.starred.kontext.api.text.parser.impl.parse
import foo.starred.updater.ui.theme.impl.catppuccin.MochaColorScheme
import net.minecraft.network.chat.Component

internal object ChangelogUtils {
    fun parse(raw: String): List<Component> {
        if (raw.isBlank()) return listOf("<${MochaColorScheme.Subtext0.argb}>No release notes provided.".parse())

        return raw.lines().map { line ->
            val text = line.trim().replace(Regex("[^\\x00-\\x7F•→-]"), "").trim()

            if (text.isEmpty()) return@map Component.literal(" ")
            if (text.startsWith("###")) return@map "<bold><${MochaColorScheme.Mauve.argb}>${text.removePrefix("###").trim()}".parse()
            if (text.startsWith("##")) return@map "<bold><${MochaColorScheme.Sapphire.argb}>${text.removePrefix("##").trim()}".parse()
            if (text.startsWith("#")) return@map "<bold><${MochaColorScheme.Lavender.argb}>${text.removePrefix("#").trim()}".parse()
            if (text.startsWith("-") || text.startsWith("*")) return@map "<${MochaColorScheme.Text.argb}> • ${text.drop(1).trim()}".parse()

            "<${MochaColorScheme.Subtext1.argb}>$text".parse()
        }
    }
}
