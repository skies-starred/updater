package foo.starred.updater.logic.source.data

data class UpdateSourceData(
    val id: String,
    val name: String,
    val current: String,
    val new: String,
    val changelog: String,
    val download: String?,
    val page: String,
    val filename: String? = null,
)
