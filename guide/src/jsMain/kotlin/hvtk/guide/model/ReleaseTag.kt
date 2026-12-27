package hvtk.guide.model

value class ReleaseTag(val version: String) {
    init {
        require(version.matches(semverPattern)) { "Invalid release version: $version" }
    }

    val tagName: String get() = "v$version"

    companion object {
        private val semverPattern = Regex("\\d+\\.\\d+\\.\\d+")
    }
}
