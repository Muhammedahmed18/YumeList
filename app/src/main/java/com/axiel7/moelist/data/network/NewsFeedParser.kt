package com.axiel7.moelist.data.network

import android.util.Xml
import androidx.core.text.HtmlCompat
import com.axiel7.moelist.data.model.news.NewsStory
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/** Reads MAL's news feed. */
object NewsFeedParser {

    private const val ITEM = "item"

    /** The feed's stories, in its order. One without a title or a usable link is left out. */
    fun parse(input: InputStream): List<NewsStory> {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        // No charset given: it comes from the XML declaration
        parser.setInput(input, null)

        val stories = mutableListOf<NewsStory>()
        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == ITEM) {
                parser.readStory()?.let(stories::add)
            }
        }
        // The list is keyed by link, and a repeated key crashes it
        return stories.distinctBy { it.link }
    }

    private fun XmlPullParser.readStory(): NewsStory? {
        val fields = mutableMapOf<String, String>()
        while (next() != XmlPullParser.END_TAG || name != ITEM) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tag = name
                    fields[tag] = readText()
                }
                XmlPullParser.END_DOCUMENT -> return null
            }
        }
        val title = fields["title"]?.htmlToText().orEmpty()
        val link = fields["link"]?.trim().orEmpty()
        if (title.isEmpty() || !link.startsWith("https://")) return null
        return NewsStory(
            title = title,
            excerpt = fields["description"]?.htmlToText().orEmpty(),
            link = link,
            imageUrl = fields["media:thumbnail"]?.trim()?.takeIf { it.startsWith("https://") },
            publishedAt = fields["pubDate"]?.toEpochMillis(),
        )
    }

    /** The text up to the end of the current tag, without what's inside nested tags. */
    private fun XmlPullParser.readText(): String {
        val text = StringBuilder()
        var depth = 1
        while (depth > 0) {
            when (next()) {
                XmlPullParser.START_TAG -> depth++
                XmlPullParser.END_TAG -> depth--
                XmlPullParser.TEXT -> if (depth == 1) text.append(this.text)
                XmlPullParser.END_DOCUMENT -> break
            }
        }
        return text.toString()
    }

    /** The feed holds HTML inside the XML: `&quot;` and the like are still codes after parsing. */
    private fun String.htmlToText(): String =
        HtmlCompat.fromHtml(this, HtmlCompat.FROM_HTML_MODE_COMPACT).toString().trim()

    /** "Thu, 31 Dec 2026 21:19:12 -0800" */
    private fun String.toEpochMillis(): Long? = runCatching {
        ZonedDateTime.parse(trim(), DateTimeFormatter.RFC_1123_DATE_TIME)
            .toInstant().toEpochMilli()
    }.getOrNull()
}
