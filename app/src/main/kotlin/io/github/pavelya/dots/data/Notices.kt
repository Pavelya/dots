package io.github.pavelya.dots.data

/**
 * The open-source notices the app carries, listed under the licences on the Licences page (A-61).
 * Google's oss-licenses plugin writes them when the app is built, from the build itself:
 * `res/raw/third_party_license_metadata` has one line per notice, `start:length name`, where start
 * and length count bytes of `res/raw/third_party_licenses`, which holds the texts one after the
 * other. A library known only from its Maven file has its licence's address as its text; the
 * notices that Google's libraries carry for the code inside them have their full text. Debug builds
 * get one entry, [DEBUG_ENTRY], because only store builds get a dependency list from the Android
 * Gradle plugin.
 */
object Notices {
    /** A notice: the [name] of the library or project, as the build gives it, and its [text]. */
    data class Notice(val name: String, val text: String)

    /** What the Licences page shows when a notice is opened. */
    sealed interface Shown {
        /** The notice's own text, from the build. */
        data class Text(val text: String) : Shown

        /** A text from the app's assets, in place of the build's ([Credits.noticeTexts]). */
        data class Asset(val file: String) : Shown

        /** A licence the page prints in full above the notices ([Credits.licenceAddresses]). */
        data class Above(val licence: Credits.Licence) : Shown
    }

    /** The only entry of a debug build's list. */
    const val DEBUG_ENTRY = "Debug License Info"

    /**
     * The notices in the plugin's two files: [metadata], the list, and [texts], the texts. Sorted
     * by name, A to Z whatever the case; a notice listed twice with the same text shows once.
     */
    fun parse(metadata: String, texts: ByteArray): List<Notice> =
        metadata.lineSequence()
            .map(String::trim)
            .filter(String::isNotEmpty)
            .map { line ->
                val range = line.substringBefore(' ')
                val start = range.substringBefore(':').toInt()
                val length = range.substringAfter(':').toInt()
                Notice(line.substringAfter(' ', "").trim(), String(texts, start, length, Charsets.UTF_8))
            }
            .distinct()
            .sortedWith(compareBy<Notice, String>(String.CASE_INSENSITIVE_ORDER) { it.name }.thenBy { it.name }.thenBy { it.text })
            .toList()

    /** Whether [text] is only a web address, as the plugin writes a licence it read from a Maven file. */
    fun isAddress(text: String): Boolean {
        val word = text.trim()
        return (word.startsWith("http://") || word.startsWith("https://")) && word.none(Char::isWhitespace)
    }

    /**
     * What the page shows for [notice]: the app's own copy when [Credits.noticeTexts] names it, a
     * pointer to a licence printed above when its text is that licence's address, or else its text.
     */
    fun shown(notice: Notice): Shown {
        Credits.noticeTexts[notice.name]?.let { return Shown.Asset(it) }
        if (isAddress(notice.text)) Credits.licenceAddresses[notice.text.trim()]?.let { return Shown.Above(it) }
        return Shown.Text(notice.text)
    }
}
