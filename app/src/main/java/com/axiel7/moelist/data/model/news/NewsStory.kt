package com.axiel7.moelist.data.model.news

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

/** A story of MAL's news feed. */
@Immutable
@Serializable
data class NewsStory(
    val title: String,
    /** The start of the article: the feed doesn't have the rest. */
    val excerpt: String,
    val link: String,
    val imageUrl: String? = null,
    /** Epoch milliseconds, null if the feed's date can't be read. */
    val publishedAt: Long? = null,
)
