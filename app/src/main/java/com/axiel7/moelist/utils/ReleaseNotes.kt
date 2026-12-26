package com.axiel7.moelist.utils

/** A piece of a line of release notes, in one style. */
data class NoteSpan(val text: String, val bold: Boolean = false, val code: Boolean = false)

/** One line of release notes. */
sealed interface ReleaseNote {
    val spans: List<NoteSpan>

    data class Heading(override val spans: List<NoteSpan>, val level: Int) : ReleaseNote
    data class Bullet(override val spans: List<NoteSpan>, val nested: Boolean) : ReleaseNote
    data class Paragraph(override val spans: List<NoteSpan>) : ReleaseNote
}

private val HeadingLine = Regex("^(#{1,6})\\s+(.+)$")
private val BulletLine = Regex("^(\\s*)[-*+]\\s+(.+)$")
private val DividerLine = Regex("^\\s*([-*_])(\\s*\\1){2,}\\s*$")
private val VersionNumber = Regex("\\d+\\.\\d+\\.\\d+")
private val Image = Regex("!\\[[^]]*]\\([^)]*\\)")
private val HtmlTag = Regex("</?[A-Za-z][^>]*>|<!--.*?-->")

// Bold, code, link or italic
private val Styled = Regex("\\*\\*(.+?)\\*\\*|`([^`]+)`|\\[([^]]+)]\\([^)]*\\)|\\*([^*\\s][^*]*)\\*")

/**
 * The parts of GitHub's Markdown that release notes use: headings, bullets, bold, code and links
 * (as plain text). Tables, images and dividers are left out, and so are the title, which only
 * repeats the version, and headings with nothing left under them.
 */
fun parseReleaseNotes(markdown: String): List<ReleaseNote> {
    val notes = markdown.lines().mapNotNull(::parseLine)
    return notes.filterIndexed { index, note ->
        if (note !is ReleaseNote.Heading) return@filterIndexed true
        val isTitle = index == 0 && note.spans.any { VersionNumber.containsMatchIn(it.text) }
        val next = notes.getOrNull(index + 1)
        val isEmpty = next == null || (next is ReleaseNote.Heading && next.level <= note.level)
        !isTitle && !isEmpty
    }
}

private fun parseLine(raw: String): ReleaseNote? {
    val line = raw.replace(Image, "").replace(HtmlTag, "").trimEnd()
        .replace(Regex("^\\s*>\\s?"), "")
    val isSkipped = line.isBlank() || line.trimStart().startsWith("|") ||
        line.trimStart().startsWith("```") || DividerLine.matches(line)
    if (isSkipped) return null

    HeadingLine.find(line)?.let {
        return ReleaseNote.Heading(parseSpans(it.groupValues[2]), level = it.groupValues[1].length)
    }
    BulletLine.find(line)?.let {
        return ReleaseNote.Bullet(
            spans = parseSpans(it.groupValues[2]),
            nested = it.groupValues[1].isNotEmpty(),
        )
    }
    return ReleaseNote.Paragraph(parseSpans(line.trim()))
}

private fun parseSpans(text: String, bold: Boolean = false): List<NoteSpan> = buildList {
    var position = 0
    Styled.findAll(text).forEach { match ->
        if (match.range.first > position) {
            add(NoteSpan(text.substring(position, match.range.first), bold))
        }
        val (strong, code, link, italic) = match.destructured
        when {
            strong.isNotEmpty() -> addAll(parseSpans(strong, bold = true))
            code.isNotEmpty() -> add(NoteSpan(code, bold, code = true))
            link.isNotEmpty() -> addAll(parseSpans(link, bold))
            else -> add(NoteSpan(italic, bold))
        }
        position = match.range.last + 1
    }
    if (position < text.length) add(NoteSpan(text.substring(position), bold))
}
