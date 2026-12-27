package hvtk.guide.search

private val combiningMarks = Regex("\\p{M}")
private val searchSeparators = Regex("[^\\p{L}\\p{N}]+")

object SearchIndex {
    fun fold(text: String): String {
        val normalized: String = text.asDynamic().normalize("NFD")
        return normalized
            .replace(combiningMarks, "")
            .lowercase()
            .replace('đ', 'd')
            .replace(searchSeparators, " ")
            .trim()
    }

    fun tokenize(query: String): List<String> =
        fold(query).split(' ').filter(String::isNotEmpty)

    fun matches(foldedEntry: String, queryTerms: List<String>): Boolean =
        queryTerms.all { it in foldedEntry }
}
