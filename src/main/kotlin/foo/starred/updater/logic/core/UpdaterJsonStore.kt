package foo.starred.updater.logic.core

import com.mojang.serialization.Codec
import foo.starred.snowbird.api.storage.AbstractJsonStore

object UpdaterJsonStore : AbstractJsonStore("updater", "config") {
    var skipped: Value<MutableMap<String, String>> = mutableMap("skipped", Codec.STRING, Codec.STRING)
    var versions: Value<MutableMap<String, String>> = mutableMap("versions", Codec.STRING, Codec.STRING)
}
