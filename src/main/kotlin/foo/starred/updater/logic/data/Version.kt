package foo.starred.updater.logic.data

class Version(val raw: String) : Comparable<Version> {
    val major: Int
    val minor: Int
    val patch: Int
    val type: String
    val int: Int

    init {
        val version = raw.trim().removePrefix("v").removePrefix("V")
        val main = version.substringBefore('+')

        val index = main.indexOf('-')
        val core = if (index == -1) main else main.substring(0, index)
        val pre = if (index == -1) "" else main.substring(index + 1)

        val numbers = core.split('.').map { it.toIntOrNull() ?: 0 }
        major = numbers.getOrElse(0) { 0 }
        minor = numbers.getOrElse(1) { 0 }
        patch = numbers.getOrElse(2) { 0 }

        type = if (pre.isEmpty()) "" else pre.takeWhile { !it.isDigit() }.lowercase().removeSuffix(".").ifEmpty { "pre" }
        int = pre.dropWhile { !it.isDigit() }.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
    }

    override fun compareTo(other: Version): Int {
        if (major != other.major) return major.compareTo(other.major)
        if (minor != other.minor) return minor.compareTo(other.minor)
        if (patch != other.patch) return patch.compareTo(other.patch)

        val weight0 = weight()
        val weight1 = other.weight()

        if (weight0 != weight1) return weight0.compareTo(weight1)
        return int.compareTo(other.int)
    }

    override fun toString(): String {
        return raw
    }

    private fun weight(): Int {
        return when (type) {
            "r" -> 5
            "" -> 4
            "rc" -> 3
            "b", "beta" -> 2
            "a", "alpha" -> 1
            else -> 0
        }
    }
}
