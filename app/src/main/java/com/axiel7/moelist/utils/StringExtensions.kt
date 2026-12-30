package com.axiel7.moelist.utils

import android.net.Uri

object StringExtensions {
    /**
     * Returns a string representation of the object.
     * Can be called with a null receiver, in which case it returns `null`.
     */
    fun Any?.toStringOrNull() = this.toString().let { if (it == "null") null else it }

    /**
     * Returns a string representation of the object.
     * Can be called with a null receiver, in which case it returns an empty String.
     */
    fun Any?.toStringOrEmpty() = this.toString().let { if (it == "null") "" else it }

    fun String.urlEncode(): String? = Uri.encode(this)

    /**
     * Format the opening/ending text from MAL to use it on YouTube search
     */
    fun String.buildQueryFromThemeText() = this
        .replace("\"", "")
        .replaceFirst(Regex("#?\\w+:"), "") // theme number
        .replace(Regex("\\(ep.*\\)"), "") // episodes
        .trim()
        .urlEncode()

    private val ThemeSongRegex = Regex("""^(?:#?\w+:\s*)?"(.+)"(?:\s+by\s+(.+))?$""")

    /**
     * Splits an opening/ending text from MAL, such as `#1: "Title" by Artist (eps 1-12)`, into the
     * title and the rest. A text in any other form is returned whole, with nothing after it.
     */
    fun String.splitThemeText(): Pair<String, String?> {
        val match = ThemeSongRegex.find(trim()) ?: return this to null
        return match.groupValues[1] to match.groupValues[2].ifEmpty { null }
    }
}