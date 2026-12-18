package foo.starred.updater.logic.incompatible.data

data class IncompatibleModData(
    val id: String,
    val name: String,
    val mods: List<IncompatibleModEntryData>
)
