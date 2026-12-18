package foo.starred.updater.logic.core

import com.mojang.serialization.Codec
import foo.starred.kontext.api.storage.impl.generic.extension.mutableMap
import foo.starred.kontext.api.storage.impl.generic.impl.GenericJsonStore
import foo.starred.kontext.api.storage.impl.generic.property.base.AbstractStorageProperty

object UpdaterJsonStore : GenericJsonStore("updater", "config") {
    var skipped: AbstractStorageProperty<MutableMap<String, String>> = mutableMap("skipped", Codec.STRING, Codec.STRING)
    var versions: AbstractStorageProperty<MutableMap<String, String>> = mutableMap("versions", Codec.STRING, Codec.STRING)
    var ignored: AbstractStorageProperty<MutableMap<String, List<String>>> = mutableMap("ignored", Codec.STRING, Codec.STRING.listOf())
}
